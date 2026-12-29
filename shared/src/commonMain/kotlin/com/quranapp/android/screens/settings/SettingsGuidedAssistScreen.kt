package com.quranapp.android.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.reader.guided.ChunkBoxesMiniPreview
import com.quranapp.android.components.reader.guided.GuidedLegendSheet
import com.quranapp.android.components.reader.guided.GuidedPresetSelector
import com.quranapp.android.components.reader.guided.GuidedTogglePreviewCard
import com.quranapp.android.components.reader.guided.GuidedTranslationModeCard
import com.quranapp.android.components.reader.guided.GuidedTransliterationModeCard
import com.quranapp.android.components.reader.guided.GuidedWaqafSection
import com.quranapp.android.components.reader.guided.LiveGuidedWordsPreview
import com.quranapp.android.components.reader.guided.LocalGuidedTextMeasurer
import com.quranapp.android.components.reader.guided.PointerFocusMiniPreview
import com.quranapp.android.components.reader.guided.SilentContrastLivePreview
import com.quranapp.android.components.reader.guided.colorVisionModeTitle
import com.quranapp.android.components.settings.ListItemCategoryLabel
import com.quranapp.android.components.settings.SettingsItem
import com.quranapp.android.components.settings.SimpleLettersSheet
import com.quranapp.android.components.settings.ligatureConfigStatusLabel
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_quran_script
import com.quranapp.android.generated.resources.dr_icon_theme
import com.quranapp.android.generated.resources.guided_chunk_boxes_sub
import com.quranapp.android.generated.resources.guided_chunk_boxes_title
import com.quranapp.android.generated.resources.guided_color_vision_title
import com.quranapp.android.generated.resources.guided_dim_allah_alif_sub
import com.quranapp.android.generated.resources.guided_dim_allah_alif_title
import com.quranapp.android.generated.resources.guided_dim_idgham_kamil_nun_sub
import com.quranapp.android.generated.resources.guided_dim_idgham_kamil_nun_title
import com.quranapp.android.generated.resources.guided_dim_iqlab_nun_sub
import com.quranapp.android.generated.resources.guided_dim_iqlab_nun_title
import com.quranapp.android.generated.resources.guided_dim_ta_marbutah_dots_sub
import com.quranapp.android.generated.resources.guided_dim_ta_marbutah_dots_title
import com.quranapp.android.generated.resources.guided_gharib_cues_sub
import com.quranapp.android.generated.resources.guided_gharib_cues_title
import com.quranapp.android.generated.resources.guided_ghost_vowels_sub
import com.quranapp.android.generated.resources.guided_ghost_vowels_title
import com.quranapp.android.generated.resources.guided_ghunnah_accent_sub
import com.quranapp.android.generated.resources.guided_ghunnah_accent_title
import com.quranapp.android.generated.resources.guided_highlight_gharib_marks_sub
import com.quranapp.android.generated.resources.guided_highlight_gharib_marks_title
import com.quranapp.android.generated.resources.guided_highlight_sad_sin_sub
import com.quranapp.android.generated.resources.guided_highlight_sad_sin_title
import com.quranapp.android.generated.resources.guided_legend_chip
import com.quranapp.android.generated.resources.guided_madd6_wave_sub
import com.quranapp.android.generated.resources.guided_madd6_wave_title
import com.quranapp.android.generated.resources.guided_open_arrow
import com.quranapp.android.generated.resources.guided_pointer_focus_sub
import com.quranapp.android.generated.resources.guided_pointer_focus_title
import com.quranapp.android.generated.resources.guided_preview_boxed
import com.quranapp.android.generated.resources.guided_preview_plain
import com.quranapp.android.generated.resources.guided_qalqalah_accent_sub
import com.quranapp.android.generated.resources.guided_qalqalah_accent_title
import com.quranapp.android.generated.resources.guided_qiraat_badge
import com.quranapp.android.generated.resources.guided_qiraat_desc
import com.quranapp.android.generated.resources.guided_qiraat_title
import com.quranapp.android.generated.resources.guided_silent_contrast
import com.quranapp.android.generated.resources.guided_stop_harakah_sub
import com.quranapp.android.generated.resources.guided_stop_harakah_title
import com.quranapp.android.generated.resources.guided_tajweed_banner_sub
import com.quranapp.android.generated.resources.guided_tajweed_banner_title
import com.quranapp.android.generated.resources.guided_tanwin_idgham_sub
import com.quranapp.android.generated.resources.guided_tanwin_idgham_title
import com.quranapp.android.generated.resources.guided_tanwin_madiwad_sub
import com.quranapp.android.generated.resources.guided_tanwin_madiwad_title
import com.quranapp.android.generated.resources.guided_tanwin_nunwiqayah_sub
import com.quranapp.android.generated.resources.guided_tanwin_nunwiqayah_title
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.generated.resources.reader_show_juz_hizb_dividers_sub
import com.quranapp.android.generated.resources.reader_show_juz_hizb_dividers_title
import com.quranapp.android.generated.resources.settings_disable_ligatures_title
import com.quranapp.android.generated.resources.settings_guided_assist_title
import com.quranapp.android.generated.resources.settings_guided_section_focus
import com.quranapp.android.generated.resources.settings_guided_section_related
import com.quranapp.android.generated.resources.settings_guided_section_silent
import com.quranapp.android.generated.resources.settings_guided_section_tajweed
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.rememberLpmqFontFamily
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun SettingsGuidedAssistScreen() {
    val navController = LocalSettingsNavController.current
    val scope = rememberCoroutineScope()
    val config = GuidedReadingPreferences.observeConfig()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val showJuzHizbDividers = ReaderPreferences.observeShowJuzHizbDividers()
    val isDark = ThemeUtils.observeDarkTheme()
    val lpmqFont = rememberLpmqFontFamily()
    val sharedTextMeasurer = rememberTextMeasurer(cacheSize = 128)
    val ligatureFeatures = remember(ligatureConfig) { arabicFontFeatureSettings(ligatureConfig) }
    val targetFontSizeSp = (28f * arabicSizeMult).coerceIn(16f, 58f)

    var showLegendSheet by rememberSaveable { mutableStateOf(false) }
    var showSimpleLettersSheet by rememberSaveable { mutableStateOf(false) }

    val previewArabicStyle = remember(lpmqFont, ligatureFeatures, targetFontSizeSp) {
        TextStyle(
            fontFamily = lpmqFont,
            fontSize = targetFontSizeSp.sp,
            lineHeight = (targetFontSizeSp * 1.92f).sp,
            textAlign = TextAlign.Center,
            fontFeatureSettings = ligatureFeatures,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
        )
    }

    val previewBaseConfig = remember(config.silentDimAlpha, config.colorVisionMode) {
        GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY).copy(
            silentDimAlpha = config.silentDimAlpha.coerceAtMost(0.24f),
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

    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(Res.string.settings_guided_assist_title),
                actions = {
                    TextButton(onClick = { showLegendSheet = true }) {
                        Text(
                            text = stringResource(Res.string.guided_legend_chip),
                            style = typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        CompositionLocalProvider(LocalGuidedTextMeasurer provides sharedTextMeasurer) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 120.dp + paddingValues.calculateBottomPadding(),
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues.withoutBottom()),
            ) {
                // 1. Master Preset
                item(key = "preset") {
                    GuidedPresetSelector(
                        config = config,
                        onSelectPreset = { preset ->
                            scope.launch { GuidedReadingPreferences.applyPreset(preset) }
                        },
                    )
                }

                item(key = "div_1") {
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // 2. Waqaf Guidance
                item(key = "waqaf") {
                    GuidedWaqafSection(
                        config = config,
                        previewArabicStyle = previewArabicStyle,
                        isDark = isDark,
                        onSelectLevel = { level ->
                            scope.launch { GuidedReadingPreferences.setWaqafLevel(level) }
                        },
                    )
                }

                item(key = "div_2") {
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // 3. Silent Letter Contrast
                item(key = "silent_contrast") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.guided_silent_contrast),
                                style = typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = "${(config.silentDimAlpha * 100).roundToInt()}%",
                                style = typography.labelMedium,
                                color = colorScheme.primary,
                            )
                        }

                        Slider(
                            value = config.silentDimAlpha,
                            onValueChange = { alpha ->
                                scope.launch { GuidedReadingPreferences.setSilentDimAlpha(alpha) }
                            },
                            valueRange = 0.15f..1.0f,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        SilentContrastLivePreview(
                            silentDimAlpha = config.silentDimAlpha,
                            arabicTextStyle = previewArabicStyle,
                            isDark = isDark,
                        )
                    }
                }

                item(key = "div_3") {
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // 4. Focus & Layout
                item(key = "sec_focus") {
                    ListItemCategoryLabel(title = stringResource(Res.string.settings_guided_section_focus))
                }

                item(key = "pointer_focus") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_pointer_focus_title),
                        subtitle = stringResource(Res.string.guided_pointer_focus_sub),
                        checked = config.pointerFocusEnabled,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setPointerFocus(it) } },
                        offPreview = { PointerFocusMiniPreview(enabled = false, arabicTextStyle = previewArabicStyle, isDark = isDark) },
                        onPreview = { PointerFocusMiniPreview(enabled = true, arabicTextStyle = previewArabicStyle, isDark = isDark) },
                    )
                }

                item(key = "chunk_boxes") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_chunk_boxes_title),
                        subtitle = stringResource(Res.string.guided_chunk_boxes_sub),
                        checked = config.chunkBoxesEnabled,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setChunkBoxesEnabled(it) } },
                        offLabel = stringResource(Res.string.guided_preview_plain),
                        onLabel = stringResource(Res.string.guided_preview_boxed),
                        offPreview = { ChunkBoxesMiniPreview(boxed = false, arabicTextStyle = previewArabicStyle, isDark = isDark) },
                        onPreview = { ChunkBoxesMiniPreview(boxed = true, arabicTextStyle = previewArabicStyle, isDark = isDark) },
                    )
                }

                item(key = "juz_hizb_dividers") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colorScheme.surfaceContainerLow)
                            .clickable {
                                scope.launch { ReaderPreferences.setShowJuzHizbDividers(!showJuzHizbDividers) }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.reader_show_juz_hizb_dividers_title),
                                style = typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(Res.string.reader_show_juz_hizb_dividers_sub),
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = showJuzHizbDividers,
                            onCheckedChange = {
                                scope.launch { ReaderPreferences.setShowJuzHizbDividers(it) }
                            },
                        )
                    }
                }

                item(key = "translit_mode") {
                    GuidedTransliterationModeCard(
                        mode = config.transliterationMode,
                        onSelect = { scope.launch { GuidedReadingPreferences.setTransliterationMode(it) } },
                        style = config.transliterationStyle,
                        onSelectStyle = { scope.launch { GuidedReadingPreferences.setTransliterationStyle(it) } },
                    )
                }

                item(key = "translation_mode") {
                    GuidedTranslationModeCard(
                        mode = config.translationMode,
                        onSelect = { scope.launch { GuidedReadingPreferences.setTranslationMode(it) } },
                    )
                }

                item(key = "div_4") {
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // 5. Silent & Dimmed Marks
                item(key = "sec_silent") {
                    ListItemCategoryLabel(title = stringResource(Res.string.settings_guided_section_silent))
                }

                item(key = "dim_allah_alif") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_dim_allah_alif_title),
                        subtitle = stringResource(Res.string.guided_dim_allah_alif_sub),
                        checked = config.dimLafdzulJalalahAlif,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimLafdzulJalalahAlif(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 1,
                                sampleMsiText = "بِسْمِ اللّٰهِ",
                                previewConfig = previewBaseConfig.copy(dimLafdzulJalalahAlif = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 1,
                                sampleMsiText = "بِسْمِ اللّٰهِ",
                                previewConfig = previewBaseConfig.copy(dimLafdzulJalalahAlif = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "stop_harakah") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_stop_harakah_title),
                        subtitle = stringResource(Res.string.guided_stop_harakah_sub),
                        checked = config.stopHarakahDimEnabled,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setStopHarakahDim(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 2,
                                sampleMsiText = "الْعٰلَمِيْنَ",
                                previewConfig = previewBaseConfig.copy(stopHarakahDimEnabled = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 2,
                                sampleMsiText = "الْعٰلَمِيْنَ",
                                previewConfig = previewBaseConfig.copy(stopHarakahDimEnabled = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "dim_ta_marbutah") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_dim_ta_marbutah_dots_title),
                        subtitle = stringResource(Res.string.guided_dim_ta_marbutah_dots_sub),
                        checked = config.dimTaMarbutahDots,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTaMarbutahDots(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 101,
                                ayahNo = 1,
                                sampleMsiText = "اَلْقَارِعَةُ",
                                previewConfig = previewBaseConfig.copy(
                                    stopHarakahDimEnabled = true,
                                    dimTaMarbutahDots = false,
                                ),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 101,
                                ayahNo = 1,
                                sampleMsiText = "اَلْقَارِعَةُ",
                                previewConfig = previewBaseConfig.copy(
                                    stopHarakahDimEnabled = true,
                                    dimTaMarbutahDots = true,
                                ),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "tanwin_idgham") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_tanwin_idgham_title),
                        subtitle = stringResource(Res.string.guided_tanwin_idgham_sub),
                        checked = config.dimTanwinIdgham,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTanwinIdgham(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 2,
                                ayahNo = 5,
                                sampleMsiText = "هُدًى مِّنْ",
                                previewConfig = previewBaseConfig.copy(dimTanwinIdgham = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 2,
                                ayahNo = 5,
                                sampleMsiText = "هُدًى مِّنْ",
                                previewConfig = previewBaseConfig.copy(dimTanwinIdgham = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "tanwin_madiwad") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_tanwin_madiwad_title),
                        subtitle = stringResource(Res.string.guided_tanwin_madiwad_sub),
                        checked = config.dimTanwinMadIwad,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTanwinMadIwad(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 78,
                                ayahNo = 6,
                                sampleMsiText = "مِهٰدًا",
                                previewConfig = previewBaseConfig.copy(dimTanwinMadIwad = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 78,
                                ayahNo = 6,
                                sampleMsiText = "مِهٰدًا",
                                previewConfig = previewBaseConfig.copy(dimTanwinMadIwad = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "tanwin_nunwiqayah") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_tanwin_nunwiqayah_title),
                        subtitle = stringResource(Res.string.guided_tanwin_nunwiqayah_sub),
                        checked = config.dimTanwinNunWiqayah,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTanwinNunWiqayah(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 2,
                                ayahNo = 180,
                                sampleMsiText = "خَيْرًا ۨالْوَصِيَّةُ",
                                previewConfig = previewBaseConfig.copy(dimTanwinNunWiqayah = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 2,
                                ayahNo = 180,
                                sampleMsiText = "خَيْرًا ۨالْوَصِيَّةُ",
                                previewConfig = previewBaseConfig.copy(dimTanwinNunWiqayah = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "dim_iqlab_nun") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_dim_iqlab_nun_title),
                        subtitle = stringResource(Res.string.guided_dim_iqlab_nun_sub),
                        checked = config.dimIqlabSilentNun,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimIqlabSilentNun(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 104,
                                ayahNo = 4,
                                sampleMsiText = "لَيُنْۢبَذَنَّ",
                                previewConfig = previewBaseConfig.copy(
                                    ghunnahAccentEnabled = true,
                                    dimIqlabSilentNun = false,
                                ),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 104,
                                ayahNo = 4,
                                sampleMsiText = "لَيُنْۢبَذَنَّ",
                                previewConfig = previewBaseConfig.copy(
                                    ghunnahAccentEnabled = true,
                                    dimIqlabSilentNun = true,
                                ),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "dim_idgham_kamil") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_dim_idgham_kamil_nun_title),
                        subtitle = stringResource(Res.string.guided_dim_idgham_kamil_nun_sub),
                        checked = config.dimIdghamKamilNun,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimIdghamKamilNun(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 2,
                                ayahNo = 22,
                                sampleMsiText = "مِنْ مَّاۤءٍ",
                                previewConfig = previewBaseConfig.copy(
                                    ghunnahAccentEnabled = true,
                                    dimIdghamKamilNun = false,
                                ),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 2,
                                ayahNo = 22,
                                sampleMsiText = "مِنْ مَّاۤءٍ",
                                previewConfig = previewBaseConfig.copy(
                                    ghunnahAccentEnabled = true,
                                    dimIdghamKamilNun = true,
                                ),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "div_5") {
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // 6. Tajweed & Rare Cues
                item(key = "sec_tajweed") {
                    ListItemCategoryLabel(title = stringResource(Res.string.settings_guided_section_tajweed))
                }

                item(key = "ghunnah") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_ghunnah_accent_title),
                        subtitle = stringResource(Res.string.guided_ghunnah_accent_sub),
                        checked = config.ghunnahAccentEnabled,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setGhunnahAccent(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 108,
                                ayahNo = 1,
                                sampleMsiText = "اِنَّآ",
                                previewConfig = previewBaseConfig.copy(ghunnahAccentEnabled = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 108,
                                ayahNo = 1,
                                sampleMsiText = "اِنَّآ",
                                previewConfig = previewBaseConfig.copy(ghunnahAccentEnabled = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "qalqalah") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_qalqalah_accent_title),
                        subtitle = stringResource(Res.string.guided_qalqalah_accent_sub),
                        checked = config.qalqalahDotEnabled,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setQalqalahDot(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 96,
                                ayahNo = 1,
                                sampleMsiText = "اِقْرَأْ",
                                previewConfig = previewBaseConfig.copy(qalqalahDotEnabled = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 96,
                                ayahNo = 1,
                                sampleMsiText = "اِقْرَأْ",
                                previewConfig = previewBaseConfig.copy(qalqalahDotEnabled = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "madd6") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_madd6_wave_title),
                        subtitle = stringResource(Res.string.guided_madd6_wave_sub),
                        checked = config.boldMadd6WaveEnabled,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setBoldMadd6WaveEnabled(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 7,
                                sampleMsiText = "الضَّاۤلِّيْنَ",
                                previewConfig = previewBaseConfig.copy(boldMadd6WaveEnabled = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 7,
                                sampleMsiText = "الضَّاۤلِّيْنَ",
                                previewConfig = previewBaseConfig.copy(boldMadd6WaveEnabled = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "ghost_vowels") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_ghost_vowels_title),
                        subtitle = stringResource(Res.string.guided_ghost_vowels_sub),
                        checked = config.ghostVowelsEnabled,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setGhostVowels(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 6,
                                sampleMsiText = "اهْدِنَا",
                                previewConfig = previewBaseConfig.copy(ghostVowelsEnabled = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 1,
                                ayahNo = 6,
                                sampleMsiText = "اهْدِنَا",
                                previewConfig = previewBaseConfig.copy(ghostVowelsEnabled = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "sad_sin") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_highlight_sad_sin_title),
                        subtitle = stringResource(Res.string.guided_highlight_sad_sin_sub),
                        checked = config.highlightSadSinCue,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setHighlightSadSinCue(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 2,
                                ayahNo = 245,
                                sampleMsiText = "وَيَبْصُۣطُ",
                                previewConfig = previewBaseConfig.copy(highlightSadSinCue = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 2,
                                ayahNo = 245,
                                sampleMsiText = "وَيَبْصُۣطُ",
                                previewConfig = previewBaseConfig.copy(highlightSadSinCue = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "gharib_marks") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_highlight_gharib_marks_title),
                        subtitle = stringResource(Res.string.guided_highlight_gharib_marks_sub),
                        checked = config.highlightGharibMarks,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setHighlightGharibMarks(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 11,
                                ayahNo = 41,
                                sampleMsiText = "مَجْرٰ۪ىهَا",
                                previewConfig = previewBaseConfig.copy(highlightGharibMarks = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 11,
                                ayahNo = 41,
                                sampleMsiText = "مَجْرٰ۪ىهَا",
                                previewConfig = previewBaseConfig.copy(highlightGharibMarks = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "gharib_cues") {
                    GuidedTogglePreviewCard(
                        title = stringResource(Res.string.guided_gharib_cues_title),
                        subtitle = stringResource(Res.string.guided_gharib_cues_sub),
                        checked = config.showGharibCues,
                        onCheckedChange = { scope.launch { GuidedReadingPreferences.setShowGharibCues(it) } },
                        offPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 11,
                                ayahNo = 41,
                                sampleMsiText = "مَجْرٰ۪ىهَا",
                                previewConfig = previewBaseConfig.copy(showGharibCues = false),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                        onPreview = {
                            LiveGuidedWordsPreview(
                                surahNo = 11,
                                ayahNo = 41,
                                sampleMsiText = "مَجْرٰ۪ىهَا",
                                previewConfig = previewBaseConfig.copy(showGharibCues = true),
                                arabicTextStyle = previewArabicStyle,
                                isDark = isDark,
                            )
                        },
                    )
                }

                item(key = "div_6") {
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // 7. Related cross-links (single source of truth, no duplicate inline controls)
                item(key = "sec_related") {
                    ListItemCategoryLabel(title = stringResource(Res.string.settings_guided_section_related))
                }

                item(key = "link_color_vision") {
                    SettingsItem(
                        title = Res.string.guided_color_vision_title,
                        subtitleStr = colorVisionModeTitle(config.colorVisionMode),
                        icon = Res.drawable.dr_icon_theme,
                    ) { navController.navigate(SettingRoutes.APPEARANCE) }
                }

                item(key = "link_simple_letters") {
                    SettingsItem(
                        title = Res.string.settings_disable_ligatures_title,
                        subtitleStr = ligatureConfigStatusLabel(ligatureConfig),
                        icon = Res.drawable.dr_icon_quran_script,
                    ) { showSimpleLettersSheet = true }
                }

                // Official Qira'at / Riwayah Standard Card
                item(key = "qiraat_card") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(Res.string.guided_qiraat_title),
                                    style = typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface,
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.guided_qiraat_badge),
                                        style = typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = stringResource(Res.string.guided_qiraat_desc),
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item(key = "tajweed_banner") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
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
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }

    GuidedLegendSheet(
        isOpen = showLegendSheet,
        config = config,
        onDismiss = { showLegendSheet = false },
        onOpenAssist = { showLegendSheet = false },
    )

    SimpleLettersSheet(
        isOpen = showSimpleLettersSheet,
        onDismiss = { showSimpleLettersSheet = false },
    )
}
