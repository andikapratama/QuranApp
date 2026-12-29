package com.quranapp.android.reader.guided

import androidx.compose.ui.geometry.Offset
import com.quranapp.android.api.models.mediaplayer.VerseSegment
import com.quranapp.android.api.models.mediaplayer.VerseTiming
import com.quranapp.android.components.reader.guided.computeHoldBeatAnchor
import com.quranapp.android.components.reader.guided.computeParabolicHopOffset
import com.quranapp.android.components.reader.guided.estimateClusterTopEm
import com.quranapp.android.components.reader.guided.smoothStep01
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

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

    @Test
    fun parabolicHopIsContinuousForSameLineAndLineWrapTransitions() {
        val from = Offset(120f, 200f)
        val sameLineTo = Offset(40f, 198f)
        val wrapTo = Offset(620f, 340f)

        // Same-line hop: exact endpoints and no sudden mid-hop jump
        assertEquals(from, computeParabolicHopOffset(from, sameLineTo, 0f, true, 12f, 8f, 20f))
        assertEquals(sameLineTo, computeParabolicHopOffset(from, sameLineTo, 1f, true, 12f, 8f, 20f))
        var prev = from
        for (i in 1..40) {
            val pos = computeParabolicHopOffset(from, sameLineTo, i / 40f, true, 12f, 8f, 20f)
            val dist = hypot(pos.x - prev.x, pos.y - prev.y)
            assertTrue("Expected smooth same-line hop step, got jump=$dist at i=$i", dist < 6f)
            prev = pos
        }

        // Line-wrap hop: exact endpoints and smooth arc with zero piecewise vertical drop
        assertEquals(from, computeParabolicHopOffset(from, wrapTo, 0f, false, 12f, 8f, 20f))
        assertEquals(wrapTo, computeParabolicHopOffset(from, wrapTo, 1f, false, 12f, 8f, 20f))
        assertEquals(0f, smoothStep01(0f), 0.0001f)
        assertEquals(1f, smoothStep01(1f), 0.0001f)
        prev = from
        for (i in 1..40) {
            val pos = computeParabolicHopOffset(from, wrapTo, i / 40f, false, 12f, 8f, 20f)
            val dist = hypot(pos.x - prev.x, pos.y - prev.y)
            assertTrue("Expected smooth line-wrap arc without snap, got jump=$dist at i=$i", dist < 25f)
            prev = pos
        }
    }

    @Test
    fun holdBeatAnchorsProgressFromStartToEndWithoutSnapping() {
        val start = Offset(300f, 150f)
        val end = Offset(240f, 150f)
        assertEquals(start, computeHoldBeatAnchor(start, end, beatIdx = 0, bounces = 4))
        assertEquals(Offset(280f, 150f), computeHoldBeatAnchor(start, end, beatIdx = 1, bounces = 4))
        assertEquals(Offset(260f, 150f), computeHoldBeatAnchor(start, end, beatIdx = 2, bounces = 4))
        assertEquals(end, computeHoldBeatAnchor(start, end, beatIdx = 3, bounces = 4))
    }

    @Test
    fun clusterTopEmClearsTopDotsFathahStackedPrefixesAndIqlabMim() {
        // Top-dotted letters with kasrah/bare must clear their upper dots (LPMQ real tops ~0.65-0.75em)
        assertTrue("فِيْهِ فِ must clear dot (>=0.72em)", estimateClusterTopEm("فِيْهِ", 0) >= 0.72f)
        assertTrue("الَّذِيْنَ ذِ must clear dot (>=0.73em)", estimateClusterTopEm("الَّذِيْنَ", 5) >= 0.73f)
        // Top-dotted letters with fathah/dammah must clear both dots and harakah (LPMQ real tops ~0.90-1.12em)
        assertTrue("نَ must clear dot + fathah (>=0.92em)", estimateClusterTopEm("نَ", 0) >= 0.92f)
        assertTrue("فَ must clear dot + fathah (>=0.93em)", estimateClusterTopEm("فَ", 0) >= 0.93f)
        assertTrue("قُلُوْبِهِمْ قُ must clear 2 dots + dammah (>=1.08em)", estimateClusterTopEm("قُلُوْبِهِمْ", 0) >= 1.08f)
        // Naskh vertically stacked prefixes (تَجْ, يَخْ, نِحْ, بِسْمِ, وَمِمَّا) must lift above stacked glyphs
        assertTrue("تَجْعَلُوْا تَ must clear stacked fathah (>=1.12em)", estimateClusterTopEm("تَجْعَلُوْا", 0) >= 1.12f)
        assertTrue("يَخْدَعُوْنَ يَ must clear stacked fathah (>=1.00em)", estimateClusterTopEm("يَخْدَعُوْنَ", 0) >= 1.00f)
        assertTrue("بِسْمِ بِ must clear tall toothed ba (>=0.53em)", estimateClusterTopEm("بِسْمِ", 0) >= 0.53f)
        assertTrue("وَمِمَّا مِ must clear stacked mim (>=0.84em)", estimateClusterTopEm("وَمِمَّا", 2) >= 0.84f)
        // Iqlab small high mim (`ۢ`) must clear high mim mark (>=1.29em)
        assertTrue("تُنْۢبِتُ نْۢ must clear high mim (>=1.29em)", estimateClusterTopEm("تُنْۢبِتُ", 2) >= 1.29f)
    }

    @Test
    fun audioSyncedBeatMapsQariWordTimingsProportionallyAndNormalizesClipPositions() {
        val ayah = GuidedReadingEngine.analyzeAyah(
            surahNo = 1,
            ayahNo = 1,
            msiText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
            config = easyConfig,
        )
        val timeline = GuidedBeatPacer.buildTimelineForAyahs(listOf(ayah))
        val chunksById = ayah.chunks.associateBy { it.id }
        val ranges = timeline.buildWordBeatRanges(chunksById)
        assertEquals(4, ranges.size)

        // Synthetic Abdul Basit timing for 1:1 (4 words, 0-based indices 0..3)
        val timing = VerseTiming(
            verseNo = 1,
            startMs = 5_000L,
            endMs = 11_000L,
            segments = listOf(
                listOf(0, 5_000, 6_000),  // بِسْمِ
                listOf(1, 6_000, 7_200),  // اللّٰهِ
                listOf(2, 7_400, 8_600),  // الرَّحْمٰنِ
                listOf(3, 8_600, 10_600), // الرَّحِيْمِ (2s long including 4-beat Madd)
            ),
        )

        // Halfway through word 3 (الرَّحِيْمِ: 8600..10600 -> 9600ms) maps to midpoint of word 3's beat range
        val w3Range = requireNotNull(ranges[Triple(1, 1, 3)])
        val midBeat = computeAudioSyncedBeat(
            chapterPositionMs = 9_600L,
            verseTiming = timing,
            surahNo = 1,
            ayahNo = 1,
            totalMsiWords = 4,
            wordBeatRanges = ranges,
        )
        assertNotNull(midBeat)
        assertEquals((w3Range.first + w3Range.second) * 0.5f, midBeat!!, 0.02f)

        // Inter-word breath gap (7300ms between word 1 and word 2) holds cleanly at end of word 1
        val w1Range = requireNotNull(ranges[Triple(1, 1, 1)])
        val gapBeat = computeAudioSyncedBeat(
            chapterPositionMs = 7_300L,
            verseTiming = timing,
            surahNo = 1,
            ayahNo = 1,
            totalMsiWords = 4,
            wordBeatRanges = ranges,
        )
        assertEquals(w1Range.second, gapBeat!!, 0.01f)

        // Normalize Android verse-clipped position (playerDurationMs == 6000ms) vs Desktop full-chapter (playerDurationMs == 45000ms)
        assertEquals(6_500L, normalizeChapterPositionMs(rawPositionMs = 1_500L, playerDurationMs = 6_000L, verseTiming = timing))
        assertEquals(6_500L, normalizeChapterPositionMs(rawPositionMs = 6_500L, playerDurationMs = 45_000L, verseTiming = timing))
    }
}
