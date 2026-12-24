package com.quranapp.android.reader.guided

enum class GuidedAssistPreset(val level: Int) {
    EASY(1),
    INTERMEDIATE(2),
    STANDARD(3),
    CUSTOM(4);

    companion object {
        fun fromLevel(level: Int): GuidedAssistPreset =
            entries.firstOrNull { it.level == level } ?: EASY
    }
}

/**
 * Curated high-contrast accent color presets tuned for both light and dark themes
 * (for Ghunnah nasal hum highlights and Qalqalah bounce dots).
 */
enum class GuidedAccentColor(
    val key: String,
    val lightArgb: Long,
    val darkArgb: Long,
) {
    BLUE("blue", 0xFF2563EBL, 0xFF60A5FAL),
    TEAL("teal", 0xFF0D9488L, 0xFF34D399L),
    INDIGO("indigo", 0xFF4F46E5L, 0xFF818CF8L),
    AMBER("amber", 0xFFB45309L, 0xFFFBBF24L),
    ROSE("rose", 0xFFBE185DL, 0xFFF472B6L),
    SLATE("slate", 0xFF475569L, 0xFF94A3B8L);

    fun argb(isDark: Boolean): Long = if (isDark) darkArgb else lightArgb

    companion object {
        fun fromKey(key: String?, fallback: GuidedAccentColor): GuidedAccentColor =
            entries.firstOrNull { it.key == key } ?: fallback
    }
}

enum class WaqafLevel(val level: Int) {
    EASY(1),
    INTERMEDIATE(2),
    STANDARD(3);

    companion object {
        fun fromLevel(level: Int): WaqafLevel =
            entries.firstOrNull { it.level == level } ?: EASY
    }
}

enum class GuidedTransliterationMode(val key: String) {
    OFF("off"),
    ON_FOCUS("on_focus"),
    PER_CHUNK("per_chunk"),
    PER_AYAH("per_ayah");

    companion object {
        fun fromKey(key: String?): GuidedTransliterationMode =
            entries.firstOrNull { it.key == key } ?: ON_FOCUS
    }
}

enum class GuidedTranslationMode(val key: String) {
    OFF("off"),
    ON_FOCUS("on_focus"),
    PER_CHUNK("per_chunk"),
    PER_AYAH("per_ayah");

    companion object {
        fun fromKey(key: String?): GuidedTranslationMode =
            entries.firstOrNull { it.key == key } ?: ON_FOCUS
    }
}

data class GuidedReadingConfig(
    val preset: GuidedAssistPreset = GuidedAssistPreset.EASY,
    val waqafLevel: WaqafLevel = WaqafLevel.EASY,
    val silentDimAlpha: Float = 0.18f,
    val dimLafdzulJalalahAlif: Boolean = true,
    val stopHarakahDimEnabled: Boolean = true,
    val dimTaMarbutahDots: Boolean = true,
    val dimTanwinIdgham: Boolean = true,
    val dimTanwinMadIwad: Boolean = true,
    val dimTanwinNunWiqayah: Boolean = true,
    val dimIqlabSilentNun: Boolean = true,
    val dimIdghamKamilNun: Boolean = true,
    val highlightSadSinCue: Boolean = true,
    val highlightGharibMarks: Boolean = true,
    val ghostVowelsEnabled: Boolean = true,
    val showGharibCues: Boolean = true,
    val boldMadd6WaveEnabled: Boolean = true,
    val chunkGapDp: Float = 16f,
    val chunkBoxesEnabled: Boolean = true,
    val useLatinVerseNumbers: Boolean = false,
    val ghunnahAccentEnabled: Boolean = true,
    val ghunnahColor: GuidedAccentColor = GuidedAccentColor.BLUE,
    val qalqalahDotEnabled: Boolean = true,
    val qalqalahColor: GuidedAccentColor = GuidedAccentColor.TEAL,
    val pointerFocusEnabled: Boolean = false,
    val transliterationMode: GuidedTransliterationMode = GuidedTransliterationMode.ON_FOCUS,
    val translationMode: GuidedTranslationMode = GuidedTranslationMode.ON_FOCUS,
) {
    companion object {
        fun forPreset(preset: GuidedAssistPreset): GuidedReadingConfig = when (preset) {
            GuidedAssistPreset.EASY, GuidedAssistPreset.CUSTOM -> GuidedReadingConfig(
                preset = preset,
                waqafLevel = WaqafLevel.EASY,
                silentDimAlpha = 0.18f,
                dimLafdzulJalalahAlif = true,
                stopHarakahDimEnabled = true,
                dimTaMarbutahDots = true,
                dimTanwinIdgham = true,
                dimTanwinMadIwad = true,
                dimTanwinNunWiqayah = true,
                dimIqlabSilentNun = true,
                dimIdghamKamilNun = true,
                highlightSadSinCue = true,
                highlightGharibMarks = true,
                ghostVowelsEnabled = true,
                showGharibCues = true,
                boldMadd6WaveEnabled = true,
                chunkGapDp = 16f,
                chunkBoxesEnabled = true,
                ghunnahAccentEnabled = true,
                qalqalahDotEnabled = true,
                pointerFocusEnabled = true,
            )

            GuidedAssistPreset.INTERMEDIATE -> GuidedReadingConfig(
                preset = GuidedAssistPreset.INTERMEDIATE,
                waqafLevel = WaqafLevel.INTERMEDIATE,
                silentDimAlpha = 0.38f,
                dimLafdzulJalalahAlif = true,
                stopHarakahDimEnabled = true,
                dimTaMarbutahDots = true,
                dimTanwinIdgham = true,
                dimTanwinMadIwad = true,
                dimTanwinNunWiqayah = true,
                dimIqlabSilentNun = true,
                dimIdghamKamilNun = true,
                highlightSadSinCue = true,
                highlightGharibMarks = true,
                ghostVowelsEnabled = true,
                showGharibCues = true,
                boldMadd6WaveEnabled = true,
                chunkGapDp = 10f,
                chunkBoxesEnabled = false,
                ghunnahAccentEnabled = true,
                qalqalahDotEnabled = false,
                pointerFocusEnabled = false,
            )

            GuidedAssistPreset.STANDARD -> GuidedReadingConfig(
                preset = GuidedAssistPreset.STANDARD,
                waqafLevel = WaqafLevel.STANDARD,
                silentDimAlpha = 1.0f,
                dimLafdzulJalalahAlif = false,
                stopHarakahDimEnabled = false,
                dimTaMarbutahDots = false,
                dimTanwinIdgham = false,
                dimTanwinMadIwad = false,
                dimTanwinNunWiqayah = false,
                dimIqlabSilentNun = false,
                dimIdghamKamilNun = false,
                highlightSadSinCue = false,
                highlightGharibMarks = false,
                ghostVowelsEnabled = false,
                showGharibCues = false,
                boldMadd6WaveEnabled = false,
                chunkGapDp = 4f,
                chunkBoxesEnabled = false,
                ghunnahAccentEnabled = false,
                qalqalahDotEnabled = false,
                pointerFocusEnabled = false,
            )
        }
    }
}

