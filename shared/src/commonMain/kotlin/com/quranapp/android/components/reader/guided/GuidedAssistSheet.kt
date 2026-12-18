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
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_quran_script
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
import kotlin.math.roundToInt

@Composable
fun GuidedAssistSheet(
    isOpen: Boolean,
    config: GuidedReadingConfig,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()

    BottomSheet(
        isOpen = isOpen,
        onDismiss = onDismiss,
        icon = Res.drawable.dr_icon_quran_script,
        title = "Reading Assist (MSI)",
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
                        text = "Master Reading Assist",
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
                        text = "Waqaf Guidance",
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
                        text = "Font Size",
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
                        val snapped = (value * 20f).roundToInt() / 20f // 5% increments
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
                        text = "Silent Letters Contrast",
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
                text = "Reading Aids",
                style = typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )

            GuidedToggleRow(
                title = "Pointer Focus (Tunjuk Ngaji)",
                subtitle = "Snap highlight per chunk with anti-occlusion lane below each line",
                checked = config.pointerFocusEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setPointerFocus(it) } },
            )

            // --- Transliterasi Indonesia (Off / On Focus / Per Chunk / Per Ayah) ---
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
                        text = "Transliterasi Indonesia",
                        style = typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = when (config.transliterationMode) {
                            GuidedTransliterationMode.OFF -> "Hidden"
                            GuidedTransliterationMode.ON_FOCUS -> "Shown only in the focus info box when you tap or hold a chunk"
                            GuidedTransliterationMode.PER_CHUNK -> "Shown directly beneath every phonetic chunk"
                            GuidedTransliterationMode.PER_AYAH -> "Shown as a full line beneath each ayah"
                        },
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                val rows = listOf(
                    listOf(
                        GuidedTransliterationMode.OFF to "Off",
                        GuidedTransliterationMode.ON_FOCUS to "On Focus",
                    ),
                    listOf(
                        GuidedTransliterationMode.PER_CHUNK to "Per Chunk",
                        GuidedTransliterationMode.PER_AYAH to "Per Ayah",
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
                        text = "Terjemahan Indonesia",
                        style = typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = when (config.translationMode) {
                            GuidedTranslationMode.OFF -> "Hidden"
                            GuidedTranslationMode.ON_FOCUS -> "Shown only in the focus info box when you tap or hold a chunk"
                            GuidedTranslationMode.PER_CHUNK -> "Word-by-word Indonesian meaning beneath every phonetic chunk"
                            GuidedTranslationMode.PER_AYAH -> "Full Indonesian meaning beneath each ayah"
                        },
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                val translRows = listOf(
                    listOf(
                        GuidedTranslationMode.OFF to "Off",
                        GuidedTranslationMode.ON_FOCUS to "On Focus",
                    ),
                    listOf(
                        GuidedTranslationMode.PER_CHUNK to "Per Chunk",
                        GuidedTranslationMode.PER_AYAH to "Per Ayah",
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
                title = "Dim Leading Alif in اللّٰه",
                subtitle = "Dim silent Hamzatul Wasl before للّٰه mid-phrase (بِسْمِ اللّٰهِ, وَاللّٰهُ)",
                checked = config.dimLafdzulJalalahAlif,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimLafdzulJalalahAlif(it) } },
            )

            GuidedToggleRow(
                title = "Stop-Harakah Dimming",
                subtitle = "Dim ending vowels at stops & mark Ta Marbutah (هْ)",
                checked = config.stopHarakahDimEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setStopHarakahDim(it) } },
            )

            GuidedToggleRow(
                title = "Silent Tanwin — Idgham",
                subtitle = "Dim 2nd tanwin stroke on Idgham (وَيْلٌ لِّكُلِّ, هُدًى لِّلْمُتَّقِيْنَ, لَهَبٍ وَّتَبَّ)",
                checked = config.dimTanwinIdgham,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTanwinIdgham(it) } },
            )

            GuidedToggleRow(
                title = "Silent Tanwin — Mad 'Iwad",
                subtitle = "Dim 2nd fathatain stroke at stops (اَفْوَاجًا → afwaajaa)",
                checked = config.dimTanwinMadIwad,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTanwinMadIwad(it) } },
            )

            GuidedToggleRow(
                title = "Silent Tanwin — Nun Wiqayah",
                subtitle = "Dim 2nd tanwin stroke before ۨ (خَيْرًا ۨالْوَصِيَّةُ)",
                checked = config.dimTanwinNunWiqayah,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setDimTanwinNunWiqayah(it) } },
            )

            GuidedToggleRow(
                title = "Ghost Vowels (Hamzatul Wasl)",
                subtitle = "Add Arabic harakah (َ / ِ / ُ) on bare Hamzatul Wasl after stops",
                checked = config.ghostVowelsEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setGhostVowels(it) } },
            )

            GuidedToggleRow(
                title = "Highlight Madd 6 Wave (ۤ)",
                subtitle = "Tint only the wavy mark violet on 6-beat Mad Lazim (الضَّاۤلِّيْنَ, الطَّاۤمَّةُ)",
                checked = config.boldMadd6WaveEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setBoldMadd6WaveEnabled(it) } },
            )

            GuidedToggleRow(
                title = "Madd Beat Numbers (4 & 6)",
                subtitle = "Optional numeric labels above Mad Wajib, Mad Jaiz, Mad 'Aridh, Mad Lin, and Mad Lazim",
                checked = config.showMadd456,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setShowMadd456(it) } },
            )

            if (config.showMadd456) {
                GuidedToggleRow(
                    title = "Only Non-Obvious 4 (No Wave)",
                    subtitle = "Hide '4' on wavy madd (ٓ / ۤ); show '4' only on hidden stops (Mad 'Aridh & Mad Lin)",
                    checked = config.showMadd4OnlyWhenNoWave,
                    onCheckedChange = {
                        scope.launch { GuidedReadingPreferences.setShowMadd4OnlyWhenNoWave(it) }
                    },
                )
            }

            GuidedToggleRow(
                title = "Madd 2 Beats (Mad Thabi'i)",
                subtitle = "Optional '2' marker on 2-beat elongations",
                checked = config.showMadd2,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setShowMadd2(it) } },
            )

            GuidedToggleRow(
                title = "Regular Verse Numbers (1, 2, 3)",
                subtitle = "Show standard digits instead of Arabic numerals (١, ٢, ٣)",
                checked = config.useLatinVerseNumbers,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setUseLatinVerseNumbers(it) } },
            )

            GuidedToggleRow(
                title = "Flowing Verses (Mushaf Style)",
                subtitle = "Next verse flows directly after the previous one (when Transliteration & Translation are not Per Ayah)",
                checked = config.continuousFlowEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setContinuousFlowEnabled(it) } },
            )

            GuidedToggleRow(
                title = "Chunk Boxes",
                subtitle = "Subtle pill around each phonetic chunk (off = spacing only)",
                checked = config.chunkBoxesEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setChunkBoxesEnabled(it) } },
            )

            GuidedToggleRow(
                title = "Ghunnah Accent (Soft Blue)",
                subtitle = "Highlight nasal hum (Ghunnah, Ikhfa, Idgham Bighunnah, Iqlab)",
                checked = config.ghunnahAccentEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setGhunnahAccent(it) } },
            )

            GuidedToggleRow(
                title = "Qalqalah Accent (Soft Teal)",
                subtitle = "Highlight bouncing Qalqalah letters (ق ط ب ج د)",
                checked = config.qalqalahDotEnabled,
                onCheckedChange = { scope.launch { GuidedReadingPreferences.setQalqalahDot(it) } },
            )

            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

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
                            text = "Panduan & Latihan Tajwid",
                            style = typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                        )
                        Text(
                            text = "Pelajari arti warna, mad, waqaf & kuis interaktif",
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "Buka →",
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

fun presetShortLabel(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> "Easy"
    GuidedAssistPreset.INTERMEDIATE -> "Intermediate"
    GuidedAssistPreset.STANDARD -> "Standard"
}

private fun presetLabel(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> "1 — Easy (Beginner)"
    GuidedAssistPreset.INTERMEDIATE -> "2 — Intermediate"
    GuidedAssistPreset.STANDARD -> "3 — Standard Mushaf"
}

private fun presetSummary(preset: GuidedAssistPreset): String = when (preset) {
    GuidedAssistPreset.EASY -> "Borderless chunk pills, silent dimming, bold Madd 6 wave, red stop / green flow cues, Pointer Focus."
    GuidedAssistPreset.INTERMEDIATE -> "Moderate chunk gaps, 38% silent dimming, Ghost Vowels, bold Madd 6 wave, 3-Tier Waqaf."
    GuidedAssistPreset.STANDARD -> "Authentic MSI Mushaf layout with native LPMQ waqaf signs, standard spacing, full contrast."
}

private fun waqafLabel(level: WaqafLevel): String = when (level) {
    WaqafLevel.EASY -> "Level 1 — Guided Breath"
    WaqafLevel.INTERMEDIATE -> "Level 2 — 3-Tier"
    WaqafLevel.STANDARD -> "Level 3 — Native MSI"
}

private fun waqafDescription(level: WaqafLevel): String = when (level) {
    WaqafLevel.EASY -> "Red stop square (■) at safe pauses with stop-harakah dimming; green ⏪ keeps لا flowing."
    WaqafLevel.INTERMEDIATE -> "Red stop (■) for mandatory/preferred stops, amber pause (⏸) for optional breaths, green ⏪ for لا."
    WaqafLevel.STANDARD -> "Displays all native LPMQ Isep Misbah waqaf abbreviations."
}
