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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.components.settings.SettingsItem
import com.quranapp.android.components.settings.SimpleLettersSheet
import com.quranapp.android.components.settings.ligatureConfigStatusLabel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_quran_script
import com.quranapp.android.generated.resources.dr_icon_settings
import com.quranapp.android.generated.resources.dr_icon_theme
import com.quranapp.android.generated.resources.ic_reading_flow
import com.quranapp.android.generated.resources.guided_chunk_boxes_sub
import com.quranapp.android.generated.resources.guided_chunk_boxes_title
import com.quranapp.android.generated.resources.guided_color_vision_title
import com.quranapp.android.generated.resources.guided_customize_rules_sub
import com.quranapp.android.generated.resources.guided_customize_rules_title
import com.quranapp.android.generated.resources.guided_font_size
import com.quranapp.android.generated.resources.guided_legend_chip
import com.quranapp.android.generated.resources.guided_master_assist
import com.quranapp.android.generated.resources.guided_mode_hidden
import com.quranapp.android.generated.resources.guided_mode_off
import com.quranapp.android.generated.resources.guided_mode_on_focus
import com.quranapp.android.generated.resources.guided_mode_per_ayah
import com.quranapp.android.generated.resources.guided_mode_per_chunk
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
import com.quranapp.android.generated.resources.guided_preview_boxed
import com.quranapp.android.generated.resources.guided_preview_plain
import com.quranapp.android.generated.resources.guided_sheet_title
import com.quranapp.android.generated.resources.guided_transl_on_focus_desc
import com.quranapp.android.generated.resources.guided_transl_per_ayah_desc
import com.quranapp.android.generated.resources.guided_transl_per_chunk_desc
import com.quranapp.android.generated.resources.guided_translation_title
import com.quranapp.android.generated.resources.guided_translit_on_focus_desc
import com.quranapp.android.generated.resources.guided_translit_per_ayah_desc
import com.quranapp.android.generated.resources.guided_translit_per_chunk_desc
import com.quranapp.android.generated.resources.guided_translit_style_indonesian
import com.quranapp.android.generated.resources.guided_translit_style_international
import com.quranapp.android.generated.resources.guided_translit_style_label
import com.quranapp.android.generated.resources.guided_transliteration_title
import com.quranapp.android.generated.resources.guided_waqaf_easy_desc
import com.quranapp.android.generated.resources.guided_waqaf_easy_label
import com.quranapp.android.generated.resources.guided_waqaf_guidance
import com.quranapp.android.generated.resources.guided_waqaf_intermediate_desc
import com.quranapp.android.generated.resources.guided_waqaf_intermediate_label
import com.quranapp.android.generated.resources.guided_waqaf_standard_desc
import com.quranapp.android.generated.resources.guided_waqaf_standard_label
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.generated.resources.reader_show_juz_hizb_dividers_sub
import com.quranapp.android.generated.resources.reader_show_juz_hizb_dividers_title
import com.quranapp.android.generated.resources.settings_disable_ligatures_title
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.reader.guided.GuidedTranslationMode
import com.quranapp.android.reader.guided.GuidedTransliterationMode
import com.quranapp.android.reader.guided.GuidedTransliterationStyle
import com.quranapp.android.reader.guided.WaqafLevel
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.ReaderTextSizeUtils
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import com.quranapp.android.utils.reader.buildTranslationAnnotatedString
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Lean in-reader Quick Assist sheet for mid-recitation adjustments:
 * Preset, Waqaf guidance, Arabic font size, Transliteration/Translation mode,
 * Focus/Chunk layout, and 1-tap links to full Rules & Cues, Simple Letters,
 * and Color Vision settings.
 */
