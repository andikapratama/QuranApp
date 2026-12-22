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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.uthmanic_hafs
import com.quranapp.android.theme.platformTextStyle
import org.jetbrains.compose.resources.Font
import kotlin.math.roundToInt

/**
 * Exact inner-oval geometry of the KFGQPC Uthmanic Hafs (`uthmanic_hafs.ttf`) ayah medallion
 * measured from the font's `glyf` metrics and rendered digit differential:
 * - `upem = 2048`, `U+06DD` advance = `1595`, bounds `(37, -419)..(1514, 1406)`
 * - Inner digit vertical center above baseline: `457.4 / 2048 ≈ 0.2233em`
 * - Inner digit horizontal center fraction of advance width: `0.484`
 */
private const val KFGQPC_MEDALLION_CENTER_ABOVE_BASELINE_EM = 0.2233f
private const val KFGQPC_MEDALLION_CENTER_X_FRACTION = 0.484f

/**
 * Slight scale factor so the KFGQPC oval medallion (`0.89em` tall) balances visually with
 * LPMQ Isep Misbah Arabic script at the same nominal `fontSize`.
 */
private const val KFGQPC_MEDALLION_SCALE = 1.06f

/**
 * Shared KFGQPC Uthmanic Hafs end-of-ayah medallion used consistently by both Guided Mode
 * and Study Mode.
 *
 * - When [useLatinDigits] is false, renders Arabic-Indic digits (`١`–`٢٨٦`) directly in
 *   `uthmanic_hafs.ttf`, which contains pre-composed single-glyph Madani Mushaf medallions
 *   for every verse number `1..286` (without needing a separate `\u06DD` prefix).
 * - When [useLatinDigits] is true, renders the empty KFGQPC `U+06DD` (`۝`) medallion and
 *   centers crisp Latin digits inside its inner oval.
 */
@Composable
fun AyahEndMarker(
    ayahNo: Int,
    arabicTextStyle: TextStyle,
    useLatinDigits: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) {
    val kfgqpcFont = Font(Res.font.uthmanic_hafs)
    val kfgqpcFontFamily = remember(kfgqpcFont) { FontFamily(kfgqpcFont) }

    val fallbackColor = LocalContentColor.current
    val resolvedOrnamentStyle = LocalTextStyle.current.merge(arabicTextStyle).let { style ->
        val resolvedColor = when {
            color != Color.Unspecified -> color
            style.color != Color.Unspecified -> style.color
            else -> fallbackColor
        }
        val medallionFontSize = (style.fontSize.value * KFGQPC_MEDALLION_SCALE).sp
        style.copy(
            fontFamily = kfgqpcFontFamily,
            fontSize = medallionFontSize,
            color = resolvedColor,
        )
    }

    if (!useLatinDigits) {
        // KFGQPC Uthmanic Hafs shapes Arabic-Indic verse numbers 1..286 directly into
        // single pre-composed enclosed ayah medallion glyphs (no \u06DD prefix).
        val arabicMarker = remember(ayahNo) { toArabicIndicDigits(ayahNo) }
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
        latinLabel.length >= 3 -> 0.22f
        latinLabel.length == 2 -> 0.29f
        else -> 0.34f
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
        val medallionCenterY = if (ornamentBaseline != AlignmentLine.Unspecified) {
            ornamentBaseline - KFGQPC_MEDALLION_CENTER_ABOVE_BASELINE_EM * baseFontSizePx
        } else {
            ornament.height * 0.5f
        }

        val digitsBaseline = digits[FirstBaseline]
        val digitInkCenterInSelf = if (digitsBaseline != AlignmentLine.Unspecified) {
            digitsBaseline - 0.36f * digitFontSizePx
        } else {
            digits.height * 0.5f
        }

        val digitX = (ornament.width * KFGQPC_MEDALLION_CENTER_X_FRACTION - digits.width * 0.5f).roundToInt()
        val digitY = (medallionCenterY - digitInkCenterInSelf).roundToInt()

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
