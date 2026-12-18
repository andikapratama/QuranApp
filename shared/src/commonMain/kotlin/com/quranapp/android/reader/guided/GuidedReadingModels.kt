package com.quranapp.android.reader.guided

enum class GuidedAssistPreset(val level: Int) {
    EASY(1),
    INTERMEDIATE(2),
    STANDARD(3);

    companion object {
        fun fromLevel(level: Int): GuidedAssistPreset =
            entries.firstOrNull { it.level == level } ?: EASY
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
    val dimTanwinIdgham: Boolean = true,
    val dimTanwinMadIwad: Boolean = true,
    val dimTanwinNunWiqayah: Boolean = true,
    val ghostVowelsEnabled: Boolean = true,
    val boldMadd6WaveEnabled: Boolean = true,
    val showMadd456: Boolean = false,
    val showMadd4OnlyWhenNoWave: Boolean = false,
    val showMadd2: Boolean = false,
    val chunkGapDp: Float = 16f,
    val chunkBoxesEnabled: Boolean = true,
    val continuousFlowEnabled: Boolean = false,
    val useLatinVerseNumbers: Boolean = false,
    val ghunnahAccentEnabled: Boolean = true,
    val qalqalahDotEnabled: Boolean = true,
    val pointerFocusEnabled: Boolean = false,
    val transliterationMode: GuidedTransliterationMode = GuidedTransliterationMode.ON_FOCUS,
    val translationMode: GuidedTranslationMode = GuidedTranslationMode.ON_FOCUS,
) {
    companion object {
        fun forPreset(preset: GuidedAssistPreset): GuidedReadingConfig = when (preset) {
            GuidedAssistPreset.EASY -> GuidedReadingConfig(
                preset = GuidedAssistPreset.EASY,
                waqafLevel = WaqafLevel.EASY,
                silentDimAlpha = 0.18f,
                dimLafdzulJalalahAlif = true,
                stopHarakahDimEnabled = true,
                dimTanwinIdgham = true,
                dimTanwinMadIwad = true,
                dimTanwinNunWiqayah = true,
                ghostVowelsEnabled = true,
                boldMadd6WaveEnabled = true,
                showMadd456 = false,
                showMadd2 = false,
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
                dimTanwinIdgham = true,
                dimTanwinMadIwad = true,
                dimTanwinNunWiqayah = true,
                ghostVowelsEnabled = true,
                boldMadd6WaveEnabled = true,
                showMadd456 = false,
                showMadd2 = false,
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
                dimTanwinIdgham = false,
                dimTanwinMadIwad = false,
                dimTanwinNunWiqayah = false,
                ghostVowelsEnabled = false,
                boldMadd6WaveEnabled = false,
                showMadd456 = false,
                showMadd2 = false,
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
    SOLID_STOP,        // Red stop square + stop-harakah dimming
    DASHED_OPTIONAL,   // Amber pause (optional breath, no stop-harakah dimming)
    NO_STOP_FLOW,      // Green RTL flow arrow (لا — keep reading!)
    MUANAQAH_PAIR,     // ① / ② paired marker
    SAKTAH_BADGE,      // س / Saktah brief silent pause
    NATIVE_GLYPH,      // Level 3: original MSI waqaf sign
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

enum class CrossWordLinkType(val hintId: String) {
    IDGHAM_BIGHUNNAH("Idgham Bighunnah — lebur dengan dengung 2 harakat"),
    IDGHAM_BILAGHUNNAH("Idgham Bilaghunnah — lebur tanpa dengung"),
    IQLAB("Iqlab — bunyi nun berubah menjadi mim berdengung"),
    IKHFA("Ikhfa — samarkan bunyi nun dengan dengung"),
    IDGHAM_MIMI("Idgham Mimi — lebur mim sukun ke mim dengan dengung"),
    IKHFA_SYAFAWI("Ikhfa Syafawi — samarkan mim sukun sebelum ba"),
    CONSONANT_MERGE("Idgham — huruf sukun dilebur ke huruf berikutnya"),
    HAMZATUL_WASL_BRIDGE("Wasl — sambung langsung, huruf hamzah wasl/mad gugur"),
    NUN_WIQAYAH("Nun Wiqayah — baca tanwin bersambung dengan bunyi 'ni'"),
    MAD_JAIZ_MUNFASIL("Mad Jaiz Munfasil — panjangkan 4 harakat bersambung"),
    MAD_SHILAH_THAWILAH("Mad Shilah Thawilah — panjangkan 'hu/hi' 4 harakat"),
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
    val partialTanwinDim: PartialTanwinDim? = null,
    val wordHints: List<String>,
)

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
) {
    val isMultiWordChunk: Boolean get() = words.size > 1

    fun primaryRuleHint(): String {
        val parts = LinkedHashSet<String>()
        linkReasons.forEach { parts.add(it.hintId) }
        words.forEach { w ->
            w.wordHints.forEach { parts.add(it) }
        }
        return if (parts.isEmpty()) {
            "Baca mengalir dalam satu kesatuan bunyi"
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
