package com.quranapp.android.reader.guided

import com.quranapp.android.locale.appLocale

private fun guidedHint(en: String, id: String): String {
    val lang = runCatching { appLocale().language }.getOrDefault("en")
    return if (lang == "id" || lang == "in") id else en
}

/**
 * Pure, deterministic phonetic & Tajweed visual analyzer for official Kemenag
 * Mushaf Standar Indonesia (MSI) Unicode text, adhering strictly to
 * **Hafs 'an 'Asim (Tariq Ash-Shatibiyyah — Muqaddam fil-Ada')**.
 *
 * Strictly non-destructive: every word preserves its exact original Rasm characters.
 * All visual assistance is emitted as metadata (atomic chunks, character-range roles,
 * Madd beat badges, Ghost Vowels, and Waqaf dividers).
 */
object GuidedReadingEngine {
    // Arabic base letters
    private const val ALIF = '\u0627'
    private const val ALIF_WASLA = '\u0671'
    private const val ALIF_HAMZA_ABOVE = '\u0623'
    private const val ALIF_HAMZA_BELOW = '\u0625'
    private const val HAMZA = '\u0621'
    private const val WAW_HAMZA = '\u0624'
    private const val YEH_HAMZA = '\u0626'
    private const val ALIF_MAKSURA = '\u0649'
    private const val TA_MARBUTAH = '\u0629'
    private const val HEH = '\u0647'
    private const val LAM = '\u0644'
    private const val NUN = '\u0646'
    private const val MIM = '\u0645'
    private const val WAW = '\u0648'
    private const val YEH = '\u064A'
    private const val BA = '\u0628'
    private const val RA = '\u0631'
    private const val DAL = '\u062F'
    private const val TA = '\u062A'
    private const val THA = '\u062B'
    private const val DHAL = '\u0630'
    private const val TTA = '\u0637'
    private const val ZHA = '\u0638'
    private const val QAF = '\u0642'
    private const val KAF = '\u0643'
    private const val FA = '\u0641'
    private const val SAD = '\u0635'

    // Arabic combining marks & MSI / Uthmani signs
    private const val FATHATAN = '\u064B'
    private const val DAMMATAN = '\u064C'
    private const val KASRATAN = '\u064D'
    private const val FATHA = '\u064E'
    private const val DAMMA = '\u064F'
    private const val KASRA = '\u0650'
    private const val SHADDA = '\u0651'
    private const val SUKUN = '\u0652'
    private const val MADDAH_ABOVE = '\u0653'       // ٓ (Mad Jaiz / Shilah Thawilah in MSI; all wavy madds in Uthmani)
    private const val HAMZA_ABOVE_MARK = '\u0654'
    private const val HAMZA_BELOW_MARK = '\u0655'
    private const val SUBSCRIPT_ALIF = '\u0656'     // ٖ (Subscript Alif in MSI; open kasratan in Uthmani)
    private const val INVERTED_DAMMA = '\u0657'     // ٗ (Inverted Damma in MSI; open fathatan in Uthmani)
    private const val UTHMANI_OPEN_DAMMATAN = '\u065E' // ٞ (Open dammatan in Uthmani)
    private const val DAGGER_ALIF = '\u0670'        // ٰ
    private const val SIFR_MUSTADIR = '\u06DF'      // ۟
    private const val SIFR_MUSTATHIL = '\u06E0'     // ۠
    private const val UTHMANI_SUKUN = '\u06E1'      // ۡ (Uthmani sukun)
    private const val SMALL_HIGH_MEEM = '\u06E2'    // ۢ (Iqlab)
    private const val SMALL_HIGH_MADDA = '\u06E4'   // ۤ (Mad Wajib / Mad Lazim in MSI)
    private const val SMALL_WAW = '\u06E5'          // ۥ (Mad Shilah waw in Uthmani)
    private const val SMALL_YEH = '\u06E6'          // ۦ (Mad Shilah yeh in Uthmani)
    private const val SMALL_HIGH_YEH = '\u06E7'     // ۧ (Small High Yeh e.g. 7:196 وَلِيِّ َۧ)
    private const val SMALL_HIGH_NOON = '\u06E8'    // ۨ (Nun Wiqayah in MSI)
    private const val SMALL_LOW_MEEM = '\u06ED'     // ۭ (Iqlab after kasrah in Uthmani)
    private const val ARABIC_FULL_STOP = '\u06D4'   // ۔ (MSI end-of-Juz marker e.g. 2:141)
    private const val AE_STOP_MARKER = '\u06D5'     // ە (MSI pause marker e.g. 1:7)

    // Structural non-waqaf Mushaf markers
    private const val RUB_EL_HIZB = '\u06DE'
    private const val SAJDAH_PLACE = '\u06E9'
    private const val RUKU_MARK = '\u08D6'

    private val WAQAF_BY_CHAR = WaqafMark.entries.associateBy { it.nativeChar }
    private val STRUCTURAL_MARKERS = setOf(RUB_EL_HIZB, SAJDAH_PLACE, RUKU_MARK, AE_STOP_MARKER, ARABIC_FULL_STOP)

    private val SUN_LETTERS = setOf(
        '\u062A', '\u062B', '\u062F', '\u0630', '\u0631', '\u0632', '\u0633',
        '\u0634', '\u0635', '\u0636', '\u0637', '\u0638', '\u0644', '\u0646',
    )

    private val IDGHAM_BIGHUNNAH_LETTERS = setOf(YEH, NUN, MIM, WAW)
    private val IDGHAM_BILAGHUNNAH_LETTERS = setOf(LAM, RA)
    private val IKHFA_LETTERS = setOf(
        '\u062A', '\u062B', '\u062C', '\u062F', '\u0630', '\u0632', '\u0633',
        '\u0634', '\u0635', '\u0636', '\u0637', '\u0638', '\u0641', '\u0642', '\u0643',
    )
    private val QALQALAH_LETTERS = setOf(QAF, TTA, BA, '\u062C', DAL)

    private val MUTAJANISAYN_PAIRS = setOf(
        DAL to TA,
        TA to DAL,
        TA to TTA,
        TTA to TA,
        DHAL to ZHA,
        THA to DHAL,
        BA to MIM,
    )

    private val MUTAQARIBAYN_PAIRS = setOf(
        LAM to RA,
        QAF to KAF,
    )

    private val HAMZATUL_WASL_KASRA_NOUNS = listOf(
        "اسم", "ابن", "ابنت", "امرؤ", "امرأ", "امرا", "اثنين", "اثنتين", "اثنا", "اثنتا",
    )

    // Verbs whose 3rd letter carries a temporary dammah (ḍammah 'āriḍah) — Hafs 'an 'Asim starts
    // their Hamzatul Wasl with kasrah ('i'), never dammah ('u'), e.g. 46:4 ائْتُوْنِيْ -> ītūnī.
    private val HAMZATUL_WASL_TEMP_DAMMA_VERBS = listOf(
        "امشوا", "ابنوا", "اقضوا", "ائتوا", "ائتوني", "ايتوني", "امضوا",
    )

    // Most popular / widely-recited qurra' choices for all 13 intra-ayah Waqaf Mu'anaqah pairs
    // in Mushaf Standar Indonesia (1 = first ۛ, 2 = second ۛ).
    // (The 5 cross-ayah pairs — 5:31-32, 44:44-45, 74:39-40, 84:14-15, 97:4-5 — naturally stop at
    // the verse end and flow through the 2nd ۛ in the next verse.)
    private val PREFERRED_MUANAQAH_CHOICE = mapOf(
        (2 to 2) to 2,    // لَا رَيْبَ فِيْهِ | هُدًى لِّلْمُتَّقِيْنَ
        (2 to 96) to 2,   // ...عَلٰى حَيٰوةٍ وَّمِنَ الَّذِيْنَ اَشْرَكُوْا | يَوَدُّ اَحَدُهُمْ...
        (2 to 195) to 2,  // ...اِلَى التَّهْلُكَةِ وَاَحْسِنُوْا | اِنَّ اللّٰهَ...
        (3 to 30) to 1,   // ...مِنْ خَيْرٍ مُّحْضَرًا | وَمَا عَمِلَتْ مِنْ سُوْۤءٍ تَوَدُّ...
        (5 to 41) to 1,   // ...وَلَمْ تُؤْمِنْ قُلُوْبُهُمْ | وَمِنَ الَّذِيْنَ هَادُوْا سَمّٰعُوْنَ...
        (7 to 163) to 1,  // ...لَا تَأْتِيْهِمْ | كَذٰلِكَ نَبْلُوْهُمْ...
        (7 to 172) to 2,  // قَالُوْا بَلٰى شَهِدْنَا | اَنْ تَقُوْلُوْا...
        (7 to 188) to 2,  // ...وَمَا مَسَّنِيَ السُّوْۤءُ | اِنْ اَنَا۠ اِلَّا نَذِيْرٌ...
        (25 to 32) to 1,  // ...جُمْلَةً وَّاحِدَةً | كَذٰلِكَ لِنُثَبِّتَ...
        (28 to 35) to 2,  // ...فَلَا يَصِلُوْنَ اِلَيْكُمَا بِاٰيٰتِنَا | اَنْتُمَا وَمَنِ اتَّبَعَكُمَا...
        (47 to 4) to 1,   // ...حَتّٰى تَضَعَ الْحَرْبُ اَوْزَارَهَا | ذٰلِكَ وَلَوْ يَشَاۤءُ اللّٰهُ...
        (60 to 3) to 2,   // ...وَلَآ اَوْلَادُكُمْ يَوْمَ الْقِيٰمَةِ | يَفْصِلُ بَيْنَكُمْ
        (65 to 10) to 2,  // ...يٰٓاُولِى الْاَلْبَابِ الَّذِيْنَ اٰمَنُوْا | قَدْ اَنْزَلَ اللّٰهُ...
    )

    private data class RawMsiToken(
        val text: String,
        val nativeWaqaf: String,
        val trailingWaqaf: WaqafMark?,
        val leadingSaktah: Boolean,
        val leadingNunWiqayah: Boolean,
        val muanaqahIndex: Int?,
    )

    private data class LetterCluster(
        val baseChar: Char,
        val baseIndex: Int,
        val endExclusive: Int,
        val marks: String,
        val isUthmaniEncoding: Boolean = false,
    ) {
        val hasSukun: Boolean get() = SUKUN in marks || UTHMANI_SUKUN in marks
        val hasShadda: Boolean get() = SHADDA in marks
        val hasFatha: Boolean get() = FATHA in marks
        val hasKasra: Boolean get() = KASRA in marks
        val hasDamma: Boolean get() = DAMMA in marks
        val hasFathatan: Boolean get() = FATHATAN in marks || (isUthmaniEncoding && INVERTED_DAMMA in marks)
        val hasKasratan: Boolean get() = KASRATAN in marks || (isUthmaniEncoding && SUBSCRIPT_ALIF in marks)
        val hasDammatan: Boolean get() = DAMMATAN in marks || (isUthmaniEncoding && UTHMANI_OPEN_DAMMATAN in marks)
        val hasTanwin: Boolean get() = hasFathatan || hasKasratan || hasDammatan
        val hasShortVowel: Boolean get() = hasFatha || hasKasra || hasDamma || hasTanwin
        val hasDaggerAlif: Boolean get() = DAGGER_ALIF in marks
        val hasInvertedDamma: Boolean get() = !isUthmaniEncoding && INVERTED_DAMMA in marks
        val hasSubscriptAlif: Boolean get() = !isUthmaniEncoding && SUBSCRIPT_ALIF in marks
        val hasShilahSmallWawOrYeh: Boolean get() = SMALL_WAW in marks || SMALL_YEH in marks
        val hasMaddahJaiz: Boolean get() = MADDAH_ABOVE in marks
        val hasMaddahWajibOrLazim: Boolean get() =
            SMALL_HIGH_MADDA in marks || (isUthmaniEncoding && MADDAH_ABOVE in marks)
        val hasIqlabMeem: Boolean get() = SMALL_HIGH_MEEM in marks || SMALL_LOW_MEEM in marks
        val hasSifrMustadir: Boolean get() = SIFR_MUSTADIR in marks
        val hasSifrMustathil: Boolean get() = SIFR_MUSTATHIL in marks
        val hasHamzaMark: Boolean get() = HAMZA_ABOVE_MARK in marks || HAMZA_BELOW_MARK in marks
        val isBare: Boolean get() = marks.isEmpty()
        val isBareOrIqlabOnly: Boolean
            get() = marks.isEmpty() ||
                marks == SMALL_HIGH_MEEM.toString() ||
                marks == SMALL_LOW_MEEM.toString()
    }