enum class WaqafMark(val nativeChar: Char) {
    MANDATORY_MIM('\u06D8'),     // ۘ (م)
    PREFERRED_QILA('\u06D7'),    // ۗ (قلى)
    JAIZ_JIM('\u06DA'),          // ۚ (ج)
    CONTINUE_SILA('\u06D6'),     // ۖ (صلى)
    NO_STOP_LA('\u06D9'),        // ۙ (لا)
    MUANAQAH('\u06DB'),          // ۛ (∴)
    SAKTAH('\u06DC'),            // ۜ (س)
}

enum class WaqafDisplayStyle {
    NONE,
    SOLID_STOP,                // Red stop square (■) + stop-harakah dimming (م in all levels, قلى/ج/صلى in Easy)
    OPTIONAL_PREFER_STOP,      // Combined ■ / ⏪ with ⏪ dimmed (قلى in Intermediate: stopping preferred)
    DASHED_OPTIONAL,           // Combined ■ / ⏪ with both full contrast (ج in Intermediate: equally valid)
    OPTIONAL_PREFER_CONTINUE,  // Combined ■ / ⏪ with ■ dimmed (صلى in Intermediate: continuing preferred)
    NO_STOP_FLOW,              // Green RTL flow arrow (⏪ — لا keep reading!)
    MUANAQAH_PAIR,             // ∴ Pick one / Pilih satu
    SAKTAH_BADGE,              // ⏸ Pause, no breath / Jeda, tahan napas
    NATIVE_GLYPH,              // Level 3: original MSI waqaf sign
}

enum class CharVisualRole {
    NORMAL,
    SILENT_LETTER,
    STOP_HARAKAH,
    GHUNNAH_ACCENT,
    QALQALAH,
    MADD6_WAVE,
}

enum class TanwinDimReason {
    IDGHAM,
    MAD_IWAD,
    NUN_WIQAYAH,
    IQLAB,
}

data class PartialTanwinDim(
    val clusterBaseIndex: Int,
    val clusterEndExclusive: Int,
    val tanwinCharIndex: Int,
    val replacementSingleVowel: Char,
    val reason: TanwinDimReason,
)

data class CharVisualSpan(
    val startIndex: Int,
    val endIndexExclusive: Int,
    val role: CharVisualRole,
)

