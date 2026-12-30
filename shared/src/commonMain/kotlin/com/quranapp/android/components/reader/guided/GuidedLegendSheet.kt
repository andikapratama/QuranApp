package com.quranapp.android.components.reader.guided

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.components.reader.LocalReaderWordFlight
import com.quranapp.android.components.common.MissingResourceBanner
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_download
import com.quranapp.android.generated.resources.remedy_download_audio
import com.quranapp.android.generated.resources.strLabelRetry
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.generated.resources.dr_icon_help
import com.quranapp.android.generated.resources.guided_legend_audio_unavailable
import com.quranapp.android.generated.resources.guided_legend_open_tour_sub
import com.quranapp.android.generated.resources.guided_legend_open_tour_title
import com.quranapp.android.generated.resources.guided_legend_change_assist
import com.quranapp.android.generated.resources.guided_legend_color_key_title
import com.quranapp.android.generated.resources.guided_legend_faded_letter_desc
import com.quranapp.android.generated.resources.guided_legend_faded_letter_title
import com.quranapp.android.generated.resources.guided_legend_faded_stop_desc
import com.quranapp.android.generated.resources.guided_legend_faded_stop_title
import com.quranapp.android.generated.resources.guided_legend_faded_tanwin_desc
import com.quranapp.android.generated.resources.guided_legend_faded_tanwin_title
import com.quranapp.android.generated.resources.guided_legend_filter_all
import com.quranapp.android.generated.resources.guided_legend_filter_colors
import com.quranapp.android.generated.resources.guided_legend_filter_faded
import com.quranapp.android.generated.resources.guided_legend_filter_stops
import com.quranapp.android.generated.resources.guided_legend_ghunnah_desc
import com.quranapp.android.generated.resources.guided_legend_ghunnah_title
import com.quranapp.android.generated.resources.guided_legend_helper_vowel_desc
import com.quranapp.android.generated.resources.guided_legend_helper_vowel_title
import com.quranapp.android.generated.resources.guided_legend_key_flow
import com.quranapp.android.generated.resources.guided_legend_key_ghunnah
import com.quranapp.android.generated.resources.guided_legend_key_madd6
import com.quranapp.android.generated.resources.guided_legend_key_pause
import com.quranapp.android.generated.resources.guided_legend_key_qalqalah
import com.quranapp.android.generated.resources.guided_legend_key_rare
import com.quranapp.android.generated.resources.guided_legend_madd6_desc
import com.quranapp.android.generated.resources.guided_legend_madd6_title
import com.quranapp.android.generated.resources.guided_legend_nun_wiqayah_desc
import com.quranapp.android.generated.resources.guided_legend_nun_wiqayah_title
import com.quranapp.android.generated.resources.guided_legend_off_badge
import com.quranapp.android.generated.resources.guided_legend_palette_bar
import com.quranapp.android.generated.resources.guided_legend_play_sample
import com.quranapp.android.generated.resources.guided_legend_qalqalah_desc
import com.quranapp.android.generated.resources.guided_legend_qalqalah_title
import com.quranapp.android.generated.resources.guided_legend_rare_desc
import com.quranapp.android.generated.resources.guided_legend_rare_title
import com.quranapp.android.generated.resources.guided_legend_sec_colors
import com.quranapp.android.generated.resources.guided_legend_sec_faded
import com.quranapp.android.generated.resources.guided_legend_sec_stops
import com.quranapp.android.generated.resources.guided_legend_std_jim_desc
import com.quranapp.android.generated.resources.guided_legend_std_jim_title
import com.quranapp.android.generated.resources.guided_legend_std_la_desc
import com.quranapp.android.generated.resources.guided_legend_std_la_title
import com.quranapp.android.generated.resources.guided_legend_std_mim_desc
import com.quranapp.android.generated.resources.guided_legend_std_mim_title
import com.quranapp.android.generated.resources.guided_legend_std_muanaqah_desc
import com.quranapp.android.generated.resources.guided_legend_std_muanaqah_title
import com.quranapp.android.generated.resources.guided_legend_std_note
import com.quranapp.android.generated.resources.guided_legend_std_qila_desc
import com.quranapp.android.generated.resources.guided_legend_std_qila_title
import com.quranapp.android.generated.resources.guided_legend_std_saktah_desc
import com.quranapp.android.generated.resources.guided_legend_std_saktah_title
import com.quranapp.android.generated.resources.guided_legend_std_shila_desc
import com.quranapp.android.generated.resources.guided_legend_std_shila_title
import com.quranapp.android.generated.resources.guided_legend_stop_flow_desc
import com.quranapp.android.generated.resources.guided_legend_stop_flow_title
import com.quranapp.android.generated.resources.guided_legend_stop_muanaqah_desc
import com.quranapp.android.generated.resources.guided_legend_stop_muanaqah_title
import com.quranapp.android.generated.resources.guided_legend_stop_optional_desc
import com.quranapp.android.generated.resources.guided_legend_stop_optional_title
import com.quranapp.android.generated.resources.guided_legend_stop_pause_desc
import com.quranapp.android.generated.resources.guided_legend_stop_pause_title
import com.quranapp.android.generated.resources.guided_legend_stop_sajdah_desc
import com.quranapp.android.generated.resources.guided_legend_stop_sajdah_title
import com.quranapp.android.generated.resources.guided_legend_stop_saktah_desc
import com.quranapp.android.generated.resources.guided_legend_stop_saktah_title
import com.quranapp.android.generated.resources.guided_legend_stop_sample
import com.quranapp.android.generated.resources.guided_legend_subtitle
import com.quranapp.android.generated.resources.guided_legend_tap_tip
import com.quranapp.android.generated.resources.guided_legend_title
import com.quranapp.android.generated.resources.guided_open_arrow
import com.quranapp.android.generated.resources.guided_tajweed_banner_sub
import com.quranapp.android.generated.resources.guided_tajweed_banner_title
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedAyah
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedSemanticPalette
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.reader.guided.WaqafLevel
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private enum class LegendFilter {
    ALL,
    COLORS,
    STOPS,
    FADED,
}