    // Exact letter-name spelling + beat counts for all 30 Huruf Muqatta'ah verses (Hafs 'an 'Asim).
    private val MUQATTAAH_SPELLING: Map<Pair<Int, Int>, Pair<String, String>> = mapOf(
        (2 to 1) to ("Alif · Lām (6) · Mīm (6)" to "Alif · Lām (6) · Mīm (6)"),
        (3 to 1) to ("Alif · Lām (6) · Mīm (6)" to "Alif · Lām (6) · Mīm (6)"),
        (7 to 1) to ("Alif · Lām (6) · Mīm (6) · Shād (6)" to "Alif · Lām (6) · Mīm (6) · Shād (6)"),
        (10 to 1) to ("Alif · Lām (6) · Rā (2)" to "Alif · Lām (6) · Rā (2)"),
        (11 to 1) to ("Alif · Lām (6) · Rā (2)" to "Alif · Lām (6) · Rā (2)"),
        (12 to 1) to ("Alif · Lām (6) · Rā (2)" to "Alif · Lām (6) · Rā (2)"),
        (13 to 1) to ("Alif · Lām (6) · Mīm (6) · Rā (2)" to "Alif · Lām (6) · Mīm (6) · Rā (2)"),
        (14 to 1) to ("Alif · Lām (6) · Rā (2)" to "Alif · Lām (6) · Rā (2)"),
        (15 to 1) to ("Alif · Lām (6) · Rā (2)" to "Alif · Lām (6) · Rā (2)"),
        (19 to 1) to ("Kāf (6) · Hā (2) · Yā (2) · 'Aīn (6) · Shād (6)" to "Kāf (6) · Hā (2) · Yā (2) · 'Aīn (6) · Shād (6)"),
        (20 to 1) to ("Ṭā (2) · Hā (2)" to "Ṭā (2) · Hā (2)"),
        (26 to 1) to ("Ṭā (2) · Sīn (6) · Mīm (6)" to "Ṭā (2) · Sīn (6) · Mīm (6)"),
        (27 to 1) to ("Ṭā (2) · Sīn (6)" to "Ṭā (2) · Sīn (6)"),
        (28 to 1) to ("Ṭā (2) · Sīn (6) · Mīm (6)" to "Ṭā (2) · Sīn (6) · Mīm (6)"),
        (29 to 1) to ("Alif · Lām (6) · Mīm (6)" to "Alif · Lām (6) · Mīm (6)"),
        (30 to 1) to ("Alif · Lām (6) · Mīm (6)" to "Alif · Lām (6) · Mīm (6)"),
        (31 to 1) to ("Alif · Lām (6) · Mīm (6)" to "Alif · Lām (6) · Mīm (6)"),
        (32 to 1) to ("Alif · Lām (6) · Mīm (6)" to "Alif · Lām (6) · Mīm (6)"),
        (36 to 1) to ("Yā (2) · Sīn (6)" to "Yā (2) · Sīn (6)"),
        (38 to 1) to ("Shād (6)" to "Shād (6)"),
        (40 to 1) to ("Ḥā (2) · Mīm (6)" to "Ḥā (2) · Mīm (6)"),
        (41 to 1) to ("Ḥā (2) · Mīm (6)" to "Ḥā (2) · Mīm (6)"),
        (42 to 1) to ("Ḥā (2) · Mīm (6)" to "Ḥā (2) · Mīm (6)"),
        (42 to 2) to ("'Aīn (6) · Sīn (6) · Qāf (6)" to "'Aīn (6) · Sīn (6) · Qāf (6)"),
        (43 to 1) to ("Ḥā (2) · Mīm (6)" to "Ḥā (2) · Mīm (6)"),
        (44 to 1) to ("Ḥā (2) · Mīm (6)" to "Ḥā (2) · Mīm (6)"),
        (45 to 1) to ("Ḥā (2) · Mīm (6)" to "Ḥā (2) · Mīm (6)"),
        (46 to 1) to ("Ḥā (2) · Mīm (6)" to "Ḥā (2) · Mīm (6)"),
        (50 to 1) to ("Qāf (6)" to "Qāf (6)"),
        (68 to 1) to ("Nūn (6)" to "Nūn (6)"),
    )

    private data class GharibNote(
        val badgeEn: String?,
        val badgeId: String?,
        val hintEn: String,
        val hintId: String,
    )

    private fun detectGharibNote(surahNo: Int, ayahNo: Int, wordText: String): GharibNote? {
        return when (surahNo to ayahNo) {
            (11 to 41) -> if ('\u06EA' in wordText || wordText.contains("مَجْر") || wordText.contains("مَجۡر")) {
                GharibNote(
                    badgeEn = "Read 'rē'",
                    badgeId = "Baca 'rē'",
                    hintEn = "Imalah (Gharib) — pronounce 'rā' slanted toward 'ē' (maj-rē-hā)",
                    hintId = "Imalah (Gharib) — baca 'rā' condong ke 'ē' (maj-rē-hā)",
                )
            } else null

            (12 to 11) -> if ('\u06EB' in wordText || wordText.contains("تَأْمَن") || wordText.contains("تَأۡم")) {
                GharibNote(
                    badgeEn = "Round lips",
                    badgeId = "Monyongkan bibir",
                    hintEn = "Isymam (Gharib) — briefly round your lips silently during the 'm' hum",
                    hintId = "Isymam (Gharib) — monyongkan bibir sejenak tanpa suara saat dengung 'm'",
                )
            } else null

            (41 to 44) -> if ('\u06EC' in wordText || wordText.contains("عْجَمِي") || wordText.contains("عۡجَمِي")) {
                GharibNote(
                    badgeEn = "Soften 2nd 'a'",
                    badgeId = "Lunakkan hamzah",
                    hintEn = "Tashil (Gharib) — soften the 2nd hamzah smoothly (a-ha'jamiyyun)",
                    hintId = "Tashil (Gharib) — lunakkan bunyi hamzah kedua (a-ha'jamiyyun)",
                )
            } else null

            (49 to 11) -> if (wordText.contains("اسْمُ") || wordText.contains("ٱلِسۡمُ")) {
                GharibNote(
                    badgeEn = "Read 'lismu'",
                    badgeId = "Baca 'lismu'",
                    hintEn = "Naql (Gharib) — read smoothly as 'bi'sa-lis-mu' (kasrah on lam)",
                    hintId = "Naql (Gharib) — dibaca 'bi'sa-lis-mu' (lam berharakat kasrah)",
                )
            } else null

            (2 to 245) -> if ('\u06E3' in wordText || '\u06DC' in wordText || wordText.contains("يَبْص") || wordText.contains("يَبۡص")) {
                GharibNote(
                    badgeEn = "Read 's'",
                    badgeId = "Baca 's'",
                    hintEn = "Read with 'sīn' (س) — wayabsuṭu",
                    hintId = "Dibaca dengan huruf 'sīn' (س) — wayabsuṭu",
                )
            } else null

            (7 to 69) -> if ('\u06E3' in wordText || '\u06DC' in wordText || wordText.contains("بَص")) {
                GharibNote(
                    badgeEn = "Read 's'",
                    badgeId = "Baca 's'",
                    hintEn = "Read with 'sīn' (س) — basṭatan",
                    hintId = "Dibaca dengan huruf 'sīn' (س) — basṭatan",
                )
            } else null

            (52 to 37) -> if ('\u06E3' in wordText || '\u06DC' in wordText || wordText.contains("مُص")) {
                GharibNote(
                    badgeEn = "Read 'ṣ'",
                    badgeId = "Baca 'ṣ'",
                    hintEn = "Hafs (Shatibiyyah) primary reading uses 'ṣād' (ص) — al-muṣayṭirūn ('sīn' is also valid)",
                    hintId = "Bacaan utama riwayat Hafs memakai 'ṣād' (ص) — al-muṣayṭirūn ('sīn' juga sah)",
                )
            } else null

            (30 to 54) -> if (wordText.contains("ضَعْف") || wordText.contains("ضَعۡف")) {
                GharibNote(
                    badgeEn = null,
                    badgeId = null,
                    hintEn = "Hafs (Shatibiyyah) primary reading uses fathah 'ḍa'f' (dammah 'ḍu'f' is also valid)",
                    hintId = "Bacaan utama riwayat Hafs memakai fathah 'ḍa'f' (dammah 'ḍu'f' juga sah)",
                )
            } else null

            (27 to 36) -> if (SMALL_HIGH_YEH in wordText || wordText.contains("اٰتٰىنِ") || wordText.contains("ءَاتَىٰنِ")) {
                GharibNote(
                    badgeEn = null,
                    badgeId = null,
                    hintEn = "Hafs (Shatibiyyah) — read small yā' smoothly when connecting ('ātāniya-llāhu')",
                    hintId = "Riwayat Hafs — baca ya kecil bersambung ('ātāniya-llāhu')",
                )
            } else null

            else -> null
        }
    }

    fun countTrailingWaqafChars(rawWord: String): Int {
        var count = 0
        var i = rawWord.lastIndex
        while (i >= 0) {
            val ch = rawWord[i]
            when {
                ch.isWhitespace() || ch in STRUCTURAL_MARKERS -> i--
                ch in WAQAF_BY_CHAR -> {
                    count++
                    i--
                }
                else -> break
            }
        }
        return count
    }

    fun analyzeAyah(
        surahNo: Int,
        ayahNo: Int,
        msiText: String,
        config: GuidedReadingConfig,
        isUthmaniEncoding: Boolean = false,
    ): GuidedAyah {
        val hasSajdahMark = SAJDAH_PLACE in msiText
        val rawTokens = tokenizeMsi(msiText)
        return analyzeTokens(
            surahNo = surahNo,
            ayahNo = ayahNo,
            rawTokens = rawTokens,
            hasSajdahMark = hasSajdahMark,
            config = config,
            isUthmaniEncoding = isUthmaniEncoding,
        )
    }

    /**
     * Analyzes pre-segmented database words (1:1 aligned with `ayah_words` rows across Uthmani,
     * KFQPC V2, and Digital Khatt IndoPak) so multi-script glyphs and atlas placements always
     * preserve exact 1:1 word-index parity across all 6,236 ayahs.
     */
    fun analyzeAyahWords(
        surahNo: Int,
        ayahNo: Int,
        rawWords: List<String>,
        config: GuidedReadingConfig,
        isUthmaniEncoding: Boolean = true,
    ): GuidedAyah {
        val hasSajdahMark = rawWords.any { SAJDAH_PLACE in it }
        val rawTokens = tokenizePreSegmentedWords(rawWords)
        return analyzeTokens(
            surahNo = surahNo,
            ayahNo = ayahNo,
            rawTokens = rawTokens,
            hasSajdahMark = hasSajdahMark,
            config = config,
            isUthmaniEncoding = isUthmaniEncoding,
        )
    }

