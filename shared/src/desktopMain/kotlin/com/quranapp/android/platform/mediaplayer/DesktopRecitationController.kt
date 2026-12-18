package com.quranapp.android.platform.mediaplayer

import com.quranapp.android.api.models.mediaplayer.ChapterTimingMetadata
import com.quranapp.android.api.models.mediaplayer.RecitationAudioTrack
import com.quranapp.android.api.models.mediaplayer.ResolvedAudioResult
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.models.ChapterVersePair
import com.quranapp.android.platform.DesktopMessageBus
import com.quranapp.android.preferences.RecitationPreferences
import com.quranapp.android.utils.app.Logger
import com.quranapp.android.utils.mediaplayer.AudioEndBehaviour
import com.quranapp.android.utils.mediaplayer.AudioOption
import com.quranapp.android.utils.mediaplayer.PlaybackQueueStore
import com.quranapp.android.utils.mediaplayer.PlaybackScopeType
import com.quranapp.android.utils.mediaplayer.PlayerSettings
import com.quranapp.android.utils.mediaplayer.RecitationAudioKind
import com.quranapp.android.utils.mediaplayer.RecitationAudioRepository
import com.quranapp.android.utils.mediaplayer.RecitationController
import com.quranapp.android.utils.mediaplayer.RecitationPlaybackMode
import com.quranapp.android.utils.mediaplayer.RecitationServiceState
import com.quranapp.android.utils.mediaplayer.VerseSetQueue
import com.quranapp.android.utils.mediaplayer.VerseSetSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * In-process [RecitationController] for Desktop powered by [DesktopAudioPlayer].
 */