internal data class LegendAudioSample(
    val id: String,
    val surahNo: Int,
    val ayahNo: Int,
    /**
     * Optional token substring(s) matching the start/end `GuidedWord.displayText` in the
     * analyzed MSI ayah. When null, plays the entire short ayah.
     */
    val startTokenMatch: String? = null,
    val endTokenMatch: String? = null,
) {
    val refLabel: String get() = "$surahNo:$ayahNo"
}

internal object LegendAudioSamples {
    val GHUNNAH = LegendAudioSample("ghunnah", 108, 1, "اِنَّآ")
    val QALQALAH = LegendAudioSample("qalqalah", 96, 1, "اِقْرَأْ")
    val MADD6 = LegendAudioSample("madd6", 1, 7, "الضَّاۤلِّيْنَ")
    val RARE_GHARIB = LegendAudioSample("rare_gharib", 11, 41, "مَجْر")

    val STOP_PAUSE = LegendAudioSample("stop_pause", 15, 79)
    val STOP_FLOW = LegendAudioSample("stop_flow", 23, 67)
    val STOP_OPTIONAL = LegendAudioSample("stop_optional", 70, 15)
    val STOP_JIM = LegendAudioSample("stop_jim", 11, 122)
    val STOP_SHILA = LegendAudioSample("stop_shila", 77, 23)
    val STOP_SAKTAH = LegendAudioSample("stop_saktah", 75, 27)
    val STOP_MUANAQAH = LegendAudioSample("stop_muanaqah", 2, 2)
    val STOP_SAJDAH = LegendAudioSample("stop_sajdah", 96, 19)

    val FADED_LETTER = LegendAudioSample("faded_letter", 1, 6, "اِهْدِنَا", "الصِّرَاطَ")
    val FADED_STOP = LegendAudioSample("faded_stop", 101, 1)
    val FADED_TANWIN = LegendAudioSample("faded_tanwin", 78, 6, "مِهٰدًا")
    val HELPER_VOWEL = LegendAudioSample("helper_vowel", 1, 6, "اِهْدِنَا")
    val NUN_WIQAYAH = LegendAudioSample("nun_wiqayah", 53, 50, "عَادًا", "الْاُوْلٰى")
}

internal fun resolveWordIndicesForSample(
    surahNo: Int,
    ayahNo: Int,
    msiAyahText: String,
    startTokenMatch: String,
    endTokenMatch: String? = null,
): Triple<Int, Int, Int>? {
    val words = GuidedReadingEngine.analyzeAyah(
        surahNo = surahNo,
        ayahNo = ayahNo,
        msiText = msiAyahText,
        config = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY),
    ).chunks.flatMap { it.words }
    if (words.isEmpty()) return null

    val startIdx = words.indexOfFirst { it.displayText.contains(startTokenMatch) }
    if (startIdx < 0) return null

    val endIdx = if (endTokenMatch != null) {
        val found = words.indexOfFirst { it.displayText.contains(endTokenMatch) }
        if (found >= startIdx) found else startIdx
    } else {
        startIdx
    }
    return Triple(startIdx, endIdx, words.size)
}

