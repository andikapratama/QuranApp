package com.quranapp.android.reader.guided

import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.DataLine

actual object PacerBeatSound {
    private val format = AudioFormat(
        PacerTickWaveform.DEFAULT_SAMPLE_RATE.toFloat(),
        16,
        1,
        true,
        false,
    )

    private val normalBytes by lazy {
        PacerTickWaveform.toLittleEndianBytes(
            PacerTickWaveform.generateMonoPcm16(accent = false, sampleRate = PacerTickWaveform.DEFAULT_SAMPLE_RATE),
        )
    }
    private val accentBytes by lazy {
        PacerTickWaveform.toLittleEndianBytes(
            PacerTickWaveform.generateMonoPcm16(accent = true, sampleRate = PacerTickWaveform.DEFAULT_SAMPLE_RATE),
        )
    }

    private const val POOL_SIZE = 3
    private val normalPool: Array<Clip?> by lazy { createPool(normalBytes) }
    private val accentPool: Array<Clip?> by lazy { createPool(accentBytes) }
    private val normalIdx = AtomicInteger(0)
    private val accentIdx = AtomicInteger(0)

    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "GuidedPacerTick").apply { isDaemon = true }
    }

    private fun createPool(pcmBytes: ByteArray): Array<Clip?> {
        return Array(POOL_SIZE) {
            runCatching {
                val info = DataLine.Info(Clip::class.java, format)
                val clip = AudioSystem.getLine(info) as Clip
                clip.open(format, pcmBytes, 0, pcmBytes.size)
                clip
            }.getOrNull()
        }
    }

    actual fun warmUp() {
        executor.execute {
            runCatching {
                normalPool
                accentPool
            }
        }
    }

    actual fun estimatedOutputLatencyMs(): Int = 20

    actual fun supportsHaptics(): Boolean = false

    actual fun playHaptic(accent: Boolean) {
        // Desktop hardware has no standard tactile beat actuator.
    }

    actual fun playTick(accent: Boolean) {
        executor.execute {
            runCatching {
                val pool = if (accent) accentPool else normalPool
                val idx = (if (accent) accentIdx else normalIdx).getAndIncrement()
                val clip = pool[Math.floorMod(idx, pool.size)] ?: return@runCatching
                if (clip.isRunning) {
                    clip.stop()
                }
                clip.framePosition = 0
                clip.start()
            }
        }
    }
}
