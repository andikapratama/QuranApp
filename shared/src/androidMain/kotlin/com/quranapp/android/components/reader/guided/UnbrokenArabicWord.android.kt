package com.quranapp.android.components.reader.guided

import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Typeface
import android.graphics.fonts.Font
import android.graphics.text.TextRunShaper
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import java.util.concurrent.ConcurrentHashMap

@RequiresApi(Build.VERSION_CODES.S)
private object AndroidFontMarkTableCache {
    private val cache = ConcurrentHashMap<Long, BooleanArray>()
    private val emptySentinel = BooleanArray(0)

    fun isMarkGlyph(font: Font, glyphId: Int, paint: Paint): Boolean {
        val key = (font.sourceIdentifier.toLong() shl 16) xor (font.ttcIndex.toLong() and 0xFFFFL)
        val table = cache.computeIfAbsent(key) {
            val parsed = try {
                font.buffer?.let { raw ->
                    val dup = raw.duplicate()
                    parseSfntMarkGlyphTable(
                        size = dup.limit(),
                        readU8 = { offset -> dup.get(offset).toInt() and 0xFF },
                        ttcIndex = font.ttcIndex,
                    )
                }
            } catch (_: Throwable) {
                null
            }
            parsed ?: emptySentinel
        }
        if (table !== emptySentinel) {
            return glyphId in table.indices && table[glyphId]
        }
        // Fallback if font.buffer is unavailable: check unshaped glyph advance
        return font.getGlyphBounds(glyphId, paint, null) <= 0f
    }
}

internal class GlyphDrawBatch(
    val font: Font,
    val colorArgb: Int,
    val glyphIds: IntArray,
    val positions: FloatArray,
)

internal actual class UnbrokenArabicShapedWord(
    actual val advanceWidthPx: Float,
    internal val batches: List<GlyphDrawBatch>,
    internal val drawPaint: Paint,
)

internal actual fun supportsUnbrokenArabicShaping(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

private val dstOutXfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)

