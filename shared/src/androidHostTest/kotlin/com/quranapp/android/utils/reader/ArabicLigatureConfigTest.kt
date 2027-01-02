package com.quranapp.android.utils.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicLigatureConfigTest {

    @Test
    fun traditionalConfigEnablesAllSixStylisticSetsOnLpmq() {
        val cfg = ArabicLigatureConfig.TRADITIONAL
        assertEquals(0, cfg.toMask())
        assertFalse(cfg.anyUnstacked)
        assertFalse(cfg.allUnstacked)
        assertEquals(
            "ss05 1, ss06 1, ss07 1, ss08 1, ss09 1, ss10 1",
            cfg.toFontFeatureSettings(QuranScriptUtils.SCRIPT_LPMQ_MSI),
        )
    }

    @Test
    fun singleGroupUnstackFlipsOnlyItsStylisticSet() {
        val cfg = ArabicLigatureConfig.TRADITIONAL
            .withGroup(ArabicLigatureGroup.DOUBLE_MIM, true)
            .withGroup(ArabicLigatureGroup.LETTER_OVER_JIM, true)

        assertTrue(cfg.anyUnstacked)
        assertFalse(cfg.allUnstacked)
        assertEquals(2, cfg.unstackedCount)
        assertEquals(cfg, ArabicLigatureConfig.fromMask(cfg.toMask()))
        assertEquals(
            "ss05 0, ss06 0, ss07 1, ss08 1, ss09 1, ss10 1",
            cfg.toFontFeatureSettings(QuranScriptUtils.SCRIPT_LPMQ_MSI),
        )
    }

    @Test
    fun allUnstackedDisablesAllSixStylisticSets() {
        val cfg = ArabicLigatureConfig.ALL_UNSTACKED
        assertTrue(cfg.allUnstacked)
        assertEquals(6, cfg.unstackedCount)
        assertEquals(0b111111, cfg.toMask())
        assertEquals(
            "ss05 0, ss06 0, ss07 0, ss08 0, ss09 0, ss10 0",
            cfg.toFontFeatureSettings(QuranScriptUtils.SCRIPT_LPMQ_MSI),
        )
    }

    @Test
    fun legacyBooleanMigrationResolvesCleanlyWhenMaskUnset() {
        assertEquals(
            ArabicLigatureConfig.TRADITIONAL,
            ArabicLigatureConfig.resolve(ArabicLigatureConfig.MASK_UNSET, legacyDisableAll = false),
        )
        assertEquals(
            ArabicLigatureConfig.ALL_UNSTACKED,
            ArabicLigatureConfig.resolve(ArabicLigatureConfig.MASK_UNSET, legacyDisableAll = true),
        )
        val partial = ArabicLigatureConfig.TRADITIONAL.withGroup(ArabicLigatureGroup.LAM_ALIF, true)
        assertEquals(
            partial,
            ArabicLigatureConfig.resolve(partial.toMask(), legacyDisableAll = true),
        )
    }

    @Test
    fun beginnerSimpleUnstacksFiveGroupsAndKeepsSpecialWordsMajestic() {
        val cfg = ArabicLigatureConfig.BEGINNER_SIMPLE
        assertTrue(cfg.anyUnstacked)
        assertFalse(cfg.allUnstacked)
        assertEquals(5, cfg.unstackedCount)
        assertFalse(cfg.isUnstacked(ArabicLigatureGroup.SPECIAL_WORDS))
        assertEquals(
            "ss05 0, ss06 0, ss07 0, ss08 0, ss09 1, ss10 0",
            cfg.toFontFeatureSettings(QuranScriptUtils.SCRIPT_LPMQ_MSI),
        )
    }

    @Test
    fun nonLpmqScriptsFallbackCleanly() {
        assertNull(ArabicLigatureConfig.TRADITIONAL.toFontFeatureSettings("uthmani"))
        assertEquals(
            ARABIC_DISABLE_LIGATURES_FEATURES,
            ArabicLigatureConfig.TRADITIONAL
                .withGroup(ArabicLigatureGroup.DOUBLE_MIM, true)
                .toFontFeatureSettings("uthmani"),
        )
    }
}
