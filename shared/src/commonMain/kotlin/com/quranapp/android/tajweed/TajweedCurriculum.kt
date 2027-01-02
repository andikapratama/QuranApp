package com.quranapp.android.tajweed

import com.quranapp.android.reader.guided.CrossWordLinkType
import com.quranapp.android.reader.guided.GuidedChunk
import com.quranapp.android.reader.guided.StopEndingTreatment
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import kotlin.random.Random

object TajweedCurriculum {

    val lessons: List<TajweedLesson> = listOf(
        // ============================================================
        // 1. NUN SUKUN & TANWIN
        // ============================================================
        TajweedLesson(
            id = "idzhar_halqi",
            category = TajweedCategory.NUN_SUKUN_TANWIN,
            title = "Idzhar Halqi",
            arabicTitle = "إِظْهَار حَلْقِي",
            shortSummary = "Baca bunyi nun sukun / tanwin dengan jelas, pendek, dan tanpa dengung.",
            howToRead = "Ketika nun sukun (\u2067نْ\u2069) atau tanwin (\u2067ـً / ـٍ / ـٌ\u2069) bertemu salah satu dari 6 huruf tenggorokan, ucapkan bunyi 'n' dengan tegas lalu langsung lanjut ke huruf berikutnya tanpa ditahan.",
            guidedCueNote = "Tidak diberi warna biru dengung — dibaca natural dan jelas seperti biasa.",
            visualCue = TajweedVisualCueType.CLEAR_NONE,
            letters = listOf("أ", "ه", "ع", "ح", "غ", "خ"),
            beatCount = "1 ketukan (jelas)",
            commonMistake = "Jangan menahan bunyi 'n' terlalu lama atau memantulkannya sebelum huruf berikutnya.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 7,
                    surahName = "Al-Fatihah",
                    wordRange = 2..3,
                    transliteration = "an'amta 'alaihim",
                    explanation = "نْ bertemu ع pada اَنْعَمْتَ — bunyi 'n' dibaca jelas dan pendek.",
                ),
                TajweedExampleRef(
                    surahNo = 108,
                    ayahNo = 2,
                    surahName = "Al-Kautsar",
                    wordRange = 2..2,
                    transliteration = "wanhar",
                    explanation = "نْ bertemu ح pada وَانْحَرْ — bunyi 'n' terdengar tegas tanpa dengung.",
                ),
                TajweedExampleRef(
                    surahNo = 112,
                    ayahNo = 4,
                    surahName = "Al-Ikhlas",
                    wordRange = 3..4,
                    transliteration = "kufuwan ahad",
                    explanation = "Tanwin (ـً) pada كُفُوًا bertemu اَ — dibaca jelas 'kufuwan ahad'.",
                ),
            ),
        ),
        TajweedLesson(
            id = "idgham_bighunnah",
            category = TajweedCategory.NUN_SUKUN_TANWIN,
            title = "Idgham Bighunnah",
            arabicTitle = "إِدْغَام بِغُنَّة",
            shortSummary = "Lebur bunyi nun / tanwin ke huruf berikutnya disertai dengung 2 harakat.",
            howToRead = "Saat نْ atau tanwin bertemu ي ن م و di kata berikutnya, bunyi 'n' dilebur masuk ke huruf setelahnya sambil ditahan berdengung lembut melalui hidung selama 2 harakat.",
            guidedCueNote = "Kedua kata digabung dalam satu kotak chunk dengan aksen biru lembut pada titik dengungnya.",
            visualCue = TajweedVisualCueType.GHUNNAH_BLUE,
            letters = listOf("ي", "ن", "م", "و"),
            beatCount = "2 harakat dengung",
            commonMistake = "Jangan memutus bacaan di antara dua kata ini; baca menyambung dalam satu aliran.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 111,
                    ayahNo = 1,
                    surahName = "Al-Lahab",
                    wordRange = 3..4,
                    transliteration = "lahabiw-watabb",
                    explanation = "Tanwin pada لَهَبٍ bertemu وَّ — lebur jadi 'lahabiw-watabb' dengan dengung.",
                ),
                TajweedExampleRef(
                    surahNo = 111,
                    ayahNo = 5,
                    surahName = "Al-Lahab",
                    wordRange = 2..4,
                    transliteration = "hablum mim-masad",
                    explanation = "Tanwin حَبْلٌ bertemu مّ dan نْ pada مِنْ bertemu مَّ — keduanya lebur berdengung.",
                ),
                TajweedExampleRef(
                    surahNo = 97,
                    ayahNo = 3,
                    surahName = "Al-Qadr",
                    wordRange = 2..3,
                    transliteration = "khairum min",
                    explanation = "Tanwin خَيْرٌ bertemu مِّ — bunyi 'n' melebur ke huruf mim selama 2 harakat.",
                ),
            ),
        ),
        TajweedLesson(
            id = "idgham_bilaghunnah",
            category = TajweedCategory.NUN_SUKUN_TANWIN,
            title = "Idgham Bilaghunnah",
            arabicTitle = "إِدْغَام بِلَا غُنَّة",
            shortSummary = "Lebur sempurna ke huruf ل atau ر tanpa dengung sama sekali.",
            howToRead = "Ketika نْ atau tanwin bertemu ل atau ر, bunyi 'n' hilang sepenuhnya dan langsung ditekan masuk ke huruf ل atau ر tanpa dengung hidung.",
            guidedCueNote = "Kata digabung dalam satu kotak chunk dan huruf nun yang lebur diredupkan agar mudah dibaca langsung.",
            visualCue = TajweedVisualCueType.SILENT_DIM,
            letters = listOf("ل", "ر"),
            beatCount = "Tanpa dengung",
            commonMistake = "Sering keliru masih mendengungkan bunyi 'n'. Pastikan langsung masuk ke 'l' atau 'r'.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 104,
                    ayahNo = 1,
                    surahName = "Al-Humazah",
                    wordRange = 0..1,
                    transliteration = "wailul likulli",
                    explanation = "Tanwin pada وَيْلٌ bertemu لِّ — langsung dibaca 'wailul-likulli' tanpa dengung.",
                ),
                TajweedExampleRef(
                    surahNo = 2,
                    ayahNo = 2,
                    surahName = "Al-Baqarah",
                    wordRange = 5..6,
                    transliteration = "hudal lil-muttaqin",
                    explanation = "Tanwin pada هُدًى bertemu لِّ — lebur langsung menjadi 'hudal-lilmuttaqin'.",
                ),
                TajweedExampleRef(
                    surahNo = 112,
                    ayahNo = 4,
                    surahName = "Al-Ikhlas",
                    wordRange = 1..2,
                    transliteration = "yakul lahu",
                    explanation = "نْ pada يَكُنْ bertemu لَّ — bunyi nun gugur, langsung masuk ke lam: 'yakul-lahu'.",
                ),
            ),
        ),
        TajweedLesson(
            id = "iqlab",
            category = TajweedCategory.NUN_SUKUN_TANWIN,
            title = "Iqlab",
            arabicTitle = "إِقْلَاب",
            shortSummary = "Ubah bunyi nun sukun / tanwin menjadi bunyi mim berdengung sebelum huruf ب.",
            howToRead = "Setiap kali نْ atau tanwin bertemu huruf ب (di Mushaf Standar Indonesia ditandai huruf mim kecil ۢ), ubah bunyi 'n' menjadi 'm' lembut sambil berdengung 2 harakat lalu ucapkan 'b'.",
            guidedCueNote = "Ditandai aksen biru dengung pada titik mim kecil (ۢ) dan disatukan dalam satu kotak chunk.",
            visualCue = TajweedVisualCueType.GHUNNAH_BLUE,
            letters = listOf("ب", "ۢ"),
            beatCount = "2 harakat dengung",
            commonMistake = "Jangan merapatkan bibir terlalu keras saat mengucapkan 'm'; sentuhkan bibir secara ringan.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 104,
                    ayahNo = 4,
                    surahName = "Al-Humazah",
                    wordRange = 1..1,
                    transliteration = "layumbadzanna",
                    explanation = "نْ bertemu ب di dalam kata لَيُنْۢبَذَنَّ — dibaca 'layumbadzanna' dengan dengung.",
                ),
                TajweedExampleRef(
                    surahNo = 2,
                    ayahNo = 18,
                    surahName = "Al-Baqarah",
                    wordRange = 0..1,
                    transliteration = "shummum bukmun",
                    explanation = "Tanwin صُمٌّ ۢ bertemu بُ — berubah menjadi bunyi 'm' berdengung sebelum 'bukmun'.",
                ),
                TajweedExampleRef(
                    surahNo = 36,
                    ayahNo = 52,
                    surahName = "Yasin",
                    wordRange = 2..3,
                    transliteration = "mam ba'atsana",
                    explanation = "نْ pada مَنْۢ bertemu بَ — dibaca 'mam ba'atsana' dengan dengung lembut.",
                ),
            ),
        ),
        TajweedLesson(
            id = "ikhfa_haqiqi",
            category = TajweedCategory.NUN_SUKUN_TANWIN,
            title = "Ikhfa Haqiqi",
            arabicTitle = "إِخْفَاء حَقِيْقِي",
            shortSummary = "Samarkan bunyi nun / tanwin (antara jelas dan lebur) dengan dengung 2 harakat.",
            howToRead = "Saat نْ atau tanwin bertemu salah satu dari 15 huruf ikhfa, tahan bunyi dengung dari hidung selama 2 harakat sambil menyiapkan posisi lidah menuju huruf berikutnya.",
            guidedCueNote = "Ditandai aksen biru dengung dan (jika lintas kata) digabung dalam satu kotak chunk.",
            visualCue = TajweedVisualCueType.GHUNNAH_BLUE,
            letters = listOf("ت", "ث", "ج", "د", "ذ", "ز", "س", "ش", "ص", "ض", "ط", "ظ", "ف", "ق", "ك"),
            beatCount = "2 harakat dengung",
            commonMistake = "Bedakan suara samar tipis (seperti ت، س) dan samar tebal (seperti ق، ص، ط) mengikuti huruf setelahnya.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 113,
                    ayahNo = 2,
                    surahName = "Al-Falaq",
                    wordRange = 0..1,
                    transliteration = "min syarri",
                    explanation = "نْ pada مِنْ bertemu ش — bunyi nun disamarkan mendengung 2 harakat menuju 'sya'.",
                ),
                TajweedExampleRef(
                    surahNo = 103,
                    ayahNo = 2,
                    surahName = "Al-'Ashr",
                    wordRange = 1..1,
                    transliteration = "al-insana",
                    explanation = "نْ bertemu س dalam satu kata الْاِنْسَانَ — disamarkan berdengung sebelum 'sa'.",
                ),
                TajweedExampleRef(
                    surahNo = 107,
                    ayahNo = 5,
                    surahName = "Al-Ma'un",
                    wordRange = 2..3,
                    transliteration = "'an shalatihim",
                    explanation = "نْ pada عَنْ bertemu ص — dengung ikhfa dibaca agak tebal menuju huruf shad.",
                ),
            ),
        ),

        // ============================================================
        // 2. MIM SUKUN & GHUNNAH
        // ============================================================
        TajweedLesson(
            id = "ghunnah_musyaddadah",
            category = TajweedCategory.MIM_SUKUN_GHUNNAH,
            title = "Ghunnah Musyaddadah",
            arabicTitle = "غُنَّة مُشَدَّدَة",
            shortSummary = "Tahan dengung 2 harakat setiap kali bertemu نّ atau مّ bertasydid.",
            howToRead = "Aturan paling mudah dikenali: kapan pun melihat huruf Nun bertasydid (نّ) atau Mim bertasydid (مّ), tahan suara dengung di rongga hidung selama 2 harakat sebelum melepaskannya.",
            guidedCueNote = "Huruf نّ dan مّ selalu diberi warna biru lembut di Mode Guided sebagai pengingat tahan dengung.",
            visualCue = TajweedVisualCueType.GHUNNAH_BLUE,
            letters = listOf("نّ", "مّ"),
            beatCount = "2 harakat dengung",
            commonMistake = "Pemula sering terburu-buru melewati نّ seperti 'inna' dibaca pendek. Beri jeda dengung yang mantap.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 108,
                    ayahNo = 1,
                    surahName = "Al-Kautsar",
                    wordRange = 0..0,
                    transliteration = "innaa",
                    explanation = "اِنَّآ memiliki نّ bertasydid — tahan dengung 'inn...' 2 harakat lalu panjangkan Mad Jaiz.",
                ),
                TajweedExampleRef(
                    surahNo = 114,
                    ayahNo = 1,
                    surahName = "An-Nas",
                    wordRange = 2..3,
                    transliteration = "birabbin-nas",
                    explanation = "النَّاسِ memiliki نّ bertasydid — dengungkan sebelum masuk ke mad akhir ayat.",
                ),
                TajweedExampleRef(
                    surahNo = 101,
                    ayahNo = 6,
                    surahName = "Al-Qari'ah",
                    wordRange = 0..0,
                    transliteration = "fa ammaa",
                    explanation = "فَاَمَّا memiliki مّ bertasydid — rapatkan bibir dan dengungkan 2 harakat.",
                ),
            ),
        ),
        TajweedLesson(
            id = "idgham_mimi",
            category = TajweedCategory.MIM_SUKUN_GHUNNAH,
            title = "Idgham Mimi",
            arabicTitle = "إِدْغَام مِيْمِي",
            shortSummary = "Lebur mim sukun (مْ) ke huruf mim berikutnya disertai dengung 2 harakat.",
            howToRead = "Ketika satu kata berakhir dengan مْ dan kata berikutnya diawali huruf م, gabungkan kedua mim menjadi satu bunyi mim yang ditahan berdengung selama 2 harakat.",
            guidedCueNote = "Kedua kata disatukan dalam satu kotak chunk dengan aksen biru dengung.",
            visualCue = TajweedVisualCueType.GHUNNAH_BLUE,
            letters = listOf("مْ", "م"),
            beatCount = "2 harakat dengung",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 106,
                    ayahNo = 4,
                    surahName = "Quraisy",
                    wordRange = 1..2,
                    transliteration = "ath'amahum min",
                    explanation = "مْ pada اَطْعَمَهُمْ bertemu مِّ — lebur jadi satu bunyi 'm' berdengung 2 harakat.",
                ),
                TajweedExampleRef(
                    surahNo = 83,
                    ayahNo = 14,
                    surahName = "Al-Muthaffifin",
                    wordRange = 4..5,
                    transliteration = "qulubihim ma",
                    explanation = "مْ pada قُلُوْبِهِمْ bertemu مَّا — ditahan berdengung sebelum masuk ke 'ma'.",
                ),
            ),
        ),
        TajweedLesson(
            id = "ikhfa_syafawi",
            category = TajweedCategory.MIM_SUKUN_GHUNNAH,
            title = "Ikhfa Syafawi",
            arabicTitle = "إِخْفَاء شَفَوِي",
            shortSummary = "Samarkan mim sukun (مْ) dengan dengung 2 harakat saat bertemu huruf ب.",
            howToRead = "Ketika مْ bertemu huruf ب di kata berikutnya, sentuhkan kedua bibir secara lembut sambil mendengung 2 harakat sebelum mengucapkan bunyi 'b'.",
            guidedCueNote = "Kedua kata digabung dalam satu kotak chunk dengan aksen biru dengung pada pertemuan مْ dan ب.",
            visualCue = TajweedVisualCueType.GHUNNAH_BLUE,
            letters = listOf("مْ", "ب"),
            beatCount = "2 harakat dengung",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 105,
                    ayahNo = 4,
                    surahName = "Al-Fil",
                    wordRange = 0..1,
                    transliteration = "tarmihim bihijarah",
                    explanation = "مْ pada تَرْمِيْهِمْ bertemu بِحِجَارَةٍ — tahan dengung lembut 2 harakat di bibir.",
                ),
                TajweedExampleRef(
                    surahNo = 2,
                    ayahNo = 33,
                    surahName = "Al-Baqarah",
                    wordRange = 2..3,
                    transliteration = "ambi'hum bi-asma'ihim",
                    explanation = "مْ bertemu بِ — bunyi mim disamarkan berdengung sebelum mengucapkan 'bi'.",
                ),
            ),
        ),
        TajweedLesson(
            id = "idzhar_syafawi",
            category = TajweedCategory.MIM_SUKUN_GHUNNAH,
            title = "Idzhar Syafawi",
            arabicTitle = "إِظْهَار شَفَوِي",
            shortSummary = "Baca mim sukun (مْ) dengan jelas tanpa dengung selain sebelum م dan ب.",
            howToRead = "Jika مْ bertemu huruf apa pun selain م dan ب, rapatkan bibir sejenak untuk membunyikan 'm' secara tegas dan singkat, lalu langsung lanjut ke huruf berikutnya.",
            guidedCueNote = "Tidak diberi warna biru dengung — dibaca jelas dan terpisah natural.",
            visualCue = TajweedVisualCueType.CLEAR_NONE,
            letters = listOf("مْ"),
            beatCount = "1 ketukan (jelas)",
            commonMistake = "Hati-hati saat مْ bertemu و atau ف — jangan sampai memantul atau berubah jadi dengung.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 105,
                    ayahNo = 1,
                    surahName = "Al-Fil",
                    wordRange = 0..1,
                    transliteration = "alam tara",
                    explanation = "مْ pada اَلَمْ bertemu تَ — bunyi 'm' jelas dan langsung masuk ke 'tara'.",
                ),
                TajweedExampleRef(
                    surahNo = 112,
                    ayahNo = 3,
                    surahName = "Al-Ikhlas",
                    wordRange = 0..1,
                    transliteration = "lam yalid",
                    explanation = "مْ pada لَمْ bertemu يَ — dibaca tegas 'lam yalid' tanpa ditahan.",
                ),
            ),
        ),

        // ============================================================
        // 3. QALQALAH
        // ============================================================
        TajweedLesson(
            id = "qalqalah_sughra",
            category = TajweedCategory.QALQALAH,
            title = "Qalqalah Sughra",
            arabicTitle = "قَلْقَلَة صُغْرَى",
            shortSummary = "Pantulan ringan saat huruf ق ط ب ج د bersukun di tengah bacaan.",
            howToRead = "Jika salah satu dari 5 huruf Qalqalah (ingat singkatannya: Ba-Ju Di To-Qo = ب ج د ط ق) bersukun asli di tengah kata atau tengah kalimat, lepaskan makhraj dengan pantulan ringan tanpa berhenti.",
            guidedCueNote = "Huruf Qalqalah yang memantul diberi warna aksen Qalqalah langsung pada hurufnya.",
            visualCue = TajweedVisualCueType.QALQALAH_TEAL,
            letters = listOf("ق", "ط", "ب", "ج", "د"),
            beatCount = "Pantulan ringan",
            commonMistake = "Jangan menambahkan vokal 'e' berlebihan (seperti 'aqe-ra'); cukup pantulan singkat alami.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 96,
                    ayahNo = 1,
                    surahName = "Al-'Alaq",
                    wordRange = 0..0,
                    transliteration = "iqra'",
                    explanation = "Huruf قْ pada اِقْرَأْ berada di tengah kata — pantulkan ringan saat mengalir ke رَ.",
                ),
                TajweedExampleRef(
                    surahNo = 106,
                    ayahNo = 4,
                    surahName = "Quraisy",
                    wordRange = 1..1,
                    transliteration = "ath'amahum",
                    explanation = "Huruf طْ pada اَطْعَمَهُمْ memantul ringan di tengah kata.",
                ),
                TajweedExampleRef(
                    surahNo = 111,
                    ayahNo = 5,
                    surahName = "Al-Lahab",
                    wordRange = 2..2,
                    transliteration = "hablun",
                    explanation = "Huruf بْ pada حَبْلٌ memantul ringan sebelum masuk ke huruf lam.",
                ),
            ),
        ),
        TajweedLesson(
            id = "qalqalah_kubra",
            category = TajweedCategory.QALQALAH,
            title = "Qalqalah Kubra",
            arabicTitle = "قَلْقَلَة كُبْرَى",
            shortSummary = "Pantulan jelas & mantap saat berhenti (waqaf) pada huruf ق ط ب ج د.",
            howToRead = "Ketika berhenti di akhir ayat atau tanda waqaf dan huruf terakhirnya adalah ق ط ب ج د, harakah akhirnya disukunkan lalu dilepaskan dengan pantulan yang lebih jelas daripada Qalqalah Sughra.",
            guidedCueNote = "Huruf terakhir diberi warna aksen Qalqalah dan harakah akhirnya diredupkan sebagai tanda berhenti.",
            visualCue = TajweedVisualCueType.QALQALAH_TEAL,
            letters = listOf("ق", "ط", "ب", "ج", "د"),
            beatCount = "Pantulan jelas",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 112,
                    ayahNo = 1,
                    surahName = "Al-Ikhlas",
                    wordRange = 3..3,
                    transliteration = "ahad",
                    explanation = "Berhenti pada دٌ di اَحَدٌ — harakah akhir gugur dan د memantul jelas: 'ahad'.",
                ),
                TajweedExampleRef(
                    surahNo = 113,
                    ayahNo = 1,
                    surahName = "Al-Falaq",
                    wordRange = 3..3,
                    transliteration = "al-falaq",
                    explanation = "Berhenti pada قِ di الْفَلَقِ — huruf ق disukunkan dan memantul mantap.",
                ),
                TajweedExampleRef(
                    surahNo = 111,
                    ayahNo = 1,
                    surahName = "Al-Lahab",
                    wordRange = 4..4,
                    transliteration = "watabb",
                    explanation = "Berhenti pada بَّ bertasydid di وَتَبَّ — tahan sejenak lalu lepaskan pantulan kuat (Akbar).",
                ),
            ),
        ),

        // ============================================================
        // 4. MAD (PANJANG BACAAN)
        // ============================================================
        TajweedLesson(
            id = "mad_thabii",
            category = TajweedCategory.MADD,
            title = "Mad Thabi'i (Asli)",
            arabicTitle = "مَدّ طَبِيْعِي",
            shortSummary = "Panjangkan bacaan tepat 2 harakat (1 ayunan normal).",
            howToRead = "Terjadi saat fathah diikuti alif (ا), kasrah diikuti ya sukun (يْ), dammah diikuti waw sukun (وْ), atau harakah berdiri (ٰ / ٖ / ٗ) tanpa bertemu hamzah atau sukun.",
            guidedCueNote = "Ditandai angka kecil '2' di atas kata (bisa dinyalakan/dimatikan di Reading Assist).",
            visualCue = TajweedVisualCueType.MADD_BADGE,
            letters = listOf("ا", "وْ", "يْ", "ٰ"),
            beatCount = "2 harakat",
            commonMistake = "Jangan memendekkan mad 2 harakat jadi 1 harakat, dan jangan pula terlalu panjang seperti 4 harakat.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 1,
                    surahName = "Al-Fatihah",
                    wordRange = 2..2,
                    transliteration = "ar-rahmaani",
                    explanation = "Fathah berdiri (ٰ) pada مٰ di الرَّحْمٰنِ dibaca panjang 2 harakat.",
                ),
                TajweedExampleRef(
                    surahNo = 113,
                    ayahNo = 1,
                    surahName = "Al-Falaq",
                    wordRange = 1..1,
                    transliteration = "a'uudzu",
                    explanation = "Dammah diikuti وْ pada اَعُوْذُ — panjangkan bunyi 'u' tepat 2 harakat.",
                ),
            ),
        ),
        TajweedLesson(
            id = "mad_wajib_muttashil",
            category = TajweedCategory.MADD,
            title = "Mad Wajib Muttashil",
            arabicTitle = "مَدّ وَاجِب مُتَّصِل",
            shortSummary = "Panjangkan 4 harakat saat huruf mad bertemu hamzah dalam satu kata.",
            howToRead = "Di Mushaf Standar Indonesia, huruf mad diberi tanda bendera tebal (ۤ) lalu diikuti hamzah (ء) masih dalam satu kata. Panjangkan bacaan 4 harakat secara mantap.",
            guidedCueNote = "Ditandai angka '4' di atas kata agar Anda langsung tahu panjang ketukannya tanpa menebak.",
            visualCue = TajweedVisualCueType.MADD_BADGE,
            letters = listOf("ۤ", "ء"),
            beatCount = "4 harakat",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 110,
                    ayahNo = 1,
                    surahName = "An-Nashr",
                    wordRange = 1..1,
                    transliteration = "jaaaa-a",
                    explanation = "جَاۤءَ memiliki mad bertemu ء dalam satu kata — panjangkan 4 harakat.",
                ),
                TajweedExampleRef(
                    surahNo = 2,
                    ayahNo = 5,
                    surahName = "Al-Baqarah",
                    wordRange = 0..0,
                    transliteration = "ulaaaa-ika",
                    explanation = "اُولٰۤىِٕكَ memiliki tanda ۤ bertemu hamzah dalam satu kata — panjangkan 4 harakat.",
                ),
            ),
        ),
        TajweedLesson(
            id = "mad_jaiz_munfashil",
            category = TajweedCategory.MADD,
            title = "Mad Jaiz Munfashil",
            arabicTitle = "مَدّ جَائِز مُنْفَصِل",
            shortSummary = "Panjangkan 4 harakat saat huruf mad di akhir kata bertemu hamzah di kata berikut.",
            howToRead = "Di Mushaf Standar Indonesia ditandai lengkung tipis (ٓ) di akhir kata dan diikuti huruf hamzah/alif di kata berikutnya. Dalam Mode Guided, kami seragamkan menjadi 4 harakat agar mudah diingat.",
            guidedCueNote = "Ditandai angka '4' dan kedua kata digabung dalam satu kotak chunk.",
            visualCue = TajweedVisualCueType.MADD_BADGE,
            letters = listOf("ٓ", "أ / إ / ا"),
            beatCount = "4 harakat",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 108,
                    ayahNo = 1,
                    surahName = "Al-Kautsar",
                    wordRange = 0..1,
                    transliteration = "innaaaa a'thainaka",
                    explanation = "Mad di akhir اِنَّآ bertemu اَ pada اَعْطَيْنٰكَ — panjangkan 4 harakat bersambung.",
                ),
                TajweedExampleRef(
                    surahNo = 109,
                    ayahNo = 1,
                    surahName = "Al-Kafirun",
                    wordRange = 1..1,
                    transliteration = "yaaaa ayyuha",
                    explanation = "يٰٓاَيُّهَا — tanda ٓ bertemu hamzah, panjangkan 4 harakat.",
                ),
            ),
        ),
        TajweedLesson(
            id = "mad_aridh_lissukun",
            category = TajweedCategory.MADD,
            title = "Mad 'Aridh Lissukun",
            arabicTitle = "مَدّ عَارِض لِلسُّكُوْن",
            shortSummary = "Panjangkan 4 harakat saat berhenti di huruf terakhir setelah huruf mad.",
            howToRead = "Sangat sering muncul di akhir ayat! Ketika huruf mad (ا / وْ / يْ) berada tepat sebelum huruf terakhir yang disukunkan karena berhenti, panjangkan bacaan secara konsisten (4 harakat sangat dianjurkan untuk pemula).",
            guidedCueNote = "Harakah akhir kata diredupkan sebagai tanda sukun berhenti, disertai badge ketukan di atas kata.",
            visualCue = TajweedVisualCueType.MADD_BADGE,
            letters = listOf("يْنَ", "وْنَ", "يْمِ"),
            beatCount = "4 harakat (saat waqaf)",
            commonMistake = "Usahakan konsisten panjangnya di setiap akhir ayat dalam satu kali bacaan.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 2,
                    surahName = "Al-Fatihah",
                    wordRange = 3..3,
                    transliteration = "al-'aalamiin",
                    explanation = "الْعٰلَمِيْنَ — saat berhenti di akhir ayat, panjangkan 'mii...' lalu tutup dengan 'n' sukun.",
                ),
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 6,
                    surahName = "Al-Fatihah",
                    wordRange = 2..2,
                    transliteration = "al-mustaqiim",
                    explanation = "الْمُسْتَقِيْمَ — berhenti pada huruf م dengan memanjangkan 'qii...' sebelumnya.",
                ),
            ),
        ),
        TajweedLesson(
            id = "mad_lazim",
            category = TajweedCategory.MADD,
            title = "Mad Lazim",
            arabicTitle = "مَدّ لَازِم",
            shortSummary = "Wajib dipanjangkan penuh 6 harakat karena mad bertemu tasydid / sukun asli.",
            howToRead = "Saat huruf mad bertanda ۤ langsung diikuti huruf bertasydid (ّ) atau sukun asli dalam satu kata, panjangkan penuh 6 harakat lalu tekan huruf bertasydid dengan jelas.",
            guidedCueNote = "Garis gelombang ۤ diberi warna ungu lembut agar langsung dikenali sebagai panjang maksimal 6 harakat.",
            visualCue = TajweedVisualCueType.MADD_BADGE,
            letters = listOf("ۤ", "ّ"),
            beatCount = "6 harakat",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 7,
                    surahName = "Al-Fatihah",
                    wordRange = 8..8,
                    transliteration = "adh-dhaaaaaalliin",
                    explanation = "الضَّاۤلِّيْنَ — huruf mad bertanda ۤ langsung bertemu لّ bertasydid. Panjangkan 6 harakat!",
                ),
            ),
        ),
        TajweedLesson(
            id = "mad_iwadh",
            category = TajweedCategory.MADD,
            title = "Mad 'Iwadh",
            arabicTitle = "مَدّ عِوَض",
            shortSummary = "Saat berhenti pada fathatain (ـً), ganti bunyi 'an' menjadi 'aa' 2 harakat.",
            howToRead = "Berbeda dari harakah lain yang disukunkan saat berhenti, khusus tanwin fathah (ـً selain ta marbuthah ةً) dibaca menjadi fathah panjang 2 harakat (bunyi 'n' hilang).",
            guidedCueNote = "Ditandai angka '2' di atas kata terakhir dan harakah tanwin diredupkan.",
            visualCue = TajweedVisualCueType.MADD_BADGE,
            letters = listOf("ـًا"),
            beatCount = "2 harakat",
            commonMistake = "Jangan dibaca 'afwajan' atau 'afwaj' saat berhenti — yang tepat adalah 'afwajaa' (2 harakat).",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 110,
                    ayahNo = 2,
                    surahName = "An-Nashr",
                    wordRange = 6..6,
                    transliteration = "afwaajaa",
                    explanation = "اَفْوَاجًا di akhir ayat dibaca 'afwajaa' sepanjang 2 harakat, bukan 'afwajan'.",
                ),
                TajweedExampleRef(
                    surahNo = 100,
                    ayahNo = 1,
                    surahName = "Al-'Adiyat",
                    wordRange = 1..1,
                    transliteration = "dhabhaa",
                    explanation = "ضَبْحًا di akhir ayat dibaca 'dhabhaa' (2 harakat).",
                ),
            ),
        ),

        // ============================================================
        // 5. WAQAF & CARA BERHENTI
        // ============================================================
        TajweedLesson(
            id = "cara_berhenti_waqaf",
            category = TajweedCategory.WAQAF_STOP,
            title = "Cara Berhenti (Akhir Kata & Ta Marbuthah)",
            arabicTitle = "كَيْفِيَّةُ الْوَقْفِ",
            shortSummary = "Matikan harakah huruf terakhir; khusus ة berubah jadi bunyi 'h' sukun (هْ).",
            howToRead = "Setiap berhenti di akhir ayat atau tanda waqaf:\n1. Harakah akhir (a / i / u / in / un) dimatikan jadi sukun.\n2. Khusus Ta Marbuthah (ة) berubah bunyi menjadi 'h' mati (هْ).\n3. Khusus fathatain (ـًا selain ة) jadi panjang 'aa' 2 harakat.",
            guidedCueNote = "Harakah akhir yang gugur diredupkan, dan dua titik di atas Ta Marbuthah (ة) ikut diredupkan agar langsung terbaca seperti ه.",
            visualCue = TajweedVisualCueType.STOP_DIVIDER,
            letters = listOf("ة → هْ", "ـَ ـِ ـُ → ـْ"),
            beatCount = "Ambil napas",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 101,
                    ayahNo = 1,
                    surahName = "Al-Qari'ah",
                    wordRange = null,
                    transliteration = "al-qaari'ah",
                    explanation = "اَلْقَارِعَةُ berakhir dengan ة — saat berhenti dibaca 'al-qari'ah' (bunyi 'h').",
                ),
                TajweedExampleRef(
                    surahNo = 104,
                    ayahNo = 4,
                    surahName = "Al-Humazah",
                    wordRange = 2..3,
                    transliteration = "fil-huthamah",
                    explanation = "الْحُطَمَةِ berakhir dengan ة — saat waqaf berubah menjadi bunyi 'h' mati.",
                ),
            ),
        ),
        TajweedLesson(
            id = "tanda_waqaf_utama",
            category = TajweedCategory.WAQAF_STOP,
            title = "Tanda Waqaf Utama (MSI)",
            arabicTitle = "عَلَامَاتُ الْوَقْفِ",
            shortSummary = "Kenali tanda berhenti: م (wajib), قلى (utamakan berhenti), ج (boleh), صلى (lanjut), لا (jangan berhenti).",
            howToRead = "• م (Lazim): Wajib berhenti agar makna tidak berubah.\n• قلى (Al-Waqfu Aula): Lebih baik berhenti.\n• ج (Jaiz): Boleh berhenti atau lanjut.\n• صلى (Al-Washlu Aula): Lebih baik lanjut jika napas kuat.\n• لا (La Waqfa): Jangan berhenti di sini; teruskan ke kata berikutnya.",
            guidedCueNote = "Di Easy Mode, titik berhenti disederhanakan menjadi tanda jeda (⏸) dan tanda لا memakai panah lanjut (⏪). Di Intermediate, tanda opsional (قلى / ج / صلى) tampil sebagai gabungan ⏸ / ⏪ dengan sisi kurang utama diredupkan, dan لا di akhir ayat ikut dilanjutkan.",
            visualCue = TajweedVisualCueType.STOP_DIVIDER,
            letters = listOf("ۘ", "ۗ", "ۚ", "ۖ", "ۙ"),
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 36,
                    ayahNo = 76,
                    surahName = "Yasin",
                    wordRange = 0..3,
                    transliteration = "fala yahzunka qauluhum | inna...",
                    explanation = "Tanda م (ۘ) setelah قَوْلُهُمْ berarti wajib berhenti di sini sebelum memulai kalimat baru.",
                ),
                TajweedExampleRef(
                    surahNo = 105,
                    ayahNo = 1,
                    surahName = "Al-Fil",
                    wordRange = null,
                    transliteration = "alam tara kaifa fa'ala rabbuka bi-ashhabil-fil",
                    explanation = "Akhir ayat ditandai waqaf قلى (ۗ) — berhenti dengan tenang dan sukun di huruf akhir.",
                ),
            ),
        ),
        TajweedLesson(
            id = "waqaf_muanaqah",
            category = TajweedCategory.WAQAF_STOP,
            title = "Waqaf Mu'anaqah (∴ ... ∴)",
            arabicTitle = "وَقْفُ الْمُعَانَقَةِ",
            shortSummary = "Dua tanda titik tiga berpasangan — berhenti di SALAH SATU saja, jangan keduanya.",
            howToRead = "Jika melihat sepasang tanda ۛ ... ۛ (titik tiga), Anda boleh berhenti di tanda pertama lalu lanjut melewati tanda kedua, ATAU lanjut melewati tanda pertama lalu berhenti di tanda kedua.",
            guidedCueNote = "Di Easy Mode, aplikasi otomatis memilihkan satu titik berhenti utama untuk Anda. Di Intermediate, muncul lencana ∴ Pilih satu.",
            visualCue = TajweedVisualCueType.STOP_DIVIDER,
            letters = listOf("ۛ ... ۛ"),
            commonMistake = "Jangan berhenti di kedua tanda ۛ sekaligus.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 2,
                    ayahNo = 2,
                    surahName = "Al-Baqarah",
                    wordRange = 2..6,
                    transliteration = "laa raiba | fiihi hudal-lilmuttaqin",
                    explanation = "Tanda ۛ ada setelah رَيْبَ dan فِيْهِ — pilih berhenti di salah satu saja.",
                ),
            ),
        ),
        TajweedLesson(
            id = "saktah",
            category = TajweedCategory.WAQAF_STOP,
            title = "Saktah (س)",
            arabicTitle = "السَّكْتَةُ",
            shortSummary = "Berhenti sejenak (~2 harakat) TANPA mengambil napas, lalu lanjut membaca.",
            howToRead = "Terdapat 4 tempat utama Saktah dalam riwayat Hafs 'an 'Asim (Tariq Asy-Syatibiyyah). Saat bertemu tanda س (ۜ), hentikan suara sejenak kira-kira 2 harakat sambil menahan napas (jangan tarik napas baru), lalu lanjutkan kata berikutnya.",
            guidedCueNote = "Ditampilkan dengan lencana '⏸ Jeda, tahan napas' dan harakah sebelum saktah tetap terbaca utuh (tidak disukunkan).",
            visualCue = TajweedVisualCueType.STOP_DIVIDER,
            letters = listOf("ۜ", "س"),
            beatCount = "Jeda ~2 harakat (tanpa napas)",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 75,
                    ayahNo = 27,
                    surahName = "Al-Qiyamah",
                    wordRange = null,
                    transliteration = "wa qiila man [jeda tanpa napas] raaq",
                    explanation = "Setelah مَنْ ada saktah — berhenti tanpa napas sehingga tidak lebur (tidak jadi idgham) ke رَاقٍ.",
                ),
                TajweedExampleRef(
                    surahNo = 83,
                    ayahNo = 14,
                    surahName = "Al-Muthaffifin",
                    wordRange = 0..2,
                    transliteration = "kallaa bal [jeda tanpa napas] raana",
                    explanation = "Saktah pada بَلْ ۜرَانَ menjaga huruf ل tidak lebur ke ر.",
                ),
            ),
        ),

        // ============================================================
        // 6. SAMBUNG & HURUF SENYAP (KHUSUS PEMULA MSI)
        // ============================================================
        TajweedLesson(
            id = "hamzatul_wasl",
            category = TajweedCategory.SAMBUNG_SENYAP,
            title = "Hamzatul Wasl",
            arabicTitle = "هَمْزَةُ الْوَصْلِ",
            shortSummary = "Dibaca (a / i / u) saat memulai kalimat, tetapi GUGUR (tidak dibaca) saat menyambung.",
            howToRead = "• Jika disambung dari kata sebelumnya: lewati alif wasl langsung ke huruf sukun setelahnya.\n• Jika memulai bacaan dari kata itu:\n  - Diawali الـ → baca 'a' (contoh: Al-hamdu)\n  - Huruf ke-3 berharakah dammah → baca 'u' (contoh: Udkhuluha)\n  - Selain itu → baca 'i' (contoh: Ihdina, Iqra').",
            guidedCueNote = "Saat memulai kata, muncul vokal kecil (a / i / u) di atas alif. Saat disambung, alifnya diredupkan agar langsung dilewati.",
            visualCue = TajweedVisualCueType.GHOST_VOWEL,
            letters = listOf("ا", "ٱ"),
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 6,
                    surahName = "Al-Fatihah",
                    wordRange = 0..1,
                    transliteration = "ihdinash-shiraatha",
                    explanation = "اِهْدِنَا dimulai dengan 'i', lalu alif pada الصِّرَاطَ gugur karena disambung!",
                ),
                TajweedExampleRef(
                    surahNo = 15,
                    ayahNo = 46,
                    surahName = "Al-Hijr",
                    wordRange = 0..0,
                    transliteration = "udkhuluhaa",
                    explanation = "Huruf ke-3 (خُ) berharakah dammah, maka saat memulai bacaan alif wasl dibaca 'u'.",
                ),
            ),
        ),
        TajweedLesson(
            id = "alif_lam_syamsiyah_qamariyah",
            category = TajweedCategory.SAMBUNG_SENYAP,
            title = "Alif Lam Syamsiyah & Qamariyah",
            arabicTitle = "ال الشَّمْسِيَّةُ وَالْقَمَرِيَّةُ",
            shortSummary = "Pada Syamsiyah huruf ل tidak dibaca (langsung ke tasydid); pada Qamariyah لْ dibaca jelas.",
            howToRead = "• Alif Lam Syamsiyah: setelah ال ada tanda tasydid (ّ). Huruf ل tidak dibaca, langsung tekan ke huruf bertasydid (contoh: Ar-Rahmani, bukan Al-Rahmani).\n• Alif Lam Qamariyah: huruf لْ memiliki sukun dan dibaca jelas 'l' (contoh: Al-Hamdu).",
            guidedCueNote = "Pada Alif Lam Syamsiyah, huruf ال yang senyap diredupkan sehingga mata langsung fokus ke huruf yang berbunyi.",
            visualCue = TajweedVisualCueType.SILENT_DIM,
            letters = listOf("الـّ (Syamsiyah)", "الْـ (Qamariyah)"),
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 1,
                    surahName = "Al-Fatihah",
                    wordRange = 2..3,
                    transliteration = "ar-rahmaanir-rahiim",
                    explanation = "الرَّحْمٰنِ dan الرَّحِيْمِ — keduanya Syamsiyah, huruf ل tidak dibaca, langsung ke رّ.",
                ),
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 2,
                    surahName = "Al-Fatihah",
                    wordRange = 0..0,
                    transliteration = "al-hamdu",
                    explanation = "اَلْحَمْدُ — Qamariyah, huruf لْ bersukun dan dibaca jelas 'al-hamdu'.",
                ),
            ),
        ),
        TajweedLesson(
            id = "nun_wiqayah",
            category = TajweedCategory.SAMBUNG_SENYAP,
            title = "Nun Wiqayah (ۨ)",
            arabicTitle = "نُوْنُ الْوِقَايَةِ",
            shortSummary = "Tanda nun kecil (ۨ) di MSI: baca tanwin bersambung dengan bunyi sisipan 'ni'.",
            howToRead = "Jika tanwin bertemu Hamzatul Wasl di kata berikutnya dan bacaan dilanjutkan (tidak berhenti), tanwin dibaca satu harakah saja lalu disambung dengan bunyi 'ni' menuju huruf sukun berikutnya.",
            guidedCueNote = "Di Mushaf Standar Indonesia ditandai ۨ dan kedua kata digabung dalam satu kotak chunk di Mode Guided.",
            visualCue = TajweedVisualCueType.CHUNK_LINK,
            letters = listOf("ۨ"),
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 2,
                    ayahNo = 180,
                    surahName = "Al-Baqarah",
                    wordRange = 8..9,
                    transliteration = "khairanil-washiyyatu",
                    explanation = "خَيْرًا ۖ ۨالْوَصِيَّةُ — jika disambung, dibaca 'khairan-il-washiyyatu' (ada bunyi 'ni').",
                ),
            ),
        ),
        TajweedLesson(
            id = "huruf_senyap_sifr",
            category = TajweedCategory.SAMBUNG_SENYAP,
            title = "Huruf Senyap & Tanda Sifr (۟ / ۠)",
            arabicTitle = "الصِّفْرُ الْمُسْتَدِيْرُ وَالْمُسْتَطِيْلُ",
            shortSummary = "Tanda lingkaran kecil ۟ berarti huruf tidak dibaca sama sekali; ۠ tidak dibaca saat sambung.",
            howToRead = "• Sifr Mustadir (۟ bulat): huruf (biasanya alif/waw) tidak pernah dipanjangkan baik saat lanjut maupun berhenti.\n• Sifr Mustathil (۠ lonjong, seperti pada اَنَا۠): saat lanjut baca pendek 'ana', hanya dibaca panjang 'anaa' jika berhenti tepat di kata itu.",
            guidedCueNote = "Huruf senyap diredupkan agar Anda tidak ragu atau memanjangkannya tanpa sengaja.",
            visualCue = TajweedVisualCueType.SILENT_DIM,
            letters = listOf("۟", "۠"),
            commonMistake = "Kata اَنَا۠ ('ana' = saya) sering keliru dipanjangkan jadi 'anaa' saat disambung. Seharusnya pendek 'ana'.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 109,
                    ayahNo = 4,
                    surahName = "Al-Kafirun",
                    wordRange = 0..2,
                    transliteration = "walaa ana 'aabidum",
                    explanation = "اَنَا۠ memiliki sifr mustathil — karena disambung ke عَابِدٌ, dibaca pendek 'ana'!",
                ),
                TajweedExampleRef(
                    surahNo = 18,
                    ayahNo = 23,
                    surahName = "Al-Kahfi",
                    wordRange = 2..2,
                    transliteration = "lisyai-in",
                    explanation = "لِشَا۟يْءٍ memiliki alif bertanda ۟ — alif tidak dibaca, langsung 'lisyai-in'.",
                ),
            ),
        ),

        // ═══════════════════════════════════════════════════════════════
        // 7. TAFKHIM & TARQIQ (TEBAL & TIPIS)
        // ═══════════════════════════════════════════════════════════════
        TajweedLesson(
            id = "tafkhim_tarqiq_dasar",
            category = TajweedCategory.TAFKHIM_TARQIQ,
            title = "Tafkhim & Tarqiq (Tebal & Tipis)",
            arabicTitle = "التَّفْخِيْمُ وَالتَّرْقِيْقُ",
            shortSummary = "Tafkhim dibaca tebal dengan pangkal lidah terangkat; Tarqiq dibaca tipis dengan lidah datar.",
            howToRead = "• Tafkhim (tebal): angkat pangkal lidah ke langit-langit belakang sehingga suara terasa penuh dan bulat di dalam mulut (tanpa memonyongkan bibir berlebihan). Tujuh huruf selalu tebal: خ ص ض غ ط ق ظ.\n• Tarqiq (tipis): biarkan lidah datar dan santai sehingga suara terdengar ringan dan jernih. Mayoritas huruf hijaiyah selalu tipis.\n• Alif mad (ا) otomatis mengikuti huruf tepat sebelumnya: tebal setelah huruf tebal (قَالَ), tipis setelah huruf tipis (كَانَ).",
            guidedCueNote = "Tidak diberi warna tambahan agar mushaf tetap bersih — kenali bentuk 7 huruf tebal (خ ص ض غ ط ق ظ) dan rasakan posisi pangkal lidah.",
            visualCue = TajweedVisualCueType.NATURAL_ARTICULATION,
            letters = listOf("خ", "ص", "ض", "غ", "ط", "ق", "ظ"),
            commonMistake = "Jangan menebalkan huruf tipis yang berdekatan dengan huruf tebal (misalnya لَ pada لَقَدْ tetap tipis, hanya قَ yang tebal).",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 7,
                    surahName = "Al-Fatihah",
                    wordRange = 4..5,
                    transliteration = "ghairil-maghdhuubi",
                    explanation = "Huruf غ dan ض pada غَيْرِ الْمَغْضُوْبِ dibaca tebal (tafkhim) dengan pangkal lidah terangkat.",
                ),
                TajweedExampleRef(
                    surahNo = 95,
                    ayahNo = 4,
                    surahName = "At-Tin",
                    wordRange = 0..1,
                    transliteration = "laqad khalaqnaa",
                    explanation = "Bandingkan huruf tipis لَ dan نَا dengan huruf tebal خَ dan قَ dalam satu frasa: لَقَدْ خَلَقْنَا.",
                ),
            ),
        ),
        TajweedLesson(
            id = "lam_lafdzul_jalalah",
            category = TajweedCategory.TAFKHIM_TARQIQ,
            title = "Lam Lafdzul Jalalah (اللّٰه)",
            arabicTitle = "لَامُ لَفْظِ الْجَلَالَةِ",
            shortSummary = "Lam pada nama اللّٰه dibaca tebal setelah fathah/dhammah, dan tipis setelah kasrah.",
            howToRead = "Aturan huruf ل pada kata اللّٰه sangat sederhana tanpa pengecualian:\n• Tebal (Tafkhim): bila didahului harakat fathah (َ), dhammah (ُ), atau saat memulai bacaan langsung dari اللّٰهُ — bunyinya bulat penuh ('-llooh').\n• Tipis (Tarqiq): bila didahului harakat kasrah (ِ) seperti بِسْمِ اللّٰهِ atau لِلّٰهِ — bunyinya ringan jernih ('-llaah').",
            guidedCueNote = "Perhatikan harakat huruf tepat sebelum اللّٰه: kasrah → tipis, fathah/dhammah → tebal.",
            visualCue = TajweedVisualCueType.NATURAL_ARTICULATION,
            letters = listOf("اللّٰه"),
            commonMistake = "Sering keliru membaca بِسْمِ اللّٰهِ terlalu tebal ('bismillooh'), padahal karena didahului kasrah (مِ), seharusnya tipis: 'bismillaahi'.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 112,
                    ayahNo = 1,
                    surahName = "Al-Ikhlas",
                    wordRange = 0..2,
                    transliteration = "qul huwallaahu",
                    explanation = "Didahului fathah pada وَ — lam pada اللّٰهُ dibaca tebal penuh (tafkhim).",
                ),
                TajweedExampleRef(
                    surahNo = 1,
                    ayahNo = 1,
                    surahName = "Al-Fatihah",
                    wordRange = 0..1,
                    transliteration = "bismillaahi",
                    explanation = "Didahului kasrah pada مِ — lam pada اللّٰهِ dibaca tipis jernih (tarqiq).",
                ),
                TajweedExampleRef(
                    surahNo = 110,
                    ayahNo = 1,
                    surahName = "An-Nasr",
                    wordRange = 2..3,
                    transliteration = "nashrullaahi",
                    explanation = "Didahului dhammah pada رُ — lam pada اللّٰهِ dibaca tebal penuh (tafkhim).",
                ),
            ),
        ),
        TajweedLesson(
            id = "hukum_ra",
            category = TajweedCategory.TAFKHIM_TARQIQ,
            title = "Hukum Huruf Ra (Tebal & Tipis)",
            arabicTitle = "أَحْكَامُ الرَّاءِ",
            shortSummary = "Huruf ر berubah tebal atau tipis mengikuti harakatnya sendiri atau huruf sebelumnya.",
            howToRead = "• Tebal (Tafkhim): saat ر berharakat fathah (رَ) atau dhammah (رُ), atau رْ sukun yang didahului fathah/dhammah.\n• Tipis (Tarqiq): saat ر berharakat kasrah (رِ), atau رْ sukun yang didahului kasrah asli (seperti فِرْعَوْنَ), atau saat berhenti pada ر setelah huruf يْ sukun (خَيْرْ، قَدِيْرْ).\n• Pengecualian penting (tetap tebal): رْ sukun setelah Hamzatul Wasl (seperti ارْجِعِيْ), atau رْ sukun setelah kasrah yang langsung bertemu huruf tebal dalam satu kata (قِرْطَاسٍ، فِرْقَةٍ، مِرْصَادًا).",
            guidedCueNote = "Karena huruf ر muncul di ~80% ayat, warna tidak ditambahkan di mushaf — dengarkan kontras contoh berikut agar telinga langsung terbiasa.",
            visualCue = TajweedVisualCueType.NATURAL_ARTICULATION,
            letters = listOf("رَ", "رُ", "رِ", "رْ"),
            commonMistake = "Pada kata seperti ارْجِعِيْ, vokal 'i' di awal adalah Hamzatul Wasl (bukan kasrah asli), sehingga رْ tetap dibaca tebal — bukan tipis.",
            examples = listOf(
                TajweedExampleRef(
                    surahNo = 108,
                    ayahNo = 2,
                    surahName = "Al-Kautsar",
                    wordRange = 1..2,
                    transliteration = "lirabbika wanhar",
                    explanation = "رَ berfathah pada لِرَبِّكَ dan رْ sukun setelah fathah pada وَانْحَرْ — keduanya dibaca tebal.",
                ),
                TajweedExampleRef(
                    surahNo = 106,
                    ayahNo = 2,
                    surahName = "Quraisy",
                    wordRange = 1..1,
                    transliteration = "rihlata",
                    explanation = "رِ berharakat kasrah pada رِحْلَةَ — dibaca tipis ringan.",
                ),
                TajweedExampleRef(
                    surahNo = 89,
                    ayahNo = 10,
                    surahName = "Al-Fajr",
                    wordRange = 0..0,
                    transliteration = "wafir'auna",
                    explanation = "رْ sukun pada وَفِرْعَوْنَ didahului kasrah asli (فِ) dan diikuti huruf tipis ع — dibaca tipis.",
                ),
                TajweedExampleRef(
                    surahNo = 89,
                    ayahNo = 28,
                    surahName = "Al-Fajr",
                    wordRange = 0..2,
                    transliteration = "irji'ii ilaa rabbiki",
                    explanation = "Pengecualian terkenal: رْ pada ارْجِعِيْٓ didahului Hamzatul Wasl, sehingga tetap dibaca tebal.",
                ),
            ),
        ),
    )

    val lessonsById: Map<String, TajweedLesson> = lessons.associateBy { it.id }

    fun lessonsForCategory(category: TajweedCategory): List<TajweedLesson> =
        lessons.filter { it.category == category }

    fun lessonById(id: String?): TajweedLesson? = id?.let { lessonsById[it] }

    /**
     * Maps a GuidedChunk from GuidedReader directly to the most relevant Tajweed lesson
     * so learners can tap "Pelajari" right from the Focus Info Box!
     */
    fun lessonForChunk(chunk: GuidedChunk): TajweedLesson? {
        // 1. Prioritize specific cross-word Tajweed rules (except common Hamzatul Wasl bridge, checked later)
        for (reason in chunk.linkReasons) {
            val id = when (reason) {
                CrossWordLinkType.IDGHAM_BIGHUNNAH -> "idgham_bighunnah"
                CrossWordLinkType.IDGHAM_BILAGHUNNAH -> "idgham_bilaghunnah"
                CrossWordLinkType.IQLAB -> "iqlab"
                CrossWordLinkType.IKHFA -> "ikhfa_haqiqi"
                CrossWordLinkType.IDGHAM_MIMI -> "idgham_mimi"
                CrossWordLinkType.IKHFA_SYAFAWI -> "ikhfa_syafawi"
                CrossWordLinkType.CONSONANT_MERGE -> "idgham_bilaghunnah"
                CrossWordLinkType.NUN_WIQAYAH -> "nun_wiqayah"
                CrossWordLinkType.MAD_JAIZ_MUNFASIL -> "mad_jaiz_munfashil"
                CrossWordLinkType.MAD_SHILAH_THAWILAH -> "mad_jaiz_munfashil"
                CrossWordLinkType.HAMZATUL_WASL_BRIDGE -> null
            }
            if (id != null) {
                lessonsById[id]?.let { return it }
            }
        }

        if (chunk.trailingWaqafDisplay == WaqafDisplayStyle.SAKTAH_BADGE) {
            return lessonsById["saktah"]
        }
        if (chunk.trailingWaqafDisplay == WaqafDisplayStyle.MUANAQAH_PAIR) {
            return lessonsById["waqaf_muanaqah"]
        }

        // 2. Check prominent word-level Tajweed rules (Mad Lazim/Wajib/Jaiz, Iqlab/Ikhfa/Ghunnah, Qalqalah, Stop endings)
        for (word in chunk.words) {
            val majorMadd = word.maddBadges.firstOrNull { !it.isOptionalTwoBeat }
            if (majorMadd != null) {
                val rule = majorMadd.ruleLabel.lowercase()
                return when {
                    "lazim" in rule -> lessonsById["mad_lazim"]
                    "wajib" in rule -> lessonsById["mad_wajib_muttashil"]
                    "jaiz" in rule -> lessonsById["mad_jaiz_munfashil"]
                    "iwad" in rule -> lessonsById["mad_iwadh"]
                    "aridh" in rule -> lessonsById["mad_aridh_lissukun"]
                    else -> lessonsById["mad_thabii"]
                }
            }
            if (word.hasGhunnah) {
                val hint = word.wordHints.joinToString(" ").lowercase()
                return when {
                    "iqlab" in hint -> lessonsById["iqlab"]
                    "ikhfa" in hint -> lessonsById["ikhfa_haqiqi"]
                    else -> lessonsById["ghunnah_musyaddadah"]
                }
            }
            if (word.hasQalqalah) {
                return if (chunk.endsWithStop && word == chunk.words.last()) {
                    lessonsById["qalqalah_kubra"]
                } else {
                    lessonsById["qalqalah_sughra"]
                }
            }
            if (word.stopEnding == StopEndingTreatment.TA_MARBUTAH_TO_HA) {
                return lessonsById["cara_berhenti_waqaf"]
            }
            if (word.stopEnding == StopEndingTreatment.MAD_IWAD_TWO_BEAT) {
                return lessonsById["mad_iwadh"]
            }
        }

        // 3. Fallback to Hamzatul Wasl (bridge or starting vowel) and Mad Thabi'i
        if (CrossWordLinkType.HAMZATUL_WASL_BRIDGE in chunk.linkReasons ||
            chunk.words.any { it.ghostStartVowel != null }
        ) {
            return lessonsById["hamzatul_wasl"]
        }

        if (chunk.words.any { "اللّٰه" in it.displayText || "لِلّٰه" in it.displayText }) {
            return lessonsById["lam_lafdzul_jalalah"]
        }

        if (chunk.words.any { it.maddBadges.isNotEmpty() }) {
            return lessonsById["mad_thabii"]
        }

        return null
    }

    /**
     * Generates a randomized quiz drawn from real MSI Quran examples.
     * Prefers distractors from the same category first so the learner truly practices distinction.
     */
    fun buildQuizQuestions(
        category: TajweedCategory? = null,
        count: Int = 8,
        random: Random = Random.Default,
    ): List<TajweedQuizQuestion> {
        val pool = if (category != null) {
            lessonsForCategory(category)
        } else {
            lessons
        }.filter { it.examples.isNotEmpty() }

        if (pool.isEmpty()) return emptyList()

        // Create (lesson, example) pairs and shuffle so each question is distinct
        val pairs = pool.flatMap { lesson ->
            lesson.examples.map { example -> lesson to example }
        }.shuffled(random)

        val selected = mutableListOf<Pair<TajweedLesson, TajweedExampleRef>>()
        val usedLessonIds = mutableSetOf<String>()

        // First pass: prefer unique lessons so a single quiz covers breadth
        for (pair in pairs) {
            if (selected.size >= count) break
            if (usedLessonIds.add(pair.first.id)) {
                selected.add(pair)
            }
        }
        // Second pass (e.g. small category quiz like Qalqalah with 2 lessons): fill remaining slots
        if (selected.size < count) {
            for (pair in pairs) {
                if (selected.size >= count) break
                if (pair !in selected) {
                    selected.add(pair)
                }
            }
        }

        return selected.mapIndexed { idx, (correctLesson, example) ->
            val sameCategoryDistractors = lessons
                .filter { it.id != correctLesson.id && it.category == correctLesson.category }
                .shuffled(random)
            val otherDistractors = lessons
                .filter { it.id != correctLesson.id && it.category != correctLesson.category }
                .shuffled(random)

            val distractors = (sameCategoryDistractors + otherDistractors).take(3)
            val options = (distractors + correctLesson).shuffled(random)

            TajweedQuizQuestion(
                id = "q_${idx}_${correctLesson.id}_${example.surahNo}_${example.ayahNo}",
                correctLesson = correctLesson,
                example = example,
                options = options,
            )
        }
    }
}
