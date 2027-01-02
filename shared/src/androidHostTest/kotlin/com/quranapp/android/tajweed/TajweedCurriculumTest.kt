package com.quranapp.android.tajweed

import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.MsiAyah
import com.quranapp.android.reader.guided.MsiQuranRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class TajweedCurriculumTest {

    private val msiBySurah: Map<Int, List<MsiAyah>> by lazy {
        val candidates = listOf(
            File("src/commonMain/composeResources/files/msi/quran_msi.tsv"),
            File("shared/src/commonMain/composeResources/files/msi/quran_msi.tsv"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate quran_msi.tsv from ${File(".").absolutePath}")
        MsiQuranRepository.parseTsv(file.readText())
    }

    private fun ayahText(surah: Int, ayah: Int): String =
        msiBySurah[surah]?.firstOrNull { it.ayahNo == ayah }?.text
            ?: error("Missing ayah $surah:$ayah")

    @Test
    fun curriculumCoversAllCategoriesWithUniqueIds() {
        val ids = TajweedCurriculum.lessons.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(TajweedCurriculum.lessons.size >= 20)

        for (category in TajweedCategory.entries) {
            val catLessons = TajweedCurriculum.lessonsForCategory(category)
            assertTrue("Category ${category.id} must have at least 2 lessons", catLessons.size >= 2)
        }
    }

    @Test
    fun allCurriculumExamplesResolveInMsiDatasetWithValidWordRanges() {
        val easyConfig = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        for (lesson in TajweedCurriculum.lessons) {
            assertTrue("Lesson ${lesson.id} must have examples", lesson.examples.isNotEmpty())
            for (example in lesson.examples) {
                val text = ayahText(example.surahNo, example.ayahNo)
                val analyzed = GuidedReadingEngine.analyzeAyah(
                    surahNo = example.surahNo,
                    ayahNo = example.ayahNo,
                    msiText = text,
                    config = easyConfig,
                )
                val allWords = analyzed.chunks.flatMap { it.words }
                assertTrue(
                    "Analyzed words empty for ${lesson.id} (${example.surahNo}:${example.ayahNo})",
                    allWords.isNotEmpty(),
                )
                example.wordRange?.let { range ->
                    assertTrue(
                        "Invalid wordRange $range for ${lesson.id} (${example.surahNo}:${example.ayahNo}), wordCount=${allWords.size}",
                        range.first >= 0 && range.last < allWords.size,
                    )
                }
            }
        }
    }

    @Test
    fun lessonForChunkMapsKeyTajweedRulesCorrectly() {
        val easyConfig = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 111:1 has Idgham Bighunnah (لَهَبٍ وَّتَبَّ)
        val lahab1 = GuidedReadingEngine.analyzeAyah(111, 1, ayahText(111, 1), easyConfig)
        val idghamChunk = lahab1.chunks.firstOrNull { c ->
            TajweedCurriculum.lessonForChunk(c)?.id == "idgham_bighunnah"
        }
        assertNotNull("Expected idgham_bighunnah chunk in 111:1", idghamChunk)

        // 104:4 has Iqlab (لَيُنْۢبَذَنَّ)
        val humazah4 = GuidedReadingEngine.analyzeAyah(104, 4, ayahText(104, 4), easyConfig)
        val iqlabChunk = humazah4.chunks.firstOrNull { c ->
            TajweedCurriculum.lessonForChunk(c)?.id == "iqlab"
        }
        assertNotNull("Expected iqlab chunk in 104:4", iqlabChunk)

        // 75:27 has Saktah
        val qiyamah27 = GuidedReadingEngine.analyzeAyah(75, 27, ayahText(75, 27), easyConfig)
        val saktahChunk = qiyamah27.chunks.firstOrNull { c ->
            TajweedCurriculum.lessonForChunk(c)?.id == "saktah"
        }
        assertNotNull("Expected saktah chunk in 75:27", saktahChunk)

        // 1:7 ends with Mad Lazim (الضَّاۤلِّيْنَ)
        val fatihah7 = GuidedReadingEngine.analyzeAyah(1, 7, ayahText(1, 7), easyConfig)
        val madLazimChunk = fatihah7.chunks.firstOrNull { c ->
            TajweedCurriculum.lessonForChunk(c)?.id == "mad_lazim"
        }
        assertNotNull("Expected mad_lazim chunk in 1:7", madLazimChunk)

        // 1:2 لِلّٰهِ maps to Lam Lafdzul Jalalah when no higher-priority rule applies
        val fatihah2 = GuidedReadingEngine.analyzeAyah(1, 2, ayahText(1, 2), easyConfig)
        val jalalahChunk = fatihah2.chunks.firstOrNull { c ->
            TajweedCurriculum.lessonForChunk(c)?.id == "lam_lafdzul_jalalah"
        }
        assertNotNull("Expected lam_lafdzul_jalalah chunk in 1:2", jalalahChunk)
    }

    @Test
    fun tafkhimTarqiqCategoryHasCompleteEnAndIdLessons() {
        val lessons = TajweedCurriculum.lessonsForCategory(TajweedCategory.TAFKHIM_TARQIQ)
        assertEquals(
            listOf("tafkhim_tarqiq_dasar", "lam_lafdzul_jalalah", "hukum_ra"),
            lessons.map { it.id },
        )
        for (lesson in lessons) {
            val en = lesson.localized(isIndonesian = false)
            val id = lesson.localized(isIndonesian = true)
            assertTrue("Expected distinct EN summary for ${lesson.id}", en.shortSummary != id.shortSummary)
            assertEquals(id.examples.size, en.examples.size)
            for (i in id.examples.indices) {
                assertTrue(
                    "Expected distinct EN explanation for ${lesson.id} example $i",
                    en.examples[i].explanation != id.examples[i].explanation,
                )
            }
        }
    }

    @Test
    fun quizGeneratorProducesValidFourOptionQuestions() {
        val randomQuiz = TajweedCurriculum.buildQuizQuestions(category = null, count = 8, random = Random(42))
        assertEquals(8, randomQuiz.size)
        for (q in randomQuiz) {
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.map { it.id }.toSet().size)
            assertTrue(q.options.any { it.id == q.correctLesson.id })
        }

        for (category in TajweedCategory.entries) {
            val catQuiz = TajweedCurriculum.buildQuizQuestions(category = category, count = 5, random = Random(7))
            assertFalse("Category quiz for ${category.id} should not be empty", catQuiz.isEmpty())
            for (q in catQuiz) {
                assertEquals(category, q.correctLesson.category)
                assertEquals(4, q.options.size)
                assertTrue(q.options.any { it.id == q.correctLesson.id })
            }
        }
    }
}
