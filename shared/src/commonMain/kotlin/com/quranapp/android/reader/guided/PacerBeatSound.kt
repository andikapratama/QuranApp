package com.quranapp.android.reader.guided

/**
 * Lightweight synthesized wooden percussion "tock" sound for the Guided Beat Pacer.
 * Uses short in-memory PCM waveforms with zero bundled audio files and never steals
 * audio focus from Quran recitation playback.
 */
expect object PacerBeatSound {
    /**
     * Plays a soft wooden beat tick.
     * @param accent true for beat 1 of a Madd or Ghunnah hold (slightly brighter pitch),
     *               false for regular beats.
     */
    fun playTick(accent: Boolean = false)
}

/**
 * Shared PCM synthesizer generating a warm, short wooden-block "tock" (16-bit mono PCM).
 */
internal object PacerTickWaveform {
    const val SAMPLE_RATE = 22050

    fun generateMonoPcm16(accent: Boolean): ShortArray {
        val durationMs = if (accent) 24 else 20
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        val baseFreq = if (accent) 960.0 else 720.0
        val overtoneFreq = baseFreq * 1.52
        val attackSamples = (SAMPLE_RATE * 0.0014).coerceAtLeast(1.0)
        val decayTau = if (accent) 0.0058 else 0.0046
        val amplitude = if (accent) 0.28 else 0.22

        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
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
