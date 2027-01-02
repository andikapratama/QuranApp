package com.quranapp.android.utils.reader

import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import com.quranapp.android.api.models.translation.TranslationBookInfoModel
import com.quranapp.android.db.ChapterVerseBatch
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.db.ExternalQuranDatabase
import com.quranapp.android.db.entities.quran.AyahEntity
import com.quranapp.android.db.entities.quran.AyahWordEntity
import com.quranapp.android.db.entities.quran.MushafLineType
import com.quranapp.android.db.entities.quran.MushafMapEntity
import com.quranapp.android.db.entities.wbw.WbwWordEntity
import com.quranapp.android.db.relations.VerseWithDetails
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.endOfManzilNo
import com.quranapp.android.generated.resources.endOfPageNo
import com.quranapp.android.generated.resources.endOfRubNo
import com.quranapp.android.generated.resources.endOfRukuNo
import com.quranapp.android.models.Translation
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.components.reader.QuranPageItem
import com.quranapp.android.components.reader.QuranPageLineItem
import com.quranapp.android.components.reader.ReaderLayoutItem
import com.quranapp.android.components.reader.ReaderPreparedData
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.repository.QuranRepository
import com.quranapp.android.repository.TranslationRepository
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.fontUrdu
import com.quranapp.android.utils.quran.QuranMeta
import com.quranapp.android.utils.reader.atlas.AtlasGlyphPlacement
import com.quranapp.android.utils.reader.atlas.QuranAtlasBundle
import com.quranapp.android.utils.reader.atlas.QuranAtlasLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.jetbrains.compose.resources.getString

private data class SectionSnapshot(
    val page: Int,
    val ruku: Int,
    val rub: Int,
    val manzil: Int,
)

private data class ReaderVersesAtlasWbwLoad(
    val atlasBundle: QuranAtlasBundle?,
    val wbwByAyah: Map<Int, Map<Int, WbwWordEntity>>,
)

private data class TranslationVerseDraft(
    val chapterNo: Int,
    val verseNo: Int,
    val ayahId: Int,
    val annotatedText: AnnotatedString
)

private fun mutedTranslatorLabelStyles(
    colors: ColorScheme,
    type: Typography
): Pair<SpanStyle, SpanStyle> {
    val nonUrdu = SpanStyle(
        color = colors.onBackground.alpha(0.6f),
        fontSize = type.labelMedium.fontSize,
    )
    val urdu = SpanStyle(
        color = colors.onBackground.alpha(0.6f),
        fontSize = type.labelMedium.fontSize,
        fontFamily = fontUrdu,
    )
    return urdu to nonUrdu
}

private fun buildAnnotatedTranslationWithTranslatorLine(
    translation: Translation,
    verse: VerseWithDetails,
    colors: ColorScheme,
    paragraphStyle: ParagraphStyle,
    translationSpanStyle: SpanStyle,
    labelMutedUrdu: SpanStyle,
    labelMutedNonUrdu: SpanStyle,
    bookInfo: TranslationBookInfoModel,
    verseActions: VerseActions,
): AnnotatedString = buildAnnotatedString {
    withStyle(paragraphStyle) {
        withStyle(translationSpanStyle) {
            append(
                buildTranslationAnnotatedString(
                    translation,
                    colors,
                    actions = VerseActions(
                        verseActions.onReferenceClick,
                        onFootnoteClickRaw = { _, footnoteNo ->
                            verseActions.onFootnoteClick?.invoke(
                                verse,
                                translation.footnotes[footnoteNo]
                            )
                        }
                    ),
                    qalqalahColor = if (TranslUtils.isTransliteration(translation.bookSlug)) {
                        androidx.compose.ui.graphics.Color(
                            com.quranapp.android.reader.guided.GuidedColorVisionMode.DEFAULT
                                .palette(com.quranapp.android.theme.ThemeUtils.isDarkTheme())
                                .qalqalahArgb
                        )
                    } else {
                        null
                    },
                )
            )
        }

        append("\n")

        withStyle(if (bookInfo.isUrdu) labelMutedUrdu else labelMutedNonUrdu) {
            append(bookInfo.getDisplayName(false))
        }
    }
}

object ReaderItemsBuilder {

    /**
     * Identifies a verse that needs quick-reference reader content. Callers keep their own key,
     * while this builder groups requests by chapter so a collection page is loaded in batches.
     */
    data class QuickReferenceRequest(
        val key: Long,
        val chapterNo: Int,
        val verseNo: Int,
    )

