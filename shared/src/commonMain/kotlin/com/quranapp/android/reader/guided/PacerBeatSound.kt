package com.quranapp.android.reader.guided

/**
 * Lightweight synthesized wooden percussion "tock" sound for the Guided Beat Pacer.
 * Uses short in-memory PCM waveforms generated at the platform's native output sample rate
 * with zero bundled audio files and never steals audio focus from Quran recitation playback.
 */
expect object PacerBeatSound {
    /** Pre-warms native audio buffers off the UI thread so beat 1 fires with minimal jitter. */
    fun warmUp()

    /**
     * Automatic platform estimate of audio output latency in milliseconds (e.g., speaker/wired
     * buffer delay vs. Bluetooth A2DP delay). Used by the pacer clock to fire ticks ahead of
     * visual contact so sound and bounce impact align naturally.
     */
    fun estimatedOutputLatencyMs(): Int

    /**
     * Plays a soft wooden beat tick.
     * @param accent true for beat 1 of a Madd or Ghunnah hold (slightly brighter pitch),
     *               false for regular beats.
     */
    fun playTick(accent: Boolean = false)

    /** True on devices with a haptic actuator (phones/tablets) so the silent haptic toggle can be shown. */
    fun supportsHaptics(): Boolean

    /**
     * Plays a subtle tactile haptic beat pulse for silent masjid/quiet-room pacing.
     * @param accent true for Madd/Ghunnah hold starts or Qalqalah bounces (crisp click),
     *               false for regular syllable beats (light tick).
     */
    fun playHaptic(accent: Boolean = false)
}

/**
 * Computes the look-ahead beat position used to trigger audio ticks ahead of the visual
 * bounce landing by [latencyMs], keeping sound and visual impact synchronized automatically.
 */
internal fun computePacerAudioBeat(
    visualBeat: Float,
    totalBeats: Float,
    beatMs: Int,
    latencyMs: Int,
    isLooping: Boolean,
): Float? {
    val safeBeatMs = beatMs.coerceAtLeast(100).toFloat()
    val safeTotal = totalBeats.coerceAtLeast(0.1f)
    val leadBeats = (latencyMs.coerceAtLeast(0).toFloat() / safeBeatMs).coerceIn(0f, 0.85f)
    val raw = visualBeat + leadBeats
    return if (isLooping) {
        ((raw % safeTotal) + safeTotal) % safeTotal
    } else if (raw < safeTotal) {
        raw
    } else {
        null
    }
}

/**
 * Shared PCM synthesizer generating a warm, short wooden-block "tock" (16-bit mono PCM).
 */
internal object PacerTickWaveform {
    const val DEFAULT_SAMPLE_RATE = 48_000

    fun generateMonoPcm16(
        accent: Boolean,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
    ): ShortArray {
        val sr = sampleRate.coerceIn(16_000, 96_000)
        val durationMs = if (accent) 24 else 20
        val count = (sr * durationMs) / 1000
        val out = ShortArray(count)
        val baseFreq = if (accent) 960.0 else 720.0
        val overtoneFreq = baseFreq * 1.52
        val attackSamples = (sr * 0.0014).coerceAtLeast(1.0)
        val decayTau = if (accent) 0.0058 else 0.0046
        val amplitude = if (accent) 0.28 else 0.22

        for (i in 0 until count) {
            val t = i.toDouble() / sr
            val attack = (i / attackSamples).coerceAtMost(1.0)
            val env = attack * kotlin.math.exp(-t / decayTau)
            // Slight downward pitch bend gives an organic wooden "tock" instead of a sine beep
            val pitchDrop = 1.0 - 0.14 * (t / (durationMs / 1000.0))
            val s1 = kotlin.math.sin(2.0 * kotlin.math.PI * baseFreq * pitchDrop * t)
            val s2 = 0.28 * kotlin.math.sin(2.0 * kotlin.math.PI * overtoneFreq * pitchDrop * t)
            val sample = ((s1 + s2) * env * amplitude).coerceIn(-0.95, 0.95)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    fun toLittleEndianBytes(samples: ShortArray): ByteArray {
        val bytes = ByteArray(samples.size * 2)
        for (i in samples.indices) {
            val v = samples[i].toInt()
            bytes[i * 2] = (v and 0xFF).toByte()
            bytes[i * 2 + 1] = ((v ushr 8) and 0xFF).toByte()
        }
        return bytes
    }
}