/**
 * Glanceable, live-rendered Guided Reading Legend lookup sheet with real Qari audio samples.
 *
 * Every visual sample uses the exact same live LPMQ word renderer, Waqaf icon badges,
 * active Color Vision palette, light/dark theme, and ligature settings as the reader itself,
 * paired with a 1-tap audio clip from the user's selected reciter.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuidedLegendSheet(
    isOpen: Boolean,
    config: GuidedReadingConfig,
    onDismiss: () -> Unit,
    onOpenAssist: () -> Unit,
) {
    if (!isOpen) return

    val isDark = ThemeUtils.observeDarkTheme()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val lpmqFont = com.quranapp.android.theme.rememberLpmqFontFamily()
    val sharedTextMeasurer = rememberTextMeasurer(cacheSize = 128)
    val ligatureFeatures = remember(ligatureConfig) { arabicFontFeatureSettings(ligatureConfig) }
    val palette = remember(config.colorVisionMode, isDark) {
        config.colorVisionMode.palette(isDark)
    }

    val scope = rememberCoroutineScope()
    val sampleAudioPlayer = remember { GuidedChunkAudioPlayer() }
    var audioErrorVisible by remember { mutableStateOf(false) }
    var lastFailedSample by remember { mutableStateOf<LegendAudioSample?>(null) }

    DisposableEffect(sampleAudioPlayer) {
        onDispose { sampleAudioPlayer.release() }
    }

    LaunchedEffect(isOpen) {
        if (!isOpen) {
            sampleAudioPlayer.stop()
            audioErrorVisible = false
            lastFailedSample = null
        }
    }

    val playLegendSample: (LegendAudioSample) -> Unit = { sample ->
        audioErrorVisible = false
        lastFailedSample = null
        val isSameActive = sampleAudioPlayer.activeChunkId == sample.id &&
            (sampleAudioPlayer.isPlaying || sampleAudioPlayer.isLoading)
        if (isSameActive) {
            sampleAudioPlayer.stop()
        } else {
            val mainController = Platform.audio.controller
            if (mainController.isPlaying) {
                mainController.pause()
            }
            scope.launch {
                val range = sample.startTokenMatch?.let { startMatch ->
                    MsiQuranRepository.getAyah(sample.surahNo, sample.ayahNo)?.let { ayah ->
                        resolveWordIndicesForSample(
                            surahNo = sample.surahNo,
                            ayahNo = sample.ayahNo,
                            msiAyahText = ayah.text,
                            startTokenMatch = startMatch,
                            endTokenMatch = sample.endTokenMatch,
                        )
                    }
                }
                val started = sampleAudioPlayer.playSample(
                    sampleId = sample.id,
                    surahNo = sample.surahNo,
                    ayahNo = sample.ayahNo,
                    startWordIdx = range?.first,
                    endWordIdx = range?.second,
                    totalWordsInAyah = range?.third ?: 0,
                    settings = mainController.state.value.settings,
                )
                if (!started) {
                    lastFailedSample = sample
                    audioErrorVisible = true
                }
            }
        }
    }

    val previewArabicStyle = remember(lpmqFont, ligatureFeatures) {
        TextStyle(
            fontFamily = lpmqFont,
            fontSize = 26.sp,
            lineHeight = (26f * 1.85f).sp,
            textAlign = TextAlign.Center,
            fontFeatureSettings = ligatureFeatures,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
        )
    }

    val basePreviewConfig = remember(config.silentDimAlpha, config.colorVisionMode) {
        GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY).copy(
            silentDimAlpha = config.silentDimAlpha.coerceIn(0.16f, 0.28f),
            dimLafdzulJalalahAlif = false,
            stopHarakahDimEnabled = false,
            dimTaMarbutahDots = false,
            dimTanwinIdgham = false,
            dimTanwinMadIwad = false,
            dimTanwinNunWiqayah = false,
            dimIqlabSilentNun = false,
            dimIdghamKamilNun = false,
            highlightSadSinCue = false,
            highlightGharibMarks = false,
            ghostVowelsEnabled = false,
            showGharibCues = false,
            boldMadd6WaveEnabled = false,
            ghunnahAccentEnabled = false,
            qalqalahDotEnabled = false,
            colorVisionMode = config.colorVisionMode,
        )
    }

    var selectedFilter by rememberSaveable { mutableStateOf(LegendFilter.ALL) }

    BottomSheet(
        isOpen = true,
        onDismiss = {
            sampleAudioPlayer.stop()
            onDismiss()
        },
        icon = Res.drawable.dr_icon_help,
        title = stringResource(Res.string.guided_legend_title),
    ) {
        CompositionLocalProvider(
            LocalReaderWordFlight provides null,
            LocalPacerAnchorRegistry provides null,
            LocalGuidedTextMeasurer provides sharedTextMeasurer,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "subtitle") {
                    Text(
                        text = stringResource(Res.string.guided_legend_subtitle),
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                item(key = "tour_banner") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.primaryContainer.alpha(0.55f),
                        border = BorderStroke(1.dp, colorScheme.primary.alpha(0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                sampleAudioPlayer.stop()
                                onDismiss()
                                com.quranapp.android.platform.Platform.navigator.navigate(
                                    com.quranapp.android.navigation.SettingRoutes.screen(
                                        com.quranapp.android.navigation.SettingRoutes.ONBOARDING
                                    )
                                )
                            },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = org.jetbrains.compose.resources.painterResource(Res.drawable.dr_icon_help),
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.guided_legend_open_tour_title),
                                    style = typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = stringResource(Res.string.guided_legend_open_tour_sub),
                                    style = typography.labelSmall,
                                    color = colorScheme.onPrimaryContainer.alpha(0.85f),
                                )
                            }
                        }
                    }
                }

                if (audioErrorVisible) {
                    item(key = "audio_error") {
                        MissingResourceBanner(
                            message = stringResource(Res.string.guided_legend_audio_unavailable),
                            primaryActionLabel = stringResource(Res.string.remedy_download_audio),
                            primaryActionIcon = Res.drawable.dr_icon_download,
                            onPrimaryAction = {
                                sampleAudioPlayer.stop()
                                audioErrorVisible = false
                                onDismiss()
                                Platform.navigator.navigate(
                                    SettingRoutes.screen(SettingRoutes.RECITATION_DOWNLOAD)
                                )
                            },
                            secondaryActionLabel = lastFailedSample?.let { stringResource(Res.string.strLabelRetry) },
                            onSecondaryAction = lastFailedSample?.let { failed ->
                                { playLegendSample(failed) }
                            },
                            onDismiss = { audioErrorVisible = false },
                        )
                    }
                }

                // --- 1 Color = 1 Meaning At-a-Glance Strip ---
                item(key = "color_summary") {
                    LegendColorSummaryCard(
                        palette = palette,
                        colorVisionName = colorVisionModeTitle(config.colorVisionMode),
                        onOpenAssist = {
                            sampleAudioPlayer.stop()
                            onDismiss()
                            onOpenAssist()
                        },
                    )
                }

                // --- Quick Filter Chips ---
                item(key = "filter_chips") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val filters = listOf(
                            LegendFilter.ALL to stringResource(Res.string.guided_legend_filter_all),
                            LegendFilter.COLORS to stringResource(Res.string.guided_legend_filter_colors),
                            LegendFilter.STOPS to stringResource(Res.string.guided_legend_filter_stops),
                            LegendFilter.FADED to stringResource(Res.string.guided_legend_filter_faded),
                        )
                        filters.forEach { (filter, label) ->
                            val active = selectedFilter == filter
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { selectedFilter = filter },
                                shape = CircleShape,
                                color = if (active) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (active) colorScheme.primary else colorScheme.outlineVariant.alpha(0.6f),
                                ),
                            ) {
                                Text(
                                    text = label,
                                    style = typography.labelMedium,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (active) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                // --- Section 1: Letter & Mark Colors ---
                if (selectedFilter == LegendFilter.ALL || selectedFilter == LegendFilter.COLORS) {
                    item(key = "hdr_colors") {
                        LegendSectionHeader(stringResource(Res.string.guided_legend_sec_colors))
                    }

                    item(key = "color_ghunnah") {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_ghunnah_title),
                            description = stringResource(Res.string.guided_legend_ghunnah_desc),
                            swatchColor = Color(palette.ghunnahArgb),
                            isEnabledInSettings = config.ghunnahAccentEnabled,
                            audioSample = LegendAudioSamples.GHUNNAH,
                            audioPlayer = sampleAudioPlayer,
                            onPlaySample = playLegendSample,
                        ) {
                            LiveGuidedWordsPreview(
                                surahNo = 108,
                                ayahNo = 1,
                                sampleMsiText = "اِنَّآ",
                                previewConfig = basePreviewConfig.copy(ghunnahAccentEnabled = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        }
                    }

                    item(key = "color_qalqalah") {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_qalqalah_title),
                            description = stringResource(Res.string.guided_legend_qalqalah_desc),
                            swatchColor = Color(palette.qalqalahArgb),
                            isEnabledInSettings = config.qalqalahDotEnabled,
                            audioSample = LegendAudioSamples.QALQALAH,
                            audioPlayer = sampleAudioPlayer,
                            onPlaySample = playLegendSample,
                        ) {
                            LiveGuidedWordsPreview(
                                surahNo = 96,
                                ayahNo = 1,
                                sampleMsiText = "اِقْرَأْ",
                                previewConfig = basePreviewConfig.copy(qalqalahDotEnabled = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        }
                    }

                    item(key = "color_madd6") {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_madd6_title),
                            description = stringResource(Res.string.guided_legend_madd6_desc),
                            swatchColor = Color(palette.madd6Argb),
                            isEnabledInSettings = config.boldMadd6WaveEnabled,
                            audioSample = LegendAudioSamples.MADD6,
                            audioPlayer = sampleAudioPlayer,
                            onPlaySample = playLegendSample,
                        ) {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 7,
                                sampleMsiText = "الضَّاۤلِّيْنَ",
                                previewConfig = basePreviewConfig.copy(boldMadd6WaveEnabled = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        }
                    }

                    item(key = "color_rare") {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_rare_title),
                            description = stringResource(Res.string.guided_legend_rare_desc),
                            swatchColor = Color(palette.rareCueArgb),
                            isEnabledInSettings = config.highlightGharibMarks || config.showGharibCues || config.highlightSadSinCue,
                            audioSample = LegendAudioSamples.RARE_GHARIB,
                            audioPlayer = sampleAudioPlayer,
                            onPlaySample = playLegendSample,
                        ) {
                            LiveGuidedWordsPreview(
                                surahNo = 11,
                                ayahNo = 41,
                                sampleMsiText = "مَجْرٰ۪ىهَا",
                                previewConfig = basePreviewConfig.copy(
                                    highlightGharibMarks = true,
                                    showGharibCues = true,
                                ),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        }
                    }
                }

                // --- Section 2: Pause & Flow Marks ---
                if (selectedFilter == LegendFilter.ALL || selectedFilter == LegendFilter.STOPS) {
                    if (selectedFilter == LegendFilter.ALL) {
                        item(key = "div_stops") {
                            HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
                        }
                    }
                    item(key = "hdr_stops") {
                        LegendSectionHeader(stringResource(Res.string.guided_legend_sec_stops))
                    }

                    if (config.waqafLevel == WaqafLevel.STANDARD) {
                        item(key = "std_waqaf_note") {
                            Text(
                                text = stringResource(Res.string.guided_legend_std_note),
                                style = typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                        val stdSpecs = listOf(
                            Triple("ۘ", Res.string.guided_legend_std_mim_title to Res.string.guided_legend_std_mim_desc, LegendAudioSamples.STOP_PAUSE),
                            Triple("ۗ", Res.string.guided_legend_std_qila_title to Res.string.guided_legend_std_qila_desc, LegendAudioSamples.STOP_OPTIONAL),
                            Triple("ۚ", Res.string.guided_legend_std_jim_title to Res.string.guided_legend_std_jim_desc, LegendAudioSamples.STOP_JIM),
                            Triple("ۖ", Res.string.guided_legend_std_shila_title to Res.string.guided_legend_std_shila_desc, LegendAudioSamples.STOP_SHILA),
                            Triple("ۙ", Res.string.guided_legend_std_la_title to Res.string.guided_legend_std_la_desc, LegendAudioSamples.STOP_FLOW),
                            Triple("ۛ", Res.string.guided_legend_std_muanaqah_title to Res.string.guided_legend_std_muanaqah_desc, LegendAudioSamples.STOP_MUANAQAH),
                            Triple("ۜ", Res.string.guided_legend_std_saktah_title to Res.string.guided_legend_std_saktah_desc, LegendAudioSamples.STOP_SAKTAH),
                        )
                        stdSpecs.forEach { (glyph, resPair, sample) ->
                            item(key = "std_waqaf_${sample.id}") {
                                val nativeStyle = remember(previewArabicStyle) {
                                    previewArabicStyle.copy(fontSize = 24.sp, lineHeight = 36.sp)
                                }
                                LegendRowCard(
                                    title = stringResource(resPair.first),
                                    description = stringResource(resPair.second),
                                    audioSample = sample,
                                    audioPlayer = sampleAudioPlayer,
                                    onPlaySample = playLegendSample,
                                    footerContent = {
                                        LegendFollowAlongAyahStrip(
                                            sample = sample,
                                            config = config,
                                            arabicTextStyle = previewArabicStyle,
                                            isDark = isDark,
                                            isActive = sampleAudioPlayer.activeChunkId == sample.id,
                                            onClick = { playLegendSample(sample) },
                                        )
                                    },
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        WaqafDividerCue(
                                            displayStyle = WaqafDisplayStyle.NATIVE_GLYPH,
                                            nativeWaqaf = glyph,
                                            muanaqahIndex = null,
                                            arabicTextStyle = nativeStyle,
                                            isDark = isDark,
                                            colorVisionMode = config.colorVisionMode,
                                            onClick = { playLegendSample(sample) },
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "stop_pause") {
                            LegendRowCard(
                                title = stringResource(Res.string.guided_legend_stop_pause_title),
                                description = stringResource(Res.string.guided_legend_stop_pause_desc),
                                swatchColor = Color(palette.pauseArgb),
                                audioSample = LegendAudioSamples.STOP_PAUSE,
                                audioPlayer = sampleAudioPlayer,
                                onPlaySample = playLegendSample,
                                footerContent = {
                                    LegendFollowAlongAyahStrip(
                                        sample = LegendAudioSamples.STOP_PAUSE,
                                        config = config,
                                        arabicTextStyle = previewArabicStyle,
                                        isDark = isDark,
                                        isActive = sampleAudioPlayer.activeChunkId == LegendAudioSamples.STOP_PAUSE.id,
                                        onClick = { playLegendSample(LegendAudioSamples.STOP_PAUSE) },
                                    )
                                },
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    WaqafDividerCue(
                                        displayStyle = WaqafDisplayStyle.SOLID_STOP,
                                        nativeWaqaf = "",
                                        muanaqahIndex = null,
                                        arabicTextStyle = previewArabicStyle,
                                        isDark = isDark,
                                        colorVisionMode = config.colorVisionMode,
                                        onClick = { playLegendSample(LegendAudioSamples.STOP_PAUSE) },
                                    )
                                }
                            }
                        }

                        item(key = "stop_flow") {
                            LegendRowCard(
                                title = stringResource(Res.string.guided_legend_stop_flow_title),
                                description = stringResource(Res.string.guided_legend_stop_flow_desc),
                                swatchColor = Color(palette.flowArgb),
                                audioSample = LegendAudioSamples.STOP_FLOW,
                                audioPlayer = sampleAudioPlayer,
                                onPlaySample = playLegendSample,
                                footerContent = {
                                    LegendFollowAlongAyahStrip(
                                        sample = LegendAudioSamples.STOP_FLOW,
                                        config = config,
                                        arabicTextStyle = previewArabicStyle,
                                        isDark = isDark,
                                        isActive = sampleAudioPlayer.activeChunkId == LegendAudioSamples.STOP_FLOW.id,
                                        onClick = { playLegendSample(LegendAudioSamples.STOP_FLOW) },
                                    )
                                },
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    WaqafDividerCue(
                                        displayStyle = WaqafDisplayStyle.NO_STOP_FLOW,
                                        nativeWaqaf = "",
                                        muanaqahIndex = null,
                                        arabicTextStyle = previewArabicStyle,
                                        isDark = isDark,
                                        colorVisionMode = config.colorVisionMode,
                                        onClick = { playLegendSample(LegendAudioSamples.STOP_FLOW) },
                                    )
                                }
                            }
                        }

                        if (config.waqafLevel == WaqafLevel.INTERMEDIATE) {
                            item(key = "stop_optional") {
                                LegendRowCard(
                                    title = stringResource(Res.string.guided_legend_stop_optional_title),
                                    description = stringResource(Res.string.guided_legend_stop_optional_desc),
                                    audioSample = LegendAudioSamples.STOP_OPTIONAL,
                                    audioPlayer = sampleAudioPlayer,
                                    onPlaySample = playLegendSample,
                                    footerContent = {
                                        LegendFollowAlongAyahStrip(
                                            sample = LegendAudioSamples.STOP_OPTIONAL,
                                            config = config,
                                            arabicTextStyle = previewArabicStyle,
                                            isDark = isDark,
                                            isActive = sampleAudioPlayer.activeChunkId == LegendAudioSamples.STOP_OPTIONAL.id,
                                            onClick = { playLegendSample(LegendAudioSamples.STOP_OPTIONAL) },
                                        )
                                    },
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            WaqafDividerCue(
                                                displayStyle = WaqafDisplayStyle.OPTIONAL_PREFER_STOP,
                                                nativeWaqaf = "",
                                                muanaqahIndex = null,
                                                arabicTextStyle = previewArabicStyle,
                                                isDark = isDark,
                                                colorVisionMode = config.colorVisionMode,
                                                onClick = { playLegendSample(LegendAudioSamples.STOP_OPTIONAL) },
                                            )
                                            WaqafDividerCue(
                                                displayStyle = WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE,
                                                nativeWaqaf = "",
                                                muanaqahIndex = null,
                                                arabicTextStyle = previewArabicStyle,
                                                isDark = isDark,
                                                colorVisionMode = config.colorVisionMode,
                                                onClick = { playLegendSample(LegendAudioSamples.STOP_OPTIONAL) },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "stop_saktah") {
                            LegendRowCard(
                                title = stringResource(Res.string.guided_legend_stop_saktah_title),
                                description = stringResource(Res.string.guided_legend_stop_saktah_desc),
                                swatchColor = Color(palette.pauseArgb),
                                audioSample = LegendAudioSamples.STOP_SAKTAH,
                                audioPlayer = sampleAudioPlayer,
                                onPlaySample = playLegendSample,
                                footerContent = {
                                    LegendFollowAlongAyahStrip(
                                        sample = LegendAudioSamples.STOP_SAKTAH,
                                        config = config,
                                        arabicTextStyle = previewArabicStyle,
                                        isDark = isDark,
                                        isActive = sampleAudioPlayer.activeChunkId == LegendAudioSamples.STOP_SAKTAH.id,
                                        onClick = { playLegendSample(LegendAudioSamples.STOP_SAKTAH) },
                                    )
                                },
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    WaqafDividerCue(
                                        displayStyle = WaqafDisplayStyle.SAKTAH_BADGE,
                                        nativeWaqaf = "",
                                        muanaqahIndex = null,
                                        arabicTextStyle = previewArabicStyle,
                                        isDark = isDark,
                                        colorVisionMode = config.colorVisionMode,
                                        onClick = { playLegendSample(LegendAudioSamples.STOP_SAKTAH) },
                                    )
                                }
                            }
                        }

                        item(key = "stop_muanaqah") {
                            LegendRowCard(
                                title = stringResource(Res.string.guided_legend_stop_muanaqah_title),
                                description = stringResource(Res.string.guided_legend_stop_muanaqah_desc),
                                swatchColor = Color(palette.pauseArgb),
                                audioSample = LegendAudioSamples.STOP_MUANAQAH,
                                audioPlayer = sampleAudioPlayer,
                                onPlaySample = playLegendSample,
                                footerContent = {
                                    LegendFollowAlongAyahStrip(
                                        sample = LegendAudioSamples.STOP_MUANAQAH,
                                        config = config,
                                        arabicTextStyle = previewArabicStyle,
                                        isDark = isDark,
                                        isActive = sampleAudioPlayer.activeChunkId == LegendAudioSamples.STOP_MUANAQAH.id,
                                        onClick = { playLegendSample(LegendAudioSamples.STOP_MUANAQAH) },
                                    )
                                },
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    WaqafDividerCue(
                                        displayStyle = WaqafDisplayStyle.MUANAQAH_PAIR,
                                        nativeWaqaf = "",
                                        muanaqahIndex = 1,
                                        arabicTextStyle = previewArabicStyle,
                                        isDark = isDark,
                                        colorVisionMode = config.colorVisionMode,
                                        onClick = { playLegendSample(LegendAudioSamples.STOP_MUANAQAH) },
                                    )
                                }
                            }
                        }

                        item(key = "stop_sajdah") {
                            LegendRowCard(
                                title = stringResource(Res.string.guided_legend_stop_sajdah_title),
                                description = stringResource(Res.string.guided_legend_stop_sajdah_desc),
                                swatchColor = Color(palette.rareCueArgb),
                                audioSample = LegendAudioSamples.STOP_SAJDAH,
                                audioPlayer = sampleAudioPlayer,
                                onPlaySample = playLegendSample,
                                footerContent = {
                                    LegendFollowAlongAyahStrip(
                                        sample = LegendAudioSamples.STOP_SAJDAH,
                                        config = config,
                                        arabicTextStyle = previewArabicStyle,
                                        isDark = isDark,
                                        isActive = sampleAudioPlayer.activeChunkId == LegendAudioSamples.STOP_SAJDAH.id,
                                        onClick = { playLegendSample(LegendAudioSamples.STOP_SAJDAH) },
                                    )
                                },
                            ) {
                                SajdahProstrationBadge(
                                    isDark = isDark,
                                    colorVisionMode = config.colorVisionMode,
                                    modifier = Modifier,
                                    onClick = { playLegendSample(LegendAudioSamples.STOP_SAJDAH) },
                                )
                            }
                        }
                    }
                }

                // --- Section 3: Faded Ink & Quiet Helpers ---
                if (selectedFilter == LegendFilter.ALL || selectedFilter == LegendFilter.FADED) {
                    if (selectedFilter == LegendFilter.ALL) {
                        item(key = "div_faded") {
                            HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
                        }
                    }
                    item(key = "hdr_faded") {
                        LegendSectionHeader(stringResource(Res.string.guided_legend_sec_faded))
                    }

                    item(key = "faded_letter") {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_faded_letter_title),
                            description = stringResource(Res.string.guided_legend_faded_letter_desc),
                            isEnabledInSettings = config.silentDimAlpha < 0.99f,
                            audioSample = LegendAudioSamples.FADED_LETTER,
                            audioPlayer = sampleAudioPlayer,
                            onPlaySample = playLegendSample,
                        ) {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 6,
                                sampleMsiText = "اِهْدِنَا الصِّرَاطَ",
                                previewConfig = basePreviewConfig,
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        }
                    }

                    item(key = "faded_stop") {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_faded_stop_title),
                            description = stringResource(Res.string.guided_legend_faded_stop_desc),
                            isEnabledInSettings = config.stopHarakahDimEnabled || config.dimTaMarbutahDots,
                            audioSample = LegendAudioSamples.FADED_STOP,
                            audioPlayer = sampleAudioPlayer,
                            onPlaySample = playLegendSample,
                        ) {
                            LiveGuidedWordsPreview(
                                surahNo = 101,
                                ayahNo = 1,
                                sampleMsiText = "اَلْقَارِعَةُ",
                                previewConfig = basePreviewConfig.copy(
                                    stopHarakahDimEnabled = true,
                                    dimTaMarbutahDots = true,
                                ),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        }
                    }

                    item(key = "faded_tanwin") {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_faded_tanwin_title),
                            description = stringResource(Res.string.guided_legend_faded_tanwin_desc),
                            isEnabledInSettings = config.dimTanwinMadIwad || config.dimTanwinIdgham,
                            audioSample = LegendAudioSamples.FADED_TANWIN,
                            audioPlayer = sampleAudioPlayer,
                            onPlaySample = playLegendSample,
                        ) {
                            LiveGuidedWordsPreview(
                                surahNo = 78,
                                ayahNo = 6,
                                sampleMsiText = "مِهٰدًا",
                                previewConfig = basePreviewConfig.copy(dimTanwinMadIwad = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        }
                    }

                    item(key = "helper_vowel") {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_helper_vowel_title),
                            description = stringResource(Res.string.guided_legend_helper_vowel_desc),
                            isEnabledInSettings = config.ghostVowelsEnabled,
                            audioSample = LegendAudioSamples.HELPER_VOWEL,
                            audioPlayer = sampleAudioPlayer,
                            onPlaySample = playLegendSample,
                        ) {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 6,
                                sampleMsiText = "اهْدِنَا",
                                previewConfig = basePreviewConfig.copy(ghostVowelsEnabled = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        }
                    }

                    item(key = "nun_wiqayah") {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_nun_wiqayah_title),
                            description = stringResource(Res.string.guided_legend_nun_wiqayah_desc),
                            isEnabledInSettings = config.dimTanwinNunWiqayah,
                            audioSample = LegendAudioSamples.NUN_WIQAYAH,
                            audioPlayer = sampleAudioPlayer,
                            onPlaySample = playLegendSample,
                        ) {
                            LiveGuidedWordsPreview(
                                surahNo = 53,
                                ayahNo = 50,
                                sampleMsiText = "عَادًا ۨالْاُوْلٰى",
                                previewConfig = basePreviewConfig.copy(dimTanwinNunWiqayah = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        }
                    }
                }

                // --- Interactive Tip + Tajweed Guide Link ---
                item(key = "div_footer") {
                    HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
                }

                item(key = "tap_tip") {
                    Text(
                        text = stringResource(Res.string.guided_legend_tap_tip),
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                item(key = "tajweed_banner") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.primaryContainer.alpha(0.55f),
                        border = BorderStroke(1.dp, colorScheme.primary.alpha(0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                sampleAudioPlayer.stop()
                                onDismiss()
                                Platform.navigator.navigate(AppRoute.Screen(AppRoutes.TAJWEED))
                            },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(Res.string.guided_tajweed_banner_title),
                                    style = typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.primary,
                                )
                                Text(
                                    text = stringResource(Res.string.guided_tajweed_banner_sub),
                                    style = typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = stringResource(Res.string.guided_open_arrow),
                                style = typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.primary,
                            )
                        }
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LegendColorSummaryCard(
    palette: GuidedSemanticPalette,
    colorVisionName: String,
    onOpenAssist: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.guided_legend_color_key_title),
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenAssist)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.guided_legend_palette_bar, colorVisionName),
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(Res.string.guided_legend_change_assist),
                        style = typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                    )
                }
            }

            val roles = listOf(
                Color(palette.pauseArgb) to stringResource(Res.string.guided_legend_key_pause),
                Color(palette.flowArgb) to stringResource(Res.string.guided_legend_key_flow),
                Color(palette.ghunnahArgb) to stringResource(Res.string.guided_legend_key_ghunnah),
                Color(palette.qalqalahArgb) to stringResource(Res.string.guided_legend_key_qalqalah),
                Color(palette.madd6Argb) to stringResource(Res.string.guided_legend_key_madd6),
                Color(palette.rareCueArgb) to stringResource(Res.string.guided_legend_key_rare),
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                roles.forEach { (color, label) ->
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colorScheme.surface)
                            .border(0.75.dp, colorScheme.outlineVariant.alpha(0.55f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                        Text(
                            text = label,
                            style = typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendSectionHeader(title: String) {
    Text(
        text = title,
        style = typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = colorScheme.onSurface,
    )
}

@Composable
private fun LegendRowCard(
    title: String,
    description: String,
    swatchColor: Color? = null,
    isEnabledInSettings: Boolean = true,
    audioSample: LegendAudioSample? = null,
    audioPlayer: GuidedChunkAudioPlayer? = null,
    onPlaySample: ((LegendAudioSample) -> Unit)? = null,
    footerContent: (@Composable () -> Unit)? = null,
    visualSample: @Composable () -> Unit,
) {
    val isThisActive = audioSample != null && audioPlayer?.activeChunkId == audioSample.id
    val isThisLoading = isThisActive && (audioPlayer?.isLoading == true)
    val isThisPlaying = isThisActive && (audioPlayer?.isPlaying == true)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (isThisActive) 1.25.dp else 1.dp,
            color = if (isThisActive) colorScheme.primary.alpha(0.65f) else colorScheme.outlineVariant.alpha(0.5f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val sampleBoxShape = shapes.medium
                Box(
                    modifier = Modifier
                        .width(126.dp)
                        .heightIn(min = 56.dp)
                        .background(colorScheme.surface, sampleBoxShape)
                        .border(1.dp, colorScheme.outlineVariant.alpha(0.55f), sampleBoxShape)
                        .then(
                            if (audioSample != null && onPlaySample != null) {
                                Modifier.clickable { onPlaySample(audioSample) }
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    visualSample()
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        if (swatchColor != null) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor),
                            )
                        }
                        Text(
                            text = title,
                            style = typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (!isEnabledInSettings) {
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = colorScheme.surfaceContainerHigh,
                            ) {
                                Text(
                                    text = stringResource(Res.string.guided_legend_off_badge),
                                    style = typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = description,
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                if (audioSample != null && onPlaySample != null) {
                    val actionDesc = stringResource(
                        if (isThisPlaying || isThisLoading) Res.string.guided_legend_stop_sample
                        else Res.string.guided_legend_play_sample,
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isThisPlaying || isThisLoading) colorScheme.primary
                                    else colorScheme.surface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isThisPlaying || isThisLoading) colorScheme.primary
                                    else colorScheme.outlineVariant.alpha(0.75f),
                                    shape = CircleShape,
                                )
                                .semantics {
                                    role = Role.Button
                                    contentDescription = "$actionDesc (${audioSample.refLabel})"
                                }
                                .clickable { onPlaySample(audioSample) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isThisLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(15.dp),
                                    strokeWidth = 2.dp,
                                    color = colorScheme.onPrimary,
                                )
                            } else {
                                Icon(
                                    painter = painterResource(
                                        if (isThisPlaying) Res.drawable.ic_pause else Res.drawable.ic_play
                                    ),
                                    contentDescription = null,
                                    tint = if (isThisPlaying) colorScheme.onPrimary else colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                        Text(
                            text = audioSample.refLabel,
                            style = typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (isThisActive) colorScheme.primary else colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            footerContent?.invoke()
        }
    }
}

/**
 * Live-rendered follow-along Arabic ayah strip shown under Pause & Flow legend rows so the user
 * can visually track the exact pause/flow/saktah/mu'anaqah/sajdah mark while listening to the Qari.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LegendFollowAlongAyahStrip(
    sample: LegendAudioSample,
    config: GuidedReadingConfig,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val followConfig = config
    val analyzedAyah by produceState<GuidedAyah?>(
        initialValue = null,
        sample.surahNo,
        sample.ayahNo,
        followConfig,
    ) {
        value = withContext(Dispatchers.Default) {
            val msiAyah = MsiQuranRepository.getAyah(sample.surahNo, sample.ayahNo)
                ?: return@withContext null
            GuidedReadingEngine.analyzeAyah(
                surahNo = msiAyah.surahNo,
                ayahNo = msiAyah.ayahNo,
                msiText = msiAyah.text,
                config = followConfig,
            )
        }
    }

    val snippetStyle = remember(arabicTextStyle) {
        arabicTextStyle.copy(
            fontSize = 21.sp,
            lineHeight = (21f * 1.85f).sp,
        )
    }

    val ayah = analyzedAyah ?: return

    val stripShape = shapes.medium
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surface, stripShape)
            .border(
                width = if (isActive) 1.dp else 0.75.dp,
                color = if (isActive) colorScheme.primary.alpha(0.55f) else colorScheme.outlineVariant.alpha(0.45f),
                shape = stripShape,
            )
            .clickable(onClick = onClick),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            ) {
                ayah.chunks.forEach { chunk ->
                    chunk.words.forEach { word ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GuidedWordCell(
                                word = word,
                                config = followConfig,
                                arabicTextStyle = snippetStyle,
                                isDark = isDark,
                            )
                            if (word.waqafDisplay != WaqafDisplayStyle.NONE) {
                                WaqafDividerCue(
                                    displayStyle = word.waqafDisplay,
                                    nativeWaqaf = word.nativeTrailingWaqaf,
                                    muanaqahIndex = word.muanaqahIndex,
                                    arabicTextStyle = snippetStyle,
                                    isDark = isDark,
                                    colorVisionMode = followConfig.colorVisionMode,
                                    onClick = onClick,
                                )
                            }
                        }
                    }
                    if (chunk.hasSajdah && followConfig.waqafLevel != WaqafLevel.STANDARD) {
                        SajdahProstrationBadge(
                            isDark = isDark,
                            colorVisionMode = followConfig.colorVisionMode,
                            modifier = Modifier.padding(horizontal = 2.dp),
                            onClick = onClick,
                        )
                    }
                }
            }
        }
    }
}
