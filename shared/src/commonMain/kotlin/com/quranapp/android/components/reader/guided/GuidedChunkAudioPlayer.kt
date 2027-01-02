package com.quranapp.android.components.reader.guided

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.quranapp.android.api.models.mediaplayer.RecitationAudioTrack
import com.quranapp.android.api.models.mediaplayer.ResolvedAudioResult
import com.quranapp.android.api.models.mediaplayer.VerseSegment
import com.quranapp.android.api.models.mediaplayer.VerseTiming
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.platform.Platform
import com.quranapp.android.platform.mediaplayer.AudioClip
import com.quranapp.android.platform.mediaplayer.AudioPlayer
import com.quranapp.android.platform.mediaplayer.AudioPlayerConfig
import com.quranapp.android.platform.mediaplayer.PlaybackState
import com.quranapp.android.platform.mediaplayer.PlayerListener
import com.quranapp.android.preferences.RecitationPreferences
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.utils.app.AppFiles
import com.quranapp.android.utils.app.Logger
import com.quranapp.android.utils.mediaplayer.AudioOption
import com.quranapp.android.utils.mediaplayer.PlayerSettings
import com.quranapp.android.utils.mediaplayer.RecitationAudioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import okio.FileSystem

internal enum class ChunkAudioFailureReason {
    OFFLINE_OR_NOT_DOWNLOADED,
    NO_WORD_TIMINGS,
    PLAYBACK_ERROR,
}

/**
 * Plays an isolated phonetic chunk using the user's selected reciter's chapter audio and
 * word-level segment timings, keeping continuous cross-word tajweed intact.
 */
internal class GuidedChunkAudioPlayer {
    private val repository = RecitationAudioRepository()
    private val trackCache = HashMap<Pair<String, Int>, RecitationAudioTrack>()
    private var player: AudioPlayer? = null
    private var isStartingClip = false

    var activeChunkId by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var lastFailureReason by mutableStateOf<ChunkAudioFailureReason?>(null)
        private set

    fun clearFailure() {
        lastFailureReason = null
    }

    /**
     * Monotonic counter incremented ONLY when a chunk clip reaches natural completion
     * (`PlaybackState.ENDED`), never on manual `stop()`, so Echo Practice can reliably
     * transition from `LISTEN` to `YOUR_TURN`.
     */
    var completedChunkSeq by mutableIntStateOf(0)
        private set
    var lastCompletedChunkId: String? = null
        private set

    // Active clip timing metadata for live Audio-Synced Pacer during Echo LISTEN phase
    var activeClipStartMs: Long = 0L
        private set
    var activeClipEndMs: Long = 0L
        private set
    var activeSurahNo: Int = 0
        private set
    var activeAyahNo: Int = 0
        private set
    var activeTotalWordsInAyah: Int = 0
        private set
    var activeVerseTiming: VerseTiming? = null
        private set

    fun currentChapterPositionMs(): Long {
        val p = player ?: return activeClipStartMs
        return activeClipStartMs + p.currentPositionMs.coerceAtLeast(0L)
    }

