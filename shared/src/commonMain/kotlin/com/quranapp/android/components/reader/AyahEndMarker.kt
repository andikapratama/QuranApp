package com.quranapp.android.components.reader

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.uthmanic_hafs
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.platformTextStyle
import org.jetbrains.compose.resources.Font
import kotlin.math.roundToInt

/**
 * Exact inner-oval geometry of the KFGQPC Uthmanic Hafs (`uthmanic_hafs.ttf`) ayah medallion
 * measured from the font's `glyf` metrics and rendered digit differential:
 * - `upem = 2048`, `U+06DD` & all precomposed `1..286` medallions: advance = `1595`,
 *   bounds `(37, -419)..(1514, 1406)`
 * - Inner digit vertical center above baseline: `457.4 / 2048 ≈ 0.2233em`
 * - Inner digit horizontal center fraction of advance width: `0.484`
 * - Outer silhouette geometric center: `x = 0.4862 * adv`, `y = +0.2410em` above baseline
 */
internal const val KFGQPC_MEDALLION_CENTER_ABOVE_BASELINE_EM = 0.2233f
internal const val KFGQPC_MEDALLION_CENTER_X_FRACTION = 0.484f
private const val KFGQPC_MEDALLION_FILL_CENTER_ABOVE_BASELINE_EM = 0.2410f
private const val KFGQPC_MEDALLION_FILL_CENTER_X_FRACTION = 0.4862f

private sealed interface MedallionFillCmd {
    data class Move(val xEm: Float, val yEm: Float) : MedallionFillCmd
    data class Quad(val cxEm: Float, val cyEm: Float, val xEm: Float, val yEm: Float) : MedallionFillCmd
}

/**
 * Exact quadratic Bezier commands of `U+06DD` outer contour 0 from `uthmanic_hafs.ttf`, shrunk
 * 2.5% inward toward `(775.5, 493.5)` in em units (font Y-up coordinates). Fills 100% of the
 * medallion interior — including all four curved filigree shoulders and top/bottom crowns —
 * while remaining squarely inside the black outer rim stroke.
 */
private val KFGQPC_MEDALLION_FILL_COMMANDS: Array<MedallionFillCmd> = arrayOf(
    MedallionFillCmd.Move(-0.1440f, -0.3716f),
    MedallionFillCmd.Quad(-0.1835f, -0.3611f, -0.2154f, -0.3373f),
    MedallionFillCmd.Quad(-0.2473f, -0.3135f, -0.2721f, -0.2811f),
    MedallionFillCmd.Quad(-0.3087f, -0.2326f, -0.3283f, -0.1581f),
    MedallionFillCmd.Quad(-0.3478f, -0.0836f, -0.3492f, -0.0345f),
    MedallionFillCmd.Quad(-0.3516f, +0.0298f, -0.3356f, +0.1040f),
    MedallionFillCmd.Quad(-0.3197f, +0.1783f, -0.2854f, +0.2292f),
    MedallionFillCmd.Quad(-0.2568f, +0.2730f, -0.2109f, +0.3071f),
    MedallionFillCmd.Quad(-0.1650f, +0.3411f, -0.1107f, +0.3454f),
    MedallionFillCmd.Quad(-0.1083f, +0.3554f, -0.1007f, +0.3659f),
    MedallionFillCmd.Quad(-0.0931f, +0.3763f, -0.0797f, +0.3816f),
    MedallionFillCmd.Quad(-0.0750f, +0.3844f, -0.0662f, +0.3861f),
    MedallionFillCmd.Quad(-0.0574f, +0.3878f, -0.0459f, +0.3849f),
    MedallionFillCmd.Quad(-0.0478f, +0.4092f, -0.0326f, +0.4218f),
    MedallionFillCmd.Quad(-0.0174f, +0.4344f, +0.0002f, +0.4344f),
    MedallionFillCmd.Quad(+0.0174f, +0.4344f, +0.0326f, +0.4218f),
    MedallionFillCmd.Quad(+0.0478f, +0.4092f, +0.0464f, +0.3849f),
    MedallionFillCmd.Quad(+0.0574f, +0.3878f, +0.0662f, +0.3861f),
    MedallionFillCmd.Quad(+0.0750f, +0.3844f, +0.0807f, +0.3816f),
    MedallionFillCmd.Quad(+0.0935f, +0.3763f, +0.1012f, +0.3659f),
    MedallionFillCmd.Quad(+0.1088f, +0.3554f, +0.1107f, +0.3454f),
    MedallionFillCmd.Quad(+0.1650f, +0.3411f, +0.2109f, +0.3071f),
    MedallionFillCmd.Quad(+0.2568f, +0.2730f, +0.2859f, +0.2292f),
    MedallionFillCmd.Quad(+0.3197f, +0.1783f, +0.3356f, +0.1040f),
    MedallionFillCmd.Quad(+0.3516f, +0.0298f, +0.3502f, -0.0345f),
    MedallionFillCmd.Quad(+0.3482f, -0.0836f, +0.3285f, -0.1581f),
    MedallionFillCmd.Quad(+0.3087f, -0.2326f, +0.2726f, -0.2811f),
    MedallionFillCmd.Quad(+0.2483f, -0.3135f, +0.2159f, -0.3373f),
    MedallionFillCmd.Quad(+0.1835f, -0.3611f, +0.1440f, -0.3716f),
    MedallionFillCmd.Quad(+0.1188f, -0.3992f, +0.0788f, -0.4163f),
    MedallionFillCmd.Quad(+0.0383f, -0.4344f, +0.0002f, -0.4339f),
    MedallionFillCmd.Quad(-0.0378f, -0.4344f, -0.0783f, -0.4163f),
    MedallionFillCmd.Quad(-0.1183f, -0.3997f, -0.1440f, -0.3716f),
)