class DesktopRecitationController(
    cacheManager: DesktopMediaCacheManager,
) : RecitationController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val audioRepository = RecitationAudioRepository()
    private val player = DesktopAudioPlayer(cacheManager)

    private val _isConnected = MutableStateFlow(true)
    override val isConnectedState: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    override val isPlayingState: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    override val isBufferingState: StateFlow<Boolean> = _isBuffering.asStateFlow()

    override val isPlaying: Boolean get() = _isPlaying.value
    override val isLoading: Boolean get() = state.value.resolvingChapterNo != null || _isBuffering.value

    private val _state = MutableStateFlow(RecitationServiceState.EMPTY)
    override val state: StateFlow<RecitationServiceState> = _state.asStateFlow()

    private val _currentVerse = MutableStateFlow(ChapterVersePair(-1, -1))
    override val currentVerseState: StateFlow<ChapterVersePair> = _currentVerse.asStateFlow()

    private val _wordIndex = MutableStateFlow(-1)
    override val wordIndexState: StateFlow<Int> = _wordIndex.asStateFlow()

    private val _playbackMode = MutableStateFlow<RecitationPlaybackMode>(RecitationPlaybackMode.Continuous)
    override val playbackModeState: StateFlow<RecitationPlaybackMode> = _playbackMode.asStateFlow()

    override val currentPositionMs: Long get() = player.currentPositionMs
    override val durationMs: Long get() = player.durationMs

    @Volatile
    private var loadedChapterNo: Int = -1

    @Volatile
    private var loadedTrack: RecitationAudioTrack? = null

    @Volatile
    private var loadedTiming: ChapterTimingMetadata? = null

    private var activeRange: List<ChapterVersePair>? = null
    private var currentRepeatRemaining: Int = 0
    private var resolveJob: Job? = null
    private var trackingJob: Job? = null
    private var settingsInitialized = false

    init {
        player.addListener(object : PlayerListener {
            override fun onPlaybackStateChanged(state: PlaybackState) {
                val buffering = state == PlaybackState.BUFFERING
                _isBuffering.value = buffering
                _state.update { it.copy(isBuffering = buffering) }
                if (state == PlaybackState.ENDED) {
                    onChapterEnded()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
                _state.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onError(error: Throwable) {
                _isBuffering.value = false
                _isPlaying.value = false
                _state.update { it.copy(isPlaying = false, isBuffering = false, resolvingChapterNo = null) }
                DesktopMessageBus.emit("Audio error: ${error.message ?: "Playback failed"}")
            }
        })
    }

    override fun connect() {
        _isConnected.value = true
        if (!settingsInitialized) {
            settingsInitialized = true
            scope.launch { loadInitialSettings() }
        }
    }

    override fun disconnect() {
        // Keep in-process controller alive for single-window desktop app.
    }

    private suspend fun loadInitialSettings() {
        runCatching {
            val settings = PlayerSettings(
                reciter = RecitationPreferences.getReciterId(),
                translationReciter = RecitationPreferences.getTranslationReciterId(),
                speed = RecitationPreferences.getSpeed(),
                repeatCount = RecitationPreferences.getRepeatCount(),
                audioOption = RecitationPreferences.getAudioOption(),
                audioEndBehaviour = RecitationPreferences.getAudioEndBehaviour(),
            )
            player.setPlaybackSpeed(settings.speed)
            _state.update { it.copy(settings = settings) }
        }
    }

    override fun playControl(verse: ChapterVersePair) {
        if (!verse.isValid) return
        if (_currentVerse.value == verse && _isPlaying.value) {
            pause()
        } else {
            start(verse)
        }
    }

    override fun start(verse: ChapterVersePair?) {
        activeRange = null
        _playbackMode.value = RecitationPlaybackMode.Continuous
        _state.update { it.copy(playbackScope = PlaybackScopeType.CONTINUOUS) }

        val target = when {
            verse != null && verse.isValid -> verse
            _currentVerse.value.isValid -> _currentVerse.value
            else -> ChapterVersePair(1, 1)
        }
        startVersePlayback(target)
    }

    override fun startSet(source: VerseSetSource, startVerse: ChapterVersePair?) {
        val verses = resolveVerses(source)
        if (verses.isEmpty()) return
        activeRange = verses
        _playbackMode.value = RecitationPlaybackMode.VerseSet(source)
        _state.update { it.copy(playbackScope = PlaybackScopeType.SET) }

        val target = startVerse?.takeIf { it in verses } ?: verses.first()
        startVersePlayback(target)
    }

    override fun playControlSet(source: VerseSetSource, verse: ChapterVersePair) {
        if (_currentVerse.value == verse && _isPlaying.value) {
            pause()
        } else {
            startSet(source, verse)
        }
    }

    override fun clearMode() {
        activeRange = null
        _playbackMode.value = RecitationPlaybackMode.Continuous
        _state.update { it.copy(playbackScope = PlaybackScopeType.CONTINUOUS) }
    }

    override fun playPause() {
        if (_isPlaying.value) {
            pause()
        } else {
            resume()
        }
    }

    override fun pause() {
        player.pause()
        trackingJob?.cancel()
    }

    override fun resume() {
        if (loadedTrack != null && _currentVerse.value.isValid) {
            player.play()
            startVerseTracking()
        } else {
            start(_currentVerse.value.takeIf { it.isValid } ?: ChapterVersePair(1, 1))
        }
    }

    override fun stop() {
        resolveJob?.cancel()
        trackingJob?.cancel()
        player.stop()
        _isPlaying.value = false
        _isBuffering.value = false
        _wordIndex.value = -1
        _state.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                resolvingChapterNo = null,
                downloadProgress = null,
            )
        }
    }

    override fun seekTo(positionMs: Long) {
        player.seekTo(positionMs.coerceAtLeast(0L))
    }

    override fun seekLeft() {
        player.seekTo((player.currentPositionMs - 5_000L).coerceAtLeast(0L))
    }

    override fun seekRight() {
        val dur = player.durationMs
        val target = player.currentPositionMs + 5_000L
        player.seekTo(if (dur > 0L) target.coerceAtMost(dur) else target)
    }

    override fun previousVerse() {
        scope.launch {
            val range = activeRange
            val target = if (range != null) {
                val idx = range.indexOf(_currentVerse.value)
                if (idx > 0) range[idx - 1] else null
            } else {
                _state.value.getPreviousVerse(DatabaseProvider.getQuranRepository())
            }
            if (target != null) {
                startVersePlayback(target)
            }
        }
    }

    override fun nextVerse() {
        scope.launch {
            val range = activeRange
            val target = if (range != null) {
                val idx = range.indexOf(_currentVerse.value)
                if (idx in 0 until range.lastIndex) range[idx + 1] else null
            } else {
                _state.value.getNextVerse(DatabaseProvider.getQuranRepository())
            }
            if (target != null) {
                startVersePlayback(target)
            }
        }
    }

    override fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 3.0f)
        player.setPlaybackSpeed(clamped)
        _state.update { it.copy(settings = it.settings.copy(speed = clamped)) }
        scope.launch { RecitationPreferences.setSpeed(clamped) }
    }

    override fun setRepeatCount(repeatCount: Int) {
        val clamped = repeatCount.coerceAtLeast(0)
        currentRepeatRemaining = clamped
        _state.update { it.copy(settings = it.settings.copy(repeatCount = clamped)) }
        scope.launch { RecitationPreferences.setRepeatCount(clamped) }
    }

    override fun setAudioEndBehaviour(behaviour: AudioEndBehaviour) {
        _state.update { it.copy(settings = it.settings.copy(audioEndBehaviour = behaviour)) }
        scope.launch { RecitationPreferences.setAudioEndBehaviour(behaviour) }
    }

    override fun setAudioOption(option: AudioOption) {
        _state.update { it.copy(settings = it.settings.copy(audioOption = option)) }
        scope.launch { RecitationPreferences.setAudioOption(option) }
    }

    override fun setVerseGroupSize(size: Int) {
        val clamped = size.coerceAtLeast(1)
        scope.launch { RecitationPreferences.setVerseGroupSize(clamped) }
    }

    override fun setReciter(id: String, kind: RecitationAudioKind) {
        val wasPlaying = _isPlaying.value
        val activeVerse = _currentVerse.value
        loadedChapterNo = -1
        loadedTrack = null
        loadedTiming = null

        _state.update { current ->
            val updated = when (kind) {
                RecitationAudioKind.QURAN -> current.settings.copy(reciter = id)
                RecitationAudioKind.TRANSLATION -> current.settings.copy(translationReciter = id)
            }
            current.copy(settings = updated)
        }
        scope.launch {
            when (kind) {
                RecitationAudioKind.QURAN -> RecitationPreferences.setReciterId(id)
                RecitationAudioKind.TRANSLATION -> RecitationPreferences.setTranslationReciterId(id)
            }
            if (wasPlaying && activeVerse.isValid) {
                startVersePlayback(activeVerse)
            }
        }
    }

    private fun startVersePlayback(target: ChapterVersePair) {
        trackingJob?.cancel()
        resolveJob?.cancel()

        _currentVerse.value = target
        _wordIndex.value = -1
        currentRepeatRemaining = _state.value.settings.repeatCount
        _state.update { it.copy(currentVerse = target) }

        scope.launch {
            runCatching { RecitationPreferences.setLastPlayedVerse(target.chapterNo, target.verseNo) }
        }

        // Fast path: same chapter already loaded and ready!
        val existingTrack = loadedTrack
        if (loadedChapterNo == target.chapterNo && existingTrack != null) {
            val timing = loadedTiming
            val verseStartMs = timing?.getVerseTiming(target.verseNo)?.startMs ?: 0L
            player.seekTo(verseStartMs)
            player.play()
            startVerseTracking()
            return
        }

        resolveJob = scope.launch {
            try {
                if (!settingsInitialized) {
                    settingsInitialized = true
                    loadInitialSettings()
                }
                _state.update { it.copy(resolvingChapterNo = target.chapterNo, downloadProgress = null) }
                _isBuffering.value = true

                val settings = _state.value.settings
                audioRepository.resolveAudioUris(target.chapterNo, settings).collect { result ->
                    when (result) {
                        is ResolvedAudioResult.Downloading -> {
                            val pct = result.progress.takeIf { it >= 0 }
                            _state.update { it.copy(downloadProgress = pct) }
                        }

                        is ResolvedAudioResult.Error -> {
                            _isBuffering.value = false
                            _state.update {
                                it.copy(
                                    resolvingChapterNo = null,
                                    downloadProgress = null,
                                    isBuffering = false,
                                )
                            }
                            DesktopMessageBus.emit(result.error.message ?: "Failed to load recitation")
                        }

                        is ResolvedAudioResult.Resoved -> {
                            val track = result.quran ?: result.translation
                            if (track == null) {
                                _isBuffering.value = false
                                _state.update { it.copy(resolvingChapterNo = null, downloadProgress = null) }
                                DesktopMessageBus.emit("No audio track available for Surah ${target.chapterNo}")
                                return@collect
                            }

                            loadedChapterNo = target.chapterNo
                            loadedTrack = track
                            loadedTiming = track.timingMetadata

                            val startMs = track.timingMetadata?.getVerseTiming(target.verseNo)?.startMs ?: 0L
                            _state.update {
                                it.copy(
                                    resolvingChapterNo = null,
                                    downloadProgress = null,
                                    isVerseSyncAvailable = track.hasVerseTiming,
                                )
                            }

                            player.setSource(
                                AudioClip(
                                    id = "ch_${target.chapterNo}_${track.reciterId}",
                                    uri = track.audioUri,
                                ),
                            )
                            player.setPlaybackSpeed(_state.value.settings.speed)
                            player.seekTo(startMs)
                            player.play()
                            startVerseTracking()
                        }
                    }
                }
            } catch (_: CancellationException) {
                // Superseded by a newer start request.
            } catch (t: Throwable) {
                Logger.saveError(t, "DesktopRecitationController.startVersePlayback")
                _isBuffering.value = false
                _state.update { it.copy(resolvingChapterNo = null, downloadProgress = null) }
            }
        }
    }

    private fun startVerseTracking() {
        trackingJob?.cancel()
        trackingJob = scope.launch {
            while (isActive) {
                delay(120)
                if (!_isPlaying.value) continue
                val timing = loadedTiming ?: continue
                val pos = player.currentPositionMs
                val activeVerse = timing.getVerseAtPosition(pos) ?: continue
                val pair = ChapterVersePair(timing.chapterNo, activeVerse.verseNo)

                val current = _currentVerse.value
                if (pair != current) {
                    // Check repeat count on verse boundary
                    if (currentRepeatRemaining > 0 && current.isValid && current.chapterNo == timing.chapterNo) {
                        currentRepeatRemaining--
                        val repeatStart = timing.getVerseTiming(current.verseNo)?.startMs
                        if (repeatStart != null) {
                            player.seekTo(repeatStart)
                            continue
                        }
                    }

                    // Check range end
                    val range = activeRange
                    if (range != null && pair !in range) {
                        val idx = range.indexOf(current)
                        if (idx in 0 until range.lastIndex) {
                            startVersePlayback(range[idx + 1])
                        } else {
                            pause()
                        }
                        break
                    }

                    currentRepeatRemaining = _state.value.settings.repeatCount
                    _currentVerse.value = pair
                    _state.update { it.copy(currentVerse = pair) }
                }

                val wordSeg = activeVerse.getSegmentAtPosition(pos)
                _wordIndex.value = wordSeg?.index ?: -1
            }
        }
    }

    private fun onChapterEnded() {
        val behaviour = _state.value.settings.audioEndBehaviour
        val chapterNo = loadedChapterNo
        when (behaviour) {
            AudioEndBehaviour.REPEAT_CHAPTER -> {
                if (chapterNo > 0) {
                    startVersePlayback(ChapterVersePair(chapterNo, 1))
                }
            }

            AudioEndBehaviour.NEXT_CHAPTER -> {
                if (chapterNo in 1 until 114) {
                    startVersePlayback(ChapterVersePair(chapterNo + 1, 1))
                }
            }

            AudioEndBehaviour.STOP_PLAYBACK -> {
                // Already ended.
            }
        }
    }

    private fun resolveVerses(source: VerseSetSource): List<ChapterVersePair> {
        return when (source) {
            is VerseSetSource.Registered -> {
                val packed = PlaybackQueueStore.get(source.key) ?: return emptyList()
                packed.map { p: Int ->
                    ChapterVersePair(
                        VerseSetQueue.unpackChapter(p),
                        VerseSetQueue.unpackVerse(p),
                    )
                }
            }

            else -> emptyList()
        }
    }
}
