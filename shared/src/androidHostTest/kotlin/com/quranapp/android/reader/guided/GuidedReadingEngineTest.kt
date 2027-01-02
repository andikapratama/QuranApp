package com.quranapp.android.reader.guided

import java.io.File
import com.quranapp.android.api.models.mediaplayer.VerseSegment
import com.quranapp.android.components.reader.guided.FlowChunkEntry
import com.quranapp.android.components.reader.guided.GuidedChunkAudioPlayer
import com.quranapp.android.components.reader.guided.packFlowEntriesIntoLines
import com.quranapp.android.components.reader.guided.toLevel2DisplayStyle
import com.quranapp.android.db.entities.wbw.WbwWordEntity
import com.quranapp.android.utils.reader.QuranScriptUtils
import com.quranapp.android.utils.reader.QuranScripts
import com.quranapp.android.utils.reader.RichTextPart
import com.quranapp.android.utils.reader.TranslUtils
import com.quranapp.android.utils.reader.isKFQPCScript
import com.quranapp.android.utils.reader.isQuranAtlasScript
import com.quranapp.android.utils.reader.parseTranslationText
import com.quranapp.android.utils.reader.toQuranMushafId
import com.quranapp.android.components.reader.guided.LegendAudioSamples
import com.quranapp.android.components.reader.guided.findActiveSpotlightChunkIndex
import com.quranapp.android.components.reader.guided.mapReciterWordIndexToMsiWord
import com.quranapp.android.components.reader.guided.resolveWordIndicesForSample
import com.quranapp.android.tajweed.TajweedCurriculum
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidedReadingEngineTest {

    private val msiBySurah: Map<Int, List<MsiAyah>> by lazy {
        val candidates = listOf(
            File("src/commonMain/composeResources/files/msi/quran_msi.tsv"),
            File("shared/src/commonMain/composeResources/files/msi/quran_msi.tsv"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate quran_msi.tsv from ${File(".").absolutePath}")
        MsiQuranRepository.parseTsv(file.readText())
    }

    private val wbwByAyah: Map<Long, List<String>> by lazy {
        val candidates = listOf(
            File("src/commonMain/composeResources/files/msi/wbw_id.tsv"),
            File("shared/src/commonMain/composeResources/files/msi/wbw_id.tsv"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate wbw_id.tsv from ${File(".").absolutePath}")
        GuidedWbwTranslationRepository.parseTsv(file.readText())
    }

    private fun ayah(surah: Int, ayah: Int): String =
        msiBySurah[surah]?.first { it.ayahNo == ayah }?.text
            ?: error("Missing ayah $surah:$ayah")

    @Test
    fun msiDatasetContainsAll6236AyahsAcross114Surahs() {
        assertEquals(114, msiBySurah.size)
        val total = msiBySurah.values.sumOf { it.size }
        assertEquals(6236, total)
    }

    @Test
    fun all6236AyahsAnalyzeCleanlyInAllThreePresets() {
        val configs = listOf(
            GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY),
            GuidedReadingConfig.forPreset(GuidedAssistPreset.INTERMEDIATE),
            GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD),
        )
        for (config in configs) {
            for ((surahNo, ayahs) in msiBySurah) {
                for (a in ayahs) {
                    val result = GuidedReadingEngine.analyzeAyah(surahNo, a.ayahNo, a.text, config)
                    assertTrue(
                        "Expected non-empty chunks for $surahNo:${a.ayahNo}",
                        result.chunks.isNotEmpty(),
                    )
                    // Verify Rasm integrity: every word displayText is non-blank and has no corrupted chars
                    result.chunks.forEach { chunk ->
                        assertTrue(chunk.words.isNotEmpty())
                        chunk.words.forEach { w ->
                            assertTrue(w.displayText.isNotBlank())
                        }
                    }
                }
            }
        }
    }

    @Test
    fun alFatihahTriggersChunksSilentLettersGhostVowelsAndMadd6() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 1:2 اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَۙ — MSI already prints fathah on اَ so no redundant ghost vowel
        val f2 = GuidedReadingEngine.analyzeAyah(1, 2, ayah(1, 2), easy)
        val firstWord = f2.chunks.first().words.first()
        assertEquals(null, firstWord.ghostStartVowel)
        // Bare unvowelled Hamzatul Wasl after a break still infers ghost vowel ("a" / "i")
        val bareWasl = GuidedReadingEngine.analyzeAyah(1, 2, "الْحَمْدُ", easy)
        assertEquals("a", bareWasl.chunks.first().words.first().ghostStartVowel)
        // رَبِّ + الْعٰلَمِيْنَ linked via Hamzatul Wasl bridge
        val lastChunkF2 = f2.chunks.last()
        assertEquals(2, lastChunkF2.words.size)
        assertTrue(CrossWordLinkType.HAMZATUL_WASL_BRIDGE in lastChunkF2.linkReasons)
        assertEquals(StopEndingTreatment.DROP_VOWEL_SUKUN, lastChunkF2.words.last().stopEnding)

        // 1:6 اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَۙ -> 3-word atomic chain!
        val f6 = GuidedReadingEngine.analyzeAyah(1, 6, ayah(1, 6), easy)
        assertEquals(1, f6.chunks.size)
        assertEquals(3, f6.chunks.first().words.size)
        assertEquals(null, f6.chunks.first().words[0].ghostStartVowel)
        val bareImperative = GuidedReadingEngine.analyzeAyah(1, 6, "اهْدِنَا", easy)
        assertEquals("i", bareImperative.chunks.first().words[0].ghostStartVowel)
        // Trailing ا in اِهْدِنَا is dropped before الصِّرَاطَ
        assertTrue(
            "Expected dropped trailing Alif in اِهْدِنَا",
            f6.chunks.first().words[0].spans.any { it.role == CharVisualRole.SILENT_LETTER },
        )
        // الصِّرَاطَ has silent Hamzatul Wasl + Lam Syamsiyah
        assertTrue(
            "Expected silent Alif and Lam Syamsiyah in الصِّرَاطَ",
            f6.chunks.first().words[1].spans.count { it.role == CharVisualRole.SILENT_LETTER } >= 2,
        )

        // 1:7 الضَّاۤلِّيْنَ -> 6-beat Mad Lazim
        val f7 = GuidedReadingEngine.analyzeAyah(1, 7, ayah(1, 7), easy)
        val lastWordF7 = f7.chunks.last().words.last()
        assertTrue("Expected 6-beat Mad Lazim on الضَّاۤلِّيْنَ", lastWordF7.maddBadges.any { it.label == "6" })
    }

    @Test
    fun allSevenCrossWordTriggersMergeIntoAtomicChunks() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 1. Nun Sukun / Tanwin: 2:5 هُدًى مِّنْ رَّبِّهِمْ (3-word chain: Idgham Bighunnah + Idgham Bilaghunnah)
        val baqarah5 = GuidedReadingEngine.analyzeAyah(2, 5, ayah(2, 5), easy)
        val idghamChunk = baqarah5.chunks.firstOrNull {
            CrossWordLinkType.IDGHAM_BIGHUNNAH in it.linkReasons &&
                    CrossWordLinkType.IDGHAM_BILAGHUNNAH in it.linkReasons
        }
        assertNotNull("Expected merged 3-word chain for هُدًى مِّنْ رَّبِّهِمْ", idghamChunk)
        assertEquals(3, idghamChunk!!.words.size)

        // 1b. Iqlab: 36:52 مَنْۢ بَعَثَنَا
        val yasin52 = GuidedReadingEngine.analyzeAyah(36, 52, ayah(36, 52), easy)
        assertTrue(
            "Expected Iqlab chunk in 36:52",
            yasin52.chunks.any { CrossWordLinkType.IQLAB in it.linkReasons },
        )

        // 2. Mim Sukun: 83:14 قُلُوْبِهِمْ مَّا (Idgham Mimi) and 105:4 تَرْمِيْهِمْ بِحِجَارَةٍ (Ikhfa Syafawi)
        val mutaffifin14 = GuidedReadingEngine.analyzeAyah(83, 14, ayah(83, 14), easy)
        assertTrue(
            "Expected Idgham Mimi chunk in 83:14",
            mutaffifin14.chunks.any { CrossWordLinkType.IDGHAM_MIMI in it.linkReasons },
        )
        val fil4 = GuidedReadingEngine.analyzeAyah(105, 4, ayah(105, 4), easy)
        assertTrue(
            "Expected Ikhfa Syafawi chunk in 105:4",
            fil4.chunks.any { CrossWordLinkType.IKHFA_SYAFAWI in it.linkReasons },
        )

        // 3. Consonant merge (Mutajanisayn / Mutaqaribayn): 2:256 قَدْ تَّبَيَّنَ & 4:158 بَلْ رَّفَعَهُ
        val baqarah256 = GuidedReadingEngine.analyzeAyah(2, 256, ayah(2, 256), easy)
        assertTrue(
            "Expected Mutajanisayn consonant merge in 2:256",
            baqarah256.chunks.any { CrossWordLinkType.CONSONANT_MERGE in it.linkReasons },
        )
        val nisa158 = GuidedReadingEngine.analyzeAyah(4, 158, ayah(4, 158), easy)
        assertTrue(
            "Expected Mutaqaribayn consonant merge in 4:158",
            nisa158.chunks.any { CrossWordLinkType.CONSONANT_MERGE in it.linkReasons },
        )

        // 4. Hamzatul Wasl bridge + dropped vowel: 90:1 بِهٰذَا الْبَلَدِ
        val balad1 = GuidedReadingEngine.analyzeAyah(90, 1, ayah(90, 1), easy)
        assertTrue(
            "Expected Hamzatul Wasl bridge in 90:1",
            balad1.chunks.any { CrossWordLinkType.HAMZATUL_WASL_BRIDGE in it.linkReasons },
        )

        // 5. Nun Wiqayah: 104:2 or synthetic Tanwin + Hamzatul Wasl
        val nunWiqayah = GuidedReadingEngine.analyzeAyah(2, 180, "خَيْرًا ۨالْوَصِيَّةُ", easy)
        assertTrue(
            "Expected Nun Wiqayah chunk",
            nunWiqayah.chunks.any { CrossWordLinkType.NUN_WIQAYAH in it.linkReasons },
        )

        // 6. Mad Jaiz Munfasil: 97:1 اِنَّآ اَنْزَلْنٰهُ
        val qadr1 = GuidedReadingEngine.analyzeAyah(97, 1, ayah(97, 1), easy)
        assertTrue(
            "Expected Mad Jaiz Munfasil chunk in 97:1",
            qadr1.chunks.any { CrossWordLinkType.MAD_JAIZ_MUNFASIL in it.linkReasons },
        )

        // 7. Mad Shilah Thawilah: 104:3 مَالَهٗٓ اَخْلَدَهٗ
        val humazah3 = GuidedReadingEngine.analyzeAyah(104, 3, ayah(104, 3), easy)
        assertTrue(
            "Expected Mad Shilah Thawilah chunk in 104:3",
            humazah3.chunks.any { CrossWordLinkType.MAD_SHILAH_THAWILAH in it.linkReasons },
        )
    }

    @Test
    fun waqafLevelsAndEdgeCasesBehavePerSpec() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        val inter = GuidedReadingConfig.forPreset(GuidedAssistPreset.INTERMEDIATE)

        // 2:2 Mu'anaqah in Easy mode prefers the widely recited 2nd stop (فِيْهِ: laa raiba fiih | hudan lil-muttaqiin)
        // and removes the other option so beginners never have to decide!
        val baqarah2Easy = GuidedReadingEngine.analyzeAyah(2, 2, ayah(2, 2), easy)
        val solidStops2_2 = baqarah2Easy.chunks.filter { it.trailingWaqafDisplay == WaqafDisplayStyle.SOLID_STOP }
        assertEquals(1, solidStops2_2.size)
        assertTrue(solidStops2_2.first().words.last().displayText.contains("فِيْه"))
        assertTrue(baqarah2Easy.chunks.none { it.trailingWaqafDisplay == WaqafDisplayStyle.MUANAQAH_PAIR })

        // 7:172 Mu'anaqah in Easy mode picks the 2nd stop (شَهِدْنَا: max(3,7)=7 vs max(2,8)=8)
        val araf172Easy = GuidedReadingEngine.analyzeAyah(7, 172, ayah(7, 172), easy)
        val muanaqahChosen7_172 = araf172Easy.chunks.filter {
            it.words.last().trailingWaqaf == WaqafMark.MUANAQAH && it.trailingWaqafDisplay == WaqafDisplayStyle.SOLID_STOP
        }
        assertEquals(1, muanaqahChosen7_172.size)
        assertTrue(muanaqahChosen7_172.first().words.last().displayText.contains("شَهِدْنَا"))

        // 2:2 Mu'anaqah in Intermediate mode still shows paired markers 1 and 2
        val baqarah2Inter = GuidedReadingEngine.analyzeAyah(2, 2, ayah(2, 2), inter)
        val muanaqahChunks = baqarah2Inter.chunks.filter { it.trailingWaqafDisplay == WaqafDisplayStyle.MUANAQAH_PAIR }
        assertEquals(2, muanaqahChunks.size)
        assertEquals(1, muanaqahChunks[0].trailingMuanaqahIndex)
        assertEquals(2, muanaqahChunks[1].trailingMuanaqahIndex)

        // 75:27 Saktah prevents Idgham Bilaghunnah merge across مَنْ ۜرَاقٍ
        val qiyamah27 = GuidedReadingEngine.analyzeAyah(75, 27, ayah(75, 27), easy)
        assertTrue(
            "Expected Saktah badge in 75:27",
            qiyamah27.chunks.any { it.trailingWaqafDisplay == WaqafDisplayStyle.SAKTAH_BADGE },
        )
        assertFalse(
            "Saktah must prevent Idgham Bilaghunnah merge in 75:27",
            qiyamah27.chunks.any { CrossWordLinkType.IDGHAM_BILAGHUNNAH in it.linkReasons },
        )

        // 2:4 has ۚ (jim) mid-verse: Level 1 -> SOLID_STOP + stop harakah dim; Level 2 -> DASHED_OPTIONAL + full harakah
        val baqarah4Easy = GuidedReadingEngine.analyzeAyah(2, 4, ayah(2, 4), easy)
        val jimEasy = baqarah4Easy.chunks.first { it.words.last().trailingWaqaf == WaqafMark.JAIZ_JIM }
        assertEquals(WaqafDisplayStyle.SOLID_STOP, jimEasy.trailingWaqafDisplay)
        assertEquals(StopEndingTreatment.DROP_VOWEL_SUKUN, jimEasy.words.last().stopEnding)

        val baqarah4Inter = GuidedReadingEngine.analyzeAyah(2, 4, ayah(2, 4), inter)
        val jimInter = baqarah4Inter.chunks.first { it.words.last().trailingWaqaf == WaqafMark.JAIZ_JIM }
        assertEquals(WaqafDisplayStyle.DASHED_OPTIONAL, jimInter.trailingWaqafDisplay)
        assertEquals(StopEndingTreatment.NONE, jimInter.words.last().stopEnding)

        // Level 3 Standard Mushaf restores native glyphs and clears visual overlays
        val standard = GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD)
        val baqarah4Std = GuidedReadingEngine.analyzeAyah(2, 4, ayah(2, 4), standard)
        assertTrue(baqarah4Std.chunks.all { it.words.all { w -> w.spans.isEmpty() && w.maddBadges.isEmpty() } })
        assertTrue(baqarah4Std.chunks.any { it.trailingWaqafDisplay == WaqafDisplayStyle.NATIVE_GLYPH })
    }

    @Test
    fun stopEndingsHandleMadIwadAndTaMarbutahAndDaggerAlifCarriers() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 78:6 مِهٰدًا -> Tanwin Fathah at stop => Mad Iwad 2-beat badge
        val naba6 = GuidedReadingEngine.analyzeAyah(78, 6, ayah(78, 6), easy)
        val lastNaba6 = naba6.chunks.last().words.last()
        assertEquals(StopEndingTreatment.MAD_IWAD_TWO_BEAT, lastNaba6.stopEnding)
        assertTrue(lastNaba6.maddBadges.any { it.label == "2" && !it.isOptionalTwoBeat })

        // 101:1 اَلْقَارِعَةُ -> Ta Marbutah at stop => TA_MARBUTAH_TO_HA + stop harakah span
        val qariah1 = GuidedReadingEngine.analyzeAyah(101, 1, ayah(101, 1), easy)
        val lastQariah1 = qariah1.chunks.last().words.last()
        assertEquals(StopEndingTreatment.TA_MARBUTAH_TO_HA, lastQariah1.stopEnding)
        assertTrue(lastQariah1.spans.any { it.role == CharVisualRole.STOP_HARAKAH })

        // 2:3 الصَّلٰوةَ -> silent carrier و under dagger alif dimmed
        val baqarah3 = GuidedReadingEngine.analyzeAyah(2, 3, ayah(2, 3), easy)
        val salahWord = baqarah3.chunks.flatMap { it.words }.first { it.displayText.contains("صَّلٰوة") }
        val wawIdx = salahWord.displayText.indexOf('\u0648')
        assertTrue(
            "Expected silent carrier و in الصَّلٰوةَ to be dimmed",
            salahWord.spans.any { it.role == CharVisualRole.SILENT_LETTER && wawIdx in it.startIndex until it.endIndexExclusive },
        )

        // 102:1 اَلْهٰىكُمُ -> mid-word bare Alif Maqsurah ى after dagger alif stays full contrast (not dimmed)
        val takathur1 = GuidedReadingEngine.analyzeAyah(102, 1, ayah(102, 1), easy)
        val alhakumu = takathur1.chunks.first().words.first()
        val maksuraIdx = alhakumu.displayText.indexOf('\u0649')
        assertTrue(maksuraIdx >= 0)
        assertFalse(
            "Expected mid-word bare ى after ٰ in اَلْهٰىكُمُ NOT to be dimmed",
            alhakumu.spans.any { it.role == CharVisualRole.SILENT_LETTER && maksuraIdx in it.startIndex until it.endIndexExclusive },
        )

        // 2:5 عَلٰى -> word-final bare Alif Maqsurah ى after dagger alif IS dimmed
        val baqarah5 = GuidedReadingEngine.analyzeAyah(2, 5, ayah(2, 5), easy)
        val alaWord = baqarah5.chunks.flatMap { it.words }.first { it.displayText == "عَلٰى" }
        val alaMaksuraIdx = alaWord.displayText.indexOf('\u0649')
        assertTrue(
            "Expected word-final bare ى after ٰ in عَلٰى to be dimmed",
            alaWord.spans.any { it.role == CharVisualRole.SILENT_LETTER && alaMaksuraIdx in it.startIndex until it.endIndexExclusive },
        )
    }

    @Test
    fun juz30All37SurahsAnalyzeWithExpectedMetrics() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        var totalAyahs = 0
        var totalChunks = 0
        var multiWordChunks = 0
        for (surahNo in 78..114) {
            val ayahs = msiBySurah[surahNo].orEmpty()
            assertTrue("Juz 30 surah $surahNo missing", ayahs.isNotEmpty())
            for (a in ayahs) {
                val analyzed = GuidedReadingEngine.analyzeAyah(surahNo, a.ayahNo, a.text, easy)
                totalAyahs++
                totalChunks += analyzed.chunks.size
                multiWordChunks += analyzed.chunks.count { it.isMultiWordChunk }
            }
        }
        assertEquals(564, totalAyahs)
        assertTrue(totalChunks > 564)
        assertTrue("Expected rich atomic chunking across Juz 30, got $multiWordChunks", multiWordChunks > 100)
    }

    @Test
    fun indonesianTransliterationParsesBoldLongVowelsAndIsRegisteredPrebuilt() {
        assertTrue(TranslUtils.isPrebuilt(TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION))
        assertTrue(TranslUtils.isTransliteration(TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION))

        val parts = parseTranslationText(
            "wa laḍ-ḍ<b>ā</b>llīn",
            TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION,
        )
        assertEquals(
            listOf(
                RichTextPart.Plain("wa laḍ-ḍ"),
                RichTextPart.Bold("ā"),
                RichTextPart.Plain("llīn"),
            ),
            parts,
        )
    }

    @Test
    fun chunkTransliterationAlignerMatchesPhoneticChunksAccurately() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 1:2: [اَلْحَمْدُ] [لِلّٰهِ] [رَبِّ الْعٰلَمِيْنَ]
        val f2 = GuidedReadingEngine.analyzeAyah(1, 2, ayah(1, 2), easy)
        val aligned1_2 = ChunkTransliterationAligner.align(
            f2.chunks,
            "al-ḥamdu lillāhi rabbil-'ālamīn",
        )
        assertEquals(listOf("al-ḥamdu", "lillāhi", "rabbil-'ālamīn"), aligned1_2)

        // 1:7: 6 chunks including multi-word "wa laḍ-ḍ<b>ā</b>llīn"
        val f7 = GuidedReadingEngine.analyzeAyah(1, 7, ayah(1, 7), easy)
        val aligned1_7 = ChunkTransliterationAligner.align(
            f7.chunks,
            "ṣirāṭallażīna an'amta 'alaihim gairil-magḍụbi 'alaihim wa laḍ-ḍ<b>ā</b>llīn",
        )
        assertEquals(f7.chunks.size, aligned1_7.size)
        assertEquals("ṣirāṭallażīna", aligned1_7.first())
        assertEquals("wa laḍ-ḍ<b>ā</b>llīn", aligned1_7.last())

        // 2:5: [اُولٰۤىِٕكَ] [عَلٰى] [هُدًى مِّنْ رَّبِّهِمْ] [وَاُولٰۤىِٕكَ] [هُمُ الْمُفْلِحُوْنَ]
        val b5 = GuidedReadingEngine.analyzeAyah(2, 5, ayah(2, 5), easy)
        val aligned2_5 = ChunkTransliterationAligner.align(
            b5.chunks,
            "ul<b>ā</b>`ika 'alā hudam mir rabbihim wa ul<b>ā</b>`ika humul-mufliḥụn",
        )
        assertEquals(
            listOf(
                "ul<b>ā</b>`ika",
                "'alā",
                "hudam mir rabbihim",
                "wa ul<b>ā</b>`ika",
                "humul-mufliḥụn",
            ),
            aligned2_5,
        )
    }

    @Test
    fun wbwIndonesianTranslationDatasetMapsCleanlyOntoGuidedChunks() {
        val candidates = listOf(
            File("src/commonMain/composeResources/files/msi/wbw_id.tsv"),
            File("shared/src/commonMain/composeResources/files/msi/wbw_id.tsv"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate wbw_id.tsv")
        val parsed = GuidedWbwTranslationRepository.parseTsv(file.readText())
        assertEquals(6236, parsed.size)

        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        // 1:2 -> [اَلْحَمْدُ] [لِلّٰهِ] [رَبِّ الْعٰلَمِيْنَ]
        val f2 = GuidedReadingEngine.analyzeAyah(1, 2, ayah(1, 2), easy)
        val wbw1_2 = parsed[(1L shl 16) or 2L].orEmpty()
        val mapped1_2 = GuidedWbwTranslationRepository.mapToChunks(f2.chunks, wbw1_2)
        assertEquals(listOf("pujian", "bagi Allah", "Tuhan alam semesta"), mapped1_2)

        // 1:6 -> [اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَ]
        val f6 = GuidedReadingEngine.analyzeAyah(1, 6, ayah(1, 6), easy)
        val wbw1_6 = parsed[(1L shl 16) or 6L].orEmpty()
        val mapped1_6 = GuidedWbwTranslationRepository.mapToChunks(f6.chunks, wbw1_6)
        assertEquals(listOf("tunjukkan kami jalan lurus"), mapped1_6)
    }

    @Test
    fun lpmqMsiScriptOptionIsRegisteredAndAlignsWordsCleanly() {
        assertTrue(QuranScripts.LPMQ_MSI in QuranScripts.supported)
        assertTrue(QuranScriptUtils.SCRIPT_LPMQ_MSI in QuranScriptUtils.availableScripts())
        assertFalse(QuranScriptUtils.SCRIPT_LPMQ_MSI.isQuranAtlasScript())
        assertFalse(QuranScriptUtils.SCRIPT_LPMQ_MSI.isKFQPCScript())
        assertEquals(1, QuranScriptUtils.SCRIPT_LPMQ_MSI.toQuranMushafId(null))

        val exact = MsiQuranRepository.buildAlignedWordEntities(
            ayahId = 1001,
            ayahNo = 1,
            msiText = ayah(1, 1),
            targetWordCountExcludingEnd = 4,
        )
        assertEquals(5, exact.size)
        assertEquals("بِسْمِ", exact[0].text)
        assertTrue(exact.last().isLastWordOfAyah)
        assertEquals("\u06DD١", exact.last().text)

        // When target < word count, all words are packed cleanly without dropping text
        val packed = MsiQuranRepository.buildAlignedWordEntities(
            ayahId = 1001,
            ayahNo = 1,
            msiText = ayah(1, 1),
            targetWordCountExcludingEnd = 3,
        )
        assertEquals(4, packed.size)
        assertTrue(packed.last().isLastWordOfAyah)
        assertEquals(ayah(1, 1), packed.dropLast(1).joinToString(" ") { it.text })

        // When target > word count, all MSI words are preserved and end index matches target
        val sparse = MsiQuranRepository.buildAlignedWordEntities(
            ayahId = 1001,
            ayahNo = 1,
            msiText = ayah(1, 1),
            targetWordCountExcludingEnd = 6,
        )
        assertEquals(5, sparse.size)
        assertEquals(6, sparse.last().wordIndex)
        assertTrue(sparse.last().isLastWordOfAyah)
    }

    @Test
    fun madd4DistinguishesWavySignsFromNonObviousStopMadds() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // Mad Wajib (جَاۤءَ in 110:1) has wavy sign
        val nashr1 = GuidedReadingEngine.analyzeAyah(110, 1, ayah(110, 1), easy)
        val jaa = nashr1.chunks.flatMap { it.words }[1]
        val wajibBadge = jaa.maddBadges.firstOrNull { it.label == "4" }
        assertNotNull(wajibBadge)
        assertTrue(wajibBadge!!.hasWavyMaddSign)

        // Mad 'Aridh Lissukun (الْعٰلَمِيْنَ at end of 1:2) has NO wavy sign
        val fatihah2 = GuidedReadingEngine.analyzeAyah(1, 2, ayah(1, 2), easy)
        val alamin = fatihah2.chunks.flatMap { it.words }.last()
        val aridhBadge = alamin.maddBadges.firstOrNull { it.label == "4" }
        assertNotNull("Expected 4-beat Mad 'Aridh Lissukun badge on الْعٰلَمِيْنَ", aridhBadge)
        assertFalse(aridhBadge!!.hasWavyMaddSign)

        // Mad Lin (قُرَيْشٍ at end of 106:1) has NO wavy sign
        val quraish1 = GuidedReadingEngine.analyzeAyah(106, 1, ayah(106, 1), easy)
        val quraishWord = quraish1.chunks.flatMap { it.words }.last()
        val linBadge = quraishWord.maddBadges.firstOrNull { it.label == "4" }
        assertNotNull("Expected 4-beat Mad Lin badge on قُرَيْشٍ", linBadge)
        assertFalse(linBadge!!.hasWavyMaddSign)
    }

    @Test
    fun allahAlifToggleAndMuqattaahAndMadd6WaveAndPartialTanwinDimEmitCleanly() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        assertTrue(easy.ghostVowelsEnabled)
        assertTrue(easy.boldMadd6WaveEnabled)
        assertTrue(easy.dimLafdzulJalalahAlif)

        // 1:1 اللّٰهِ with dimLafdzulJalalahAlif=true dims ONLY the leading silent Alif, NOT للّٰه
        val f1 = GuidedReadingEngine.analyzeAyah(1, 1, ayah(1, 1), easy)
        val allahWord = f1.chunks.flatMap { it.words }[1]
        val allahSilent = allahWord.spans.filter { it.role == CharVisualRole.SILENT_LETTER }
        assertEquals(1, allahSilent.size)
        assertEquals('ا', allahWord.displayText[allahSilent.first().startIndex])

        // 1:1 اللّٰهِ with dimLafdzulJalalahAlif=false has zero SILENT_LETTER spans
        val f1NoDim = GuidedReadingEngine.analyzeAyah(1, 1, ayah(1, 1), easy.copy(dimLafdzulJalalahAlif = false))
        val allahWordNoDim = f1NoDim.chunks.flatMap { it.words }[1]
        assertTrue(
            "Lafdzul Jalalah اللّٰهِ should not be dimmed when toggle is off",
            allahWordNoDim.spans.none { it.role == CharVisualRole.SILENT_LETTER },
        )

        // 2:1 الۤمّۤ (Huruf Muqatta'ah) must NOT get a bogus Hamzatul Wasl ghostStartVowel ("i")
        val baqarah1 = GuidedReadingEngine.analyzeAyah(2, 1, ayah(2, 1), easy.copy(ghostVowelsEnabled = true))
        val almWord = baqarah1.chunks.flatMap { it.words }.first()
        assertEquals(null, almWord.ghostStartVowel)

        // 1:7 الضَّاۤلِّيْنَ emits MADD6_WAVE span
        val f7 = GuidedReadingEngine.analyzeAyah(1, 7, ayah(1, 7), easy)
        val daallin = f7.chunks.flatMap { it.words }.last()
        assertTrue(
            "Expected MADD6_WAVE span on الضَّاۤلِّيْنَ",
            daallin.spans.any { it.role == CharVisualRole.MADD6_WAVE },
        )

        // 104:1 وَيْلٌ لِّكُلِّ emits PartialTanwinDim(IDGHAM, 'ُ')
        val h1 = GuidedReadingEngine.analyzeAyah(104, 1, ayah(104, 1), easy)
        val wailun = h1.chunks.flatMap { it.words }[0]
        assertEquals(TanwinDimReason.IDGHAM, wailun.partialTanwinDim?.reason)
        assertEquals('\u064F', wailun.partialTanwinDim?.replacementSingleVowel)

        // 110:2 اَفْوَاجًا emits PartialTanwinDim(MAD_IWAD, 'َ')
        val n2 = GuidedReadingEngine.analyzeAyah(110, 2, ayah(110, 2), easy)
        val afwajan = n2.chunks.flatMap { it.words }.last()
        assertEquals(TanwinDimReason.MAD_IWAD, afwajan.partialTanwinDim?.reason)
        assertEquals('\u064E', afwajan.partialTanwinDim?.replacementSingleVowel)
    }

    @Test
    fun beginnerTrapsSajdahGharibIqlabMuqattaahAndIntraWordMerges() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 1. Leading Nun Wiqayah ۨ at verse start (104:2 ۨالَّذِيْ) is omitted + Hamzatul Wasl gets 'a'
        val h2 = GuidedReadingEngine.analyzeAyah(104, 2, ayah(104, 2), easy)
        val alladhi = h2.chunks.first().words.first()
        assertFalse(alladhi.displayText.startsWith('\u06E8'))
        assertEquals("a", alladhi.ghostStartVowel)
        assertFalse(alladhi.hasMidVerseNunWiqayah)

        // 2. Huruf Muqatta'ah spelling hints (2:1, 19:1, 42:2)
        val b1 = GuidedReadingEngine.analyzeAyah(2, 1, ayah(2, 1), easy)
        assertTrue(b1.chunks.first().words.first().wordHints.any { it.contains("Lām (6)") && it.contains("Mīm (6)") })
        val s42a2 = GuidedReadingEngine.analyzeAyah(42, 2, ayah(42, 2), easy)
        assertTrue(s42a2.chunks.first().words.first().wordHints.any { it.contains("'Aīn (6)") && it.contains("Qāf (6)") })

        // 3. Iqlab flag (intra-word 104:4 لَيُنْۢبَذَنَّ and cross-word 7:69 مِنْۢ بَعْدِ)
        val h4 = GuidedReadingEngine.analyzeAyah(104, 4, ayah(104, 4), easy)
        assertTrue(h4.chunks.flatMap { it.words }.any { it.hasIqlab })
        val a7_69 = GuidedReadingEngine.analyzeAyah(7, 69, ayah(7, 69), easy)
        assertTrue(a7_69.chunks.flatMap { it.words }.any { it.hasIqlab })

        // 4. Gharib badges & hints (11:41 Imalah, 12:11 Isymam, 41:44 Tashil, 49:11 Naql, 2:245 Sin)
        val hud41 = GuidedReadingEngine.analyzeAyah(11, 41, ayah(11, 41), easy)
        assertTrue(hud41.chunks.flatMap { it.words }.any { it.gharibBadge == "Read 'rē'" && it.gharibBadgeId == "Baca 'rē'" })
        val yusuf11 = GuidedReadingEngine.analyzeAyah(12, 11, ayah(12, 11), easy)
        assertTrue(yusuf11.chunks.flatMap { it.words }.any { it.gharibBadge == "Round lips" && it.gharibBadgeId == "Monyongkan bibir" })
        val fussilat44 = GuidedReadingEngine.analyzeAyah(41, 44, ayah(41, 44), easy)
        assertTrue(fussilat44.chunks.flatMap { it.words }.any { it.gharibBadge == "Soften 2nd 'a'" && it.gharibBadgeId == "Lunakkan hamzah" })
        val hujurat11 = GuidedReadingEngine.analyzeAyah(49, 11, ayah(49, 11), easy)
        assertTrue(hujurat11.chunks.flatMap { it.words }.any { it.gharibBadge == "Read 'lismu'" && it.gharibBadgeId == "Baca 'lismu'" })
        val b245 = GuidedReadingEngine.analyzeAyah(2, 245, ayah(2, 245), easy)
        assertTrue(b245.chunks.flatMap { it.words }.any { it.gharibBadge == "Read 's'" && it.gharibBadgeId == "Baca 's'" })

        // 5. Sajdah Tilawah (all 15 verses — check 7:206 and 96:19)
        val alaq19 = GuidedReadingEngine.analyzeAyah(96, 19, ayah(96, 19), easy)
        assertTrue(alaq19.chunks.last().hasSajdah)
        val araf206 = GuidedReadingEngine.analyzeAyah(7, 206, ayah(7, 206), easy)
        assertTrue(araf206.chunks.last().hasSajdah)

        // 6. Intra-word consonant merges:
        //    - 77:20 نَخْلُقْكُّمْ (Idgham Kamil): قْ dimmed AND Qalqalah suppressed
        val mursalat20 = GuidedReadingEngine.analyzeAyah(77, 20, ayah(77, 20), easy)
        val nakhluq = mursalat20.chunks.flatMap { it.words }.first { it.displayText.contains("نَخْلُق") }
        val qafIdx = nakhluq.displayText.indexOf('\u0642')
        assertTrue(nakhluq.spans.any { it.role == CharVisualRole.SILENT_LETTER && qafIdx in it.startIndex until it.endIndexExclusive })
        assertFalse(nakhluq.spans.any { it.role == CharVisualRole.QALQALAH && qafIdx in it.startIndex until it.endIndexExclusive })

        //    - 2:233 اَرَدْتُّمْ (Idgham Kamil): دْ dimmed AND Qalqalah suppressed
        val b233 = GuidedReadingEngine.analyzeAyah(2, 233, ayah(2, 233), easy)
        val aradtum = b233.chunks.flatMap { it.words }.first { it.displayText.contains("اَرَدْت") }
        val dalIdx = aradtum.displayText.indexOf('\u062F')
        assertTrue(aradtum.spans.any { it.role == CharVisualRole.SILENT_LETTER && dalIdx in it.startIndex until it.endIndexExclusive })
        assertFalse(aradtum.spans.any { it.role == CharVisualRole.QALQALAH && dalIdx in it.startIndex until it.endIndexExclusive })

        //    - 5:28 بَسَطْتَّ (Idgham Naqis): طْ NOT dimmed, Qalqalah suppressed
        val maidah28 = GuidedReadingEngine.analyzeAyah(5, 28, ayah(5, 28), easy)
        val basatta = maidah28.chunks.flatMap { it.words }.first { it.displayText.contains("بَسَطْت") }
        val ttaIdx = basatta.displayText.indexOf('\u0637')
        assertFalse(basatta.spans.any { it.role == CharVisualRole.SILENT_LETTER && ttaIdx in it.startIndex until it.endIndexExclusive })
        assertFalse(basatta.spans.any { it.role == CharVisualRole.QALQALAH && ttaIdx in it.startIndex until it.endIndexExclusive })

        // 7. 106:2 اٖلٰفِهِمْ starts with Alif + Subscript Alef (Mad Badal 'ī', Hamzatul Qat'), NOT Hamzatul Wasl
        val quraysh2 = GuidedReadingEngine.analyzeAyah(106, 2, ayah(106, 2), easy)
        val ilafihim = quraysh2.chunks.first().words.first()
        assertEquals(null, ilafihim.ghostStartVowel)
        assertFalse(ilafihim.spans.any { it.role == CharVisualRole.SILENT_LETTER && 0 in it.startIndex until it.endIndexExclusive })

        // 8. 46:4 ائْتُوْنِيْ temporary dammah -> ghost vowel MUST be kasrah 'i', never 'u'
        val ahqaf4 = GuidedReadingEngine.analyzeAyah(46, 4, ayah(46, 4), easy)
        val ituni = ahqaf4.chunks.flatMap { it.words }.first { it.displayText.contains("ائْتُوْنِيْ") }
        assertEquals("i", ituni.ghostStartVowel)

        // 9. 7:8 ِۨالْحَقُّۚ strips both ۨ and its kasrah ِ cleanly (no orphan leading kasrah)
        val araf8 = GuidedReadingEngine.analyzeAyah(7, 8, ayah(7, 8), easy)
        val alhaqqu = araf8.chunks.flatMap { it.words }.first { it.displayText.contains("الْحَق") }
        assertEquals('\u0627', alhaqqu.displayText.first())
        assertTrue(alhaqqu.hasMidVerseNunWiqayah)

        // 10. 2:178 فَاتِّبَاعٌ ۢبِالْمَعْرُوْفِ moves leading ۢ onto wordA and links Iqlab
        val b178 = GuidedReadingEngine.analyzeAyah(2, 178, ayah(2, 178), easy)
        val iqlabChunk178 = b178.chunks.first { it.words.any { w -> w.displayText.contains("فَاتِّبَاعٌ") } }
        assertTrue(CrossWordLinkType.IQLAB in iqlabChunk178.linkReasons)
        val wordA178 = iqlabChunk178.words.first { it.displayText.contains("فَاتِّبَاعٌ") }
        val wordB178 = iqlabChunk178.words.first { it.displayText.contains("بِالْمَعْرُوْفِ") }
        assertTrue('\u06E2' in wordA178.displayText)
        assertTrue(wordA178.hasIqlab)
        assertFalse(wordB178.displayText.startsWith('\u06E2'))

        // 11. 2:95 اَبَدًاۢ بِمَا (tanwin fathah + carrier alif + ۢ) detects Iqlab cleanly
        val b95 = GuidedReadingEngine.analyzeAyah(2, 95, ayah(2, 95), easy)
        val abadanChunk = b95.chunks.first { it.words.any { w -> w.displayText.contains("اَبَدًا") } }
        assertTrue(CrossWordLinkType.IQLAB in abadanChunk.linkReasons)
        assertTrue(abadanChunk.words.first { it.displayText.contains("اَبَدًا") }.hasIqlab)

        // 12. 7:196 وَلِيِّ َۧ اللّٰهُ attaches َۧ onto وَلِيِّ (with 2×NBSP LPMQ clearance) instead of standalone pill
        val araf196 = GuidedReadingEngine.analyzeAyah(7, 196, ayah(7, 196), easy)
        val waliyyi = araf196.chunks.flatMap { it.words }.first { it.displayText.contains("وَلِيِّ") }
        assertTrue(waliyyi.displayText.endsWith("\u00A0\u00A0\u06E7\u064E"))

        // 13. 3:83 وَلَهٗ ٓ اَسْلَمَ and 10:107 لَهٗ ٓاِلَّا attach ٓ onto هٗ and detect Mad Shilah Thawilah
        val imran83 = GuidedReadingEngine.analyzeAyah(3, 83, ayah(3, 83), easy)
        assertTrue(imran83.chunks.any { CrossWordLinkType.MAD_SHILAH_THAWILAH in it.linkReasons })
        val yunus107 = GuidedReadingEngine.analyzeAyah(10, 107, ayah(10, 107), easy)
        assertTrue(yunus107.chunks.any { CrossWordLinkType.MAD_SHILAH_THAWILAH in it.linkReasons })

        // 14. 2:141 end-of-Juz marker ۔ (U+06D4) is stripped as a structural marker, not rendered as a word
        val b141 = GuidedReadingEngine.analyzeAyah(2, 141, ayah(2, 141), easy)
        assertFalse(b141.chunks.flatMap { it.words }.any { '\u06D4' in it.displayText })

        // 15. 3:144 رَسُوْلٌۚ extracts internal waqaf before final harakah and splits the chunk cleanly
        val imran144 = GuidedReadingEngine.analyzeAyah(3, 144, ayah(3, 144), easy)
        val rasulWord = imran144.chunks.flatMap { it.words }.first { it.displayText.contains("رَسُوْل") }
        assertEquals("رَسُوْلٌ", rasulWord.displayText)
        assertEquals(WaqafMark.JAIZ_JIM, rasulWord.trailingWaqaf)
        assertEquals(WaqafDisplayStyle.SOLID_STOP, rasulWord.waqafDisplay)

        // 16. Prefixed Hamzatul Wasl before shaddah or sukun (e.g. 2:178 فَاتِّبَاعٌۢ, 2:34 وَاسْتَكْبَرَ):
        //     the silent Alif after فَ/وَ MUST be dimmed and NEVER given a 2-beat Madd badge
        val fattiba = wordA178
        val alifIdx178 = fattiba.displayText.indexOf('\u0627')
        assertTrue(
            "Expected prefixed Hamzatul Wasl Alif in فَاتِّبَاعٌۢ to be dimmed",
            fattiba.spans.any { it.role == CharVisualRole.SILENT_LETTER && alifIdx178 in it.startIndex until it.endIndexExclusive },
        )
        assertFalse(
            "Expected no Madd 2 on silent Alif in فَاتِّبَاعٌۢ",
            fattiba.maddBadges.any { it.anchorCharIndex == alifIdx178 },
        )
        val b34 = GuidedReadingEngine.analyzeAyah(2, 34, ayah(2, 34), easy)
        val wastakbara = b34.chunks.flatMap { it.words }.first { it.displayText.contains("وَاسْتَكْبَر") }
        val alifIdx34 = wastakbara.displayText.indexOf('\u0627')
        assertTrue(
            "Expected prefixed Hamzatul Wasl Alif in وَاسْتَكْبَرَ to be dimmed",
            wastakbara.spans.any { it.role == CharVisualRole.SILENT_LETTER && alifIdx34 in it.startIndex until it.endIndexExclusive },
        )
        assertFalse(
            "Expected no Madd 2 on silent Alif in وَاسْتَكْبَرَ",
            wastakbara.maddBadges.any { it.anchorCharIndex == alifIdx34 },
        )
    }

    @Test
    fun all6236AyahsHaveZeroTokenizationOrGhostVowelMismatchesVsStudyMode() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        val waqafChars = WaqafMark.entries.map { it.nativeChar }.toSet()
        fun isCombining(ch: Char): Boolean {
            val cp = ch.code
            return (cp in 0x064B..0x065F) ||
                    cp == 0x0670 ||
                    (cp in 0x06D6..0x06ED && cp != 0x06DE && cp != 0x06E9) ||
                    (cp in 0x08D4..0x08FF)
        }

        for ((surahNo, ayahs) in msiBySurah) {
            for (a in ayahs) {
                val loc = "$surahNo:${a.ayahNo}"
                val guided = GuidedReadingEngine.analyzeAyah(surahNo, a.ayahNo, a.text, easy)
                val words = guided.chunks.flatMap { it.words }
                for (w in words) {
                    val t = w.displayText
                    assertFalse(
                        "$loc has orphan leading combining mark in '$t'",
                        t.isNotEmpty() && isCombining(t.first()),
                    )
                    assertFalse(
                        "$loc has zero-base-letter word '$t'",
                        t.all { isCombining(it) || it == '\u06D4' || it.isWhitespace() },
                    )
                    assertFalse(
                        "$loc leaves raw waqaf mark in displayText '$t'",
                        t.any { it in waqafChars },
                    )
                    assertFalse(
                        "$loc leaves U+06D4 end-of-Juz marker in displayText '$t'",
                        '\u06D4' in t,
                    )
                    if (w.ghostStartVowel != null) {
                        val alifIdx = t.indexOfFirst { it == '\u0627' || it == '\u0671' }
                        assertEquals("$loc ghost vowel must target index 0 Alif in '$t'", 0, alifIdx)
                        assertFalse(
                            "$loc ghost vowel collides with existing mark on Alif in '$t'",
                            t.length > 1 && isCombining(t[1]),
                        )
                    }
                    for (span in w.spans) {
                        if (span.role == CharVisualRole.STOP_HARAKAH) continue
                        assertFalse(
                            "$loc ${span.role} starts on combining mark in '$t'",
                            span.startIndex in t.indices && isCombining(t[span.startIndex]),
                        )
                        assertFalse(
                            "$loc ${span.role} ends before combining mark in '$t'",
                            span.endIndexExclusive in t.indices && isCombining(t[span.endIndexExclusive]),
                        )
                    }
                }
            }
        }
    }

    @Test
    fun all6236AyahsHaveExactMsiToUthmaniWordAlignment() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        val nonExactAyahs = LinkedHashSet<Pair<Int, Int>>()

        for ((surahNo, ayahs) in msiBySurah) {
            for (a in ayahs) {
                val wbwKey = (surahNo.toLong() shl 16) or a.ayahNo.toLong()
                val wbwWords = wbwByAyah[wbwKey]
                    ?: error("Missing WBW entry for $surahNo:${a.ayahNo}")
                val guided = GuidedReadingEngine.analyzeAyah(surahNo, a.ayahNo, a.text, easy)
                val msiCount = guided.chunks.sumOf { it.words.size }
                val uthCount = wbwWords.size

                if (msiCount != uthCount) {
                    nonExactAyahs.add(surahNo to a.ayahNo)
                    val rule = MsiQuranRepository.MAQTU_MAWSUL_RULES[surahNo to a.ayahNo]
                    assertNotNull("Unexpected word-count mismatch at $surahNo:${a.ayahNo} (MSI=$msiCount, UTH=$uthCount)", rule)
                    assertEquals(
                        "Maqtu'/Mawsul delta mismatch at $surahNo:${a.ayahNo}",
                        uthCount,
                        msiCount + rule!!.delta,
                    )
                }

                // Verify Study Mode aligned entities preserve every single MSI word with exact indices
                val aligned = MsiQuranRepository.buildAlignedWordEntities(
                    ayahId = 1,
                    ayahNo = a.ayahNo,
                    msiText = a.text,
                    targetWordCountExcludingEnd = uthCount,
                    surahNo = surahNo,
                )
                assertTrue("$surahNo:${a.ayahNo} must end with rosette", aligned.last().isLastWordOfAyah)
                assertEquals("$surahNo:${a.ayahNo} rosette index must equal Uthmani count", uthCount, aligned.last().wordIndex)
            }
        }

        // Only the 6 authentic Maqtu'/Mawsul Rasm ayahs differ across the entire Quran
        assertEquals(MsiQuranRepository.MAQTU_MAWSUL_RULES.keys, nonExactAyahs)

        // Spot-check exact Maqtu' merge (4:78: اَيْنَ + مَا -> slot 0; remaining 35 words stay 1:1!)
        val aligned478 = MsiQuranRepository.buildAlignedWordEntities(
            ayahId = 1,
            ayahNo = 78,
            msiText = ayah(4, 78),
            targetWordCountExcludingEnd = 36,
            surahNo = 4,
        )
        assertEquals("اَيْنَ مَا", aligned478[0].text)
        assertEquals(0, aligned478[0].wordIndex)
        assertEquals("تَكُوْنُوْا", aligned478[1].text)
        assertEquals(1, aligned478[1].wordIndex)

        // Spot-check exact Mawsul mapping + WBW merge (15:7: لَوْمَا -> slots 0..1; تَأْتِيْنَا -> slot 2)
        val aligned157 = MsiQuranRepository.buildAlignedWordEntities(
            ayahId = 1,
            ayahNo = 7,
            msiText = ayah(15, 7),
            targetWordCountExcludingEnd = 8,
            surahNo = 15,
        )
        assertEquals("لَوْمَا", aligned157[0].text)
        assertEquals(0, aligned157[0].wordIndex)
        assertEquals("تَأْتِيْنَا", aligned157[1].text)
        assertEquals(2, aligned157[1].wordIndex)

        val mergedWbw157 = MsiQuranRepository.mergeWbwForMergedMsiWords(
            surahNo = 15,
            ayahNo = 7,
            wbwByWordIndex = mapOf(
                0 to WbwWordEntity(ayahId = 1, wbwId = "id", wordIndex = 0, translation = "mengapa", transliteration = "law"),
                1 to WbwWordEntity(ayahId = 1, wbwId = "id", wordIndex = 1, translation = "tidak", transliteration = "ma"),
                2 to WbwWordEntity(ayahId = 1, wbwId = "id", wordIndex = 2, translation = "kamu datangkan", transliteration = "ta'tina"),
            ),
        )
        assertEquals("mengapa tidak", mergedWbw157[0]?.translation)
        assertEquals("law ma", mergedWbw157[0]?.transliteration)

        // Spot-check Guided chunk WBW & audio segment bounds on 15:7
        val guided157 = GuidedReadingEngine.analyzeAyah(15, 7, ayah(15, 7), easy)
        val wbw157 = wbwByAyah[(15L shl 16) or 7L]!!
        val chunkTrans157 = GuidedWbwTranslationRepository.mapToChunks(guided157.chunks, wbw157)
        assertTrue(
            "15:7 first chunk should contain merged 'mengapa tidak', got '${chunkTrans157.first()}'",
            chunkTrans157.first().startsWith("mengapa tidak"),
        )
        val fakeSegs = (0 until 8).map { idx ->
            VerseSegment(index = idx + 1, startMs = idx * 1000L, endMs = (idx + 1) * 1000L)
        }
        val audioRange = GuidedChunkAudioPlayer.resolveSegmentBounds(
            segments = fakeSegs,
            verseStartMs = 0L,
            verseEndMs = 8000L,
            startWordIdx = 1,
            endWordIdx = 1,
            totalWordsInAyah = 7,
            surahNo = 15,
            ayahNo = 7,
        )
        // MSI word 1 (تَأْتِيْنَا) maps to Uthmani segment 2 (2000..3000ms, padded -40/+65)
        assertEquals(1960L to 3065L, audioRange)

        // Spot-check fixed whitespace typo 56:51 الضَّاۤلُّوْنَ is intact and gets Mad Lazim 6-beat badge
        val guided5651 = GuidedReadingEngine.analyzeAyah(56, 51, ayah(56, 51), easy)
        val dallun = guided5651.chunks.flatMap { it.words }.first { "الضَّاۤلُّوْنَ" in it.displayText }
        assertTrue(
            "56:51 الضَّاۤلُّوْنَ should detect 6-beat Mad Lazim after fixing mid-word space typo",
            dallun.maddBadges.any { it.label == "6" },
        )
    }

    @Test
    fun intermediateModeHonorsVerseEndLaWhileEasyModeStopsSafely() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        val inter = GuidedReadingConfig.forPreset(GuidedAssistPreset.INTERMEDIATE)

        // 107:4 فَوَيْلٌ لِّلْمُصَلِّيْنَۙ has verse-end NO_STOP_LA (ۙ)
        val maun4Easy = GuidedReadingEngine.analyzeAyah(107, 4, ayah(107, 4), easy)
        val lastChunkEasy = maun4Easy.chunks.last()
        assertTrue("Easy mode must stop safely at verse end 107:4", lastChunkEasy.endsWithStop)
        assertEquals(WaqafDisplayStyle.NONE, lastChunkEasy.trailingWaqafDisplay)
        assertEquals(StopEndingTreatment.DROP_VOWEL_SUKUN, lastChunkEasy.words.last().stopEnding)

        val maun4Inter = GuidedReadingEngine.analyzeAyah(107, 4, ayah(107, 4), inter)
        val lastChunkInter = maun4Inter.chunks.last()
        assertFalse("Intermediate mode must honor verse-end لا on 107:4", lastChunkInter.endsWithStop)
        assertEquals(WaqafDisplayStyle.NO_STOP_FLOW, lastChunkInter.trailingWaqafDisplay)
        assertEquals(StopEndingTreatment.NONE, lastChunkInter.words.last().stopEnding)
        assertTrue(
            "Intermediate verse-end لا should not emit Mad 'Aridh 4-beat stop badge",
            lastChunkInter.words.last().maddBadges.none { it.label == "4" },
        )

        // 1:2 الْعٰلَمِيْنَۙ also has verse-end لا -> Intermediate shows NO_STOP_FLOW without stop-harakah dim
        val fatihah2Inter = GuidedReadingEngine.analyzeAyah(1, 2, ayah(1, 2), inter)
        assertEquals(WaqafDisplayStyle.NO_STOP_FLOW, fatihah2Inter.chunks.last().trailingWaqafDisplay)
        assertEquals(StopEndingTreatment.NONE, fatihah2Inter.chunks.last().words.last().stopEnding)

        // 1:4 الدِّيْنِۗ does NOT have لا -> Intermediate still stops cleanly
        val fatihah4Inter = GuidedReadingEngine.analyzeAyah(1, 4, ayah(1, 4), inter)
        assertTrue(fatihah4Inter.chunks.last().endsWithStop)
        assertEquals(WaqafDisplayStyle.NONE, fatihah4Inter.chunks.last().trailingWaqafDisplay)
        assertEquals(StopEndingTreatment.DROP_VOWEL_SUKUN, fatihah4Inter.chunks.last().words.last().stopEnding)
    }

    @Test
    fun hafsShatibiyyahEdgeCasesAreAccurateAcrossCorpus() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 1. All 6 Mad Farq verses (Hafs Shatibiyyah primary reading = 6-beat Mad Lazim)
        val madFarqSpots = listOf(
            Triple(6, 143, "ءٰۤالذَّكَرَيْنِ"),
            Triple(6, 144, "ءٰۤالذَّكَرَيْنِ"),
            Triple(10, 51, "اٰۤلْـٰٔنَ"),
            Triple(10, 59, "ءٰۤاللّٰهُ"),
            Triple(10, 91, "اٰۤلْـٰٔنَ"),
            Triple(27, 59, "ءٰۤاللّٰهُ"),
        )
        for ((s, a, needle) in madFarqSpots) {
            val analyzed = GuidedReadingEngine.analyzeAyah(s, a, ayah(s, a), easy)
            val word = analyzed.chunks.flatMap { it.words }.first { needle in it.displayText }
            assertTrue(
                "Expected 6-beat Mad Farq badge on $s:$a $needle, got ${word.maddBadges}",
                word.maddBadges.any { it.label == "6" },
            )
            assertTrue(
                "Expected MADD6_WAVE span on $s:$a $needle",
                word.spans.any { it.role == CharVisualRole.MADD6_WAVE },
            )
            if (needle.startsWith("ءٰۤا")) {
                val silentAlifPos = word.displayText.indexOf('\u0627')
                assertTrue(
                    "Expected silent Hamzatul Wasl ا dimmed in $s:$a $needle",
                    word.spans.any {
                        it.role == CharVisualRole.SILENT_LETTER &&
                            silentAlifPos in it.startIndex until it.endIndexExclusive
                    },
                )
            }
        }

        // 2. 49:11 Naql (بِئْسَ الِاسْمُ): both leading ا and internal silent ا after لِ are dimmed
        val hujurat11 = GuidedReadingEngine.analyzeAyah(49, 11, ayah(49, 11), easy)
        val alismu = hujurat11.chunks.flatMap { it.words }.first { "الِاسْمُ" in it.displayText }
        val firstAlif = alismu.displayText.indexOf('\u0627')
        val secondAlif = alismu.displayText.indexOf('\u0627', startIndex = firstAlif + 1)
        assertTrue(firstAlif >= 0 && secondAlif > firstAlif)
        assertTrue(
            "Expected leading ا in 49:11 الِاسْمُ to be dimmed",
            alismu.spans.any { it.role == CharVisualRole.SILENT_LETTER && firstAlif in it.startIndex until it.endIndexExclusive },
        )
        assertTrue(
            "Expected internal silent ا in 49:11 الِاسْمُ to be dimmed",
            alismu.spans.any { it.role == CharVisualRole.SILENT_LETTER && secondAlif in it.startIndex until it.endIndexExclusive },
        )

        // 3. 77:20 نَخْلُقْكُّمْ (Hafs Shatibiyyah Idgham Kamil): قْ dimmed, Qalqalah suppressed
        val mursalat20 = GuidedReadingEngine.analyzeAyah(77, 20, ayah(77, 20), easy)
        val nakhluqkum = mursalat20.chunks.flatMap { it.words }.first { "نَخْلُقْكُّمْ" in it.displayText }
        val qafIdx = nakhluqkum.displayText.indexOf('\u0642')
        assertTrue(
            "Expected قْ in 77:20 نَخْلُقْكُّمْ to be dimmed (Idgham Kamil)",
            nakhluqkum.spans.any { it.role == CharVisualRole.SILENT_LETTER && qafIdx in it.startIndex until it.endIndexExclusive },
        )
        assertFalse(
            "Qalqalah must be suppressed on merged قْ in 77:20 نَخْلُقْكُّمْ",
            nakhluqkum.hasQalqalah,
        )

        // 4. 11:42 ارْكَبْ مَّعَنَا (Hafs Shatibiyyah Idgham Mutajanisayn): بْ dimmed, Qalqalah suppressed
        val hud42 = GuidedReadingEngine.analyzeAyah(11, 42, ayah(11, 42), easy)
        val irkab = hud42.chunks.flatMap { it.words }.first { "ارْكَبْ" in it.displayText }
        assertFalse("Qalqalah must be suppressed on merged بْ in 11:42 ارْكَبْ مَّعَنَا", irkab.hasQalqalah)

        // 5. Sifr Mustathil (۠) at stops (33:10, 33:66, 33:67, 76:15): stays undimmed + emits 2-beat Madd
        val sifrStopSpots = listOf(
            Triple(33, 10, "الظُّنُوْنَا۠"),
            Triple(33, 66, "الرَّسُوْلَا۠"),
            Triple(33, 67, "السَّبِيْلَا۠"),
            Triple(76, 15, "قَوَارِيْرَا۠"),
        )
        for ((s, a, needle) in sifrStopSpots) {
            val analyzed = GuidedReadingEngine.analyzeAyah(s, a, ayah(s, a), easy)
            val word = analyzed.chunks.flatMap { it.words }.first { needle in it.displayText }
            val sifrAlifIdx = word.displayText.lastIndexOf('\u0627')
            assertFalse(
                "Sifr Mustathil alif at stop in $s:$a $needle must NOT be dimmed",
                word.spans.any { it.role == CharVisualRole.SILENT_LETTER && sifrAlifIdx in it.startIndex until it.endIndexExclusive },
            )
            assertTrue(
                "Sifr Mustathil alif at stop in $s:$a $needle should emit 2-beat Madd badge",
                word.maddBadges.any { it.label == "2" && it.anchorCharIndex == sifrAlifIdx },
            )
        }

        // 5b. Sifr Mustathil mid-verse (18:38 لٰكِنَّا۠) & Sifr Mustadir (76:16 قَوَارِيْرَا۟): MUST be dimmed
        val kahf38 = GuidedReadingEngine.analyzeAyah(18, 38, ayah(18, 38), easy)
        val lakinna = kahf38.chunks.first().words.first()
        val lakinnaAlif = lakinna.displayText.lastIndexOf('\u0627')
        assertTrue(
            "Mid-verse Sifr Mustathil in 18:38 لٰكِنَّا۠ must be dimmed",
            lakinna.spans.any { it.role == CharVisualRole.SILENT_LETTER && lakinnaAlif in it.startIndex until it.endIndexExclusive },
        )
        val insan16 = GuidedReadingEngine.analyzeAyah(76, 16, ayah(76, 16), easy)
        val qawarira16 = insan16.chunks.first().words.first()
        val qaw16Alif = qawarira16.displayText.lastIndexOf('\u0627')
        assertTrue(
            "Sifr Mustadir in 76:16 قَوَارِيْرَا۟ must be dimmed",
            qawarira16.spans.any { it.role == CharVisualRole.SILENT_LETTER && qaw16Alif in it.startIndex until it.endIndexExclusive },
        )

        // 6. Unique Hafs Shilah exceptions: 25:69 فِيْهٖ (has 2-beat Shilah) vs 39:7 يَرْضَهُ (no Shilah)
        val furqan69 = GuidedReadingEngine.analyzeAyah(25, 69, ayah(25, 69), easy)
        val fihi = furqan69.chunks.flatMap { it.words }.first { "فِيْهٖ" in it.displayText }
        val hehIdx69 = fihi.displayText.indexOf('\u0647')
        assertTrue(
            "25:69 فِيْهٖ must emit unique Hafs 2-beat Mad Shilah Qashirah",
            fihi.maddBadges.any { it.label == "2" && it.anchorCharIndex == hehIdx69 },
        )
        val zumar7 = GuidedReadingEngine.analyzeAyah(39, 7, ayah(39, 7), easy)
        val yardahu = zumar7.chunks.flatMap { it.words }.first { "يَرْضَهُ" in it.displayText }
        val hehIdx39 = yardahu.displayText.indexOf('\u0647')
        assertFalse(
            "39:7 يَرْضَهُ must NOT emit Mad Shilah on ه in Hafs",
            yardahu.maddBadges.any { it.anchorCharIndex == hehIdx39 },
        )
    }

    @Test
    fun intermediateModeDifferentiatesPreferredStopEqualAndPreferredContinue() {
        val inter = GuidedReadingConfig.forPreset(GuidedAssistPreset.INTERMEDIATE)

        // 36:76 has م (MANDATORY_MIM) -> SOLID_STOP
        val yasin76 = GuidedReadingEngine.analyzeAyah(36, 76, ayah(36, 76), inter)
        val mimChunk = yasin76.chunks.first { it.words.last().trailingWaqaf == WaqafMark.MANDATORY_MIM }
        assertEquals(WaqafDisplayStyle.SOLID_STOP, mimChunk.trailingWaqafDisplay)

        // 2:245 has قلى (PREFERRED_QILA) -> OPTIONAL_PREFER_STOP & صلى (CONTINUE_SILA) -> OPTIONAL_PREFER_CONTINUE
        val baqarah245 = GuidedReadingEngine.analyzeAyah(2, 245, ayah(2, 245), inter)
        val qilaChunk = baqarah245.chunks.first { it.words.last().trailingWaqaf == WaqafMark.PREFERRED_QILA }
        assertEquals(WaqafDisplayStyle.OPTIONAL_PREFER_STOP, qilaChunk.trailingWaqafDisplay)
        val silaChunk = baqarah245.chunks.first { it.words.last().trailingWaqaf == WaqafMark.CONTINUE_SILA }
        assertEquals(WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE, silaChunk.trailingWaqafDisplay)

        // 2:4 has ج (JAIZ_JIM) -> DASHED_OPTIONAL (equal)
        val baqarah4 = GuidedReadingEngine.analyzeAyah(2, 4, ayah(2, 4), inter)
        val jimChunk = baqarah4.chunks.first { it.words.last().trailingWaqaf == WaqafMark.JAIZ_JIM }
        assertEquals(WaqafDisplayStyle.DASHED_OPTIONAL, jimChunk.trailingWaqafDisplay)

        // Color Vision modes all resolve cleanly with distinct light & dark semantic palettes
        GuidedColorVisionMode.entries.forEach { mode ->
            assertEquals(mode, GuidedColorVisionMode.fromKey(mode.key))
            val light = mode.palette(isDark = false)
            val dark = mode.palette(isDark = true)
            assertTrue(light.pauseArgb != dark.pauseArgb)
            assertEquals(6, light.swatchArgbs.toSet().size)
            assertEquals(6, dark.swatchArgbs.toSet().size)
        }
        assertEquals(GuidedAssistPreset.CUSTOM, GuidedAssistPreset.fromLevel(GuidedAssistPreset.CUSTOM.level))
    }

    @Test
    fun inGlyphCuesHandleIqlabIdghamKamilAndSadSinAccurately() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 1. Iqlab Nun Sukun (104:4 لَيُنْۢبَذَنَّ): silent نْ dimmed when dimIqlabSilentNun=true
        val humazah4 = GuidedReadingEngine.analyzeAyah(104, 4, ayah(104, 4), easy)
        val iqlabWord = humazah4.chunks.flatMap { it.words }.first { "لَيُنْۢبَذَنَّ" in it.displayText }
        val nunIdx = iqlabWord.displayText.indexOf('\u0646')
        assertTrue(iqlabWord.hasIqlab)
        assertTrue(
            "Expected silent نْ dimmed in 104:4 لَيُنْۢبَذَنَّ when dimIqlabSilentNun=true",
            iqlabWord.spans.any { it.role == CharVisualRole.SILENT_LETTER && nunIdx in it.startIndex until it.endIndexExclusive },
        )
        // Tanwin Iqlab (2:18 صُمٌّۢ بُكْمٌ): emits PartialTanwinDim(IQLAB)
        val baqarah18 = GuidedReadingEngine.analyzeAyah(2, 18, ayah(2, 18), easy)
        val summun = baqarah18.chunks.flatMap { it.words }.first { "صُمٌّ" in it.displayText }
        assertEquals(TanwinDimReason.IQLAB, summun.partialTanwinDim?.reason)

        // 2. Idgham Kamil Bighunnah (77:20 مِّنْ مَّاۤءٍ): swallowed نْ dimmed when dimIdghamKamilNun=true
        val mursalat20 = GuidedReadingEngine.analyzeAyah(77, 20, ayah(77, 20), easy)
        val minWord = mursalat20.chunks.flatMap { it.words }.first { it.displayText == "مِّنْ" }
        val minNunIdx = minWord.displayText.lastIndexOf('\u0646')
        assertTrue(
            "Expected swallowed نْ in 77:20 مِّنْ مَّاۤءٍ to be dimmed when dimIdghamKamilNun=true",
            minWord.spans.any { it.role == CharVisualRole.SILENT_LETTER && minNunIdx in it.startIndex until it.endIndexExclusive },
        )
        val mursalat20Off = GuidedReadingEngine.analyzeAyah(77, 20, ayah(77, 20), easy.copy(dimIdghamKamilNun = false))
        val minWordOff = mursalat20Off.chunks.flatMap { it.words }.first { it.displayText == "مِّنْ" }
        assertFalse(
            "When dimIdghamKamilNun=false, نْ in مِّنْ مَّاۤءٍ should NOT be dimmed",
            minWordOff.spans.any { it.role == CharVisualRole.SILENT_LETTER && minNunIdx in it.startIndex until it.endIndexExclusive },
        )

        // 3. Sad -> Sin (2:245 وَيَبْصُۣطُ & 7:69 بَصْۣطَةً): ص dimmed when highlightSadSinCue=true, 52:37 NOT dimmed
        val baqarah245 = GuidedReadingEngine.analyzeAyah(2, 245, ayah(2, 245), easy)
        val yabsutu = baqarah245.chunks.flatMap { it.words }.first { "وَيَبْصُۣطُ" in it.displayText }
        val sadIdx245 = yabsutu.displayText.indexOf('\u0635')
        assertTrue(
            "Expected ص dimmed in 2:245 وَيَبْصُۣطُ when highlightSadSinCue=true",
            yabsutu.spans.any { it.role == CharVisualRole.SILENT_LETTER && sadIdx245 in it.startIndex until it.endIndexExclusive },
        )
        val tur37 = GuidedReadingEngine.analyzeAyah(52, 37, ayah(52, 37), easy)
        val musaytirun = tur37.chunks.flatMap { it.words }.first { "الْمُصَۣيْطِرُوْنَ" in it.displayText }
        val sadIdx37 = musaytirun.displayText.indexOf('\u0635')
        assertFalse(
            "52:37 الْمُصَۣيْطِرُوْنَ primary Hafs reading is ص, so ص must NOT be dimmed",
            musaytirun.spans.any { it.role == CharVisualRole.SILENT_LETTER && sadIdx37 in it.startIndex until it.endIndexExclusive },
        )
    }

    @Test
    fun silentAlifAfterTanwinFathahDimsMidPhraseAndStaysCrispAtStop() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 4:23 ... غَفُوْرًا رَّحِيْمًا (Idgham mid-phrase + Mad 'Iwad stop)
        val nisa23 = GuidedReadingEngine.analyzeAyah(4, 23, ayah(4, 23), easy)
        val words23 = nisa23.chunks.flatMap { it.words }
        val ghafuran = words23.first { it.displayText == "غَفُوْرًا" }
        val rahiman = words23.last { it.displayText == "رَّحِيْمًا" }
        val ghafuranAlifIdx = ghafuran.displayText.lastIndexOf('\u0627')
        val rahimanAlifIdx = rahiman.displayText.lastIndexOf('\u0627')
        assertTrue(
            "Mid-phrase غَفُوْرًا trailing silent ا should be dimmed",
            ghafuran.spans.any { it.role == CharVisualRole.SILENT_LETTER && ghafuranAlifIdx in it.startIndex until it.endIndexExclusive },
        )
        assertFalse(
            "Stop-time رَّحِيْمًا trailing ا (Mad 'Iwad) must stay crisp black",
            rahiman.spans.any { it.role == CharVisualRole.SILENT_LETTER && rahimanAlifIdx in it.startIndex until it.endIndexExclusive },
        )

        // 4:148 ... سَمِيْعًا عَلِيْمًا (Izhar mid-phrase + Mad 'Iwad stop)
        val nisa148 = GuidedReadingEngine.analyzeAyah(4, 148, ayah(4, 148), easy)
        val words148 = nisa148.chunks.flatMap { it.words }
        val samian = words148.first { it.displayText == "سَمِيْعًا" }
        val aliman = words148.last { it.displayText == "عَلِيْمًا" }
        val samianAlifIdx = samian.displayText.lastIndexOf('\u0627')
        val alimanAlifIdx = aliman.displayText.lastIndexOf('\u0627')
        assertTrue(
            "Mid-phrase Izhar سَمِيْعًا trailing silent ا should be dimmed",
            samian.spans.any { it.role == CharVisualRole.SILENT_LETTER && samianAlifIdx in it.startIndex until it.endIndexExclusive },
        )
        assertFalse(
            "Stop-time عَلِيْمًا trailing ا (Mad 'Iwad) must stay crisp black",
            aliman.spans.any { it.role == CharVisualRole.SILENT_LETTER && alimanAlifIdx in it.startIndex until it.endIndexExclusive },
        )

        // 2:95 اَبَدًاۢ بِمَا (Iqlab mid-phrase): trailing ا dims only when dimIqlabSilentNun=true (so ۢ stays bright blue)
        val baqarah95 = GuidedReadingEngine.analyzeAyah(2, 95, ayah(2, 95), easy)
        val abadan = baqarah95.chunks.flatMap { it.words }.first { "اَبَدًا" in it.displayText }
        val abadanAlifIdx = abadan.displayText.lastIndexOf('\u0627')
        assertTrue(
            "Mid-phrase Iqlab اَبَدًاۢ trailing silent ا should dim when dimIqlabSilentNun=true",
            abadan.spans.any { it.role == CharVisualRole.SILENT_LETTER && abadanAlifIdx in it.startIndex until it.endIndexExclusive },
        )
        val baqarah95Off = GuidedReadingEngine.analyzeAyah(2, 95, ayah(2, 95), easy.copy(dimIqlabSilentNun = false))
        val abadanOff = baqarah95Off.chunks.flatMap { it.words }.first { "اَبَدًا" in it.displayText }
        assertFalse(
            "When dimIqlabSilentNun=false, اَبَدًاۢ should NOT dim the ۢ carrier cluster",
            abadanOff.spans.any { it.role == CharVisualRole.SILENT_LETTER && abadanAlifIdx in it.startIndex until it.endIndexExclusive },
        )
    }

    @Test
    fun silentLetterBlindSpotsAreCoveredAcrossCorpus() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 1. Lam Syamsiyah after لِ (2:83 لِلنَّاسِ): 2nd bare ل dimmed, 1st لِ stays crisp
        val baqarah83 = GuidedReadingEngine.analyzeAyah(2, 83, ayah(2, 83), easy)
        val linnasi = baqarah83.chunks.flatMap { it.words }.first { it.displayText == "لِلنَّاسِ" }
        val firstLam = linnasi.displayText.indexOf('\u0644')
        val secondLam = linnasi.displayText.indexOf('\u0644', firstLam + 1)
        assertFalse(linnasi.spans.any { it.role == CharVisualRole.SILENT_LETTER && firstLam in it.startIndex until it.endIndexExclusive })
        assertTrue(linnasi.spans.any { it.role == CharVisualRole.SILENT_LETTER && secondLam in it.startIndex until it.endIndexExclusive })

        // Regression guard: 1:2 لِلّٰهِ (2nd lam has shaddah+dagger alif) must NOT be dimmed
        val fatihah2 = GuidedReadingEngine.analyzeAyah(1, 2, ayah(1, 2), easy)
        val lillahi = fatihah2.chunks.flatMap { it.words }.first { it.displayText == "لِلّٰهِ" }
        assertTrue(lillahi.spans.none { it.role == CharVisualRole.SILENT_LETTER })

        // 2. Double/triple-prefixed silent Hamzatul Wasl (2:4 وَبِالْاٰخِرَةِ, 29:67 اَفَبِالْبَاطِلِ)
        val baqarah4 = GuidedReadingEngine.analyzeAyah(2, 4, ayah(2, 4), easy)
        val wabilAkhirah = baqarah4.chunks.flatMap { it.words }.first { it.displayText == "وَبِالْاٰخِرَةِ" }
        val waslAlifIdx4 = wabilAkhirah.displayText.indexOf('\u0627')
        assertTrue(wabilAkhirah.spans.any { it.role == CharVisualRole.SILENT_LETTER && waslAlifIdx4 in it.startIndex until it.endIndexExclusive })

        val ankabut67 = GuidedReadingEngine.analyzeAyah(29, 67, ayah(29, 67), easy)
        val afabilBatil = ankabut67.chunks.flatMap { it.words }.first { it.displayText == "اَفَبِالْبَاطِلِ" }
        val waslAlifIdx67 = afabilBatil.displayText.indexOf('\u0627', 1)
        assertTrue(afabilBatil.spans.any { it.role == CharVisualRole.SILENT_LETTER && waslAlifIdx67 in it.startIndex until it.endIndexExclusive })

        // 3. Silent trailing ا after وُ (2:16 اشْتَرَوُا) and ؤُ (35:28 الْعُلَمٰۤؤُا)
        val baqarah16 = GuidedReadingEngine.analyzeAyah(2, 16, ayah(2, 16), easy)
        val ishtarawu = baqarah16.chunks.flatMap { it.words }.first { it.displayText == "اشْتَرَوُا" }
        val trailingAlif16 = ishtarawu.displayText.lastIndexOf('\u0627')
        assertTrue(ishtarawu.spans.any { it.role == CharVisualRole.SILENT_LETTER && trailingAlif16 in it.startIndex until it.endIndexExclusive })

        val fatir28 = GuidedReadingEngine.analyzeAyah(35, 28, ayah(35, 28), easy)
        val ulamau = fatir28.chunks.flatMap { it.words }.first { it.displayText == "الْعُلَمٰۤؤُا" }
        val trailingAlif28 = ulamau.displayText.lastIndexOf('\u0627')
        assertTrue(ulamau.spans.any { it.role == CharVisualRole.SILENT_LETTER && trailingAlif28 in it.startIndex until it.endIndexExclusive })

        // 4. Classic silent orthographic letters without Sifr in MSI:
        //    2:259 مِائَةَ (silent ا), 7:145 سَاُورِيْكُمْ (silent و), 51:47 بِاَيْىدٍ (silent ى)
        val baqarah259 = GuidedReadingEngine.analyzeAyah(2, 259, ayah(2, 259), easy)
        val miata = baqarah259.chunks.flatMap { it.words }.first { it.displayText == "مِائَةَ" }
        val miataAlifIdx = miata.displayText.indexOf('\u0627')
        assertTrue(miata.spans.any { it.role == CharVisualRole.SILENT_LETTER && miataAlifIdx in it.startIndex until it.endIndexExclusive })

        val araf145 = GuidedReadingEngine.analyzeAyah(7, 145, ayah(7, 145), easy)
        val saurikum = araf145.chunks.flatMap { it.words }.first { "سَاُورِيْكُمْ" in it.displayText }
        val saurikumWawIdx = saurikum.displayText.indexOf('\u0648')
        assertTrue(saurikum.spans.any { it.role == CharVisualRole.SILENT_LETTER && saurikumWawIdx in it.startIndex until it.endIndexExclusive })

        val dhariyat47 = GuidedReadingEngine.analyzeAyah(51, 47, ayah(51, 47), easy)
        val biaidin = dhariyat47.chunks.flatMap { it.words }.first { it.displayText == "بِاَيْىدٍ" }
        val extraYehIdx = biaidin.displayText.indexOf('\u0649')
        assertTrue(biaidin.spans.any { it.role == CharVisualRole.SILENT_LETTER && extraYehIdx in it.startIndex until it.endIndexExclusive })
    }

    @Test
    fun legendAudioSamplesResolveValidWordRangesInMsiQuran() {
        val wordSamples = listOf(
            LegendAudioSamples.GHUNNAH,
            LegendAudioSamples.QALQALAH,
            LegendAudioSamples.MADD6,
            LegendAudioSamples.RARE_GHARIB,
            LegendAudioSamples.FADED_LETTER,
            LegendAudioSamples.FADED_TANWIN,
            LegendAudioSamples.HELPER_VOWEL,
            LegendAudioSamples.NUN_WIQAYAH,
        )
        for (sample in wordSamples) {
            val msiText = ayah(sample.surahNo, sample.ayahNo)
            val resolved = resolveWordIndicesForSample(
                surahNo = sample.surahNo,
                ayahNo = sample.ayahNo,
                msiAyahText = msiText,
                startTokenMatch = requireNotNull(sample.startTokenMatch),
                endTokenMatch = sample.endTokenMatch,
            )
            assertNotNull("Expected valid word range for legend sample ${sample.id} (${sample.refLabel})", resolved)
            val (startIdx, endIdx, totalWords) = resolved!!
            assertTrue("startIdx ($startIdx) must be >= 0 for ${sample.id}", startIdx >= 0)
            assertTrue("endIdx ($endIdx) must be >= startIdx ($startIdx) for ${sample.id}", endIdx >= startIdx)
            assertTrue("endIdx ($endIdx) must be < totalWords ($totalWords) for ${sample.id}", endIdx < totalWords)
        }

        val fullVerseSamples = listOf(
            LegendAudioSamples.STOP_PAUSE,
            LegendAudioSamples.STOP_FLOW,
            LegendAudioSamples.STOP_OPTIONAL,
            LegendAudioSamples.STOP_JIM,
            LegendAudioSamples.STOP_SHILA,
            LegendAudioSamples.STOP_SAKTAH,
            LegendAudioSamples.STOP_MUANAQAH,
            LegendAudioSamples.STOP_SAJDAH,
            LegendAudioSamples.FADED_STOP,
        )
        for (sample in fullVerseSamples) {
            val msiText = ayah(sample.surahNo, sample.ayahNo)
            assertTrue("Expected non-blank MSI ayah for ${sample.id} (${sample.refLabel})", msiText.isNotBlank())
        }

        // Verify every Legend & Tajweed Curriculum example has a pre-bundled offline MP3 clip
        val samplesDir = File("src/commonMain/composeResources/files/audio_samples")
        assertTrue("Expected bundled audio_samples directory at ${samplesDir.absolutePath}", samplesDir.isDirectory)

        for (sample in wordSamples) {
            val resolved = resolveWordIndicesForSample(
                surahNo = sample.surahNo,
                ayahNo = sample.ayahNo,
                msiAyahText = ayah(sample.surahNo, sample.ayahNo),
                startTokenMatch = requireNotNull(sample.startTokenMatch),
                endTokenMatch = sample.endTokenMatch,
            )!!
            val key = GuidedChunkAudioPlayer.bundledSampleKey(sample.surahNo, sample.ayahNo, resolved.first, resolved.second)
            val clipFile = File(samplesDir, "$key.mp3")
            assertTrue("Missing bundled Legend clip: ${clipFile.name}", clipFile.isFile && clipFile.length() > 1000L)
        }
        for (sample in fullVerseSamples) {
            val key = GuidedChunkAudioPlayer.bundledSampleKey(sample.surahNo, sample.ayahNo, null, null)
            val clipFile = File(samplesDir, "$key.mp3")
            assertTrue("Missing bundled Legend clip: ${clipFile.name}", clipFile.isFile && clipFile.length() > 1000L)
        }
        for (lesson in TajweedCurriculum.lessons) {
            for (ex in lesson.examples) {
                val key = GuidedChunkAudioPlayer.bundledSampleKey(
                    surahNo = ex.surahNo,
                    ayahNo = ex.ayahNo,
                    startWordIdx = ex.wordRange?.first,
                    endWordIdx = ex.wordRange?.last,
                )
                val clipFile = File(samplesDir, "$key.mp3")
                assertTrue(
                    "Missing bundled Tajweed clip for lesson '${lesson.id}' (${ex.surahNo}:${ex.ayahNo}): ${clipFile.name}",
                    clipFile.isFile && clipFile.length() > 1000L,
                )
            }
        }
    }

    @Test
    fun guidedSpotlightMapsReciterWordIndexToActiveChunk() {
        val analyzed = GuidedReadingEngine.analyzeAyah(
            surahNo = 1,
            ayahNo = 1,
            msiText = ayah(1, 1),
            config = GuidedReadingConfig(),
        )
        val totalWords = analyzed.chunks.sumOf { it.words.size }
        assertTrue("Expected at least 3 words in 1:1", totalWords >= 3)

        assertEquals(-1, mapReciterWordIndexToMsiWord(-1, totalWords))
        assertEquals(0, mapReciterWordIndexToMsiWord(0, totalWords))
        assertEquals(1, mapReciterWordIndexToMsiWord(1, totalWords))
        assertEquals(totalWords - 1, mapReciterWordIndexToMsiWord(totalWords - 1, totalWords))
        assertEquals(totalWords - 1, mapReciterWordIndexToMsiWord(totalWords + 5, totalWords))

        // Proportional mapping when reciter timing word count differs from MSI word count (0-based)
        assertEquals(0, mapReciterWordIndexToMsiWord(0, totalMsiWords = 6, totalReciterWords = 5))
        assertEquals(5, mapReciterWordIndexToMsiWord(4, totalMsiWords = 6, totalReciterWords = 5))

        assertEquals(-1, findActiveSpotlightChunkIndex(analyzed.chunks, -1))
        val firstChunkIdx = findActiveSpotlightChunkIndex(analyzed.chunks, 0)
        val lastChunkIdx = findActiveSpotlightChunkIndex(analyzed.chunks, totalWords - 1)
        assertEquals(0, firstChunkIdx)
        assertEquals(analyzed.chunks.lastIndex, lastChunkIdx)
    }

    @Test
    fun chunkActiveWaqafMarkMatchesVisibleWaqafAcrossLevels() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        val inter = GuidedReadingConfig.forPreset(GuidedAssistPreset.INTERMEDIATE)
        val std = GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD)

        // 4:6 بِالْمَعْرُوْفِ ۗ -> Al-Waqfu Aula (PREFERRED_QILA) across all levels
        for (cfg in listOf(easy, inter, std)) {
            val ayah46 = GuidedReadingEngine.analyzeAyah(4, 6, ayah(4, 6), cfg)
            val bilMaruf = ayah46.chunks.first { c -> c.words.any { "بِالْمَعْرُوْفِ" in it.displayText } }
            assertEquals(WaqafMark.PREFERRED_QILA, bilMaruf.activeWaqafMark)
        }

        // 2:2 Mu'anaqah: Intermediate shows both, Easy shows only the auto-selected stop
        val ayah22Inter = GuidedReadingEngine.analyzeAyah(2, 2, ayah(2, 2), inter)
        assertEquals(2, ayah22Inter.chunks.count { it.activeWaqafMark == WaqafMark.MUANAQAH })
        val ayah22Easy = GuidedReadingEngine.analyzeAyah(2, 2, ayah(2, 2), easy)
        assertEquals(1, ayah22Easy.chunks.count { it.activeWaqafMark == WaqafMark.MUANAQAH })

        // 75:27 مَنْ ۜ رَاقٍ -> Saktah detected on the chunk ending at مَنْ
        val ayah7527 = GuidedReadingEngine.analyzeAyah(75, 27, ayah(75, 27), easy)
        assertTrue(ayah7527.chunks.any { it.activeWaqafMark == WaqafMark.SAKTAH })

        // 107:4 verse-end لا: Easy stops safely (null), Intermediate & Standard expose NO_STOP_LA
        assertEquals(null, GuidedReadingEngine.analyzeAyah(107, 4, ayah(107, 4), easy).chunks.last().activeWaqafMark)
        assertEquals(WaqafMark.NO_STOP_LA, GuidedReadingEngine.analyzeAyah(107, 4, ayah(107, 4), inter).chunks.last().activeWaqafMark)
        assertEquals(WaqafMark.NO_STOP_LA, GuidedReadingEngine.analyzeAyah(107, 4, ayah(107, 4), std).chunks.last().activeWaqafMark)

        // 1:1 plain verse with no waqaf -> null
        assertTrue(GuidedReadingEngine.analyzeAyah(1, 1, ayah(1, 1), easy).chunks.all { it.activeWaqafMark == null })
    }

    @Test
    fun chunkAudioSegmentBoundsHandlesRepeatedReciterSegmentsAndZeroBasedIndices() {
        // Mirrors real 4:6 Abdul Basit timing where words 10..12 are repeated after a breath pause
        // (40 segments for 37 words, 0-based indices 0..36).
        val segs = ArrayList<VerseSegment>()
        var t = 142_875L
        for (idx in 0..12) {
            segs.add(VerseSegment(index = idx, startMs = t, endMs = t + 1000L))
            t += 1000L
        }
        t += 1500L // breath pause
        for (idx in 10..36) {
            segs.add(VerseSegment(index = idx, startMs = t, endMs = t + 1000L))
            t += 1000L
        }
        val verseStart = 142_735L
        val verseEnd = t + 500L

        // Word 27 (بِالْمَعْرُوْفِ) must match segment with index==27, NOT list index 29!
        val seg27 = segs.first { it.index == 27 }
        val bounds27 = GuidedChunkAudioPlayer.resolveSegmentBounds(
            segments = segs,
            verseStartMs = verseStart,
            verseEndMs = verseEnd,
            startWordIdx = 27,
            endWordIdx = 27,
            totalWordsInAyah = 37,
            surahNo = 4,
            ayahNo = 6,
        )
        assertEquals((seg27.startMs - 40L) to (seg27.endMs + 65L), bounds27)

        // Chunk spanning repeated words 12..13 must pick the uninterrupted continuation (2nd occurrence of 12 -> 13)
        val seg12Second = segs.last { it.index == 12 }
        val seg13 = segs.first { it.index == 13 }
        val bounds1213 = GuidedChunkAudioPlayer.resolveSegmentBounds(
            segments = segs,
            verseStartMs = verseStart,
            verseEndMs = verseEnd,
            startWordIdx = 12,
            endWordIdx = 13,
            totalWordsInAyah = 37,
            surahNo = 4,
            ayahNo = 6,
        )
        assertEquals((seg12Second.startMs - 40L) to (seg13.endMs + 65L), bounds1213)
    }

    @Test
    fun breathRecoveryGuidanceIdentifiesSafeIbtidaOnLongVersesAndSkipsShortOrCleanStops() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // Short verse (1:1 Basmalah, < 4 chunks) -> no breath-recovery clutter
        val fatihah1 = GuidedReadingEngine.analyzeAyah(1, 1, ayah(1, 1), easy)
        for (i in fatihah1.chunks.indices) {
            assertEquals(null, GuidedReadingEngine.findBreathRecoveryTarget(fatihah1, i))
        }

        // Long verse 4:6 (37 words, many chunks & waqafs)
        val nisa6 = GuidedReadingEngine.analyzeAyah(4, 6, ayah(4, 6), easy)
        assertTrue("4:6 should have >= 4 chunks", nisa6.chunks.size >= 4)
        // Chunk 0 and verse-end chunk return null
        assertEquals(null, GuidedReadingEngine.findBreathRecoveryTarget(nisa6, 0))
        assertEquals(null, GuidedReadingEngine.findBreathRecoveryTarget(nisa6, nisa6.chunks.lastIndex))

        // Clean waqaf stop (بِالْمَعْرُوْفِ ۗ) returns null (reader can resume on next chunk normally)
        val bilMarufIdx = nisa6.chunks.indexOfFirst { c -> c.words.any { "بِالْمَعْرُوْفِ" in it.displayText } }
        assertTrue(bilMarufIdx > 0)
        assertEquals(null, GuidedReadingEngine.findBreathRecoveryTarget(nisa6, bilMarufIdx))

        // A mid-ayah non-stop chunk gets valid Ibtida' guidance pointing at current or 1-2 chunks earlier
        val midNonStopIdx = nisa6.chunks.indices.first { idx ->
            idx > 0 && idx < nisa6.chunks.lastIndex &&
                nisa6.chunks[idx].words.last().trailingWaqaf == null
        }
        val guidance = GuidedReadingEngine.findBreathRecoveryTarget(nisa6, midNonStopIdx)
        assertNotNull("Expected breath recovery guidance on mid-ayah non-stop chunk", guidance)
        assertTrue(guidance!!.restartChunkIndex in (midNonStopIdx - 2).coerceAtLeast(0)..midNonStopIdx)
        assertTrue(guidance.restartArabicPreview.isNotBlank())
    }

    @Test
    fun emergencyStopWordPreviewDemonstratesAuthenticHafsStopTransformations() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 1. Mid-verse regular vowelized word (1:2 رَبِّ -> drop kasrah to sukun + Qalqalah Kubra on ب!)
        val fatihah2 = GuidedReadingEngine.analyzeAyah(1, 2, ayah(1, 2), easy)
        val rabbi = fatihah2.chunks.flatMap { it.words }.first { "رَبِّ" in it.displayText }
        val rabbiStop = GuidedReadingEngine.analyzeWordAsEmergencyStop(rabbi, easy)
        assertEquals(StopEndingTreatment.DROP_VOWEL_SUKUN, rabbiStop.stoppedWord.stopEnding)
        assertTrue("Stopping on رَبِّ should trigger Qalqalah Kubra", rabbiStop.stoppedWord.hasQalqalah)
        assertTrue(rabbiStop.hasChange)
        assertTrue("Qalqalah Kubra" in rabbiStop.summaryEn)

        // 2. Mid-verse Ta Marbutah (2:26 بَعُوْضَةً -> ة becomes soft هْ!)
        val baqarah26 = GuidedReadingEngine.analyzeAyah(2, 26, ayah(2, 26), easy)
        val taWord = baqarah26.chunks.flatMap { it.words }.first { it.displayText.contains('\u0629') && it.stopEnding == StopEndingTreatment.NONE }
        val taStop = GuidedReadingEngine.analyzeWordAsEmergencyStop(taWord, easy)
        assertEquals(StopEndingTreatment.TA_MARBUTAH_TO_HA, taStop.stoppedWord.stopEnding)
        assertTrue("Ta Marbutah" in taStop.summaryEn)

        // 3. Mid-verse Tanwin Fathah (4:1 نِسَاۤءً -> Mad 'Iwad 2 beats!)
        val nisa1 = GuidedReadingEngine.analyzeAyah(4, 1, ayah(4, 1), easy)
        val nisaWord = nisa1.chunks.flatMap { it.words }.first { "نِسَاۤءً" in it.displayText }
        val nisaStop = GuidedReadingEngine.analyzeWordAsEmergencyStop(nisaWord, easy)
        assertEquals(StopEndingTreatment.MAD_IWAD_TWO_BEAT, nisaStop.stoppedWord.stopEnding)
        assertTrue("Mad 'Iwad" in nisaStop.summaryEn)

        // 4. Mid-verse penultimate long vowel (1:1 الرَّحْمٰنِ -> Mad 'Aridh Lissukun 4 beats + sukun)
        val fatihah1 = GuidedReadingEngine.analyzeAyah(1, 1, ayah(1, 1), easy)
        val rahman = fatihah1.chunks.flatMap { it.words }.first { "الرَّحْمٰنِ" in it.displayText }
        val rahmanStop = GuidedReadingEngine.analyzeWordAsEmergencyStop(rahman, easy)
        assertEquals(StopEndingTreatment.DROP_VOWEL_SUKUN, rahmanStop.stoppedWord.stopEnding)
        assertTrue("Mad 'Aridh" in rahmanStop.summaryEn)
        assertTrue(rahmanStop.stoppedWord.maddBadges.any { it.label == "4" })
    }

    @Test
    fun studyModeWordsEliminateLpmqWaqafAndSmallYehCollisionsAcrossEntireQuran() {
        // 7:3: اَوْلِيَاۤءَۗ -> 3×NBSP clearance before wide قلى (ۗ) so it never collides with maddah (ۤ)
        val araf3 = MsiQuranRepository.buildAlignedWordEntities(7003, 3, ayah(7, 3), surahNo = 7)
        val awliya = araf3.first { it.text.startsWith("اَوْلِيَاۤءَ") }
        assertEquals("اَوْلِيَاۤءَ\u00A0\u00A0\u00A0\u06D7", awliya.text)

        // 3:26: تَشَاۤءُۖ -> 3×NBSP clearance before wide صلى (ۖ)
        val imran26 = MsiQuranRepository.buildAlignedWordEntities(3026, 26, ayah(3, 26), surahNo = 3)
        assertTrue(imran26.any { it.text == "تَشَاۤءُ\u00A0\u00A0\u00A0\u06D6" })

        // 2:266: ضُعَفَاۤءُۚ -> waqaf relocated after dammah with 2×NBSP clearance
        val baqarah266 = MsiQuranRepository.buildAlignedWordEntities(2266, 266, ayah(2, 266), surahNo = 2)
        assertTrue(baqarah266.any { it.text == "ضُعَفَاۤءُ\u00A0\u00A0\u06DA" })

        // 7:54: leading ۙ on ۙاَلَا relocated onto preceding word
        val araf54 = MsiQuranRepository.buildAlignedWordEntities(7054, 54, ayah(7, 54), surahNo = 7)
        assertTrue(araf54.none { it.text.startsWith('\u06D9') })
        assertTrue(araf54.any { it.text == "اَلَا" })

        // 7:196 & 27:36: Small High Yeh (َۧ) gets 2×NBSP clearance
        val araf196 = MsiQuranRepository.buildAlignedWordEntities(7196, 196, ayah(7, 196), surahNo = 7)
        assertTrue(araf196.any { it.text == "وَلِيِّ\u00A0\u00A0\u06E7\u064E" })
        val naml36 = MsiQuranRepository.buildAlignedWordEntities(27036, 36, ayah(27, 36), surahNo = 27)
        assertTrue(naml36.any { it.text == "اٰتٰىنِ\u00A0\u00A0\u06E7\u064E" })

        // 5:15: carrier U+06D5 stripped from كَثِيْرٍەۗ
        val maidah15 = MsiQuranRepository.buildAlignedWordEntities(5015, 15, ayah(5, 15), surahNo = 5)
        assertTrue(maidah15.any { it.text == "كَثِيْرٍ\u00A0\u00A0\u00A0\u06D7" })

        // Exhaustive check across all 6,236 ayahs: zero glued/leading/mid-word waqaf or margin artifacts
        val waqafChars = setOf('\u06D6', '\u06D7', '\u06D8', '\u06D9', '\u06DA', '\u06DB', '\u06DC')
        val wideWaqaf = setOf('\u06D6', '\u06D7', '\u06D8', '\u06DC')
        val marginArtifacts = setOf('\u06D4', '\u06D5', '\u08D6')
        for ((surahNo, ayahs) in msiBySurah) {
            for (a in ayahs) {
                val entities = MsiQuranRepository.buildAlignedWordEntities(
                    ayahId = surahNo * 1000 + a.ayahNo,
                    ayahNo = a.ayahNo,
                    msiText = a.text,
                    surahNo = surahNo,
                )
                for (w in entities) {
                    if (w.isLastWordOfAyah) continue
                    val t = w.text
                    assertFalse("Margin artifact leaked in $surahNo:${a.ayahNo} '$t'", t.any { it in marginArtifacts })
                    assertFalse("Leading waqaf leaked in $surahNo:${a.ayahNo} '$t'", t.first() in waqafChars)
                    for (i in t.indices) {
                        val c = t[i]
                        if (c in waqafChars) {
                            val expectedNbsp = if (c in wideWaqaf) "\u00A0\u00A0\u00A0" else "\u00A0\u00A0"
                            assertTrue(
                                "Waqaf U+${c.code.toString(16)} missing NBSP clearance in $surahNo:${a.ayahNo} '$t'",
                                i >= expectedNbsp.length && t.substring(i - expectedNbsp.length, i) == expectedNbsp,
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun primaryRuleHintOmitsGenericBoilerplateWhenNoSpecificRuleApplies() {
        val plainChunk = GuidedChunk(
            id = "1:1:0",
            surahNo = 1,
            ayahNo = 1,
            words = listOf(
                GuidedWord(
                    surahNo = 1,
                    ayahNo = 1,
                    wordIndexInAyah = 0,
                    displayText = "قُلْ",
                    nativeTrailingWaqaf = "",
                    spans = emptyList(),
                    maddBadges = emptyList(),
                    ghostStartVowel = null,
                    stopEnding = StopEndingTreatment.NONE,
                    trailingWaqaf = null,
                    waqafDisplay = WaqafDisplayStyle.NONE,
                    muanaqahIndex = null,
                    hasLeadingSaktah = false,
                    isVerseEnd = false,
                    hasQalqalah = false,
                    hasGhunnah = false,
                    wordHints = emptyList(),
                ),
            ),
            linkReasons = emptyList(),
            endsWithStop = false,
            trailingWaqafDisplay = WaqafDisplayStyle.NONE,
            trailingWaqafNative = "",
            trailingMuanaqahIndex = null,
            endsVerse = false,
            hasSajdah = false,
        )
        assertNull(plainChunk.primaryRuleHint(isIndonesian = false))
        assertNull(plainChunk.primaryRuleHint(isIndonesian = true))

        val ruleChunk = plainChunk.copy(linkReasons = listOf(CrossWordLinkType.IKHFA))
        assertNotNull(ruleChunk.primaryRuleHint(isIndonesian = false))
        assertTrue(ruleChunk.primaryRuleHint(isIndonesian = false)!!.contains("Ikhfa"))
        assertTrue(ruleChunk.primaryRuleHint(isIndonesian = true)!!.contains("Ikhfa"))
    }

    @Test
    fun packFlowEntriesIntoLinesFlowsNextVerseImmediatelyOnSameRowWhenSpaceRemains() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        val ayahs = listOf(1, 2, 3).map { ayahNo ->
            GuidedReadingEngine.analyzeAyah(4, ayahNo, ayah(4, ayahNo), easy)
        }
        val flatEntries = ayahs.flatMap { ga ->
            val totalWords = ga.chunks.sumOf { it.words.size }
            ga.chunks.mapIndexed { idx, chunk ->
                FlowChunkEntry(
                    surahNo = ga.surahNo,
                    ayahNo = ga.ayahNo,
                    chunk = chunk,
                    totalWordsInAyah = totalWords,
                    transliteration = null,
                    translation = null,
                    chunkIndexInAyah = idx + 1,
                    totalChunksInAyah = ga.chunks.size,
                )
            }
        }

        // Simulate a row width of 1100px where each word is ~110px + 40px padding.
        // Crucially, 4:1 + 4:2 exceeds the old 32-word FlowGroup limit, yet 4:2's final chunk
        // ("حُوْبًا كَبِيْرًا ۝٢") should share its visual row with 4:3's opening chunk ("وَاِنْ"),
        // and NO row may break early if the first chunk of the next row still fits.
        val rowWidthPx = 1100
        val gapPx = 16
        val widthOf: (FlowChunkEntry) -> Int = { entry ->
            entry.chunk.words.size * 110 + (if (entry.chunk.endsVerse) 50 else 0) + 40
        }
        val rows = packFlowEntriesIntoLines(
            entries = flatEntries,
            availableRowWidthPx = rowWidthPx,
            horizontalGapPx = gapPx,
            measureChunkWidthPx = widthOf,
        )

        // All chunks preserved in exact order with no empty rows
        assertTrue(rows.all { it.isNotEmpty() })
        assertEquals(flatEntries.map { it.chunk.id }, rows.flatten().map { it.chunk.id })

        // Greedy-packing invariant: no row breaks prematurely when the next chunk still fits
        for (i in 0 until rows.lastIndex) {
            val used = rows[i].sumOf(widthOf) + (rows[i].size - 1) * gapPx
            val nextChunkW = widthOf(rows[i + 1].first())
            assertTrue(
                "Row $i broke prematurely (used=$used, next=$nextChunkW, max=$rowWidthPx)",
                used + gapPx + nextChunkW > rowWidthPx,
            )
        }

        // Verify at least one visual row spans across a verse boundary (no forced break at verse end)
        assertTrue(
            "Expected continuous flow to pack adjacent verses onto the same visual row",
            rows.any { row -> row.map { it.ayahNo }.toSet().size > 1 },
        )
    }

    @Test
    fun uthmaniHafsEncodingAnalyzesTajweedRulesAndWaqafAccurately() {
        val easy = GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)

        // 1:7 — Mad Lazim 6 beats on ٱلضَّآلِّينَ using Uthmani U+0653 + U+06E1 sukun
        val fatihah7 = GuidedReadingEngine.analyzeAyahWords(
            surahNo = 1,
            ayahNo = 7,
            rawWords = listOf(
                "صِرَٰطَ", "ٱلَّذِينَ", "أَنۡعَمۡتَ", "عَلَيۡهِمۡ",
                "غَيۡرِ", "ٱلۡمَغۡضُوبِ", "عَلَيۡهِمۡ", "وَلَا", "ٱلضَّآلِّينَ",
            ),
            config = easy,
            isUthmaniEncoding = true,
        )
        val dhallin = fatihah7.chunks.last().words.last()
        assertTrue(dhallin.isUthmaniEncoding)
        assertTrue(
            "Expected 6-beat Mad Lazim badge on Uthmani ٱلضَّآلِّينَ",
            dhallin.maddBadges.any { it.label == "6" },
        )
        assertTrue(
            "Expected MADD6_WAVE span on Uthmani ٱلضَّآلِّينَ",
            dhallin.spans.any { it.role == CharVisualRole.MADD6_WAVE },
        )

        // 2:2 — Uthmani open fathatan (U+0657) + U+06E1 sukun -> Idgham Bilaghunnah on هُدٗى لِّلۡمُتَّقِينَ
        val baqarah2 = GuidedReadingEngine.analyzeAyahWords(
            surahNo = 2,
            ayahNo = 2,
            rawWords = listOf("ذَٰلِكَ", "ٱلۡكِتَٰبُ", "لَا", "رَيۡبَۛ", "فِيهِۛ", "هُدٗى", "لِّلۡمُتَّقِينَ"),
            config = easy,
            isUthmaniEncoding = true,
        )
        val lastChunk = baqarah2.chunks.last()
        assertTrue(
            "Expected هُدٗى + لِّلۡمُتَّقِينَ linked via Idgham Bilaghunnah",
            CrossWordLinkType.IDGHAM_BILAGHUNNAH in lastChunk.linkReasons,
        )
        val hudan = lastChunk.words.first()
        assertEquals(
            "Expected partial tanwin dim on Uthmani U+0657 open fathatan",
            '\u064E',
            hudan.partialTanwinDim?.replacementSingleVowel,
        )
        assertEquals(1, GuidedReadingEngine.countTrailingWaqafChars("رَيۡبَۛ"))
        assertEquals(2, GuidedReadingEngine.countTrailingWaqafChars("مَّرۡقَدِنَاۜۗ"))
        assertEquals(0, GuidedReadingEngine.countTrailingWaqafChars("۞ إِنَّ"))

        // 2:19 — Uthmani open kasratan (U+0656), open dammatan (U+065E), Mad Wajib (U+0653), Iqlab (U+06E2)
        val baqarah19 = GuidedReadingEngine.analyzeAyahWords(
            surahNo = 2,
            ayahNo = 19,
            rawWords = listOf(
                "أَوۡ", "كَصَيِّبٖ", "مِّنَ", "ٱلسَّمَآءِ", "فِيهِ",
                "ظُلُمَٰتٞ", "وَرَعۡدٞ", "وَبَرۡقٞ", "يَجۡعَلُونَ", "أَصَٰبِعَهُمۡ",
                "فِيٓ", "ءَاذَانِهِم", "مِّنَ", "ٱلصَّوَٰعِقِ", "حَذَرَ",
                "ٱلۡمَوۡتِۚ", "وَٱللَّهُ", "مُحِيطُۢ", "بِٱلۡكَٰفِرِينَ",
            ),
            config = easy,
            isUthmaniEncoding = true,
        )
        assertTrue(
            "Expected Idgham Bighunnah on كَصَيِّبٖ مِّنَ (U+0656)",
            baqarah19.chunks.any { CrossWordLinkType.IDGHAM_BIGHUNNAH in it.linkReasons },
        )
        assertTrue(
            "Expected Iqlab on مُحِيطُۢ بِٱلۡكَٰفِرِينَ",
            baqarah19.chunks.any { CrossWordLinkType.IQLAB in it.linkReasons },
        )
        val allWords19 = baqarah19.chunks.flatMap { it.words }
        val asSama = allWords19.first { it.displayText == "ٱلسَّمَآءِ" }
        assertTrue(
            "Expected 4-beat Mad Wajib on ٱلسَّمَآءِ",
            asSama.maddBadges.any { it.label == "4" && it.hasWavyMaddSign },
        )
        assertFalse(
            "ٱلسَّمَآءِ should NOT be misclassified as 6-beat Mad Lazim",
            asSama.maddBadges.any { it.label == "6" },
        )

        // 2:245 — Uthmani mid-word Sad->Sin (صۜ) must NOT be stripped as Saktah waqaf
        val baqarah245 = GuidedReadingEngine.analyzeAyahWords(
            surahNo = 2,
            ayahNo = 245,
            rawWords = listOf("وَٱللَّهُ", "يَقۡبِضُ", "وَيَبۡصُۜطُ", "وَإِلَيۡهِ", "تُرۡجَعُونَ"),
            config = easy,
            isUthmaniEncoding = true,
        )
        val yabsutu = baqarah245.chunks.flatMap { it.words }.first { it.wordIndexInAyah == 2 }
        assertEquals("وَيَبۡصُۜطُ", yabsutu.displayText)
        assertNull("Mid-word صۜ must not be parsed as Saktah waqaf", yabsutu.trailingWaqaf)
        assertEquals("Read 's'", yabsutu.gharibBadge)

        // 2:255 — Uthmani Mad Shilah Thawilah (عِندَهُۥٓ إِلَّا)
        val kursi = GuidedReadingEngine.analyzeAyahWords(
            surahNo = 2,
            ayahNo = 255,
            rawWords = listOf("يَشۡفَعُ", "عِندَهُۥٓ", "إِلَّا", "بِإِذۡنِهِۦۚ"),
            config = easy,
            isUthmaniEncoding = true,
        )
        assertTrue(
            "Expected Mad Shilah Thawilah cross-word link on عِندَهُۥٓ إِلَّا",
            kursi.chunks.any { CrossWordLinkType.MAD_SHILAH_THAWILAH in it.linkReasons },
        )
    }

    @Test
    fun waqafMarkInfoBoxMappingUsesLevel2DisplayStyles() {
        assertEquals(WaqafDisplayStyle.SOLID_STOP, WaqafMark.MANDATORY_MIM.toLevel2DisplayStyle())
        assertEquals(WaqafDisplayStyle.OPTIONAL_PREFER_STOP, WaqafMark.PREFERRED_QILA.toLevel2DisplayStyle())
        assertEquals(WaqafDisplayStyle.DASHED_OPTIONAL, WaqafMark.JAIZ_JIM.toLevel2DisplayStyle())
        assertEquals(WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE, WaqafMark.CONTINUE_SILA.toLevel2DisplayStyle())
        assertEquals(WaqafDisplayStyle.NO_STOP_FLOW, WaqafMark.NO_STOP_LA.toLevel2DisplayStyle())
        assertEquals(WaqafDisplayStyle.MUANAQAH_PAIR, WaqafMark.MUANAQAH.toLevel2DisplayStyle())
        assertEquals(WaqafDisplayStyle.SAKTAH_BADGE, WaqafMark.SAKTAH.toLevel2DisplayStyle())
    }
}
