package com.quranapp.android.components.reader.guided

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.reader.AyahEndMarker
import com.quranapp.android.components.reader.LocalReaderWordFlight
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.guided_color_vision_default_desc
import com.quranapp.android.generated.resources.guided_color_vision_default_title
import com.quranapp.android.generated.resources.guided_color_vision_deuteranopia_desc
import com.quranapp.android.generated.resources.guided_color_vision_deuteranopia_title
import com.quranapp.android.generated.resources.guided_color_vision_protanopia_desc
import com.quranapp.android.generated.resources.guided_color_vision_protanopia_title
import com.quranapp.android.generated.resources.guided_color_vision_tritanopia_desc
import com.quranapp.android.generated.resources.guided_color_vision_tritanopia_title
import com.quranapp.android.generated.resources.guided_mode_off
import com.quranapp.android.generated.resources.guided_preview_on
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedColorVisionMode
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedWord
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.reader.guided.WaqafLevel
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.platformTextStyle
import org.jetbrains.compose.resources.stringResource

/**
 * Toggle card with clickable side-by-side Off -> On live previews, optional footer
 * (e.g. curated accent color swatches), matching `LigatureGroupPreviewCard`.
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
    footer: (@Composable () -> Unit)? = null,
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

        footer?.invoke()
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
 * Computes a fitted Arabic `TextStyle` that matches `targetStyle.fontSize` (current reading size)
 * and only scales down cleanly if `sampleText` is wider than the available tile width.
 */
@Composable
internal fun rememberAutoFitArabicStyle(
    sampleText: String,
    targetStyle: TextStyle,
    maxWidthPx: Int,
    widthBudgetFraction: Float = 0.90f,
    minFontSizeSp: Float = 13f,
    lineHeightRatio: Float = 1.92f,
): TextStyle {
    val textMeasurer = LocalGuidedTextMeasurer.current ?: rememberTextMeasurer()
    return remember(sampleText, targetStyle, maxWidthPx, widthBudgetFraction, minFontSizeSp, lineHeightRatio) {
        if (maxWidthPx <= 0 || sampleText.isBlank()) return@remember targetStyle
        val measuredWidth = textMeasurer.measure(
            text = sampleText,
            style = targetStyle,
            maxLines = 1,
            softWrap = false,
        ).size.width
        val budget = (maxWidthPx * widthBudgetFraction).coerceAtLeast(1f)
        if (measuredWidth <= budget) {
            targetStyle
        } else {
            val scale = budget / measuredWidth.toFloat()
            val fittedSp = (targetStyle.fontSize.value * scale).coerceIn(minFontSizeSp, targetStyle.fontSize.value)
            targetStyle.copy(
                fontSize = fittedSp.sp,
                lineHeight = (fittedSp * lineHeightRatio).sp,
            )
        }
    }
}

/**
 * Renders live `GuidedWordCell`(s) from `GuidedReadingEngine.analyzeAyah` inside a preview tile,
 * matching current reading font size and auto-scaling down only if the sample exceeds tile width.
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
    widthBudgetFraction: Float = 0.88f,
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
    val combinedSample = remember(words) {
        words.joinToString("  ") { it.displayText }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val fittedStyle = rememberAutoFitArabicStyle(
            sampleText = combinedSample,
            targetStyle = arabicTextStyle,
            maxWidthPx = constraints.maxWidth,
            widthBudgetFraction = widthBudgetFraction,
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                words.forEach { word ->
                    GuidedWordCell(
                        word = word,
                        config = previewConfig,
                        arabicTextStyle = fittedStyle,
                        isDark = isDark,
                    )
                }
            }
        }
    }
}

/**
 * Accessibility Color Vision selector showing all 4 curated 1-color-1-meaning palettes
 * (Default, Deuteranopia, Protanopia, Tritanopia) with live 6-role swatch strips.
 */