enum class CrossWordLinkType(
    val hintEn: String,
    val hintId: String,
) {
    IDGHAM_BIGHUNNAH(
        "Idgham Bighunnah — merge with 2-beat nasal hum",
        "Idgham Bighunnah — lebur dengan dengung 2 harakat",
    ),
    IDGHAM_BILAGHUNNAH(
        "Idgham Bilaghunnah — merge cleanly without nasal hum",
        "Idgham Bilaghunnah — lebur tanpa dengung",
    ),
    IQLAB(
        "Iqlab — turn nun sound into a humming mim (2 beats)",
        "Iqlab — bunyi nun berubah menjadi mim berdengung",
    ),
    IKHFA(
        "Ikhfa — conceal nun sound with a 2-beat nasal hum",
        "Ikhfa — samarkan bunyi nun dengan dengung",
    ),
    IDGHAM_MIMI(
        "Idgham Mimi — merge mim sukun into mim with nasal hum",
        "Idgham Mimi — lebur mim sukun ke mim dengan dengung",
    ),
    IKHFA_SYAFAWI(
        "Ikhfa Syafawi — soften mim sukun before ba with hum",
        "Ikhfa Syafawi — samarkan mim sukun sebelum ba",
    ),
    CONSONANT_MERGE(
        "Idgham — merge silent letter into the next letter",
        "Idgham — huruf sukun dilebur ke huruf berikutnya",
    ),
    HAMZATUL_WASL_BRIDGE(
        "Wasl — connect smoothly; Hamzatul Wasl / madd drops",
        "Wasl — sambung langsung, huruf hamzah wasl/mad gugur",
    ),
    NUN_WIQAYAH(
        "Nun Wiqayah — link tanwin with a short 'ni' sound",
        "Nun Wiqayah — baca tanwin bersambung dengan bunyi 'ni'",
    ),
    MAD_JAIZ_MUNFASIL(
        "Mad Jaiz Munfasil — stretch 4 beats across words",
        "Mad Jaiz Munfasil — panjangkan 4 harakat bersambung",
    ),
    MAD_SHILAH_THAWILAH(
        "Mad Shilah Thawilah — stretch 'hu/hi' 4 beats",
        "Mad Shilah Thawilah — panjangkan 'hu/hi' 4 harakat",
    );

    fun localizedHint(isIndonesian: Boolean): String = if (isIndonesian) hintId else hintEn
}

data class MaddBadge(
    val label: String,           // "2", "4", "6"
    val isOptionalTwoBeat: Boolean,
    val anchorCharIndex: Int,
    val ruleLabel: String,
    val hasWavyMaddSign: Boolean = false,
)

enum class StopEndingTreatment {
    NONE,
    DROP_VOWEL_SUKUN,
    MAD_IWAD_TWO_BEAT,
    TA_MARBUTAH_TO_HA,
}

data class GuidedWord(
    val surahNo: Int,
    val ayahNo: Int,
    val wordIndexInAyah: Int,
    val displayText: String,           // Authentic MSI Unicode word (never altered!)
    val nativeTrailingWaqaf: String,   // Original MSI waqaf sign(s) for Level 3 Standard Mushaf
    val spans: List<CharVisualSpan>,
    val maddBadges: List<MaddBadge>,
    val ghostStartVowel: String?,      // "a", "i", or "u" when starting on Hamzatul Wasl
    val stopEnding: StopEndingTreatment,
    val trailingWaqaf: WaqafMark?,
    val waqafDisplay: WaqafDisplayStyle,
    val muanaqahIndex: Int?,           // 1 or 2
    val hasLeadingSaktah: Boolean,
    val isVerseEnd: Boolean,
    val hasQalqalah: Boolean,
    val hasGhunnah: Boolean,
    val hasIqlab: Boolean = false,
    val hasMidVerseNunWiqayah: Boolean = false,
    val gharibBadge: String? = null,
    val gharibBadgeId: String? = null,
    val partialTanwinDim: PartialTanwinDim? = null,
    val wordHints: List<String>,
) {
    fun localizedGharibBadge(isIndonesian: Boolean): String? =
        if (isIndonesian) gharibBadgeId ?: gharibBadge else gharibBadge
}

data class GuidedChunk(
    val id: String,
    val surahNo: Int,
    val ayahNo: Int,
    val words: List<GuidedWord>,
    val linkReasons: List<CrossWordLinkType>,
    val endsWithStop: Boolean,
    val trailingWaqafDisplay: WaqafDisplayStyle,
    val trailingWaqafNative: String,
    val trailingMuanaqahIndex: Int?,
    val endsVerse: Boolean,
    val hasSajdah: Boolean = false,
) {
    val isMultiWordChunk: Boolean get() = words.size > 1

    fun primaryRuleHint(isIndonesian: Boolean = false): String {
        val parts = LinkedHashSet<String>()
        if (hasSajdah) {
            parts.add(
                if (isIndonesian) "Ayat Sajdah — disunnahkan sujud tilawah"
                else "Sajdah Tilawah — recommended prostration verse"
            )
        }
        linkReasons.forEach { parts.add(it.localizedHint(isIndonesian)) }
        words.forEach { w ->
            w.wordHints.forEach { parts.add(it) }
        }
        return if (parts.isEmpty()) {
            if (isIndonesian) {
                "Baca mengalir dalam satu kesatuan bunyi"
            } else {
                "Read smoothly as one connected phonetic unit"
            }
        } else {
            parts.take(2).joinToString(" • ")
        }
    }
}

data class GuidedAyah(
    val surahNo: Int,
    val ayahNo: Int,
    val chunks: List<GuidedChunk>,
)
