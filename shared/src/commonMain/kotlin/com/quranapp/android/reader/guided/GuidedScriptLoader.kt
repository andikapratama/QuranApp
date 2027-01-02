package com.quranapp.android.reader.guided

import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.db.entities.quran.AyahWordEntity
import com.quranapp.android.repository.QuranRepository
import com.quranapp.android.utils.app.IS_TESTING_BUILD
import com.quranapp.android.utils.reader.FontResolver
import com.quranapp.android.utils.reader.QuranScripts
import com.quranapp.android.utils.reader.atlas.AtlasGlyphPlacement
import com.quranapp.android.utils.reader.atlas.QuranAtlasLoader
import com.quranapp.android.utils.reader.atlas.getForWord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads and analyzes Quran ayahs for Guided Mode in the user's selected script.
 *
 * - Release builds remain locked to [QuranScripts.LPMQ_MSI] (Kemenag MSI) until secondary
 *   scripts are fully polished.
 * - Testing builds ([IS_TESTING_BUILD]) honor all 4 supported scripts:
 *   1. `lpmq_msi` — Kemenag MSI (`MsiQuranRepository`, untouched default)
 *   2. `uthmani` — Uthmani Hafs (`uthmanic_hafs.ttf` vector font with full per-letter Tajwid)
 *   3. `kfqpc_v2` — King Fahd Complex V2 (per-page `qpc_page_XXX.ttf` paired 1:1 with Uthmani)
 *   4. `dk_indopak` — Digital Khatt IndoPak (`QuranAtlas` paired 1:1 with Uthmani)
 */
object GuidedScriptLoader {
    fun resolveEffectiveScript(selectedScript: String): String =
        if (IS_TESTING_BUILD) QuranScripts.coerce(selectedScript) else QuranScripts.LPMQ_MSI

    data class BismillahDisplay(
        val text: String,
        val mushafPageNo: Int = 0,
        val atlasPlacements: List<List<AtlasGlyphPlacement>>? = null,
    )

    suspend fun loadBismillah(
        effectiveScript: String,
        isDark: Boolean,
        quranRepo: QuranRepository = DatabaseProvider.getQuranRepository(),
    ): BismillahDisplay? {
        if (effectiveScript == QuranScripts.LPMQ_MSI) {
            val text = MsiQuranRepository.getAyah(1, 1)?.text ?: return null
            return BismillahDisplay(text = text)
        }
        return withContext(Dispatchers.IO) {
            when (effectiveScript) {
                QuranScripts.UTHMANI -> {
                    val batch = quranRepo.loadVersesBatch(1, 1, 1, QuranScripts.UTHMANI, true)
                        ?: return@withContext null
                    val words = batch.wordsByVerseNo[1].orEmpty().filterNot { it.isLastWordOfAyah }
                    if (words.isEmpty()) null else BismillahDisplay(text = words.joinToString(" ") { it.text })
                }

                QuranScripts.KFQPC_V2 -> {
                    val batch = quranRepo.loadVersesBatch(1, 1, 1, QuranScripts.KFQPC_V2, true)
                        ?: return@withContext null
                    val words = batch.wordsByVerseNo[1].orEmpty().filterNot { it.isLastWordOfAyah }
                    val pageNo = batch.pageByVerseNo[1] ?: 1
                    FontResolver.prefetch(QuranScripts.KFQPC_V2, listOf(pageNo), isDark)
                    if (words.isEmpty()) {
                        null
                    } else {
                        BismillahDisplay(
                            text = words.joinToString(" ") { it.text },
                            mushafPageNo = pageNo,
                        )
                    }
                }

                QuranScripts.DK_INDOPAK -> {
                    val batch = quranRepo.loadVersesBatch(1, 1, 1, QuranScripts.DK_INDOPAK, true)
                        ?: return@withContext null
                    val words = batch.wordsByVerseNo[1].orEmpty().filterNot { it.isLastWordOfAyah }
                    if (words.isEmpty()) return@withContext null
                    val pageNo = batch.pageByVerseNo[1] ?: 1
                    val bundle = QuranAtlasLoader.getBundle(
                        DatabaseProvider.getExternalQuranDatabase(),
                        QuranScripts.DK_INDOPAK,
                    )
                    val placementsByWord = if (bundle != null) {
                        val map = bundle.getPlacementsForWords(words, pageNo)
                        words.map { map.getForWord(it).orEmpty() }.takeIf { list -> list.all { it.isNotEmpty() } }
                    } else null
                    BismillahDisplay(
                        text = words.joinToString(" ") { it.text },
                        mushafPageNo = pageNo,
                        atlasPlacements = placementsByWord,
                    )
                }

                else -> MsiQuranRepository.getAyah(1, 1)?.text?.let { BismillahDisplay(text = it) }
            }
        }
    }