@Composable
fun GuidedAssistSheet(
    isOpen: Boolean,
    config: GuidedReadingConfig,
    onDismiss: () -> Unit,
    onOpenLegend: (() -> Unit)? = null,
) {
    var showSimpleLettersSheet by rememberSaveable { mutableStateOf(false) }

    if (isOpen) {
        val scope = rememberCoroutineScope()
        val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
        val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
        val showJuzHizbDividers = ReaderPreferences.observeShowJuzHizbDividers()
        val isDark = ThemeUtils.observeDarkTheme()
        val lpmqFont = com.quranapp.android.theme.rememberLpmqFontFamily()
        val sharedTextMeasurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 64)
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

        BottomSheet(
            isOpen = true,
            onDismiss = onDismiss,
            icon = Res.drawable.ic_reading_flow,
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
            androidx.compose.runtime.CompositionLocalProvider(
                LocalGuidedTextMeasurer provides sharedTextMeasurer,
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
            // 1. Master Reading Assist Preset
            GuidedPresetSelector(
                config = config,
                onSelectPreset = { preset ->
                    scope.launch { GuidedReadingPreferences.applyPreset(preset) }
                },
            )

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

            // 2. 3-Level Waqaf Slider
            GuidedWaqafSection(
                config = config,
                previewArabicStyle = previewArabicStyle,
                isDark = isDark,
                onSelectLevel = { level ->
                    scope.launch { GuidedReadingPreferences.setWaqafLevel(level) }
                },
            )

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

            // 3. Quick Arabic Font Size Slider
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

            // 4. Transliteration & Translation display modes
            GuidedTransliterationModeCard(
                mode = config.transliterationMode,
                onSelect = { scope.launch { GuidedReadingPreferences.setTransliterationMode(it) } },
                style = config.transliterationStyle,
                onSelectStyle = { scope.launch { GuidedReadingPreferences.setTransliterationStyle(it) } },
            )

            GuidedTranslationModeCard(
                mode = config.translationMode,
                onSelect = { scope.launch { GuidedReadingPreferences.setTranslationMode(it) } },
            )

            // 5. Quick Layout Toggles
            GuidedTogglePreviewCard(
                title = stringResource(Res.string.guided_pointer_focus_title),
                subtitle = stringResource(Res.string.guided_pointer_focus_sub),
                checked = config.pointerFocusEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setPointerFocus(it) } },
                offPreview = { PointerFocusMiniPreview(enabled = false, arabicTextStyle = previewArabicStyle, isDark = isDark) },
                onPreview = { PointerFocusMiniPreview(enabled = true, arabicTextStyle = previewArabicStyle, isDark = isDark) },
            )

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

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

            // 6. 1-Tap Deep Links (zero duplication with Settings screens)
            SettingsItem(
                title = Res.string.guided_customize_rules_title,
                subtitle = Res.string.guided_customize_rules_sub,
                icon = Res.drawable.dr_icon_settings,
            ) {
                onDismiss()
                Platform.navigator.navigate(SettingRoutes.screen(SettingRoutes.GUIDED_ASSIST))
            }

            SettingsItem(
                title = Res.string.settings_disable_ligatures_title,
                subtitleStr = ligatureConfigStatusLabel(ligatureConfig),
                icon = Res.drawable.dr_icon_quran_script,
            ) {
                showSimpleLettersSheet = true
            }

            SettingsItem(
                title = Res.string.guided_color_vision_title,
                subtitleStr = colorVisionModeTitle(config.colorVisionMode),
                icon = Res.drawable.dr_icon_theme,
            ) {
                onDismiss()
                Platform.navigator.navigate(SettingRoutes.screen(SettingRoutes.APPEARANCE))
            }

                Spacer(Modifier.height(4.dp))
                }
            }
        }
    }

    SimpleLettersSheet(
        isOpen = showSimpleLettersSheet,
        onDismiss = { showSimpleLettersSheet = false },
    )
}

@Composable
internal fun GuidedPresetSelector(
    config: GuidedReadingConfig,
    onSelectPreset: (GuidedAssistPreset) -> Unit,
) {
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
                            .clickable { onSelectPreset(preset) },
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
}

@Composable
internal fun GuidedWaqafSection(
    config: GuidedReadingConfig,
    previewArabicStyle: TextStyle,
    isDark: Boolean,
    onSelectLevel: (WaqafLevel) -> Unit,
) {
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
                    onSelectLevel(level)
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
}