@Composable
internal actual fun rememberUnbrokenArabicShapedWord(
    annotated: AnnotatedString,
    arabicTextStyle: TextStyle,
    defaultColor: Color,
    singleColorOverride: Color?,
): UnbrokenArabicShapedWord? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    if (annotated.text.isEmpty()) return null

    val fontFamilyResolver = LocalFontFamilyResolver.current
    val density = LocalDensity.current
    val fontSizePx = with(density) { arabicTextStyle.fontSize.toPx() }
    val resolvedTypefaceState = remember(
        fontFamilyResolver,
        arabicTextStyle.fontFamily,
        arabicTextStyle.fontWeight,
        arabicTextStyle.fontStyle,
        arabicTextStyle.fontSynthesis,
    ) {
        fontFamilyResolver.resolve(
            fontFamily = arabicTextStyle.fontFamily,
            fontWeight = arabicTextStyle.fontWeight ?: FontWeight.Normal,
            fontStyle = arabicTextStyle.fontStyle ?: FontStyle.Normal,
            fontSynthesis = arabicTextStyle.fontSynthesis ?: FontSynthesis.All,
        )
    }
    val typeface = resolvedTypefaceState.value as? Typeface ?: return null
    val featureSettings = arabicTextStyle.fontFeatureSettings

    return remember(annotated, typeface, fontSizePx, featureSettings, defaultColor, singleColorOverride) {
        shapeUnbrokenArabicWordApi31(
            annotated = annotated,
            typeface = typeface,
            fontSizePx = fontSizePx,
            featureSettings = featureSettings,
            defaultColor = defaultColor,
            singleColorOverride = singleColorOverride,
        )
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun shapeUnbrokenArabicWordApi31(
    annotated: AnnotatedString,
    typeface: Typeface,
    fontSizePx: Float,
    featureSettings: String?,
    defaultColor: Color,
    singleColorOverride: Color?,
): UnbrokenArabicShapedWord? {
    val text = annotated.text
    val len = text.length
    if (len == 0 || fontSizePx <= 0f) return null

    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        this.typeface = typeface
        this.textSize = fontSizePx
        this.fontFeatureSettings = featureSettings
    }

    val full = try {
        TextRunShaper.shapeTextRun(
            text,
            0,
            len,
            0,
            len,
            0f,
            0f,
            /* isRtl = */ true,
            paint,
        )
    } catch (_: Throwable) {
        return null
    }

    val totalGlyphs = full.glyphCount()
    if (totalGlyphs <= 0) return null

    val glyphColors: IntArray = if (singleColorOverride != null) {
        val argb = singleColorOverride.toArgb()
        IntArray(totalGlyphs) { argb }
    } else {
        val runs = extractColorRuns(annotated, defaultColor)
        if (runs.isEmpty()) return null
        if (runs.size == 1) {
            val argb = runs[0].color.toArgb()
            IntArray(totalGlyphs) { argb }
        } else {
            val isMark = BooleanArray(totalGlyphs) { i ->
                AndroidFontMarkTableCache.isMarkGlyph(full.getFont(i), full.getGlyphId(i), paint)
            }
            val runColorsArgb = IntArray(runs.size) { runs[it].color.toArgb() }
            val runBaseCounts = IntArray(runs.size)
            for (k in runs.indices) {
                val run = runs[k]
                val sub = try {
                    TextRunShaper.shapeTextRun(
                        text,
                        run.start,
                        run.end - run.start,
                        0,
                        len,
                        0f,
                        0f,
                        /* isRtl = */ true,
                        paint,
                    )
                } catch (_: Throwable) {
                    return null
                }
                var bases = 0
                val subCount = sub.glyphCount()
                for (j in 0 until subCount) {
                    if (!AndroidFontMarkTableCache.isMarkGlyph(sub.getFont(j), sub.getGlyphId(j), paint)) {
                        bases++
                    }
                }
                runBaseCounts[k] = bases
            }
            mapRtlGlyphColors(
                isMark = isMark,
                runColorsArgb = runColorsArgb,
                runBaseCounts = runBaseCounts,
            ) ?: return null
        }
    }

    // Group consecutive visible glyphs with identical (font, colorArgb) into minimal drawGlyphs batches.
    // Zero-alpha runs (e.g. crispOverlay transparent prefixes) are skipped completely.
    val batches = ArrayList<GlyphDrawBatch>(4)
    var i = 0
    while (i < totalGlyphs) {
        val colorArgb = glyphColors[i]
        if ((colorArgb ushr 24) == 0) {
            i++
            continue
        }
        val font = full.getFont(i)
        var j = i + 1
        while (j < totalGlyphs && glyphColors[j] == colorArgb && full.getFont(j) == font) {
            j++
        }
        val count = j - i
        val ids = IntArray(count)
        val pos = FloatArray(count * 2)
        for (k in 0 until count) {
            val g = i + k
            ids[k] = full.getGlyphId(g)
            pos[k * 2] = full.getGlyphX(g)
            pos[k * 2 + 1] = full.getGlyphY(g)
        }
        batches.add(GlyphDrawBatch(font = font, colorArgb = colorArgb, glyphIds = ids, positions = pos))
        i = j
    }

    return UnbrokenArabicShapedWord(
        advanceWidthPx = full.advance,
        batches = batches,
        drawPaint = paint,
    )
}

internal actual fun DrawScope.drawUnbrokenArabicShapedWord(
    shaped: UnbrokenArabicShapedWord,
    leftX: Float,
    baselineY: Float,
    dstOut: Boolean,
    strokeWidthPx: Float,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    if (shaped.batches.isEmpty()) return

    val paint = shaped.drawPaint
    if (strokeWidthPx > 0f) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidthPx
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
    } else {
        paint.style = Paint.Style.FILL
    }
    paint.xfermode = if (dstOut) dstOutXfermode else null

    drawIntoCanvas { composeCanvas ->
        val nativeCanvas = composeCanvas.nativeCanvas
        nativeCanvas.save()
        nativeCanvas.translate(leftX, baselineY)
        for (batch in shaped.batches) {
            paint.color = batch.colorArgb
            nativeCanvas.drawGlyphs(
                batch.glyphIds,
                0,
                batch.positions,
                0,
                batch.glyphIds.size,
                batch.font,
                paint,
            )
        }
        nativeCanvas.restore()
    }
}
