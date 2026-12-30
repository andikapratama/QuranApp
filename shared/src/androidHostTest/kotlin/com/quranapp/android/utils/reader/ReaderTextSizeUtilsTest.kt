package com.quranapp.android.utils.reader

import org.junit.Assert.assertEquals
import org.junit.Test

class ReaderTextSizeUtilsTest {

    @Test
    fun arabicMaxAllowsUpTo300Percent() {
        assertEquals(300, ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS_ARABIC)
        assertEquals(3.0f, ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MAX, 0.0001f)
        assertEquals(84f, ReaderTextSizeUtils.ARABIC_FONT_MAX_SP, 0.0001f)

        assertEquals(
            3.0f,
            ReaderTextSizeUtils.calculateMultiplier(
                progress = 300,
                min = ReaderTextSizeUtils.TEXT_SIZE_MIN_PROGRESS,
                max = ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS_ARABIC,
            ),
            0.0001f,
        )
        assertEquals(
            3.0f,
            ReaderTextSizeUtils.calculateMultiplier(
                progress = 350,
                min = ReaderTextSizeUtils.TEXT_SIZE_MIN_PROGRESS,
                max = ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS_ARABIC,
            ),
            0.0001f,
        )
    }

    @Test
    fun calculateProgressTextRoundsCleanlyAcrossFullRange() {
        assertEquals(50, ReaderTextSizeUtils.calculateProgressText(0.5f))
        assertEquals(115, ReaderTextSizeUtils.calculateProgressText(1.15f))
        assertEquals(200, ReaderTextSizeUtils.calculateProgressText(2.0f))
        assertEquals(295, ReaderTextSizeUtils.calculateProgressText(2.95f))
        assertEquals(300, ReaderTextSizeUtils.calculateProgressText(3.0f))
    }

    @Test
    fun translationAndTafsirDefaultMaxRemains200Percent() {
        assertEquals(200, ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS)
        assertEquals(2.0f, ReaderTextSizeUtils.calculateMultiplier(300), 0.0001f)
    }
}