    suspend fun buildChapterVersesForTranslationMode(
        params: TextBuilderParams,
        chapterNo: Int,
    ): ReaderPreparedData? {
        if (!QuranMeta.isChapterValid(chapterNo)) {
            return null
        }

        val quranRepository = DatabaseProvider.getQuranRepository()

        val verseCount = quranRepository.getChapterVerseCount(chapterNo)
        if (verseCount <= 0) return null

        val translationRepo = DatabaseProvider.getTranslationRepository()
        val externalQuranDb = DatabaseProvider.getExternalQuranDatabase()

        val out = ArrayList<ReaderLayoutItem>()
        val textStyles = HashMap<Int, TextStyle>()

        out.add(ReaderLayoutItem.ChapterInfo(chapterNo, key = "chapterInfo-$chapterNo"))

        if (chapterNo != 1 && chapterNo != 9) {
            out.add(ReaderLayoutItem.Bismillah(key = "bismillah-$chapterNo"))
        }

        buildReaderVerses(
            params,
            out,
            textStyles,
            translationRepo,
            quranRepository,
            externalQuranDb,
            chapterNo,
            1,
            verseCount,
        )

        return ReaderPreparedData(out, textStyles)
    }

    suspend fun buildJuzVersesForTranslationMode(
        params: TextBuilderParams,
        quranRepository: QuranRepository,
        juzNo: Int
    ): ReaderPreparedData? {
        if (!QuranMeta.isJuzValid(juzNo)) {
            return null
        }

        return buildGroupedVerses(
            params,
            quranRepository.getChapterVerseRangesInJuz(juzNo)
        )
    }

    suspend fun buildHizbVersesForTranslationMode(
        params: TextBuilderParams,
        quranRepository: QuranRepository,
        hizbNo: Int
    ): ReaderPreparedData? {
        if (!QuranMeta.isHizbValid(hizbNo)) {
            return null
        }

        return buildGroupedVerses(
            params,
            quranRepository.getChapterVerseRangesInHizb(hizbNo)
        )
    }

    private suspend fun buildGroupedVerses(
        params: TextBuilderParams,
        chapterRanges: List<Pair<Int, IntRange>>,
    ): ReaderPreparedData? {
        if (chapterRanges.isEmpty()) return null

        val quranRepository = DatabaseProvider.getQuranRepository()
        val externalQuranDb = DatabaseProvider.getExternalQuranDatabase()
        val translationRepo = DatabaseProvider.getTranslationRepository()

        val out = ArrayList<ReaderLayoutItem>()
        val textStyles = HashMap<Int, TextStyle>()

        for ((chapterNo, verseRange) in chapterRanges) {
            if (verseRange.first == 1) {
                out.add(
                    ReaderLayoutItem.ChapterTitle(
                        chapterNo,
                        key = "chapterTitle-$chapterNo"
                    )
                )

                if (chapterNo != 1 && chapterNo != 9) {
                    out.add(ReaderLayoutItem.Bismillah(key = "bismillah-$chapterNo"))
                }
            }

            buildReaderVerses(
                params,
                out,
                textStyles,
                translationRepo,
                quranRepository,
                externalQuranDb,
                chapterNo,
                verseRange.first,
                verseRange.last,
            )
        }

        return ReaderPreparedData(out, textStyles)
    }

