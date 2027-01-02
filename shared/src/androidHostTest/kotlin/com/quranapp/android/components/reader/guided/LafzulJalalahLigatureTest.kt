package com.quranapp.android.components.reader.guided

import androidx.compose.ui.graphics.Color
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LafzulJalalahLigatureTest {
    private val easyConfig = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

    private fun renderLayersForLastWord(
        surahNo: Int,
        ayahNo: Int,
        msiText: String,
        config: GuidedReadingConfig = easyConfig,
        isDesktop: Boolean = false,
    ): GuidedWordRenderLayers {
        val lastWord = GuidedReadingEngine.analyzeAyah(surahNo, ayahNo, msiText, config)
            .chunks
            .flatMap { it.words }
            .last()
        return buildGuidedWordRenderLayers(
            word = lastWord,
            baseColor = Color.Black,
            ghunnahColor = Color.Blue,
            qalqalahColor = Color.Cyan,
            madd6WaveColor = Color.Magenta,
            gharibAmberColor = Color.Yellow,
            config = config,
            isDesktop = isDesktop,
        )
    }

    @Test
    fun stopPositionAllahKeepsSpecialWordLigatureEnabled() {
        val samples = listOf(
            Triple(1, 1, "بِسْمِ اللّٰهِ"),
            Triple(2, 194, "وَاتَّقُوا اللّٰهَ"),
            Triple(1, 2, "اَلْحَمْدُ لِلّٰهِ"),
            Triple(3, 180, "وَلِلّٰهِ"),
            Triple(53, 25, "فَلِلّٰهِ"),
        )
        for ((surah, ayah, text) in samples) {
            val layers = renderLayersForLastWord(surah, ayah, text)
            assertFalse(
                "Expected ss09 Allah ligature preserved for stop-position '$text'",
                layers.disableSpecialWordLigatures,
            )
            val overlay = layers.crispOverlay
            assertNotNull("Expected crisp overlay for stop-harakah dimming on '$text'", overlay)
            // Final stop harakah must be stripped in Layer 2 so only the harakah stays dimmed
            assertEquals(
                "Expected crisp overlay to strip only the final vowel on '$text'",
                layers.base.text.dropLast(1),
                overlay!!.text,
            )
        }
    }

    @Test
    fun allahummaWithGhunnahStillSplitsSpecialWordLigature() {
        val config = easyConfig.copy(ghunnahAccentEnabled = true)
        val layers = renderLayersForLastWord(3, 26, "قُلِ اللّٰهُمَّ", config)
        assertTrue(
            "Expected allahumma with blue Ghunnah on mim to disable ss09 cleanly",
            layers.disableSpecialWordLigatures,
        )
    }
}
