package com.quranapp.android.screens.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReaderIndexQuickJumpTest {

    @Test
    fun parsesColonDotSlashAndSpaceSeparators() {
        assertEquals(2 to 255, parseSurahAyahQuery("2:255"))
        assertEquals(2 to 255, parseSurahAyahQuery(" 2 : 255 "))
        assertEquals(18 to 10, parseSurahAyahQuery("18.10"))
        assertEquals(36 to 1, parseSurahAyahQuery("36 1"))
        assertEquals(1 to 7, parseSurahAyahQuery("1/7"))
        assertEquals(114 to 6, parseSurahAyahQuery("114:6"))
    }

    @Test
    fun parsesArabicIndicAndExtendedArabicDigits() {
        assertEquals(2 to 255, parseSurahAyahQuery("٢:٢٥٥"))
        assertEquals(18 to 1, parseSurahAyahQuery("۱۸:۱"))
    }

    @Test
    fun rejectsOutOfRangeAndNonVerseQueries() {
        assertNull(parseSurahAyahQuery(""))
        assertNull(parseSurahAyahQuery("   "))
        assertNull(parseSurahAyahQuery("2"))
        assertNull(parseSurahAyahQuery("juz 30"))
        assertNull(parseSurahAyahQuery("baqarah"))
        assertNull(parseSurahAyahQuery("0:1"))
        assertNull(parseSurahAyahQuery("115:1"))
        assertNull(parseSurahAyahQuery("2:0"))
    }
}
