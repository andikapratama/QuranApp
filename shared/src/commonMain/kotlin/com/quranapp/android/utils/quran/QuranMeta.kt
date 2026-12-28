package com.quranapp.android.utils.quran

object QuranMeta {
    val chapterRange get() = 1..114
    val juzRange get() = 1..30
    val hizbRange get() = 1..60

    const val TOTAL_AYAHS = 6236

    /** Standard Hafs/Kufi ayah counts for Surahs 1..114 (sum = 6236). */
    val chapterVerseCounts = intArrayOf(
        7, 286, 200, 176, 120, 165, 206, 75, 129, 109,
        123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
        112, 78, 118, 64, 77, 227, 93, 88, 69, 60,
        34, 30, 73, 54, 45, 83, 182, 88, 75, 85,
        54, 53, 89, 59, 37, 35, 38, 29, 18, 45,
        60, 49, 62, 55, 78, 96, 29, 22, 24, 13,
        14, 11, 11, 18, 12, 12, 30, 52, 52, 44,
        28, 28, 20, 56, 40, 31, 50, 40, 46, 42,
        29, 19, 36, 25, 22, 17, 19, 26, 30, 20,
        15, 21, 11, 8, 8, 19, 5, 8, 8, 11,
        11, 8, 3, 9, 5, 4, 7, 3, 6, 3,
        5, 4, 5, 6,
    )

    private val cumulativeBeforeChapter: IntArray = IntArray(114).also { acc ->
        var running = 0
        for (i in 0 until 114) {
            acc[i] = running
            running += chapterVerseCounts[i]
        }
    }

    fun isChapterValid(chapterNo: Int?) = chapterNo in chapterRange
    fun isJuzValid(juzNo: Int?) = juzNo in juzRange
    fun isHizbValid(hizbNo: Int?) = hizbNo in hizbRange

    fun getChapterVerseCount(chapterNo: Int): Int =
        if (chapterNo in 1..114) chapterVerseCounts[chapterNo - 1] else 0

    /** Returns 1-based global ayah position (1..6236) for Khatam progress display. */
    fun getGlobalAyahIndex(chapterNo: Int, verseNo: Int): Int {
        if (chapterNo !in 1..114) return 0
        val clampedVerse = verseNo.coerceIn(1, chapterVerseCounts[chapterNo - 1])
        return cumulativeBeforeChapter[chapterNo - 1] + clampedVerse
    }

    /** Returns progress fraction in 0f..1f through the entire Quran. */
    fun getQuranProgressFraction(chapterNo: Int, verseNo: Int): Float {
        val idx = getGlobalAyahIndex(chapterNo, verseNo)
        if (idx <= 0) return 0f
        return (idx.toFloat() / TOTAL_AYAHS.toFloat()).coerceIn(0f, 1f)
    }

    fun getAyahId(chapterNo: Int, verseNo: Int): Int {
        return chapterNo * 1000 + verseNo
    }

    fun getVerseNoFromAyahId(ayahId: Int): Pair<Int, Int> {
        val chapterNo = ayahId / 1000
        val ayahNo = ayahId % 1000

        return Pair(chapterNo, ayahNo)
    }
}