    suspend fun loadAyahRange(
        surahNo: Int,
        fromAyah: Int,
        toAyah: Int,
        effectiveScript: String,
        config: GuidedReadingConfig,
        isDark: Boolean,
        quranRepo: QuranRepository = DatabaseProvider.getQuranRepository(),
    ): List<GuidedAyah> {
        if (effectiveScript == QuranScripts.LPMQ_MSI) {
            return MsiQuranRepository.getAyahRange(surahNo, fromAyah, toAyah).map { msi ->
                GuidedReadingEngine.analyzeAyah(
                    surahNo = msi.surahNo,
                    ayahNo = msi.ayahNo,
                    msiText = msi.text,
                    config = config,
                    isUthmaniEncoding = false,
                )
            }
        }

        val uthmaniBatch = withContext(Dispatchers.IO) {
            quranRepo.loadVersesBatch(surahNo, fromAyah, toAyah, QuranScripts.UTHMANI, true)
        } ?: return emptyList()

        if (effectiveScript == QuranScripts.UTHMANI) {
            val out = ArrayList<GuidedAyah>(toAyah - fromAyah + 1)
            for (ayahNo in fromAyah..toAyah) {
                val words = uthmaniBatch.wordsByVerseNo[ayahNo].orEmpty().filterNot { it.isLastWordOfAyah }
                if (words.isEmpty()) continue
                out.add(
                    GuidedReadingEngine.analyzeAyahWords(
                        surahNo = surahNo,
                        ayahNo = ayahNo,
                        rawWords = words.map { it.text },
                        config = config,
                        isUthmaniEncoding = true,
                    )
                )
            }
            return out
        }

        if (effectiveScript == QuranScripts.KFQPC_V2) {
            val kfqpcBatch = withContext(Dispatchers.IO) {
                val batch = quranRepo.loadVersesBatch(surahNo, fromAyah, toAyah, QuranScripts.KFQPC_V2, true)
                if (batch != null) {
                    FontResolver.prefetch(
                        QuranScripts.KFQPC_V2,
                        batch.pageByVerseNo.values.distinct(),
                        isDark,
                    )
                }
                batch
            } ?: return emptyList()

            val out = ArrayList<GuidedAyah>(toAyah - fromAyah + 1)
            for (ayahNo in fromAyah..toAyah) {
                val uthmaniWords = uthmaniBatch.wordsByVerseNo[ayahNo].orEmpty().filterNot { it.isLastWordOfAyah }
                val kfqpcWords = kfqpcBatch.wordsByVerseNo[ayahNo].orEmpty().filterNot { it.isLastWordOfAyah }
                if (uthmaniWords.isEmpty()) continue
                val pageNo = kfqpcBatch.pageByVerseNo[ayahNo] ?: 0
                val analyzed = GuidedReadingEngine.analyzeAyahWords(
                    surahNo = surahNo,
                    ayahNo = ayahNo,
                    rawWords = uthmaniWords.map { it.text },
                    config = config,
                    isUthmaniEncoding = true,
                )
                out.add(
                    attachKfqpcGlyphs(
                        ayah = analyzed,
                        uthmaniWords = uthmaniWords,
                        kfqpcWords = kfqpcWords,
                        pageNo = pageNo,
                        waqafLevel = config.waqafLevel,
                    )
                )
            }
            return out
        }

        if (effectiveScript == QuranScripts.DK_INDOPAK) {
            val (indopakBatch, atlasPlacementsByAyah) = withContext(Dispatchers.IO) {
                val batch = quranRepo.loadVersesBatch(surahNo, fromAyah, toAyah, QuranScripts.DK_INDOPAK, true)
                    ?: return@withContext (null to emptyMap<Int, Map<Int, List<AtlasGlyphPlacement>>>())
                val bundle = QuranAtlasLoader.getBundle(
                    DatabaseProvider.getExternalQuranDatabase(),
                    QuranScripts.DK_INDOPAK,
                )
                if (bundle == null) {
                    return@withContext (batch to emptyMap())
                }
                val prefetchPairs = ArrayList<Pair<String, Int>>()
                for (ayahNo in fromAyah..toAyah) {
                    val pageNo = batch.pageByVerseNo[ayahNo] ?: -1
                    val dkWords = batch.wordsByVerseNo[ayahNo].orEmpty().filterNot { it.isLastWordOfAyah }
                    for (w in dkWords) {
                        prefetchPairs.add(w.text to pageNo)
                    }
                }
                bundle.prefetchShapes(prefetchPairs)
                val allPlacementLists = ArrayList<List<AtlasGlyphPlacement>>()
                val byAyah = HashMap<Int, Map<Int, List<AtlasGlyphPlacement>>>(toAyah - fromAyah + 1)
                for (ayahNo in fromAyah..toAyah) {
                    val pageNo = batch.pageByVerseNo[ayahNo] ?: -1
                    val dkWords = batch.wordsByVerseNo[ayahNo].orEmpty().filterNot { it.isLastWordOfAyah }
                    if (dkWords.isNotEmpty()) {
                        val map = bundle.getPrefetchedPlacementsForWords(dkWords, pageNo)
                        byAyah[ayahNo] = map
                        allPlacementLists.addAll(map.values)
                    }
                }
                bundle.prefetchTexturesForPlacementLists(allPlacementLists)
                batch to byAyah
            }
            if (indopakBatch == null) return emptyList()

            val out = ArrayList<GuidedAyah>(toAyah - fromAyah + 1)
            for (ayahNo in fromAyah..toAyah) {
                val uthmaniWords = uthmaniBatch.wordsByVerseNo[ayahNo].orEmpty().filterNot { it.isLastWordOfAyah }
                val dkWords = indopakBatch.wordsByVerseNo[ayahNo].orEmpty().filterNot { it.isLastWordOfAyah }
                if (uthmaniWords.isEmpty()) continue
                val pageNo = (indopakBatch.pageByVerseNo[ayahNo] ?: 0).coerceAtLeast(0)
                val placementMap = atlasPlacementsByAyah[ayahNo]
                val analyzed = GuidedReadingEngine.analyzeAyahWords(
                    surahNo = surahNo,
                    ayahNo = ayahNo,
                    rawWords = uthmaniWords.map { it.text },
                    config = config,
                    isUthmaniEncoding = true,
                )
                out.add(
                    attachIndopakAtlas(
                        ayah = analyzed,
                        dkWords = dkWords,
                        placementMap = placementMap,
                        pageNo = pageNo,
                        waqafLevel = config.waqafLevel,
                    )
                )
            }
            return out
        }

        // Fallback to MSI
        return MsiQuranRepository.getAyahRange(surahNo, fromAyah, toAyah).map { msi ->
            GuidedReadingEngine.analyzeAyah(
                surahNo = msi.surahNo,
                ayahNo = msi.ayahNo,
                msiText = msi.text,
                config = config,
                isUthmaniEncoding = false,
            )
        }
    }

