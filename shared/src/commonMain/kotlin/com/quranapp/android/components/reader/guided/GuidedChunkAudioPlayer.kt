package com.quranapp.android.components.reader.guided

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.quranapp.android.api.models.mediaplayer.RecitationAudioTrack
import com.quranapp.android.api.models.mediaplayer.ResolvedAudioResult
import com.quranapp.android.api.models.mediaplayer.VerseSegment
import com.quranapp.android.platform.Platform
import com.quranapp.android.platform.mediaplayer.AudioClip
import com.quranapp.android.platform.mediaplayer.AudioPlayer
import com.quranapp.android.platform.mediaplayer.AudioPlayerConfig
import com.quranapp.android.platform.mediaplayer.PlaybackState
import com.quranapp.android.platform.mediaplayer.PlayerListener
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.utils.mediaplayer.AudioOption
import com.quranapp.android.utils.mediaplayer.PlayerSettings
import com.quranapp.android.utils.mediaplayer.RecitationAudioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

/**
 * Plays an isolated phonetic chunk using the user's selected reciter's chapter audio and
 * word-level segment timings, keeping continuous cross-word tajweed intact.
 */
internal class GuidedChunkAudioPlayer {
    private val repository = RecitationAudioRepository()
    private val trackCache = HashMap<Pair<String, Int>, RecitationAudioTrack>()
    private var player: AudioPlayer? = null

    var activeChunkId by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isPlaying by mutableStateOf(false)
        private set

    private val listener = object : PlayerListener {
        override fun onPlaybackStateChanged(state: PlaybackState) {
            if (state == PlaybackState.ENDED || state == PlaybackState.IDLE) {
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
    ): Boolean {
        if (activeChunkId == chunkId && (isPlaying || isLoading)) {
            stop()
            return true
        }

        stop()
        activeChunkId = chunkId
        isLoading = true

        val quranSettings = settings.copy(audioOption = AudioOption.ONLY_QURAN)
        val cacheKey = quranSettings.reciter.orEmpty() to surahNo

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
        } catch (_: Throwable) {
            null
        }

        val verseTiming = track?.timingMetadata?.getVerseTiming(ayahNo)
        val segments = verseTiming?.getWordSegments().orEmpty()
        if (track == null || verseTiming == null || segments.isEmpty() || totalWordsInAyah <= 0) {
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
            stop()
            return false
        }

        val (clipStartMs, clipEndMs) = range
        return try {
            val audioPlayer = ensurePlayer()
            audioPlayer.setPlaybackSpeed(settings.speed.coerceIn(0.5f, 2.0f))
            audioPlayer.setSource(
                AudioClip(
                    id = "guided_chunk_${chunkId}",
                    uri = track.audioUri,
                    startMs = clipStartMs,
                    endMs = clipEndMs,
                )
            )
            audioPlayer.prepare()
            audioPlayer.play()
            true
        } catch (_: Throwable) {
            stop()
            false
        }
    }

    /**
     * Plays a legend/example audio sample for [surahNo]:[ayahNo].
     *
     * When [startWordIdx] and [endWordIdx] are provided and word-level timings exist for the
     * active reciter, plays just that isolated word/phrase range (with slightly generous tail
     * padding so final vowels/echoes aren't clipped). Otherwise falls back to playing the full
     * verse bounds [verseTiming.startMs..verseTiming.endMs].
     */
    suspend fun playSample(
        sampleId: String,
        surahNo: Int,
        ayahNo: Int,
        startWordIdx: Int? = null,
        endWordIdx: Int? = null,
        totalWordsInAyah: Int = 0,
        settings: PlayerSettings,
    ): Boolean {
        if (activeChunkId == sampleId && (isPlaying || isLoading)) {
            stop()
            return true
        }

        stop()
        activeChunkId = sampleId
        isLoading = true

        val quranSettings = settings.copy(audioOption = AudioOption.ONLY_QURAN)
        val cacheKey = quranSettings.reciter.orEmpty() to surahNo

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
        } catch (_: Throwable) {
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
            audioPlayer.setPlaybackSpeed(settings.speed.coerceIn(0.5f, 2.0f))
            audioPlayer.setSource(
                AudioClip(
                    id = "guided_sample_${sampleId}",
                    uri = track.audioUri,
                    startMs = clipStartMs,
                    endMs = clipEndMs,
                )
            )
            audioPlayer.prepare()
            audioPlayer.play()
            true
        } catch (_: Throwable) {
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
            val segCount = segments.size
            val mappedRange = MsiQuranRepository.mapMsiRangeToUthmaniRange(
                surahNo = surahNo,
                ayahNo = ayahNo,
                msiStart = startWordIdx,
                msiEnd = endWordIdx,
                msiWordCount = totalWordsInAyah,
                uthmaniWordCount = segCount,
            )
            if (mappedRange.isEmpty()) return null
            val segStartIdx = mappedRange.first
            val segEndIdx = mappedRange.last

            val rawStart = segments[segStartIdx].startMs
            val rawEnd = segments[segEndIdx].endMs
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
