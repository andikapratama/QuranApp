package com.quranapp.android.components.reader

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.quranapp.android.theme.platformTextStyle
import kotlin.math.roundToInt

/**
 * Geometric vertical center of the LPMQ Isep Misbah U+06DD (`۝`) ornament above its baseline,
 * measured directly from the font's `glyf` metrics:
 * `upem = 2048`, `U+06DD` bounds `ymin = -650, ymax = +1351` (center `+350.5`),
 * native small ayah digits `ymin = 0, ymax = +599` (center `+299.5`).
 * Using `330 / 2048 ≈ 0.161em` matches the exact visual center of the rosette's inner ring.
 */
private const val LPMQ_END_OF_AYAH_CENTER_ABOVE_BASELINE_EM = 0.161f

/**
 * Shared U+06DD (`۝`) end-of-ayah marker used consistently by both Guided Mode and Study Mode.
 *
 * - When [useLatinDigits] is false, renders `"\u06DD" + Arabic-Indic digits` directly in the
 *   Quran Arabic font so HarfBuzz shapes the native enclosed small digits inside the `۝` rosette.
 * - When [useLatinDigits] is true, renders the same `U+06DD` (`۝`) ornament and centers crisp
 *   Latin digits inside its inner ring (since LPMQ's OpenType GSUB only encloses Arabic-Indic
 *   digits and leaves Latin digits outside the ornament).
 */
@Composable
fun AyahEndMarker(
    ayahNo: Int,
    arabicTextStyle: TextStyle,
    useLatinDigits: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) {
    val fallbackColor = LocalContentColor.current
    val resolvedOrnamentStyle = LocalTextStyle.current.merge(arabicTextStyle).let { style ->
        val resolvedColor = when {
            color != Color.Unspecified -> color
            style.color != Color.Unspecified -> style.color
            else -> fallbackColor
        }
        style.copy(color = resolvedColor)
    }

    if (!useLatinDigits) {
        val arabicMarker = remember(ayahNo) { "\u06DD${toArabicIndicDigits(ayahNo)}" }
        Text(
            text = arabicMarker,
            style = resolvedOrnamentStyle,
            maxLines = 1,
            softWrap = false,
            modifier = modifier,
        )
        return
    }

    val latinLabel = remember(ayahNo) { ayahNo.toString() }
    val density = LocalDensity.current
    val baseFontSizeSp = resolvedOrnamentStyle.fontSize.value
    val baseFontSizePx = with(density) { resolvedOrnamentStyle.fontSize.toPx() }
    val digitScale = when {
        latinLabel.length >= 3 -> 0.25f
        latinLabel.length == 2 -> 0.31f
        else -> 0.36f
    }
    val digitFontSize = (baseFontSizeSp * digitScale).sp
    val digitFontSizePx = with(density) { digitFontSize.toPx() }
    val digitStyle = typography.labelSmall.copy(
        fontSize = digitFontSize,
        lineHeight = digitFontSize * 1.05f,
        letterSpacing = if (latinLabel.length >= 3) (-0.35).sp else 0.sp,
        fontWeight = FontWeight.SemiBold,
        color = resolvedOrnamentStyle.color,
        textAlign = TextAlign.Center,
        textDirection = TextDirection.Ltr,
        platformStyle = platformTextStyle(includeFontPadding = false),
    )

    Layout(
        modifier = modifier,
        content = {
            Text(
                text = "\u06DD",
                style = resolvedOrnamentStyle,
                maxLines = 1,
                softWrap = false,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = latinLabel,
                    style = digitStyle,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val ornament = measurables[0].measure(loose)
        val digits = measurables[1].measure(loose)

        val ornamentBaseline = ornament[FirstBaseline]
        val rosetteCenterY = if (ornamentBaseline != AlignmentLine.Unspecified) {
            ornamentBaseline - LPMQ_END_OF_AYAH_CENTER_ABOVE_BASELINE_EM * baseFontSizePx
        } else {
            ornament.height * 0.5f
        }

        val digitsBaseline = digits[FirstBaseline]
        val digitInkCenterInSelf = if (digitsBaseline != AlignmentLine.Unspecified) {
            digitsBaseline - 0.36f * digitFontSizePx
        } else {
            digits.height * 0.5f
        }

        val digitX = ((ornament.width - digits.width) * 0.5f).roundToInt()
        val digitY = (rosetteCenterY - digitInkCenterInSelf).roundToInt()

        layout(
            width = ornament.width,
            height = ornament.height,
            alignmentLines = if (ornamentBaseline != AlignmentLine.Unspecified) {
                mapOf(FirstBaseline to ornamentBaseline)
            } else {
                emptyMap()
            },
        ) {
            ornament.place(0, 0)
            digits.place(digitX, digitY)
        }
    }
}

fun toArabicIndicDigits(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
