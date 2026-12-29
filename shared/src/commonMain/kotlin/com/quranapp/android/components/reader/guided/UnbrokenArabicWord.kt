package com.quranapp.android.components.reader.guided

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle

internal data class ColorRun(
    val start: Int,
    val end: Int,
    val color: Color,
)

/**
 * Extracts contiguous non-overlapping color runs partitioning `0 until annotated.length`.
 * Later span styles override earlier ones (matching Compose's `SpanStyle` resolution).
 */
internal fun extractColorRuns(
    annotated: AnnotatedString,
    defaultColor: Color,
): List<ColorRun> {
    val len = annotated.length
    if (len == 0) return emptyList()

    val charColors = LongArray(len) { defaultColor.value.toLong() }
    for (range in annotated.spanStyles) {
        val c = range.item.color
        if (c == Color.Unspecified) continue
        val s = range.start.coerceIn(0, len)
        val e = range.end.coerceIn(s, len)
        if (e > s) {
            val raw = c.value.toLong()
            for (i in s until e) {
                charColors[i] = raw
            }
        }
    }

    val runs = ArrayList<ColorRun>(4)
    var runStart = 0
    var runColor = charColors[0]
    for (i in 1 until len) {
        if (charColors[i] != runColor) {
            runs.add(ColorRun(runStart, i, Color(runColor.toULong())))
            runStart = i
            runColor = charColors[i]
        }
    }
    runs.add(ColorRun(runStart, len, Color(runColor.toULong())))
    return runs
}

/**
 * Returns true if [annotated] has at least two distinct color runs (where Android's
 * `StaticLayout`/`Minikin` would split HarfBuzz shaping runs on `ForegroundColorSpan` boundaries).
 */
internal fun hasMultipleColorRuns(
    annotated: AnnotatedString,
    defaultColor: Color,
): Boolean {
    if (annotated.spanStyles.isEmpty() || annotated.length < 2) return false
    return extractColorRuns(annotated, defaultColor).size > 1
}

/**
 * Assigns each glyph in an RTL HarfBuzz glyph buffer to its exact ARGB color given:
 * - [isMark]: true for zero-advance / GDEF mark glyphs (length = totalGlyphs)
 * - [runColorsArgb]: ARGB color per logical color run (index 0 = start of word)
 * - [runBaseCounts]: base-glyph count per logical color run (must sum to `isMark.count { !it }`)
 *
 * In HarfBuzz RTL visual order, logical runs appear in reverse (`lastIndex` down to `0`) and
 * combining mark glyphs immediately precede their owning base glyph.
 * Returns null if base counts do not match (e.g., cross-boundary GSUB ligature).
 */
internal fun mapRtlGlyphColors(
    isMark: BooleanArray,
    runColorsArgb: IntArray,
    runBaseCounts: IntArray,
): IntArray? {
    val totalGlyphs = isMark.size
    if (totalGlyphs == 0 || runColorsArgb.size != runBaseCounts.size) return null

    var fullBaseCount = 0
    for (m in isMark) if (!m) fullBaseCount++
    if (fullBaseCount == 0) return null

    var subBaseSum = 0
    for (c in runBaseCounts) subBaseSum += c
    if (subBaseSum != fullBaseCount) return null

    val baseColors = IntArray(fullBaseCount)
    var cursor = 0
    for (k in runColorsArgb.lastIndex downTo 0) {
        val argb = runColorsArgb[k]
        val count = runBaseCounts[k]
        for (j in 0 until count) {
            baseColors[cursor++] = argb
        }
    }

    val glyphColors = IntArray(totalGlyphs)
    var baseIdx = fullBaseCount - 1
    var currentColor = baseColors[baseIdx]
    for (i in totalGlyphs - 1 downTo 0) {
        if (!isMark[i]) {
            currentColor = baseColors[baseIdx--]
        }
        glyphColors[i] = currentColor
    }
    return glyphColors
}

/**
 * Parses an SFNT (`ttf`/`otf`/`ttc`) font buffer and returns a `BooleanArray` indexed by glyph ID
 * where `true` indicates a mark glyph (either `hmtx` advance width == 0 or `GDEF` GlyphClassDef == 3).
 *
 * Matches HarfBuzz's zero-advance mark classification with 0 mismatches across LPMQ Isep Misbah,
 * KFGQPC Uthmanic Hafs, and Scheherazade New.
 */