    private fun analyzeTokens(
        surahNo: Int,
        ayahNo: Int,
        rawTokens: List<RawMsiToken>,
        hasSajdahMark: Boolean,
        config: GuidedReadingConfig,
        isUthmaniEncoding: Boolean,
    ): GuidedAyah {
        if (rawTokens.isEmpty()) {
            return GuidedAyah(surahNo = surahNo, ayahNo = ayahNo, chunks = emptyList())
        }

        val clustersPerWord = rawTokens.map { parseClusters(it.text, isUthmaniEncoding) }
        val wordCount = rawTokens.size

        // Determine per-word waqaf rendering style and whether a stop occurs after each word.
        val waqafDisplays = Array(wordCount) { WaqafDisplayStyle.NONE }
        val isHardStopAfter = BooleanArray(wordCount)
        val isChunkBreakAfter = BooleanArray(wordCount)

        for (i in 0 until wordCount) {
            val token = rawTokens[i]
            val isLast = i == wordCount - 1
            val mark = token.trailingWaqaf

            if (isLast) {
                val honorVerseEndLa = config.waqafLevel == WaqafLevel.INTERMEDIATE && mark == WaqafMark.NO_STOP_LA
                isHardStopAfter[i] = !honorVerseEndLa
                isChunkBreakAfter[i] = true
                waqafDisplays[i] = when {
                    config.waqafLevel == WaqafLevel.STANDARD && token.nativeWaqaf.isNotEmpty() ->
                        WaqafDisplayStyle.NATIVE_GLYPH
                    honorVerseEndLa ->
                        WaqafDisplayStyle.NO_STOP_FLOW
                    else ->
                        WaqafDisplayStyle.NONE
                }
                continue
            }

            val nextHasLeadingSaktah = rawTokens[i + 1].leadingSaktah
            if (nextHasLeadingSaktah || mark == WaqafMark.SAKTAH) {
                waqafDisplays[i] = if (config.waqafLevel == WaqafLevel.STANDARD) {
                    WaqafDisplayStyle.NATIVE_GLYPH
                } else {
                    WaqafDisplayStyle.SAKTAH_BADGE
                }
                isHardStopAfter[i] = false // Saktah does NOT drop vowel like full breath stop
                isChunkBreakAfter[i] = true
                continue
            }

            if (mark == null) continue

            when (config.waqafLevel) {
                WaqafLevel.STANDARD -> {
                    waqafDisplays[i] = WaqafDisplayStyle.NATIVE_GLYPH
                    isHardStopAfter[i] = false
                    isChunkBreakAfter[i] = true
                }

                WaqafLevel.EASY -> {
                    when (mark) {
                        WaqafMark.MANDATORY_MIM,
                        WaqafMark.PREFERRED_QILA,
                        WaqafMark.JAIZ_JIM,
                        WaqafMark.CONTINUE_SILA -> {
                            waqafDisplays[i] = WaqafDisplayStyle.SOLID_STOP
                            isHardStopAfter[i] = true
                            isChunkBreakAfter[i] = true
                        }

                        WaqafMark.MUANAQAH -> {
                            // Resolved in the Mu'anaqah optimization pass below
                            waqafDisplays[i] = WaqafDisplayStyle.NONE
                            isHardStopAfter[i] = false
                            isChunkBreakAfter[i] = false
                        }

                        WaqafMark.NO_STOP_LA -> {
                            // Keep لا linked and show green RTL flow arrow!
                            waqafDisplays[i] = WaqafDisplayStyle.NO_STOP_FLOW
                            isHardStopAfter[i] = false
                            isChunkBreakAfter[i] = false
                        }

                        WaqafMark.SAKTAH -> {
                            waqafDisplays[i] = WaqafDisplayStyle.SAKTAH_BADGE
                            isHardStopAfter[i] = false
                            isChunkBreakAfter[i] = true
                        }
                    }
                }

                WaqafLevel.INTERMEDIATE -> {
                    when (mark) {
                        WaqafMark.MANDATORY_MIM -> {
                            waqafDisplays[i] = WaqafDisplayStyle.SOLID_STOP
                            isHardStopAfter[i] = true
                            isChunkBreakAfter[i] = true
                        }

                        WaqafMark.PREFERRED_QILA -> {
                            waqafDisplays[i] = WaqafDisplayStyle.OPTIONAL_PREFER_STOP
                            isHardStopAfter[i] = false
                            isChunkBreakAfter[i] = true
                        }

                        WaqafMark.JAIZ_JIM -> {
                            waqafDisplays[i] = WaqafDisplayStyle.DASHED_OPTIONAL
                            isHardStopAfter[i] = false
                            isChunkBreakAfter[i] = true
                        }

                        WaqafMark.CONTINUE_SILA -> {
                            waqafDisplays[i] = WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE
                            isHardStopAfter[i] = false
                            isChunkBreakAfter[i] = true
                        }

                        WaqafMark.MUANAQAH -> {
                            waqafDisplays[i] = WaqafDisplayStyle.MUANAQAH_PAIR
                            isHardStopAfter[i] = false
                            isChunkBreakAfter[i] = true
                        }

                        WaqafMark.NO_STOP_LA -> {
                            waqafDisplays[i] = WaqafDisplayStyle.NO_STOP_FLOW
                            isHardStopAfter[i] = false
                            isChunkBreakAfter[i] = false
                        }

                        WaqafMark.SAKTAH -> {
                            waqafDisplays[i] = WaqafDisplayStyle.SAKTAH_BADGE
                            isHardStopAfter[i] = false
                            isChunkBreakAfter[i] = true
                        }
                    }
                }
            }
        }

        // Easy mode Mu'anaqah auto-decision: pick the single stop with the shortest max distance
        // between surrounding stops so beginners have zero decision load.
        // Unpaired single Mu'anaqah inside an ayah (2nd half of a cross-ayah pair where verse-end was #1)
        // is left flowing (no stop) so the reader never stops twice.
        if (config.waqafLevel == WaqafLevel.EASY) {
            val muanaqahIndices = (0 until wordCount - 1).filter {
                rawTokens[it].trailingWaqaf == WaqafMark.MUANAQAH
            }
            var pairPos = 0
            while (pairPos + 1 < muanaqahIndices.size) {
                val idx1 = muanaqahIndices[pairPos]
                val idx2 = muanaqahIndices[pairPos + 1]

                var prevStop = -1
                for (j in idx1 - 1 downTo 0) {
                    if (isHardStopAfter[j]) {
                        prevStop = j
                        break
                    }
                }
                var nextStop = wordCount - 1
                for (j in idx2 + 1 until wordCount) {
                    if (isHardStopAfter[j]) {
                        nextStop = j
                        break
                    }
                }

                val preferred = if (pairPos == 0) PREFERRED_MUANAQAH_CHOICE[surahNo to ayahNo] else null
                val chosen = when (preferred) {
                    1 -> idx1
                    2 -> idx2
                    else -> {
                        val maxSpan1 = maxOf(idx1 - prevStop, nextStop - idx1)
                        val maxSpan2 = maxOf(idx2 - prevStop, nextStop - idx2)
                        if (maxSpan1 <= maxSpan2) idx1 else idx2
                    }
                }

                waqafDisplays[chosen] = WaqafDisplayStyle.SOLID_STOP
                isHardStopAfter[chosen] = true
                isChunkBreakAfter[chosen] = true

                pairPos += 2
            }
        }

        // Evaluate cross-word links between i and i+1
        val linkAfter = arrayOfNulls<CrossWordLinkType>(wordCount)
        if (config.waqafLevel != WaqafLevel.STANDARD) {
            for (i in 0 until wordCount - 1) {
                if (isChunkBreakAfter[i]) continue
                linkAfter[i] = detectCrossWordLink(
                    wordA = rawTokens[i],
                    clustersA = clustersPerWord[i],
                    wordB = rawTokens[i + 1],
                    clustersB = clustersPerWord[i + 1],
                )
            }
        }

        // Build per-word visual annotations
        val guidedWords = ArrayList<GuidedWord>(wordCount)
        for (i in 0 until wordCount) {
            val token = rawTokens[i]
            val clusters = clustersPerWord[i]
            val isStartAfterBreak = i == 0 || isHardStopAfter[i - 1]
            val incomingLink = if (i > 0) linkAfter[i - 1] else null
            val outgoingLink = linkAfter[i]
            val isStopAtEnd = isHardStopAfter[i]

            val nextWordFirstBase = clustersPerWord.getOrNull(i + 1)?.firstOrNull()?.baseChar

            val word = analyzeWord(
                surahNo = surahNo,
                ayahNo = ayahNo,
                wordIndex = i,
                token = token,
                clusters = clusters,
                isStartAfterBreak = isStartAfterBreak,
                incomingLink = incomingLink,
                outgoingLink = outgoingLink,
                nextWordFirstBase = nextWordFirstBase,
                isStopAtEnd = isStopAtEnd,
                waqafDisplay = waqafDisplays[i],
                isVerseEnd = i == wordCount - 1,
                config = config,
                isUthmaniEncoding = isUthmaniEncoding,
            )
            guidedWords.add(word)
        }

        // Group consecutive linked words into atomic phonetic chunks
        val chunks = ArrayList<GuidedChunk>()
        var cursor = 0
        var chunkIndex = 0
        while (cursor < wordCount) {
            val chunkWords = ArrayList<GuidedWord>()
            val reasons = ArrayList<CrossWordLinkType>()
            chunkWords.add(guidedWords[cursor])

            while (cursor < wordCount - 1 && linkAfter[cursor] != null) {
                reasons.add(linkAfter[cursor]!!)
                cursor++
                chunkWords.add(guidedWords[cursor])
            }

            val lastWord = chunkWords.last()
            chunks.add(
                GuidedChunk(
                    id = "$surahNo:$ayahNo:$chunkIndex",
                    surahNo = surahNo,
                    ayahNo = ayahNo,
                    words = chunkWords,
                    linkReasons = reasons,
                    endsWithStop = isHardStopAfter[cursor],
                    trailingWaqafDisplay = lastWord.waqafDisplay,
                    trailingWaqafNative = lastWord.nativeTrailingWaqaf,
                    trailingMuanaqahIndex = lastWord.muanaqahIndex,
                    endsVerse = lastWord.isVerseEnd,
                    hasSajdah = lastWord.isVerseEnd && hasSajdahMark,
                )
            )
            chunkIndex++
            cursor++
        }

        return GuidedAyah(
            surahNo = surahNo,
            ayahNo = ayahNo,
            chunks = chunks,
        )
    }

    /**
     * Traditional *Waqaf & Ibtida'* breath-recovery guidance for long verses (>= 4 chunks).
     *
     * If a reciter runs out of breath mid-ayah (on a non-stop chunk or a `NO_STOP_LA` `لا` chunk),
     * identifies the nearest grammatically safe *Ibtida'* restart phonological phrase (capped to 1–2 phrases
     * back so restarting feels practical and never rewinds an entire paragraph).
     *
     * Returns `null` on short verses (< 4 chunks), on chunk 0, or on chunks that already end
     * cleanly at a verse end or valid waqaf stop (`م`, `قلى`, `ج`, `ۛ`).
     */
    fun findBreathRecoveryTarget(
        ayah: GuidedAyah,
        currentChunkIndex: Int,
        chunkTransliterations: List<String> = emptyList(),
    ): BreathRecoveryGuidance? {
        val chunks = ayah.chunks
        if (chunks.size < 4 || currentChunkIndex <= 0 || currentChunkIndex !in chunks.indices) {
            return null
        }
        val current = chunks[currentChunkIndex]
        val currentMark = current.words.lastOrNull()?.trailingWaqaf
        val isCleanStopHere = current.endsVerse ||
            currentMark == WaqafMark.MANDATORY_MIM ||
            currentMark == WaqafMark.PREFERRED_QILA ||
            currentMark == WaqafMark.JAIZ_JIM ||
            currentMark == WaqafMark.MUANAQAH
        if (isCleanStopHere) return null

        fun isValidPauseBoundary(chunk: GuidedChunk): Boolean {
            if (chunk.endsVerse) return true
            val m = chunk.words.lastOrNull()?.trailingWaqaf
            return m == WaqafMark.MANDATORY_MIM ||
                m == WaqafMark.PREFERRED_QILA ||
                m == WaqafMark.JAIZ_JIM ||
                m == WaqafMark.MUANAQAH
        }

        val prev = chunks[currentChunkIndex - 1]
        // If the immediately preceding chunk ended on a valid waqaf boundary, this chunk itself
        // is already a clean Ibtida' start — unless it carries NO_STOP_LA (where stepping back 1
        // chunk preserves the full clause).
        val restartIdx = if (isValidPauseBoundary(prev) && currentMark != WaqafMark.NO_STOP_LA) {
            currentChunkIndex
        } else {
            val minCandidate = (currentChunkIndex - 2).coerceAtLeast(0)
            var chosen = (currentChunkIndex - 1).coerceAtLeast(0)
            for (idx in (currentChunkIndex - 1) downTo minCandidate) {
                if (idx == 0) {
                    chosen = 0
                    break
                }
                val beforeIdx = chunks[idx - 1]
                if (isValidPauseBoundary(beforeIdx)) {
                    chosen = idx
                    break
                }
                // If current or previous chunk is a NO_STOP_LA (`لا`), prefer stepping back past it
                val idxMark = chunks[idx].words.lastOrNull()?.trailingWaqaf
                if (idxMark != WaqafMark.NO_STOP_LA && chunks[idx].words.size >= 2) {
                    chosen = idx
                    break
                }
                chosen = idx
            }
            chosen
        }

        val target = chunks[restartIdx]
        val previewWords = target.words.take(3).joinToString(" ") { it.displayText }
        val previewTranslit = chunkTransliterations.getOrNull(restartIdx)?.takeIf { it.isNotBlank() }

        return BreathRecoveryGuidance(
            restartChunkId = target.id,
            restartChunkIndex = restartIdx,
            restartArabicPreview = previewWords,
            restartTranslitPreview = previewTranslit,
            isCurrentChunkSafeStart = restartIdx == currentChunkIndex,
        )
    }

    /**
     * Re-analyzes any mid-chunk [word] as an emergency breath stop (*Waqaf Idhtirari*) using the
     * exact Hafs 'an 'Asim (Tariq Ash-Shatibiyyah) rules so learners can preview how stopping on
     * this word changes its ending (dimmed harakah -> sukun, Ta Marbutah -> هْ, Mad 'Iwad 2 beats,
     * Qalqalah Kubra bounce, Mad 'Aridh / Mad Lin 4 beats, or restored dropped vowel/Idgham).
     */
    fun analyzeWordAsEmergencyStop(
        word: GuidedWord,
        config: GuidedReadingConfig,
    ): EmergencyStopPreview {
        val rawToken = RawMsiToken(
            text = word.displayText,
            nativeWaqaf = "",
            trailingWaqaf = null,
            leadingSaktah = word.hasLeadingSaktah,
            leadingNunWiqayah = false,
            muanaqahIndex = null,
        )
        // Enable stop cues even if user is on Standard preset so the preview clearly demonstrates the stop rule
        val previewConfig = config.copy(
            waqafLevel = if (config.waqafLevel == WaqafLevel.STANDARD) WaqafLevel.EASY else config.waqafLevel,
            silentDimAlpha = if (config.silentDimAlpha >= 0.99f) 0.18f else config.silentDimAlpha,
            stopHarakahDimEnabled = true,
            dimTaMarbutahDots = true,
            dimTanwinMadIwad = true,
        )
        val clusters = parseClusters(word.displayText, word.isUthmaniEncoding)
        val stopped = analyzeWord(
            surahNo = word.surahNo,
            ayahNo = word.ayahNo,
            wordIndex = word.wordIndexInAyah,
            token = rawToken,
            clusters = clusters,
            isStartAfterBreak = word.ghostStartVowel != null,
            incomingLink = null,
            outgoingLink = null,
            nextWordFirstBase = null,
            isStopAtEnd = true,
            waqafDisplay = WaqafDisplayStyle.NONE,
            isVerseEnd = false,
            config = previewConfig,
            isUthmaniEncoding = word.isUthmaniEncoding,
        ).copy(
            scriptGlyphText = word.scriptGlyphText,
            mushafPageNo = word.mushafPageNo,
            atlasPlacements = word.atlasPlacements,
        )

        val partsEn = ArrayList<String>(3)
        val partsId = ArrayList<String>(3)

        when (stopped.stopEnding) {
            StopEndingTreatment.TA_MARBUTAH_TO_HA -> {
                partsEn.add("Ta Marbutah (ة) → soft 'h' (هْ)")
                partsId.add("Ta Marbutah (ة) → bunyi 'h' lembut (هْ)")
            }
            StopEndingTreatment.MAD_IWAD_TWO_BEAT -> {
                partsEn.add("Mad 'Iwad → stretch 2 beats ('aa')")
                partsId.add("Mad Iwad → panjangkan 2 harakat ('aa')")
            }
            StopEndingTreatment.DROP_VOWEL_SUKUN -> {
                partsEn.add("Drop ending vowel → read with sukun")
                partsId.add("Matikan harakat akhir → baca sukun")
            }
            StopEndingTreatment.NONE -> Unit
        }

        val lastBase = clusters.lastOrNull()?.baseChar
        if (lastBase in QALQALAH_LETTERS && stopped.hasQalqalah) {
            partsEn.add("Qalqalah Kubra → crisp bounce on ending letter")
            partsId.add("Qalqalah Kubra → pantulan kuat di huruf akhir")
        }

        val stopMadd4 = stopped.maddBadges.lastOrNull { it.label == "4" && !it.hasWavyMaddSign }
        if (stopMadd4 != null) {
            val isLin = stopMadd4.ruleLabel.contains("Lin", ignoreCase = true)
            if (isLin) {
                partsEn.add("Mad Lin → stretch 4 beats")
                partsId.add("Mad Lin → panjangkan 4 harakat")
            } else {
                partsEn.add("Mad 'Aridh Lissukun → stretch 4 beats")
                partsId.add("Mad 'Aridh Lissukun → panjangkan 4 harakat")
            }
        }

        val hadSilentEndBefore = word.spans.any {
            it.role == CharVisualRole.SILENT_LETTER && it.endIndexExclusive >= word.displayText.length
        }
        val stillSilentEnd = stopped.spans.any {
            it.role == CharVisualRole.SILENT_LETTER && it.endIndexExclusive >= word.displayText.length
        }
        if (hadSilentEndBefore && !stillSilentEnd && partsEn.isEmpty()) {
            partsEn.add("Keep full ending sound (no longer linked to next word)")
            partsId.add("Baca huruf/mad akhir utuh (tidak disambung ke kata berikut)")
        }

        val hasChange = partsEn.isNotEmpty()
        val summaryEn = if (hasChange) {
            partsEn.joinToString(" · ")
        } else {
            "Already ends with sukun/long vowel — stop cleanly as written"
        }
        val summaryId = if (hasChange) {
            partsId.joinToString(" · ")
        } else {
            "Sudah berakhir sukun/mad — berhenti langsung apa adanya"
        }

        return EmergencyStopPreview(
            stoppedWord = stopped,
            summaryEn = summaryEn,
            summaryId = summaryId,
            hasChange = hasChange,
        )
    }

