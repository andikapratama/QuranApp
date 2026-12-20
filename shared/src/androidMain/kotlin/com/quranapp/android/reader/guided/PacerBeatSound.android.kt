package com.quranapp.android.reader.guided

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

actual object PacerBeatSound {
    private val normalPcm by lazy { PacerTickWaveform.generateMonoPcm16(accent = false) }
    private val accentPcm by lazy { PacerTickWaveform.generateMonoPcm16(accent = true) }

    private const val POOL_SIZE = 3
    private val normalPool: Array<AudioTrack?> by lazy { createPool(normalPcm) }
    private val accentPool: Array<AudioTrack?> by lazy { createPool(accentPcm) }
    private val normalIdx = AtomicInteger(0)
    private val accentIdx = AtomicInteger(0)

    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "GuidedPacerTick").apply { isDaemon = true }
    }

    private fun createPool(pcm: ShortArray): Array<AudioTrack?> {
        val byteLen = pcm.size * 2
        return Array(POOL_SIZE) {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(PacerTickWaveform.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteLen)
                    .build()
                track.write(pcm, 0, pcm.size)
                track
            }.getOrNull()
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
