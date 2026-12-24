package com.quranapp.android.components.reader.guided

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.reader.AyahEndMarker
import com.quranapp.android.components.reader.LocalReaderWordFlight
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.guided_mode_off
import com.quranapp.android.generated.resources.guided_preview_on
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedWord
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.reader.guided.WaqafLevel
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.platformTextStyle
import org.jetbrains.compose.resources.stringResource

/**
 * Toggle card with clickable side-by-side Off -> On live previews, matching the
 * visual language of `LigatureGroupPreviewCard` in Simple Letters settings.
 */
@Composable
internal fun GuidedTogglePreviewCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    offLabel: String = stringResource(Res.string.guided_mode_off),
    onLabel: String = stringResource(Res.string.guided_preview_on),
    offPreview: @Composable () -> Unit,
    onPreview: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colorScheme.surfaceContainerLow)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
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

        CompositionLocalProvider(
            LocalReaderWordFlight provides null,
            LocalPacerAnchorRegistry provides null,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GuidedPreviewOptionTile(
                    label = offLabel,
                    selected = !checked,
                    onClick = { onCheckedChange(false) },
                    modifier = Modifier.weight(1f),
                    content = offPreview,
                )

                Text(
                    text = "→",
                    style = typography.titleSmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                )

                GuidedPreviewOptionTile(
                    label = onLabel,
                    selected = checked,
                    onClick = { onCheckedChange(true) },
                    modifier = Modifier.weight(1f),
                    content = onPreview,
                )
            }
        }
    }
}

@Composable
private fun GuidedPreviewOptionTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // Keep a crisp neutral background inside preview tiles so reader Tajweed colors
    // (dimmed silent letters, Ghunnah blue, Madd 6 violet, Qalqalah emerald) stay high-contrast.
    val tileBg = if (selected) colorScheme.surface else colorScheme.surfaceContainer
    Surface(
        modifier = modifier
            .clip(shapes.medium)
            .clickable(onClick = onClick),
        shape = shapes.medium,
        color = tileBg,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.6f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label,
                style = typography.labelSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 38.dp),
                contentAlignment = Alignment.Center,
            ) {
                content()
            }
        }
    }
}

/**
 * Renders live `GuidedWordCell`(s) from `GuidedReadingEngine.analyzeAyah` inside a preview tile,
 * guaranteeing pixel-exact parity with Guided Mode rendering.
 */
@Composable
internal fun LiveGuidedWordsPreview(
    surahNo: Int,
    ayahNo: Int,
    sampleMsiText: String,
    previewConfig: GuidedReadingConfig,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
    wordIndices: IntRange? = null,
) {
    val words: List<GuidedWord> = remember(surahNo, ayahNo, sampleMsiText, previewConfig, wordIndices) {
        val all = GuidedReadingEngine.analyzeAyah(surahNo, ayahNo, sampleMsiText, previewConfig)
            .chunks
            .flatMap { it.words }
        if (wordIndices != null) {
            all.filterIndexed { idx, _ -> idx in wordIndices }
        } else {
            all
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            words.forEach { word ->
                GuidedWordCell(
                    word = word,
                    config = previewConfig,
                    arabicTextStyle = arabicTextStyle,
                    isDark = isDark,
                )
            }
        }
    }
}

/**
 * Compact live preview strip for the 3-level Waqaf Guidance slider.
 */
@Composable
internal fun WaqafLevelLivePreviewStrip(
    level: WaqafLevel,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
) {
    Surface(
        shape = shapes.medium,
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Ltr,
            LocalReaderWordFlight provides null,
            LocalPacerAnchorRegistry provides null,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (level) {
                    WaqafLevel.EASY -> {
                        WaqafDividerCue(WaqafDisplayStyle.SOLID_STOP, "", null, arabicTextStyle, isDark) {}
                        WaqafDividerCue(WaqafDisplayStyle.NO_STOP_FLOW, "", null, arabicTextStyle, isDark) {}
                        WaqafDividerCue(WaqafDisplayStyle.SAKTAH_BADGE, "", null, arabicTextStyle, isDark) {}
                    }

                    WaqafLevel.INTERMEDIATE -> {
                        WaqafDividerCue(WaqafDisplayStyle.SOLID_STOP, "", null, arabicTextStyle, isDark) {}
                        WaqafDividerCue(WaqafDisplayStyle.DASHED_OPTIONAL, "", null, arabicTextStyle, isDark) {}
                        WaqafDividerCue(WaqafDisplayStyle.NO_STOP_FLOW, "", null, arabicTextStyle, isDark) {}
                        WaqafDividerCue(WaqafDisplayStyle.MUANAQAH_PAIR, "", 1, arabicTextStyle, isDark) {}
                    }

                    WaqafLevel.STANDARD -> {
                        val nativeStyle = arabicTextStyle.copy(fontSize = 20.sp, lineHeight = 30.sp)
                        listOf("ۘ", "ۗ", "ۚ", "ۖ", "ۙ", "ۛ", "ۜ").forEach { sign ->
                            WaqafDividerCue(WaqafDisplayStyle.NATIVE_GLYPH, sign, null, nativeStyle, isDark) {}
                        }
                    }
                }
            }
        }
    }
}