    private fun tokenizeMsi(msiText: String): List<RawMsiToken> {
        val rawParts = msiText.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val result = ArrayList<RawMsiToken>(rawParts.size)
        var muanaqahCounter = 0
        var pendingSaktah = false
        var pendingNunWiqayah = false

        for (part in rawParts) {
            // Check if the entire token is a standalone waqaf, iqlab meem, structural marker,
            // or detached combining-mark sequence (e.g. 3:83/17:42 standalone ٓ, 7:196/25:49/27:36/46:33/75:40 َۧ)
            val strippedCheck = part.filter {
                it !in WAQAF_BY_CHAR &&
                        it !in STRUCTURAL_MARKERS &&
                        it != SMALL_HIGH_NOON &&
                        it != SMALL_HIGH_MEEM &&
                        it != SMALL_LOW_MEEM &&
                        !isCombiningMark(it)
            }
            if (strippedCheck.isEmpty()) {
                if (SMALL_HIGH_YEH in part && result.isNotEmpty()) {
                    // Use 2×NBSP (1016u in LPMQ) so zero-width Small High Yeh (َۧ, 1120u wide)
                    // clears the preceding final letter/shaddah cleanly (e.g. 7:196 وَلِيِّ  َۧ, 27:36 اٰتٰىنِ  َۧ).
                    val prev = result.removeAt(result.lastIndex)
                    result.add(prev.copy(text = "${prev.text}\u00A0\u00A0$part"))
                    continue
                }
                if (MADDAH_ABOVE in part && result.isNotEmpty()) {
                    val prev = result.removeAt(result.lastIndex)
                    result.add(prev.copy(text = prev.text + MADDAH_ABOVE))
                }
                if (SMALL_HIGH_MEEM in part && result.isNotEmpty()) {
                    val prev = result.removeAt(result.lastIndex)
                    result.add(prev.copy(text = prev.text + SMALL_HIGH_MEEM))
                }
                if (SMALL_LOW_MEEM in part && result.isNotEmpty()) {
                    val prev = result.removeAt(result.lastIndex)
                    result.add(prev.copy(text = prev.text + SMALL_LOW_MEEM))
                }
                val waqafChar = part.firstOrNull { it in WAQAF_BY_CHAR }
                val mark = waqafChar?.let { WAQAF_BY_CHAR[it] }
                if (mark == WaqafMark.SAKTAH) {
                    if (result.isNotEmpty()) {
                        val prev = result.removeAt(result.lastIndex)
                        result.add(
                            prev.copy(
                                trailingWaqaf = WaqafMark.SAKTAH,
                                nativeWaqaf = prev.nativeWaqaf + part,
                            )
                        )
                    } else {
                        pendingSaktah = true
                    }
                } else if (mark != null && result.isNotEmpty()) {
                    val mIdx = if (mark == WaqafMark.MUANAQAH) {
                        muanaqahCounter = (muanaqahCounter % 2) + 1
                        muanaqahCounter
                    } else null
                    val prev = result.removeAt(result.lastIndex)
                    result.add(
                        prev.copy(
                            trailingWaqaf = mark,
                            nativeWaqaf = prev.nativeWaqaf + part,
                            muanaqahIndex = mIdx ?: prev.muanaqahIndex,
                        )
                    )
                } else if (SMALL_HIGH_NOON in part) {
                    pendingNunWiqayah = true
                }
                continue
            }

            var word = part
            var leadingSaktah = pendingSaktah
            var leadingNun = pendingNunWiqayah
            pendingSaktah = false
            pendingNunWiqayah = false

            // Extract leading markers (e.g. ۜهٰذَا, ۨالْوَصِيَّةُ, ِۨالْحَقُّ, ۢبِالْمَعْرُوْفِ, ٓاِلَّا, ۛوَمِنَ, or ۞)
            while (word.isNotEmpty()) {
                val first = word.first()
                when {
                    first == WaqafMark.SAKTAH.nativeChar -> {
                        leadingSaktah = true
                        word = word.substring(1)
                    }

                    first == SMALL_HIGH_NOON -> {
                        leadingNun = true
                        word = word.substring(1)
                        // MSI encodes 25 Nun Wiqayah words as ِۨ... (U+06E8 U+0650 before Alif);
                        // strip the kasrah owned by ۨ so it doesn't strand as an orphan leading mark.
                        if (word.isNotEmpty() && word.first() == KASRA) {
                            word = word.substring(1)
                        }
                    }

                    first == SMALL_HIGH_MEEM || first == SMALL_LOW_MEEM -> {
                        // MSI glues cross-word Iqlab ۢ onto the start of wordB in 58 places (e.g. 2:178 ۢبِالْمَعْرُوْفِ);
                        // move it onto the end of wordA where the tanwin/nun actually sits.
                        if (result.isNotEmpty()) {
                            val prev = result.removeAt(result.lastIndex)
                            result.add(prev.copy(text = prev.text + first))
                        }
                        word = word.substring(1)
                    }

                    first == MADDAH_ABOVE -> {
                        // MSI glues Mad Shilah Thawilah ٓ onto the start of wordB in 10:107 (لَهٗ ٓاِلَّا);
                        // move it onto the end of wordA (لَهٗٓ).
                        if (result.isNotEmpty()) {
                            val prev = result.removeAt(result.lastIndex)
                            result.add(prev.copy(text = prev.text + MADDAH_ABOVE))
                        }
                        word = word.substring(1)
                    }

                    first in WAQAF_BY_CHAR -> {
                        val leadingMark = WAQAF_BY_CHAR[first]!!
                        if (result.isNotEmpty()) {
                            val mIdx = if (leadingMark == WaqafMark.MUANAQAH) {
                                muanaqahCounter = (muanaqahCounter % 2) + 1
                                muanaqahCounter
                            } else null
                            val prev = result.removeAt(result.lastIndex)
                            result.add(
                                prev.copy(
                                    trailingWaqaf = leadingMark,
                                    nativeWaqaf = prev.nativeWaqaf + first,
                                    muanaqahIndex = mIdx ?: prev.muanaqahIndex,
                                )
                            )
                        }
                        word = word.substring(1)
                    }

                    first in STRUCTURAL_MARKERS -> {
                        word = word.substring(1)
                    }

                    else -> break
                }
            }

            // Extract trailing waqaf / structural markers attached to word end
            val trailingNative = StringBuilder()
            var trailingWaqaf: WaqafMark? = null
            var mIdx: Int? = null
            while (word.isNotEmpty()) {
                val last = word.last()
                val mark = WAQAF_BY_CHAR[last]
                if (mark != null) {
                    trailingNative.insert(0, last)
                    if (trailingWaqaf == null || mark == WaqafMark.SAKTAH) {
                        trailingWaqaf = mark
                        if (mark == WaqafMark.MUANAQAH) {
                            muanaqahCounter = (muanaqahCounter % 2) + 1
                            mIdx = muanaqahCounter
                        }
                    }
                    word = word.substring(0, word.length - 1)
                } else if (last in STRUCTURAL_MARKERS) {
                    trailingNative.insert(0, last)
                    word = word.substring(0, word.length - 1)
                } else {
                    break
                }
            }

            // Also extract waqaf marks encoded right before the final harakah (28 MSI words,
            // e.g. 3:144 رَسُوْلٌۚ, 20:41 لِنَفْسِيْۚ, 42:45 خَفِيٍّۗ) while keeping the harakah intact.
            // Preserve Uthmani mid-word Sad->Sin (صۜ, e.g. 2:245 وَيَبۡصُۜطُ, 7:69 بَصۜۡطَةٗ, 52:37 ٱلۡمُصَۜيۡطِرُونَ).
            if (word.any { it in WAQAF_BY_CHAR }) {
                val cleaned = StringBuilder(word.length)
                for (charIdx in word.indices) {
                    val ch = word[charIdx]
                    val isSadSinMark = ch == WaqafMark.SAKTAH.nativeChar &&
                        charIdx > 0 && word[charIdx - 1] == SAD
                    val mark = if (isSadSinMark) null else WAQAF_BY_CHAR[ch]
                    if (mark != null) {
                        trailingNative.append(ch)
                        if (trailingWaqaf == null || mark == WaqafMark.SAKTAH) {
                            trailingWaqaf = mark
                            if (mark == WaqafMark.MUANAQAH) {
                                muanaqahCounter = (muanaqahCounter % 2) + 1
                                mIdx = muanaqahCounter
                            }
                        }
                    } else {
                        cleaned.append(ch)
                    }
                }
                word = cleaned.toString()
            }

            if (word.isNotEmpty()) {
                result.add(
                    RawMsiToken(
                        text = word,
                        nativeWaqaf = trailingNative.toString(),
                        trailingWaqaf = trailingWaqaf,
                        leadingSaktah = leadingSaktah,
                        leadingNunWiqayah = leadingNun,
                        muanaqahIndex = mIdx,
                    )
                )
            }
        }

        return result
    }

    private fun tokenizePreSegmentedWords(rawWords: List<String>): List<RawMsiToken> {
        val result = ArrayList<RawMsiToken>(rawWords.size)
        var muanaqahCounter = 0

        for (rawPart in rawWords) {
            var word = rawPart.trim()
            var leadingSaktah = false
            var leadingNun = false

            // Strip leading structural/waqaf markers & whitespace (e.g. "۞ ذَٰلِكَۖ")
            while (word.isNotEmpty()) {
                val first = word.first()
                when {
                    first.isWhitespace() || first in STRUCTURAL_MARKERS -> {
                        word = word.substring(1)
                    }
                    first == WaqafMark.SAKTAH.nativeChar -> {
                        leadingSaktah = true
                        word = word.substring(1)
                    }
                    first == SMALL_HIGH_NOON -> {
                        leadingNun = true
                        word = word.substring(1)
                        if (word.isNotEmpty() && word.first() == KASRA) {
                            word = word.substring(1)
                        }
                    }
                    first == SMALL_HIGH_MEEM || first == SMALL_LOW_MEEM -> {
                        if (result.isNotEmpty()) {
                            val prev = result.removeAt(result.lastIndex)
                            result.add(prev.copy(text = prev.text + first))
                        }
                        word = word.substring(1)
                    }
                    first in WAQAF_BY_CHAR -> {
                        val leadingMark = WAQAF_BY_CHAR[first]!!
                        if (result.isNotEmpty()) {
                            val mIdx = if (leadingMark == WaqafMark.MUANAQAH) {
                                muanaqahCounter = (muanaqahCounter % 2) + 1
                                muanaqahCounter
                            } else null
                            val prev = result.removeAt(result.lastIndex)
                            result.add(
                                prev.copy(
                                    trailingWaqaf = leadingMark,
                                    nativeWaqaf = prev.nativeWaqaf + first,
                                    muanaqahIndex = mIdx ?: prev.muanaqahIndex,
                                )
                            )
                        }
                        word = word.substring(1)
                    }
                    else -> break
                }
            }

            val trailingNative = StringBuilder()
            var trailingWaqaf: WaqafMark? = null
            var mIdx: Int? = null
            while (word.isNotEmpty()) {
                val last = word.last()
                val mark = WAQAF_BY_CHAR[last]
                when {
                    last.isWhitespace() -> {
                        word = word.substring(0, word.length - 1)
                    }
                    mark != null -> {
                        trailingNative.insert(0, last)
                        if (trailingWaqaf == null || mark == WaqafMark.SAKTAH) {
                            trailingWaqaf = mark
                            if (mark == WaqafMark.MUANAQAH) {
                                muanaqahCounter = (muanaqahCounter % 2) + 1
                                mIdx = muanaqahCounter
                            }
                        }
                        word = word.substring(0, word.length - 1)
                    }
                    last in STRUCTURAL_MARKERS -> {
                        trailingNative.insert(0, last)
                        word = word.substring(0, word.length - 1)
                    }
                    else -> break
                }
            }

            // Preserve Uthmani mid-word Sad->Sin (صۜ) while extracting any other embedded waqaf marks.
            if (word.any { it in WAQAF_BY_CHAR }) {
                val cleaned = StringBuilder(word.length)
                for (charIdx in word.indices) {
                    val ch = word[charIdx]
                    val isSadSinMark = ch == WaqafMark.SAKTAH.nativeChar &&
                        charIdx > 0 && word[charIdx - 1] == SAD
                    val mark = if (isSadSinMark) null else WAQAF_BY_CHAR[ch]
                    if (mark != null) {
                        trailingNative.append(ch)
                        if (trailingWaqaf == null || mark == WaqafMark.SAKTAH) {
                            trailingWaqaf = mark
                            if (mark == WaqafMark.MUANAQAH) {
                                muanaqahCounter = (muanaqahCounter % 2) + 1
                                mIdx = muanaqahCounter
                            }
                        }
                    } else {
                        cleaned.append(ch)
                    }
                }
                word = cleaned.toString()
            }

            result.add(
                RawMsiToken(
                    text = word.ifEmpty { rawPart.trim() },
                    nativeWaqaf = trailingNative.toString(),
                    trailingWaqaf = trailingWaqaf,
                    leadingSaktah = leadingSaktah,
                    leadingNunWiqayah = leadingNun,
                    muanaqahIndex = mIdx,
                )
            )
        }

        return result
    }

