package com.quranapp.android.platform.mediaplayer

import com.quranapp.android.api.ApiClient
import com.quranapp.android.utils.app.Logger
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import io.ktor.http.isSuccess
import javazoom.jl.decoder.Bitstream
import javazoom.jl.decoder.Decoder
import javazoom.jl.decoder.SampleBuffer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedInputStream
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.net.URI
import java.security.MessageDigest
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.SourceDataLine
import kotlin.math.roundToInt

/**
 * Disk cache for streamed audio files on Desktop.
 */
class DesktopMediaCacheManager(
    cacheRoot: File,
    override val maxSizeBytes: Long = 250L * 1024L * 1024L,
) : MediaCacheManager {
    val cacheDir: File = File(cacheRoot, "audio_cache").apply { mkdirs() }

    fun cacheFileForUri(uri: String): File {
        val hash = sha256(uri)
        return File(cacheDir, "$hash.mp3")
    }

    override fun getCacheSizeBytes(): Long {
        return cacheDir.listFiles()?.sumOf { if (it.isFile) it.length() else 0L } ?: 0L
    }

    override fun clearForReciter(urlTemplate: String) {
        // Without URL index, evict oldest if needed; full clear is available via clearAll().
    }

    override fun clearAll() {
        cacheDir.listFiles()?.forEach { runCatching { it.delete() } }
    }

    override fun evictResource(uri: String) {
        runCatching { cacheFileForUri(uri).delete() }
    }

    fun trimIfNeeded() {
        val files = cacheDir.listFiles()?.filter { it.isFile } ?: return
        var total = files.sumOf { it.length() }
        if (total <= maxSizeBytes) return
        for (file in files.sortedBy { it.lastModified() }) {
            val len = file.length()
            if (file.delete()) {
                total -= len
                if (total <= (maxSizeBytes * 0.8).toLong()) break
            }
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}

/**
 * Pure-JVM MP3 [AudioPlayer] powered by JLayer + Java Sound (`SourceDataLine`).
 * Pre-scans MP3 frames for exact millisecond seeking on both CBR and VBR streams.
 */
class DesktopAudioPlayer(
    private val cacheManager: DesktopMediaCacheManager,
) : AudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val listeners = CopyOnWriteArrayList<PlayerListener>()

    companion object {
        private val frameIndexCache = LinkedHashMap<String, Mp3FrameIndex>(16, 0.75f, true)
    }

    private val _playbackState = MutableStateFlow(PlaybackState.IDLE)
    override val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = AtomicLong(0L)
    override val currentPositionMs: Long get() = _currentPositionMs.get()

    private val _durationMs = AtomicLong(0L)
    override val durationMs: Long get() = _durationMs.get()

    override val bufferedPositionMs: Long get() = _durationMs.get()

    private val _currentItemIndex = AtomicInteger(0)
    override val currentItemIndex: Int get() = _currentItemIndex.get()

    @Volatile
    private var _playbackSpeed: Float = 1.0f
    override val playbackSpeed: Float get() = _playbackSpeed

    @Volatile
    private var playlist: List<AudioClip> = emptyList()

    @Volatile
    private var playWhenReady: Boolean = false

    @Volatile
    private var pendingSeekMs: Long? = null

    private val pausedFlag = AtomicBoolean(false)
    private var playbackJob: Job? = null

    private data class ScheduledTrigger(
        val itemIndex: Int,
        val positionMs: Long,
        val onTrigger: () -> Unit,
        val fired: AtomicBoolean = AtomicBoolean(false),
    )

    private val triggers = CopyOnWriteArrayList<ScheduledTrigger>()

    override fun setSource(clip: AudioClip) {
        setPlaylist(listOf(clip), startIndex = 0, startPositionMs = 0L)
    }

    override fun setPlaylist(clips: List<AudioClip>, startIndex: Int, startPositionMs: Long) {
        stopInternal(resetPlaylist = false)
        playlist = clips
        val clampedIndex = startIndex.coerceIn(0, (clips.size - 1).coerceAtLeast(0))
        _currentItemIndex.set(clampedIndex)
        _currentPositionMs.set(startPositionMs.coerceAtLeast(0L))
        pendingSeekMs = startPositionMs.coerceAtLeast(0L)
        if (clips.isEmpty()) {
            setState(PlaybackState.IDLE)
        } else {
            setState(PlaybackState.BUFFERING)
        }
    }

    override fun clearPlaylist() {
        stopInternal(resetPlaylist = true)
    }

    override fun prepare() {
        if (playlist.isEmpty()) return
        if (playbackJob?.isActive == true) return
        startPlaybackLoop()
    }

    override fun play() {
        playWhenReady = true
        pausedFlag.set(false)
        if (playlist.isEmpty()) return
        if (playbackJob?.isActive != true) {
            startPlaybackLoop()
        } else {
            updateIsPlaying(true)
        }
    }

    override fun pause() {
        playWhenReady = false
        pausedFlag.set(true)
        updateIsPlaying(false)
    }

    override fun stop() {
        stopInternal(resetPlaylist = false)
    }

    override fun seekTo(positionMs: Long) {
        val target = positionMs.coerceAtLeast(0L)
        val oldPos = _currentPositionMs.getAndSet(target)
        pendingSeekMs = target
        listeners.forEach { it.onPositionDiscontinuity(oldPos, target) }
        if (playlist.isNotEmpty() && playbackJob?.isActive != true && playWhenReady) {
            startPlaybackLoop()
        }
    }

    override fun seekTo(itemIndex: Int, positionMs: Long) {
        if (playlist.isEmpty()) return
        val clamped = itemIndex.coerceIn(0, playlist.lastIndex)
        val oldPos = _currentPositionMs.get()
        val target = positionMs.coerceAtLeast(0L)
        _currentItemIndex.set(clamped)
        _currentPositionMs.set(target)
        pendingSeekMs = target
        playbackJob?.cancel()
        listeners.forEach { it.onMediaItemTransition(clamped, playlist.getOrNull(clamped)) }
        listeners.forEach { it.onPositionDiscontinuity(oldPos, target) }
        if (playWhenReady || _playbackState.value != PlaybackState.IDLE) {
            startPlaybackLoop()
        }
    }

    override fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed = speed.coerceIn(0.25f, 3.0f)
    }

    override fun schedulePositionTrigger(
        itemIndex: Int,
        positionMs: Long,
        onTrigger: () -> Unit,
    ): CancellableTrigger {
        val trigger = ScheduledTrigger(itemIndex, positionMs, onTrigger)
        triggers.add(trigger)
        return CancellableTrigger { triggers.remove(trigger) }
    }

    override fun addListener(listener: PlayerListener) {
        listeners.addIfAbsent(listener)
    }

    override fun removeListener(listener: PlayerListener) {
        listeners.remove(listener)
    }

    override fun release() {
        stopInternal(resetPlaylist = true)
        listeners.clear()
        triggers.clear()
    }

    private fun stopInternal(resetPlaylist: Boolean) {
        playWhenReady = false
        pausedFlag.set(false)
        playbackJob?.cancel()
        playbackJob = null
        updateIsPlaying(false)
        _currentPositionMs.set(0L)
        _durationMs.set(0L)
        pendingSeekMs = null
        if (resetPlaylist) {
            playlist = emptyList()
            _currentItemIndex.set(0)
        }
        setState(PlaybackState.IDLE)
    }

    private fun startPlaybackLoop() {
        playbackJob?.cancel()
        playbackJob = scope.launch {
            try {
                while (isActive) {
                    val items = playlist
                    val idx = _currentItemIndex.get()
                    if (idx !in items.indices) {
                        updateIsPlaying(false)
                        setState(PlaybackState.ENDED)
                        break
                    }
                    val clip = items[idx]
                    val completedNaturally = playClip(idx, clip)
                    if (!isActive) break
                    if (completedNaturally) {
                        val nextIdx = idx + 1
                        if (nextIdx in items.indices) {
                            _currentItemIndex.set(nextIdx)
                            _currentPositionMs.set(0L)
                            pendingSeekMs = 0L
                            listeners.forEach { it.onMediaItemTransition(nextIdx, items[nextIdx]) }
                        } else {
                            playWhenReady = false
                            updateIsPlaying(false)
                            setState(PlaybackState.ENDED)
                            break
                        }
                    }
                }
            } catch (_: CancellationException) {
                // Expected on stop/seek/release.
            } catch (t: Throwable) {
                Logger.saveError(t, "DesktopAudioPlayer.playbackLoop")
                updateIsPlaying(false)
                setState(PlaybackState.IDLE)
                listeners.forEach { it.onError(t) }
            }
        }
    }

    private suspend fun playClip(itemIndex: Int, clip: AudioClip): Boolean {
        setState(PlaybackState.BUFFERING)
        val localFile = resolveToLocalFile(clip.uri)
            ?: throw IllegalStateException("Unable to load audio: ${clip.uri}")

        val frameIndex = getOrScanMp3Frames(localFile)
        val totalFileMs = frameIndex.totalDurationMs
        val clipStartMs = clip.startMs.coerceAtLeast(0L)
        val clipEndMs = if (clip.endMs != AudioClip.UNSET_TIME_MS && clip.endMs > clipStartMs) {
            clip.endMs.coerceAtMost(totalFileMs.coerceAtLeast(clip.endMs))
        } else {
            totalFileMs
        }
        val effectiveDurationMs = (clipEndMs - clipStartMs).coerceAtLeast(0L)
        _durationMs.set(effectiveDurationMs)

        setState(PlaybackState.READY)

        // Wait if prepared but not yet told to play.
        while (!playWhenReady || pausedFlag.get()) {
            updateIsPlaying(false)
            delay(25)
        }

        val initialRelMs = (pendingSeekMs ?: _currentPositionMs.get()).coerceIn(0L, effectiveDurationMs)
        pendingSeekMs = null

        var line: SourceDataLine? = null
        try {
            var targetRelMs = initialRelMs
            while (true) {
                val absSeekMs = clipStartMs + targetRelMs
                val startFrame = frameIndex.frameIndexForMs(absSeekMs)
                var currentFrameIdx = startFrame
                var currentAbsMs = frameIndex.frameTimeMs(startFrame)

                val inputStream = BufferedInputStream(FileInputStream(localFile), 64 * 1024)
                val bitstream = Bitstream(inputStream)
                val decoder = Decoder()

                // Fast-skip frames before startFrame (JLayer readFrame header skip without full PCM decode).
                var skipped = 0
                while (skipped < startFrame) {
                    val h = bitstream.readFrame() ?: break
                    bitstream.closeFrame()
                    skipped++
                }

                var needsReseek = false
                var reachedEnd = false

                while (true) {
                    // Check pause state
                    if (!playWhenReady || pausedFlag.get()) {
                        line?.stop()
                        updateIsPlaying(false)
                        while (!playWhenReady || pausedFlag.get()) {
                            val reqSeek = pendingSeekMs
                            if (reqSeek != null) {
                                pendingSeekMs = null
                                targetRelMs = reqSeek.coerceIn(0L, effectiveDurationMs)
                                _currentPositionMs.set(targetRelMs)
                                needsReseek = true
                                break
                            }
                            delay(25)
                        }
                        if (needsReseek) break
                        line?.start()
                    }

                    // Check seek request
                    val reqSeek = pendingSeekMs
                    if (reqSeek != null) {
                        pendingSeekMs = null
                        targetRelMs = reqSeek.coerceIn(0L, effectiveDurationMs)
                        _currentPositionMs.set(targetRelMs)
                        line?.flush()
                        needsReseek = true
                        break
                    }

                    val header = bitstream.readFrame()
                    if (header == null) {
                        reachedEnd = true
                        break
                    }

                    val sampleBuffer = decoder.decodeFrame(header, bitstream) as? SampleBuffer
                    bitstream.closeFrame()

                    if (sampleBuffer != null) {
                        val sampleRate = decoder.outputFrequency.toFloat()
                        val channels = decoder.outputChannels
                        if (line == null) {
                            val format = AudioFormat(
                                AudioFormat.Encoding.PCM_SIGNED,
                                sampleRate,
                                16,
                                channels,
                                channels * 2,
                                sampleRate,
                                false,
                            )
                            line = AudioSystem.getSourceDataLine(format).apply {
                                open(format)
                                start()
                            }
                        }

                        updateIsPlaying(true)
                        val pcmBytes = encodePcmWithSpeed(
                            samples = sampleBuffer.buffer,
                            length = sampleBuffer.bufferLength,
                            channels = channels,
                            speed = _playbackSpeed,
                        )
                        if (pcmBytes.isNotEmpty()) {
                            line.write(pcmBytes, 0, pcmBytes.size)
                        }
                    }

                    val frameMs = header.ms_per_frame().toDouble()
                    currentAbsMs += frameMs
                    currentFrameIdx++

                    val relMs = (currentAbsMs - clipStartMs).toLong().coerceAtLeast(0L)
                    _currentPositionMs.set(relMs)
                    firePendingTriggers(itemIndex, relMs)

                    if (clipEndMs > 0L && currentAbsMs >= clipEndMs) {
                        reachedEnd = true
                        break
                    }
                }

                runCatching { bitstream.close() }
                runCatching { inputStream.close() }

                if (reachedEnd) {
                    line?.drain()
                    return true
                }
                if (!needsReseek) {
                    return false
                }
            }
        } finally {
            runCatching {
                line?.stop()
                line?.flush()
                line?.close()
            }
        }
    }

    private fun firePendingTriggers(itemIndex: Int, relMs: Long) {
        for (trigger in triggers) {
            if (trigger.itemIndex == itemIndex && relMs >= trigger.positionMs) {
                if (trigger.fired.compareAndSet(false, true)) {
                    triggers.remove(trigger)
                    runCatching { trigger.onTrigger() }
                }
            }
        }
    }

    private suspend fun resolveToLocalFile(uri: String): File? {
        if (uri.startsWith("http://", ignoreCase = true) || uri.startsWith("https://", ignoreCase = true)) {
            val cached = cacheManager.cacheFileForUri(uri)
            if (cached.exists() && cached.length() > 0L) {
                cached.setLastModified(System.currentTimeMillis())
                return cached
            }
            val response = ApiClient.client.get(uri)
            if (!response.status.isSuccess()) return null
            val bytes = response.readRawBytes()
            if (bytes.isEmpty()) return null
            cached.parentFile?.mkdirs()
            val tmp = File(cached.parentFile, "${cached.name}.tmp")
            tmp.writeBytes(bytes)
            if (!tmp.renameTo(cached)) {
                cached.writeBytes(bytes)
                tmp.delete()
            }
            cacheManager.trimIfNeeded()
            return cached
        }

        val file = if (uri.startsWith("file://", ignoreCase = true)) {
            runCatching { File(URI(uri)) }.getOrNull() ?: File(uri.removePrefix("file://"))
        } else {
            File(uri)
        }
        return file.takeIf { it.exists() && it.length() > 0L }
    }

    private class Mp3FrameIndex(
        private val frameStartTimesMs: DoubleArray,
        val totalDurationMs: Long,
    ) {
        fun frameIndexForMs(targetMs: Long): Int {
            if (frameStartTimesMs.isEmpty() || targetMs <= 0L) return 0
            val target = targetMs.toDouble()
            var lo = 0
            var hi = frameStartTimesMs.lastIndex
            while (lo <= hi) {
                val mid = (lo + hi) ushr 1
                if (frameStartTimesMs[mid] < target) lo = mid + 1 else hi = mid - 1
            }
            return (lo - 1).coerceIn(0, frameStartTimesMs.lastIndex)
        }

        fun frameTimeMs(index: Int): Double {
            if (frameStartTimesMs.isEmpty()) return 0.0
            return frameStartTimesMs[index.coerceIn(0, frameStartTimesMs.lastIndex)]
        }
    }

    private fun getOrScanMp3Frames(file: File): Mp3FrameIndex {
        val key = "${file.absolutePath}:${file.length()}:${file.lastModified()}"
        synchronized(frameIndexCache) {
            frameIndexCache[key]?.let { return it }
        }
        val scanned = scanMp3Frames(file)
        synchronized(frameIndexCache) {
            if (frameIndexCache.size >= 16) {
                val oldest = frameIndexCache.keys.firstOrNull()
                if (oldest != null) frameIndexCache.remove(oldest)
            }
            frameIndexCache[key] = scanned
        }
        return scanned
    }

    private fun scanMp3Frames(file: File): Mp3FrameIndex {
        val times = ArrayList<Double>(2048)
        var accMs = 0.0
        BufferedInputStream(FileInputStream(file), 64 * 1024).use { input ->
            val bs = Bitstream(input)
            try {
                while (true) {
                    val header = bs.readFrame() ?: break
                    times.add(accMs)
                    accMs += header.ms_per_frame().toDouble()
                    bs.closeFrame()
                }
            } finally {
                runCatching { bs.close() }
            }
        }
        val arr = DoubleArray(times.size) { times[it] }
        return Mp3FrameIndex(arr, accMs.toLong())
    }

    private fun encodePcmWithSpeed(
        samples: ShortArray,
        length: Int,
        channels: Int,
        speed: Float,
    ): ByteArray {
        if (length <= 0) return ByteArray(0)
        val clampedSpeed = speed.coerceIn(0.25f, 3.0f)
        if (kotlin.math.abs(clampedSpeed - 1.0f) < 0.02f) {
            val out = ByteArray(length * 2)
            for (i in 0 until length) {
                val s = samples[i].toInt()
                out[i * 2] = (s and 0xFF).toByte()
                out[i * 2 + 1] = ((s ushr 8) and 0xFF).toByte()
            }
            return out
        }

        val ch = channels.coerceAtLeast(1)
        val inFrames = length / ch
        val outFrames = (inFrames / clampedSpeed).roundToInt().coerceAtLeast(1)
        val out = ByteArray(outFrames * ch * 2)
        var outIdx = 0
        for (f in 0 until outFrames) {
            val srcPos = f * clampedSpeed
            val f0 = srcPos.toInt().coerceIn(0, inFrames - 1)
            val f1 = (f0 + 1).coerceIn(0, inFrames - 1)
            val frac = srcPos - f0
            for (c in 0 until ch) {
                val s0 = samples[f0 * ch + c].toFloat()
                val s1 = samples[f1 * ch + c].toFloat()
                val interp = (s0 + (s1 - s0) * frac).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                out[outIdx++] = (interp and 0xFF).toByte()
                out[outIdx++] = ((interp ushr 8) and 0xFF).toByte()
            }
        }
        return out
    }

    private fun setState(state: PlaybackState) {
        if (_playbackState.value != state) {
            _playbackState.value = state
            listeners.forEach { it.onPlaybackStateChanged(state) }
        }
    }

    private fun updateIsPlaying(playing: Boolean) {
        if (_isPlaying.value != playing) {
            _isPlaying.value = playing
            listeners.forEach { it.onIsPlayingChanged(playing) }
        }
    }
}