internal fun parseSfntMarkGlyphTable(
    size: Int,
    readU8: (Int) -> Int,
    ttcIndex: Int = 0,
): BooleanArray? {
    fun readU16(off: Int): Int =
        ((readU8(off) and 0xFF) shl 8) or (readU8(off + 1) and 0xFF)

    fun readI32(off: Int): Int =
        ((readU8(off) and 0xFF) shl 24) or
            ((readU8(off + 1) and 0xFF) shl 16) or
            ((readU8(off + 2) and 0xFF) shl 8) or
            (readU8(off + 3) and 0xFF)

    return try {
        if (size < 12) return null

        val magic = readI32(0)
        val sfntOffset = if (magic == 0x74746366) { // 'ttcf'
            val numFonts = readI32(8)
            if (ttcIndex < 0 || ttcIndex >= numFonts) return null
            val entryOff = 12 + ttcIndex * 4
            if (entryOff + 4 > size) return null
            readI32(entryOff)
        } else {
            0
        }
        if (sfntOffset < 0 || sfntOffset + 12 > size) return null

        val numTables = readU16(sfntOffset + 4)
        var maxpOff = -1
        var hheaOff = -1
        var hmtxOff = -1
        var gdefOff = -1
        var gdefLen = 0

        for (i in 0 until numTables) {
            val rec = sfntOffset + 12 + i * 16
            if (rec + 16 > size) break
            val tag = readI32(rec)
            val offset = readI32(rec + 8)
            val length = readI32(rec + 12)
            if (offset < 0 || length < 0 || offset + length > size) continue
            when (tag) {
                0x6D617870 -> maxpOff = offset // 'maxp'
                0x68686561 -> hheaOff = offset // 'hhea'
                0x686D7478 -> hmtxOff = offset // 'hmtx'
                0x47444546 -> { // 'GDEF'
                    gdefOff = offset
                    gdefLen = length
                }
            }
        }
        if (maxpOff < 0 || hheaOff < 0 || hmtxOff < 0) return null

        val numGlyphs = readU16(maxpOff + 4)
        val numHMetrics = readU16(hheaOff + 34)
        if (numGlyphs <= 0 || numHMetrics <= 0) return null

        val isMark = BooleanArray(numGlyphs)
        var lastAdv = 0
        for (gid in 0 until numGlyphs) {
            if (gid < numHMetrics) {
                val advOff = hmtxOff + gid * 4
                if (advOff + 2 <= size) {
                    lastAdv = readU16(advOff)
                }
            }
            if (lastAdv == 0) {
                isMark[gid] = true
            }
        }

        if (gdefOff >= 0 && gdefLen >= 6) {
            val classDefRel = readU16(gdefOff + 4)
            if (classDefRel > 0 && classDefRel + 4 <= gdefLen) {
                val cd = gdefOff + classDefRel
                val format = readU16(cd)
                when (format) {
                    1 -> if (cd + 6 <= size) {
                        val startGid = readU16(cd + 2)
                        val count = readU16(cd + 4)
                        for (i in 0 until count) {
                            val p = cd + 6 + i * 2
                            if (p + 2 > size) break
                            val cls = readU16(p)
                            val gid = startGid + i
                            if (cls == 3 && gid in 0 until numGlyphs) {
                                isMark[gid] = true
                            }
                        }
                    }

                    2 -> if (cd + 4 <= size) {
                        val rangeCount = readU16(cd + 2)
                        for (i in 0 until rangeCount) {
                            val p = cd + 4 + i * 6
                            if (p + 6 > size) break
                            val startGid = readU16(p)
                            val endGid = readU16(p + 2)
                            val cls = readU16(p + 4)
                            if (cls == 3) {
                                val lo = startGid.coerceIn(0, numGlyphs - 1)
                                val hi = endGid.coerceIn(lo, numGlyphs - 1)
                                for (gid in lo..hi) {
                                    isMark[gid] = true
                                }
                            }
                        }
                    }
                }
            }
        }

        isMark
    } catch (_: Throwable) {
        null
    }
}

/**
 * Platform-prepared unbroken HarfBuzz glyph run for a multi-color Arabic word.
 *
 * - On Desktop (Skia): always null (Skia already shapes multi-color AnnotatedStrings in a single
 *   unbroken HarfBuzz run).
 * - On Android (API 31+): shapes the full word via `TextRunShaper.shapeTextRun` in ONE unbroken
 *   HarfBuzz call and maps each glyph to its exact [ColorRun], then draws via `Canvas.drawGlyphs`.
 */
internal expect class UnbrokenArabicShapedWord {
    val advanceWidthPx: Float
}

internal expect fun supportsUnbrokenArabicShaping(): Boolean

@Composable
internal expect fun rememberUnbrokenArabicShapedWord(
    annotated: AnnotatedString,
    arabicTextStyle: TextStyle,
    defaultColor: Color,
    singleColorOverride: Color? = null,
): UnbrokenArabicShapedWord?

internal expect fun DrawScope.drawUnbrokenArabicShapedWord(
    shaped: UnbrokenArabicShapedWord,
    leftX: Float,
    baselineY: Float,
    dstOut: Boolean = false,
    strokeWidthPx: Float = 0f,
)
