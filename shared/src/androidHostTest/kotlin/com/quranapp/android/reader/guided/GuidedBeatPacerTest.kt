package com.quranapp.android.reader.guided

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidedBeatPacerTest {
    private val easyConfig = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

    @Test
    fun basmalahProducesExpectedProportionalBeats() {
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 1,
            ayahNo = 1,
            msiText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
            config = easyConfig,
        )
        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))

        assertTrue(timeline.steps.isNotEmpty())
        assertEquals(PacerBeatKind.STOP_PAUSE, timeline.steps.last().kind)

        // Should have MADD_2 for اللّٰهِ (لّٰ) and الرَّحْمٰنِ (مٰ), and MADD_4 for الرَّحِيْمِ (حِيْ at stop)
        val madd2Steps = timeline.steps.filter { it.kind == PacerBeatKind.MADD_2 }
        val madd4Steps = timeline.steps.filter { it.kind == PacerBeatKind.MADD_4 }
        assertEquals(2, madd2Steps.size)
        assertEquals(1, madd4Steps.size)
        assertEquals(4f, madd4Steps.first().beats, 0.01f)
        assertEquals(4, madd4Steps.first().bounceCount)
    }

    @Test
    fun fatihahAyah7HasMadLazim6AndMadArid4() {
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 1,
            ayahNo = 7,
            msiText = "صِرَاطَ الَّذِيْنَ اَنْعَمْتَ عَلَيْهِمْ ەۙ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّاۤلِّيْنَ ࣖ",
            config = easyConfig,
        )
        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))

        val madd6 = timeline.steps.filter { it.kind == PacerBeatKind.MADD_6 }
        assertEquals("Expected 1 Mad Lazim 6-beat step on الضَّاۤلِّيْنَ", 1, madd6.size)
        assertEquals(6f, madd6.first().beats, 0.01f)
        assertEquals(6, madd6.first().bounceCount)

        val madd4 = timeline.steps.filter { it.kind == PacerBeatKind.MADD_4 }
        assertTrue("Expected Mad 'Aridh 4-beat step at verse end", madd4.isNotEmpty())
        assertEquals(4, madd4.last().bounceCount)
    }

    @Test
    fun alifLamMimMuqattaahHasExactSixTwoSixTiming() {
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 2,
            ayahNo = 1,
            msiText = "الۤمّۤ ۚ",
            config = easyConfig,
        )
        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))
        val nonPause = timeline.steps.filter { it.kind != PacerBeatKind.STOP_PAUSE }

        assertEquals(
            listOf(
                PacerBeatKind.SYLLABLE, // ا (Alif)
                PacerBeatKind.MADD_6,   // لۤ (6)
                PacerBeatKind.GHUNNAH,  // مّ idgham mimi (2)
                PacerBeatKind.MADD_6,   // مۤ (6)
            ),
            nonPause.map { it.kind },
        )
        assertEquals(listOf(1.5f, 6f, 2f, 6f), nonPause.map { it.beats })
    }

    @Test
    fun kafHaYaAinSadMuqattaahHasExactTiming() {
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 19,
            ayahNo = 1,
            msiText = "كۤهٰيٰعۤصۤ ۚ",
            config = easyConfig,
        )
        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))
        val nonPause = timeline.steps.filter { it.kind != PacerBeatKind.STOP_PAUSE }

        assertEquals(
            listOf(
                PacerBeatKind.MADD_6,   // كۤ (6)
                PacerBeatKind.MADD_2,   // هٰ (2)
                PacerBeatKind.MADD_2,   // يٰ (2)
                PacerBeatKind.MADD_6,   // عۤ (6)
                PacerBeatKind.GHUNNAH,  // ikhfa ع->ص (2)
                PacerBeatKind.MADD_6,   // صۤ (6)
            ),
            nonPause.map { it.kind },
        )
    }

    @Test
    fun ashShuraAyah2AinSinQafIsRecognizedAsSixBeatMadLazim() {
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 42,
            ayahNo = 2,
            msiText = "عۤسۤقۤ  ۗ",
            config = easyConfig,
        )
        val word = ayah.chunks.first().words.first()
        assertTrue(
            "Expected 6-beat Mad Lazim badges on 42:2 عۤسۤقۤ",
            word.maddBadges.isNotEmpty() && word.maddBadges.all { it.label == "6" },
        )

        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))
        val nonPause = timeline.steps.filter { it.kind != PacerBeatKind.STOP_PAUSE }
        assertEquals(
            listOf(
                PacerBeatKind.MADD_6,
                PacerBeatKind.GHUNNAH,
                PacerBeatKind.MADD_6,
                PacerBeatKind.GHUNNAH,
                PacerBeatKind.MADD_6,
            ),
            nonPause.map { it.kind },
        )
    }

    @Test
    fun ghunnahFollowedByMaddJaizPreservesBothSteps() {
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 108,
            ayahNo = 1,
            msiText = "اِنَّآ اَعْطَيْنٰكَ الْكَوْثَرَۗ",
            config = easyConfig,
        )
        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))
        val firstWordSteps = timeline.steps.filter { it.wordIndexInChunk == 0 }

        assertEquals(
            listOf(
                PacerBeatKind.SYLLABLE, // اِ (1)
                PacerBeatKind.GHUNNAH,  // نَّ (2)
                PacerBeatKind.MADD_4,   // آ (4)
            ),
            firstWordSteps.map { it.kind },
        )
    }

    @Test
    fun stoppedQalqalahKubraEmitsQalqalahBounce() {
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 112,
            ayahNo = 1,
            msiText = "قُلْ هُوَ اللّٰهُ اَحَدٌۚ",
            config = easyConfig,
        )
        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))
        val qalqalahSteps = timeline.steps.filter { it.kind == PacerBeatKind.QALQALAH }
        assertTrue("Expected Qalqalah Kubra bounce on اَحَدٌ", qalqalahSteps.isNotEmpty())
    }

    @Test
    fun timelineNavigationAndBinarySearchAreConsistent() {
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 2,
            ayahNo = 2,
            msiText = "ذٰلِكَ الْكِتٰبُ لَا رَيْبَ ۛ فِيْهِ ۛ هُدًى لِّلْمُتَّقِيْنَۙ",
            config = easyConfig,
        )
        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))
        assertTrue(timeline.chunkOrder.size >= 2)

        val firstChunk = timeline.chunkOrder.first()
        val secondChunk = timeline.chunkOrder[1]
        val nextStart = timeline.nextChunkStartBeat(firstChunk)
        assertNotNull(nextStart)
        assertEquals(timeline.chunkStartBeats[secondChunk], nextStart)

        val stepAtNext = timeline.stepAtBeat(nextStart!! + 0.05f)
        assertEquals(secondChunk, stepAtNext?.chunkId)

        // Prev chunk near start of secondChunk jumps back to firstChunk
        val prevFromStart = timeline.prevChunkStartBeat(secondChunk, nextStart + 0.2f)
        assertEquals(timeline.chunkStartBeats[firstChunk], prevFromStart)

        // Prev chunk mid-way through secondChunk restarts secondChunk
        val prevMidChunk = timeline.prevChunkStartBeat(secondChunk, nextStart + 2.0f)
        assertEquals(nextStart, prevMidChunk)
    }

    @Test
    fun standardModeFallbackStillGeneratesValidTimeline() {
        val standardConfig = GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD)
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 1,
            ayahNo = 1,
            msiText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
            config = standardConfig,
        )
        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))
        assertTrue(timeline.steps.isNotEmpty())
        assertTrue(timeline.totalBeats > 5f)
    }
}