    private suspend fun buildReaderVerses(
        params: TextBuilderParams,
        out: ArrayList<ReaderLayoutItem>,
        textStyles: MutableMap<Int, TextStyle>,
        factory: TranslationRepository,
        quranRepository: QuranRepository,
        externalQuranDb: ExternalQuranDatabase,
        chapterNo: Int,
        fromVerse: Int,
        toVerse: Int
    ) {
        val uiConfig = params.uiConfig

        val wbwTranslationEnabled = ReaderPreferences.getWbwShowTranslation()
        val wbwTransliterationEnabled = ReaderPreferences.getWbwShowTransliteration()
        val wbwId = ReaderPreferences.getWbwId()
        val isDarkThem = ThemeUtils.isDarkTheme()

        val scriptCode = ReaderPreferences.getQuranScript()
        val mushafId = scriptCode.toQuranMushafId(ReaderPreferences.getQuranScriptVariant())

        val batch =
            quranRepository.loadVersesBatch(
                chapterNo,
                fromVerse,
                toVerse + 1,
                scriptCode,
                params.arabicEnabled
            )
                ?: return

        val surah = batch.surah

        val isAtlasScript = scriptCode.isQuranAtlasScript()

        val atlasWbw = coroutineScope {
            val atlasDef = async(Dispatchers.IO) {
                if (isAtlasScript) {
                    val bundle = QuranAtlasLoader.getBundle(
                        externalQuranDb, scriptCode
                    )
                    val prefetchPairs =
                        (fromVerse..toVerse).asSequence()
                            .flatMap { vn ->
                                val pg = batch.pageByVerseNo[vn] ?: -1
                                (batch.wordsByVerseNo[vn] ?: emptyList()).asSequence()
                                    .map { it.text to pg }
                            }
                            .toList()

                    bundle?.prefetchShapes(prefetchPairs)
                    if (bundle != null) {
                        val allPlacements = (fromVerse..toVerse).flatMap { vn ->
                            val pg = batch.pageByVerseNo[vn] ?: -1
                            val vWords = batch.wordsByVerseNo[vn] ?: emptyList()
                            bundle.getPrefetchedPlacementsForWords(vWords, pg).values
                        }
                        bundle.prefetchTexturesForPlacementLists(allPlacements)
                    }
                    bundle
                } else {
                    null
                }
            }

            val wbwDef = async(Dispatchers.IO) {
                if (wbwId != null && (wbwTranslationEnabled || wbwTransliterationEnabled)) {
                    val ids =
                        (fromVerse..toVerse).mapNotNull { vn -> batch.ayahByVerseNo[vn]?.ayahId }
                    if (ids.isEmpty()) emptyMap()
                    else quranRepository.getWbwWordsForAyahs(
                        wbwId = wbwId,
                        ayahIds = ids,
                        wbwTranslation = wbwTranslationEnabled,
                        wbwTransliteration = wbwTransliterationEnabled,
                    )
                } else emptyMap()
            }

            ReaderVersesAtlasWbwLoad(
                atlasBundle = atlasDef.await(),
                wbwByAyah = wbwDef.await(),
            )
        }

        val atlasBundle = atlasWbw.atlasBundle
        val wbwByAyah = atlasWbw.wbwByAyah

        val booksInfo = factory.getBooks(params.slugs)
        val translationsByVerseIndex = factory.getTranslations(
            params.slugs,
            chapterNo,
            fromVerse,
            toVerse,
        )

        fun ensureQuranTextStyleForPage(pageNo: Int) {
            textStyles.getOrPut(pageNo) {
                getQuranTextStyle(
                    quranTextStyleParams(
                        density = uiConfig.density,
                        colors = uiConfig.colors,
                        type = uiConfig.type,
                        script = params.script,
                        pageNo = pageNo,
                        sizeMultiplier = params.arabicSizeMultiplier,
                        isDark = isDarkThem,
                        ligatureConfig = params.ligatureConfig,
                    )
                )
            }
        }

        val translationWrapStyles = booksInfo.keys.associateWith { slug ->
            val ts = getTranslationTextStyle(
                TranslationTextStyleParams(
                    slug,
                    uiConfig.type,
                    params.translationSizeMultiplier,
                )
            )
            ts.toParagraphStyle() to ts.toSpanStyle()
        }

        val (labelMutedUrdu, labelMutedNonUrdu) = mutedTranslatorLabelStyles(
            uiConfig.colors,
            uiConfig.type
        )

        var prevSection: SectionSnapshot? = null
        var prevDivisionAyah = when {
            fromVerse > 1 -> batch.ayahByVerseNo[fromVerse - 1]
                ?: quranRepository.getAyah(chapterNo, fromVerse - 1)
            chapterNo > 1 -> quranRepository.getLastAyahOfSurah(chapterNo - 1)
            else -> null
        }

        for (verseNo in fromVerse..toVerse) {
            val translations =
                translationsByVerseIndex.getOrElse(verseNo - fromVerse) { emptyList() }

            val ayah = batch.ayahByVerseNo[verseNo] ?: continue
            val words = batch.wordsByVerseNo[verseNo] ?: emptyList()
            val pageNo = batch.pageByVerseNo[verseNo] ?: -1

            val cur = SectionSnapshot(
                page = pageNo,
                ruku = ayah.rukuNo,
                rub = ayah.rubNo,
                manzil = ayah.manzilNo,
            )

            out.addSectionMarker(chapterNo, verseNo, cur, prevSection)
            prevSection = cur

            val newJuz = if (prevDivisionAyah == null || ayah.juzNo != prevDivisionAyah.juzNo) {
                ayah.juzNo.takeIf { it > 0 }
            } else null
            val newHizb = if (prevDivisionAyah == null || ayah.hizbNo != prevDivisionAyah.hizbNo) {
                ayah.hizbNo.takeIf { it > 0 }
            } else null
            if (newJuz != null || newHizb != null) {
                out.add(
                    ReaderLayoutItem.DivisionMarker(
                        juzNo = newJuz,
                        hizbNo = newHizb,
                        key = "division-$chapterNo:$verseNo",
                    )
                )
            }
            prevDivisionAyah = ayah

            if (words.isNotEmpty()) {
                ensureQuranTextStyleForPage(pageNo)
            }

            val verse = VerseWithDetails(
                words = words,
                pageNo = pageNo,
                verse = ayah,
                chapter = surah
            ).apply {
                this.translations = translations
            }

            val parsedTranslationTexts = translations.mapNotNull { translation ->
                val bookInfo = booksInfo[translation.bookSlug] ?: return@mapNotNull null

                val (paragraphStyle, translationSpanStyle) =
                    translationWrapStyles[translation.bookSlug] ?: return@mapNotNull null

                Pair(
                    bookInfo.langCode,
                    buildAnnotatedTranslationWithTranslatorLine(
                        translation = translation,
                        verse = verse,
                        colors = uiConfig.colors,
                        paragraphStyle = paragraphStyle,
                        translationSpanStyle = translationSpanStyle,
                        labelMutedUrdu = labelMutedUrdu,
                        labelMutedNonUrdu = labelMutedNonUrdu,
                        bookInfo = bookInfo,
                        verseActions = params.verseActions,
                    ),
                )
            }

            val rawWbwForVerse = wbwByAyah[verse.id]?.takeIf { it.isNotEmpty() }
            val resolvedWbwForVerse = if (rawWbwForVerse != null && params.script == QuranScripts.LPMQ_MSI) {
                MsiQuranRepository.mergeWbwForMergedMsiWords(verse.chapterNo, verse.verseNo, rawWbwForVerse)
            } else {
                rawWbwForVerse
            }

            out.add(
                ReaderLayoutItem.VerseUI(
                    verse = verse,
                    atlasPlacements = atlasBundle?.getPrefetchedPlacementsForWords(words, pageNo)
                        ?: emptyMap(),
                    parsedTranslationTexts = parsedTranslationTexts,
                    wbwByWordIndex = resolvedWbwForVerse,
                    showDivider = verseNo != toVerse,
                    key = "verse-$chapterNo:${verse.verseNo}${params.toKey()}"
                )
            )
        }

        out.addSectionMarkerAtRangeEnd(
            quranRepository,
            mushafId,
            chapterNo = chapterNo,
            toVerse = toVerse,
            verseCount = surah.surah.ayahCount,
            batch = batch,
        )
    }

