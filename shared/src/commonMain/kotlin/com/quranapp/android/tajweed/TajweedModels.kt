package com.quranapp.android.tajweed

import com.quranapp.android.locale.appLocale

internal fun isIndonesianLocale(): Boolean {
    val lang = runCatching { appLocale().language }.getOrDefault("en")
    return lang == "id" || lang == "in"
}

enum class TajweedCategory(
    val id: String,
    val titleEn: String,
    val titleId: String,
    val shortTitleEn: String,
    val shortTitleId: String,
    val subtitleEn: String,
    val subtitleId: String,
    val arabicLabel: String,
) {
    NUN_SUKUN_TANWIN(
        id = "nun_sukun",
        titleEn = "Nun Sukun & Tanwin",
        titleId = "Nun Sukun & Tanwin",
        shortTitleEn = "Nun & Tanwin",
        shortTitleId = "Nun & Tanwin",
        subtitleEn = "Rules when نْ or tanwin meets Arabic letters",
        subtitleId = "Hukum bacaan saat نْ atau tanwin bertemu huruf hijaiyah",
        arabicLabel = "أَحْكَامُ النُّوْنِ السَّاكِنَةِ",
    ),
    MIM_SUKUN_GHUNNAH(
        id = "mim_sukun",
        titleEn = "Mim Sukun & Ghunnah",
        titleId = "Mim Sukun & Ghunnah",
        shortTitleEn = "Mim & Ghunnah",
        shortTitleId = "Mim & Ghunnah",
        subtitleEn = "Rules for مْ and nasal hum on نّ and مّ",
        subtitleId = "Hukum bacaan مْ serta dengung pada نّ dan مّ",
        arabicLabel = "أَحْكَامُ الْمِيْمِ وَالْغُنَّةِ",
    ),
    QALQALAH(
        id = "qalqalah",
        titleEn = "Qalqalah (Bounce)",
        titleId = "Qalqalah (Pantulan)",
        shortTitleEn = "Qalqalah",
        shortTitleId = "Qalqalah",
        subtitleEn = "Light & strong echoing bounce on ق ط ب ج د",
        subtitleId = "Bunyi pantulan ringan & kuat pada huruf ق ط ب ج د",
        arabicLabel = "الْقَلْقَلَةُ",
    ),
    MADD(
        id = "madd",
        titleEn = "Madd (Elongation)",
        titleId = "Mad (Panjang Bacaan)",
        shortTitleEn = "Madd",
        shortTitleId = "Mad",
        subtitleEn = "When to stretch vowels for 2, 4, or 6 beats",
        subtitleId = "Kapan memanjangkan bacaan 2, 4, atau 6 harakat",
        arabicLabel = "أَحْكَامُ الْمَدِّ",
    ),
    WAQAF_STOP(
        id = "waqaf",
        titleEn = "Waqaf & Stopping",
        titleId = "Waqaf & Cara Berhenti",
        shortTitleEn = "Waqaf",
        shortTitleId = "Waqaf",
        subtitleEn = "Stop signs in Mushaf Standar Indonesia & word endings",
        subtitleId = "Tanda berhenti di Mushaf Standar Indonesia & akhir kata",
        arabicLabel = "الْوَقْفُ وَالِابْتِدَاءُ",
    ),
    SAMBUNG_SENYAP(
        id = "sambung",
        titleEn = "Connecting & Silent Letters",
        titleId = "Sambung & Huruf Senyap",
        shortTitleEn = "Silent & Wasl",
        shortTitleId = "Sambung",
        subtitleEn = "Hamzatul Wasl, Alif Lam, Nun Wiqayah, and silent letters",
        subtitleId = "Hamzatul Wasl, Alif Lam, Nun Wiqayah, dan huruf tidak dibaca",
        arabicLabel = "الْوَصْلُ وَالْحُرُوْفُ الصَّامِتَةُ",
    ),
    TAFKHIM_TARQIQ(
        id = "tafkhim_tarqiq",
        titleEn = "Tafkhim & Tarqiq (Heavy & Light)",
        titleId = "Tafkhim & Tarqiq (Tebal & Tipis)",
        shortTitleEn = "Heavy & Light",
        shortTitleId = "Tebal & Tipis",
        subtitleEn = "Heavy vs. light pronunciation for emphatic letters, اللّٰه, and ر",
        subtitleId = "Bacaan tebal vs tipis pada huruf isti'la, اللّٰه, dan huruf ر",
        arabicLabel = "التَّفْخِيْمُ وَالتَّرْقِيْقُ",
    );

    val title: String get() = localizedTitle(isIndonesianLocale())
    val shortTitle: String get() = localizedShortTitle(isIndonesianLocale())
    val subtitle: String get() = localizedSubtitle(isIndonesianLocale())

    fun localizedTitle(isIndonesian: Boolean): String = if (isIndonesian) titleId else titleEn
    fun localizedShortTitle(isIndonesian: Boolean): String = if (isIndonesian) shortTitleId else shortTitleEn
    fun localizedSubtitle(isIndonesian: Boolean): String = if (isIndonesian) subtitleId else subtitleEn

    companion object {
        fun fromId(id: String?): TajweedCategory? = entries.firstOrNull { it.id == id }
    }
}

enum class TajweedVisualCueType(
    val legendLabelEn: String,
    val legendLabelId: String,
) {
    GHUNNAH_BLUE("Ghunnah Accent (Nasal Hum)", "Aksen Ghunnah (Dengung)"),
    QALQALAH_TEAL("Qalqalah Accent (Bounce)", "Aksen Qalqalah (Pantulan)"),
    MADD_BADGE("Madd Wave Accent (6 Beats)", "Aksen Gelombang Mad (6 Harakat)"),
    SILENT_DIM("Dimmed Letter (Not Pronounced)", "Huruf Redup (Tidak Dibaca)"),
    STOP_DIVIDER("Pause Symbol (⏸) / Dimmed Ending", "Tanda Jeda (⏸) / Harakat Redup"),
    GHOST_VOWEL("Helper Start Vowel (َ / ِ / ُ)", "Harakat Bantu Awal (َ / ِ / ُ)"),
    CHUNK_LINK("Grouped in One Phonetic Pill", "Digabung dalam Satu Kotak"),
    CLEAR_NONE("Read Clearly (No Nasal Hum)", "Dibaca Jelas (Tanpa Dengung)"),
    NATURAL_ARTICULATION("No Extra Color (Mouth Shape Cue)", "Tanpa Warna Khusus (Posisi Lidah)");

    val legendLabel: String get() = localizedLegendLabel(isIndonesianLocale())
    fun localizedLegendLabel(isIndonesian: Boolean): String = if (isIndonesian) legendLabelId else legendLabelEn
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