    /**
     * Resolves and caches the chapter [RecitationAudioTrack] (including per-word [VerseTiming]
     * metadata) for [surahNo], shared by chunk playback and Audio-Synced Full-Surah Pacer.
     */
    suspend fun resolveChapterTrack(
        surahNo: Int,
        settings: PlayerSettings,
    ): RecitationAudioTrack? {
        val resolvedReciterId = settings.reciter?.takeIf { it.isNotBlank() }
            ?: runCatching { RecitationPreferences.getReciterId() }.getOrNull()
        val quranSettings = settings.copy(
            reciter = resolvedReciterId,
            audioOption = AudioOption.ONLY_QURAN,
        )
        val cacheKey = resolvedReciterId.orEmpty() to surahNo
        return trackCache[cacheKey] ?: try {
            val resolved = withContext(Dispatchers.IO) {
                repository.resolveAudioUris(surahNo, quranSettings)
                    .firstOrNull { it is ResolvedAudioResult.Resoved || it is ResolvedAudioResult.Error }
            }
            (resolved as? ResolvedAudioResult.Resoved)?.quran?.also {
                trackCache[cacheKey] = it
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Logger.saveError(t, "GuidedChunkAudioPlayer.resolveChapterTrack")
            null
        }
    }

    private val listener = object : PlayerListener {
        override fun onPlaybackStateChanged(state: PlaybackState) {
            if (state == PlaybackState.IDLE && isStartingClip) {
                return
            }
            if (state == PlaybackState.ENDED) {
                val finishedId = activeChunkId
                isLoading = false
                isPlaying = false
                activeChunkId = null
                if (finishedId != null) {
                    lastCompletedChunkId = finishedId
                    completedChunkSeq++
                }
            } else if (state == PlaybackState.IDLE) {
                isLoading = false
                isPlaying = false
                activeChunkId = null
            } else if (state == PlaybackState.BUFFERING) {
                isLoading = true
            } else if (state == PlaybackState.READY) {
                isLoading = false
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            this@GuidedChunkAudioPlayer.isPlaying = isPlaying
            if (isPlaying) {
                isLoading = false
            }
        }

        override fun onError(error: Throwable) {
            isLoading = false
            isPlaying = false
            activeChunkId = null
        }
    }

    private fun ensurePlayer(): AudioPlayer {
        player?.let { return it }
        return Platform.audio.createPlayer(AudioPlayerConfig.Default).also { created ->
            created.addListener(listener)
            player = created
        }
    }

    /**
     * Plays just [chunkId] covering 0-based MSI words [startWordIdx]..[endWordIdx] out of
     * [totalWordsInAyah]. Returns `true` if chunk-clipped playback started, or `false` if word
     * timings are unavailable (caller should fall back to full-verse recitation).
     */
    suspend fun playChunk(
        chunkId: String,
        surahNo: Int,
        ayahNo: Int,
        startWordIdx: Int,
        endWordIdx: Int,
        totalWordsInAyah: Int,
        settings: PlayerSettings,
        toggleIfSame: Boolean = true,
    ): Boolean {
        if (toggleIfSame && activeChunkId == chunkId && (isPlaying || isLoading)) {
            stop()
            return true
        }

        stop()
        lastFailureReason = null
        activeChunkId = chunkId
        isLoading = true

        val track = try {
            resolveChapterTrack(surahNo, settings)
        } catch (ce: CancellationException) {
            stop()
            throw ce
        }

        if (track == null) {
            lastFailureReason = if (!Platform.networkMonitor.isConnected) {
                ChunkAudioFailureReason.OFFLINE_OR_NOT_DOWNLOADED
            } else {
                ChunkAudioFailureReason.OFFLINE_OR_NOT_DOWNLOADED
            }
            stop()
            return false
        }

        val verseTiming = track.timingMetadata?.getVerseTiming(ayahNo)
        val segments = verseTiming?.getWordSegments().orEmpty()
        if (verseTiming == null || segments.isEmpty() || totalWordsInAyah <= 0) {
            lastFailureReason = ChunkAudioFailureReason.NO_WORD_TIMINGS
            stop()
            return false
        }

        val range = resolveSegmentBounds(
            segments = segments,
            verseStartMs = verseTiming.startMs,
            verseEndMs = verseTiming.endMs,
            startWordIdx = startWordIdx,
            endWordIdx = endWordIdx,
            totalWordsInAyah = totalWordsInAyah,
            surahNo = surahNo,
            ayahNo = ayahNo,
        )
        if (range == null) {
            lastFailureReason = ChunkAudioFailureReason.NO_WORD_TIMINGS
            stop()
            return false
        }

        val (clipStartMs, clipEndMs) = range
        activeClipStartMs = clipStartMs
        activeClipEndMs = clipEndMs
        activeSurahNo = surahNo
        activeAyahNo = ayahNo
        activeTotalWordsInAyah = totalWordsInAyah
        activeVerseTiming = verseTiming
        return try {
            val audioPlayer = ensurePlayer()
            isStartingClip = true
            try {
                audioPlayer.setPlaybackSpeed(settings.speed.coerceIn(0.5f, 2.0f))
                audioPlayer.setSource(
                    AudioClip(
                        id = "guided_chunk_${chunkId}",
                        uri = track.audioUri,
                        startMs = clipStartMs,
                        endMs = clipEndMs,
                    )
                )
                activeChunkId = chunkId
                isLoading = true
                audioPlayer.prepare()
                audioPlayer.play()
            } finally {
                isStartingClip = false
            }
            true
        } catch (t: Throwable) {
            Logger.saveError(t, "GuidedChunkAudioPlayer.playChunk.play")
            lastFailureReason = ChunkAudioFailureReason.PLAYBACK_ERROR
            stop()
            false
        }
    }

    /**
     * Plays a legend/example audio sample for [surahNo]:[ayahNo].
     *
     * Prefers pre-bundled offline MP3 clips (`files/audio_samples/<key>.mp3`) for instant,
     * zero-network playback of all Legend and Tajweed examples. Falls back to streaming from
     * the user's selected reciter if no bundled clip exists for the requested range.
     */
    suspend fun playSample(
        sampleId: String,
        surahNo: Int,
        ayahNo: Int,
        startWordIdx: Int? = null,
        endWordIdx: Int? = null,
        totalWordsInAyah: Int = 0,
        settings: PlayerSettings,
        bundledOnly: Boolean = false,
    ): Boolean {
        if (activeChunkId == sampleId && (isPlaying || isLoading)) {
            stop()
            return true
        }

        stop()
        activeChunkId = sampleId
        isLoading = true

        // 1. Instant offline path: check pre-bundled MP3 clip first
        val bundledPath = resolveBundledSamplePath(
            surahNo = surahNo,
            ayahNo = ayahNo,
            startWordIdx = startWordIdx,
            endWordIdx = endWordIdx,
        )
        if (bundledPath != null) {
            return try {
                val audioPlayer = ensurePlayer()
                isStartingClip = true
                try {
                    audioPlayer.setPlaybackSpeed(settings.speed.coerceIn(0.5f, 2.0f))
                    audioPlayer.setSource(
                        AudioClip(
                            id = "guided_bundled_${sampleId}",
                            uri = bundledPath,
                            startMs = AudioClip.UNSET_TIME_MS,
                            endMs = AudioClip.UNSET_TIME_MS,
                        )
                    )
                    activeChunkId = sampleId
                    isLoading = true
                    audioPlayer.prepare()
                    audioPlayer.play()
                } finally {
                    isStartingClip = false
                }
                true
            } catch (t: Throwable) {
                Logger.saveError(t, "GuidedChunkAudioPlayer.playSample.bundled")
                stop()
                false
            }
        }

        if (bundledOnly) {
            stop()
            return false
        }

        // 2. Fallback path: resolve & stream from active reciter
        val resolvedReciterId = settings.reciter?.takeIf { it.isNotBlank() }
            ?: runCatching { RecitationPreferences.getReciterId() }.getOrNull()
        val quranSettings = settings.copy(
            reciter = resolvedReciterId,
            audioOption = AudioOption.ONLY_QURAN,
        )
        val cacheKey = resolvedReciterId.orEmpty() to surahNo

        val track = trackCache[cacheKey] ?: try {
            val resolved = withContext(Dispatchers.IO) {
                repository.resolveAudioUris(surahNo, quranSettings)
                    .firstOrNull { it is ResolvedAudioResult.Resoved || it is ResolvedAudioResult.Error }
            }
            (resolved as? ResolvedAudioResult.Resoved)?.quran?.also {
                trackCache[cacheKey] = it
            }
        } catch (ce: CancellationException) {
            stop()
            throw ce
        } catch (t: Throwable) {
            Logger.saveError(t, "GuidedChunkAudioPlayer.playChunk.resolve")
            null
        }

        val verseTiming = track?.timingMetadata?.getVerseTiming(ayahNo)
        if (track == null || verseTiming == null) {
            stop()
            return false
        }

        val segments = verseTiming.getWordSegments()
        val wordRange = if (startWordIdx != null && endWordIdx != null && segments.isNotEmpty() && totalWordsInAyah > 0) {
            resolveSegmentBounds(
                segments = segments,
                verseStartMs = verseTiming.startMs,
                verseEndMs = verseTiming.endMs,
                startWordIdx = startWordIdx,
                endWordIdx = endWordIdx,
                totalWordsInAyah = totalWordsInAyah,
                surahNo = surahNo,
                ayahNo = ayahNo,
                tailPaddingMs = 95L,
            )
        } else {
            null
        }

        val clipStartMs = wordRange?.first ?: verseTiming.startMs.coerceAtLeast(0L)
        val clipEndMs = wordRange?.second ?: verseTiming.endMs
        if (clipEndMs <= clipStartMs) {
            stop()
            return false
        }

        return try {
            val audioPlayer = ensurePlayer()
            isStartingClip = true
            try {
                audioPlayer.setPlaybackSpeed(settings.speed.coerceIn(0.5f, 2.0f))
                audioPlayer.setSource(
                    AudioClip(
                        id = "guided_sample_${sampleId}",
                        uri = track.audioUri,
                        startMs = clipStartMs,
                        endMs = clipEndMs,
                    )
                )
                activeChunkId = sampleId
                isLoading = true
                audioPlayer.prepare()
                audioPlayer.play()
            } finally {
                isStartingClip = false
            }
            true
        } catch (t: Throwable) {
            Logger.saveError(t, "GuidedChunkAudioPlayer.playSample.stream")
            stop()
            false
        }
    }

    fun stop() {
        isLoading = false
        isPlaying = false
        activeChunkId = null
        runCatching { player?.stop() }
    }

    fun release() {
        stop()
        player?.removeListener(listener)
        runCatching { player?.release() }
        player = null
        trackCache.clear()
    }

    companion object {
        private const val BUNDLED_DIR_NAME = "bundled_audio_samples_v1"

        internal fun bundledSampleKey(
            surahNo: Int,
            ayahNo: Int,
            startWordIdx: Int?,
            endWordIdx: Int?,
        ): String = if (startWordIdx != null && endWordIdx != null) {
            "s${surahNo}_a${ayahNo}_w${startWordIdx}_${endWordIdx}"
        } else {
            "s${surahNo}_a${ayahNo}"
        }

        private suspend fun resolveBundledSamplePath(
            surahNo: Int,
            ayahNo: Int,
            startWordIdx: Int?,
            endWordIdx: Int?,
        ): String? = withContext(Dispatchers.IO) {
            val key = bundledSampleKey(surahNo, ayahNo, startWordIdx, endWordIdx)
            val cachedFile = AppFiles.savedFile(BUNDLED_DIR_NAME, "$key.mp3")
            if (AppFiles.isRegularFile(cachedFile) && AppFiles.size(cachedFile) > 0L) {
                return@withContext cachedFile.toString()
            }

            val bytes = try {
                Res.readBytes("files/audio_samples/$key.mp3")
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                return@withContext null
            }
            if (bytes.isEmpty()) return@withContext null

            try {
                val tmp = AppFiles.savedFile(BUNDLED_DIR_NAME, "$key.mp3.tmp")
                FileSystem.SYSTEM.write(tmp) { write(bytes) }
                AppFiles.move(tmp, cachedFile)
                cachedFile.toString()
            } catch (_: Throwable) {
                null
            }
        }

        internal fun resolveSegmentBounds(
            segments: List<VerseSegment>,
            verseStartMs: Long,
            verseEndMs: Long,
            startWordIdx: Int,
            endWordIdx: Int,
            totalWordsInAyah: Int,
            surahNo: Int = 0,
            ayahNo: Int = 0,
            tailPaddingMs: Long = 65L,
        ): Pair<Long, Long>? {
            if (segments.isEmpty() || totalWordsInAyah <= 0) return null

            // Reciter timing metadata uses logical word indices (`segment.index`, 0-based or 1-based)
            // and may contain repeated indices when a reciter pauses for breath and re-reads a phrase
            // (e.g. 4:6 Abdul Basit repeats words 10..12, giving 40 segments for 37 words).
            // Always derive Uthmani word count from the distinct index span and match by `segment.index`.
            val minSegIndex = segments.minOf { it.index }
            val maxSegIndex = segments.maxOf { it.index }
            val uthmaniWordCount = (maxSegIndex - minSegIndex + 1).coerceAtLeast(1)

            val mappedRange = MsiQuranRepository.mapMsiRangeToUthmaniRange(
                surahNo = surahNo,
                ayahNo = ayahNo,
                msiStart = startWordIdx,
                msiEnd = endWordIdx,
                msiWordCount = totalWordsInAyah,
                uthmaniWordCount = uthmaniWordCount,
            )
            if (mappedRange.isEmpty()) return null
            val targetStartSegIdx = minSegIndex + mappedRange.first
            val targetEndSegIdx = minSegIndex + mappedRange.last

            // Pick the shortest valid contiguous pair (startPos <= endPos) matching the target
            // word indices. Preferring the last startPos before a valid endPos ensures repeated
            // breath phrases play the clean uninterrupted continuation rather than spanning a repeat.
            var bestStartSeg: VerseSegment? = null
            var bestEndSeg: VerseSegment? = null
            var bestSpan = Int.MAX_VALUE
            for (sPos in segments.indices) {
                val sSeg = segments[sPos]
                if (sSeg.index != targetStartSegIdx) continue
                for (ePos in sPos until segments.size) {
                    val eSeg = segments[ePos]
                    if (eSeg.index == targetEndSegIdx && eSeg.endMs > sSeg.startMs) {
                        val span = ePos - sPos
                        if (span <= bestSpan) {
                            bestSpan = span
                            bestStartSeg = sSeg
                            bestEndSeg = eSeg
                        }
                        break
                    }
                }
            }

            // Fallback if a sparse timing file omits one of the boundary word indices
            val startSeg = bestStartSeg
                ?: segments.lastOrNull { it.index <= targetStartSegIdx }
                ?: segments.first()
            val startPos = segments.indexOf(startSeg).coerceAtLeast(0)
            val endSeg = bestEndSeg
                ?: segments.drop(startPos).firstOrNull { it.index >= targetEndSegIdx && it.endMs > startSeg.startMs }
                ?: segments.lastOrNull { it.endMs > startSeg.startMs }
                ?: return null

            val rawStart = startSeg.startMs
            val rawEnd = endSeg.endMs
            if (rawEnd <= rawStart) return null

            val paddedStart = (rawStart - 40L).coerceAtLeast(verseStartMs.coerceAtLeast(0L))
            val paddedEnd = if (verseEndMs > paddedStart) {
                (rawEnd + tailPaddingMs).coerceAtMost(verseEndMs)
            } else {
                rawEnd + tailPaddingMs
            }
            if (paddedEnd <= paddedStart) return null
            return paddedStart to paddedEnd
        }
    }
}