    private fun parseClusters(word: String, isUthmaniEncoding: Boolean = false): List<LetterCluster> {
        val clusters = ArrayList<LetterCluster>()
        var i = 0
        while (i < word.length) {
            val ch = word[i]
            if (isCombiningMark(ch)) {
                // Attach orphan combining mark to previous cluster if any
                if (clusters.isNotEmpty()) {
                    val prev = clusters.removeAt(clusters.lastIndex)
                    clusters.add(
                        prev.copy(
                            endExclusive = i + 1,
                            marks = prev.marks + ch,
                        )
                    )
                }
                i++
                continue
            }
            val start = i
            i++
            val marks = StringBuilder()
            while (i < word.length && isCombiningMark(word[i])) {
                marks.append(word[i])
                i++
            }
            clusters.add(
                LetterCluster(
                    baseChar = ch,
                    baseIndex = start,
                    endExclusive = i,
                    marks = marks.toString(),
                    isUthmaniEncoding = isUthmaniEncoding,
                )
            )
        }
        return clusters
    }

    private fun isCombiningMark(ch: Char): Boolean {
        val cp = ch.code
        return cp == 0x034F ||
                cp == 0x0614 || cp == 0x0615 || cp == 0x0617 ||
                (cp in 0x064B..0x065F) ||
                cp == 0x0670 ||
                (cp in 0x06D6..0x06ED && cp != 0x06DE && cp != 0x06E9) ||
                cp == 0x089C ||
                (cp in 0x08D4..0x08FF)
    }

    private fun isMidPhraseHamzatulWasl(clusters: List<LetterCluster>): Boolean {
        if (clusters.isEmpty()) return false
        val first = clusters[0]
        if (first.baseChar == ALIF_WASLA) return true
        if (first.baseChar != ALIF) return false
        // In MSI, mid-phrase Hamzatul Wasl is a bare Alif (no vowel, no hamza mark)
        if (first.hasShortVowel ||
            first.hasHamzaMark ||
            first.hasDaggerAlif ||
            first.hasSubscriptAlif ||
            first.hasInvertedDamma ||
            first.hasMaddahJaiz
        ) {
            return false
        }
        // Huruf Muqatta'ah (e.g. الۤمّۤ, الۤمّۤصۤ, الۤرٰ, الۤمّۤرٰ) start with letter name "Alif", NOT Hamzatul Wasl!
        if (clusters.any { it.hasMaddahWajibOrLazim } && clusters.none { it.hasShortVowel || it.hasSukun }) {
            return false
        }
        // Followed by a consonant (typically ال... or اسْم or ابْن or imperative with sukun/shaddah)
        return clusters.size >= 2
    }

    private fun isVerseOpeningHamzatulWasl(clusters: List<LetterCluster>): Boolean {
        if (clusters.size < 2) return false
        val first = clusters[0]
        if (first.baseChar == ALIF_WASLA) return true
        if (first.baseChar != ALIF) return false
        if (first.hasHamzaMark ||
            first.hasDaggerAlif ||
            first.hasSubscriptAlif ||
            first.hasInvertedDamma ||
            first.hasMaddahJaiz
        ) return false

        val second = clusters[1]
        // Definite article ال... (e.g. اَلْحَمْدُ, اَللّٰهُ, الرَّحْمٰنِ, الَّذِيْنَ)
        if (second.baseChar == LAM && (second.hasSukun || second.hasShadda || second.isBare)) {
            return true
        }
        // Imperatives/verbs/nouns starting with Hamzatul Wasl: Alif + consonant with sukun (e.g. اِهْدِنَا, اِقْرَأْ, اُدْعُ, اِسْم)
        if (second.hasSukun && (first.isBare || first.hasKasra || first.hasDamma)) {
            // Exclude common Hamzatul Qat' words like اِنْ / اَنْ / اَمْ / اَوْ / اِذْ / اِلَّا
            val baseWord = clusters.joinToString("") { it.baseChar.toString() }
            if (baseWord.length <= 2) return false
            if (baseWord.startsWith("ان") && baseWord.length <= 3) return false
            if (baseWord.startsWith("اذ")) return false
            if (baseWord.startsWith("ال") && !second.hasSukun) return false
            return first.isBare || baseWord in HAMZATUL_WASL_KASRA_NOUNS ||
                    clusters.size >= 3 && (first.hasKasra || first.hasDamma)
        }
        return false
    }

    private fun inferGhostVowel(clusters: List<LetterCluster>): String? {
        if (clusters.size < 2) return null
        val second = clusters[1]
        // Definite article ال -> always "a"
        if (second.baseChar == LAM && (second.hasSukun || second.hasShadda || second.isBare)) {
            return "a"
        }
        val baseWord = clusters.joinToString("") { it.baseChar.toString() }
        if (HAMZATUL_WASL_KASRA_NOUNS.any { baseWord.startsWith(it) } ||
            HAMZATUL_WASL_TEMP_DAMMA_VERBS.any { baseWord.startsWith(it) }
        ) {
            return "i"
        }
        // Verb rule: look at the 3rd letter's vowel (index 2). If dammah -> "u", else "i".
        val third = clusters.getOrNull(2)
        if (third != null && third.hasDamma) {
            return "u"
        }
        return "i"
    }

    private fun startsWithHamzah(clusters: List<LetterCluster>): Boolean {
        if (clusters.isEmpty()) return false
        val first = clusters[0]
        if (first.baseChar == HAMZA || first.baseChar == ALIF_HAMZA_ABOVE || first.baseChar == ALIF_HAMZA_BELOW) {
            return true
        }
        // In MSI, initial Hamzatul Qat' is written as Alif WITH vowel/hamza (اَ اِ اُ اٰ اٖ اٗ)
        if (first.baseChar == ALIF &&
            (first.hasShortVowel || first.hasHamzaMark || first.hasDaggerAlif || first.hasSubscriptAlif || first.hasInvertedDamma)
        ) {
            return true
        }
        return false
    }

    private fun detectCrossWordLink(
        wordA: RawMsiToken,
        clustersA: List<LetterCluster>,
        wordB: RawMsiToken,
        clustersB: List<LetterCluster>,
    ): CrossWordLinkType? {
        if (clustersA.isEmpty() || clustersB.isEmpty()) return null

        val lastA = clustersA.last()
        val secondLastA = clustersA.getOrNull(clustersA.lastIndex - 1)
        val firstB = clustersB.first()

        // 5. Nun Wiqayah (Tanwin + Hamzatul Wasl or explicit MSI ۨ marker)
        val aHasEndingTanwin = lastA.hasTanwin ||
                (lastA.baseChar in setOf(ALIF, ALIF_MAKSURA) && lastA.isBareOrIqlabOnly && secondLastA?.hasFathatan == true)
        if (wordB.leadingNunWiqayah || (aHasEndingTanwin && isMidPhraseHamzatulWasl(clustersB))) {
            return CrossWordLinkType.NUN_WIQAYAH
        }

        // 7. Mad Shilah Thawilah (MSI: هٗٓ / هٖٓ + Hamzah; Uthmani: هُۥٓ / هِۦٓ + Hamzah)
        if (lastA.baseChar == HEH &&
            (lastA.hasInvertedDamma || lastA.hasSubscriptAlif || (lastA.isUthmaniEncoding && lastA.hasShilahSmallWawOrYeh)) &&
            lastA.hasMaddahJaiz &&
            startsWithHamzah(clustersB)
        ) {
            return CrossWordLinkType.MAD_SHILAH_THAWILAH
        }

        // 6. Mad Jaiz Munfasil (trailing long vowel with ٓ + Hamzah)
        val aEndsWithJaizMadd = lastA.hasMaddahJaiz ||
                (lastA.baseChar == ALIF && lastA.isBare && secondLastA?.hasMaddahJaiz == true)
        if (aEndsWithJaizMadd && startsWithHamzah(clustersB)) {
            return CrossWordLinkType.MAD_JAIZ_MUNFASIL
        }

        // 4. Hamzatul Wasl bridge (Word B begins with mid-phrase Hamzatul Wasl)
        if (isMidPhraseHamzatulWasl(clustersB)) {
            return CrossWordLinkType.HAMZATUL_WASL_BRIDGE
        }

        // 1. Nun Sukun / Tanwin triggers (including Uthmani tanwin-Iqlab written as single harakah + ۢ/ۭ, e.g. مُحِيطُۢ بِٱلۡكَٰفِرِينَ)
        val aEndsWithNunSukun = lastA.baseChar == NUN && (lastA.hasSukun || lastA.isBare || lastA.hasIqlabMeem)
        val aHasEndingIqlabMeem = lastA.hasIqlabMeem ||
                (lastA.baseChar in setOf(ALIF, ALIF_MAKSURA) && lastA.isBareOrIqlabOnly && secondLastA?.hasIqlabMeem == true)
        if (aEndsWithNunSukun || aHasEndingTanwin || aHasEndingIqlabMeem) {
            val nextConsonant = firstB.baseChar
            return when {
                aHasEndingIqlabMeem || nextConsonant == BA -> CrossWordLinkType.IQLAB
                nextConsonant in IDGHAM_BIGHUNNAH_LETTERS -> CrossWordLinkType.IDGHAM_BIGHUNNAH
                nextConsonant in IDGHAM_BILAGHUNNAH_LETTERS -> CrossWordLinkType.IDGHAM_BILAGHUNNAH
                nextConsonant in IKHFA_LETTERS -> CrossWordLinkType.IKHFA
                else -> null
            }
        }

        // 2. Mim Sukun triggers
        if (lastA.baseChar == MIM && (lastA.hasSukun || lastA.isBare)) {
            return when (firstB.baseChar) {
                MIM -> CrossWordLinkType.IDGHAM_MIMI
                BA -> CrossWordLinkType.IKHFA_SYAFAWI
                else -> null
            }
        }

        // 3. Other Consonant Merges (Mutamatsilayn / Mutajanisayn / Mutaqaribayn)
        if ((lastA.hasSukun || lastA.isBare) && lastA.baseChar !in setOf(ALIF, WAW, YEH, ALIF_MAKSURA)) {
            val pair = lastA.baseChar to firstB.baseChar
            val isIdenticalMerge = lastA.baseChar == firstB.baseChar && lastA.baseChar != NUN && lastA.baseChar != MIM
            if (isIdenticalMerge || pair in MUTAJANISAYN_PAIRS || pair in MUTAQARIBAYN_PAIRS) {
                return CrossWordLinkType.CONSONANT_MERGE
            }
        }

        return null
    }