    suspend fun buildQuickReferenceItems(
        params: TextBuilderParams,
        chapterNo: Int,
        verseNos: List<Int>,
    ): ReaderPreparedData? {
        val uiConfig = params.uiConfig
        val wbwTranslationEnabled = ReaderPreferences.getWbwShowTranslation()
        val wbwTransliterationEnabled = ReaderPreferences.getWbwShowTransliteration()
        val wbwId = ReaderPreferences.getWbwId()
        val scriptCode = ReaderPreferences.getQuranScript()
        val isDarkThem = ThemeUtils.isDarkTheme()

        val repository = DatabaseProvider.getQuranRepository()

        val batch = repository.loadArbitraryVersesBatch(
            chapterNo,
            verseNos,
            scriptCode,
            params.arabicEnabled
        )
            ?: return null
        val surah = batch.surah

        val translationRepo = DatabaseProvider.getTranslationRepository()
        val externalQuranDb = DatabaseProvider.getExternalQuranDatabase()

        val out = ArrayList<ReaderLayoutItem>(verseNos.size)

        val atlasBundle = if (scriptCode.isQuranAtlasScript()) {
            QuranAtlasLoader.getBundle(
                externalQuranDb,
                scriptCode
            )?.also { bundle ->
                val prefetchPairs = verseNos.asSequence().flatMap { vn ->
                    val pg = batch.pageByVerseNo[vn] ?: -1
                    (batch.wordsByVerseNo[vn] ?: emptyList()).asSequence().map { it.text to pg }
                }.toList()
                bundle.prefetchShapes(prefetchPairs)
                val allPlacements = verseNos.flatMap { vn ->
                    val pg = batch.pageByVerseNo[vn] ?: -1
                    val vWords = batch.wordsByVerseNo[vn] ?: emptyList()
                    bundle.getPrefetchedPlacementsForWords(vWords, pg).values
                }
                bundle.prefetchTexturesForPlacementLists(allPlacements)
            }
        } else null

        val textStyles = HashMap<Int, TextStyle>()

        val booksInfo = translationRepo.getBooks(params.slugs)

        fun ensureQuranTextStyleForPage(pageNo: Int) {
            textStyles.getOrPut(pageNo) {
                getQuranTextStyle(
                    quranTextStyleParams(
                        density = uiConfig.density,
                        colors = uiConfig.colors,
                        type = uiConfig.type,
                        script = params.script,
                        pageNo = pageNo,
                        sizeMultiplier = params.arabicSizeMultiplier,
                        isDark = isDarkThem,
                        ligatureConfig = params.ligatureConfig,
                    )
                )
            }
        }

        val translationWrapStyles = booksInfo.keys.associateWith { slug ->
            val ts = getTranslationTextStyle(
                TranslationTextStyleParams(
                    slug,
                    uiConfig.type,
                    params.translationSizeMultiplier,
                )
            )
            ts.toParagraphStyle() to ts.toSpanStyle()
        }

        val (labelMutedUrdu, labelMutedNonUrdu) = mutedTranslatorLabelStyles(
            uiConfig.colors,
            uiConfig.type
        )

        val wbwByAyah =
            if (wbwId != null && (wbwTranslationEnabled || wbwTransliterationEnabled)) {
                val ids = verseNos.mapNotNull { batch.ayahByVerseNo[it]?.ayahId }
                if (ids.isEmpty()) emptyMap()
                else repository.getWbwWordsForAyahs(
                    wbwId = wbwId,
                    ayahIds = ids,
                    wbwTranslation = wbwTranslationEnabled,
                    wbwTransliteration = wbwTransliterationEnabled,
                )
            } else emptyMap()

        val translationsByVerseNo = loadQuickReferenceTranslationsByVerseNo(
            translationRepo = translationRepo,
            slugs = params.slugs,
            chapterNo = chapterNo,
            verseNos = verseNos,
        )

        for ((idx, verseNo) in verseNos.withIndex()) {
            val ayah = batch.ayahByVerseNo[verseNo] ?: continue
            val words = batch.wordsByVerseNo[verseNo] ?: emptyList()

            val pageNo = batch.pageByVerseNo[verseNo] ?: -1
            if (words.isNotEmpty()) {
                ensureQuranTextStyleForPage(pageNo)
            }

            val translations = translationsByVerseNo[verseNo].orEmpty()

            val verse = VerseWithDetails(
                words = words,
                pageNo = pageNo,
                verse = ayah,
                chapter = surah
            ).apply {
                this.translations = translations
                includeChapterNameInSerial = true
            }

            val parsedTranslationTexts = translations.mapNotNull { translation ->
                val bookInfo = booksInfo[translation.bookSlug] ?: return@mapNotNull null
                val (paragraphStyle, translationSpanStyle) =
                    translationWrapStyles[translation.bookSlug] ?: return@mapNotNull null

                Pair(
                    bookInfo.langCode,
                    buildAnnotatedTranslationWithTranslatorLine(
                        translation = translation,
                        verse = verse,
                        colors = uiConfig.colors,
                        paragraphStyle = paragraphStyle,
                        translationSpanStyle = translationSpanStyle,
                        labelMutedUrdu = labelMutedUrdu,
                        labelMutedNonUrdu = labelMutedNonUrdu,
                        bookInfo = bookInfo,
                        verseActions = params.verseActions,
                    ),
                )
            }

            val rawWbwForVerse = wbwByAyah[verse.id]?.takeIf { it.isNotEmpty() }
            val resolvedWbwForVerse = if (rawWbwForVerse != null && params.script == QuranScripts.LPMQ_MSI) {
                MsiQuranRepository.mergeWbwForMergedMsiWords(verse.chapterNo, verse.verseNo, rawWbwForVerse)
            } else {
                rawWbwForVerse
            }

            out.add(
                ReaderLayoutItem.VerseUI(
                    verse = verse,
                    atlasPlacements = atlasBundle?.getPrefetchedPlacementsForWords(words, pageNo)
                        ?: emptyMap(),
                    parsedTranslationTexts = parsedTranslationTexts,
                    wbwByWordIndex = resolvedWbwForVerse,
                    showDivider = idx != verseNos.lastIndex,
                    key = "qref-$chapterNo:$verseNo${params.toKey()}"
                )
            )
        }

        return ReaderPreparedData(out, textStyles)
    }

