package com.quranapp.android.components.reader.guided

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.components.settings.SimpleLettersControls
import com.quranapp.android.components.settings.ligatureConfigStatusLabel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_quran_script
import com.quranapp.android.generated.resources.guided_chunk_boxes_sub
import com.quranapp.android.generated.resources.guided_chunk_boxes_title
import com.quranapp.android.generated.resources.guided_color_vision_sub
import com.quranapp.android.generated.resources.guided_color_vision_title
import com.quranapp.android.generated.resources.guided_dim_allah_alif_sub
import com.quranapp.android.generated.resources.guided_dim_allah_alif_title
import com.quranapp.android.generated.resources.guided_dim_idgham_kamil_nun_sub
import com.quranapp.android.generated.resources.guided_dim_idgham_kamil_nun_title
import com.quranapp.android.generated.resources.guided_dim_iqlab_nun_sub
import com.quranapp.android.generated.resources.guided_dim_iqlab_nun_title
import com.quranapp.android.generated.resources.guided_dim_ta_marbutah_dots_sub
import com.quranapp.android.generated.resources.guided_dim_ta_marbutah_dots_title
import com.quranapp.android.generated.resources.guided_font_size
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
import com.quranapp.android.generated.resources.guided_latin_verse_numbers_sub
import com.quranapp.android.generated.resources.guided_latin_verse_numbers_title
import com.quranapp.android.generated.resources.guided_legend_chip
import com.quranapp.android.generated.resources.guided_madd6_wave_sub
import com.quranapp.android.generated.resources.guided_madd6_wave_title
import com.quranapp.android.generated.resources.guided_master_assist
import com.quranapp.android.generated.resources.guided_mode_hidden
import com.quranapp.android.generated.resources.guided_mode_off
import com.quranapp.android.generated.resources.guided_mode_on_focus
import com.quranapp.android.generated.resources.guided_mode_per_ayah
import com.quranapp.android.generated.resources.guided_mode_per_chunk
import com.quranapp.android.generated.resources.guided_open_arrow
import com.quranapp.android.generated.resources.guided_pointer_focus_sub
import com.quranapp.android.generated.resources.guided_pointer_focus_title
import com.quranapp.android.generated.resources.guided_preset_custom_label
import com.quranapp.android.generated.resources.guided_preset_custom_short
import com.quranapp.android.generated.resources.guided_preset_custom_summary
import com.quranapp.android.generated.resources.guided_preset_easy_label
import com.quranapp.android.generated.resources.guided_preset_easy_short
import com.quranapp.android.generated.resources.guided_preset_easy_summary
import com.quranapp.android.generated.resources.guided_preset_intermediate_label
import com.quranapp.android.generated.resources.guided_preset_intermediate_short
import com.quranapp.android.generated.resources.guided_preset_intermediate_summary
import com.quranapp.android.generated.resources.guided_preset_standard_label
import com.quranapp.android.generated.resources.guided_preset_standard_short
import com.quranapp.android.generated.resources.guided_preset_standard_summary
import com.quranapp.android.generated.resources.guided_preview_arabic_digits
import com.quranapp.android.generated.resources.guided_preview_boxed
import com.quranapp.android.generated.resources.guided_preview_latin_digits
import com.quranapp.android.generated.resources.guided_preview_plain
import com.quranapp.android.generated.resources.guided_qalqalah_accent_sub
import com.quranapp.android.generated.resources.guided_qalqalah_accent_title
import com.quranapp.android.generated.resources.guided_qiraat_badge
import com.quranapp.android.generated.resources.guided_qiraat_desc
import com.quranapp.android.generated.resources.guided_qiraat_title
import com.quranapp.android.generated.resources.guided_reading_aids
import com.quranapp.android.generated.resources.guided_sheet_title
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
import com.quranapp.android.generated.resources.guided_transl_on_focus_desc
import com.quranapp.android.generated.resources.guided_transl_per_ayah_desc
import com.quranapp.android.generated.resources.guided_transl_per_chunk_desc
import com.quranapp.android.generated.resources.guided_translation_title
import com.quranapp.android.generated.resources.guided_translit_on_focus_desc
import com.quranapp.android.generated.resources.guided_translit_per_ayah_desc
import com.quranapp.android.generated.resources.guided_translit_per_chunk_desc
import com.quranapp.android.generated.resources.guided_transliteration_title
import com.quranapp.android.generated.resources.guided_waqaf_easy_desc
import com.quranapp.android.generated.resources.guided_waqaf_easy_label
import com.quranapp.android.generated.resources.guided_waqaf_guidance
import com.quranapp.android.generated.resources.guided_waqaf_intermediate_desc
import com.quranapp.android.generated.resources.guided_waqaf_intermediate_label
import com.quranapp.android.generated.resources.guided_waqaf_standard_desc
import com.quranapp.android.generated.resources.guided_waqaf_standard_label
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.generated.resources.settings_disable_ligatures_title
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.reader.guided.GuidedTranslationMode
import com.quranapp.android.reader.guided.GuidedTransliterationMode
import com.quranapp.android.reader.guided.WaqafLevel
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.ReaderTextSizeUtils
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun GuidedAssistSheet(
    isOpen: Boolean,
    config: GuidedReadingConfig,
    onDismiss: () -> Unit,
    onOpenLegend: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val isDark = ThemeUtils.observeDarkTheme()
    val lpmqFont = FontFamily(Font(Res.font.lpmq_isep_misbah))
    val ligatureFeatures = remember(ligatureConfig) { arabicFontFeatureSettings(ligatureConfig) }
    val targetFontSizeSp = (28f * arabicSizeMult).coerceIn(16f, 58f)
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

    BottomSheet(
        isOpen = isOpen,
        onDismiss = onDismiss,
        icon = Res.drawable.dr_icon_quran_script,
        title = stringResource(Res.string.guided_sheet_title),
        actions = onOpenLegend?.let { openLegend ->
            {
                TextButton(onClick = openLegend) {
                    Text(
                        text = stringResource(Res.string.guided_legend_chip),
                        style = typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // --- Master Reading Assist Preset Slider ---
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.guided_master_assist),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = presetLabel(config.preset),
                        style = typography.labelMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Text(
                    text = presetSummary(config.preset),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )

                val presetRows = listOf(
                    listOf(GuidedAssistPreset.EASY, GuidedAssistPreset.INTERMEDIATE),
                    listOf(GuidedAssistPreset.STANDARD, GuidedAssistPreset.CUSTOM),
                )
                presetRows.forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowPresets.forEach { preset ->
                            val selected = config.preset == preset
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(shapes.medium)
                                    .clickable {
                                        scope.launch { GuidedReadingPreferences.applyPreset(preset) }
                                    },
                                shape = shapes.medium,
                                color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colorScheme.primary else colorScheme.outlineVariant,
                                ),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = presetShortLabel(preset),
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

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

            // --- 3-Level Waqaf Slider ---
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.guided_waqaf_guidance),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = waqafLabel(config.waqafLevel),
                        style = typography.labelMedium,
                        color = colorScheme.primary,
                    )
                }

                Text(
                    text = waqafDescription(config.waqafLevel),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )

                Slider(
                    value = config.waqafLevel.level.toFloat(),
                    onValueChange = { raw ->
                        val level = WaqafLevel.fromLevel(raw.roundToInt().coerceIn(1, 3))
                        if (level != config.waqafLevel) {
                            scope.launch { GuidedReadingPreferences.setWaqafLevel(level) }
                        }
                    },
                    valueRange = 1f..3f,
                    steps = 1,
                    modifier = Modifier.fillMaxWidth(),
                )

                WaqafLevelLivePreviewStrip(
                    level = config.waqafLevel,
                    arabicTextStyle = previewArabicStyle,
                    isDark = isDark,
                    colorVisionMode = config.colorVisionMode,
                )
            }

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

            // --- Arabic Font Size Slider ---
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.guided_font_size),
                        style = typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = "${ReaderTextSizeUtils.calculateProgressText(arabicSizeMult)}%",
                        style = typography.labelMedium,
                        color = colorScheme.primary,
                    )
                }

                Slider(
                    value = arabicSizeMult.coerceIn(0.5f, 2.0f),
                    onValueChange = { value ->
                        val snapped = (value * 20f).roundToInt() / 20f
                        scope.launch { ReaderPreferences.setArabicTextSizeMultiplier(snapped) }
                    },
                    valueRange = 0.5f..2.0f,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // --- Silent Letter Opacity ---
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

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

            // --- Color Vision Accessibility Palette ---
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.guided_color_vision_title),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = colorVisionModeTitle(config.colorVisionMode),
                        style = typography.labelMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Text(
                    text = stringResource(Res.string.guided_color_vision_sub),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )

                ColorVisionModeSelector(
                    selected = config.colorVisionMode,
                    isDark = isDark,
                    onSelect = { mode ->
                        scope.launch { GuidedReadingPreferences.setColorVisionMode(mode) }
                    },
                )
            }

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

            // --- Individual Feature Toggles ---
            Text(
                text = stringResource(Res.string.guided_reading_aids),
                style = typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )

            GuidedTogglePreviewCard(
                title = stringResource(Res.string.guided_pointer_focus_title),
                subtitle = stringResource(Res.string.guided_pointer_focus_sub),
                checked = config.pointerFocusEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setPointerFocus(it) } },
                offPreview = { PointerFocusMiniPreview(enabled = false, arabicTextStyle = previewArabicStyle, isDark = isDark) },
                onPreview = { PointerFocusMiniPreview(enabled = true, arabicTextStyle = previewArabicStyle, isDark = isDark) },
            )

            // --- Transliterasi Indonesia (Off / On Focus / Per Chunk / Per Ayah) ---
            val modeOff = stringResource(Res.string.guided_mode_off)
            val modeOnFocus = stringResource(Res.string.guided_mode_on_focus)
            val modePerChunk = stringResource(Res.string.guided_mode_per_chunk)
            val modePerAyah = stringResource(Res.string.guided_mode_per_ayah)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(Res.string.guided_transliteration_title),
                        style = typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = when (config.transliterationMode) {
                            GuidedTransliterationMode.OFF -> stringResource(Res.string.guided_mode_hidden)
                            GuidedTransliterationMode.ON_FOCUS -> stringResource(Res.string.guided_translit_on_focus_desc)
                            GuidedTransliterationMode.PER_CHUNK -> stringResource(Res.string.guided_translit_per_chunk_desc)
                            GuidedTransliterationMode.PER_AYAH -> stringResource(Res.string.guided_translit_per_ayah_desc)
                        },
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                val rows = listOf(
                    listOf(
                        GuidedTransliterationMode.OFF to modeOff,
                        GuidedTransliterationMode.ON_FOCUS to modeOnFocus,
                    ),
                    listOf(
                        GuidedTransliterationMode.PER_CHUNK to modePerChunk,
                        GuidedTransliterationMode.PER_AYAH to modePerAyah,
                    ),
                )
                rows.forEach { rowModes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowModes.forEach { (mode, label) ->
                            val selected = config.transliterationMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(shapes.medium)
                                    .clickable {
                                        scope.launch { GuidedReadingPreferences.setTransliterationMode(mode) }
                                    },
                                shape = shapes.medium,
                                color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colorScheme.primary else colorScheme.outlineVariant,
                                ),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- Terjemahan Indonesia (Off / On Focus / Per Chunk / Per Ayah) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(Res.string.guided_translation_title),
                        style = typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = when (config.translationMode) {
                            GuidedTranslationMode.OFF -> stringResource(Res.string.guided_mode_hidden)
                            GuidedTranslationMode.ON_FOCUS -> stringResource(Res.string.guided_transl_on_focus_desc)
                            GuidedTranslationMode.PER_CHUNK -> stringResource(Res.string.guided_transl_per_chunk_desc)
                            GuidedTranslationMode.PER_AYAH -> stringResource(Res.string.guided_transl_per_ayah_desc)
                        },
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                val translRows = listOf(
                    listOf(
                        GuidedTranslationMode.OFF to modeOff,
                        GuidedTranslationMode.ON_FOCUS to modeOnFocus,
                    ),
                    listOf(
                        GuidedTranslationMode.PER_CHUNK to modePerChunk,
                        GuidedTranslationMode.PER_AYAH to modePerAyah,
                    ),
                )
                translRows.forEach { rowModes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowModes.forEach { (mode, label) ->
                            val selected = config.translationMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(shapes.medium)
                                    .clickable {
                                        scope.launch { GuidedReadingPreferences.setTranslationMode(mode) }
                                    },
                                shape = shapes.medium,
                                color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colorScheme.primary else colorScheme.outlineVariant,
                                ),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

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

            GuidedTogglePreviewCard(
                title = stringResource(Res.string.guided_latin_verse_numbers_title),
                subtitle = stringResource(Res.string.guided_latin_verse_numbers_sub),
                checked = config.useLatinVerseNumbers,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setUseLatinVerseNumbers(it) } },
                offLabel = stringResource(Res.string.guided_preview_arabic_digits),
                onLabel = stringResource(Res.string.guided_preview_latin_digits),
                offPreview = {
                    VerseNumberStylePreview(useLatinDigits = false, arabicTextStyle = previewArabicStyle)
                },
                onPreview = {
                    VerseNumberStylePreview(useLatinDigits = true, arabicTextStyle = previewArabicStyle)
                },
            )

            GuidedTogglePreviewCard(
                title = stringResource(Res.string.guided_chunk_boxes_title),
                subtitle = stringResource(Res.string.guided_chunk_boxes_sub),
                checked = config.chunkBoxesEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setChunkBoxesEnabled(it) } },
                offLabel = stringResource(Res.string.guided_preview_plain),
                onLabel = stringResource(Res.string.guided_preview_boxed),
                offPreview = {
                    ChunkBoxesMiniPreview(boxed = false, arabicTextStyle = previewArabicStyle, isDark = isDark)
                },
                onPreview = {
                    ChunkBoxesMiniPreview(boxed = true, arabicTextStyle = previewArabicStyle, isDark = isDark)
                },
            )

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

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

            // --- Simple Letters (Per-Group Ligature Toggles with Live Previews) ---
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.settings_disable_ligatures_title),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = ligatureConfigStatusLabel(ligatureConfig),
                        style = typography.labelMedium,
                        color = if (ligatureConfig.anyUnstacked) {
                            colorScheme.primary
                        } else {
                            colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (ligatureConfig.anyUnstacked) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }

                SimpleLettersControls()
            }

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

            // --- Official Qira'at / Riwayah Standard Card ---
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

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.25f)),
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

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun presetShortLabel(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> stringResource(Res.string.guided_preset_easy_short)
    GuidedAssistPreset.INTERMEDIATE -> stringResource(Res.string.guided_preset_intermediate_short)
    GuidedAssistPreset.STANDARD -> stringResource(Res.string.guided_preset_standard_short)
    GuidedAssistPreset.CUSTOM -> stringResource(Res.string.guided_preset_custom_short)
}

