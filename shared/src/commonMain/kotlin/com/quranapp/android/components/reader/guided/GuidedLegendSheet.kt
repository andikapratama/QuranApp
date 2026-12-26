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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.components.reader.LocalReaderWordFlight
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_help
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
import com.quranapp.android.generated.resources.guided_legend_subtitle
import com.quranapp.android.generated.resources.guided_legend_tap_tip
import com.quranapp.android.generated.resources.guided_legend_title
import com.quranapp.android.generated.resources.guided_open_arrow
import com.quranapp.android.generated.resources.guided_tajweed_banner_sub
import com.quranapp.android.generated.resources.guided_tajweed_banner_title
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedSemanticPalette
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.reader.guided.WaqafLevel
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.stringResource

private enum class LegendFilter {
    ALL,
    COLORS,
    STOPS,
    FADED,
}

/**
 * Glanceable, live-rendered Guided Reading Legend lookup sheet.
 *
 * Every visual sample uses the exact same live LPMQ word renderer, Waqaf icon badges,
 * active Color Vision palette, light/dark theme, and ligature settings as the reader itself,
 * so the legend can never drift from what the user sees on the page.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuidedLegendSheet(
    isOpen: Boolean,
    config: GuidedReadingConfig,
    onDismiss: () -> Unit,
    onOpenAssist: () -> Unit,
) {
    val isDark = ThemeUtils.observeDarkTheme()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val lpmqFont = FontFamily(Font(Res.font.lpmq_isep_misbah))
    val ligatureFeatures = remember(ligatureConfig) { arabicFontFeatureSettings(ligatureConfig) }
    val palette = remember(config.colorVisionMode, isDark) {
        config.colorVisionMode.palette(isDark)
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
        isOpen = isOpen,
        onDismiss = onDismiss,
        icon = Res.drawable.dr_icon_help,
        title = stringResource(Res.string.guided_legend_title),
    ) {
        CompositionLocalProvider(
            LocalReaderWordFlight provides null,
            LocalPacerAnchorRegistry provides null,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = stringResource(Res.string.guided_legend_subtitle),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )

                // --- 1 Color = 1 Meaning At-a-Glance Strip ---
                LegendColorSummaryCard(
                    palette = palette,
                    colorVisionName = colorVisionModeTitle(config.colorVisionMode),
                    onOpenAssist = {
                        onDismiss()
                        onOpenAssist()
                    },
                )

                // --- Quick Filter Chips ---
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

                // --- Section 1: Letter & Mark Colors ---
                if (selectedFilter == LegendFilter.ALL || selectedFilter == LegendFilter.COLORS) {
                    LegendSectionHeader(stringResource(Res.string.guided_legend_sec_colors))

                    LegendRowCard(
                        title = stringResource(Res.string.guided_legend_ghunnah_title),
                        description = stringResource(Res.string.guided_legend_ghunnah_desc),
                        swatchColor = Color(palette.ghunnahArgb),
                        isEnabledInSettings = config.ghunnahAccentEnabled,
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

                    LegendRowCard(
                        title = stringResource(Res.string.guided_legend_qalqalah_title),
                        description = stringResource(Res.string.guided_legend_qalqalah_desc),
                        swatchColor = Color(palette.qalqalahArgb),
                        isEnabledInSettings = config.qalqalahDotEnabled,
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

                    LegendRowCard(
                        title = stringResource(Res.string.guided_legend_madd6_title),
                        description = stringResource(Res.string.guided_legend_madd6_desc),
                        swatchColor = Color(palette.madd6Argb),
                        isEnabledInSettings = config.boldMadd6WaveEnabled,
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

                    LegendRowCard(
                        title = stringResource(Res.string.guided_legend_rare_title),
                        description = stringResource(Res.string.guided_legend_rare_desc),
                        swatchColor = Color(palette.rareCueArgb),
                        isEnabledInSettings = config.highlightGharibMarks || config.showGharibCues || config.highlightSadSinCue,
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

                // --- Section 2: Pause & Flow Marks ---
                if (selectedFilter == LegendFilter.ALL || selectedFilter == LegendFilter.STOPS) {
                    if (selectedFilter == LegendFilter.ALL) {
                        HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
                    }
                    LegendSectionHeader(stringResource(Res.string.guided_legend_sec_stops))

                    if (config.waqafLevel == WaqafLevel.STANDARD) {
                        Text(
                            text = stringResource(Res.string.guided_legend_std_note),
                            style = typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                        val nativeStyle = remember(previewArabicStyle) {
                            previewArabicStyle.copy(fontSize = 24.sp, lineHeight = 36.sp)
                        }
                        val stdItems = listOf(
                            Triple("ۘ", stringResource(Res.string.guided_legend_std_mim_title), stringResource(Res.string.guided_legend_std_mim_desc)),
                            Triple("ۗ", stringResource(Res.string.guided_legend_std_qila_title), stringResource(Res.string.guided_legend_std_qila_desc)),
                            Triple("ۚ", stringResource(Res.string.guided_legend_std_jim_title), stringResource(Res.string.guided_legend_std_jim_desc)),
                            Triple("ۖ", stringResource(Res.string.guided_legend_std_shila_title), stringResource(Res.string.guided_legend_std_shila_desc)),
                            Triple("ۙ", stringResource(Res.string.guided_legend_std_la_title), stringResource(Res.string.guided_legend_std_la_desc)),
                            Triple("ۛ", stringResource(Res.string.guided_legend_std_muanaqah_title), stringResource(Res.string.guided_legend_std_muanaqah_desc)),
                            Triple("ۜ", stringResource(Res.string.guided_legend_std_saktah_title), stringResource(Res.string.guided_legend_std_saktah_desc)),
                        )
                        stdItems.forEach { (glyph, title, desc) ->
                            LegendRowCard(
                                title = title,
                                description = desc,
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    WaqafDividerCue(
                                        displayStyle = WaqafDisplayStyle.NATIVE_GLYPH,
                                        nativeWaqaf = glyph,
                                        muanaqahIndex = null,
                                        arabicTextStyle = nativeStyle,
                                        isDark = isDark,
                                        colorVisionMode = config.colorVisionMode,
                                        onClick = {},
                                    )
                                }
                            }
                        }
                    } else {
                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_stop_pause_title),
                            description = stringResource(Res.string.guided_legend_stop_pause_desc),
                            swatchColor = Color(palette.pauseArgb),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                WaqafDividerCue(
                                    displayStyle = WaqafDisplayStyle.SOLID_STOP,
                                    nativeWaqaf = "",
                                    muanaqahIndex = null,
                                    arabicTextStyle = previewArabicStyle,
                                    isDark = isDark,
                                    colorVisionMode = config.colorVisionMode,
                                    onClick = {},
                                )
                            }
                        }

                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_stop_flow_title),
                            description = stringResource(Res.string.guided_legend_stop_flow_desc),
                            swatchColor = Color(palette.flowArgb),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                WaqafDividerCue(
                                    displayStyle = WaqafDisplayStyle.NO_STOP_FLOW,
                                    nativeWaqaf = "",
                                    muanaqahIndex = null,
                                    arabicTextStyle = previewArabicStyle,
                                    isDark = isDark,
                                    colorVisionMode = config.colorVisionMode,
                                    onClick = {},
                                )
                            }
                        }

                        if (config.waqafLevel == WaqafLevel.INTERMEDIATE) {
                            LegendRowCard(
                                title = stringResource(Res.string.guided_legend_stop_optional_title),
                                description = stringResource(Res.string.guided_legend_stop_optional_desc),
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
                                            onClick = {},
                                        )
                                        WaqafDividerCue(
                                            displayStyle = WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE,
                                            nativeWaqaf = "",
                                            muanaqahIndex = null,
                                            arabicTextStyle = previewArabicStyle,
                                            isDark = isDark,
                                            colorVisionMode = config.colorVisionMode,
                                            onClick = {},
                                        )
                                    }
                                }
                            }
                        }

                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_stop_saktah_title),
                            description = stringResource(Res.string.guided_legend_stop_saktah_desc),
                            swatchColor = Color(palette.pauseArgb),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                WaqafDividerCue(
                                    displayStyle = WaqafDisplayStyle.SAKTAH_BADGE,
                                    nativeWaqaf = "",
                                    muanaqahIndex = null,
                                    arabicTextStyle = previewArabicStyle,
                                    isDark = isDark,
                                    colorVisionMode = config.colorVisionMode,
                                    onClick = {},
                                )
                            }
                        }

                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_stop_muanaqah_title),
                            description = stringResource(Res.string.guided_legend_stop_muanaqah_desc),
                            swatchColor = Color(palette.pauseArgb),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                WaqafDividerCue(
                                    displayStyle = WaqafDisplayStyle.MUANAQAH_PAIR,
                                    nativeWaqaf = "",
                                    muanaqahIndex = 1,
                                    arabicTextStyle = previewArabicStyle,
                                    isDark = isDark,
                                    colorVisionMode = config.colorVisionMode,
                                    onClick = {},
                                )
                            }
                        }

                        LegendRowCard(
                            title = stringResource(Res.string.guided_legend_stop_sajdah_title),
                            description = stringResource(Res.string.guided_legend_stop_sajdah_desc),
                            swatchColor = Color(palette.rareCueArgb),
                        ) {
                            SajdahProstrationBadge(
                                isDark = isDark,
                                colorVisionMode = config.colorVisionMode,
                                modifier = Modifier,
                                onClick = {},
                            )
                        }
                    }
                }

                // --- Section 3: Faded Ink & Quiet Helpers ---
                if (selectedFilter == LegendFilter.ALL || selectedFilter == LegendFilter.FADED) {
                    if (selectedFilter == LegendFilter.ALL) {
                        HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
                    }
                    LegendSectionHeader(stringResource(Res.string.guided_legend_sec_faded))

                    LegendRowCard(
                        title = stringResource(Res.string.guided_legend_faded_letter_title),
                        description = stringResource(Res.string.guided_legend_faded_letter_desc),
                        isEnabledInSettings = config.silentDimAlpha < 0.99f,
                    ) {
                        LiveGuidedWordsPreview(
                            surahNo = 1,
                            ayahNo = 6,
                            sampleMsiText = "اِهْدِنَا الصِّرَاطَ",
                            wordIndices = 1..1,
                            previewConfig = basePreviewConfig,
                            arabicTextStyle = previewArabicStyle,
                            isDark = isDark,
                        )
                    }

                    LegendRowCard(
                        title = stringResource(Res.string.guided_legend_faded_stop_title),
                        description = stringResource(Res.string.guided_legend_faded_stop_desc),
                        isEnabledInSettings = config.stopHarakahDimEnabled || config.dimTaMarbutahDots,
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

                    LegendRowCard(
                        title = stringResource(Res.string.guided_legend_faded_tanwin_title),
                        description = stringResource(Res.string.guided_legend_faded_tanwin_desc),
                        isEnabledInSettings = config.dimTanwinMadIwad || config.dimTanwinIdgham,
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

                    LegendRowCard(
                        title = stringResource(Res.string.guided_legend_helper_vowel_title),
                        description = stringResource(Res.string.guided_legend_helper_vowel_desc),
                        isEnabledInSettings = config.ghostVowelsEnabled,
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

                    LegendRowCard(
                        title = stringResource(Res.string.guided_legend_nun_wiqayah_title),
                        description = stringResource(Res.string.guided_legend_nun_wiqayah_desc),
                        isEnabledInSettings = config.dimTanwinNunWiqayah,
                    ) {
                        LiveGuidedWordsPreview(
                            surahNo = 2,
                            ayahNo = 180,
                            sampleMsiText = "خَيْرًا ۨالْوَصِيَّةُ",
                            previewConfig = basePreviewConfig.copy(dimTanwinNunWiqayah = true),
                            arabicTextStyle = previewArabicStyle,
                            isDark = isDark,
                        )
                    }
                }

                // --- Interactive Tip + Tajweed Guide Link ---
                HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))

                Text(
                    text = stringResource(Res.string.guided_legend_tap_tip),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.primaryContainer.alpha(0.55f),
                    border = BorderStroke(1.dp, colorScheme.primary.alpha(0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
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

                Spacer(Modifier.height(4.dp))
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
    visualSample: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = shapes.medium,
                color = colorScheme.surface,
                border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.55f)),
                modifier = Modifier
                    .width(122.dp)
                    .heightIn(min = 50.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    visualSample()
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (swatchColor != null) {
                        Box(
                            modifier = Modifier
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
        }
    }
}
