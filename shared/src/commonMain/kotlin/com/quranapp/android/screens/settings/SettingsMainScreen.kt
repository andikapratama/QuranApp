package com.quranapp.android.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.common.SwitchItem
import com.quranapp.android.components.player.dialogs.ReciterSelectorSheet
import com.quranapp.android.components.reader.guided.colorVisionModeTitle
import com.quranapp.android.components.reader.guided.presetShortLabel
import com.quranapp.android.components.settings.AudioPlaybackOptionsSheet
import com.quranapp.android.components.settings.ListItemCategoryLabel
import com.quranapp.android.components.settings.SettingsItem
import com.quranapp.android.components.settings.SimpleLettersSheet
import com.quranapp.android.components.settings.TextSizeSheet
import com.quranapp.android.components.settings.audioPlaybackSummary
import com.quranapp.android.components.settings.ligatureConfigStatusLabel
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.advanced_settings
import com.quranapp.android.generated.resources.appearance
import com.quranapp.android.generated.resources.cloudSyncGoogleDrive
import com.quranapp.android.generated.resources.dr_icon_download
import com.quranapp.android.generated.resources.dr_icon_help
import com.quranapp.android.generated.resources.dr_icon_info
import com.quranapp.android.generated.resources.dr_icon_language
import com.quranapp.android.generated.resources.ic_reading_flow
import com.quranapp.android.generated.resources.dr_icon_quran_script
import com.quranapp.android.generated.resources.dr_icon_theme
import com.quranapp.android.generated.resources.dr_icon_translations
import com.quranapp.android.generated.resources.guided_preview_arabic_digits
import com.quranapp.android.generated.resources.guided_preview_latin_digits
import com.quranapp.android.generated.resources.ic_auto_backup
import com.quranapp.android.generated.resources.ic_book_open_text
import com.quranapp.android.generated.resources.ic_mic
import com.quranapp.android.generated.resources.ic_verse_end
import com.quranapp.android.generated.resources.ic_wrench
import com.quranapp.android.generated.resources.icon_clean
import com.quranapp.android.generated.resources.icon_font_size
import com.quranapp.android.generated.resources.icon_import_export
import com.quranapp.android.generated.resources.icon_playback_speed
import com.quranapp.android.generated.resources.labelArabic
import com.quranapp.android.generated.resources.labelTranslation
import com.quranapp.android.generated.resources.msgKeepScreenOnWhileReading
import com.quranapp.android.generated.resources.settings_app_guide_sub
import com.quranapp.android.generated.resources.settings_app_guide_title
import com.quranapp.android.generated.resources.settings_audio_playback_title
import com.quranapp.android.generated.resources.settings_cloud_sync_connected
import com.quranapp.android.generated.resources.settings_cloud_sync_connected_email
import com.quranapp.android.generated.resources.settings_cloud_sync_desc
import com.quranapp.android.generated.resources.reader_show_juz_hizb_dividers_sub
import com.quranapp.android.generated.resources.reader_show_juz_hizb_dividers_title
import com.quranapp.android.generated.resources.settings_disable_ligatures_title
import com.quranapp.android.generated.resources.settings_guided_assist_title
import com.quranapp.android.generated.resources.settings_offline_recitations
import com.quranapp.android.generated.resources.settings_section_appearance
import com.quranapp.android.generated.resources.settings_section_audio
import com.quranapp.android.generated.resources.settings_section_data
import com.quranapp.android.generated.resources.settings_section_reading
import com.quranapp.android.generated.resources.settings_section_study
import com.quranapp.android.generated.resources.settings_verse_numbers_desc
import com.quranapp.android.generated.resources.settings_verse_numbers_title
import com.quranapp.android.generated.resources.settings_wbw_study_desc
import com.quranapp.android.generated.resources.strLabelSelectedCount
import com.quranapp.android.generated.resources.strLabelSystemDefault
import com.quranapp.android.generated.resources.strTitleAboutUs
import com.quranapp.android.generated.resources.strTitleAppLanguage
import com.quranapp.android.generated.resources.strTitleSelectReciter
import com.quranapp.android.generated.resources.strTitleSettings
import com.quranapp.android.generated.resources.strTitleTafsir
import com.quranapp.android.generated.resources.strTitleTranslations
import com.quranapp.android.generated.resources.textSizes
import com.quranapp.android.generated.resources.titleExportData
import com.quranapp.android.generated.resources.titleKeepScreenOnWhileReading
import com.quranapp.android.generated.resources.titleStorageCleanup
import com.quranapp.android.generated.resources.wordByWord
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.locale.appLanguageOptions
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.preferences.RecitationPreferences
import com.quranapp.android.reader.guided.GuidedColorVisionMode
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.sync.CloudSyncPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.observeThemeMode
import com.quranapp.android.utils.app.FeatureBadgeManager
import com.quranapp.android.utils.app.FeatureNode
import com.quranapp.android.utils.mediaplayer.RecitationModelManager
import com.quranapp.android.utils.reader.ReaderTextSizeUtils
import com.quranapp.android.utils.tafsir.TafsirManager
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsMainScreen() {
    val navController = LocalSettingsNavController.current
    val coroutineScope = rememberCoroutineScope()
    val appLocale = LocalAppLocale.current
    val badgeState by FeatureBadgeManager.state.collectAsState()
    val audioController = remember { Platform.audio.controller }

    var showTextSizesSheet by rememberSaveable { mutableStateOf(false) }
    var showSimpleLettersSheet by rememberSaveable { mutableStateOf(false) }
    var showReciterSheet by rememberSaveable { mutableStateOf(false) }
    var showPlaybackOptionsSheet by rememberSaveable { mutableStateOf(false) }

    val guidedConfig = GuidedReadingPreferences.observeConfig()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()

    val systemDefaultName = stringResource(Res.string.strLabelSystemDefault)
    val selectedLanguage = remember(appLocale, systemDefaultName) {
        val selected = appLanguageOptions.firstOrNull { it.tag == appLocale.storedTag }
        when {
            selected == null -> ""
            selected.systemDefault -> systemDefaultName
            else -> selected.nativeName
        }
    }

    val slugs = ReaderPreferences.observeTranslations()
    val tafsirId = ReaderPreferences.observeTafsirId()
    val selectedTafsirName by produceState("", tafsirId) {
        tafsirId?.let {
            TafsirManager.prepare(false) {
                value = TafsirManager.getModel(tafsirId)?.name ?: ""
            }
        }
    }

    val reciterId = RecitationPreferences.observeReciterId()
    val selectedReciterName by produceState("", reciterId) {
        value = runCatching {
            RecitationModelManager.getSelectedQuranModel()?.getReciterName().orEmpty()
        }.getOrDefault("")
    }

    val arabicTextSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val translationTextSizeMult = ReaderPreferences.observeTranlationTextSizeMultiplier()
    val cloudSyncConnected = CloudSyncPreferences.observeConnected()
    val cloudSyncEmail = CloudSyncPreferences.observeAccountEmail()
    val themeModeLabel = stringResource(ThemeUtils.resolveThemeModeLabel(ThemeUtils.observeThemeMode()))
    val colorVisionMode = guidedConfig.colorVisionMode
    val appearanceSubtitle = if (colorVisionMode == GuidedColorVisionMode.DEFAULT) {
        themeModeLabel
    } else {
        "$themeModeLabel · ${colorVisionModeTitle(colorVisionMode)}"
    }

    val isDark = ThemeUtils.observeDarkTheme()

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            AppBar(
                title = stringResource(Res.string.strTitleSettings),
                bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
                shadowElevation = if (isDark) 4.dp else 1.dp,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues.withoutBottom())
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 16.dp,
                    bottom = 120.dp + paddingValues.calculateBottomPadding(),
                ),
        ) {
            // 1. Reading
            ListItemCategoryLabel(title = stringResource(Res.string.settings_section_reading))

            SettingsItem(
                title = Res.string.settings_guided_assist_title,
                icon = Res.drawable.ic_reading_flow,
                subtitleStr = presetShortLabel(guidedConfig.preset),
            ) { navController.navigate(SettingRoutes.GUIDED_ASSIST) }

            SettingsItem(
                title = Res.string.textSizes,
                icon = Res.drawable.icon_font_size,
                subtitleStr = appLocale.format(
                    $$"%1$s: %2$d%%, %3$s: %4$d%%",
                    stringResource(Res.string.labelArabic),
                    ReaderTextSizeUtils.calculateProgressText(arabicTextSizeMult),
                    stringResource(Res.string.labelTranslation),
                    ReaderTextSizeUtils.calculateProgressText(translationTextSizeMult),
                ),
            ) { showTextSizesSheet = true }

            SettingsItem(
                title = Res.string.settings_disable_ligatures_title,
                icon = Res.drawable.dr_icon_quran_script,
                subtitleStr = ligatureConfigStatusLabel(ligatureConfig),
            ) { showSimpleLettersSheet = true }

            VerseNumberStyleInlineSelector(
                useLatinDigits = guidedConfig.useLatinVerseNumbers,
                onSelect = { useLatin ->
                    coroutineScope.launch {
                        GuidedReadingPreferences.setUseLatinVerseNumbers(useLatin)
                    }
                },
            )

            SwitchItem(
                title = Res.string.reader_show_juz_hizb_dividers_title,
                subtitle = Res.string.reader_show_juz_hizb_dividers_sub,
                checked = ReaderPreferences.observeShowJuzHizbDividers(),
            ) {
                coroutineScope.launch {
                    ReaderPreferences.setShowJuzHizbDividers(it)
                }
            }

            SwitchItem(
                title = Res.string.titleKeepScreenOnWhileReading,
                subtitle = Res.string.msgKeepScreenOnWhileReading,
                checked = ReaderPreferences.observeKeepScreenOn(),
            ) {
                coroutineScope.launch {
                    ReaderPreferences.setKeepScreenOn(it)
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = colorScheme.outlineVariant.copy(alpha = 0.45f),
            )

            // 2. Study & Reference
            ListItemCategoryLabel(title = stringResource(Res.string.settings_section_study))

            SettingsItem(
                title = Res.string.strTitleTranslations,
                icon = Res.drawable.dr_icon_translations,
                subtitleStr = stringResource(Res.string.strLabelSelectedCount, slugs.size),
            ) { navController.navigate(SettingRoutes.TRANSLATIONS) }

            SettingsItem(
                title = Res.string.strTitleTafsir,
                icon = Res.drawable.ic_book_open_text,
                subtitleStr = selectedTafsirName,
                showBadge = badgeState.shouldShow(FeatureNode.TAFSIRS),
            ) { navController.navigate(SettingRoutes.TAFSIR) }

            SettingsItem(
                title = Res.string.wordByWord,
                subtitle = Res.string.settings_wbw_study_desc,
                icon = Res.drawable.ic_verse_end,
            ) { navController.navigate(SettingRoutes.WWB) }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = colorScheme.outlineVariant.copy(alpha = 0.45f),
            )

            // 3. Audio & Recitation
            ListItemCategoryLabel(title = stringResource(Res.string.settings_section_audio))

            SettingsItem(
                title = Res.string.strTitleSelectReciter,
                subtitleStr = selectedReciterName.ifBlank { null },
                icon = Res.drawable.ic_mic,
            ) { showReciterSheet = true }

            SettingsItem(
                title = Res.string.settings_audio_playback_title,
                subtitleStr = audioPlaybackSummary(),
                icon = Res.drawable.icon_playback_speed,
            ) { showPlaybackOptionsSheet = true }

            SettingsItem(
                title = Res.string.settings_offline_recitations,
                icon = Res.drawable.dr_icon_download,
            ) { navController.navigate(SettingRoutes.RECITATION_DOWNLOAD) }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = colorScheme.outlineVariant.copy(alpha = 0.45f),
            )

            // 4. Appearance & Language
            ListItemCategoryLabel(title = stringResource(Res.string.settings_section_appearance))

            SettingsItem(
                title = Res.string.appearance,
                subtitleStr = appearanceSubtitle,
                icon = Res.drawable.dr_icon_theme,
                showBadge = badgeState.shouldShow(FeatureNode.APPEARANCE),
            ) { navController.navigate(SettingRoutes.APPEARANCE) }

            SettingsItem(
                title = Res.string.strTitleAppLanguage,
                subtitleStr = selectedLanguage,
                icon = Res.drawable.dr_icon_language,
                showBadge = badgeState.shouldShow(FeatureNode.APP_LANGUAGE),
            ) { navController.navigate(SettingRoutes.LANGUAGE) }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = colorScheme.outlineVariant.copy(alpha = 0.45f),
            )

            // 5. Data, Storage & System
            ListItemCategoryLabel(title = stringResource(Res.string.settings_section_data))

            SettingsItem(
                title = Res.string.cloudSyncGoogleDrive,
                subtitleStr = if (cloudSyncConnected) {
                    if (cloudSyncEmail.isNotBlank()) {
                        stringResource(Res.string.settings_cloud_sync_connected_email, cloudSyncEmail)
                    } else {
                        stringResource(Res.string.settings_cloud_sync_connected)
                    }
                } else {
                    stringResource(Res.string.settings_cloud_sync_desc)
                },
                icon = Res.drawable.ic_auto_backup,
            ) { navController.navigate(SettingRoutes.CLOUD_SYNC) }

            SettingsItem(
                title = Res.string.titleExportData,
                icon = Res.drawable.icon_import_export,
            ) { Platform.navigator.navigate(AppRoute.Screen(AppRoutes.EXPORT_IMPORT)) }

            SettingsItem(
                title = Res.string.titleStorageCleanup,
                icon = Res.drawable.icon_clean,
            ) { Platform.navigator.navigate(AppRoute.Screen(AppRoutes.STORAGE_CLEANUP)) }

            SettingsItem(
                title = Res.string.advanced_settings,
                icon = Res.drawable.ic_wrench,
            ) { navController.navigate(SettingRoutes.ADVANCED_SETTINGS) }

            SettingsItem(
                title = Res.string.settings_app_guide_title,
                subtitle = Res.string.settings_app_guide_sub,
                icon = Res.drawable.dr_icon_help,
            ) { navController.navigate(SettingRoutes.ONBOARDING) }

            SettingsItem(
                title = Res.string.strTitleAboutUs,
                icon = Res.drawable.dr_icon_info,
            ) { Platform.navigator.navigate(AppRoute.Screen(AppRoutes.ABOUT)) }

            TextSizeSheet(isOpen = showTextSizesSheet) {
                showTextSizesSheet = false
            }

            SimpleLettersSheet(
                isOpen = showSimpleLettersSheet,
                onDismiss = { showSimpleLettersSheet = false },
            )

            ReciterSelectorSheet(
                controller = audioController,
                isOpen = showReciterSheet,
                onClose = { showReciterSheet = false },
            )

            AudioPlaybackOptionsSheet(
                controller = audioController,
                isOpen = showPlaybackOptionsSheet,
                onDismiss = { showPlaybackOptionsSheet = false },
            )
        }
        }
    }
}

@Composable
private fun VerseNumberStyleInlineSelector(
    useLatinDigits: Boolean,
    onSelect: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.surfaceContainerLow)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(Res.string.settings_verse_numbers_title),
                style = typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface,
            )
            Text(
                text = stringResource(Res.string.settings_verse_numbers_desc),
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }

        val options = listOf(
            false to stringResource(Res.string.guided_preview_arabic_digits),
            true to stringResource(Res.string.guided_preview_latin_digits),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { (isLatin, label) ->
                val selected = useLatinDigits == isLatin
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shapes.medium)
                        .clickable { onSelect(isLatin) },
                    shape = shapes.medium,
                    color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (selected) colorScheme.primary else colorScheme.outlineVariant,
                    ),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