    private fun attachKfqpcGlyphs(
        ayah: GuidedAyah,
        uthmaniWords: List<AyahWordEntity>,
        kfqpcWords: List<AyahWordEntity>,
        pageNo: Int,
        waqafLevel: WaqafLevel,
    ): GuidedAyah {
        if (kfqpcWords.size != uthmaniWords.size || pageNo <= 0) return ayah
        val hideDuplicateNativeWaqaf = waqafLevel == WaqafLevel.STANDARD
        val updatedChunks = ayah.chunks.map { chunk ->
            val updatedWords = chunk.words.map { word ->
                val idx = word.wordIndexInAyah
                val kfqpcWord = kfqpcWords.getOrNull(idx) ?: return@map word
                val uthmaniWord = uthmaniWords.getOrNull(idx) ?: return@map word
                val rawGlyph = kfqpcWord.text
                val dropWaqafCount = if (waqafLevel != WaqafLevel.STANDARD) {
                    GuidedReadingEngine.countTrailingWaqafChars(uthmaniWord.text)
                } else 0
                val glyph = if (dropWaqafCount > 0 && rawGlyph.length > dropWaqafCount) {
                    rawGlyph.dropLast(dropWaqafCount)
                } else {
                    rawGlyph
                }
                word.copy(
                    scriptGlyphText = glyph,
                    mushafPageNo = pageNo,
                    nativeTrailingWaqaf = if (hideDuplicateNativeWaqaf) "" else word.nativeTrailingWaqaf,
                )
            }
            chunk.copy(
                words = updatedWords,
                trailingWaqafNative = if (hideDuplicateNativeWaqaf) "" else chunk.trailingWaqafNative,
            )
        }
        return ayah.copy(chunks = updatedChunks)
    }

    private fun attachIndopakAtlas(
        ayah: GuidedAyah,
        dkWords: List<AyahWordEntity>,
        placementMap: Map<Int, List<AtlasGlyphPlacement>>?,
        pageNo: Int,
        waqafLevel: WaqafLevel,
    ): GuidedAyah {
        if (placementMap == null || dkWords.isEmpty()) return ayah
        val hideDuplicateNativeWaqaf = waqafLevel == WaqafLevel.STANDARD
        val updatedChunks = ayah.chunks.map { chunk ->
            var chunkHasAtlas = false
            val updatedWords = chunk.words.map { word ->
                val dkWord = dkWords.getOrNull(word.wordIndexInAyah) ?: return@map word
                val placements = placementMap.getForWord(dkWord)?.takeIf { it.isNotEmpty() }
                    ?: return@map word
                chunkHasAtlas = true
                word.copy(
                    atlasPlacements = placements,
                    mushafPageNo = pageNo,
                    nativeTrailingWaqaf = if (hideDuplicateNativeWaqaf) "" else word.nativeTrailingWaqaf,
                )
            }
            chunk.copy(
                words = updatedWords,
                trailingWaqafNative = if (hideDuplicateNativeWaqaf && chunkHasAtlas) "" else chunk.trailingWaqafNative,
            )
        }
        return ayah.copy(chunks = updatedChunks)
    }
}
