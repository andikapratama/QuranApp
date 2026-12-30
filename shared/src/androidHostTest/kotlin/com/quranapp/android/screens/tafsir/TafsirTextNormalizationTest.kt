package com.quranapp.android.screens.tafsir

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TafsirTextNormalizationTest {
    @Test
    fun bindsLeadingWaqafMarksToPrecedingWordWithNonBreakingSpace() {
        val raw = "وَالْعُدْوَانِ ۖوَاتَّقُوا اللّٰهَ ۗاِنَّ اللّٰهَ شَدِيْدُ الْعِقَابِ"
        val normalized = normalizeArabicWaqafSpacing(raw)

        assertEquals(
            "وَالْعُدْوَانِ\u00A0ۖ وَاتَّقُوا اللّٰهَ\u00A0ۗ اِنَّ اللّٰهَ شَدِيْدُ الْعِقَابِ",
            normalized,
        )
        assertFalse(
            "Waqaf mark should never follow a breakable space",
            normalized.contains(" \u06D6") || normalized.contains(" \u06D7"),
        )
    }

    @Test
    fun preservesAlreadyAttachedTrailingWaqafMarks() {
        val raw = "وَالتَّقْوٰىۖ وَلَا تَعْتَدُوْاۘ وَتَعَاوَنُوْا"
        assertEquals(raw, normalizeArabicWaqafSpacing(raw))
    }

    @Test
    fun collapsesExtraSpacesAroundStandaloneWaqafMarks() {
        val raw = "فَاصْطَادُوْا ۗ وَلَا"
        assertEquals("فَاصْطَادُوْا\u00A0ۗ وَلَا", normalizeArabicWaqafSpacing(raw))
    }
}
