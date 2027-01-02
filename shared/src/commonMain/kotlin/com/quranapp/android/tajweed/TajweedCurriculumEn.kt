package com.quranapp.android.tajweed

private data class TajweedLessonEn(
    val title: String? = null,
    val shortSummary: String,
    val howToRead: String,
    val guidedCueNote: String,
    val beatCount: String? = null,
    val commonMistake: String? = null,
    val exampleExplanations: List<String>,
)

/**
 * Returns the lesson localized to English or Indonesian.
 * Indonesian is the base text in [TajweedCurriculum]; English overrides live here.
 */
fun TajweedLesson.localized(isIndonesian: Boolean): TajweedLesson {
    if (isIndonesian) return this
    val en = EN_OVERRIDES[id] ?: return this
    return copy(
        title = en.title ?: title,
        shortSummary = en.shortSummary,
        howToRead = en.howToRead,
        guidedCueNote = en.guidedCueNote,
        beatCount = en.beatCount ?: beatCount,
        commonMistake = en.commonMistake ?: commonMistake,
        examples = examples.mapIndexed { idx, ex ->
            val translated = en.exampleExplanations.getOrNull(idx)
            if (translated != null) ex.copy(explanation = translated) else ex
        },
    )
}

private val EN_OVERRIDES: Map<String, TajweedLessonEn> = mapOf(
    "idzhar_halqi" to TajweedLessonEn(
        shortSummary = "Pronounce nun sukun or tanwin clearly, crisp, and without nasal hum.",
        howToRead = "When nun sukun (\u2067نْ\u2069) or tanwin (\u2067ـً / ـٍ / ـٌ\u2069) is followed by one of the 6 throat letters, pronounce the 'n' sound distinctly and move straight to the next letter without holding it.",
        guidedCueNote = "Not highlighted in nasal blue — read naturally and clearly as written.",
        beatCount = "1 beat (clear)",
        commonMistake = "Avoid holding the 'n' sound too long or bouncing it before the next letter.",
        exampleExplanations = listOf(
            "نْ meets ع in اَنْعَمْتَ — read the 'n' clearly and crisply.",
            "نْ meets ح in وَانْحَرْ — pronounce 'n' firmly with no nasal hum.",
            "Tanwin (ـً) on كُفُوًا meets اَ — read clearly as 'kufuwan ahad'.",
        ),
    ),
    "idgham_bighunnah" to TajweedLessonEn(
        shortSummary = "Merge nun / tanwin into the next letter with a 2-beat nasal hum.",
        howToRead = "When نْ or tanwin meets ي ن م و at the start of the next word, blend the 'n' smoothly into that letter while holding a gentle nasal hum for 2 beats.",
        guidedCueNote = "Both words are grouped in one phonetic pill with soft blue on the humming point.",
        beatCount = "2 beats (nasal hum)",
        commonMistake = "Do not pause between the two words; connect them in one continuous breath.",
        exampleExplanations = listOf(
            "Tanwin on لَهَبٍ meets وَّ — merge into 'lahabiw-watabb' with a nasal hum.",
            "Tanwin حَبْلٌ meets مّ and نْ in مِنْ meets مَّ — both merge with a 2-beat hum.",
            "Tanwin خَيْرٌ meets مِّ — blend 'n' into mim and hold the hum for 2 beats.",
        ),
    ),
    "idgham_bilaghunnah" to TajweedLessonEn(
        shortSummary = "Merge completely into ل or ر with zero nasal hum.",
        howToRead = "When نْ or tanwin meets ل or ر, the 'n' sound disappears completely and presses directly into the doubled ل or ر without any nasal sound.",
        guidedCueNote = "Grouped in one phonetic pill and the merged nun/tanwin is dimmed so you read straight into ل or ر.",
        beatCount = "No nasal hum",
        commonMistake = "Avoid adding a lingering 'n' hum — go straight into 'l' or 'r'.",
        exampleExplanations = listOf(
            "Tanwin on وَيْلٌ meets لِّ — read directly as 'wailul-likulli' without hum.",
            "Tanwin on هُدًى meets لِّ — merge directly into 'hudal-lilmuttaqin'.",
            "نْ on يَكُنْ meets لَّ — drop the 'n' completely and read 'yakul-lahu'.",
        ),
    ),
    "iqlab" to TajweedLessonEn(
        shortSummary = "Turn nun sukun / tanwin before ب into a soft humming mim (2 beats).",
        howToRead = "When نْ or tanwin is followed by ب, convert the 'n' sound into a light 'm' with gently touching lips and hold a nasal hum for 2 beats.",
        guidedCueNote = "Marked with soft blue nasal accent (and a tiny mim ۢ in MSI mushaf).",
        beatCount = "2 beats (nasal hum)",
        commonMistake = "Do not press the lips tightly shut — keep a light, relaxed contact.",
        exampleExplanations = listOf(
            "نْ meets ب inside لَيُنْۢبَذَنَّ — read 'layumbadzanna' with a 2-beat hum.",
            "Tanwin صُمٌّ ۢ meets بُ — turns into a humming 'm' before 'bukmun'.",
            "نْ in مَنْۢ meets بَ — read 'mam ba'atsana' with a gentle hum.",
        ),
    ),
    "ikhfa_haqiqi" to TajweedLessonEn(
        shortSummary = "Conceal nun / tanwin with a 2-beat nasal hum before 15 letters.",
        howToRead = "When نْ or tanwin meets any of the 15 Ikhfa letters, pronounce it softly between clear 'n' and full merge, preparing your tongue for the next letter while humming for 2 beats.",
        guidedCueNote = "Highlighted in soft blue on the concealed nun/tanwin.",
        beatCount = "2 beats (nasal hum)",
        commonMistake = "Do not touch the tongue tip firmly to the upper ridge like a clear 'n'.",
        exampleExplanations = listOf(
            "نْ in مِنْ meets ش — soften the 'n' into a 2-beat hum leading into 'sya'.",
            "نْ meets س inside الْاِنْسَانَ — hum gently for 2 beats before 'sa'.",
            "نْ in عَنْ meets ص — use a slightly fuller, heavier hum toward shad.",
        ),
    ),
    "ghunnah_musyaddadah" to TajweedLessonEn(
        shortSummary = "Hold a clear 2-beat nasal hum on every نّ or مّ with shaddah.",
        howToRead = "Whenever you see nun with shaddah (نّ) or mim with shaddah (مّ), pause briefly on the nasal resonance for 2 full beats before releasing into the vowel.",
        guidedCueNote = "Every نّ and مّ is highlighted in soft blue as a reminder to hum.",
        beatCount = "2 beats (nasal hum)",
        commonMistake = "Beginners often rush past نّ and مّ without holding the 2-beat hum.",
        exampleExplanations = listOf(
            "اِنَّآ has نّ with shaddah — hold 'inn...' for 2 beats, then stretch Mad Jaiz.",
            "النَّاسِ has نّ with shaddah — hum clearly before the verse-ending elongation.",
            "فَاَمَّا has مّ with shaddah — close the lips gently and hum for 2 beats.",
        ),
    ),
    "idgham_mimi" to TajweedLessonEn(
        shortSummary = "Merge mim sukun (مْ) into a following م with a 2-beat nasal hum.",
        howToRead = "When a silent mim (مْ) meets another mim (م) at the start of the next word, merge them into one doubled 'm' held with a 2-beat nasal hum.",
        guidedCueNote = "Both words are grouped into one pill with soft blue on the humming junction.",
        beatCount = "2 beats (nasal hum)",
        commonMistake = "Do not pronounce two separate 'm' sounds with a break between them.",
        exampleExplanations = listOf(
            "مْ on اَطْعَمَهُمْ meets مِّ — merge into one humming 'm' for 2 beats.",
            "مْ on قُلُوْبِهِمْ meets مَّا — hold the nasal hum before moving into 'ma'.",
        ),
    ),
    "ikhfa_syafawi" to TajweedLessonEn(
        shortSummary = "Soften mim sukun (مْ) before ب with a 2-beat nasal hum.",
        howToRead = "When مْ is followed by ب in the next word, keep the lips lightly together and hold a soft 2-beat nasal hum before releasing 'b'.",
        guidedCueNote = "Grouped in one pill with soft blue on the mim.",
        beatCount = "2 beats (nasal hum)",
        commonMistake = "Do not cut the mim short without holding the 2-beat hum.",
        exampleExplanations = listOf(
            "مْ on تَرْمِيْهِمْ meets بِحِجَارَةٍ — hold a gentle 2-beat hum at the lips.",
            "مْ meets بِ — soften the mim with a 2-beat hum before saying 'bi'.",
        ),
    ),
    "idzhar_syafawi" to TajweedLessonEn(
        shortSummary = "Read mim sukun (مْ) clearly before all letters except م and ب.",
        howToRead = "Close the lips cleanly for a crisp 'm' sound and continue directly to the next letter without extra nasal holding — especially before و and ف.",
        guidedCueNote = "No blue highlight — read clearly and naturally.",
        beatCount = "1 beat (clear)",
        commonMistake = "Be extra careful not to hum or conceal مْ before و or ف.",
        exampleExplanations = listOf(
            "مْ on اَلَمْ meets تَ — pronounce 'm' clearly and go straight into 'tara'.",
            "مْ on لَمْ meets يَ — read firmly as 'lam yalid' with no hold.",
        ),
    ),
    "qalqalah_sughra" to TajweedLessonEn(
        shortSummary = "Light echoing bounce on ق ط ب ج د with sukun in the middle of a word or phrase.",
        howToRead = "When any of the 5 Qalqalah letters (ق ط ب ج د) carries a sukun mid-word or mid-recitation, release a quick, light bounce without adding a full vowel like 'a' or 'e'.",
        guidedCueNote = "Highlighted in Qalqalah accent color so your eye spots bouncing letters immediately.",
        beatCount = "Light bounce",
        commonMistake = "Do not turn the bounce into a heavy extra syllable or pause after it.",
        exampleExplanations = listOf(
            "قْ in اِقْرَأْ is mid-word — give a light bounce while flowing into رَ.",
            "طْ in اَطْعَمَهُمْ bounces lightly in the middle of the word.",
            "بْ in حَبْلٌ gives a crisp light bounce before moving into lam.",
        ),
    ),
    "qalqalah_kubra" to TajweedLessonEn(
        shortSummary = "Clear, resonant bounce when stopping on ق ط ب ج د.",
        howToRead = "When stopping on one of ق ط ب ج د at a verse end or waqaf, drop its final vowel and release a fuller, clearer echoing bounce (stronger if the letter has shaddah).",
        guidedCueNote = "Highlighted in Qalqalah accent color, with the dropped ending vowel dimmed at stops.",
        beatCount = "Clear bounce",
        commonMistake = "Avoid swallowing the final consonant silently without releasing the bounce.",
        exampleExplanations = listOf(
            "Stopping on دٌ in اَحَدٌ — drop the ending vowel and bounce د clearly: 'ahad'.",
            "Stopping on قِ in الْفَلَقِ — make ق silent and release a clear bounce.",
            "Stopping on doubled بَّ in وَتَبَّ — hold briefly, then release a strong bounce (Akbar).",
        ),
    ),
    "mad_thabii" to TajweedLessonEn(
        title = "Mad Thabi'i (Natural Madd)",
        shortSummary = "Stretch natural long vowels for a steady 2 beats.",
        howToRead = "When fathah is followed by alif/dagger-alif (ا / ٰ), kasrah by ya sukun (يْ), or dammah by waw sukun (وْ) with no hamzah or sukun after, stretch evenly for 2 beats.",
        guidedCueNote = "Optional '2' marker can be enabled in Reading Assist if you want 2-beat reminders.",
        beatCount = "2 beats",
        commonMistake = "Keep 2-beat stretches consistent — neither clipped to 1 beat nor stretched to 4.",
        exampleExplanations = listOf(
            "Dagger alif (ٰ) on مٰ in الرَّحْمٰنِ is stretched for 2 beats.",
            "Dammah followed by وْ in اَعُوْذُ — hold the 'u' sound evenly for 2 beats.",
        ),
    ),
    "mad_wajib_muttashil" to TajweedLessonEn(
        shortSummary = "Stretch 4 beats when a madd letter meets hamzah (ء) inside the same word.",
        howToRead = "When a madd vowel is followed by hamzah within the same word (marked with a wavy sign in MSI), stretch steadily for 4 beats.",
        guidedCueNote = "Shown with the native wavy sign (and optional '4' beat badge in Reading Assist).",
        beatCount = "4 beats",
        commonMistake = "Do not shorten Mad Wajib to 2 beats.",
        exampleExplanations = listOf(
            "جَاۤءَ has madd followed by ء in the same word — stretch 4 beats.",
            "اُولٰۤىِٕكَ has ۤ before hamzah in one word — stretch 4 beats.",
        ),
    ),
    "mad_jaiz_munfashil" to TajweedLessonEn(
        shortSummary = "Stretch 4 beats when a madd letter at a word's end meets hamzah at the next word.",
        howToRead = "When a word ends with a madd vowel and the next word begins with hamzah (marked with ٓ in MSI), stretch 4 beats when reading continuously.",
        guidedCueNote = "Connected into one phonetic pill so you read straight across both words.",
        beatCount = "4 beats",
        commonMistake = "Only stretch 4 beats when connecting both words; if you stop on the first word, it stays 2 beats.",
        exampleExplanations = listOf(
            "Madd at the end of اِنَّآ meets اَ in اَعْطَيْنٰكَ — stretch 4 beats seamlessly.",
            "يٰٓاَيُّهَا — wavy ٓ before hamzah, stretch 4 beats.",
        ),
    ),
    "mad_aridh_lissukun" to TajweedLessonEn(
        shortSummary = "Stretch 4 beats at a stop when a madd letter comes right before the final letter.",
        howToRead = "When stopping on a word whose second-to-last sound is a madd vowel (like ـِيْنَ or ـُوْنَ), you may stretch 2, 4, or 6 beats — Guided Easy Mode standardizes on 4 beats for smooth consistency.",
        guidedCueNote = "Optional '4' badge can be shown specifically on non-obvious stops like this in Reading Assist.",
        beatCount = "4 beats (at stop)",
        commonMistake = "Keep the same length (e.g. 4 beats) consistently across verse endings in your session.",
        exampleExplanations = listOf(
            "الْعٰلَمِيْنَ — at the verse stop, stretch 'mii...' for 4 beats and close with silent 'n'.",
            "الْمُسْتَقِيْمَ — stop on م after stretching 'qii...' smoothly.",
        ),
    ),
    "mad_lazim" to TajweedLessonEn(
        shortSummary = "Mandatory full 6-beat stretch when a madd letter meets a shaddah or permanent sukun.",
        howToRead = "Whenever a madd letter is followed directly by a doubled letter (shaddah) or fixed sukun — including opening letters like الۤمّۤ — stretch for a full, steady 6 beats.",
        guidedCueNote = "The wavy mark (ۤ) is tinted soft violet so 6-beat stretches stand out immediately from 4-beat ones.",
        beatCount = "6 beats",
        commonMistake = "Do not rush into the shaddah before completing all 6 beats.",
        exampleExplanations = listOf(
            "الضَّاۤلِّيْنَ — madd with violet ۤ meets doubled لّ. Stretch a full 6 beats!",
        ),
    ),
    "mad_iwadh" to TajweedLessonEn(
        shortSummary = "When stopping on fathatain (ـًا), replace the '-an' sound with a 2-beat '-aa'.",
        howToRead = "When stopping at a word ending with tanwin fathah (except on Ta Marbutah ةً), drop the 'n' sound and stretch 'aa' for 2 beats.",
        guidedCueNote = "The 2nd stroke of fathatain is dimmed at stops so it visually reads like a clean single fathah + alif.",
        beatCount = "2 beats",
        commonMistake = "Do not pronounce the 'n' at the end when stopping (read 'afwaajaa', not 'afwaajan').",
        exampleExplanations = listOf(
            "اَفْوَاجًا at the verse end is read 'afwaajaa' for 2 beats, not 'afwajan'.",
            "ضَبْحًا at the verse end is read 'dhabhaa' (2 beats).",
        ),
    ),
    "cara_berhenti_waqaf" to TajweedLessonEn(
        title = "How to Stop (Word Endings & Ta Marbutah)",
        shortSummary = "Drop the final short vowel when stopping; Ta Marbutah (ة) becomes a soft 'h' (هْ).",
        howToRead = "At any stop, silence the last letter's short vowel (sukun). If the word ends in Ta Marbutah (ة), pronounce it as a breathy 'h' (هْ) instead of 't'.",
        guidedCueNote = "Ending vowels are dimmed at stops and the two dots above Ta Marbutah (ة) are softly dimmed so it naturally reads as ه.",
        beatCount = "Take a breath",
        commonMistake = "Remember to pronounce ة as 'h' when stopping, not 't' (e.g. 'al-qari'ah').",
        exampleExplanations = listOf(
            "اَلْقَارِعَةُ ends in ة — when stopping, read 'al-qari'ah' with a soft 'h'.",
            "الْحُطَمَةِ ends in ة — at a stop it turns into silent 'h'.",
        ),
    ),
    "tanda_waqaf_utama" to TajweedLessonEn(
        title = "Main Waqaf Signs (MSI)",
        shortSummary = "Recognize where to pause, where stopping is optional, and where to keep flowing.",
        howToRead = "م (ۘ) means mandatory stop, قلى (ۗ) prefers stopping, ج (ۚ) allows stop or flow, صلى (ۖ) prefers continuing, and لا (ۙ) means do not stop.",
        guidedCueNote = "In Guided Mode: pause (⏸) = stop to breathe, combined ⏸ / ⏪ = optional with the less-preferred side dimmed (قلى / ج / صلى in Intermediate), flow (⏪) = keep going (including verse-end لا in Intermediate).",
        commonMistake = "Avoid stopping on لا (ۙ) mid-sentence; keep reading to the next natural pause.",
        exampleExplanations = listOf(
            "The م (ۘ) sign after قَوْلُهُمْ marks a required stop before starting the next phrase.",
            "Stopping at قلى (ۗ) lets you pause calmly with sukun on the last letter.",
        ),
    ),
    "waqaf_muanaqah" to TajweedLessonEn(
        title = "Waqaf Mu'anaqah (∴ ... ∴)",
        shortSummary = "Paired three-dot stop signs — pause at either the 1st or 2nd sign, never both.",
        howToRead = "When you see two paired ۛ signs close together, choose one to stop at and read straight past the other so the sentence meaning stays intact.",
        guidedCueNote = "Easy Mode automatically picks one consensus stop for you. Intermediate marks both spots with '∴ Pick one'.",
        commonMistake = "Never stop at both signs in the same breath.",
        exampleExplanations = listOf(
            "In 2:2, ۛ appears after رَيْبَ and after فِيْهِ — pause at one only (most popularly after فِيْهِ).",
        ),
    ),
    "saktah" to TajweedLessonEn(
        shortSummary = "Pause briefly (~2 beats) without taking a breath, then continue.",
        howToRead = "In Hafs 'an 'Asim (Tariq Ash-Shatibiyyah), there are 4 main Saktah spots. At a Saktah sign (ۜ / س), stop your voice cleanly for about 2 beats without inhaling, keeping the final consonant unmerged, then immediately resume reading.",
        guidedCueNote = "Marked with a '⏸ Pause, no breath' badge so you never accidentally merge across it.",
        beatCount = "~2-beat pause (no breath)",
        commonMistake = "Do not inhale during Saktah, and do not merge the preceding consonant into the next word.",
        exampleExplanations = listOf(
            "After مَنْ in 75:27, Saktah pauses without breath so نْ does NOT merge into رَاقٍ.",
            "Saktah in بَلْ ۜرَانَ keeps ل clear instead of merging into ر.",
        ),
    ),
    "hamzatul_wasl" to TajweedLessonEn(
        shortSummary = "Connecting alif: silent when continuing, pronounced 'a / i / u' when starting after a stop.",
        howToRead = "When reading continuously from the previous word, skip Hamzatul Wasl completely. When starting on it after a stop, use 'a' for الـ, 'u' if the 3rd verb letter has dammah, or 'i' otherwise.",
        guidedCueNote = "Silent mid-phrase alifs are dimmed; bare starting alifs get a helper Arabic harakah.",
        commonMistake = "Don't pause to pronounce a glottal 'a' in the middle of a connected phrase.",
        exampleExplanations = listOf(
            "اِهْدِنَا starts with 'i', then the alif in الصِّرَاطَ drops silently because it connects!",
            "The 3rd letter (خُ) has dammah, so starting after a stop begins with 'u'.",
        ),
    ),
    "alif_lam_syamsiyah_qamariyah" to TajweedLessonEn(
        title = "Alif Lam Syamsiyah & Qamariyah",
        shortSummary = "Sun letters (Syamsiyah) absorb the ل; Moon letters (Qamariyah) pronounce لْ clearly.",
        howToRead = "In Syamsiyah (e.g. الرَّحْمٰنِ), skip the ل and jump straight into the doubled letter after it. In Qamariyah (e.g. اَلْحَمْدُ), pronounce the 'l' clearly.",
        guidedCueNote = "Silent Syamsiyah ل is automatically dimmed so your eye jumps straight to the shaddah.",
        commonMistake = "Never pronounce 'al-rahman' — read 'ar-rahman' directly.",
        exampleExplanations = listOf(
            "الرَّحْمٰنِ and الرَّحِيْمِ are both Syamsiyah — skip ل and read straight into رّ.",
            "اَلْحَمْدُ is Qamariyah — لْ has sukun and is pronounced clearly: 'al-hamdu'.",
        ),
    ),
    "nun_wiqayah" to TajweedLessonEn(
        title = "Nun Wiqayah (ۨ)",
        shortSummary = "Tiny linking 'ni' sound when tanwin connects into a following Hamzatul Wasl.",
        howToRead = "When a word ending in tanwin is read continuously into a word starting with Hamzatul Wasl (marked with ۨ in MSI), replace the tanwin's 'n' with a short 'ni' linking sound.",
        guidedCueNote = "The 2nd stroke of tanwin is dimmed and both words are linked in one pill.",
        commonMistake = "Remember the linking vowel is 'ni' (kasrah), not 'na' or 'nu'.",
        exampleExplanations = listOf(
            "خَيْرًا ۖ ۨالْوَصِيَّةُ — when connected, read 'khairan-il-washiyyatu' with a short 'ni'.",
        ),
    ),
    "huruf_senyap_sifr" to TajweedLessonEn(
        title = "Silent Letters & Sifr Signs (۟ / ۠)",
        shortSummary = "Zero-marked letters (Sifr) are written in Uthmani spelling but not pronounced.",
        howToRead = "Sifr Mustadir (۟) means the letter is always silent (whether stopping or continuing). Sifr Mustathil (۠, e.g. اَنَا۠) is silent when continuing, and pronounced long only if you stop on it.",
        guidedCueNote = "Silent spelling letters are automatically dimmed to reduce visual clutter.",
        commonMistake = "In اَنَا۠ mid-sentence, read short 'ana', not long 'anaa'.",
        exampleExplanations = listOf(
            "اَنَا۠ has Sifr Mustathil — because it connects to عَابِدٌ, read short 'ana'!",
            "لِشَا۟يْءٍ has alif with ۟ — skip the alif and read directly 'lisyai-in'.",
        ),
    ),
    "tafkhim_tarqiq_dasar" to TajweedLessonEn(
        title = "Heavy & Light Letters (Tafkhim & Tarqiq)",
        shortSummary = "Tafkhim (heavy) raises the back of the tongue; Tarqiq (light) keeps the tongue flat and bright.",
        howToRead = "• Heavy (Tafkhim): raise the back of your tongue toward the soft palate so the sound feels full and deep inside the mouth (without over-puckering your lips). Seven letters are always heavy: خ ص ض غ ط ق ظ.\n• Light (Tarqiq): keep your tongue flat and relaxed for a thin, crisp sound. Almost all other letters are always light.\n• Alif Madd (ا) automatically matches the letter right before it: heavy after a heavy letter (قَالَ), light after a light letter (كَانَ).",
        guidedCueNote = "Intentionally uncolored in the Mushaf to avoid visual clutter — recognize the 7 heavy letters (خ ص ض غ ط ق ظ) and feel the tongue posture.",
        commonMistake = "Don't let a heavy letter make its light neighbors heavy — in لَقَدْ, keep لَ light and make only قَ heavy.",
        exampleExplanations = listOf(
            "غ and ض in غَيْرِ الْمَغْضُوْبِ are permanent heavy letters — raise the back of your tongue.",
            "Hear the contrast between light لَ / نَا and heavy خَ / قَ in one phrase: لَقَدْ خَلَقْنَا.",
        ),
    ),
    "lam_lafdzul_jalalah" to TajweedLessonEn(
        title = "Lam of Allah (Lafzul Jalalah)",
        shortSummary = "The ل in اللّٰه sounds heavy after fathah/dammah, and light after kasrah.",
        howToRead = "The rule for the ل in اللّٰه is simple with zero exceptions:\n• Heavy (Tafkhim): when preceded by fathah (َ), dammah (ُ), or when starting directly on اللّٰهُ — deep, full 'L' like in 'wall' ('-llooh').\n• Light (Tarqiq): when preceded by kasrah (ِ) such as بِسْمِ اللّٰهِ or لِلّٰهِ — crisp, bright 'L' like in 'leaf' ('-llaah').",
        guidedCueNote = "Glance at the vowel right before اللّٰه: kasrah → light, fathah/dammah → heavy.",
        commonMistake = "Avoid making بِسْمِ اللّٰهِ sound heavy ('bismillooh') — because مِ has a kasrah, keep it crisp and light: 'bismillaahi'.",
        exampleExplanations = listOf(
            "Preceded by fathah on وَ — read the ل in اللّٰهُ full and heavy (tafkhim).",
            "Preceded by kasrah on مِ — read the ل in اللّٰهِ crisp and light (tarqiq).",
            "Preceded by dammah on رُ — read the ل in اللّٰهِ full and heavy (tafkhim).",
        ),
    ),
    "hukum_ra" to TajweedLessonEn(
        title = "Rules of Ra (Heavy & Light)",
        shortSummary = "The letter ر switches between heavy and light depending on its vowel or the letter before it.",
        howToRead = "• Heavy (Tafkhim): when ر has fathah (رَ) or dammah (رُ), or رْ sukun preceded by fathah/dammah.\n• Light (Tarqiq): when ر has kasrah (رِ), or رْ sukun preceded by an original kasrah (like فِرْعَوْنَ), or when stopping on ر right after يْ sukun (خَيْرْ, قَدِيْرْ).\n• Key exceptions (stays heavy): رْ after a temporary Hamzatul Wasl (like ارْجِعِيْ), or رْ after kasrah followed by a heavy letter in the same word (قِرْطَاسٍ, فِرْقَةٍ, مِرْصَادًا).",
        guidedCueNote = "Because ر appears in ~80% of all ayahs, we keep it uncolored in the Mushaf — listen to these 4 clips to train your ear quickly.",
        commonMistake = "In ارْجِعِيْ, the starting 'i' is a temporary Hamzatul Wasl (not an original kasrah), so رْ stays heavy rather than light.",
        exampleExplanations = listOf(
            "Both رَ (fathah) in لِرَبِّكَ and رْ (after fathah) in وَانْحَرْ are pronounced heavy.",
            "رِ carries a kasrah in رِحْلَةَ — pronounce it thin and light.",
            "رْ in وَفِرْعَوْنَ follows an original kasrah (فِ) before light ع — pronounce it light.",
            "Famous exception: رْ in ارْجِعِيْٓ follows Hamzatul Wasl, so it stays heavy (not light).",
        ),
    ),
)
