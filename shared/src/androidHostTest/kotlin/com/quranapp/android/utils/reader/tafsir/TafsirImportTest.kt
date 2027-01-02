package com.quranapp.android.utils.reader.tafsir

import com.quranapp.android.api.models.tafsir.AvailableTafsirsModel
import com.quranapp.android.api.models.tafsir.TafsirInfoModel
import com.quranapp.android.utils.importing.ImportException
import com.quranapp.android.utils.importing.ImportFailure
import com.quranapp.android.utils.tafsir.TafsirManager
import com.quranapp.android.utils.tafsir.parseTafsirImport
import com.quranapp.android.utils.translation.translationSlug
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TafsirImportTest {
    @Test
    fun slugUsesLanguageAndBook() {
        assertEquals("en_custom-ibn-kathir", translationSlug("en", "Ibn Kathir"))
        assertNull(translationSlug("not-a-language", "Ibn Kathir"))
    }

    @Test
    fun invalidJsonIsRejected() {
        val error = failureOf { parseTafsirImport("{", "en_custom-test", ::acceptAll) }
        assertEquals(ImportFailure.INVALID, error.failure)
    }

    @Test
    fun verseOutsideRangeIsRejected() {
        val json = """{"tafsirs":[{"verse_key":"1:999","verses":["1:999"],"text":"Note"}]}"""
        val error = failureOf {
            parseTafsirImport(json, "en_custom-test") { _, verseNo -> verseNo <= 7 }
        }
        assertEquals(ImportFailure.INVALID, error.failure)
        assertTrue(error.message.orEmpty().contains("1:999"))
    }

    @Test
    fun overlappingRangeIsRejected() {
        val json = """
            {"tafsirs":[
                {"verse_key":"2:1","verses":["2:1","2:2"],"text":"First"},
                {"verse_key":"2:2","verses":["2:2","2:3"],"text":"Second"}
            ]}
        """.trimIndent()
        val error = failureOf { parseTafsirImport(json, "en_custom-test", ::acceptAll) }
        assertEquals(ImportFailure.INVALID, error.failure)
        assertTrue(error.message.orEmpty().contains("overlap"))
    }

    @Test
    fun validBlockUsesGeneratedKey() {
        val json = """
            {"version":"9","surahs":[2],"tafsirs":[{
                "key":"ignored",
                "verse_key":"2:1",
                "verses":["2:1","2:2"],
                "text":"<p>Note</p>"
            }]}
        """.trimIndent()
        val block = runBlocking {
            parseTafsirImport(json, "en_custom-ibn-kathir", ::acceptAll).single()
        }
        assertEquals("en_custom-ibn-kathir", block.key)
        assertEquals("2:1", block.verseKey)
        assertEquals(listOf("2:1", "2:2"), block.verses)
        assertEquals("<p>Note</p>", block.text)
    }

    @Test
    fun hostedQulTafsirsMergeWithoutDuplicatingUpstreamKeys() {
        val upstream = AvailableTafsirsModel(
            version = "1",
            tafsirs = mapOf(
                "id" to listOf(
                    TafsirInfoModel("id_tafsir-as-saadi", "Tafsir As-Sa'di", "As-Sa'di", "id", "Indonesia"),
                ),
                "en" to listOf(
                    TafsirInfoModel("en_tafsir-ibn-kathir", "Tafsir Ibn Kathir", "Ibn Kathir", "en", "English"),
                ),
            )
        )
        val merged = TafsirManager.mergeHostedTafsirs(upstream, savedTafsirKey = "id_al-mukhtasar")
        val idKeys = merged.tafsirs["id"].orEmpty().map { it.key }
        val enKeys = merged.tafsirs["en"].orEmpty().map { it.key }

        assertEquals(listOf("id_tafsir-as-saadi", "id_al-mukhtasar"), idKeys)
        assertEquals(
            listOf("en_tafsir-ibn-kathir", "en_al-mukhtasar", "en_tazkirul-quran"),
            enKeys,
        )
        assertTrue(merged.tafsirs["id"]!!.first { it.key == "id_al-mukhtasar" }.isChecked)
        assertTrue(
            TafsirManager.HOSTED_TAFSIRS.all {
                it.downloadUrl?.startsWith("https://github.com/andikapratama/QuranApp/releases/download/tafsirs-v1/") == true
            }
        )
    }

    private fun failureOf(block: suspend () -> Unit): ImportException = runBlocking {
        try {
            block()
        } catch (error: ImportException) {
            return@runBlocking error
        }
        throw AssertionError("Expected import failure")
    }

    private fun acceptAll(@Suppress("UNUSED_PARAMETER") chapterNo: Int, verseNo: Int) = verseNo >= 1
}