/**
 * Live contrast sample under the Silent Letters Contrast slider.
 */
@Composable
internal fun SilentContrastLivePreview(
    silentDimAlpha: Float,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
) {
    val previewConfig = remember(silentDimAlpha) {
        GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY).copy(
            silentDimAlpha = silentDimAlpha,
            stopHarakahDimEnabled = false,
            ghostVowelsEnabled = false,
            ghunnahAccentEnabled = false,
            qalqalahDotEnabled = false,
            boldMadd6WaveEnabled = false,
            showMadd456 = false,
            showMadd2 = false,
        )
    }
    Surface(
        shape = shapes.medium,
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        CompositionLocalProvider(
            LocalReaderWordFlight provides null,
            LocalPacerAnchorRegistry provides null,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                LiveGuidedWordsPreview(
                    surahNo = 1,
                    ayahNo = 6,
                    sampleMsiText = "اِهْدِنَا الصِّرَاطَ",
                    previewConfig = previewConfig,
                    arabicTextStyle = arabicTextStyle,
                    isDark = isDark,
                )
            }
        }
    }
}

@Composable
internal fun PointerFocusMiniPreview(
    enabled: Boolean,
    arabicTextStyle: TextStyle,
) {
    val onBg = colorScheme.onBackground
    val compactStyle = remember(arabicTextStyle, onBg) {
        arabicTextStyle.copy(
            fontSize = 15.sp,
            lineHeight = 26.sp,
            color = onBg,
        )
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        if (enabled) colorScheme.primary.alpha(0.14f)
                        else colorScheme.surfaceContainerHigh.alpha(0.55f)
                    )
                    .then(
                        if (enabled) Modifier.border(1.dp, colorScheme.primary.alpha(0.65f), RoundedCornerShape(7.dp))
                        else Modifier
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(text = "بِسْمِ اللّٰهِ", style = compactStyle, maxLines = 1)
            }
            Box(
                modifier = Modifier
                    .alpha(if (enabled) 0.25f else 1f)
                    .clip(RoundedCornerShape(7.dp))
                    .background(colorScheme.surfaceContainerHigh.alpha(0.55f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(text = "الرَّحْمٰنِ", style = compactStyle, maxLines = 1)
            }
        }
    }
}

@Composable
internal fun VerseNumberStylePreview(
    useLatinDigits: Boolean,
    arabicTextStyle: TextStyle,
) {
    val onBg = colorScheme.onBackground
    val badgeStyle = remember(arabicTextStyle, onBg) {
        arabicTextStyle.copy(
            fontSize = 22.sp,
            color = onBg,
            lineHeight = 32.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both,
            ),
            platformStyle = platformTextStyle(includeFontPadding = false),
        )
    }
    AyahEndMarker(
        ayahNo = 7,
        arabicTextStyle = badgeStyle,
        useLatinDigits = useLatinDigits,
    )
}

@Composable
internal fun FlowingVersesMiniPreview(
    continuousFlow: Boolean,
    arabicTextStyle: TextStyle,
) {
    val onBg = colorScheme.onBackground
    val compactStyle = remember(arabicTextStyle, onBg) {
        arabicTextStyle.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = onBg,
            textAlign = TextAlign.Center,
        )
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (continuousFlow) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "بِسْمِ اللّٰهِ", style = compactStyle, maxLines = 1)
                AyahEndMarker(ayahNo = 1, arabicTextStyle = compactStyle, useLatinDigits = false)
                Text(text = "اَلْحَمْدُ", style = compactStyle, maxLines = 1)
                AyahEndMarker(ayahNo = 2, arabicTextStyle = compactStyle, useLatinDigits = false)
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "بِسْمِ اللّٰهِ", style = compactStyle, maxLines = 1)
                    AyahEndMarker(ayahNo = 1, arabicTextStyle = compactStyle, useLatinDigits = false)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "اَلْحَمْدُ لِلّٰهِ", style = compactStyle, maxLines = 1)
                    AyahEndMarker(ayahNo = 2, arabicTextStyle = compactStyle, useLatinDigits = false)
                }
            }
        }
    }
}

@Composable
internal fun ChunkBoxesMiniPreview(
    boxed: Boolean,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
) {
    val onBg = colorScheme.onBackground
    val compactStyle = remember(arabicTextStyle, onBg) {
        arabicTextStyle.copy(
            fontSize = 17.sp,
            lineHeight = 28.sp,
            color = onBg,
        )
    }
    val boxBg = if (isDark) {
        colorScheme.surfaceContainerHigh.alpha(0.75f)
    } else {
        colorScheme.surfaceContainerHighest.alpha(0.55f)
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .then(
                    if (boxed) Modifier.background(boxBg).padding(horizontal = 9.dp, vertical = 2.dp)
                    else Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "بِسْمِ اللّٰهِ", style = compactStyle, maxLines = 1)
        }
    }
}
