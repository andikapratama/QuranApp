package com.quranapp.android.utils.translation

import com.quranapp.android.reader.guided.ChunkTransliterationAligner
import com.quranapp.android.reader.guided.GuidedTransliterationStyle
import com.quranapp.android.utils.reader.TranslUtils
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PrebuiltTransliterationTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun prebuiltDir(folder: String): File = listOf(
        File("src/commonMain/composeResources/files/prebuilt_translations/$folder"),
        File("shared/src/commonMain/composeResources/files/prebuilt_translations/$folder"),
    ).first { it.isDirectory }

    private fun loadAyahMap(dataFile: File): Map<Pair<Int, Int>, String> {
        val root = json.parseToJsonElement(dataFile.readText()).jsonObject
        val suras = root["suras"]!!.jsonArray
        assertEquals(114, suras.size)

        val map = LinkedHashMap<Pair<Int, Int>, String>(6236)
        for (suraEl in suras) {
            val suraObj = suraEl.jsonObject
            val surahNo = suraObj["index"]!!.jsonPrimitive.content.toInt()
            for (ayaEl in suraObj["ayas"]!!.jsonArray) {
                val ayaObj = ayaEl.jsonObject
                val ayahNo = ayaObj["index"]!!.jsonPrimitive.content.toInt()
                val text = ayaObj["translation"]!!.jsonPrimitive.content
                map[surahNo to ayahNo] = text
            }
        }
        assertEquals(6236, map.size)
        return map
    }

    @Test
    fun polishedIndonesianTransliterationIsCompleteAndClean() {
        assertTrue(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION))
        assertTrue(TranslUtils.isTransliteration(TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION))

        val dir = prebuiltDir("id_transliteration_kemenag")
        val manifest = json.parseToJsonElement(File(dir, "manifest.json").readText()).jsonObject
        assertEquals("id", manifest["langCode"]?.jsonPrimitive?.content)
        assertEquals("2", manifest["version"]?.jsonPrimitive?.content)

        val ayahs = loadAyahMap(File(dir, "id_transliteration_kemenag.json"))

        for ((ref, text) in ayahs) {
            val openTags = Regex("<b>").findAll(text).count()
            val closeTags = Regex("</b>").findAll(text).count()
            assertEquals("Unbalanced <b> tags at $ref", openTags, closeTags)
            val stripped = text.replace("<b>", "").replace("</b>", "")
            assertFalse("Corrupted '&' at $ref: $text", '&' in stripped)
            assertFalse("Corrupted ')' at $ref: $text", ')' in stripped)
            assertFalse("Legacy backtick at $ref: $text", '`' in stripped)
            assertFalse("Legacy dot-below ụ at $ref: $text", 'ụ' in stripped)
            assertFalse("Stray double space at $ref: $text", "  " in stripped)
            assertFalse("Stray ASCII uppercase at $ref: $text", stripped.any { it in 'A'..'Z' })
        }

        // Verify key bug fixes & polish
        assertEquals("k<b>ā</b>f hā yā ‘a<b>ī</b>n ṣ<b>ā</b>d", ayahs[19 to 1])
        assertTrue(ayahs[11 to 41]!!.contains("majrēhā"))
        assertEquals("alif l<b>ā</b>m m<b>ī</b>m ṣ<b>ā</b>d", ayahs[7 to 1])
        assertTrue(ayahs[38 to 1]!!.startsWith("ṣ<b>ā</b>d"))
        assertEquals("‘a<b>ī</b>n s<b>ī</b>n q<b>ā</b>f", ayahs[42 to 2])
        assertEquals(
            "ṣirāṭallażīna an‘amta ‘alaihim gairil-magḍūbi ‘alaihim wa laḍ-ḍ<b>ā</b>llīn",
            ayahs[1 to 7],
        )
    }

    @Test
    fun bundledInternationalTransliterationIsCompleteAndIntuitive() {
        assertTrue(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_EN_TRANSLITERATION))
        assertTrue(TranslUtils.isTransliteration(TranslUtils.TRANSL_SLUG_EN_TRANSLITERATION))

        val dir = prebuiltDir("en_transliteration_tajweed")
        val manifest = json.parseToJsonElement(File(dir, "manifest.json").readText()).jsonObject
        assertEquals("en", manifest["langCode"]?.jsonPrimitive?.content)

        val ayahs = loadAyahMap(File(dir, "en_transliteration_tajweed.json"))

        for ((ref, text) in ayahs) {
            val openTags = Regex("<b>").findAll(text).count()
            val closeTags = Regex("</b>").findAll(text).count()
            assertEquals("Unbalanced <b> tags at $ref", openTags, closeTags)
            val stripped = text.replace("<b>", "").replace("</b>", "")
            assertFalse("Indonesian ż leaked at $ref: $text", 'ż' in stripped)
            assertFalse("Indonesian ṡ leaked at $ref: $text", 'ṡ' in stripped)
            assertFalse("Indonesian sy leaked at $ref: $text", "sy" in stripped)
            assertFalse("Indonesian ng leaked at $ref: $text", "ng" in stripped)
            assertFalse("Legacy dot-below ụ leaked at $ref: $text", 'ụ' in stripped)
        }

        assertEquals(
            "ṣirāṭalladhīna an‘amta ‘alayhim ghayril-maghḍūbi ‘alayhim wa laḍ-ḍ<b>ā</b>llīn",
            ayahs[1 to 7],
        )
        assertTrue(ayahs[2 to 4]!!.contains("min qablik"))
        assertTrue(ayahs[6 to 1]!!.contains("thummalladhīna"))
        assertEquals("k<b>ā</b>f hā yā ‘a<b>y</b>n ṣ<b>ā</b>d", ayahs[19 to 1])
        assertEquals("li’īlāfi quraysh", ayahs[106 to 1])
        assertTrue(ayahs[106 to 4]!!.endsWith("min khawf"))
        assertTrue(ayahs[11 to 41]!!.contains("majrēhā"))
    }

    @Test
    fun alignerSkeletonMatchesIndonesianAndInternationalEquivalently() {
        val pairs = listOf(
            "żālikal-kitābu" to "dhālikal-kitābu",
            "ṡummallażīna" to "thummalladhīna",
            "gairil-magḍūbi" to "ghayril-maghḍūbi",
            "riḥlatasy-syit<b>ā</b>’i" to "riḥlatash-shit<b>ā</b>’i",
            "ming qablik" to "min qablik",
            "an‘amta ‘alaihim" to "an'amta 'alaihim",
        )
        for ((idText, enText) in pairs) {
            // Compare consonant skeletons ignoring diphthong y/w extras
            val idSkel = ChunkTransliterationAligner.latinSkeleton(idText).replace("y", "").replace("w", "")
            val enSkel = ChunkTransliterationAligner.latinSkeleton(enText).replace("y", "").replace("w", "")
            assertEquals("Skeleton mismatch for $idText vs $enText", idSkel, enSkel)
        }

        assertEquals(
            TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION,
            GuidedTransliterationStyle.INDONESIAN.translationSlug,
        )
        assertEquals(
            TranslUtils.TRANSL_SLUG_EN_TRANSLITERATION,
            GuidedTransliterationStyle.INTERNATIONAL.translationSlug,
        )
        assertEquals(GuidedTransliterationStyle.INDONESIAN, GuidedTransliterationStyle.fromKey("id"))
        assertEquals(GuidedTransliterationStyle.INTERNATIONAL, GuidedTransliterationStyle.fromKey("en"))
    }
}
