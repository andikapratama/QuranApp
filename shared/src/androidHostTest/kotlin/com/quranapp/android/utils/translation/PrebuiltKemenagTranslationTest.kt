package com.quranapp.android.utils.translation

import com.quranapp.android.platform.isIndonesianDeviceLocaleOrRegion
import com.quranapp.android.utils.reader.TranslUtils
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrebuiltKemenagTranslationTest {

    @Test
    fun detectsIndonesianLanguageRegionSimNetworkAndTimezone() {
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "id"))
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "id-ID"))
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "in-ID"))
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "en-ID"))
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "en-US", countryIso = "ID"))
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "en-US", simCountryIso = "id"))
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "en-US", networkCountryIso = "ID"))
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "en-US", timeZoneId = "Asia/Jakarta"))
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "en-US", timeZoneId = "Asia/Makassar"))
        assertTrue(isIndonesianDeviceLocaleOrRegion(languageTag = "en-US", timeZoneId = "Asia/Jayapura"))

        assertFalse(isIndonesianDeviceLocaleOrRegion(languageTag = "en-US", countryIso = "US", timeZoneId = "America/New_York"))
        assertFalse(isIndonesianDeviceLocaleOrRegion(languageTag = "en-GB", countryIso = "GB", simCountryIso = "gb", timeZoneId = "Europe/London"))
        assertFalse(isIndonesianDeviceLocaleOrRegion(languageTag = "ms-MY", countryIso = "MY", simCountryIso = "my", timeZoneId = "Asia/Kuala_Lumpur"))
    }

    @Test
    fun bundledKemenagIndonesianTranslationHasAll6236Ayahs() {
        assertTrue(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_ID_KEMENAG))

        val baseDir = listOf(
            File("src/commonMain/composeResources/files/prebuilt_translations/id_kemenag"),
            File("shared/src/commonMain/composeResources/files/prebuilt_translations/id_kemenag"),
        ).first { it.isDirectory }

        val manifestFile = File(baseDir, "manifest.json")
        val dataFile = File(baseDir, "id_kemenag.json")
        assertTrue("Missing manifest.json", manifestFile.isFile)
        assertTrue("Missing id_kemenag.json", dataFile.isFile)

        val json = Json { ignoreUnknownKeys = true }
        val manifest = json.parseToJsonElement(manifestFile.readText()).jsonObject
        assertEquals("id", manifest["langCode"]?.jsonPrimitive?.content)
        assertEquals("Kemenag RI", manifest["displayName"]?.jsonPrimitive?.content)

        val root = json.parseToJsonElement(dataFile.readText()).jsonObject
        val suras = root["suras"]!!.jsonArray
        assertEquals(114, suras.size)

        val totalAyahs = suras.sumOf { it.jsonObject["ayas"]!!.jsonArray.size }
        assertEquals(6236, totalAyahs)

        val fatihah1 = suras[0].jsonObject["ayas"]!!.jsonArray[0].jsonObject["translation"]!!.jsonPrimitive.content
        assertTrue(fatihah1.contains("Dengan nama Allah", ignoreCase = true))
    }
}