@Composable
private fun presetLabel(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> stringResource(Res.string.guided_preset_easy_label)
    GuidedAssistPreset.INTERMEDIATE -> stringResource(Res.string.guided_preset_intermediate_label)
    GuidedAssistPreset.STANDARD -> stringResource(Res.string.guided_preset_standard_label)
    GuidedAssistPreset.CUSTOM -> stringResource(Res.string.guided_preset_custom_label)
}

@Composable
private fun presetSummary(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> stringResource(Res.string.guided_preset_easy_summary)
    GuidedAssistPreset.INTERMEDIATE -> stringResource(Res.string.guided_preset_intermediate_summary)
    GuidedAssistPreset.STANDARD -> stringResource(Res.string.guided_preset_standard_summary)
    GuidedAssistPreset.CUSTOM -> stringResource(Res.string.guided_preset_custom_summary)
}

@Composable
private fun waqafLabel(level: WaqafLevel): String = when (level) {
    WaqafLevel.EASY -> stringResource(Res.string.guided_waqaf_easy_label)
    WaqafLevel.INTERMEDIATE -> stringResource(Res.string.guided_waqaf_intermediate_label)
    WaqafLevel.STANDARD -> stringResource(Res.string.guided_waqaf_standard_label)
}

@Composable
private fun waqafDescription(level: WaqafLevel): String = when (level) {
    WaqafLevel.EASY -> stringResource(Res.string.guided_waqaf_easy_desc)
    WaqafLevel.INTERMEDIATE -> stringResource(Res.string.guided_waqaf_intermediate_desc)
    WaqafLevel.STANDARD -> stringResource(Res.string.guided_waqaf_standard_desc)
}