/**
 * Slight scale factor so the KFGQPC oval medallion (`0.89em` tall) balances visually with
 * LPMQ Isep Misbah Arabic script at the same nominal `fontSize`.
 */
private const val KFGQPC_MEDALLION_SCALE = 1.06f

/**
 * Optional hoisted KFGQPC Uthmanic Hafs [FontFamily] so lists of [AyahEndMarker]s share one
 * font lookup instead of calling `Font(Res.font.uthmanic_hafs)` on every verse medallion.
 */
val LocalKfgqpcFontFamily = staticCompositionLocalOf<FontFamily?> { null }

private class MedallionAnchorRef {
    var rootPos: Offset? = null
    var layout: TextLayoutResult? = null
    val fillPath: Path = Path()
    var cachedFillWidth: Float = -1f
    var cachedFillBaseline: Float = -1f
    var cachedFillFontPx: Float = -1f
}

/**
 * Shared KFGQPC Uthmanic Hafs end-of-ayah medallion used consistently by both Guided Mode
 * and Study Mode, with built-in FLIP word-flight anchor registration when [flightMode] and
 * [flightSurahNo] are provided.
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
    fillColor: Color = Color.Unspecified,
    flightMode: ReaderMode? = null,
    flightSurahNo: Int = 0,
) {
    val providedKfgqpc = LocalKfgqpcFontFamily.current
    val kfgqpcFontFamily = if (providedKfgqpc != null) {
        providedKfgqpc
    } else {
        val kfgqpcFont = Font(Res.font.uthmanic_hafs)
        remember(kfgqpcFont) { FontFamily(kfgqpcFont) }
    }
    val isDark = ThemeUtils.observeDarkTheme()
    val resolvedFillColor = when {
        fillColor != Color.Unspecified -> fillColor
        isDark -> colorScheme.surfaceContainerHigh
        else -> Color.White
    }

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

    val density = LocalDensity.current
    val baseFontSizeSp = resolvedOrnamentStyle.fontSize.value
    val baseFontSizePx = with(density) { resolvedOrnamentStyle.fontSize.toPx() }

    val latinLabel = remember(ayahNo) { ayahNo.toString() }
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

    val ornamentText = remember(ayahNo, useLatinDigits) {
        if (useLatinDigits) "\u06DD" else toArabicIndicDigits(ayahNo)
    }

    val flightController = LocalReaderWordFlight.current
    val trackFlight = flightController != null && flightMode != null && flightSurahNo > 0
    val flightKey = remember(flightSurahNo, ayahNo) {
        WordFlightKey(flightSurahNo, ayahNo, AYAH_END_FLIGHT_WORD_INDEX)
    }

    if (trackFlight && flightController != null && flightMode != null) {
        DisposableEffect(flightController, flightMode, flightKey) {
            onDispose { flightController.unregisterWord(flightMode, flightKey) }
        }
    }

    val anchorRef = remember(flightKey, ornamentText) { MedallionAnchorRef() }

    fun syncFlightAnchor() {
        if (!trackFlight || flightController == null || flightMode == null) return
        val pos = anchorRef.rootPos ?: return
        val layout = anchorRef.layout ?: return
        flightController.registerWord(
            mode = flightMode,
            entry = WordFlightEntry(
                key = flightKey,
                text = ornamentText,
                annotatedText = null,
                anchorX = pos.x + layout.size.width * 0.5f,
                baselineY = pos.y + layout.firstBaseline,
                widthPx = layout.size.width.toFloat(),
                heightPx = layout.size.height.toFloat(),
                baselineOffsetPx = layout.firstBaseline,
                fontSizePx = baseFontSizePx,
                textStyle = resolvedOrnamentStyle,
                isFocused = false,
                overlayText = if (useLatinDigits) latinLabel else null,
                overlayTextStyle = if (useLatinDigits) digitStyle else null,
                overlayFontSizePx = if (useLatinDigits) digitFontSizePx else 0f,
                cachedLayout = layout,
            ),
        )
    }

    if (trackFlight) {
        SideEffect {
            syncFlightAnchor()
        }
    }

    val flightVisibilityModifier = if (trackFlight && flightController != null && flightMode != null) {
        Modifier.drawWithContent {
            if (!flightController.isTargetWordHidden(flightMode, flightKey)) {
                drawContent()
            }
        }
    } else {
        Modifier
    }

    val ornamentTrackingModifier = if (trackFlight) {
        Modifier.onGloballyPositioned { coords ->
            anchorRef.rootPos = coords.positionInRoot()
            syncFlightAnchor()
        }
    } else {
        Modifier
    }

    val medallionFillModifier = Modifier.drawBehind {
        if (resolvedFillColor.alpha <= 0f) return@drawBehind
        val layout = anchorRef.layout ?: return@drawBehind
        val baseline = layout.firstBaseline
        if (!baseline.isFinite() || size.width <= 0f || baseFontSizePx <= 0f) return@drawBehind
        if (anchorRef.cachedFillWidth != size.width ||
            anchorRef.cachedFillBaseline != baseline ||
            anchorRef.cachedFillFontPx != baseFontSizePx
        ) {
            val centerX = size.width * KFGQPC_MEDALLION_FILL_CENTER_X_FRACTION
            val centerY = baseline - KFGQPC_MEDALLION_FILL_CENTER_ABOVE_BASELINE_EM * baseFontSizePx
            val path = anchorRef.fillPath
            path.reset()
            for (cmd in KFGQPC_MEDALLION_FILL_COMMANDS) {
                when (cmd) {
                    is MedallionFillCmd.Move -> path.moveTo(
                        centerX + cmd.xEm * baseFontSizePx,
                        centerY - cmd.yEm * baseFontSizePx,
                    )
                    is MedallionFillCmd.Quad -> path.quadraticTo(
                        centerX + cmd.cxEm * baseFontSizePx,
                        centerY - cmd.cyEm * baseFontSizePx,
                        centerX + cmd.xEm * baseFontSizePx,
                        centerY - cmd.yEm * baseFontSizePx,
                    )
                }
            }
            path.close()
            anchorRef.cachedFillWidth = size.width
            anchorRef.cachedFillBaseline = baseline
            anchorRef.cachedFillFontPx = baseFontSizePx
        }
        drawPath(path = anchorRef.fillPath, color = resolvedFillColor)
    }

    if (!useLatinDigits) {
        Text(
            text = ornamentText,
            style = resolvedOrnamentStyle,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { layout ->
                anchorRef.layout = layout
                if (trackFlight) syncFlightAnchor()
            },
            modifier = modifier
                .then(flightVisibilityModifier)
                .then(ornamentTrackingModifier)
                .then(medallionFillModifier),
        )
        return
    }

    Layout(
        modifier = modifier.then(flightVisibilityModifier),
        content = {
            Text(
                text = ornamentText,
                style = resolvedOrnamentStyle,
                maxLines = 1,
                softWrap = false,
                onTextLayout = { layout ->
                    anchorRef.layout = layout
                    if (trackFlight) syncFlightAnchor()
                },
                modifier = ornamentTrackingModifier.then(medallionFillModifier),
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