    /**
     * Prepares a set of independently keyed quick-reference verses. The data is fetched once per
     * chapter, allowing callers such as collections to avoid doing reader setup for every row.
     */
    suspend fun buildQuickReferenceItems(
        params: TextBuilderParams,
        requests: Collection<QuickReferenceRequest>,
    ): Map<Long, ReaderPreparedData> {
        if (requests.isEmpty()) return emptyMap()

        val preparedByKey = HashMap<Long, ReaderPreparedData>(requests.size)
        for ((chapterNo, chapterRequests) in requests.groupBy { it.chapterNo }) {
            val prepared = buildQuickReferenceItems(
                params = params,
                chapterNo = chapterNo,
                verseNos = chapterRequests.map { it.verseNo }.distinct(),
            ) ?: continue

            val verseByNumber = prepared.items
                .filterIsInstance<ReaderLayoutItem.VerseUI>()
                .associateBy { it.verse.verseNo }

            for (request in chapterRequests) {
                val verse = verseByNumber[request.verseNo] ?: continue
                preparedByKey[request.key] = ReaderPreparedData(
                    items = listOf(verse),
                    textStyles = prepared.textStyles,
                )
            }
        }

        return preparedByKey
    }

    private suspend fun loadQuickReferenceTranslationsByVerseNo(
        translationRepo: TranslationRepository,
        slugs: Set<String>,
        chapterNo: Int,
        verseNos: List<Int>,
    ): Map<Int, List<Translation>> {
        if (verseNos.isEmpty() || slugs.isEmpty()) return emptyMap()

        val uniqueSorted = verseNos.asSequence()
            .filter { it > 0 }
            .distinct()
            .sorted()
            .toList()

        if (uniqueSorted.isEmpty()) return emptyMap()

        val out = HashMap<Int, List<Translation>>(uniqueSorted.size)
        var runStart = uniqueSorted.first()
        var prev = runStart

        suspend fun flushRange(start: Int, end: Int) {
            val grouped = translationRepo.getTranslations(slugs, chapterNo, start, end)
            for ((idx, verseNo) in (start..end).withIndex()) {
                out[verseNo] = grouped.getOrNull(idx).orEmpty()
            }
        }

        for (i in 1 until uniqueSorted.size) {
            val verseNo = uniqueSorted[i]
            if (verseNo == prev + 1) {
                prev = verseNo
                continue
            }

            flushRange(runStart, prev)
            runStart = verseNo
            prev = verseNo
        }

        flushRange(runStart, prev)
        return out
    }