@Composable
internal fun GuidedTransliterationModeCard(
    mode: GuidedTransliterationMode,
    onSelect: (GuidedTransliterationMode) -> Unit,
    style: GuidedTransliterationStyle,
    onSelectStyle: (GuidedTransliterationStyle) -> Unit,
) {
    val modeOff = stringResource(Res.string.guided_mode_off)
    val modeOnFocus = stringResource(Res.string.guided_mode_on_focus)
    val modePerChunk = stringResource(Res.string.guided_mode_per_chunk)
    val modePerAyah = stringResource(Res.string.guided_mode_per_ayah)
    val styleLabel = stringResource(Res.string.guided_translit_style_label)
    val styleIndonesian = stringResource(Res.string.guided_translit_style_indonesian)
    val styleInternational = stringResource(Res.string.guided_translit_style_international)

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
                text = when (mode) {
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
                rowModes.forEach { (option, label) ->
                    val selected = mode == option
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shapes.medium)
                            .clickable { onSelect(option) },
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

        if (mode != GuidedTransliterationMode.OFF) {
            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = styleLabel,
                    style = typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        GuidedTransliterationStyle.INDONESIAN to styleIndonesian,
                        GuidedTransliterationStyle.INTERNATIONAL to styleInternational,
                    ).forEach { (option, label) ->
                        val selected = style == option
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(shapes.medium)
                                .clickable { onSelectStyle(option) },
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

                val sampleRaw = when (style) {
                    GuidedTransliterationStyle.INDONESIAN ->
                        "gairil-magḍūbi ‘alaihim · raza<q>q</q>nāhum"
                    GuidedTransliterationStyle.INTERNATIONAL ->
                        "ghayril-maghḍūbi ‘alayhim · raza<q>q</q>nāhum"
                }
                val isDark = ThemeUtils.observeDarkTheme()
                val colorVisionMode = GuidedReadingPreferences.observeColorVisionMode()
                val qalqalahTint = androidx.compose.ui.graphics.Color(colorVisionMode.palette(isDark).qalqalahArgb)
                val colors = colorScheme
                val sampleFormatted = remember(sampleRaw, style, qalqalahTint, colors) {
                    buildTranslationAnnotatedString(
                        text = sampleRaw,
                        slug = style.translationSlug,
                        colorScheme = colors,
                        actions = null,
                        qalqalahColor = qalqalahTint,
                    )
                }
                Text(
                    text = sampleFormatted,
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colorScheme.surface)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
internal fun GuidedTranslationModeCard(
    mode: GuidedTranslationMode,
    onSelect: (GuidedTranslationMode) -> Unit,
) {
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
                text = stringResource(Res.string.guided_translation_title),
                style = typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface,
            )
            Text(
                text = when (mode) {
                    GuidedTranslationMode.OFF -> stringResource(Res.string.guided_mode_hidden)
                    GuidedTranslationMode.ON_FOCUS -> stringResource(Res.string.guided_transl_on_focus_desc)
                    GuidedTranslationMode.PER_CHUNK -> stringResource(Res.string.guided_transl_per_chunk_desc)
                    GuidedTranslationMode.PER_AYAH -> stringResource(Res.string.guided_transl_per_ayah_desc)
                },
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }

        val rows = listOf(
            listOf(
                GuidedTranslationMode.OFF to modeOff,
                GuidedTranslationMode.ON_FOCUS to modeOnFocus,
            ),
            listOf(
                GuidedTranslationMode.PER_CHUNK to modePerChunk,
                GuidedTranslationMode.PER_AYAH to modePerAyah,
            ),
        )
        rows.forEach { rowModes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowModes.forEach { (option, label) ->
                    val selected = mode == option
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shapes.medium)
                            .clickable { onSelect(option) },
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
}

@Composable
fun presetShortLabel(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> stringResource(Res.string.guided_preset_easy_short)
    GuidedAssistPreset.INTERMEDIATE -> stringResource(Res.string.guided_preset_intermediate_short)
    GuidedAssistPreset.STANDARD -> stringResource(Res.string.guided_preset_standard_short)
    GuidedAssistPreset.CUSTOM -> stringResource(Res.string.guided_preset_custom_short)
}

@Composable
internal fun presetLabel(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> stringResource(Res.string.guided_preset_easy_label)
    GuidedAssistPreset.INTERMEDIATE -> stringResource(Res.string.guided_preset_intermediate_label)
    GuidedAssistPreset.STANDARD -> stringResource(Res.string.guided_preset_standard_label)
    GuidedAssistPreset.CUSTOM -> stringResource(Res.string.guided_preset_custom_label)
}

@Composable
internal fun presetSummary(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> stringResource(Res.string.guided_preset_easy_summary)
    GuidedAssistPreset.INTERMEDIATE -> stringResource(Res.string.guided_preset_intermediate_summary)
    GuidedAssistPreset.STANDARD -> stringResource(Res.string.guided_preset_standard_summary)
    GuidedAssistPreset.CUSTOM -> stringResource(Res.string.guided_preset_custom_summary)
}

@Composable
internal fun waqafLabel(level: WaqafLevel): String = when (level) {
    WaqafLevel.EASY -> stringResource(Res.string.guided_waqaf_easy_label)
    WaqafLevel.INTERMEDIATE -> stringResource(Res.string.guided_waqaf_intermediate_label)
    WaqafLevel.STANDARD -> stringResource(Res.string.guided_waqaf_standard_label)
}

@Composable
internal fun waqafDescription(level: WaqafLevel): String = when (level) {
    WaqafLevel.EASY -> stringResource(Res.string.guided_waqaf_easy_desc)
    WaqafLevel.INTERMEDIATE -> stringResource(Res.string.guided_waqaf_intermediate_desc)
    WaqafLevel.STANDARD -> stringResource(Res.string.guided_waqaf_standard_desc)
}
