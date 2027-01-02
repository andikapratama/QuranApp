package com.quranapp.android

import com.quranapp.android.utils.reader.QuranScripts
import com.quranapp.android.utils.reader.TranslUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CleanupInvariantsTest {

    @Test
    fun legacyKfqpcV1AndV4CoerceToV2WhileOtherScriptsStaySupported() {
        assertFalse(QuranScripts.KFQPC_V1 in QuranScripts.supported)
        assertFalse(QuranScripts.KFQPC_V4 in QuranScripts.supported)
        assertEquals(QuranScripts.KFQPC_V2, QuranScripts.coerce(QuranScripts.KFQPC_V1))
        assertEquals(QuranScripts.KFQPC_V2, QuranScripts.coerce(QuranScripts.KFQPC_V4))
        assertTrue(QuranScripts.LPMQ_MSI in QuranScripts.supported)
        assertTrue(QuranScripts.UTHMANI in QuranScripts.supported)
        assertTrue(QuranScripts.KFQPC_V2 in QuranScripts.supported)
        assertTrue(QuranScripts.DK_INDOPAK in QuranScripts.supported)
    }

    @Test
    fun corePrebuiltTranslationsRemainBundledAndUrduIsOptional() {
        assertTrue(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_EN_SAHIH_INTERNATIONAL))
        assertTrue(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_EN_THE_CLEAR_QURAN))
        assertTrue(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_ID_KEMENAG))
        assertTrue(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION))
        assertTrue(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_EN_TRANSLITERATION))
        assertFalse(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_UR_JUNAGARHI))
    }

    @Test
    fun removedAssetsStayOutOfSharedComposeResources() {
        val filesRoot = listOf(
            File("src/commonMain/composeResources/files"),
            File("shared/src/commonMain/composeResources/files"),
        ).first { it.isDirectory }

        assertFalse(File(filesRoot, "db/page_info.db").exists())
        assertFalse(File(filesRoot, "quranapp-exported-data-v1.json").exists())
        assertFalse(File(filesRoot, "prebuilt_translations/ur_junagarhi").exists())
        assertFalse(File(filesRoot, "tafsir/tafsir_page.html").exists())
        assertTrue(File(filesRoot, "db/quranapp.db").isFile)
        assertTrue(File(filesRoot, "atlas/uthmani/6x.zip").isFile)
    }
}