    /**
     * Builds several mushaf pages: batched mushaf_map + juz queries, two-phase ayah word preload.
     */
    suspend fun buildMushafPages(
        pageNumbers: Collection<Int>,
        params: PageBuilderParams,
        scriptCode: String,
        scriptVariant: QuranScriptVariant?,
    ): Map<Int, QuranPageItem> {
        val distinct = pageNumbers.filter { it > 0 }.distinct().sorted()
        if (distinct.isEmpty()) return emptyMap()

        val uiConfig = params.uiConfig

        val mushafId = scriptCode.toQuranMushafId(scriptVariant)

        val quranRepository = DatabaseProvider.getQuranRepository()
        val externalQuranDb = DatabaseProvider.getExternalQuranDatabase()

        val linesByPage = quranRepository.getPageLinesGroupedForPages(mushafId, distinct)
        val juzByPage = quranRepository.getJuzForMushafPages(mushafId, distinct)
        val ayahRows = linesByPage.values.asSequence()
            .flatten()
            .filter { it.lineType == MushafLineType.ayah }
            .toList()

        val wordCacheFull = quranRepository.preloadMushafLineWordCache(ayahRows, scriptCode)
        val wordCache = wordCacheFull.takeIf { it.isNotEmpty() }

        val atlasBundle = if (scriptCode.isQuranAtlasScript()) {
            QuranAtlasLoader.getBundle(
                externalQuranDb,
                scriptCode
            )
        } else null

        val textMeasurer = QuranTextMeasurer(
            atlasBundle,
            uiConfig.textMeasurer,
            uiConfig.density
        )

        val out = LinkedHashMap<Int, QuranPageItem>(distinct.size)
        for (pageNo in distinct) {
            val rows = linesByPage[pageNo].orEmpty()
            val lines = ArrayList<QuranPageLineItem>(rows.size)

            val baseStyle = getQuranTextStyle(
                quranTextStyleParams(
                    density = uiConfig.density,
                    colors = uiConfig.colors,
                    type = uiConfig.type,
                    pageNo = pageNo,
                    script = scriptCode,
                    sizeMultiplier = 1f,
                    isDark = params.isDark,
                    ligatureConfig = params.ligatureConfig,
                )
            )

            val contentWidthDp = with(uiConfig.density) { params.contentWidthPx.toDp().value }
            val ayahWordsByLineNo = LinkedHashMap<Int, List<AyahWordEntity>>()
            val atlasPlacementsByLineNo = LinkedHashMap<Int, Map<Int, List<AtlasGlyphPlacement>>>()

            for (row in rows) {
                if (row.lineType != MushafLineType.ayah) continue

                val lineWords =
                    quranRepository.resolveMushafLineWords(row, scriptCode, wordCache).map { it }

                ayahWordsByLineNo[row.lineNumber] = lineWords
            }

            atlasBundle?.prefetchShapes(
                ayahWordsByLineNo.values
                    .asSequence()
                    .flatten()
                    .map { it.text to pageNo }
                    .toList()
            )

            atlasBundle?.let { bundle ->
                for ((lineNo, lineWords) in ayahWordsByLineNo) {
                    atlasPlacementsByLineNo[lineNo] =
                        bundle.getPrefetchedPlacementsForWords(lineWords, pageNo)
                }

                bundle.prefetchTexturesForPlacementLists(
                    atlasPlacementsByLineNo.values.flatMap { it.values }
                )
            }

            val pageScale = textMeasurer.computeMushafPageScale(
                rows = rows,
                wordsByLineNo = ayahWordsByLineNo,
                atlasPlacements = atlasPlacementsByLineNo,
                baseStyle = baseStyle,
                params = params,
                fallbackScale = mushafScaleForWidth(contentWidthDp),
            )

            val cappedBaseStyle = mushafCappedBaseStyleForScale(baseStyle, pageScale)

            for (row in rows) {
                mapMushafRowToLineItem(
                    row,
                    quranRepository,
                    scriptCode,
                    cappedBaseStyle,
                    params,
                    ayahWordsByLineNo[row.lineNumber] ?: emptyList(),
                    atlasPlacementsByLineNo[row.lineNumber] ?: emptyMap(),
                    textMeasurer = textMeasurer,
                )?.let {
                    lines.add(it)
                }
            }

            out[pageNo] = QuranPageItem(
                pageNo = pageNo,
                juzNo = juzByPage[pageNo] ?: -1,
                lines = lines,
                cacheKey = "$scriptCode:${scriptVariant?.value.orEmpty()}:${params.toKey()}"
            )
        }

        return out
    }

