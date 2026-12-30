package com.quranapp.android.reader.guided

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidedBeatPacerOnboardingTest {
    @Test
    fun naziat79_34_showcasesAllDiversePacerBeatsWithSingleEndStop() {
        val msiText = "فَاِذَا جَاۤءَتِ الطَّاۤمَّةُ الْكُبْرٰىۖ"
        val config = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        val analyzed = GuidedReadingEngine.analyzeAyah(79, 34, msiText, config)
        val timeline = GuidedBeatPacer.buildTimelineForChunks(analyzed.chunks, isSingleChunkLoop = false)

        val kinds = timeline.steps.map { it.kind }.toSet()
        assertTrue("Expected normal syllable beats", PacerBeatKind.SYLLABLE in kinds)
        assertTrue("Expected 2-beat Madd", PacerBeatKind.MADD_2 in kinds)
        assertTrue("Expected 4-beat Madd", PacerBeatKind.MADD_4 in kinds)
        assertTrue("Expected 6-beat Madd", PacerBeatKind.MADD_6 in kinds)
        assertTrue("Expected 2-beat Ghunnah", PacerBeatKind.GHUNNAH in kinds)
        assertTrue("Expected Qalqalah bounce", PacerBeatKind.QALQALAH in kinds)
        assertTrue("Expected verse-end stop pause", PacerBeatKind.STOP_PAUSE in kinds)

        // Ensure no artificial mid-verse pause between chunks
        val stopSteps = timeline.steps.filter { it.kind == PacerBeatKind.STOP_PAUSE }
        assertEquals(1, stopSteps.size)
        assertEquals(timeline.steps.last(), stopSteps.single())
    }
}
