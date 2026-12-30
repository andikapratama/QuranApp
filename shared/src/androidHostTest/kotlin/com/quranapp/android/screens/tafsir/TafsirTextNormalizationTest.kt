package com.quranapp.android.screens.tafsir

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TafsirTextNormalizationTest {
    @Test
    fun bindsLeadingWaqafMarksToPrecedingWordWithNonBreakingSpace() {
        val raw = "وَالْعُدْوَانِ ۖوَاتَّقُوا اللّٰهَ ۗاِنَّ اللّٰهَ شَدِيْدُ الْعِقَابِ"
        val normalized = normalizeArabicWaqafSpacing(raw)

        assertEquals(
            "وَالْعُدْوَانِ\u00A0\u00A0\u00A0ۖ وَاتَّقُوا اللّٰهَ\u00A0\u00A0\u00A0ۗ اِنَّ اللّٰهَ شَدِيْدُ الْعِقَابِ",
            normalized,
        )
        assertFalse(
            "Waqaf mark should never follow a breakable space",
            normalized.contains(" \u06D6") || normalized.contains(" \u06D7"),
        )
    }

    @Test
    fun padsAttachedTrailingWaqafMarksToPreventLpmqCollisions() {
        val raw = "اَوْلِيَاۤءَۗ قَلِيْلًا"
        assertEquals(
            "اَوْلِيَاۤءَ\u00A0\u00A0\u00A0ۗ قَلِيْلًا",
            normalizeArabicWaqafSpacing(raw),
        )
        val compact = "ضُعَفَاۤءُۚ وَلَا"
        assertEquals(
            "ضُعَفَاۤءُ\u00A0\u00A0ۚ وَلَا",
            normalizeArabicWaqafSpacing(compact),
        )
    }

    @Test
    fun collapsesExtraSpacesAroundStandaloneWaqafMarks() {
        val raw = "فَاصْطَادُوْا ۗ وَلَا"
        assertEquals("فَاصْطَادُوْا\u00A0\u00A0\u00A0ۗ وَلَا", normalizeArabicWaqafSpacing(raw))
    }

    @Test
    fun replacesStandaloneCombiningHonorificMarksWithSpacingArabicForms() {
        val raw = "Sayyidna ` Abdullah ibn ` Abbas \u0613 has said that the Prophet \u0610 taught `Isa \u0611 and Imam Malik \u0612."
        val normalized = normalizeTafsirInlineText(raw)

        assertEquals(
            "Sayyidna \u2018Abdullah ibn \u2018Abbas رضي الله عنه has said that the Prophet \uFDFA taught \u2018Isa عليه السلام and Imam Malik رحمه الله.",
            normalized,
        )
        assertFalse(normalized.contains('\u0613'))
        assertFalse(normalized.contains('\u0610'))
        assertFalse(normalized.contains('\u0611'))
        assertFalse(normalized.contains('\u0612'))
        assertFalse(normalized.contains('`'))
    }

    @Test
    fun preservesCombiningHonorificWhenAttachedToArabicLetter() {
        val raw = "علي\u0613"
        assertEquals(raw, normalizeTafsirInlineText(raw, normalizeLatinBackticks = false))
    }

    @Test
    fun detectsFallbackFontNeededForUthmaniAndUrduCodepointsInLpmq() {
        assertTrue(requiresFallbackArabicFont("ٱللَّهُ", usesLpmqPrimary = true))
        assertTrue(requiresFallbackArabicFont("بسمِ اللہ", usesLpmqPrimary = true))
        assertTrue(requiresFallbackArabicFont("جاہلیہ", usesLpmqPrimary = true))
        assertTrue(requiresFallbackArabicFont("نبی کریم", usesLpmqPrimary = true))
        assertFalse(requiresFallbackArabicFont("الْحَمْدُ لِلَّهِ", usesLpmqPrimary = true))
        assertFalse(requiresFallbackArabicFont("\uFDFA", usesLpmqPrimary = true))
        assertTrue(requiresFallbackArabicFont("\uFDFA", usesLpmqPrimary = false))
        assertTrue(requiresFallbackArabicFont("﴿النحل : 98﴾", usesLpmqPrimary = false))
    }

    @Test
    fun classifiesInlineArabicDensityAndIsolatesInlineRuns() {
        val html = """
            <p>Pure English paragraph with no Arabic at all.</p>
            <p>Sayyidna ` Abdullah ibn ` Abbas ؓ has said the Prophet ﷺ taught this.</p>
            <p>This Surah has been prefaced with الْحَمْدُ لِلَّهِ (Al-Hamdulillah).</p>
            <p>kata (اِسْم) adalah tunggal.</p>
        """.trimIndent()

        val blocks = parseTafsirHtmlBlocks(
            rawHtml = html,
            linkColor = Color.Blue,
            arabicFontFamily = FontFamily.Serif,
            fallbackArabicFontFamily = FontFamily.SansSerif,
            usesLpmqInlineArabic = true,
        ).filterIsInstance<TafsirBlock.Paragraph>()

        assertEquals(4, blocks.size)
        assertEquals(TafsirInlineArabicDensity.NONE, blocks[0].arabicDensity)
        assertEquals(TafsirInlineArabicDensity.COMPACT, blocks[1].arabicDensity)
        assertEquals(TafsirInlineArabicDensity.VOWELIZED, blocks[2].arabicDensity)
        assertEquals(TafsirInlineArabicDensity.VOWELIZED, blocks[3].arabicDensity)

        // Adaptive line height leaves pure-Latin paragraphs untouched and expands mixed ones
        assertEquals(1.65f, adaptiveTafsirLineHeightMultiplier(1.65f, blocks[0].arabicDensity), 0.001f)
        assertEquals(1.80f, adaptiveTafsirLineHeightMultiplier(1.65f, blocks[1].arabicDensity), 0.001f)
        assertEquals(2.00f, adaptiveTafsirLineHeightMultiplier(1.65f, blocks[2].arabicDensity), 0.001f)

        // Honorifics normalized + isolated without zero-width combining mark
        assertFalse(blocks[1].text.text.contains('\u0613'))
        assertTrue(blocks[1].text.text.contains("\u2067رضي الله عنه\u2069"))
        assertTrue(blocks[1].text.text.contains("\u2067\uFDFA\u2069"))

        // Parenthesized inline Arabic gets thin-space breathing room around parens
        assertTrue(blocks[3].text.text.contains("(\u2009\u2067اِسْم\u2069\u2009)"))
    }
}