    private suspend fun mapMushafRowToLineItem(
        row: MushafMapEntity,
        quranRepository: QuranRepository,
        scriptCode: String,
        cappedBaseStyle: TextStyle,
        params: PageBuilderParams,
        resolvedWords: List<AyahWordEntity>,
        atlasPlacements: Map<Int, List<AtlasGlyphPlacement>>,
        textMeasurer: QuranTextMeasurer,
    ): QuranPageLineItem? {
        return when (row.lineType) {
            MushafLineType.surah_name -> {
                val chapter = row.surahNo.takeIf { it != null && it > 0 } ?: return null
                QuranPageLineItem.Title(row.lineNumber, chapter)
            }

            MushafLineType.basmallah -> QuranPageLineItem.Bismillah(row.lineNumber)

            MushafLineType.ayah -> {
                val layout = textMeasurer.fitMushafLineLayout(
                    words = resolvedWords,
                    atlasPlacements = atlasPlacements,
                    centered = row.isCentered,
                    cappedBaseStyle = cappedBaseStyle,
                    maxLineWidthPx = params.contentWidthPx.toFloat(),
                    lineWidthBounded = true,
                    density = params.uiConfig.density,
                )

                QuranPageLineItem.Text(
                    lineNo = row.lineNumber,
                    centered = row.isCentered,
                    words = resolvedWords,
                    atlasPlacements = atlasPlacements,
                    layout = layout
                )
            }
        }
    }

    private suspend fun ArrayList<ReaderLayoutItem>.addSectionMarker(
        chapterNo: Int,
        verseNo: Int,
        cur: SectionSnapshot,
        prev: SectionSnapshot?,
    ) {
        val pageEnded = prev != null && cur.page > 0 && cur.page != prev.page
        val rukuEnded = prev != null && cur.ruku > 0 && cur.ruku != prev.ruku
        val rubEnded = prev != null && cur.rub > 0 && cur.rub != prev.rub
        val manzilEnded = prev != null && cur.manzil > 0 && cur.manzil != prev.manzil

        if (!pageEnded && !rukuEnded && !rubEnded && !manzilEnded) {
            return
        }

        val prevSnap = checkNotNull(prev)

        val pageNo = prevSnap.page.takeIf { pageEnded }
        val rukuNo = prevSnap.ruku.takeIf { rukuEnded }
        val rubNo = prevSnap.rub.takeIf { rubEnded }
        val manzilNo = prevSnap.manzil.takeIf { manzilEnded }

        val text = formatSectionMarkerLabel(pageNo, rukuNo, rubNo, manzilNo)
        if (text.isEmpty()) return

        add(
            ReaderLayoutItem.SectionMarker(
                text = text,
                key = buildString {
                    append("section-$chapterNo:after:${verseNo - 1}")
                    if (pageEnded) append("-p${prevSnap.page}")
                    if (rukuEnded) append("-r${prevSnap.ruku}")
                    if (rubEnded) append("-rb${prevSnap.rub}")
                    if (manzilEnded) append("-mz${prevSnap.manzil}")
                },
            )
        )

        clearDividerBeforeMarker(verseNo = verseNo)
    }

