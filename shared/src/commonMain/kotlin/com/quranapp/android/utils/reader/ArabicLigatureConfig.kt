package com.quranapp.android.utils.reader

/**
 * The 6 beginner-visible stacked/contextual ligature groups in LPMQ Isep Misbah,
 * each exposed as an independent OpenType Stylistic Set (`ss05`..`ss10`) by
 * `scripts/patch_lpmq_ligature_sets.py`.
 */
enum class ArabicLigatureGroup(
    val bit: Int,
    val openTypeTag: String,
    val previewArabic: String,
) {
    DOUBLE_MIM(
        bit = 1 shl 0,
        openTypeTag = "ss05",
        previewArabic = "وَمِمَّا   مِمَّنْ",
    ),
    LETTER_OVER_JIM(
        bit = 1 shl 1,
        openTypeTag = "ss06",
        previewArabic = "الْحَمْدُ   تَجْرِيْ   مُحَمَّدٌ",
    ),
    JIM_BEFORE_MIM(
        bit = 1 shl 2,
        openTypeTag = "ss07",
        previewArabic = "الرَّحْمٰنِ   جَمِيْعًا",
    ),
    TUCKED_FINAL_YA(
        bit = 1 shl 3,
        openTypeTag = "ss08",
        previewArabic = "رَبِّيْ   قَلْبِيْ   عَلٰى",
    ),
    SPECIAL_WORDS(
        bit = 1 shl 4,
        openTypeTag = "ss09",
        previewArabic = "لِلّٰهِ   اَللّٰهُمَّ   فَكُلَا",
    ),
    LAM_ALIF(
        bit = 1 shl 5,
        openTypeTag = "ss10",
        previewArabic = "لَا   اِلَّا   كَلَّا",
    ),
}

/**
 * Per-group toggle state for unstacking Arabic ligatures.
 *
 * `false` = traditional stacked ligature (default mushaf look).
 * `true`  = simple/unstacked linear letters for easier beginner reading.
 */
data class ArabicLigatureConfig(
    val unstackDoubleMim: Boolean = false,
    val unstackLetterOverJim: Boolean = false,
    val unstackJimBeforeMim: Boolean = false,
    val unstackTuckedFinalYa: Boolean = false,
    val unstackSpecialWords: Boolean = false,
    val unstackLamAlif: Boolean = false,
) {
    fun isUnstacked(group: ArabicLigatureGroup): Boolean = when (group) {
        ArabicLigatureGroup.DOUBLE_MIM -> unstackDoubleMim
        ArabicLigatureGroup.LETTER_OVER_JIM -> unstackLetterOverJim
        ArabicLigatureGroup.JIM_BEFORE_MIM -> unstackJimBeforeMim
        ArabicLigatureGroup.TUCKED_FINAL_YA -> unstackTuckedFinalYa
        ArabicLigatureGroup.SPECIAL_WORDS -> unstackSpecialWords
        ArabicLigatureGroup.LAM_ALIF -> unstackLamAlif
    }

    fun withGroup(group: ArabicLigatureGroup, unstacked: Boolean): ArabicLigatureConfig = when (group) {
        ArabicLigatureGroup.DOUBLE_MIM -> copy(unstackDoubleMim = unstacked)
        ArabicLigatureGroup.LETTER_OVER_JIM -> copy(unstackLetterOverJim = unstacked)
        ArabicLigatureGroup.JIM_BEFORE_MIM -> copy(unstackJimBeforeMim = unstacked)
        ArabicLigatureGroup.TUCKED_FINAL_YA -> copy(unstackTuckedFinalYa = unstacked)
        ArabicLigatureGroup.SPECIAL_WORDS -> copy(unstackSpecialWords = unstacked)
        ArabicLigatureGroup.LAM_ALIF -> copy(unstackLamAlif = unstacked)
    }

    val unstackedCount: Int
        get() = ArabicLigatureGroup.entries.count { isUnstacked(it) }

    val anyUnstacked: Boolean
        get() = unstackedCount > 0

    val allUnstacked: Boolean
        get() = unstackedCount == ArabicLigatureGroup.entries.size

    fun toMask(): Int {
        var mask = 0
        for (group in ArabicLigatureGroup.entries) {
            if (isUnstacked(group)) mask = mask or group.bit
        }
        return mask
    }

    /**
     * Builds unquoted 4-char OpenType `fontFeatureSettings` for Skiko + Android HarfBuzz.
     *
     * On LPMQ MSI (`lpmq_isep_misbah.ttf`), every group maps 1:1 to `ss05`..`ss10`, leaving
     * mark ligatures (`shaddah + harakah`, madd signs) and subtle non-stacked shaping untouched.
     * On future non-LPMQ scripts, falls back to `"liga 0, calt 0"` when any group is unstacked.
     */
    fun toFontFeatureSettings(
        script: String = QuranScriptUtils.SCRIPT_LPMQ_MSI,
        forceUnstack: Set<ArabicLigatureGroup> = emptySet(),
    ): String? {
        if (script != QuranScriptUtils.SCRIPT_LPMQ_MSI) {
            return if (anyUnstacked || forceUnstack.isNotEmpty()) {
                ARABIC_DISABLE_LIGATURES_FEATURES
            } else {
                null
            }
        }
        return ArabicLigatureGroup.entries.joinToString(", ") { group ->
            val unstacked = isUnstacked(group) || group in forceUnstack
            "${group.openTypeTag} ${if (unstacked) 0 else 1}"
        }
    }

    companion object {
        val TRADITIONAL = ArabicLigatureConfig()
        val ALL_UNSTACKED = ArabicLigatureConfig(
            unstackDoubleMim = true,
            unstackLetterOverJim = true,
            unstackJimBeforeMim = true,
            unstackTuckedFinalYa = true,
            unstackSpecialWords = true,
            unstackLamAlif = true,
        )
        /**
         * Curated beginner-friendly Simple Letters preset: unstacks the 5 visually tricky
         * stacked ligature groups (`ss05`..`ss08`, `ss10`) while keeping the traditional
         * majestic Lafzul Jalalah (`اللّٰه` / `لِلّٰهِ`, `ss09`) intact.
         */
        val BEGINNER_SIMPLE = ALL_UNSTACKED.copy(unstackSpecialWords = false)

        const val MASK_UNSET = -1

        fun fromMask(mask: Int): ArabicLigatureConfig = ArabicLigatureConfig(
            unstackDoubleMim = (mask and ArabicLigatureGroup.DOUBLE_MIM.bit) != 0,
            unstackLetterOverJim = (mask and ArabicLigatureGroup.LETTER_OVER_JIM.bit) != 0,
            unstackJimBeforeMim = (mask and ArabicLigatureGroup.JIM_BEFORE_MIM.bit) != 0,
            unstackTuckedFinalYa = (mask and ArabicLigatureGroup.TUCKED_FINAL_YA.bit) != 0,
            unstackSpecialWords = (mask and ArabicLigatureGroup.SPECIAL_WORDS.bit) != 0,
            unstackLamAlif = (mask and ArabicLigatureGroup.LAM_ALIF.bit) != 0,
        )

        fun resolve(mask: Int, legacyDisableAll: Boolean): ArabicLigatureConfig = when {
            mask >= 0 -> fromMask(mask)
            legacyDisableAll -> ALL_UNSTACKED
            else -> TRADITIONAL
        }
    }
}
