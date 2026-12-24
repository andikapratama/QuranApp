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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.components.settings.SimpleLettersControls
import com.quranapp.android.components.settings.ligatureConfigStatusLabel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_quran_script
import com.quranapp.android.generated.resources.guided_chunk_boxes_sub
import com.quranapp.android.generated.resources.guided_chunk_boxes_title
import com.quranapp.android.generated.resources.guided_cue_phonetic_labels_sub
import com.quranapp.android.generated.resources.guided_cue_phonetic_labels_title
import com.quranapp.android.generated.resources.guided_dim_allah_alif_sub
import com.quranapp.android.generated.resources.guided_dim_allah_alif_title
import com.quranapp.android.generated.resources.guided_flowing_verses_sub
import com.quranapp.android.generated.resources.guided_flowing_verses_title
import com.quranapp.android.generated.resources.guided_font_size
import com.quranapp.android.generated.resources.guided_ghost_vowels_sub
import com.quranapp.android.generated.resources.guided_ghost_vowels_title
import com.quranapp.android.generated.resources.guided_ghunnah_accent_sub
import com.quranapp.android.generated.resources.guided_ghunnah_accent_title
import com.quranapp.android.generated.resources.guided_latin_verse_numbers_sub
import com.quranapp.android.generated.resources.guided_latin_verse_numbers_title
import com.quranapp.android.generated.resources.guided_madd2_sub
import com.quranapp.android.generated.resources.guided_madd2_title
import com.quranapp.android.generated.resources.guided_madd4_no_wave_sub
import com.quranapp.android.generated.resources.guided_madd4_no_wave_title
import com.quranapp.android.generated.resources.guided_madd6_wave_sub
import com.quranapp.android.generated.resources.guided_madd6_wave_title
import com.quranapp.android.generated.resources.guided_madd_numbers_sub
import com.quranapp.android.generated.resources.guided_madd_numbers_title
import com.quranapp.android.generated.resources.guided_master_assist
import com.quranapp.android.generated.resources.guided_mode_hidden
import com.quranapp.android.generated.resources.guided_mode_off
import com.quranapp.android.generated.resources.guided_mode_on_focus
import com.quranapp.android.generated.resources.guided_mode_per_ayah
import com.quranapp.android.generated.resources.guided_mode_per_chunk
import com.quranapp.android.generated.resources.guided_open_arrow
import com.quranapp.android.generated.resources.guided_pointer_focus_sub
import com.quranapp.android.generated.resources.guided_pointer_focus_title
import com.quranapp.android.generated.resources.guided_preset_easy_label
import com.quranapp.android.generated.resources.guided_preset_easy_short
import com.quranapp.android.generated.resources.guided_preset_easy_summary
import com.quranapp.android.generated.resources.guided_preset_intermediate_label
import com.quranapp.android.generated.resources.guided_preset_intermediate_short
import com.quranapp.android.generated.resources.guided_preset_intermediate_summary
import com.quranapp.android.generated.resources.guided_preset_standard_label
import com.quranapp.android.generated.resources.guided_preset_standard_short
import com.quranapp.android.generated.resources.guided_preset_standard_summary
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
import com.quranapp.android.utils.reader.ReaderTextSizeUtils
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun GuidedAssistSheet(
    isOpen: Boolean,
    config: GuidedReadingConfig,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()

    BottomSheet(
        isOpen = isOpen,
        onDismiss = onDismiss,
        icon = Res.drawable.dr_icon_quran_script,
        title = stringResource(Res.string.guided_sheet_title),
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

                Slider(
                    value = config.preset.level.toFloat(),
                    onValueChange = { raw ->
                        val level = raw.roundToInt().coerceIn(1, 3)
                        val target = GuidedAssistPreset.fromLevel(level)
                        if (target != config.preset) {
                            scope.launch { GuidedReadingPreferences.applyPreset(target) }
                        }
                    },
                    valueRange = 1f..3f,
                    steps = 1,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GuidedAssistPreset.entries.forEach { preset ->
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
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = presetShortLabel(preset),
                                    style = typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                )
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
            }

            // --- Individual Feature Toggles ---
            Text(
                text = stringResource(Res.string.guided_reading_aids),
                style = typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_pointer_focus_title),
                subtitle = stringResource(Res.string.guided_pointer_focus_sub),
                checked = config.pointerFocusEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setPointerFocus(it) } },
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

            GuidedToggleRow(
                title = stringResource(Res.string.guided_dim_allah_alif_title),
                subtitle = stringResource(Res.string.guided_dim_allah_alif_sub),
                checked = config.dimLafdzulJalalahAlif,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimLafdzulJalalahAlif(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_stop_harakah_title),
                subtitle = stringResource(Res.string.guided_stop_harakah_sub),
                checked = config.stopHarakahDimEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setStopHarakahDim(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_tanwin_idgham_title),
                subtitle = stringResource(Res.string.guided_tanwin_idgham_sub),
                checked = config.dimTanwinIdgham,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTanwinIdgham(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_tanwin_madiwad_title),
                subtitle = stringResource(Res.string.guided_tanwin_madiwad_sub),
                checked = config.dimTanwinMadIwad,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTanwinMadIwad(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_tanwin_nunwiqayah_title),
                subtitle = stringResource(Res.string.guided_tanwin_nunwiqayah_sub),
                checked = config.dimTanwinNunWiqayah,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTanwinNunWiqayah(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_ghost_vowels_title),
                subtitle = stringResource(Res.string.guided_ghost_vowels_sub),
                checked = config.ghostVowelsEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setGhostVowels(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_cue_phonetic_labels_title),
                subtitle = stringResource(Res.string.guided_cue_phonetic_labels_sub),
                checked = config.showCuePhoneticLabels,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setShowCuePhoneticLabels(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_madd6_wave_title),
                subtitle = stringResource(Res.string.guided_madd6_wave_sub),
                checked = config.boldMadd6WaveEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setBoldMadd6WaveEnabled(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_madd_numbers_title),
                subtitle = stringResource(Res.string.guided_madd_numbers_sub),
                checked = config.showMadd456,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setShowMadd456(it) } },
            )

            if (config.showMadd456) {
                GuidedToggleRow(
                    title = stringResource(Res.string.guided_madd4_no_wave_title),
                    subtitle = stringResource(Res.string.guided_madd4_no_wave_sub),
                    checked = config.showMadd4OnlyWhenNoWave,
                    onCheckedChange = {
                        scope.launch { GuidedReadingPreferences.setShowMadd4OnlyWhenNoWave(it) }
                    },
                )
            }

            GuidedToggleRow(
                title = stringResource(Res.string.guided_madd2_title),
                subtitle = stringResource(Res.string.guided_madd2_sub),
                checked = config.showMadd2,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setShowMadd2(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_latin_verse_numbers_title),
                subtitle = stringResource(Res.string.guided_latin_verse_numbers_sub),
                checked = config.useLatinVerseNumbers,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setUseLatinVerseNumbers(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_flowing_verses_title),
                subtitle = stringResource(Res.string.guided_flowing_verses_sub),
                checked = config.continuousFlowEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setContinuousFlowEnabled(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_chunk_boxes_title),
                subtitle = stringResource(Res.string.guided_chunk_boxes_sub),
                checked = config.chunkBoxesEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setChunkBoxesEnabled(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_ghunnah_accent_title),
                subtitle = stringResource(Res.string.guided_ghunnah_accent_sub),
                checked = config.ghunnahAccentEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setGhunnahAccent(it) } },
            )

            GuidedToggleRow(
                title = stringResource(Res.string.guided_qalqalah_accent_title),
                subtitle = stringResource(Res.string.guided_qalqalah_accent_sub),
                checked = config.qalqalahDotEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setQalqalahDot(it) } },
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
private fun GuidedToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.surfaceContainerLow)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
fun presetShortLabel(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> stringResource(Res.string.guided_preset_easy_short)
    GuidedAssistPreset.INTERMEDIATE -> stringResource(Res.string.guided_preset_intermediate_short)
    GuidedAssistPreset.STANDARD -> stringResource(Res.string.guided_preset_standard_short)
}

@Composable
private fun presetLabel(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> stringResource(Res.string.guided_preset_easy_label)
    GuidedAssistPreset.INTERMEDIATE -> stringResource(Res.string.guided_preset_intermediate_label)
    GuidedAssistPreset.STANDARD -> stringResource(Res.string.guided_preset_standard_label)
}

@Composable
private fun presetSummary(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> stringResource(Res.string.guided_preset_easy_summary)
    GuidedAssistPreset.INTERMEDIATE -> stringResource(Res.string.guided_preset_intermediate_summary)
    GuidedAssistPreset.STANDARD -> stringResource(Res.string.guided_preset_standard_summary)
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
