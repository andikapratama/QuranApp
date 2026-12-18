package com.quranapp.android.tajweed

enum class TajweedCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val arabicLabel: String,
) {
    NUN_SUKUN_TANWIN(
        id = "nun_sukun",
        title = "Nun Sukun & Tanwin",
        shortTitle = "Nun & Tanwin",
        subtitle = "Hukum bacaan saat نْ atau tanwin bertemu huruf hijaiyah",
        arabicLabel = "أَحْكَامُ النُّوْنِ السَّاكِنَةِ",
    ),
    MIM_SUKUN_GHUNNAH(
        id = "mim_sukun",
        title = "Mim Sukun & Ghunnah",
        shortTitle = "Mim & Ghunnah",
        subtitle = "Hukum bacaan مْ serta dengung pada نّ dan مّ",
        arabicLabel = "أَحْكَامُ الْمِيْمِ وَالْغُنَّةِ",
    ),
    QALQALAH(
        id = "qalqalah",
        title = "Qalqalah (Pantulan)",
        shortTitle = "Qalqalah",
        subtitle = "Bunyi pantulan ringan & kuat pada huruf ق ط ب ج د",
        arabicLabel = "الْقَلْقَلَةُ",
    ),
    MADD(
        id = "madd",
        title = "Mad (Panjang Bacaan)",
        shortTitle = "Mad",
        subtitle = "Kapan memanjangkan bacaan 2, 4, atau 6 harakat",
        arabicLabel = "أَحْكَامُ الْمَدِّ",
    ),
    WAQAF_STOP(
        id = "waqaf",
        title = "Waqaf & Cara Berhenti",
        shortTitle = "Waqaf",
        subtitle = "Tanda berhenti di Mushaf Standar Indonesia & akhir kata",
        arabicLabel = "الْوَقْفُ وَالِابْتِدَاءُ",
    ),
    SAMBUNG_SENYAP(
        id = "sambung",
        title = "Sambung & Huruf Senyap",
        shortTitle = "Sambung",
        subtitle = "Hamzatul Wasl, Alif Lam, Nun Wiqayah, dan huruf tidak dibaca",
        arabicLabel = "الْوَصْلُ وَالْحُرُوْفُ الصَّامِتَةُ",
    );

    companion object {
        fun fromId(id: String?): TajweedCategory? = entries.firstOrNull { it.id == id }
    }
}

enum class TajweedVisualCueType(val legendLabel: String) {
    GHUNNAH_BLUE("Biru Lembut (Dengung)"),
    QALQALAH_TEAL("Teal (Pantulan)"),
    MADD_BADGE("Angka 2 / 4 / 6 di Atas Kata"),
    SILENT_DIM("Huruf Redup (Tidak Dibaca)"),
    STOP_DIVIDER("Garis Berhenti / Harakah Redup"),
    GHOST_VOWEL("Vokal Awal Kecil (a / i / u)"),
    CHUNK_LINK("Digabung dalam Satu Kotak"),
    CLEAR_NONE("Dibaca Jelas (Tanpa Dengung)"),
}

data class TajweedExampleRef(
    val surahNo: Int,
    val ayahNo: Int,
    val surahName: String,
    /**
     * Exact word indices (0-based in MSI ayah) to display as the focused snippet.
     * Null means display the entire short ayah.
     */
    val wordRange: IntRange? = null,
    val transliteration: String,
    val explanation: String,
)

data class TajweedLesson(
    val id: String,
    val category: TajweedCategory,
    val title: String,
    val arabicTitle: String,
    val shortSummary: String,
    val howToRead: String,
    val guidedCueNote: String,
    val visualCue: TajweedVisualCueType,
    val letters: List<String> = emptyList(),
    val beatCount: String? = null,
    val commonMistake: String? = null,
    val examples: List<TajweedExampleRef>,
)

data class TajweedQuizQuestion(
    val id: String,
    val correctLesson: TajweedLesson,
    val example: TajweedExampleRef,
    val options: List<TajweedLesson>,
)