    private fun analyzeWord(
        surahNo: Int,
        ayahNo: Int,
        wordIndex: Int,
        token: RawMsiToken,
        clusters: List<LetterCluster>,
        isStartAfterBreak: Boolean,
        incomingLink: CrossWordLinkType?,
        outgoingLink: CrossWordLinkType?,
        nextWordFirstBase: Char?,
        isStopAtEnd: Boolean,
        waqafDisplay: WaqafDisplayStyle,
        isVerseEnd: Boolean,
        config: GuidedReadingConfig,
        isUthmaniEncoding: Boolean = false,
    ): GuidedWord {
        val text = token.text
        val spans = ArrayList<CharVisualSpan>()
        val maddBadges = ArrayList<MaddBadge>()
        val hints = ArrayList<String>()
        var hasQalqalah = false
        var hasGhunnah = false
        var hasIqlab = false
        val hasMidVerseNunWiqayah = token.leadingNunWiqayah && !isStartAfterBreak

        // Huruf Muqatta'ah spelling & beat breakdown (all 30 verses)
        val muqattaahSpelling = if (wordIndex == 0) MUQATTAAH_SPELLING[surahNo to ayahNo] else null
        if (muqattaahSpelling != null) {
            hints.add(
                guidedHint(
                    "Read letter names: ${muqattaahSpelling.first}",
                    "Baca nama hurufnya: ${muqattaahSpelling.second}",
                )
            )
        }

        // Famous Gharib special readings (Hafs 'an 'Asim — Tariq Ash-Shatibiyyah)
        val gharibNote = detectGharibNote(surahNo, ayahNo, text)
        if (gharibNote != null) {
            hints.add(guidedHint(gharibNote.hintEn, gharibNote.hintId))
        }
        when {
            isVerseEnd && waqafDisplay == WaqafDisplayStyle.NO_STOP_FLOW -> hints.add(
                guidedHint(
                    "Waqaf La (لا) — keep flowing smoothly into the next verse",
                    "Waqaf La (لا) — teruskan bacaan langsung ke ayat berikutnya",
                )
            )
            waqafDisplay == WaqafDisplayStyle.OPTIONAL_PREFER_STOP -> hints.add(
                guidedHint(
                    "Waqaf Qila (قلى) — stopping is preferred, continuing is allowed",
                    "Waqaf Qila (قلى) — lebih utama berhenti, boleh dilanjutkan",
                )
            )
            waqafDisplay == WaqafDisplayStyle.DASHED_OPTIONAL -> hints.add(
                guidedHint(
                    "Waqaf Jim (ج) — stop or continue equally",
                    "Waqaf Jim (ج) — boleh berhenti atau lanjut",
                )
            )
            waqafDisplay == WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE -> hints.add(
                guidedHint(
                    "Waqaf Sila (صلى) — continuing is preferred, stopping is allowed",
                    "Waqaf Sila (صلى) — lebih utama lanjut, boleh berhenti",
                )
            )
        }
        var stopEnding = StopEndingTreatment.NONE

        val isStandardMode = config.waqafLevel == WaqafLevel.STANDARD &&
                config.silentDimAlpha >= 0.99f &&
                !config.dimTaMarbutahDots &&
                !config.dimIqlabSilentNun &&
                !config.dimIdghamKamilNun &&
                !config.highlightSadSinCue &&
                !config.highlightGharibMarks &&
                !config.showGharibCues &&
                !config.boldMadd6WaveEnabled &&
                !config.ghostVowelsEnabled &&
                !config.ghunnahAccentEnabled &&
                !config.qalqalahDotEnabled

        if (isStandardMode) {
            return GuidedWord(
                surahNo = surahNo,
                ayahNo = ayahNo,
                wordIndexInAyah = wordIndex,
                displayText = text,
                nativeTrailingWaqaf = token.nativeWaqaf,
                spans = emptyList(),
                maddBadges = emptyList(),
                ghostStartVowel = null,
                stopEnding = StopEndingTreatment.NONE,
                trailingWaqaf = token.trailingWaqaf,
                waqafDisplay = waqafDisplay,
                muanaqahIndex = token.muanaqahIndex,
                hasLeadingSaktah = token.leadingSaktah,
                isVerseEnd = isVerseEnd,
                hasQalqalah = false,
                hasGhunnah = false,
                wordHints = emptyList(),
                isUthmaniEncoding = isUthmaniEncoding,
            )
        }

        // --- A. Ghost Start Vowel on genuinely bare (unvowelled) Hamzatul Wasl after a break ---
        val ghostStartVowel = if (isStartAfterBreak &&
            clusters.isNotEmpty() &&
            !clusters[0].hasShortVowel &&
            !clusters[0].hasSubscriptAlif &&
            !clusters[0].hasInvertedDamma &&
            !clusters[0].hasDaggerAlif &&
            (isMidPhraseHamzatulWasl(clusters) || isVerseOpeningHamzatulWasl(clusters))
        ) {
            inferGhostVowel(clusters)?.also { v ->
                hints.add(
                    guidedHint(
                        "Hamzatul Wasl — start with '$v' vowel",
                        "Hamzatul Wasl — mulai dengan bunyi '$v'",
                    )
                )
            }
        } else null

        // --- B. Intra-word Silent Letters (Hamzatul Wasl, Lam Syamsiyah, Sifr, Dagger Alif Carriers) ---
        val silentClusterIndices = HashSet<Int>()

        // 1. Mid-phrase initial Hamzatul Wasl (when NOT starting after a stop)
        if (!isStartAfterBreak && isMidPhraseHamzatulWasl(clusters)) {
            silentClusterIndices.add(0)
        }

        // 2. Word-internal prefixed Hamzatul Wasl:
        //    - Single prefix: وَ/فَ/بِ/تَ/كَ + ال... / Form VII-X / اسْم/ابْن (e.g. وَالَّذِيْنَ, بِالْغَيْبِ, فَاتِّبَاعٌۢ)
        //    - Double/triple prefix: وَبِالْاٰخِرَةِ, وَبِالْيَوْمِ, اَفَبِالْبَاطِلِ, لَبِالْمِرْصَادِ, اَفَاتَّخَذْتُمْ, اَبِاللّٰهِ, وَتَاللّٰهِ
        //    - Mad Farq interrogative hamzah: ءٰۤ + ال... (6:143-144 ءٰۤالذَّكَرَيْنِ; 10:59, 27:59 ءٰۤاللّٰهُ)
        val singlePrefixHamzatulWasl = clusters.size >= 3 &&
            (
                clusters[0].baseChar in setOf(WAW, FA, BA, TA, KAF) ||
                    (clusters[0].baseChar == HAMZA && clusters[0].hasMaddahWajibOrLazim)
            ) &&
            clusters[1].baseChar in setOf(ALIF, ALIF_WASLA) &&
            clusters[1].isBare &&
            (
                (clusters[2].baseChar == LAM && (clusters[2].hasSukun || clusters[2].hasShadda || clusters[2].isBare)) ||
                    clusters[2].hasSukun ||
                    clusters[2].hasShadda
            )
        if (singlePrefixHamzatulWasl) {
            silentClusterIndices.add(1)
        } else {
            // Double/triple clitic prefix (verified 19 unique words, 0 false positives across all 6,236 MSI verses)
            val prefixChars = setOf(WAW, FA, BA, TA, KAF, ALIF, LAM)
            val beforeAlifChars = setOf(BA, KAF, TA, FA, WAW, LAM)
            for (alifIdx in 2..3) {
                if (alifIdx >= clusters.lastIndex) break
                val c = clusters[alifIdx]
                val next = clusters[alifIdx + 1]
                val nextTrigger = (next.baseChar == LAM && (next.hasSukun || next.hasShadda || next.isBare)) ||
                    next.hasSukun ||
                    next.hasShadda
                val validPrefixChain = (0 until alifIdx).all { clusters[it].baseChar in prefixChars } &&
                    clusters[alifIdx - 1].baseChar in beforeAlifChars
                if (c.baseChar in setOf(ALIF, ALIF_WASLA) && c.isBare && nextTrigger && validPrefixChain) {
                    silentClusterIndices.add(alifIdx)
                    break
                }
            }
        }

        // 2b. Naql in 49:11 (بِئْسَ الِاسْمُ): second internal bare Hamzatul Wasl ا after لِ before سْ is silent
        if (surahNo == 49 && ayahNo == 11 &&
            clusters.size >= 4 &&
            clusters[1].baseChar == LAM && clusters[1].hasKasra &&
            clusters[2].baseChar == ALIF && clusters[2].isBare &&
            clusters[3].hasSukun
        ) {
            silentClusterIndices.add(2)
        }

        // 3. Lam Syamsiyah: bare ل immediately after Alif (النَّاسِ) or prefixed لِ (لِلنَّاسِ, وَلِلرِّجَالِ) before a shaddah sun letter
        for (idx in clusters.indices) {
            val c = clusters[idx]
            if (c.baseChar == LAM && c.isBare) {
                val prev = clusters.getOrNull(idx - 1)
                val next = clusters.getOrNull(idx + 1)
                val precededByAlifOrLam = prev != null && (
                    prev.baseChar == ALIF ||
                        prev.baseChar == ALIF_WASLA ||
                        (prev.baseChar == LAM && prev.hasKasra)
                )
                if (precededByAlifOrLam && next != null && next.baseChar in SUN_LETTERS && next.hasShadda) {
                    silentClusterIndices.add(idx)
                }
            }
        }

        // 4. Spelling-only letters (Sifr Mustadir, trailing plural Alif after وْ, silent و in أولئك)
        for (idx in clusters.indices) {
            val c = clusters[idx]
            val prev = clusters.getOrNull(idx - 1)
            val next = clusters.getOrNull(idx + 1)

            // Explicit Sifr Mustadir (۟)
            if (c.hasSifrMustadir) {
                silentClusterIndices.add(idx)
            }

            // Conditional Sifr Mustathil (۠ e.g. أَنَا۠, لٰكِنَّا۠, الظُّنُوْنَا۠, الرَّسُوْلَا۠, السَّبِيْلَا۠, قَوَارِيْرَا۠):
            // silent when continuing, pronounced long (2 beats) when stopping!
            if (c.hasSifrMustathil) {
                if (!isStopAtEnd) {
                    silentClusterIndices.add(idx)
                    hints.add(
                        guidedHint(
                            "Sifr Mustathil — short alif when continuing",
                            "Sifr Mustathil — alif pendek saat bersambung",
                        )
                    )
                } else {
                    hints.add(
                        guidedHint(
                            "Sifr Mustathil — read alif long (2 beats) when stopping",
                            "Sifr Mustathil — alif dibaca panjang 2 harakat saat berhenti",
                        )
                    )
                }
            }

            // Silent trailing Alif on plural verbs (وْا, وْٓا), dammah-waw before wasl (اشْتَرَوُا, وَاٰتَوُا),
            // and final ؤُا nouns/verbs (الْعُلَمٰۤؤُا, الْمَلَؤُا, اَبْنٰۤؤُا)
            if (idx == clusters.lastIndex &&
                c.baseChar == ALIF &&
                c.isBare &&
                prev != null &&
                (
                    (prev.baseChar == WAW && (prev.hasSukun || prev.hasMaddahJaiz || prev.hasDamma)) ||
                        (prev.baseChar == WAW_HAMZA && prev.hasDamma)
                )
            ) {
                silentClusterIndices.add(idx)
            }

            // Silent internal و in اُولٰۤىِٕكَ / اُولِى / اُولُو and سَاُورِيْكُمْ (7:145, 21:37)
            if (c.baseChar == WAW &&
                c.isBare &&
                prev != null &&
                prev.baseChar == ALIF &&
                prev.hasDamma &&
                next != null &&
                next.baseChar in setOf(LAM, RA)
            ) {
                silentClusterIndices.add(idx)
            }

            // Silent orthographic ا in مِائَةَ / مِائَتَيْنِ (9x in MSI without Sifr Mustadir)
            if (c.baseChar == ALIF &&
                c.isBare &&
                prev != null &&
                prev.baseChar == MIM &&
                prev.hasKasra &&
                next != null &&
                next.baseChar == YEH_HAMZA
            ) {
                silentClusterIndices.add(idx)
            }

            // Silent extra bare ى in 51:47 بِاَيْىدٍ (written without Sifr in MSI, read bi'aidin)
            if (c.baseChar == ALIF_MAKSURA &&
                c.isBare &&
                prev != null &&
                prev.baseChar == YEH &&
                prev.hasSukun
            ) {
                silentClusterIndices.add(idx)
            }

            // Carrier letters under Dagger Alif (Alif Khanjariyah ٰ):
            // - Silent و (e.g. الصَّلٰوةَ, الزَّكٰوةَ): beginners often misread و as 'w'.
            // - SCRIPT-SPECIFIC (LPMQ Isep Misbah / MSI ONLY):
            //   In MSI/LPMQ, dagger alif sits on the preceding letter (هٰىكُمُ) and medial ى merges
            //   into a tiny connecting stroke between adjacent glyphs, so dimming medial ى creates
            //   a broken faded gap. Only word-final bare ى (e.g. عَلٰى, مُوْسٰى, وَالضُّحٰى) draws
            //   the full curved ى shape that beginners confuse with ي ('i'), so only word-final ى
            //   is dimmed here. Re-evaluate per script when adding Uthmani/IndoPak Guided support
            //   (e.g. Uthmani writes أَلْهَىٰكُمُ with ٰ directly on ىٰ).
            if (prev != null && prev.hasDaggerAlif && c.isBare) {
                if (c.baseChar == ALIF_MAKSURA && idx == clusters.lastIndex) {
                    silentClusterIndices.add(idx)
                } else if (c.baseChar == WAW && (next?.baseChar == TA_MARBUTAH || next?.baseChar == ALIF || next == null)) {
                    silentClusterIndices.add(idx)
                }
            }
            // Silent bare ى after Tanwin Fathah (e.g. هُدًى, ضُحًى)
            if (prev != null && prev.hasFathatan && c.baseChar == ALIF_MAKSURA && c.isBare) {
                silentClusterIndices.add(idx)
            }
            // Silent trailing ا after Tanwin Fathah when continuing mid-phrase (e.g. غَفُوْرًا رَّحِيْمًا, سَمِيْعًا عَلِيْمًا):
            // mid-phrase the orthographic carrier ا is unpronounced, whereas at a stop (Mad 'Iwad) it stays crisp for 2-beat 'ā'.
            // Verified 0 ligated ًا glyphs across all 1,374 unique words in LPMQ Isep Misbah.
            if (!isStopAtEnd &&
                idx == clusters.lastIndex &&
                prev != null &&
                prev.hasFathatan &&
                c.baseChar == ALIF &&
                (c.isBare || (c.hasIqlabMeem && config.dimIqlabSilentNun))
            ) {
                silentClusterIndices.add(idx)
            }
        }

        // 5. Dropped trailing long vowels before Hamzatul Wasl (Iltiqa' as-Sakinayn)
        var droppedTrailingLongVowelIdx = -1
        if (outgoingLink == CrossWordLinkType.HAMZATUL_WASL_BRIDGE && clusters.isNotEmpty()) {
            val lastIdx = clusters.lastIndex
            val last = clusters[lastIdx]
            val prev = clusters.getOrNull(lastIdx - 1)
            when {
                // فِي السَّمَاءِ -> يْ dropped
                last.baseChar == YEH && (last.hasSukun || last.isBare) && prev?.hasKasra == true -> {
                    silentClusterIndices.add(lastIdx)
                    droppedTrailingLongVowelIdx = lastIdx
                }
                // اِهْدِنَا الصِّرَاطَ -> ا dropped
                last.baseChar == ALIF && last.isBare && prev?.hasFatha == true -> {
                    silentClusterIndices.add(lastIdx)
                    droppedTrailingLongVowelIdx = lastIdx
                }
                // عَلَى النَّاسِ -> ى dropped (and if prev has dagger alif, the prolongation is dropped)
                last.baseChar == ALIF_MAKSURA && last.isBare -> {
                    silentClusterIndices.add(lastIdx)
                    droppedTrailingLongVowelIdx = lastIdx
                }
                // ذُو الْجَلَالِ -> وْ dropped
                last.baseChar == WAW && (last.hasSukun || last.isBare) && prev?.hasDamma == true -> {
                    silentClusterIndices.add(lastIdx)
                    droppedTrailingLongVowelIdx = lastIdx
                }
                // اٰمَنُوا الصّٰلِحٰتِ -> both وْ and trailing silent ا dropped
                last.baseChar == ALIF && last.isBare && prev != null && prev.baseChar == WAW && (prev.hasSukun || prev.isBare) -> {
                    silentClusterIndices.add(lastIdx)
                    silentClusterIndices.add(lastIdx - 1)
                    droppedTrailingLongVowelIdx = lastIdx - 1
                }
            }
        }

        // 6. Fully swallowed ending consonant in Idgham (e.g. ن in مِنْ رَّبِّهِمْ, د in قَدْ تَّبَيَّنَ, م in لَهُمْ مَّغْفِرَةٌ)
        //    plus Complete Idgham Bighunnah (نْ before مّ or نّ: مِنْ مَّاۤءٍ, مِنْ نِّعْمَةٍ) when dimIdghamKamilNun is enabled.
        val isSwallowedIdghamKamilNun = outgoingLink == CrossWordLinkType.IDGHAM_BIGHUNNAH &&
                config.dimIdghamKamilNun &&
                nextWordFirstBase in setOf(MIM, NUN) &&
                clusters.lastOrNull()?.baseChar == NUN
        if (outgoingLink == CrossWordLinkType.IDGHAM_BILAGHUNNAH ||
            outgoingLink == CrossWordLinkType.IDGHAM_MIMI ||
            outgoingLink == CrossWordLinkType.CONSONANT_MERGE ||
            isSwallowedIdghamKamilNun
        ) {
            if (clusters.isNotEmpty() && clusters.last().baseChar in setOf(NUN, MIM, DAL, TA, THA, DHAL, TTA, BA, LAM, QAF, RA, KAF)) {
                silentClusterIndices.add(clusters.lastIndex)
            }
        }

        // 6b. Iqlab silent نْ (when native MSI/Uthmani ۢ or ۭ is present and dimIqlabSilentNun is enabled):
        //     dim the silent نْ so the reader's eye jumps straight to the highlighted small mim ۢ/ۭ.
        val hasNativeIqlabMeemInWord = SMALL_HIGH_MEEM in text || SMALL_LOW_MEEM in text
        if (config.dimIqlabSilentNun && hasNativeIqlabMeemInWord) {
            for (idx in clusters.indices) {
                val c = clusters[idx]
                val next = clusters.getOrNull(idx + 1)
                val isIntraIqlabNun = c.baseChar == NUN &&
                        (c.hasSukun || c.isBare || c.hasIqlabMeem) &&
                        next != null &&
                        (c.hasIqlabMeem || next.baseChar == BA)
                val isCrossWordIqlabNun = outgoingLink == CrossWordLinkType.IQLAB &&
                        idx == clusters.lastIndex &&
                        c.baseChar == NUN
                if (isIntraIqlabNun || isCrossWordIqlabNun) {
                    silentClusterIndices.add(idx)
                }
            }
        }

        // 6c. Hafs (Shatibiyyah) mandatory ص -> س (2:245 وَيَبْصُۣطُ & 7:69 بَصْۣطَةً):
        //     dim ص when highlightSadSinCue is enabled so the highlighted tiny س (ۣ / ۜ) leads the eye.
        if (config.highlightSadSinCue && (surahNo to ayahNo) in setOf(2 to 245, 7 to 69)) {
            for (idx in clusters.indices) {
                if (clusters[idx].baseChar == SAD &&
                    ('\u06E3' in clusters[idx].marks || '\u06DC' in clusters[idx].marks)
                ) {
                    silentClusterIndices.add(idx)
                }
            }
        }

        // 7. Intra-word consonant merges (all 46 MSI occurrences):
        // - Idgham Kamil: دْ+تّ (اَرَدْتُّمْ), قْ+كّ (نَخْلُقْكُّمْ), كْ+كّ (يُدْرِكْكُّمُ), هْ+هّ (يُوَجِّهْهُّ)
        //   -> dim silent 1st letter & suppress Qalqalah.
        // - Idgham Naqis: طْ+تّ (بَسَطْتَّ, فَرَّطْتُّمْ, اَحَطْتُّ)
        //   -> keep heavy ط visible, suppress Qalqalah bounce, add hint.
        val suppressedQalqalahIndices = HashSet<Int>()
        for (idx in 0 until clusters.lastIndex) {
            val c = clusters[idx]
            val next = clusters[idx + 1]
            if (!c.hasSukun || !next.hasShadda) continue
            val isKamilMerge =
                (c.baseChar == DAL && next.baseChar == TA) ||
                        (c.baseChar == QAF && next.baseChar == KAF) ||
                        (c.baseChar == KAF && next.baseChar == KAF) ||
                        (c.baseChar == HEH && next.baseChar == HEH)
            val isNaqisMerge = c.baseChar == TTA && next.baseChar == TA
            if (isKamilMerge) {
                silentClusterIndices.add(idx)
                suppressedQalqalahIndices.add(idx)
                hints.add(
                    guidedHint(
                        "Idgham — merge silent letter smoothly into the next doubled letter",
                        "Idgham — huruf sukun dilebur sempurna ke huruf bertasydid berikutnya",
                    )
                )
            } else if (isNaqisMerge) {
                suppressedQalqalahIndices.add(idx)
                hints.add(
                    guidedHint(
                        "Idgham Naqis — blend heavy 'ṭ' into 't' without Qalqalah bounce",
                        "Idgham Naqis — leburkan 'ṭ' tebal ke 't' tanpa pantulan qalqalah",
                    )
                )
            }
        }

        // Emit SILENT_LETTER spans (inside Lafdzul Jalalah اللّٰه, keep للّٰه undimmed; optionally dim leading silent Alif)
        val isAllah = isLafdzulJalalah(clusters)
        for (idx in silentClusterIndices.sorted()) {
            val c = clusters[idx]
            if (isAllah) {
                if (config.dimLafdzulJalalahAlif && (c.baseChar == ALIF || c.baseChar == ALIF_WASLA)) {
                    spans.add(CharVisualSpan(c.baseIndex, c.endExclusive, CharVisualRole.SILENT_LETTER))
                }
            } else {
                spans.add(CharVisualSpan(c.baseIndex, c.endExclusive, CharVisualRole.SILENT_LETTER))
            }
        }

        // --- C. Ending Harakah on Mandatory Stops (Level 1 all stops & verse ends; Level 2 solid stops & verse ends) ---
        if (isStopAtEnd && clusters.isNotEmpty()) {
            val lastIdx = clusters.lastIndex
            val last = clusters[lastIdx]
            val prev = clusters.getOrNull(lastIdx - 1)

            // Check Tanwin Fathah (Mad Iwad): e.g. عَلِيْمًا or هُدًى
            val isTanwinFathahEnding = last.hasFathatan ||
                    (last.baseChar in setOf(ALIF, ALIF_MAKSURA) && last.isBareOrIqlabOnly && prev?.hasFathatan == true)

            when {
                isTanwinFathahEnding && last.baseChar != TA_MARBUTAH -> {
                    stopEnding = StopEndingTreatment.MAD_IWAD_TWO_BEAT
                    maddBadges.add(
                        MaddBadge(
                            label = "2",
                            isOptionalTwoBeat = false,
                            anchorCharIndex = last.baseIndex,
                            ruleLabel = guidedHint(
                                "Mad 'Iwad — stretch 2 beats ('aa') at stop",
                                "Mad Iwad — berhenti dibaca panjang 2 harakat ('aa')",
                            ),
                        )
                    )
                    hints.add(
                        guidedHint(
                            "Mad 'Iwad — fathatain stretches 2 beats when stopping",
                            "Mad Iwad — tanwin fathah saat berhenti dibaca panjang 2 harakat",
                        )
                    )
                }

                last.baseChar == TA_MARBUTAH -> {
                    stopEnding = StopEndingTreatment.TA_MARBUTAH_TO_HA
                    // Ultra-ghost dim ending harakah on ة (keep base letter Rasm intact; UI renders subtle هْ hint)
                    if (last.endExclusive > last.baseIndex + 1) {
                        spans.add(
                            CharVisualSpan(
                                startIndex = last.baseIndex + 1,
                                endIndexExclusive = last.endExclusive,
                                role = CharVisualRole.STOP_HARAKAH,
                            )
                        )
                    }
                    hints.add(
                        guidedHint(
                            "Ta Marbutah — pronounce as soft 'h' (هْ) when stopping",
                            "Ta Marbutah — saat berhenti dibaca seperti 'h' (هْ)",
                        )
                    )
                }

                last.hasShortVowel ||
                    last.hasInvertedDamma ||
                    last.hasSubscriptAlif ||
                    (isUthmaniEncoding && last.hasShilahSmallWawOrYeh) -> {
                    stopEnding = StopEndingTreatment.DROP_VOWEL_SUKUN
                    // Dim ONLY the ending harakah combining mark(s), keeping base letter & shaddah at full contrast
                    for (pos in (last.baseIndex + 1) until last.endExclusive) {
                        val m = text[pos]
                        val isStopMark = m in setOf(
                            FATHA, KASRA, DAMMA, KASRATAN, DAMMATAN, INVERTED_DAMMA, SUBSCRIPT_ALIF,
                        ) || (isUthmaniEncoding && m in setOf(UTHMANI_OPEN_DAMMATAN, SMALL_WAW, SMALL_YEH))
                        if (isStopMark) {
                            spans.add(CharVisualSpan(pos, pos + 1, CharVisualRole.STOP_HARAKAH))
                        }
                    }
                }
            }
        }

        // --- D. Madd Beat Markers (Hafs 'an 'Asim — Tariq Ash-Shatibiyyah Tawassut: 2, 4, 6) ---
        // Follows the primary (Muqaddam fil-Ada') lengths in Hafs 'an 'Asim via Tariq Ash-Shatibiyyah:
        //   - Mad Wajib Muttasil (4-5) -> 4, Mad Jaiz / Shilah Thawilah (4-5) -> 4,
        //   - Mad 'Aridh Lissukun & Mad Lin (2/4/6) -> 4, Mad Lazim, Mad Farq & 'Aīn in Muqatta'ah (4/6) -> 6,
        //   - Mad Thabi'i / Badal / Shilah Qashirah / 'Iwad -> 2.
        val maddCoveredClusters = HashSet<Int>()

        for (idx in clusters.indices) {
            val c = clusters[idx]
            val next = clusters.getOrNull(idx + 1)
            val prev = clusters.getOrNull(idx - 1)

            // 6-beat Mad Lazim / Mad Farq: SMALL_HIGH_MADDA (ۤ) followed by shaddah or sukun
            // (including Mad Farq where bare silent ا + ل sit before shaddah: 6:143-144 ءٰۤالذَّكَرَيْنِ,
            // 10:59 & 27:59 ءٰۤاللّٰهُ; plus 10:51 & 10:91 اٰۤلْـٰٔنَ), OR Muqatta'at (including 42:2 عۤسۤقۤ)
            if (c.hasMaddahWajibOrLazim) {
                val isMadFarq = (idx <= 1 && (surahNo to ayahNo) in setOf(
                    6 to 143, 6 to 144, 10 to 51, 10 to 59, 10 to 91, 27 to 59,
                ) && (c.baseChar == HAMZA || c.baseChar == ALIF))
                val nextSilentAlifLamBeforeShaddah = next != null &&
                        next.baseChar in setOf(ALIF, ALIF_WASLA) && next.isBare &&
                        clusters.getOrNull(idx + 2)?.let { it.baseChar == LAM && it.isBare } == true &&
                        clusters.getOrNull(idx + 3)?.hasShadda == true
                val nextBareLamBeforeShaddah = next != null &&
                        next.baseChar == LAM && next.isBare &&
                        clusters.getOrNull(idx + 2)?.hasShadda == true
                val isLazim = isMadFarq ||
                        nextSilentAlifLamBeforeShaddah ||
                        nextBareLamBeforeShaddah ||
                        (next != null && (next.hasShadda || next.hasSukun)) ||
                        (c.hasShadda) ||
                        ((ayahNo == 1 || (surahNo == 42 && ayahNo == 2)) && clusters.all { !it.hasShortVowel })
                if (isLazim) {
                    val lazimLabel = if (isMadFarq) {
                        guidedHint(
                            "Mad Farq (Mad Lazim) — stretch 6 beats (Hafs primary reading)",
                            "Mad Farq (Mad Lazim) — panjangkan 6 harakat (riwayat Hafs)",
                        )
                    } else {
                        guidedHint(
                            "Mad Lazim — stretch 6 beats",
                            "Mad Lazim — panjangkan 6 harakat",
                        )
                    }
                    maddBadges.add(
                        MaddBadge(
                            label = "6",
                            isOptionalTwoBeat = false,
                            anchorCharIndex = c.baseIndex,
                            ruleLabel = lazimLabel,
                        )
                    )
                    spans.add(CharVisualSpan(c.baseIndex, c.endExclusive, CharVisualRole.MADD6_WAVE))
                    maddCoveredClusters.add(idx)
                    hints.add(lazimLabel)
                } else if (isUthmaniEncoding && (
                        (c.baseChar == HEH && c.hasShilahSmallWawOrYeh) ||
                            outgoingLink == CrossWordLinkType.MAD_SHILAH_THAWILAH ||
                            outgoingLink == CrossWordLinkType.MAD_JAIZ_MUNFASIL ||
                            idx == clusters.lastIndex ||
                            (idx == clusters.lastIndex - 1 && clusters.last().baseChar == ALIF && clusters.last().isBare)
                        )
                ) {
                    maddBadges.add(
                        MaddBadge(
                            label = "4",
                            isOptionalTwoBeat = false,
                            anchorCharIndex = c.baseIndex,
                            ruleLabel = if (c.baseChar == HEH) {
                                guidedHint(
                                    "Mad Shilah Thawilah — stretch 4 beats",
                                    "Mad Shilah Thawilah — panjangkan 4 harakat",
                                )
                            } else {
                                guidedHint(
                                    "Mad Jaiz Munfasil — stretch 4 beats",
                                    "Mad Jaiz Munfasil — panjangkan 4 harakat",
                                )
                            },
                            hasWavyMaddSign = true,
                        )
                    )
                    maddCoveredClusters.add(idx)
                } else {
                    maddBadges.add(
                        MaddBadge(
                            label = "4",
                            isOptionalTwoBeat = false,
                            anchorCharIndex = c.baseIndex,
                            ruleLabel = guidedHint(
                                "Mad Wajib Muttasil — stretch 4 beats",
                                "Mad Wajib Muttasil — panjangkan 4 harakat",
                            ),
                            hasWavyMaddSign = true,
                        )
                    )
                    maddCoveredClusters.add(idx)
                    hints.add(
                        guidedHint(
                            "Mad Wajib — stretch 4 beats",
                            "Mad Wajib — panjangkan 4 harakat",
                        )
                    )
                }
                continue
            }

            // 4-beat Mad Jaiz Munfasil / Mad Shilah Thawilah (ٓ U+0653)
            if (c.hasMaddahJaiz) {
                maddBadges.add(
                    MaddBadge(
                        label = "4",
                        isOptionalTwoBeat = false,
                        anchorCharIndex = c.baseIndex,
                        ruleLabel = if (c.baseChar == HEH) {
                            guidedHint(
                                "Mad Shilah Thawilah — stretch 4 beats",
                                "Mad Shilah Thawilah — panjangkan 4 harakat",
                            )
                        } else {
                            guidedHint(
                                "Mad Jaiz Munfasil — stretch 4 beats",
                                "Mad Jaiz Munfasil — panjangkan 4 harakat",
                            )
                        },
                        hasWavyMaddSign = true,
                    )
                )
                maddCoveredClusters.add(idx)
                continue
            }

            // 2-beat Mad Thabi'i / Mad Badal / Mad Shilah Qashirah / 4-beat Mad 'Aridh & Mad Lin at stops
            if (idx in silentClusterIndices || idx == droppedTrailingLongVowelIdx || idx in maddCoveredClusters) {
                continue
            }

            val isDaggerAlifMadd = c.hasDaggerAlif && !(next != null && next.hasMaddahWajibOrLazim) && !c.hasMaddahJaiz
            val isAlifMadd = c.baseChar == ALIF &&
                    (c.isBare || (c.hasSifrMustathil && isStopAtEnd)) &&
                    prev != null && prev.hasFatha && !prev.hasMaddahJaiz
            val isYehMadd = c.baseChar == YEH && (c.hasSukun || c.isBare) && prev != null && prev.hasKasra
            val isWawMadd = c.baseChar == WAW && (c.hasSukun || c.isBare) && prev != null && prev.hasDamma
            val isShilahQashirah = c.baseChar == HEH &&
                    (c.hasInvertedDamma || c.hasSubscriptAlif || (isUthmaniEncoding && c.hasShilahSmallWawOrYeh)) &&
                    !isStopAtEnd &&
                    !c.hasMaddahJaiz
            val isLinDiphthong = (c.baseChar == YEH || c.baseChar == WAW) &&
                    (c.hasSukun || c.isBare) &&
                    prev != null &&
                    prev.hasFatha

            val isPenultimateBeforeStop = isStopAtEnd &&
                    stopEnding != StopEndingTreatment.MAD_IWAD_TWO_BEAT &&
                    idx == clusters.lastIndex - 1 &&
                    clusters.last().baseChar != TA_MARBUTAH

            // Non-obvious 4-beat Madd at stops (no wavy sign): Mad 'Aridh Lissukun & Mad Lin
            if (isPenultimateBeforeStop && (isDaggerAlifMadd || isAlifMadd || isYehMadd || isWawMadd)) {
                maddBadges.add(
                    MaddBadge(
                        label = "4",
                        isOptionalTwoBeat = false,
                        anchorCharIndex = c.baseIndex,
                        ruleLabel = guidedHint(
                            "Mad 'Aridh Lissukun — stretch 4 beats when stopping",
                            "Mad 'Aridh Lissukun — panjangkan 4 harakat saat berhenti",
                        ),
                        hasWavyMaddSign = false,
                    )
                )
                maddCoveredClusters.add(idx)
                hints.add(
                    guidedHint(
                        "Mad 'Aridh Lissukun — stretch 4 beats when stopping",
                        "Mad 'Aridh Lissukun — panjangkan 4 harakat saat berhenti",
                    )
                )
                continue
            }

            if (isPenultimateBeforeStop && isLinDiphthong) {
                maddBadges.add(
                    MaddBadge(
                        label = "4",
                        isOptionalTwoBeat = false,
                        anchorCharIndex = c.baseIndex,
                        ruleLabel = guidedHint(
                            "Mad Lin — gently stretch 4 beats when stopping",
                            "Mad Lin — panjangkan lembut 4 harakat saat berhenti",
                        ),
                        hasWavyMaddSign = false,
                    )
                )
                maddCoveredClusters.add(idx)
                hints.add(
                    guidedHint(
                        "Mad Lin — gently stretch 4 beats when stopping",
                        "Mad Lin — panjangkan lembut 4 harakat saat berhenti",
                    )
                )
                continue
            }

            if (isDaggerAlifMadd || isAlifMadd || isYehMadd || isWawMadd || isShilahQashirah) {
                // Exclude if immediately followed by a dropped Hamzatul Wasl inside same word (rare) or shaddah
                if (next != null && next.hasShadda && !isDaggerAlifMadd) continue
                maddBadges.add(
                    MaddBadge(
                        label = "2",
                        isOptionalTwoBeat = true,
                        anchorCharIndex = c.baseIndex,
                        ruleLabel = guidedHint(
                            "Mad Thabi'i — stretch 2 beats",
                            "Mad Thabi'i — panjangkan 2 harakat",
                        ),
                    )
                )
            }
        }

        // --- E. Optional Soft Blue Accent: Ghunnah / Ikhfa / Idgham Bighunnah / Iqlab ---
        for (idx in clusters.indices) {
            val c = clusters[idx]
            val next = clusters.getOrNull(idx + 1)

            // Ghunnah Musyaddadah (نّ or مّ)
            if ((c.baseChar == NUN || c.baseChar == MIM) && c.hasShadda) {
                hasGhunnah = true
                spans.add(CharVisualSpan(c.baseIndex, c.endExclusive, CharVisualRole.GHUNNAH_ACCENT))
            }

            // Intra-word Nun Sukun + Ikhfa / Iqlab (e.g. اَنْزَلَ, يُنْفِقُوْنَ, مِنْكُمْ, اَنْۢبِئْهُمْ)
            if (c.baseChar == NUN && (c.hasSukun || c.isBare || c.hasIqlabMeem) && next != null) {
                if (c.hasIqlabMeem || next.baseChar == BA) {
                    hasGhunnah = true
                    hasIqlab = true
                    if (idx !in silentClusterIndices) {
                        spans.add(CharVisualSpan(c.baseIndex, c.endExclusive, CharVisualRole.GHUNNAH_ACCENT))
                    }
                    hints.add(
                        guidedHint(
                            "Iqlab — turn 'n' into 'm' (close lips) and hum 2 beats",
                            "Iqlab — bunyi 'n' berubah menjadi 'm' (rapatkan bibir) dengung 2 harakat",
                        )
                    )
                } else if (next.baseChar in IKHFA_LETTERS) {
                    hasGhunnah = true
                    spans.add(CharVisualSpan(c.baseIndex, c.endExclusive, CharVisualRole.GHUNNAH_ACCENT))
                    hints.add(
                        guidedHint(
                            "Ikhfa — conceal nun with a 2-beat nasal hum",
                            "Ikhfa — samarkan bunyi nun dengan dengung 2 harakat",
                        )
                    )
                }
            }
        }

        // Cross-word Ghunnah accent on outgoing trigger letter
        if (outgoingLink == CrossWordLinkType.IQLAB) {
            hasIqlab = true
        }
        if (outgoingLink in setOf(
                CrossWordLinkType.IDGHAM_BIGHUNNAH,
                CrossWordLinkType.IQLAB,
                CrossWordLinkType.IKHFA,
                CrossWordLinkType.IDGHAM_MIMI,
                CrossWordLinkType.IKHFA_SYAFAWI,
            ) && clusters.isNotEmpty()
        ) {
            hasGhunnah = true
            val trailingCarrierAlif = clusters.last().baseChar in setOf(ALIF, ALIF_MAKSURA) &&
                    clusters.last().isBareOrIqlabOnly &&
                    clusters.size >= 2
            val targetIdx = if (trailingCarrierAlif) clusters.lastIndex - 1 else clusters.lastIndex
            val suppressIqlabBaseAccent = outgoingLink == CrossWordLinkType.IQLAB &&
                    config.dimIqlabSilentNun &&
                    hasNativeIqlabMeemInWord
            if (targetIdx !in silentClusterIndices && !suppressIqlabBaseAccent) {
                val c = clusters[targetIdx]
                val endIdx = if (trailingCarrierAlif && clusters.last().hasIqlabMeem) {
                    clusters.last().endExclusive
                } else {
                    c.endExclusive
                }
                spans.add(CharVisualSpan(c.baseIndex, endIdx, CharVisualRole.GHUNNAH_ACCENT))
            }
        }
        // Incoming Ghunnah accent on receiving letter (for Idgham Bighunnah / Idgham Mimi)
        if (incomingLink in setOf(
                CrossWordLinkType.IDGHAM_BIGHUNNAH,
                CrossWordLinkType.IDGHAM_MIMI,
            ) && clusters.isNotEmpty()
        ) {
            hasGhunnah = true
            val first = clusters.first()
            spans.add(CharVisualSpan(first.baseIndex, first.endExclusive, CharVisualRole.GHUNNAH_ACCENT))
        }

        // --- F. Optional Micro-Dot: Qalqalah (ق ط ب ج د with sukun or at stop) ---
        for (idx in clusters.indices) {
            val c = clusters[idx]
            if (idx in silentClusterIndices || idx in suppressedQalqalahIndices) continue
            val isQalqalahSukun = c.baseChar in QALQALAH_LETTERS && c.hasSukun
            val isQalqalahKubra = isStopAtEnd && idx == clusters.lastIndex && c.baseChar in QALQALAH_LETTERS
            if (isQalqalahSukun || isQalqalahKubra) {
                hasQalqalah = true
                spans.add(CharVisualSpan(c.baseIndex, c.endExclusive, CharVisualRole.QALQALAH))
            }
        }

        // --- G. Partial Tanwin Dimming (dim 2nd line of silent tanwin -> looks like single harakah) ---
        val partialTanwinDim = detectPartialTanwinDim(
            text = text,
            clusters = clusters,
            stopEnding = stopEnding,
            outgoingLink = outgoingLink,
            isUthmaniEncoding = isUthmaniEncoding,
        )

        return GuidedWord(
            surahNo = surahNo,
            ayahNo = ayahNo,
            wordIndexInAyah = wordIndex,
            displayText = text,
            nativeTrailingWaqaf = token.nativeWaqaf,
            spans = spans,
            maddBadges = maddBadges,
            ghostStartVowel = ghostStartVowel,
            stopEnding = stopEnding,
            trailingWaqaf = token.trailingWaqaf,
            waqafDisplay = waqafDisplay,
            muanaqahIndex = token.muanaqahIndex,
            hasLeadingSaktah = token.leadingSaktah,
            isVerseEnd = isVerseEnd,
            hasQalqalah = hasQalqalah,
            hasGhunnah = hasGhunnah,
            hasIqlab = hasIqlab,
            hasMidVerseNunWiqayah = hasMidVerseNunWiqayah,
            gharibBadge = gharibNote?.badgeEn,
            gharibBadgeId = gharibNote?.badgeId,
            partialTanwinDim = partialTanwinDim,
            wordHints = hints.distinct(),
            isUthmaniEncoding = isUthmaniEncoding,
        )
    }

