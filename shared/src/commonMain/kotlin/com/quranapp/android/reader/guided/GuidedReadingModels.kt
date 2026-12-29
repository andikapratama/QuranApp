package com.quranapp.android.reader.guided

import com.quranapp.android.platform.Platform
import com.quranapp.android.utils.reader.TranslUtils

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
 * Color Vision accessibility modes for the Guided Reader semantic palette.
 * Each mode guarantees strict 1-color = 1-meaning separation across all recitation roles
 * (Pause, Do Not Stop, Ghunnah, Qalqalah, Mad Lazim 6, and Rare Cues).
 */
enum class GuidedColorVisionMode(val key: String) {
    DEFAULT("default"),
    DEUTERANOPIA("deuteranopia"),
    PROTANOPIA("protanopia"),
    TRITANOPIA("tritanopia");

    fun palette(isDark: Boolean): GuidedSemanticPalette =
        GuidedSemanticPalette.forMode(this, isDark)

    companion object {
        fun fromKey(key: String?): GuidedColorVisionMode =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

/**
 * Single source of truth for all semantic recitation colors (Light & Dark, standard & CVD-safe).
 * Every semantic color has exactly ONE meaning across Guided Reader, Beat Pacer, Tajweed Learn,
 * and Settings previews.
 */
data class GuidedSemanticPalette(
    val pauseArgb: Long,
    val flowArgb: Long,
    val ghunnahArgb: Long,
    val qalqalahArgb: Long,
    val madd6Argb: Long,
    val rareCueArgb: Long,
) {
    val swatchArgbs: List<Long>
        get() = listOf(pauseArgb, flowArgb, ghunnahArgb, qalqalahArgb, madd6Argb, rareCueArgb)

    companion object {
        fun forMode(mode: GuidedColorVisionMode, isDark: Boolean): GuidedSemanticPalette = when (mode) {
            GuidedColorVisionMode.DEFAULT -> if (isDark) {
                GuidedSemanticPalette(
                    pauseArgb = 0xFFF87171L,    // Red — Pause (⏸) & Saktah (⏸ No breath)
                    flowArgb = 0xFF4ADE80L,     // Green — Do not stop (⏪) ONLY
                    ghunnahArgb = 0xFF60A5FAL,  // Blue — Ghunnah + Iqlab ۢ
                    qalqalahArgb = 0xFFFB923CL, // Warm Orange — Qalqalah bounce
                    madd6Argb = 0xFFA78BFAL,    // Violet — Mad Lazim 6 wave (ۤ)
                    rareCueArgb = 0xFFF472B6L,  // Berry — Gharib marks & Sajdah
                )
            } else {
                GuidedSemanticPalette(
                    pauseArgb = 0xFFDC2626L,    // Red — Pause (⏸) & Saktah (⏸ No breath)
                    flowArgb = 0xFF16A34AL,     // Green — Do not stop (⏪) ONLY
                    ghunnahArgb = 0xFF2563EBL,  // Blue — Ghunnah + Iqlab ۢ
                    qalqalahArgb = 0xFFD95B16L, // Warm Orange — Qalqalah bounce
                    madd6Argb = 0xFF7C3AEDL,    // Violet — Mad Lazim 6 wave (ۤ)
                    rareCueArgb = 0xFFB81D74L,  // Berry — Gharib marks & Sajdah
                )
            }

            GuidedColorVisionMode.DEUTERANOPIA -> if (isDark) {
                GuidedSemanticPalette(
                    pauseArgb = 0xFFE07A38L,    // Warm Terracotta
                    flowArgb = 0xFF38BDF8L,     // Bright Sky Cyan
                    ghunnahArgb = 0xFF60A5FAL,  // Cobalt Blue
                    qalqalahArgb = 0xFFFDE047L, // Vivid Lemon Gold
                    madd6Argb = 0xFFF472B6L,    // Soft Rose
                    rareCueArgb = 0xFFCBD5E1L,  // Neutral Slate
                )
            } else {
                GuidedSemanticPalette(
                    pauseArgb = 0xFFB43403L,    // Dark Vermilion
                    flowArgb = 0xFF0284C7L,     // Bright Sky Blue
                    ghunnahArgb = 0xFF1D4ED8L,  // Deep Royal Blue
                    qalqalahArgb = 0xFFCA8A04L, // Vivid Gold
                    madd6Argb = 0xFFBE185DL,    // Berry Rose
                    rareCueArgb = 0xFF475569L,  // Neutral Slate
                )
            }

            GuidedColorVisionMode.PROTANOPIA -> if (isDark) {
                GuidedSemanticPalette(
                    pauseArgb = 0xFFFBBF24L,    // Vivid Amber-Gold
                    flowArgb = 0xFF38BDF8L,     // Bright Sky Cyan
                    ghunnahArgb = 0xFF60A5FAL,  // Cobalt Blue
                    qalqalahArgb = 0xFFD4A359L, // Warm Sand-Bronze
                    madd6Argb = 0xFFE879F9L,    // Light Orchid
                    rareCueArgb = 0xFFCBD5E1L,  // Neutral Slate
                )
            } else {
                GuidedSemanticPalette(
                    pauseArgb = 0xFFEA7C00L,    // Vivid Amber-Orange
                    flowArgb = 0xFF0284C7L,     // Sky Cyan
                    ghunnahArgb = 0xFF1E3A8AL,  // Deep Navy
                    qalqalahArgb = 0xFF784900L, // Deep Bronze
                    madd6Argb = 0xFFC026D3L,    // Bright Fuchsia
                    rareCueArgb = 0xFF475569L,  // Neutral Slate
                )
            }

            GuidedColorVisionMode.TRITANOPIA -> if (isDark) {
                GuidedSemanticPalette(
                    pauseArgb = 0xFFF87171L,    // Vivid Coral-Red
                    flowArgb = 0xFF22D3EEL,     // Bright Aqua-Cyan
                    ghunnahArgb = 0xFF14B8A6L,  // Deep Teal
                    qalqalahArgb = 0xFFF9A8D4L, // Soft Pastel Pink
                    madd6Argb = 0xFFE11D48L,    // Deep Crimson
                    rareCueArgb = 0xFFCBD5E1L,  // Neutral Slate
                )
            } else {
                GuidedSemanticPalette(
                    pauseArgb = 0xFFDC2626L,    // Vivid Red
                    flowArgb = 0xFF0891B2L,     // Bright Cyan
                    ghunnahArgb = 0xFF134E4AL,  // Deep Pine Teal
                    qalqalahArgb = 0xFFEC4899L, // Rose Pink
                    madd6Argb = 0xFF881337L,    // Deep Burgundy
                    rareCueArgb = 0xFF475569L,  // Neutral Slate
                )
            }
        }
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

enum class GuidedTransliterationStyle(val key: String) {
    INDONESIAN("id"),
    INTERNATIONAL("en");

    val translationSlug: String
        get() = when (this) {
            INDONESIAN -> TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION
            INTERNATIONAL -> TranslUtils.TRANSL_SLUG_EN_TRANSLITERATION
        }

    companion object {
        fun defaultForRegion(): GuidedTransliterationStyle {
            return if (runCatching { Platform.environment.isIndonesianRegion }.getOrDefault(false)) {
                INDONESIAN
            } else {
                INTERNATIONAL
            }
        }

        fun fromKey(key: String?): GuidedTransliterationStyle =
            entries.firstOrNull { it.key == key } ?: defaultForRegion()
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
    val qalqalahDotEnabled: Boolean = true,
    val colorVisionMode: GuidedColorVisionMode = GuidedColorVisionMode.DEFAULT,
    val pointerFocusEnabled: Boolean = false,
    val transliterationMode: GuidedTransliterationMode = GuidedTransliterationMode.ON_FOCUS,
    val transliterationStyle: GuidedTransliterationStyle = GuidedTransliterationStyle.defaultForRegion(),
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
    SOLID_STOP,                // Pause symbol (⏸) + stop-harakah dimming (م in all levels, قلى/ج/صلى in Easy)
    OPTIONAL_PREFER_STOP,      // Combined ⏸ / ⏪ with ⏪ dimmed (قلى in Intermediate: pausing preferred)
    DASHED_OPTIONAL,           // Combined ⏸ / ⏪ with both full contrast (ج in Intermediate: equally valid)
    OPTIONAL_PREFER_CONTINUE,  // Combined ⏸ / ⏪ with ⏸ dimmed (صلى in Intermediate: continuing preferred)
    NO_STOP_FLOW,              // Flow chevron (⏪ — لا keep reading!)
    MUANAQAH_PAIR,             // ∴ Pick one / Pilih satu
    SAKTAH_BADGE,              // ⏸ No breath / Tahan napas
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

    /**
     * Resolves the active Mushaf waqaf mark on this chunk (matching the visible waqaf cue for the
     * current [WaqafLevel]), or `null` if no waqaf cue is active on this chunk.
     */
    val activeWaqafMark: WaqafMark?
        get() = when {
            trailingWaqafDisplay == WaqafDisplayStyle.SAKTAH_BADGE -> WaqafMark.SAKTAH
            trailingWaqafDisplay != WaqafDisplayStyle.NONE -> words.lastOrNull()?.trailingWaqaf
            else -> words.firstOrNull {
                it.waqafDisplay != WaqafDisplayStyle.NONE && it.trailingWaqaf != null
            }?.trailingWaqaf
        }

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

/**
 * Traditional *Waqaf & Ibtida'* breath-recovery guidance for long verses: tells a reciter
 * who ran out of breath mid-ayah which earlier *Maqta'* gives a grammatically clean restart.
 */
data class BreathRecoveryGuidance(
    val restartChunkId: String,
    val restartChunkIndex: Int,
    val restartArabicPreview: String,
    val restartTranslitPreview: String?,
    val isCurrentChunkSafeStart: Boolean,
)

/**
 * Live "If I Stop Here" (*Waqaf Idhtirari*) preview of a mid-chunk word, showing its exact
 * Hafs 'an 'Asim stopped form (dimmed ending harakah, Ta Marbutah -> هْ, Mad 'Iwad,
 * Qalqalah Kubra, or Mad 'Aridh Lissukun) plus a concise localized explanation.
 */
data class EmergencyStopPreview(
    val stoppedWord: GuidedWord,
    val summaryEn: String,
    val summaryId: String,
    val hasChange: Boolean,
) {
    fun localizedSummary(isIndonesian: Boolean): String = if (isIndonesian) summaryId else summaryEn
}

/**
 * Active turn inside Echo Practice ("Listen -> My Turn").
 */
enum class EchoPracticePhase {
    LISTEN,
    YOUR_TURN,
}