@Composable
internal fun ColorVisionModeSelector(
    selected: GuidedColorVisionMode,
    isDark: Boolean,
    onSelect: (GuidedColorVisionMode) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GuidedColorVisionMode.entries.forEach { mode ->
            val isSelected = mode == selected
            val palette = mode.palette(isDark)
            val title = colorVisionModeTitle(mode)
            val desc = colorVisionModeDesc(mode)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.medium)
                    .clickable { onSelect(mode) },
                shape = shapes.medium,
                color = if (isSelected) colorScheme.surface else colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.6f),
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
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
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                        )
                        Text(
                            text = desc,
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        palette.swatchArgbs.forEach { argb ->
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(0.75.dp, colorScheme.outlineVariant.copy(alpha = 0.45f), CircleShape),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun colorVisionModeTitle(mode: GuidedColorVisionMode): String = when (mode) {
    GuidedColorVisionMode.DEFAULT -> stringResource(Res.string.guided_color_vision_default_title)
    GuidedColorVisionMode.DEUTERANOPIA -> stringResource(Res.string.guided_color_vision_deuteranopia_title)
    GuidedColorVisionMode.PROTANOPIA -> stringResource(Res.string.guided_color_vision_protanopia_title)
    GuidedColorVisionMode.TRITANOPIA -> stringResource(Res.string.guided_color_vision_tritanopia_title)
}

@Composable
private fun colorVisionModeDesc(mode: GuidedColorVisionMode): String = when (mode) {
    GuidedColorVisionMode.DEFAULT -> stringResource(Res.string.guided_color_vision_default_desc)
    GuidedColorVisionMode.DEUTERANOPIA -> stringResource(Res.string.guided_color_vision_deuteranopia_desc)
    GuidedColorVisionMode.PROTANOPIA -> stringResource(Res.string.guided_color_vision_protanopia_desc)
    GuidedColorVisionMode.TRITANOPIA -> stringResource(Res.string.guided_color_vision_tritanopia_desc)
}

/**
 * Compact live preview strip for the 3-level Waqaf Guidance slider.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WaqafLevelLivePreviewStrip(
    level: WaqafLevel,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode = GuidedColorVisionMode.DEFAULT,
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
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            ) {
                when (level) {
                    WaqafLevel.EASY -> {
                        WaqafDividerCue(WaqafDisplayStyle.SOLID_STOP, "", null, arabicTextStyle, isDark, colorVisionMode) {}
                        WaqafDividerCue(WaqafDisplayStyle.NO_STOP_FLOW, "", null, arabicTextStyle, isDark, colorVisionMode) {}
                        WaqafDividerCue(WaqafDisplayStyle.SAKTAH_BADGE, "", null, arabicTextStyle, isDark, colorVisionMode) {}
                    }

                    WaqafLevel.INTERMEDIATE -> {
                        WaqafDividerCue(WaqafDisplayStyle.SOLID_STOP, "", null, arabicTextStyle, isDark, colorVisionMode) {}
                        WaqafDividerCue(WaqafDisplayStyle.OPTIONAL_PREFER_STOP, "", null, arabicTextStyle, isDark, colorVisionMode) {}
                        WaqafDividerCue(WaqafDisplayStyle.DASHED_OPTIONAL, "", null, arabicTextStyle, isDark, colorVisionMode) {}
                        WaqafDividerCue(WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE, "", null, arabicTextStyle, isDark, colorVisionMode) {}
                        WaqafDividerCue(WaqafDisplayStyle.NO_STOP_FLOW, "", null, arabicTextStyle, isDark, colorVisionMode) {}
                        WaqafDividerCue(WaqafDisplayStyle.MUANAQAH_PAIR, "", 1, arabicTextStyle, isDark, colorVisionMode) {}
                    }

                    WaqafLevel.STANDARD -> {
                        val nativeStyle = arabicTextStyle.copy(
                            fontSize = arabicTextStyle.fontSize.value.coerceIn(18f, 28f).sp,
                            lineHeight = (arabicTextStyle.fontSize.value.coerceIn(18f, 28f) * 1.45f).sp,
                        )
                        listOf("ۘ", "ۗ", "ۚ", "ۖ", "ۙ", "ۛ", "ۜ").forEach { sign ->
                            WaqafDividerCue(WaqafDisplayStyle.NATIVE_GLYPH, sign, null, nativeStyle, isDark, colorVisionMode) {}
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
            dimTaMarbutahDots = false,
            dimIqlabSilentNun = false,
            dimIdghamKamilNun = false,
            highlightSadSinCue = false,
            highlightGharibMarks = false,
            ghostVowelsEnabled = false,
            showGharibCues = false,
            ghunnahAccentEnabled = false,
            qalqalahDotEnabled = false,
            boldMadd6WaveEnabled = false,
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
    isDark: Boolean = false,
) {
    val onBg = colorScheme.onBackground
    val activeFill = if (isDark) Color(0xFF2B2926) else Color(0xFFF3EFE6)
    val activeBorder = if (isDark) Color(0xFF78716C).alpha(0.78f) else Color(0xFFA8A29E).alpha(0.85f)
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val fittedStyle = rememberAutoFitArabicStyle(
            sampleText = "بِسْمِ اللّٰهِ   الرَّحْمٰنِ",
            targetStyle = arabicTextStyle.copy(color = onBg),
            maxWidthPx = constraints.maxWidth,
            widthBudgetFraction = 0.78f,
            minFontSizeSp = 12f,
            lineHeightRatio = 1.65f,
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            if (enabled) activeFill
                            else colorScheme.surfaceContainerHigh.alpha(0.55f)
                        )
                        .then(
                            if (enabled) Modifier.border(1.dp, activeBorder, RoundedCornerShape(7.dp))
                            else Modifier
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(text = "بِسْمِ اللّٰهِ", style = fittedStyle, maxLines = 1, softWrap = false)
                }
                Box(
                    modifier = Modifier
                        .alpha(if (enabled) 0.25f else 1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(colorScheme.surfaceContainerHigh.alpha(0.55f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(text = "الرَّحْمٰنِ", style = fittedStyle, maxLines = 1, softWrap = false)
                }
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
    val targetSp = arabicTextStyle.fontSize.value.coerceIn(16f, 44f)
    val badgeStyle = remember(arabicTextStyle, onBg, targetSp) {
        arabicTextStyle.copy(
            fontSize = targetSp.sp,
            color = onBg,
            lineHeight = (targetSp * 1.45f).sp,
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
internal fun ChunkBoxesMiniPreview(
    boxed: Boolean,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
) {
    val onBg = colorScheme.onBackground
    val boxBg = if (isDark) {
        colorScheme.surfaceContainerHigh.alpha(0.75f)
    } else {
        colorScheme.surfaceContainerHighest.alpha(0.55f)
    }
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val fittedStyle = rememberAutoFitArabicStyle(
            sampleText = "بِسْمِ اللّٰهِ",
            targetStyle = arabicTextStyle.copy(color = onBg),
            maxWidthPx = constraints.maxWidth,
            widthBudgetFraction = 0.80f,
            minFontSizeSp = 13f,
            lineHeightRatio = 1.65f,
        )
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
                Text(text = "بِسْمِ اللّٰهِ", style = fittedStyle, maxLines = 1, softWrap = false)
            }
        }
    }
}
