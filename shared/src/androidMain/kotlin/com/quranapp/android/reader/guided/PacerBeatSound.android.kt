package com.quranapp.android.reader.guided

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.quranapp.android.AndroidAppContext
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

actual object PacerBeatSound {
    private val nativeSampleRate: Int by lazy {
        runCatching {
            AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC)
                .takeIf { it in 22_050..96_000 }
        }.getOrNull() ?: PacerTickWaveform.DEFAULT_SAMPLE_RATE
    }

    private val normalPcm by lazy {
        PacerTickWaveform.generateMonoPcm16(accent = false, sampleRate = nativeSampleRate)
    }
    private val accentPcm by lazy {
        PacerTickWaveform.generateMonoPcm16(accent = true, sampleRate = nativeSampleRate)
    }

    private const val POOL_SIZE = 3
    private val normalPool: Array<AudioTrack?> by lazy { createPool(normalPcm) }
    private val accentPool: Array<AudioTrack?> by lazy { createPool(accentPcm) }
    private val normalIdx = AtomicInteger(0)
    private val accentIdx = AtomicInteger(0)

    @Volatile
    private var cachedLatencyMs: Int = 40

    @Volatile
    private var lastLatencyProbeElapsedMs: Long = 0L
    private const val LATENCY_CACHE_TTL_MS = 1_500L

    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "GuidedPacerTick").apply {
            isDaemon = true
            priority = Thread.MAX_PRIORITY - 1
        }
    }

    private fun buildTrack(pcm: ShortArray, lowLatency: Boolean): AudioTrack {
        val byteLen = pcm.size * 2
        val builder = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(nativeSampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(byteLen)

        if (lowLatency && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
        }

        val track = builder.build()
        track.write(pcm, 0, pcm.size)
        return track
    }

    private fun createPool(pcm: ShortArray): Array<AudioTrack?> {
        return Array(POOL_SIZE) {
            // Try fast-path low-latency first; gracefully fall back if an OEM rejects LOW_LATENCY + MODE_STATIC.
            runCatching { buildTrack(pcm, lowLatency = true) }
                .recoverCatching { buildTrack(pcm, lowLatency = false) }
                .getOrNull()
        }
    }

    actual fun warmUp() {
        executor.execute {
            runCatching {
                normalPool
                accentPool
                refreshOutputLatencyLocked()
            }
        }
    }

    actual fun estimatedOutputLatencyMs(): Int {
        val now = SystemClock.elapsedRealtime()
        if (now - lastLatencyProbeElapsedMs > LATENCY_CACHE_TTL_MS) {
            lastLatencyProbeElapsedMs = now
            executor.execute {
                runCatching { refreshOutputLatencyLocked() }
            }
        }
        return cachedLatencyMs
    }

    private fun refreshOutputLatencyLocked() {
        val audioManager = runCatching {
            AndroidAppContext.get().getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        }.getOrNull() ?: return

        val sampleRate = audioManager.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)
            ?.toIntOrNull()
            ?.takeIf { it > 0 }
            ?: nativeSampleRate
        val framesPerBuffer = audioManager.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)
            ?.toIntOrNull()
            ?.takeIf { it > 0 }
            ?: 256

        // Base hardware pipeline estimate: ~3 hardware buffers + mixer/HAL overhead (~22ms)
        val basePipelineMs = ((framesPerBuffer.toDouble() * 3.0 * 1000.0) / sampleRate).toInt() + 22

        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val hasWiredOrUsb = outputs.any { dev ->
            dev.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                dev.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                dev.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                dev.type == AudioDeviceInfo.TYPE_USB_DEVICE
        }
        val hasBleAudio = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && outputs.any { dev ->
            dev.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                dev.type == AudioDeviceInfo.TYPE_BLE_SPEAKER
        }
        val hasBluetoothA2dp = outputs.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP }
        val hasBluetoothSco = outputs.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO }

        val routeEstimateMs = when {
            hasWiredOrUsb -> basePipelineMs.coerceIn(22, 55)
            hasBleAudio -> (basePipelineMs + 35).coerceIn(55, 95)
            hasBluetoothA2dp -> 165
            hasBluetoothSco -> 105
            else -> basePipelineMs.coerceIn(28, 65)
        }

        cachedLatencyMs = routeEstimateMs
    }

    private val vibrator: Vibrator? by lazy {
        runCatching {
            val ctx = AndroidAppContext.get()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    actual fun supportsHaptics(): Boolean = runCatching {
        vibrator?.hasVibrator() == true
    }.getOrDefault(false)

    actual fun playHaptic(accent: Boolean) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        executor.execute {
            runCatching {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                        val effectId = if (accent) {
                            VibrationEffect.EFFECT_CLICK
                        } else {
                            VibrationEffect.EFFECT_TICK
                        }
                        vib.vibrate(VibrationEffect.createPredefined(effectId))
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                        vib.vibrate(
                            VibrationEffect.createOneShot(
                                if (accent) 16L else 9L,
                                if (accent) 135 else 72,
                            )
                        )
                    }
                    else -> {
                        @Suppress("DEPRECATION")
                        vib.vibrate(if (accent) 16L else 9L)
                    }
                }
            }
        }
    }

    actual fun playTick(accent: Boolean) {
        executor.execute {
            runCatching {
                val pool = if (accent) accentPool else normalPool
                val idx = (if (accent) accentIdx else normalIdx).getAndIncrement()
                val track = pool[Math.floorMod(idx, pool.size)] ?: return@runCatching
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.reloadStaticData()
                track.play()
            }
        }
    }
}