    private suspend fun ArrayList<ReaderLayoutItem>.addSectionMarkerAtRangeEnd(
        quranRepository: QuranRepository,
        mushafId: Int,
        chapterNo: Int,
        toVerse: Int,
        verseCount: Int,
        batch: ChapterVerseBatch,
    ) {
        val lastAyah = batch.ayahByVerseNo[toVerse] ?: return
        val lastPage = batch.pageByVerseNo[toVerse] ?: -1
        val lastRuku = lastAyah.rukuNo
        val lastRub = lastAyah.rubNo
        val lastManzil = lastAyah.manzilNo
        val isLastVerseOfChapter = toVerse == verseCount

        val nextAyahInChapter = batch.ayahByVerseNo[toVerse + 1]
            ?: quranRepository.getAyah(chapterNo, toVerse + 1).takeIf { !isLastVerseOfChapter }

        val rukuEnded = isLastVerseOfChapter ||
                (nextAyahInChapter != null && nextAyahInChapter.rukuNo != lastRuku)

        val nextAyahAfterRange = when {
            !isLastVerseOfChapter ->
                batch.ayahByVerseNo[toVerse + 1]
                    ?: quranRepository.getAyah(chapterNo, toVerse + 1)

            QuranMeta.isChapterValid(chapterNo + 1) ->
                quranRepository.getAyah(chapterNo + 1, 1)

            else -> null
        }

        val nextPage: Int? = when {
            !isLastVerseOfChapter -> {
                val p = batch.pageByVerseNo[toVerse + 1]
                if (p != null && p > 0) p
                else quranRepository.getPageForVerse(chapterNo, toVerse + 1, mushafId)
            }

            QuranMeta.isChapterValid(chapterNo + 1) ->
                quranRepository.getPageForVerse(chapterNo + 1, 1, mushafId)

            else -> null
        }

        val pageEnded = lastPage > 0 &&
                nextPage != null &&
                nextPage > 0 &&
                lastPage != nextPage

        val nextRub = nextAyahAfterRange?.rubNo
        val nextManzil = nextAyahAfterRange?.manzilNo
        val rubEnded = lastRub > 0 && nextRub != null && nextRub > 0 && lastRub != nextRub
        val manzilEnded =
            lastManzil > 0 && nextManzil != null && nextManzil > 0 && lastManzil != nextManzil

        val pageForMarker = lastPage.takeIf { pageEnded }
        val rukuForMarker = lastRuku.takeIf { rukuEnded && lastRuku > 0 }
        val rubForMarker = lastRub.takeIf { rubEnded && lastRub > 0 }
        val manzilForMarker = lastManzil.takeIf { manzilEnded && lastManzil > 0 }

        if (pageForMarker == null && rukuForMarker == null && rubForMarker == null &&
            manzilForMarker == null
        ) {
            return
        }

        val text = formatSectionMarkerLabel(
            pageForMarker,
            rukuForMarker,
            rubForMarker,
            manzilForMarker,
        )
        if (text.isEmpty()) return

        add(
            ReaderLayoutItem.SectionMarker(
                text = text,
                key = buildString {
                    append("section-$chapterNo:after:$toVerse-end")
                    pageForMarker?.let { append("-p$it") }
                    rukuForMarker?.let { append("-r$it") }
                    rubForMarker?.let { append("-rb$it") }
                    manzilForMarker?.let { append("-mz$it") }
                },
            )
        )

        clearDividerBeforeMarker(verseNo = toVerse + 1)
    }

    private fun ArrayList<ReaderLayoutItem>.clearDividerBeforeMarker(verseNo: Int) {
        val clearFrom = verseNo - 1
        if (clearFrom < 1) return
        for (i in lastIndex downTo 0) {
            val item = get(i)
            if (item is ReaderLayoutItem.VerseUI && item.verse.verseNo == clearFrom) {
                if (item.showDivider) {
                    set(i, item.copy(showDivider = false))
                }
                break
            }
        }
    }

    private suspend fun formatSectionMarkerLabel(
        pageNo: Int?,
        rukuNo: Int?,
        rubNo: Int?,
        manzilNo: Int?,
    ): String {
        val parts = buildList {
            pageNo?.takeIf { it > 0 }?.let { add(getString(Res.string.endOfPageNo, it)) }
            rukuNo?.takeIf { it > 0 }?.let { add(getString(Res.string.endOfRukuNo, it)) }
            rubNo?.takeIf { it > 0 }?.let { add(getString(Res.string.endOfRubNo, it)) }
            manzilNo?.takeIf { it > 0 }?.let { add(getString(Res.string.endOfManzilNo, it)) }
        }

        return parts.chunked(2).joinToString("\n") { chunk ->
            chunk.joinToString(" · ")
        }
    }
}
