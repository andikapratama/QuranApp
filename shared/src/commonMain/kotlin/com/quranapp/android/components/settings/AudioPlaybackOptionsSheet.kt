package com.quranapp.android.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.components.player.dialogs.AudioEndBehaviourSheet
import com.quranapp.android.components.player.dialogs.AudioOptionsSheet
import com.quranapp.android.components.player.dialogs.PlaybackSpeedSheet
import com.quranapp.android.components.player.dialogs.RepeatOptionsSheet
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.audioBothArabicTranslation
import com.quranapp.android.generated.resources.audioOnlyArabic
import com.quranapp.android.generated.resources.audioOnlyTranslation
import com.quranapp.android.generated.resources.audioOption
import com.quranapp.android.generated.resources.dr_icon_settings
import com.quranapp.android.generated.resources.ic_repeat
import com.quranapp.android.generated.resources.icon_playback_speed
import com.quranapp.android.generated.resources.nTimes
import com.quranapp.android.generated.resources.once
import com.quranapp.android.generated.resources.playNextSurah
import com.quranapp.android.generated.resources.playbackCount
import com.quranapp.android.generated.resources.playbackSpeed
import com.quranapp.android.generated.resources.repeatCurrentSurah
import com.quranapp.android.generated.resources.settings_audio_playback_title
import com.quranapp.android.generated.resources.stopPlayback
import com.quranapp.android.generated.resources.twice
import com.quranapp.android.generated.resources.whenChapterEnds
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.preferences.RecitationPreferences
import com.quranapp.android.utils.mediaplayer.AudioEndBehaviour
import com.quranapp.android.utils.mediaplayer.AudioOption
import com.quranapp.android.utils.mediaplayer.RecitationController
import org.jetbrains.compose.resources.stringResource

@Composable
fun audioPlaybackSummary(): String {
    val appLocale = LocalAppLocale.current
    val speed = RecitationPreferences.observeSpeed()
    val repeatCount = RecitationPreferences.observeRepeatCount()
    val endBehaviour = RecitationPreferences.observeAudioEndBehaviour()

    val speedLabel = appLocale.format("%.1fx", speed)
    val repeatLabel = repeatCountLabel(repeatCount)
    val endLabel = audioEndBehaviourLabel(endBehaviour)
    return "$speedLabel · $repeatLabel · $endLabel"
}

@Composable
fun AudioPlaybackOptionsSheet(
    controller: RecitationController,
    isOpen: Boolean,
    onDismiss: () -> Unit,
) {
    val appLocale = LocalAppLocale.current
    val speed = RecitationPreferences.observeSpeed()
    val repeatCount = RecitationPreferences.observeRepeatCount()
    val endBehaviour = RecitationPreferences.observeAudioEndBehaviour()
    val audioOption = RecitationPreferences.observeAudioOption()

    var showSpeedSheet by rememberSaveable { mutableStateOf(false) }
    var showRepeatSheet by rememberSaveable { mutableStateOf(false) }
    var showEndSheet by rememberSaveable { mutableStateOf(false) }
    var showAudioOptionSheet by rememberSaveable { mutableStateOf(false) }

    BottomSheet(
        isOpen = isOpen,
        onDismiss = onDismiss,
        icon = Res.drawable.icon_playback_speed,
        title = stringResource(Res.string.settings_audio_playback_title),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
                .padding(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SettingsItem(
                title = Res.string.playbackSpeed,
                subtitleStr = appLocale.format("%.1fx", speed),
                icon = Res.drawable.icon_playback_speed,
            ) { showSpeedSheet = true }

            SettingsItem(
                title = Res.string.playbackCount,
                subtitleStr = repeatCountLabel(repeatCount),
                icon = Res.drawable.ic_repeat,
            ) { showRepeatSheet = true }

            SettingsItem(
                title = Res.string.whenChapterEnds,
                subtitleStr = audioEndBehaviourLabel(endBehaviour),
                icon = Res.drawable.dr_icon_settings,
            ) { showEndSheet = true }

            SettingsItem(
                title = Res.string.audioOption,
                subtitleStr = audioOptionLabel(audioOption),
                icon = Res.drawable.dr_icon_settings,
            ) { showAudioOptionSheet = true }
        }
    }

    PlaybackSpeedSheet(
        controller = controller,
        isOpen = showSpeedSheet,
        onClose = { showSpeedSheet = false },
    )

    RepeatOptionsSheet(
        controller = controller,
        isOpen = showRepeatSheet,
        onClose = { showRepeatSheet = false },
    )

    AudioEndBehaviourSheet(
        controller = controller,
        isOpen = showEndSheet,
        onClose = { showEndSheet = false },
    )

    AudioOptionsSheet(
        controller = controller,
        isOpen = showAudioOptionSheet,
        onClose = { showAudioOptionSheet = false },
    )
}

@Composable
private fun repeatCountLabel(repeatCount: Int): String = when (repeatCount) {
    0 -> stringResource(Res.string.once)
    1 -> stringResource(Res.string.twice)
    else -> stringResource(Res.string.nTimes, repeatCount + 1)
}

@Composable
private fun audioEndBehaviourLabel(option: AudioEndBehaviour): String = when (option) {
    AudioEndBehaviour.STOP_PLAYBACK -> stringResource(Res.string.stopPlayback)
    AudioEndBehaviour.NEXT_CHAPTER -> stringResource(Res.string.playNextSurah)
    AudioEndBehaviour.REPEAT_CHAPTER -> stringResource(Res.string.repeatCurrentSurah)
}

@Composable
private fun audioOptionLabel(option: AudioOption): String = when (option) {
    AudioOption.ONLY_QURAN -> stringResource(Res.string.audioOnlyArabic)
    AudioOption.ONLY_TRANSLATION -> stringResource(Res.string.audioOnlyTranslation)
    AudioOption.BOTH -> stringResource(Res.string.audioBothArabicTranslation)
}