    private fun isLafdzulJalalah(clusters: List<LetterCluster>): Boolean {
        if (clusters.size < 3) return false
        val start = when {
            clusters.size >= 5 &&
                clusters[0].baseChar in setOf(WAW, FA, ALIF) &&
                clusters[1].baseChar in setOf(BA, TA) &&
                clusters[2].baseChar in setOf(ALIF, ALIF_WASLA) -> 2
            clusters.size >= 4 &&
                clusters[0].baseChar in setOf(WAW, FA, BA, TA, LAM, HAMZA) &&
                clusters[1].baseChar in setOf(ALIF, ALIF_WASLA) -> 1
            else -> 0
        }
        val bases = clusters.subList(start, clusters.size).map { it.baseChar }
        return bases == listOf(ALIF, LAM, LAM, HEH) ||
                bases == listOf(ALIF_WASLA, LAM, LAM, HEH) ||
                bases == listOf(LAM, LAM, HEH) ||
                bases == listOf(ALIF, LAM, LAM, HEH, MIM) ||
                bases == listOf(ALIF_WASLA, LAM, LAM, HEH, MIM)
    }

    private fun detectPartialTanwinDim(
        text: String,
        clusters: List<LetterCluster>,
        stopEnding: StopEndingTreatment,
        outgoingLink: CrossWordLinkType?,
        isUthmaniEncoding: Boolean = false,
    ): PartialTanwinDim? {
        if (clusters.isEmpty()) return null

        val reason = when {
            stopEnding == StopEndingTreatment.MAD_IWAD_TWO_BEAT -> TanwinDimReason.MAD_IWAD
            outgoingLink == CrossWordLinkType.IDGHAM_BIGHUNNAH ||
                    outgoingLink == CrossWordLinkType.IDGHAM_BILAGHUNNAH -> TanwinDimReason.IDGHAM
            outgoingLink == CrossWordLinkType.NUN_WIQAYAH -> TanwinDimReason.NUN_WIQAYAH
            outgoingLink == CrossWordLinkType.IQLAB -> TanwinDimReason.IQLAB
            else -> null
        } ?: return null

        val last = clusters.last()
        val prev = clusters.getOrNull(clusters.lastIndex - 1)
        val tanwinCluster = when {
            last.hasTanwin -> last
            last.baseChar in setOf(ALIF, ALIF_MAKSURA) && last.isBareOrIqlabOnly && prev?.hasTanwin == true -> prev
            else -> null
        } ?: return null

        for (pos in (tanwinCluster.baseIndex + 1) until tanwinCluster.endExclusive) {
            val replacement = when (text[pos]) {
                FATHATAN -> FATHA
                KASRATAN -> KASRA
                DAMMATAN -> DAMMA
                INVERTED_DAMMA -> if (isUthmaniEncoding) FATHA else null
                SUBSCRIPT_ALIF -> if (isUthmaniEncoding) KASRA else null
                UTHMANI_OPEN_DAMMATAN -> if (isUthmaniEncoding) DAMMA else null
                else -> null
            }
            if (replacement != null) {
                return PartialTanwinDim(
                    clusterBaseIndex = tanwinCluster.baseIndex,
                    clusterEndExclusive = tanwinCluster.endExclusive,
                    tanwinCharIndex = pos,
                    replacementSingleVowel = replacement,
                    reason = reason,
                )
            }
        }
        return null
    }
}
