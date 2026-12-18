package com.quranapp.android.platform.mediaplayer

import com.quranapp.android.platform.Platform
import com.quranapp.android.utils.mediaplayer.RecitationController
import com.quranapp.android.utils.mediaplayer.WbwAudioRepository
import java.io.File

class DesktopMediaPlayer(
    cacheRoot: File,
) : MediaPlayer {
    private val cacheManager = DesktopMediaCacheManager(cacheRoot)
    private val wbwPlayer by lazy { DesktopAudioPlayer(cacheManager) }

    override val controller: RecitationController by lazy {
        DesktopRecitationController(cacheManager)
    }

    override val cache: MediaCacheManager = cacheManager

    override fun createPlayer(config: AudioPlayerConfig): AudioPlayer {
        return DesktopAudioPlayer(cacheManager)
    }

    override suspend fun playWbwWord(
        chapterNo: Int,
        verseNo: Int,
        wordIndex: Int,
    ): WbwAudioPlayResult {
        if (!Platform.networkMonitor.isConnected) {
            return WbwAudioPlayResult.NoInternet
        }
        val url = WbwAudioRepository.prepareOneOffWordAudioUrl(chapterNo, verseNo, wordIndex)
            ?: return WbwAudioPlayResult.InvalidTiming

        return try {
            wbwPlayer.setSource(
                AudioClip(
                    id = "wbw_${chapterNo}_${verseNo}_${wordIndex}",
                    uri = url,
                ),
            )
            wbwPlayer.play()
            WbwAudioPlayResult.Success
        } catch (_: Throwable) {
            WbwAudioPlayResult.Unknown
        }
    }

    override suspend fun warmUpWbwAudio() = Unit
}
