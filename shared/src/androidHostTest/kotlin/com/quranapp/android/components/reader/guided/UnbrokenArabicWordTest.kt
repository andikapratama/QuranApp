package com.quranapp.android.components.reader.guided

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class UnbrokenArabicWordTest {

    @Test
    fun extractColorRuns_partitionsWaNisaCorrectly() {
        val text = "وَّنِسَاۤءً" // 4:1: [0..3) وَّ blue, [3..9) نِسَاۤ black, [9..11) ءً dim
        val black = Color(0xFF111111)
        val blue = Color(0xFF2563EB)
        val dim = Color(0x40111111)

        val annotated = buildAnnotatedString {
            append(text)
            addStyle(SpanStyle(color = black), 0, text.length)
            addStyle(SpanStyle(color = blue), 0, 3)
            addStyle(SpanStyle(color = dim), 9, 11)
        }

        val runs = extractColorRuns(annotated, black)
        assertEquals(3, runs.size)
        assertEquals(ColorRun(0, 3, blue), runs[0])
        assertEquals(ColorRun(3, 9, black), runs[1])
        assertEquals(ColorRun(9, 11, dim), runs[2])
        assertTrue(hasMultipleColorRuns(annotated, black))
    }

    @Test
    fun extractColorRuns_singleColorHasNoSplit() {
        val black = Color(0xFF111111)
        val annotated = buildAnnotatedString {
            append("بِسْمِ")
            addStyle(SpanStyle(color = black), 0, 6)
        }

        val runs = extractColorRuns(annotated, black)
        assertEquals(1, runs.size)
        assertFalse(hasMultipleColorRuns(annotated, black))
    }

    @Test
    fun mapRtlGlyphColors_mapsWaNisaGlyphsAndMarksExactly() {
        // Real HarfBuzz RTL glyph sequence for 4:1 `وَّنِسَاۤءً`:
        // [0] ً (mark), [1] ء (base), [2] ۤ (mark), [3] ا (base), [4] َ (mark),
        // [5] س (base), [6] ِ (mark), [7] ن (base), [8] َّ (mark), [9] و (base)
        val isMark = booleanArrayOf(
            true, false,  // ءً
            true, false,  // اۤ
            true, false,  // سَ
            true, false,  // نِ
            true, false,  // وَّ
        )
        val blue = Color(0xFF2563EB).toArgb()
        val black = Color(0xFF111111).toArgb()
        val dim = Color(0x40111111).toArgb()

        val mapped = mapRtlGlyphColors(
            isMark = isMark,
            runColorsArgb = intArrayOf(blue, black, dim),
            runBaseCounts = intArrayOf(1, 3, 1), // و (1), ن س ا (3), ء (1)
        )
        assertNotNull(mapped)
        assertArrayEquals(
            intArrayOf(
                dim, dim,     // ً, ء
                black, black, // ۤ, ا
                black, black, // َ, س
                black, black, // ِ, ن
                blue, blue,   // َّ, و
            ),
            mapped,
        )
    }

    @Test
    fun mapRtlGlyphColors_handlesMultiMarkDecompositionInAdDallin() {
        // Real HarfBuzz RTL glyph sequence for 1:7 `الضَّاۤلِّيْنَ`:
        // In unbroken shaping, `ضَّ` produces TWO marks (`َ.panjang` + `ّ`) before base `ض`
        // while `ال` has 2 bases (`ل`, `ا`) with 0 marks.
        val isMark = booleanArrayOf(
            true, false,        // نَ
            true, false,        // يْ
            true, true, false,  // لِّ
            true, false,        // اۤ
            true, true, false,  // ضَّ (2 marks!)
            false,              // ل
            false,              // ا
        )
        val grey = Color(0x40111111).toArgb()
        val black = Color(0xFF111111).toArgb()

        val mapped = mapRtlGlyphColors(
            isMark = isMark,
            runColorsArgb = intArrayOf(grey, black),
            runBaseCounts = intArrayOf(2, 5), // ال (2), ض ا ل ي ن (5)
        )
        assertNotNull(mapped)
        assertArrayEquals(
            intArrayOf(
                black, black,
                black, black,
                black, black, black,
                black, black,
                black, black, black,
                grey,
                grey,
            ),
            mapped,
        )
    }

    @Test
    fun mapRtlGlyphColors_returnsNullOnCrossBoundaryLigature() {
        // e.g. `وَمِمَّا` when stacked `مم` ligature merges 2 differently colored mims into 1 base glyph
        val isMark = booleanArrayOf(false, true, false, true, false) // 3 bases total
        val mapped = mapRtlGlyphColors(
            isMark = isMark,
            runColorsArgb = intArrayOf(0xFF000000.toInt(), 0xFF2563EB.toInt(), 0xFF000000.toInt()),
            runBaseCounts = intArrayOf(2, 1, 1), // sub-runs see 4 bases != 3
        )
        assertNull(mapped)
    }

    @Test
    fun parseSfntMarkGlyphTable_classifiesLpmqAndBundledFontsAccurately() {
        val fontDir = findFontResourceDir()
        assertNotNull("Could not locate composeResources/font directory", fontDir)

        val lpmqBytes = File(fontDir, "lpmq_isep_misbah.ttf").readBytes()
        val lpmqMarks = parseSfntMarkGlyphTable(
            size = lpmqBytes.size,
            readU8 = { lpmqBytes[it].toInt() and 0xFF },
        )
        assertNotNull(lpmqMarks)
        // Base letters (uni0648 و = 309, uniFE8E ـا = 476, nun = 578) must NOT be marks
        assertFalse(lpmqMarks!![309])
        assertFalse(lpmqMarks[476])
        assertFalse(lpmqMarks[578])
        // Standard zero-advance marks (uni064B = 312, uni0650 = 320, uniFC60 = 446) must be marks
        assertTrue(lpmqMarks[312])
        assertTrue(lpmqMarks[320])
        assertTrue(lpmqMarks[446])
        // GDEF-only mark glyphs with non-zero hmtx advance (uni0654 = 330, uni06D6 = 389, uni06EC = 705, uni06EA = 706)
        assertTrue(lpmqMarks[330])
        assertTrue(lpmqMarks[389])
        assertTrue(lpmqMarks[705])
        assertTrue(lpmqMarks[706])

        // Also verify bundled Uthmani and Scheherazade New parse cleanly
        for (name in listOf("uthmanic_hafs.ttf", "scheherazadenew_regular.ttf")) {
            val bytes = File(fontDir, name).readBytes()
            val table = parseSfntMarkGlyphTable(
                size = bytes.size,
                readU8 = { bytes[it].toInt() and 0xFF },
            )
            assertNotNull("Failed to parse $name", table)
            assertTrue("Expected marks in $name", table!!.any { it })
            assertTrue("Expected base glyphs in $name", table.any { !it })
        }
    }

    private fun findFontResourceDir(): File? {
        val candidates = listOf(
            File("src/commonMain/composeResources/font"),
            File("shared/src/commonMain/composeResources/font"),
        )
        return candidates.firstOrNull { it.isDirectory && File(it, "lpmq_isep_misbah.ttf").isFile }
    }
}
