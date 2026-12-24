package com.quranapp.android.components.reader.guided

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.common.Loader
import com.quranapp.android.components.common.dialogs.SimpleTooltip
import com.quranapp.android.components.reader.LocalOnVersePlay
import com.quranapp.android.components.reader.AyahEndMarker
import com.quranapp.android.components.reader.LocalReaderWordFlight
import com.quranapp.android.components.reader.toArabicIndicDigits
import com.quranapp.android.components.reader.LocalRecitation
import com.quranapp.android.components.reader.LocalTransientVerseHighlight
import com.quranapp.android.components.reader.WordFlightEntry
import com.quranapp.android.components.reader.WordFlightKey
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.components.reader.navigator.ReaderFooterNavigator
import com.quranapp.android.components.reader.onScrollIdle
import com.quranapp.android.components.reader.readerAutoScroll
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.copiedToClipboard
import com.quranapp.android.generated.resources.dr_icon_close
import com.quranapp.android.generated.resources.guided_copy_chunk
import com.quranapp.android.generated.resources.guided_dismiss_hint
import com.quranapp.android.generated.resources.guided_hint_muanaqah
import com.quranapp.android.generated.resources.guided_hint_saktah
import com.quranapp.android.generated.resources.guided_learn_rule
import com.quranapp.android.generated.resources.guided_muanaqah_pill
import com.quranapp.android.generated.resources.guided_pacer_practice_chunk
import com.quranapp.android.generated.resources.guided_pacer_stop_practice
import com.quranapp.android.generated.resources.guided_pause_verse
import com.quranapp.android.generated.resources.guided_play_chunk
import com.quranapp.android.generated.resources.guided_play_chunk_short
import com.quranapp.android.generated.resources.guided_play_verse
import com.quranapp.android.generated.resources.guided_play_verse_short
import com.quranapp.android.generated.resources.guided_pointer_banner
import com.quranapp.android.generated.resources.guided_reset
import com.quranapp.android.generated.resources.guided_sajdah_label
import com.quranapp.android.generated.resources.guided_sajdah_pill
import com.quranapp.android.generated.resources.guided_saktah_pill
import com.quranapp.android.generated.resources.guided_stop_chunk
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.generated.resources.icon_copy
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.models.ChapterVersePair
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.guided.CharVisualRole
import com.quranapp.android.reader.guided.ChunkTransliterationAligner
import com.quranapp.android.reader.guided.GuidedAyah
import com.quranapp.android.reader.guided.GuidedBeatPacer
import com.quranapp.android.reader.guided.GuidedChunk
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.reader.guided.GuidedTranslationMode
import com.quranapp.android.reader.guided.GuidedTransliterationMode
import com.quranapp.android.reader.guided.GuidedWbwTranslationRepository
import com.quranapp.android.reader.guided.GuidedWord
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.reader.guided.PacerBeatKind
import com.quranapp.android.reader.guided.PacerBeatSound
import com.quranapp.android.reader.guided.PacerTempoPreset
import com.quranapp.android.reader.guided.PacerTimeline
import com.quranapp.android.reader.guided.PartialTanwinDim
import com.quranapp.android.reader.guided.StopEndingTreatment
import com.quranapp.android.reader.guided.TanwinDimReason
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.reader.guided.WaqafLevel
import com.quranapp.android.screens.tajweed.TajweedRouteExtras
import com.quranapp.android.tajweed.TajweedCurriculum
import com.quranapp.android.tajweed.localized
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.platformTextStyle
import com.quranapp.android.utils.quran.QuranMeta
import com.quranapp.android.utils.reader.TranslUtils
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import com.quranapp.android.utils.reader.buildTranslationAnnotatedString
import com.quranapp.android.viewmodel.ReaderViewModel
import com.quranapp.android.viewmodel.ReaderViewType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

private sealed class GuidedListItem {
    abstract val key: String

    data class SurahSeparator(val surahNo: Int, override val key: String = "g_surah_sep_$surahNo") : GuidedListItem()
    data class AyahBlock(
        val ayah: GuidedAyah,
        val transliterationRaw: String? = null,
        val chunkTransliterations: List<String> = emptyList(),
        val translationAyahText: String? = null,
        val chunkTranslations: List<String> = emptyList(),
        override val key: String = "g_ayah_${ayah.surahNo}_${ayah.ayahNo}",
    ) : GuidedListItem()

    data class FlowGroup(
        val surahNo: Int,
        val ayahs: List<AyahBlock>,
        override val key: String = "g_flow_${surahNo}_${ayahs.first().ayah.ayahNo}_${ayahs.last().ayah.ayahNo}",
    ) : GuidedListItem()
}

private data class ChunkHintBanner(
    val chunkId: String,
    val chunkArabic: String,
    val startWordIdx: Int,
    val endWordIdx: Int,
    val totalWordsInAyah: Int,
    val transliterationRaw: String?,
    val translationText: String?,
    val hintText: String,
    val verse: ChapterVersePair,
    val relatedLessonId: String? = null,
    val relatedLessonTitle: String? = null,
)

private fun buildChunkHintBanner(
    chunk: GuidedChunk,
    totalWordsInAyah: Int,
    transliterationRaw: String?,
    translationText: String?,
    isIndonesian: Boolean,
    overrideHintText: String? = null,
): ChunkHintBanner {
    val lesson = TajweedCurriculum.lessonForChunk(chunk)?.localized(isIndonesian)
    val startWord = chunk.words.firstOrNull()?.wordIndexInAyah ?: 0
    val endWord = chunk.words.lastOrNull()?.wordIndexInAyah ?: startWord
    return ChunkHintBanner(
        chunkId = chunk.id,
        chunkArabic = chunk.words.joinToString(" ") { it.displayText },
        startWordIdx = startWord,
        endWordIdx = endWord,
        totalWordsInAyah = totalWordsInAyah.coerceAtLeast(endWord + 1),
        transliterationRaw = transliterationRaw,
        translationText = translationText,
        hintText = overrideHintText ?: chunk.primaryRuleHint(isIndonesian = isIndonesian),
        verse = ChapterVersePair(chunk.surahNo, chunk.ayahNo),
        relatedLessonId = lesson?.id,
        relatedLessonTitle = lesson?.title,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReaderLayoutGuided(
    readerVm: ReaderViewModel,
    nestedScrollConnection: NestedScrollConnection?,
    onSyncStateChanged: (Boolean) -> Unit = {},
) {
    val uiState by readerVm.uiState.collectAsStateWithLifecycle()
    val viewType = uiState.viewType
    val config = GuidedReadingPreferences.observeConfig()
    val pacerBeatMs = GuidedReadingPreferences.observePacerBeatMs()
    val pacerTickSoundEnabled = GuidedReadingPreferences.observePacerTickSoundEnabled()
    val pacerShowTranslit = GuidedReadingPreferences.observePacerShowTranslit()
    val pacerShowTranslation = GuidedReadingPreferences.observePacerShowTranslation()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val isDark = ThemeUtils.observeDarkTheme()
    val appLocale = LocalAppLocale.current
    val isIndonesian = appLocale.language == "id" || appLocale.language == "in"
    val saktahHintText = stringResource(Res.string.guided_hint_saktah)
    val muanaqahHintText = stringResource(Res.string.guided_hint_muanaqah)
    val sajdahHintText = stringResource(Res.string.guided_sajdah_label)
    val chunkAudioPlayer = remember { GuidedChunkAudioPlayer() }
    DisposableEffect(chunkAudioPlayer) {
        onDispose { chunkAudioPlayer.release() }
    }

    // Live 2-finger pinch-to-zoom state
    var pinchZoomMult by remember { mutableStateOf<Float?>(null) }
    val effectiveArabicSizeMult = pinchZoomMult ?: arabicSizeMult
    val latestArabicSizeMult by rememberUpdatedState(arabicSizeMult)

    val lpmqFontFamily = FontFamily(Font(Res.font.lpmq_isep_misbah))
    val baseFontSizeSp = (28f * effectiveArabicSizeMult).coerceIn(16f, 58f)
    val arabicTextStyle = remember(lpmqFontFamily, baseFontSizeSp, ligatureConfig) {
        TextStyle(
            fontFamily = lpmqFontFamily,
            fontSize = baseFontSizeSp.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = arabicFontFeatureSettings(ligatureConfig),
            // Alignment.Bottom puts extra leading ABOVE the baseline (tall harakat + overhead cues)
            // so we don't waste empty space below the baseline; per-line descent tiers handle bottom padding.
            lineHeight = (baseFontSizeSp * 1.96f).sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Bottom,
                trim = LineHeightStyle.Trim.None,
            ),
        )
    }

    val listItems by produceState<List<GuidedListItem>?>(
        initialValue = null,
        viewType,
        config.waqafLevel,
        config.silentDimAlpha,
        config.dimLafdzulJalalahAlif,
        config.stopHarakahDimEnabled,
        config.ghostVowelsEnabled,
        config.boldMadd6WaveEnabled,
        config.showMadd456,
        config.showMadd2,
        config.ghunnahAccentEnabled,
        config.qalqalahDotEnabled,
        config.transliterationMode,
        config.translationMode,
        config.continuousFlowEnabled,
        pacerShowTranslit,
        pacerShowTranslation,
        appLocale.language,
    ) {
        if (viewType == null) {
            value = null
            return@produceState
        }

        value = withContext(Dispatchers.Default) {
            val ranges: List<Pair<Int, IntRange>> = when (viewType) {
                is ReaderViewType.Chapter -> {
                    val ayahs = MsiQuranRepository.getSurahAyahs(viewType.chapterNo)
                    if (ayahs.isEmpty()) emptyList()
                    else listOf(viewType.chapterNo to (ayahs.first().ayahNo..ayahs.last().ayahNo))
                }

                is ReaderViewType.Juz -> readerVm.repository.getChapterVerseRangesInJuz(viewType.juzNo)
                is ReaderViewType.Hizb -> readerVm.repository.getChapterVerseRangesInHizb(viewType.hizbNo)
            }

            val needsTranslit = config.transliterationMode != GuidedTransliterationMode.OFF || pacerShowTranslit
            val needsTranslation = config.translationMode != GuidedTranslationMode.OFF || pacerShowTranslation
            val translitByAyahId: Map<Int, String> = if (needsTranslit) {
                val ayahIds = ranges.flatMap { (surahNo, ayahRange) ->
                    ayahRange.map { ayahNo -> QuranMeta.getAyahId(surahNo, ayahNo) }
                }
                withContext(Dispatchers.IO) {
                    DatabaseProvider.getTranslationRepository()
                        .getTranslationsByAyahId(
                            slugs = listOf(TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION),
                            ayahIds = ayahIds,
                        )
                        .mapValues { (_, list) -> list.firstOrNull()?.text.orEmpty() }
                }
            } else {
                emptyMap()
            }

            val useContinuousFlow = config.continuousFlowEnabled &&
                    config.transliterationMode != GuidedTransliterationMode.PER_AYAH &&
                    config.translationMode != GuidedTranslationMode.PER_AYAH

            val items = ArrayList<GuidedListItem>()
            for ((surahNo, ayahRange) in ranges) {
                if (ranges.size > 1 && ayahRange.first == 1) {
                    items.add(GuidedListItem.SurahSeparator(surahNo))
                }
                val msiAyahs = MsiQuranRepository.getAyahRange(surahNo, ayahRange.first, ayahRange.last)
                val flowBuffer = ArrayList<GuidedListItem.AyahBlock>()
                var flowWordCount = 0

                fun flushFlowBuffer() {
                    if (flowBuffer.isNotEmpty()) {
                        items.add(
                            GuidedListItem.FlowGroup(
                                surahNo = surahNo,
                                ayahs = flowBuffer.toList(),
                            )
                        )
                        flowBuffer.clear()
                        flowWordCount = 0
                    }
                }

                for (msi in msiAyahs) {
                    val analyzed = GuidedReadingEngine.analyzeAyah(
                        surahNo = msi.surahNo,
                        ayahNo = msi.ayahNo,
                        msiText = msi.text,
                        config = config,
                    )
                    val rawTranslit = if (needsTranslit) {
                        translitByAyahId[QuranMeta.getAyahId(msi.surahNo, msi.ayahNo)]
                            ?.takeIf { it.isNotBlank() }
                    } else null
                    val chunkTranslits = if (needsTranslit) {
                        ChunkTransliterationAligner.align(analyzed.chunks, rawTranslit)
                    } else {
                        emptyList()
                    }
                    val wbwWords = if (needsTranslation) {
                        GuidedWbwTranslationRepository.getWordTranslations(msi.surahNo, msi.ayahNo)
                    } else {
                        emptyList()
                    }
                    val chunkTransl = if (needsTranslation) {
                        GuidedWbwTranslationRepository.mapToChunks(analyzed.chunks, wbwWords)
                    } else {
                        emptyList()
                    }
                    val ayahTransl = if (config.translationMode == GuidedTranslationMode.PER_AYAH && wbwWords.isNotEmpty()) {
                        wbwWords.filter { it.isNotBlank() }.joinToString(" ")
                    } else null
                    val block = GuidedListItem.AyahBlock(
                        ayah = analyzed,
                        transliterationRaw = if (config.transliterationMode == GuidedTransliterationMode.PER_AYAH) {
                            rawTranslit
                        } else null,
                        chunkTransliterations = chunkTranslits,
                        translationAyahText = ayahTransl,
                        chunkTranslations = chunkTransl,
                    )
                    if (useContinuousFlow) {
                        flowBuffer.add(block)
                        flowWordCount += analyzed.chunks.sumOf { it.words.size }
                        if (flowWordCount >= 90) {
                            flushFlowBuffer()
                        }
                    } else {
                        items.add(block)
                    }
                }
                flushFlowBuffer()
            }
            items
        }
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    // Pointer focus (Digital Tunjuk Ngaji) state
    val chunkBounds = remember { mutableStateMapOf<String, Rect>() }
    var activeChunkId by remember { mutableStateOf<String?>(null) }
    var activeHint by remember { mutableStateOf<ChunkHintBanner?>(null) }
    var hintBannerRootTop by remember { mutableStateOf<Float?>(null) }
    var containerRootTop by remember { mutableStateOf(0f) }
    var containerRootLeft by remember { mutableStateOf(0f) }

    // Clear stale chunk bounds when content changes
    LaunchedEffect(viewType) {
        chunkBounds.clear()
        activeChunkId = null
        activeHint = null
        hintBannerRootTop = null
    }

    // Beat Pacer (Bouncing Dot / Ketukan Harakat) state — supports both Full-Surah flow & Single-Chunk loop
    var livePacerSpeedPreview by remember { mutableStateOf<Float?>(null) }
    val effectivePacerSpeed = livePacerSpeedPreview ?: PacerTempoPreset.speedFromBeatMs(pacerBeatMs)
    val effectivePacerBeatMs = PacerTempoPreset.beatMsFromSpeed(effectivePacerSpeed)
    val latestPacerBeatMs by rememberUpdatedState(effectivePacerBeatMs)
    val latestPacerTickSound by rememberUpdatedState(pacerTickSoundEnabled)
    var surahPacerOpen by readerVm.guidedPacerOpen
    var isSurahPacerPlaying by remember { mutableStateOf(false) }
    var practicingChunkId by remember { mutableStateOf<String?>(null) }
    var pacerCurrentBeat by remember { mutableFloatStateOf(0f) }
    var pacerBarRootTop by remember { mutableStateOf<Float?>(null) }
    val pacerRegistry = remember { PacerAnchorRegistry() }

    val isAnyPacerVisible = surahPacerOpen || practicingChunkId != null
    val isAnyPacerPlaying = (surahPacerOpen && isSurahPacerPlaying) || practicingChunkId != null

    val allChunksById = remember(listItems) {
        val map = LinkedHashMap<String, GuidedChunk>()
        listItems?.forEach { item ->
            when (item) {
                is GuidedListItem.AyahBlock -> item.ayah.chunks.forEach { map[it.id] = it }
                is GuidedListItem.FlowGroup -> item.ayahs.forEach { block ->
                    block.ayah.chunks.forEach { map[it.id] = it }
                }
                else -> Unit
            }
        }
        map
    }

    val chunkTextMetaById = remember(listItems) {
        val map = HashMap<String, Pair<String?, String?>>()
        fun indexBlock(block: GuidedListItem.AyahBlock) {
            block.ayah.chunks.forEachIndexed { idx, chunk ->
                val translit = block.chunkTransliterations.getOrNull(idx)?.takeIf { it.isNotBlank() }
                val transl = block.chunkTranslations.getOrNull(idx)?.takeIf { it.isNotBlank() }
                map[chunk.id] = translit to transl
            }
        }
        listItems?.forEach { item ->
            when (item) {
                is GuidedListItem.AyahBlock -> indexBlock(item)
                is GuidedListItem.FlowGroup -> item.ayahs.forEach(::indexBlock)
                else -> Unit
            }
        }
        map
    }

    val activePacerTimeline: PacerTimeline = remember(allChunksById, surahPacerOpen, practicingChunkId) {
        val practiceId = practicingChunkId
        when {
            practiceId != null -> {
                val chunk = allChunksById[practiceId]
                if (chunk != null) GuidedBeatPacer.buildTimelineForChunk(chunk, isSingleChunkLoop = true)
                else PacerTimeline(emptyList(), 0f, emptyMap(), emptyList())
            }
            surahPacerOpen -> {
                GuidedBeatPacer.buildTimelineForChunks(allChunksById.values.toList(), isSingleChunkLoop = false)
            }
            else -> PacerTimeline(emptyList(), 0f, emptyMap(), emptyList())
        }
    }

    val currentPacerStep by remember(activePacerTimeline) {
        derivedStateOf {
            if (!isAnyPacerVisible || activePacerTimeline.isEmpty) null
            else activePacerTimeline.stepAtBeat(pacerCurrentBeat)
        }
    }
    val currentPacedChunkId = currentPacerStep?.chunkId

    // Reset pacer when switching Surah / Juz / Hizb
    LaunchedEffect(viewType) {
        surahPacerOpen = false
        isSurahPacerPlaying = false
        practicingChunkId = null
        pacerCurrentBeat = 0f
        pacerRegistry.clear()
    }

    // Cleanup registry when pacer closes
    LaunchedEffect(isAnyPacerVisible) {
        if (!isAnyPacerVisible) {
            pacerRegistry.clear()
        }
    }

    // When Full-Surah Pacer opens, start from focused chunk (or first visible chunk) and begin playing
    LaunchedEffect(surahPacerOpen) {
        if (surahPacerOpen) {
            practicingChunkId = null
            activeHint = null
            hintBannerRootTop = null
            val startChunkId = activeChunkId
                ?: allChunksById.keys.firstOrNull { id ->
                    val rect = chunkBounds[id]
                    rect != null && rect.bottom > containerRootTop + 16f
                }
                ?: allChunksById.keys.firstOrNull()
            val fullTimeline = GuidedBeatPacer.buildTimelineForChunks(allChunksById.values.toList(), isSingleChunkLoop = false)
            pacerCurrentBeat = startChunkId?.let { fullTimeline.chunkStartBeats[it] } ?: 0f
            isSurahPacerPlaying = true
        } else {
            isSurahPacerPlaying = false
            pacerBarRootTop = null
        }
    }

    // 60fps monotonic clock driving the Beat Pacer + optional wooden beat tick sound
    LaunchedEffect(isAnyPacerPlaying, activePacerTimeline, practicingChunkId) {
        if (!isAnyPacerPlaying || activePacerTimeline.isEmpty) return@LaunchedEffect
        val isLoopingChunk = practicingChunkId != null
        val total = activePacerTimeline.totalBeats.coerceAtLeast(0.1f)
        var lastFrameNanos = 0L
        var lastTickKey = -1L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaMs = ((frameNanos - lastFrameNanos) / 1_000_000f).coerceIn(0f, 100f)
                    val deltaBeats = deltaMs / latestPacerBeatMs.coerceAtLeast(100).toFloat()
                    val nextBeat = pacerCurrentBeat + deltaBeats
                    if (nextBeat >= total) {
                        if (isLoopingChunk) {
                            pacerCurrentBeat = nextBeat % total
                            lastTickKey = -1L
                        } else {
                            pacerCurrentBeat = 0f
                            isSurahPacerPlaying = false
                            lastTickKey = -1L
                        }
                    } else {
                        pacerCurrentBeat = nextBeat
                    }
                }
                if (latestPacerTickSound && (isLoopingChunk || isSurahPacerPlaying)) {
                    val stepIdx = activePacerTimeline.stepIndexAtBeat(pacerCurrentBeat)
                    val step = activePacerTimeline.steps.getOrNull(stepIdx)
                    if (step != null &&
                        step.kind != PacerBeatKind.STOP_PAUSE &&
                        step.kind != PacerBeatKind.SAKTAH_PAUSE
                    ) {
                        val subBeat = if (step.bounceCount > 1) {
                            val frac = ((pacerCurrentBeat - step.startBeat) / step.beats.coerceAtLeast(0.01f))
                                .coerceIn(0f, 0.9999f)
                            kotlin.math.floor(frac * step.bounceCount).toInt()
                        } else {
                            0
                        }
                        val tickKey = (stepIdx.toLong() shl 8) or subBeat.toLong()
                        if (tickKey != lastTickKey) {
                            lastTickKey = tickKey
                            val isAccent = subBeat == 0 && (
                                step.kind == PacerBeatKind.MADD_2 ||
                                    step.kind == PacerBeatKind.MADD_4 ||
                                    step.kind == PacerBeatKind.MADD_6 ||
                                    step.kind == PacerBeatKind.GHUNNAH
                            )
                            PacerBeatSound.playTick(accent = isAccent)
                        }
                    } else {
                        lastTickKey = -1L
                    }
                } else {
                    lastTickKey = -1L
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    // Smoothly auto-scroll LazyColumn in Full-Surah Pacer mode so the active phrase stays comfortably in view
    LaunchedEffect(currentPacedChunkId, surahPacerOpen, isSurahPacerPlaying, pacerBarRootTop) {
        if (!surahPacerOpen || !isSurahPacerPlaying) return@LaunchedEffect
        val targetChunkId = currentPacedChunkId ?: return@LaunchedEffect
        val loaded = listItems ?: return@LaunchedEffect
        val chunkRect = chunkBounds[targetChunkId]
        val bottomGuard = pacerBarRootTop ?: (containerRootTop + with(density) { 420.dp.toPx() })
        val clearanceBottom = with(density) { 44.dp.toPx() }
        val clearanceTop = with(density) { 18.dp.toPx() }

        if (chunkRect == null) {
            val idx = loaded.indexOfFirst { item ->
                when (item) {
                    is GuidedListItem.AyahBlock -> item.ayah.chunks.any { it.id == targetChunkId }
                    is GuidedListItem.FlowGroup -> item.ayahs.any { b -> b.ayah.chunks.any { it.id == targetChunkId } }
                    else -> false
                }
            }
            if (idx >= 0) {
                val headerOffset = if (config.pointerFocusEnabled) 1 else 0
                listState.animateScrollToItem(idx + headerOffset)
            }
        } else if (chunkRect.bottom + clearanceBottom > bottomGuard) {
            val scrollDelta = (chunkRect.top - (containerRootTop + with(density) { 120.dp.toPx() }))
                .coerceAtLeast(chunkRect.bottom + clearanceBottom - bottomGuard)
            if (scrollDelta > 4f) {
                listState.animateScrollBy(scrollDelta)
            }
        } else if (chunkRect.top < containerRootTop + clearanceTop) {
            listState.animateScrollBy(chunkRect.top - (containerRootTop + with(density) { 80.dp.toPx() }))
        }
    }

    // If the Focus Info Box overlaps the focused chunk, smoothly scroll the chunk clear above it
    LaunchedEffect(activeChunkId, activeHint, hintBannerRootTop) {
        val currentId = activeChunkId ?: return@LaunchedEffect
        if (activeHint == null) {
            hintBannerRootTop = null
            return@LaunchedEffect
        }
        val bannerTop = hintBannerRootTop ?: return@LaunchedEffect
        val chunkRect = chunkBounds[currentId] ?: return@LaunchedEffect
        val clearancePx = with(density) { 16.dp.toPx() }
        val overlapPx = chunkRect.bottom + clearancePx - bannerTop
        if (overlapPx > 1f) {
            listState.animateScrollBy(overlapPx)
        }
    }

    // Sync lastKnownVerse to the focused chunk's verse so switching to Study Mode lands right on it
    LaunchedEffect(activeChunkId) {
        val currentId = activeChunkId ?: return@LaunchedEffect
        val parts = currentId.split(':')
        val surahNo = parts.getOrNull(0)?.toIntOrNull() ?: return@LaunchedEffect
        val ayahNo = parts.getOrNull(1)?.toIntOrNull() ?: return@LaunchedEffect
        readerVm.updateLastKnownVerse(ChapterVersePair(surahNo, ayahNo))
    }

    // Keep the Focus Info Box synced as the user slides across chunks while inspecting
    LaunchedEffect(activeChunkId, listItems) {
        val currentId = activeChunkId ?: return@LaunchedEffect
        if (activeHint == null) return@LaunchedEffect
        val loaded = listItems ?: return@LaunchedEffect
        val allBlocks = loaded.asSequence().flatMap { item ->
            when (item) {
                is GuidedListItem.AyahBlock -> sequenceOf(item)
                is GuidedListItem.FlowGroup -> item.ayahs.asSequence()
                else -> emptySequence()
            }
        }
        for (block in allBlocks) {
            val idx = block.ayah.chunks.indexOfFirst { it.id == currentId }
            if (idx >= 0) {
                val chunk = block.ayah.chunks[idx]
                val translit = block.chunkTransliterations.getOrNull(idx)?.takeIf { it.isNotBlank() }
                val transl = block.chunkTranslations.getOrNull(idx)?.takeIf { it.isNotBlank() }
                activeHint = buildChunkHintBanner(
                    chunk = chunk,
                    totalWordsInAyah = block.ayah.chunks.sumOf { it.words.size },
                    transliterationRaw = translit,
                    translationText = transl,
                    isIndonesian = isIndonesian,
                )
                break
            }
        }
    }

    // Track last known visible verse for read history & mode switching
    val navigateToVerseState = readerVm.navigateToVerse.collectAsStateWithLifecycle()
    val navigateToVerse by navigateToVerseState
    val isNavigating = remember(navigateToVerseState) {
        { navigateToVerseState.value != null }
    }

    LaunchedEffect(listState, listItems, config.pointerFocusEnabled) {
        val loaded = listItems ?: return@LaunchedEffect
        val headerOffset = if (config.pointerFocusEnabled) 1 else 0
        listState.onScrollIdle(isNavigating = isNavigating) {
            for (visibleItem in listState.layoutInfo.visibleItemsInfo) {
                val dataIndex = visibleItem.index - headerOffset
                if (dataIndex < 0) continue
                when (val item = loaded.getOrNull(dataIndex)) {
                    is GuidedListItem.AyahBlock -> {
                        readerVm.updateLastKnownVerse(
                            ChapterVersePair(item.ayah.surahNo, item.ayah.ayahNo)
                        )
                        break
                    }

                    is GuidedListItem.FlowGroup -> {
                        val visibleBlock = item.ayahs.firstOrNull { block ->
                            block.ayah.chunks.any { c ->
                                val rect = chunkBounds[c.id]
                                rect != null && rect.bottom > containerRootTop + 8f
                            }
                        } ?: item.ayahs.firstOrNull()
                        if (visibleBlock != null) {
                            readerVm.updateLastKnownVerse(
                                ChapterVersePair(visibleBlock.ayah.surahNo, visibleBlock.ayah.ayahNo)
                            )
                            break
                        }
                    }

                    else -> continue
                }
            }
        }
    }

    val totalWordsByAyah = remember(listItems) {
        val out = HashMap<Pair<Int, Int>, Int>()
        listItems.orEmpty().forEach { item ->
            when (item) {
                is GuidedListItem.AyahBlock -> {
                    out[item.ayah.surahNo to item.ayah.ayahNo] = item.ayah.chunks.sumOf { it.words.size }
                }
                is GuidedListItem.FlowGroup -> {
                    item.ayahs.forEach { block ->
                        out[block.ayah.surahNo to block.ayah.ayahNo] = block.ayah.chunks.sumOf { it.words.size }
                    }
                }
                else -> Unit
            }
        }
        out
    }

    LaunchedEffect(navigateToVerse, listItems, config.pointerFocusEnabled) {
        val (chapterNo, verseNo) = navigateToVerse ?: return@LaunchedEffect
        val loaded = listItems ?: return@LaunchedEffect
        val idx = loaded.indexOfFirst { item ->
            when (item) {
                is GuidedListItem.AyahBlock ->
                    item.ayah.surahNo == chapterNo && item.ayah.ayahNo == verseNo
                is GuidedListItem.FlowGroup ->
                    item.ayahs.any { it.ayah.surahNo == chapterNo && it.ayah.ayahNo == verseNo }
                else -> false
            }
        }
        if (idx >= 0) {
            val headerOffset = if (config.pointerFocusEnabled) 1 else 0
            val scrollIdx = if (idx > 0 && loaded[idx - 1] is GuidedListItem.SurahSeparator) {
                idx - 1
            } else idx
            val targetLazyIndex = scrollIdx + headerOffset

            // Wait until LazyColumn is attached and has at least targetLazyIndex + 1 items
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > targetLazyIndex }
            listState.scrollToItem(targetLazyIndex)

            // If target verse lives inside a multi-verse FlowGroup, refine scroll to its exact chunk
            val targetItem = loaded[idx]
            if (targetItem is GuidedListItem.FlowGroup) {
                withFrameNanos {}
                withFrameNanos {}
                val firstChunkId = targetItem.ayahs
                    .firstOrNull { it.ayah.surahNo == chapterNo && it.ayah.ayahNo == verseNo }
                    ?.ayah?.chunks?.firstOrNull()?.id
                val chunkRect = firstChunkId?.let { chunkBounds[it] }
                if (chunkRect != null) {
                    val desiredTop = containerRootTop + with(density) { 16.dp.toPx() }
                    val delta = chunkRect.top - desiredTop
                    if (abs(delta) > 6f) {
                        listState.scrollBy(delta)
                    }
                }
            }

            readerVm.completeVerseNavigation(ChapterVersePair(chapterNo, verseNo))
        }
    }

    // Audio playback verse sync
    val playerState = LocalRecitation.current
    val onVersePlay = LocalOnVersePlay.current
    val autoScrollSpeed by readerVm.autoScrollSpeed
    val playerVerseSync by readerVm.playerVerseSync
    // Guard against jumping to a previously-playing verse while an async StartCommand is in flight
    var pendingPlayVerse by remember { mutableStateOf<ChapterVersePair?>(null) }

    suspend fun scrollVerseToTop(
        loaded: List<GuidedListItem>,
        verse: ChapterVersePair,
        headerOffset: Int,
        keepChunkVisibleId: String? = null,
    ) {
        val idx = loaded.indexOfFirst { item ->
            when (item) {
                is GuidedListItem.AyahBlock ->
                    item.ayah.surahNo == verse.chapterNo && item.ayah.ayahNo == verse.verseNo
                is GuidedListItem.FlowGroup ->
                    item.ayahs.any { it.ayah.surahNo == verse.chapterNo && it.ayah.ayahNo == verse.verseNo }
                else -> false
            }
        }
        if (idx < 0) return

        val targetItem = loaded[idx]
        val targetAyah = when (targetItem) {
            is GuidedListItem.AyahBlock -> targetItem.ayah
            is GuidedListItem.FlowGroup -> targetItem.ayahs
                .firstOrNull { it.ayah.surahNo == verse.chapterNo && it.ayah.ayahNo == verse.verseNo }
                ?.ayah
            else -> null
        }
        val firstChunkId = targetAyah?.chunks?.firstOrNull()?.id
        val targetLazyIndex = idx + headerOffset
        val isItemVisible = listState.layoutInfo.visibleItemsInfo.any { it.index == targetLazyIndex }

        if (!isItemVisible || firstChunkId == null || chunkBounds[firstChunkId] == null) {
            listState.animateScrollToItem(targetLazyIndex)
            withFrameNanos {}
            withFrameNanos {}
        }

        val firstRect = firstChunkId?.let { chunkBounds[it] } ?: return
        val desiredTop = containerRootTop + with(density) { 16.dp.toPx() }
        var delta = firstRect.top - desiredTop

        // If a focused chunk inside this same (possibly long) verse would end up covered by the
        // Focus Info Box after aligning the verse start to the top, keep the focused chunk visible.
        if (keepChunkVisibleId != null && targetAyah.chunks.any { it.id == keepChunkVisibleId }) {
            val focusedRect = chunkBounds[keepChunkVisibleId]
            val bannerTop = hintBannerRootTop
            if (focusedRect != null && bannerTop != null) {
                val clearance = with(density) { 16.dp.toPx() }
                val projectedFocusedBottom = focusedRect.bottom - delta
                if (projectedFocusedBottom + clearance > bannerTop) {
                    delta += (projectedFocusedBottom + clearance - bannerTop)
                }
                val projectedFocusedTop = focusedRect.top - delta
                if (projectedFocusedTop < desiredTop) {
                    delta -= (desiredTop - projectedFocusedTop)
                }
            }
        }

        if (abs(delta) > 6f) {
            listState.animateScrollBy(delta)
        }
    }

    LaunchedEffect(listState, autoScrollSpeed, playerVerseSync, listItems, playerState, config.pointerFocusEnabled) {
        val loaded = listItems ?: return@LaunchedEffect
        if (autoScrollSpeed != null || !playerVerseSync) return@LaunchedEffect
        val headerOffset = if (config.pointerFocusEnabled) 1 else 0

        snapshotFlow {
            Triple(
                playerState.isAnyPlayingState.value,
                playerState.playingVerseState.value,
                pendingPlayVerse,
            )
        }
            .distinctUntilChanged()
            .collectLatest { (isPlaying, playingVerse, pending) ->
                if (!isPlaying || !playingVerse.isValid) {
                    return@collectLatest
                }
                if (pending != null) {
                    if (playingVerse != pending) return@collectLatest
                    pendingPlayVerse = null
                }
                scrollVerseToTop(
                    loaded = loaded,
                    verse = playingVerse,
                    headerOffset = headerOffset,
                    keepChunkVisibleId = activeChunkId,
                )
            }
    }

    LaunchedEffect(listItems, playerState) {
        val loaded = listItems ?: return@LaunchedEffect
        snapshotFlow {
            val playingVerse = playerState.playingVerseState.value
            if (!playingVerse.isValid) return@snapshotFlow false
            loaded.any { item ->
                when (item) {
                    is GuidedListItem.AyahBlock ->
                        item.ayah.surahNo == playingVerse.chapterNo &&
                                item.ayah.ayahNo == playingVerse.verseNo
                    is GuidedListItem.FlowGroup ->
                        item.ayahs.any {
                            it.ayah.surahNo == playingVerse.chapterNo &&
                                    it.ayah.ayahNo == playingVerse.verseNo
                        }
                    else -> false
                }
            }
        }
            .distinctUntilChanged()
            .collect { onSyncStateChanged(it) }
    }

    val loadedItems = listItems
    if (loadedItems == null) {
        Loader(fill = true)
        return
    }

    // Anti-occlusion vertical offset: finger rests in the whitespace lane below each line
    val fingerAntiOcclusionOffsetPx = with(density) { 22.dp.toPx() }
    val pointerTrackingModifier = Modifier
        .onGloballyPositioned { coords ->
            val pos = coords.positionInRoot()
            containerRootLeft = pos.x
            containerRootTop = pos.y
        }
        .pointerInput(config.pointerFocusEnabled, fingerAntiOcclusionOffsetPx) {
            val touchSlop = viewConfiguration.touchSlop
            awaitPointerEventScope {
                var downPos: Offset? = null
                // 0 = undecided, 1 = horizontal line tracking, 2 = vertical scroll
                var gestureMode = 0
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val changes = event.changes

                    // 1. Stylus / Pen native hover tracking (no contact required)
                    val stylusHover = changes.firstOrNull {
                        it.type == PointerType.Stylus && !it.pressed
                    }
                    if (stylusHover != null && (event.type == PointerEventType.Move || event.type == PointerEventType.Enter)) {
                        val rootX = containerRootLeft + stylusHover.position.x
                        val rootY = containerRootTop + stylusHover.position.y
                        val hit = findNearestChunk(chunkBounds, rootX, rootY)
                        if (hit != activeChunkId) {
                            activeChunkId = hit
                        }
                        continue
                    }
                    if (event.type == PointerEventType.Exit && !config.pointerFocusEnabled) {
                        activeChunkId = null
                        continue
                    }

                    // 2. Finger Pointer Mode ("Tunjuk Ngaji"):
                    //    - Dominant vertical swipe -> native vertical scrolling (never blocked!)
                    //    - Dominant horizontal glide -> snaps smoothly across chunks without vertical jitter
                    if (config.pointerFocusEnabled) {
                        val pressed = changes.filter { it.pressed }
                        if (pressed.size != 1) {
                            downPos = null
                            gestureMode = 0
                            continue
                        }

                        val p = pressed.first()
                        val start = downPos
                        if (start == null) {
                            downPos = p.position
                            gestureMode = 0
                            continue
                        }

                        if (gestureMode == 0) {
                            val dx = abs(p.position.x - start.x)
                            val dy = abs(p.position.y - start.y)
                            if (dx > touchSlop || dy > touchSlop) {
                                gestureMode = if (dx > dy * 1.15f) 1 else 2
                            }
                        }

                        if (gestureMode == 1) {
                            // Consume horizontal line-tracking moves so LazyColumn stays steady
                            p.consume()
                            val rootX = containerRootLeft + p.position.x
                            val rootY = containerRootTop + p.position.y - fingerAntiOcclusionOffsetPx
                            val hit = findNearestChunk(chunkBounds, rootX, rootY)
                            if (hit != null && hit != activeChunkId) {
                                activeChunkId = hit
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    } else {
                        downPos = null
                        gestureMode = 0
                    }
                }
            }
        }

        .pointerInput(Unit) {
            // 2-finger pinch-to-zoom for font size (never interferes with 1-finger scroll or pointer focus)
            awaitPointerEventScope {
                var isPinching = false
                var currentScale = 1f
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val pressedCount = event.changes.count { it.pressed }
                    if (pressedCount >= 2) {
                        if (!isPinching) {
                            isPinching = true
                            currentScale = pinchZoomMult ?: latestArabicSizeMult
                        }
                        val zoom = event.calculateZoom()
                        if (zoom != 1f && zoom.isFinite()) {
                            currentScale = (currentScale * zoom).coerceIn(0.5f, 2.0f)
                            pinchZoomMult = currentScale
                            event.changes.forEach { it.consume() }
                        }
                    } else if (isPinching) {
                        val finalScale = currentScale
                        isPinching = false
                        pinchZoomMult = null
                        scope.launch {
                            ReaderPreferences.setArabicTextSizeMultiplier(finalScale)
                        }
                    }
                }
            }
        }
        .pointerInput(Unit) {
            val touchSlop = viewConfiguration.touchSlop
            awaitPointerEventScope {
                var tapDownPos: Offset? = null
                var tapMoved = false
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val changes = event.changes
                    if (changes.size != 1) {
                        tapDownPos = null
                        tapMoved = false
                        continue
                    }
                    val c = changes.first()
                    if (c.pressed) {
                        if (tapDownPos == null) {
                            tapDownPos = c.position
                            tapMoved = false
                        } else if (!tapMoved) {
                            val dx = abs(c.position.x - tapDownPos.x)
                            val dy = abs(c.position.y - tapDownPos.y)
                            if (dx > touchSlop || dy > touchSlop) {
                                tapMoved = true
                            }
                        }
                    } else if (tapDownPos != null) {
                        if (!tapMoved && !c.isConsumed) {
                            val rootPoint = Offset(
                                containerRootLeft + c.position.x,
                                containerRootTop + c.position.y,
                            )
                            val hitChunk = chunkBounds.values.any { it.contains(rootPoint) }
                            if (!hitChunk && (activeChunkId != null || activeHint != null || practicingChunkId != null)) {
                                activeChunkId = null
                                activeHint = null
                                practicingChunkId = null
                            }
                        }
                        tapDownPos = null
                        tapMoved = false
                    }
                }
            }
        }

    val highlightState = LocalTransientVerseHighlight.current
    val playingVerse = playerState.playingVerseState.value
    val isAnyPlaying = playerState.isAnyPlayingState.value
    val pageBackgroundColor = if (isDark) colorScheme.background else Color(0xFFFAF9F6)

    val effectiveActiveChunkId = when {
        practicingChunkId != null -> practicingChunkId
        surahPacerOpen -> currentPacedChunkId
        else -> activeChunkId
    }
    // Keep surrounding text readable during Full-Surah Pacer so the reader can scan ahead smoothly
    val dimInactiveChunks = !surahPacerOpen && effectiveActiveChunkId != null

    CompositionLocalProvider(
        LocalPacerAnchorRegistry provides if (isAnyPacerVisible) pacerRegistry else null,
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackgroundColor)
            .then(pointerTrackingModifier),
    ) {
        val listBottomPadding by animateDpAsState(
            targetValue = if (activeHint != null || surahPacerOpen) 180.dp else 16.dp,
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (nestedScrollConnection == null) Modifier
                    else Modifier.nestedScroll(nestedScrollConnection)
                )
                .readerAutoScroll(listState, readerVm),
            contentPadding = PaddingValues(top = 12.dp, bottom = listBottomPadding),
        ) {
            if (config.pointerFocusEnabled) {
                item(key = "guided_pointer_banner") {
                    PointerModeHelperStrip(
                        hasFocusedChunk = activeChunkId != null,
                        onClearFocus = { activeChunkId = null },
                    )
                }
            }

            items(
                items = loadedItems,
                key = { it.key },
                contentType = { it::class },
            ) { item ->
                when (item) {
                    is GuidedListItem.SurahSeparator -> GuidedSurahSeparator(item.surahNo)
                    is GuidedListItem.AyahBlock -> {
                        val isPlayingThisAyah = isAnyPlaying &&
                                playingVerse.chapterNo == item.ayah.surahNo &&
                                playingVerse.verseNo == item.ayah.ayahNo
                        val isTransientHighlighted = highlightState.verse?.chapterNo == item.ayah.surahNo &&
                                highlightState.verse.verseNo == item.ayah.ayahNo

                        val showOnFocusBanner = config.transliterationMode == GuidedTransliterationMode.ON_FOCUS ||
                                config.translationMode == GuidedTranslationMode.ON_FOCUS

                        GuidedAyahView(
                            ayah = item.ayah,
                            transliterationRaw = item.transliterationRaw,
                            chunkTransliterations = item.chunkTransliterations,
                            translationAyahText = item.translationAyahText,
                            chunkTranslations = item.chunkTranslations,
                            config = config,
                            arabicTextStyle = arabicTextStyle,
                            isDark = isDark,
                            activeChunkId = effectiveActiveChunkId,
                            dimInactiveChunks = dimInactiveChunks,
                            isPlayingAyah = isPlayingThisAyah,
                            transientHighlightAlpha = if (isTransientHighlighted) highlightState.alpha.value else 0f,
                            onChunkBoundsChanged = { id, rect -> chunkBounds[id] = rect },
                            onChunkTap = { chunk, chunkTranslit, chunkTransl ->
                                if (surahPacerOpen) {
                                    activePacerTimeline.chunkStartBeats[chunk.id]?.let { startBeat ->
                                        pacerCurrentBeat = startBeat
                                    }
                                    return@GuidedAyahView
                                }
                                if (config.pointerFocusEnabled) {
                                    if (activeChunkId == chunk.id) {
                                        activeChunkId = null
                                        activeHint = null
                                        practicingChunkId = null
                                    } else {
                                        activeChunkId = chunk.id
                                        if (practicingChunkId != null) {
                                            practicingChunkId = chunk.id
                                            pacerCurrentBeat = 0f
                                        }
                                        if (showOnFocusBanner) {
                                            activeHint = buildChunkHintBanner(
                                                chunk = chunk,
                                                totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                                transliterationRaw = chunkTranslit,
                                                translationText = chunkTransl,
                                                isIndonesian = isIndonesian,
                                            )
                                        }
                                    }
                                } else if (chunk.trailingWaqafDisplay == WaqafDisplayStyle.SAKTAH_BADGE) {
                                    activeChunkId = chunk.id
                                    if (practicingChunkId != null) {
                                        practicingChunkId = chunk.id
                                        pacerCurrentBeat = 0f
                                    }
                                    activeHint = buildChunkHintBanner(
                                        chunk = chunk,
                                        totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                        transliterationRaw = chunkTranslit,
                                        translationText = chunkTransl,
                                        isIndonesian = isIndonesian,
                                        overrideHintText = saktahHintText,
                                    )
                                } else if (chunk.trailingWaqafDisplay == WaqafDisplayStyle.MUANAQAH_PAIR) {
                                    activeChunkId = chunk.id
                                    if (practicingChunkId != null) {
                                        practicingChunkId = chunk.id
                                        pacerCurrentBeat = 0f
                                    }
                                    activeHint = buildChunkHintBanner(
                                        chunk = chunk,
                                        totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                        transliterationRaw = chunkTranslit,
                                        translationText = chunkTransl,
                                        isIndonesian = isIndonesian,
                                        overrideHintText = muanaqahHintText,
                                    )
                                } else if (showOnFocusBanner) {
                                    if (activeChunkId == chunk.id && activeHint != null) {
                                        activeChunkId = null
                                        activeHint = null
                                        practicingChunkId = null
                                        chunkAudioPlayer.stop()
                                    } else {
                                        activeChunkId = chunk.id
                                        if (practicingChunkId != null) {
                                            practicingChunkId = chunk.id
                                            pacerCurrentBeat = 0f
                                        }
                                        activeHint = buildChunkHintBanner(
                                            chunk = chunk,
                                            totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                            transliterationRaw = chunkTranslit,
                                            translationText = chunkTransl,
                                            isIndonesian = isIndonesian,
                                        )
                                    }
                                }
                            },
                            onChunkLongPress = { chunk, chunkTranslit, chunkTransl ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                surahPacerOpen = false
                                isSurahPacerPlaying = false
                                activeChunkId = chunk.id
                                if (practicingChunkId != null) {
                                    practicingChunkId = chunk.id
                                    pacerCurrentBeat = 0f
                                }
                                activeHint = buildChunkHintBanner(
                                    chunk = chunk,
                                    totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                    transliterationRaw = chunkTranslit,
                                    translationText = chunkTransl,
                                    isIndonesian = isIndonesian,
                                )
                            },
                            onAyahBadgeClick = {
                                val target = ChapterVersePair(item.ayah.surahNo, item.ayah.ayahNo)
                                val isPlayingTarget = isAnyPlaying &&
                                        playingVerse.chapterNo == target.chapterNo &&
                                        playingVerse.verseNo == target.verseNo
                                if (isPlayingTarget) {
                                    playerState.controller.pause()
                                } else {
                                    pendingPlayVerse = target
                                    onVersePlay?.invoke()
                                    playerState.controller.start(target)
                                }
                            },
                        )
                    }

                    is GuidedListItem.FlowGroup -> {
                        val showOnFocusBanner = config.transliterationMode == GuidedTransliterationMode.ON_FOCUS ||
                                config.translationMode == GuidedTranslationMode.ON_FOCUS

                        GuidedFlowGroupView(
                            ayahBlocks = item.ayahs,
                            config = config,
                            arabicTextStyle = arabicTextStyle,
                            isDark = isDark,
                            activeChunkId = effectiveActiveChunkId,
                            dimInactiveChunks = dimInactiveChunks,
                            playingVerse = if (isAnyPlaying) playingVerse else null,
                            transientHighlightVerse = highlightState.verse,
                            transientHighlightAlpha = highlightState.alpha.value,
                            onChunkBoundsChanged = { id, rect -> chunkBounds[id] = rect },
                            onChunkTap = { chunk, chunkTranslit, chunkTransl ->
                                if (surahPacerOpen) {
                                    activePacerTimeline.chunkStartBeats[chunk.id]?.let { startBeat ->
                                        pacerCurrentBeat = startBeat
                                    }
                                    return@GuidedFlowGroupView
                                }
                                if (config.pointerFocusEnabled) {
                                    if (activeChunkId == chunk.id) {
                                        activeChunkId = null
                                        activeHint = null
                                        practicingChunkId = null
                                    } else {
                                        activeChunkId = chunk.id
                                        if (practicingChunkId != null) {
                                            practicingChunkId = chunk.id
                                            pacerCurrentBeat = 0f
                                        }
                                        if (showOnFocusBanner) {
                                            activeHint = buildChunkHintBanner(
                                                chunk = chunk,
                                                totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                                transliterationRaw = chunkTranslit,
                                                translationText = chunkTransl,
                                                isIndonesian = isIndonesian,
                                            )
                                        }
                                    }
                                } else if (chunk.trailingWaqafDisplay == WaqafDisplayStyle.SAKTAH_BADGE) {
                                    activeChunkId = chunk.id
                                    if (practicingChunkId != null) {
                                        practicingChunkId = chunk.id
                                        pacerCurrentBeat = 0f
                                    }
                                    activeHint = buildChunkHintBanner(
                                        chunk = chunk,
                                        totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                        transliterationRaw = chunkTranslit,
                                        translationText = chunkTransl,
                                        isIndonesian = isIndonesian,
                                        overrideHintText = saktahHintText,
                                    )
                                } else if (chunk.trailingWaqafDisplay == WaqafDisplayStyle.MUANAQAH_PAIR) {
                                    activeChunkId = chunk.id
                                    if (practicingChunkId != null) {
                                        practicingChunkId = chunk.id
                                        pacerCurrentBeat = 0f
                                    }
                                    activeHint = buildChunkHintBanner(
                                        chunk = chunk,
                                        totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                        transliterationRaw = chunkTranslit,
                                        translationText = chunkTransl,
                                        isIndonesian = isIndonesian,
                                        overrideHintText = muanaqahHintText,
                                    )
                                } else if (showOnFocusBanner) {
                                    if (activeChunkId == chunk.id && activeHint != null) {
                                        activeChunkId = null
                                        activeHint = null
                                        practicingChunkId = null
                                        chunkAudioPlayer.stop()
                                    } else {
                                        activeChunkId = chunk.id
                                        if (practicingChunkId != null) {
                                            practicingChunkId = chunk.id
                                            pacerCurrentBeat = 0f
                                        }
                                        activeHint = buildChunkHintBanner(
                                            chunk = chunk,
                                            totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                            transliterationRaw = chunkTranslit,
                                            translationText = chunkTransl,
                                            isIndonesian = isIndonesian,
                                        )
                                    }
                                }
                            },
                            onChunkLongPress = { chunk, chunkTranslit, chunkTransl ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                surahPacerOpen = false
                                isSurahPacerPlaying = false
                                activeChunkId = chunk.id
                                if (practicingChunkId != null) {
                                    practicingChunkId = chunk.id
                                    pacerCurrentBeat = 0f
                                }
                                activeHint = buildChunkHintBanner(
                                    chunk = chunk,
                                    totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
                                    transliterationRaw = chunkTranslit,
                                    translationText = chunkTransl,
                                    isIndonesian = isIndonesian,
                                )
                            },
                            onAyahBadgeClick = { surahNo, ayahNo ->
                                val target = ChapterVersePair(surahNo, ayahNo)
                                val isPlayingTarget = isAnyPlaying &&
                                        playingVerse.chapterNo == target.chapterNo &&
                                        playingVerse.verseNo == target.verseNo
                                if (isPlayingTarget) {
                                    playerState.controller.pause()
                                } else {
                                    pendingPlayVerse = target
                                    onVersePlay?.invoke()
                                    playerState.controller.start(target)
                                }
                            },
                        )
                    }
                }
            }

            if (viewType != null && loadedItems.isNotEmpty()) {
                item(key = "guided_reader_nav_footer") {
                    ReaderFooterNavigator(
                        readerVm = readerVm,
                        viewType = viewType,
                        listState = listState,
                    )
                }
            }
        }

        // 60fps Bouncing-Dot Beat Pacer Overlay (touch-transparent, draws over LazyColumn without recomposing items)
        if (isAnyPacerVisible && !activePacerTimeline.isEmpty) {
            GuidedBeatPacerOverlayCanvas(
                timeline = activePacerTimeline,
                currentBeatProvider = { pacerCurrentBeat },
                isPlaying = isAnyPacerPlaying,
                registry = pacerRegistry,
                containerRootOffsetProvider = { Offset(containerRootLeft, containerRootTop) },
                isDark = isDark,
                primaryColor = colorScheme.primary,
                useLatinDigits = config.useLatinVerseNumbers,
            )
        }

        // Floating zoom percentage indicator while pinching
        AnimatedVisibility(
            visible = pinchZoomMult != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp),
        ) {
            val pct = ((pinchZoomMult ?: arabicSizeMult) * 100f).roundToInt()
            Surface(
                shape = CircleShape,
                color = colorScheme.inverseSurface.alpha(0.88f),
                shadowElevation = 4.dp,
            ) {
                Text(
                    text = "$pct%",
                    style = typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.inverseOnSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }

        // Floating 1-line Tajweed Hint Banner on Press-and-Hold
        AnimatedVisibility(
            visible = activeHint != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp),
        ) {
            activeHint?.let { hint ->
                Surface(
                    shape = shapes.large,
                    color = if (isDark) colorScheme.surfaceContainerHigh else Color.White,
                    border = BorderStroke(
                        1.dp,
                        if (isDark) colorScheme.primary.alpha(0.35f) else colorScheme.outlineVariant.alpha(0.75f),
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            hintBannerRootTop = coords.boundsInRoot().top
                        },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            val hintTranslit = hint.transliterationRaw?.takeIf { it.isNotBlank() }
                            if (hintTranslit != null) {
                                val colors = colorScheme
                                val formattedHintTranslit = remember(hintTranslit, colors) {
                                    buildTranslationAnnotatedString(
                                        text = hintTranslit,
                                        slug = TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION,
                                        colorScheme = colors,
                                        actions = null,
                                    )
                                }
                                Text(
                                    text = formattedHintTranslit,
                                    style = typography.bodyMedium,
                                    color = colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            val hintTransl = hint.translationText?.takeIf { it.isNotBlank() }
                            if (hintTransl != null) {
                                Text(
                                    text = "\"$hintTransl\"",
                                    style = typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = colorScheme.secondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = hint.hintText,
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val lessonId = hint.relatedLessonId
                            val lessonTitle = hint.relatedLessonTitle
                            if (lessonId != null && lessonTitle != null) {
                                Surface(
                                    shape = CircleShape,
                                    color = colorScheme.primary.alpha(if (isDark) 0.20f else 0.10f),
                                    border = BorderStroke(
                                        0.8.dp,
                                        colorScheme.primary.alpha(if (isDark) 0.40f else 0.26f),
                                    ),
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            Platform.navigator.navigate(
                                                AppRoute.Screen(
                                                    AppRoutes.TAJWEED,
                                                    mapOf(TajweedRouteExtras.LESSON_ID to lessonId),
                                                )
                                            )
                                        },
                                ) {
                                    Text(
                                        text = stringResource(Res.string.guided_learn_rule, lessonTitle),
                                        style = typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            if (practicingChunkId == hint.chunkId) {
                                ChunkPracticePacerStrip(
                                    speed = effectivePacerSpeed,
                                    tickSoundEnabled = pacerTickSoundEnabled,
                                    currentStep = currentPacerStep,
                                    isDark = isDark,
                                    useLatinDigits = config.useLatinVerseNumbers,
                                    onSetSpeed = { newSpeed ->
                                        livePacerSpeedPreview = null
                                        scope.launch {
                                            GuidedReadingPreferences.setPacerBeatMs(
                                                PacerTempoPreset.beatMsFromSpeed(newSpeed)
                                            )
                                        }
                                    },
                                    onToggleTickSound = {
                                        scope.launch {
                                            GuidedReadingPreferences.setPacerTickSoundEnabled(!pacerTickSoundEnabled)
                                        }
                                    },
                                )
                            }
                        }

                        val copyChunkDesc = stringResource(Res.string.guided_copy_chunk)
                        val copiedMsg = stringResource(Res.string.copiedToClipboard)
                        IconButton(
                            onClick = {
                                val textToCopy = "${hint.verse.chapterNo}:${hint.verse.verseNo} ${hint.chunkArabic}"
                                Platform.system.clipboardManager.copy(textToCopy, label = copyChunkDesc)
                                Platform.messages.showClipboard(copiedMsg)
                            },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .semantics { contentDescription = copyChunkDesc },
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.icon_copy),
                                contentDescription = copyChunkDesc,
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }

                        val isPracticingThisHint = practicingChunkId == hint.chunkId
                        val practicePacerDesc = stringResource(
                            if (isPracticingThisHint) Res.string.guided_pacer_stop_practice
                            else Res.string.guided_pacer_practice_chunk
                        )
                        IconButton(
                            onClick = {
                                if (isPracticingThisHint) {
                                    practicingChunkId = null
                                } else {
                                    surahPacerOpen = false
                                    isSurahPacerPlaying = false
                                    pacerCurrentBeat = 0f
                                    practicingChunkId = hint.chunkId
                                }
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isPracticingThisHint) colorScheme.primary.alpha(if (isDark) 0.22f else 0.12f)
                                    else Color.Transparent
                                )
                                .semantics { contentDescription = practicePacerDesc },
                        ) {
                            BeatPacerIcon(
                                tint = if (isPracticingThisHint) colorScheme.primary else colorScheme.onSurfaceVariant,
                                size = 18.dp,
                            )
                        }

                        val isPlayingThisChunk = chunkAudioPlayer.activeChunkId == hint.chunkId &&
                                (chunkAudioPlayer.isPlaying || chunkAudioPlayer.isLoading)
                        val isLoadingThisChunk = chunkAudioPlayer.activeChunkId == hint.chunkId &&
                                chunkAudioPlayer.isLoading
                        val isPlayingThisHintVerse = isAnyPlaying &&
                                playingVerse.chapterNo == hint.verse.chapterNo &&
                                playingVerse.verseNo == hint.verse.verseNo

                        // Primary: Play just this chunk (falls back to full verse if reciter lacks word timings)
                        SimpleTooltip(
                            text = stringResource(
                                if (isPlayingThisChunk) Res.string.guided_stop_chunk else Res.string.guided_play_chunk,
                            )
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isPlayingThisChunk) {
                                    colorScheme.primary
                                } else {
                                    colorScheme.primary.alpha(if (isDark) 0.22f else 0.12f)
                                },
                                border = if (isPlayingThisChunk) null else BorderStroke(
                                    0.8.dp,
                                    colorScheme.primary.alpha(if (isDark) 0.42f else 0.28f),
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        if (isPlayingThisChunk) {
                                            chunkAudioPlayer.stop()
                                        } else {
                                            if (isAnyPlaying) {
                                                playerState.controller.pause()
                                            }
                                            scope.launch {
                                                val started = chunkAudioPlayer.playChunk(
                                                    chunkId = hint.chunkId,
                                                    surahNo = hint.verse.chapterNo,
                                                    ayahNo = hint.verse.verseNo,
                                                    startWordIdx = hint.startWordIdx,
                                                    endWordIdx = hint.endWordIdx,
                                                    totalWordsInAyah = hint.totalWordsInAyah,
                                                    settings = playerState.controller.state.value.settings,
                                                )
                                                if (started) {
                                                    scrollVerseToTop(
                                                        loaded = loadedItems,
                                                        verse = hint.verse,
                                                        headerOffset = if (config.pointerFocusEnabled) 1 else 0,
                                                        keepChunkVisibleId = hint.chunkId,
                                                    )
                                                } else {
                                                    pendingPlayVerse = hint.verse
                                                    onVersePlay?.invoke()
                                                    playerState.controller.start(hint.verse)
                                                }
                                            }
                                        }
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (isLoadingThisChunk) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 1.8.dp,
                                            color = colorScheme.onPrimary,
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(
                                                if (isPlayingThisChunk) Res.drawable.ic_pause else Res.drawable.ic_play
                                            ),
                                            contentDescription = stringResource(
                                                if (isPlayingThisChunk) Res.string.guided_stop_chunk else Res.string.guided_play_chunk,
                                            ),
                                            tint = if (isPlayingThisChunk) colorScheme.onPrimary else colorScheme.primary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    Text(
                                        text = stringResource(Res.string.guided_play_chunk_short),
                                        style = typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isPlayingThisChunk) colorScheme.onPrimary else colorScheme.primary,
                                    )
                                }
                            }
                        }

                        // Secondary: Play full verse continuously
                        SimpleTooltip(
                            text = stringResource(
                                if (isPlayingThisHintVerse) Res.string.guided_pause_verse else Res.string.guided_play_verse,
                            )
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isPlayingThisHintVerse) {
                                    colorScheme.primary.alpha(if (isDark) 0.22f else 0.12f)
                                } else if (isDark) {
                                    colorScheme.surfaceContainerHighest
                                } else {
                                    colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isPlayingThisHintVerse) {
                                        colorScheme.primary.alpha(if (isDark) 0.42f else 0.28f)
                                    } else {
                                        colorScheme.outlineVariant.alpha(0.75f)
                                    },
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        chunkAudioPlayer.stop()
                                        if (isPlayingThisHintVerse) {
                                            playerState.controller.pause()
                                        } else {
                                            pendingPlayVerse = hint.verse
                                            onVersePlay?.invoke()
                                            playerState.controller.start(hint.verse)
                                        }
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            if (isPlayingThisHintVerse) Res.drawable.ic_pause else Res.drawable.ic_play
                                        ),
                                        contentDescription = stringResource(
                                            if (isPlayingThisHintVerse) Res.string.guided_pause_verse else Res.string.guided_play_verse,
                                        ),
                                        tint = if (isPlayingThisHintVerse) colorScheme.primary else colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = stringResource(Res.string.guided_play_verse_short),
                                        style = typography.labelSmall,
                                        color = if (isPlayingThisHintVerse) colorScheme.primary else colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                chunkAudioPlayer.stop()
                                activeHint = null
                                activeChunkId = null
                                practicingChunkId = null
                                hintBannerRootTop = null
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.dr_icon_close),
                                contentDescription = stringResource(Res.string.guided_dismiss_hint),
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        // Floating Full-Surah Beat Pacer Control Bar
        AnimatedVisibility(
            visible = surahPacerOpen && activeHint == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp),
        ) {
            val activeChunkTextMeta = currentPacedChunkId?.let { chunkTextMetaById[it] }
            GuidedSurahPacerBar(
                isPlaying = isSurahPacerPlaying,
                speed = effectivePacerSpeed,
                tickSoundEnabled = pacerTickSoundEnabled,
                showTranslit = pacerShowTranslit,
                showTranslation = pacerShowTranslation,
                activeTranslitRaw = activeChunkTextMeta?.first,
                activeTranslationText = activeChunkTextMeta?.second,
                currentStep = currentPacerStep,
                isDark = isDark,
                useLatinDigits = config.useLatinVerseNumbers,
                onTogglePlay = {
                    if (!isSurahPacerPlaying && activePacerTimeline.totalBeats > 0f && pacerCurrentBeat >= activePacerTimeline.totalBeats) {
                        pacerCurrentBeat = 0f
                    }
                    isSurahPacerPlaying = !isSurahPacerPlaying
                },
                onPrevChunk = {
                    val currentId = currentPacedChunkId ?: activePacerTimeline.chunkOrder.firstOrNull()
                    if (currentId != null) {
                        activePacerTimeline.prevChunkStartBeat(currentId, pacerCurrentBeat)?.let {
                            pacerCurrentBeat = it
                        }
                    }
                },
                onNextChunk = {
                    val currentId = currentPacedChunkId ?: activePacerTimeline.chunkOrder.firstOrNull()
                    if (currentId != null) {
                        activePacerTimeline.nextChunkStartBeat(currentId)?.let {
                            pacerCurrentBeat = it
                        }
                    }
                },
                onPreviewSpeed = { newSpeed ->
                    livePacerSpeedPreview = newSpeed
                },
                onCommitSpeed = { newSpeed ->
                    livePacerSpeedPreview = null
                    scope.launch {
                        GuidedReadingPreferences.setPacerBeatMs(
                            PacerTempoPreset.beatMsFromSpeed(newSpeed)
                        )
                    }
                },
                onToggleTickSound = {
                    scope.launch {
                        GuidedReadingPreferences.setPacerTickSoundEnabled(!pacerTickSoundEnabled)
                    }
                },
                onToggleShowTranslit = {
                    scope.launch {
                        GuidedReadingPreferences.setPacerShowTranslit(!pacerShowTranslit)
                    }
                },
                onToggleShowTranslation = {
                    scope.launch {
                        GuidedReadingPreferences.setPacerShowTranslation(!pacerShowTranslation)
                    }
                },
                onClose = {
                    surahPacerOpen = false
                    isSurahPacerPlaying = false
                },
                modifier = Modifier.onGloballyPositioned { coords ->
                    pacerBarRootTop = coords.boundsInRoot().top
                },
            )
        }
    }
    }
}

@Composable
private fun PointerModeHelperStrip(
    hasFocusedChunk: Boolean,
    onClearFocus: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(shapes.medium)
            .background(colorScheme.primaryContainer.alpha(0.45f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(Res.string.guided_pointer_banner),
            style = typography.labelSmall,
            color = colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (hasFocusedChunk) {
            Text(
                text = stringResource(Res.string.guided_reset),
                style = typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
                modifier = Modifier
                    .clickable(onClick = onClearFocus)
                    .padding(start = 8.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuidedAyahView(
    ayah: GuidedAyah,
    transliterationRaw: String?,
    chunkTransliterations: List<String>,
    translationAyahText: String?,
    chunkTranslations: List<String>,
    config: GuidedReadingConfig,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
    activeChunkId: String?,
    dimInactiveChunks: Boolean,
    isPlayingAyah: Boolean,
    transientHighlightAlpha: Float,
    onChunkBoundsChanged: (String, Rect) -> Unit,
    onChunkTap: (GuidedChunk, String?, String?) -> Unit,
    onChunkLongPress: (GuidedChunk, String?, String?) -> Unit,
    onAyahBadgeClick: () -> Unit,
) {
    val ayahBgColor = when {
        isPlayingAyah -> colorScheme.primary.alpha(0.08f)
        transientHighlightAlpha > 0.01f -> colorScheme.primary.alpha(0.14f * transientHighlightAlpha)
        else -> Color.Transparent
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ayahBgColor)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            val isPacerActive = LocalPacerAnchorRegistry.current != null
            GuidedChunkFlowLayout(
                modifier = Modifier.fillMaxWidth(),
                horizontalGap = config.chunkGapDp.dp,
                // Vertical spacing reserves anti-occlusion pointer lane & overhead pacer lane
                verticalGap = when {
                    config.pointerFocusEnabled -> 18.dp
                    isPacerActive -> 14.dp
                    else -> 10.dp
                },
            ) {
                ayah.chunks.forEachIndexed { chunkIdx, chunk ->
                    val isThisActive = activeChunkId == chunk.id
                    val isDimmedByPointer = dimInactiveChunks && !isThisActive
                    val chunkTranslit = chunkTransliterations.getOrNull(chunkIdx)
                        ?.takeIf { it.isNotBlank() }
                    val inlineChunkTranslit = if (config.transliterationMode == GuidedTransliterationMode.PER_CHUNK) {
                        chunkTranslit
                    } else null
                    val chunkTransl = chunkTranslations.getOrNull(chunkIdx)
                        ?.takeIf { it.isNotBlank() }
                    val inlineChunkTransl = if (config.translationMode == GuidedTranslationMode.PER_CHUNK) {
                        chunkTransl
                    } else null

                    GuidedChunkCell(
                        chunk = chunk,
                        chunkTransliteration = inlineChunkTranslit,
                        chunkTranslation = inlineChunkTransl,
                        config = config,
                        arabicTextStyle = arabicTextStyle,
                        isDark = isDark,
                        isActive = isThisActive,
                        isDimmed = isDimmedByPointer,
                        onBoundsChanged = { rect -> onChunkBoundsChanged(chunk.id, rect) },
                        onTap = { onChunkTap(chunk, chunkTranslit, chunkTransl) },
                        onLongPress = { onChunkLongPress(chunk, chunkTranslit, chunkTransl) },
                        onAyahBadgeClick = onAyahBadgeClick,
                    )
                }
            }
        }

        if (!transliterationRaw.isNullOrBlank()) {
            val colors = colorScheme
            val formattedTranslit = remember(transliterationRaw, colors) {
                buildTranslationAnnotatedString(
                    text = transliterationRaw,
                    slug = TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION,
                    colorScheme = colors,
                    actions = null,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = formattedTranslit,
                style = typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            )
        }

        if (!translationAyahText.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = translationAyahText,
                style = typography.bodyMedium,
                color = colorScheme.onSurface.alpha(0.8f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            )
        }

        Spacer(Modifier.height(6.dp))
        HorizontalDivider(
            color = colorScheme.outlineVariant.alpha(0.28f),
            thickness = 0.5.dp,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuidedFlowGroupView(
    ayahBlocks: List<GuidedListItem.AyahBlock>,
    config: GuidedReadingConfig,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
    activeChunkId: String?,
    dimInactiveChunks: Boolean,
    playingVerse: ChapterVersePair?,
    transientHighlightVerse: ChapterVersePair?,
    transientHighlightAlpha: Float,
    onChunkBoundsChanged: (String, Rect) -> Unit,
    onChunkTap: (GuidedChunk, String?, String?) -> Unit,
    onChunkLongPress: (GuidedChunk, String?, String?) -> Unit,
    onAyahBadgeClick: (surahNo: Int, ayahNo: Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 5.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            val isPacerActive = LocalPacerAnchorRegistry.current != null
            GuidedChunkFlowLayout(
                modifier = Modifier.fillMaxWidth(),
                horizontalGap = config.chunkGapDp.dp,
                verticalGap = when {
                    config.pointerFocusEnabled -> 18.dp
                    isPacerActive -> 14.dp
                    else -> 10.dp
                },
            ) {
                ayahBlocks.forEach { block ->
                    val isPlayingThisAyah = playingVerse != null &&
                            playingVerse.chapterNo == block.ayah.surahNo &&
                            playingVerse.verseNo == block.ayah.ayahNo
                    val isTransient = transientHighlightVerse != null &&
                            transientHighlightVerse.chapterNo == block.ayah.surahNo &&
                            transientHighlightVerse.verseNo == block.ayah.ayahNo &&
                            transientHighlightAlpha > 0.01f
                    val ayahHighlight = isPlayingThisAyah || isTransient

                    block.ayah.chunks.forEachIndexed { chunkIdx, chunk ->
                        val isThisActive = activeChunkId == chunk.id
                        val isDimmedByPointer = dimInactiveChunks && !isThisActive
                        val chunkTranslit = block.chunkTransliterations.getOrNull(chunkIdx)
                            ?.takeIf { it.isNotBlank() }
                        val inlineChunkTranslit = if (config.transliterationMode == GuidedTransliterationMode.PER_CHUNK) {
                            chunkTranslit
                        } else null
                        val chunkTransl = block.chunkTranslations.getOrNull(chunkIdx)
                            ?.takeIf { it.isNotBlank() }
                        val inlineChunkTransl = if (config.translationMode == GuidedTranslationMode.PER_CHUNK) {
                            chunkTransl
                        } else null

                        GuidedChunkCell(
                            chunk = chunk,
                            chunkTransliteration = inlineChunkTranslit,
                            chunkTranslation = inlineChunkTransl,
                            config = config,
                            arabicTextStyle = arabicTextStyle,
                            isDark = isDark,
                            isActive = isThisActive,
                            isDimmed = isDimmedByPointer,
                            isVerseHighlighted = ayahHighlight,
                            onBoundsChanged = { rect -> onChunkBoundsChanged(chunk.id, rect) },
                            onTap = { onChunkTap(chunk, chunkTranslit, chunkTransl) },
                            onLongPress = { onChunkLongPress(chunk, chunkTranslit, chunkTransl) },
                            onAyahBadgeClick = {
                                onAyahBadgeClick(block.ayah.surahNo, block.ayah.ayahNo)
                            },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun GuidedChunkCell(
    chunk: GuidedChunk,
    chunkTransliteration: String?,
    chunkTranslation: String?,
    config: GuidedReadingConfig,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
    isActive: Boolean,
    isDimmed: Boolean,
    isVerseHighlighted: Boolean = false,
    onBoundsChanged: (Rect) -> Unit,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onAyahBadgeClick: () -> Unit,
) {
    val showBox = config.chunkBoxesEnabled
    val chunkAlpha = if (isDimmed) 0.58f else 1f
    // Borderless white pills on warm paper in light theme; neutral warm highlight on focus so teal Qalqalah & blue Ghunnah stay crisp!
    val pillBg = when {
        isActive -> if (isDark) colorScheme.surfaceContainerHighest else Color(0xFFFFF7E2)
        isVerseHighlighted -> if (isDark) colorScheme.surfaceContainerHigh.alpha(0.72f) else Color(0xFFEDF6F2)
        showBox -> if (isDark) colorScheme.surfaceContainerHigh.alpha(0.28f) else Color.White
        else -> Color.Transparent
    }
    val pillBorder = when {
        isActive -> BorderStroke(1.2.dp, colorScheme.primary.alpha(0.6f))
        else -> null
    }

    val isPacerActive = LocalPacerAnchorRegistry.current != null
    val pillTopPadding by animateDpAsState(if (isPacerActive) 22.dp else 4.dp)
    val descentTier = remember(chunk.id, chunk.words) { computeChunkDescentTier(chunk) }
    val arabicFontSp = arabicTextStyle.fontSize.value
    val pillBottomPadding = when (descentTier) {
        ChunkDescentTier.SHALLOW -> 2.dp
        ChunkDescentTier.NORMAL -> (2f + arabicFontSp * 0.14f).dp
        ChunkDescentTier.DEEP -> (2f + arabicFontSp * 0.32f).dp
    }

    Layout(
        modifier = Modifier
            .layoutId(descentTier)
            .alpha(chunkAlpha),
        content = {
            // Child 0: Atomic Phonetic Chunk pill — receives row-uniform minHeight from GuidedChunkFlowLayout
            // so every pill on the same visual line shares an identical bottom edge!
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .onGloballyPositioned { coords ->
                        // Use unclipped root bounds (`positionInRoot` + `size`) instead of `boundsInRoot()`
                        // because `boundsInRoot()` clips to the LazyColumn viewport and returns Rect.Zero
                        // for offscreen chunks inside a multi-verse FlowGroup (breaking jump-to-verse & pacer).
                        val pos = coords.positionInRoot()
                        onBoundsChanged(
                            Rect(
                                left = pos.x,
                                top = pos.y,
                                right = pos.x + coords.size.width.toFloat(),
                                bottom = pos.y + coords.size.height.toFloat(),
                            )
                        )
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(pillBg)
                    .then(
                        if (pillBorder != null) Modifier.border(pillBorder, RoundedCornerShape(12.dp))
                        else Modifier
                    )
                    .combinedClickable(
                        onClick = onTap,
                        onLongClick = onLongPress,
                    )
                    .padding(
                        start = if (showBox || isActive) 14.dp else 6.dp,
                        end = if (showBox || isActive) 14.dp else 6.dp,
                        top = pillTopPadding,
                        bottom = pillBottomPadding,
                    ),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
                    verticalArrangement = Arrangement.spacedBy(if (isPacerActive) 22.dp else 4.dp),
                ) {
                    chunk.words.forEachIndexed { wordIdx, word ->
                        GuidedWordCell(
                            word = word,
                            config = config,
                            arabicTextStyle = arabicTextStyle,
                            isDark = isDark,
                            wordKey = GuidedBeatPacer.wordKey(chunk.id, wordIdx),
                            isInFocusedChunk = isActive,
                            modifier = Modifier.alignByBaseline(),
                        )
                    }
                }

                if (config.transliterationMode == GuidedTransliterationMode.PER_CHUNK) {
                    Box(
                        modifier = Modifier.height(18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (chunkTransliteration != null) {
                            val colors = colorScheme
                            val formattedChunkTranslit = remember(chunkTransliteration, colors) {
                                buildTranslationAnnotatedString(
                                    text = chunkTransliteration,
                                    slug = TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION,
                                    colorScheme = colors,
                                    actions = null,
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = formattedChunkTranslit,
                                    style = typography.labelSmall,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = if (isActive) colorScheme.primary else colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                if (config.translationMode == GuidedTranslationMode.PER_CHUNK) {
                    Box(
                        modifier = Modifier.height(17.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (chunkTranslation != null) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = chunkTranslation,
                                    style = typography.labelSmall,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = colorScheme.onSurface.alpha(0.72f),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 220.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Trailing badges (children 1..N): vertically centered beside the pill without stretching
            val isVerseEndFlowCue = chunk.endsVerse && chunk.trailingWaqafDisplay == WaqafDisplayStyle.NO_STOP_FLOW
            if (chunk.trailingWaqafDisplay != WaqafDisplayStyle.NONE && !isVerseEndFlowCue) {
                WaqafDividerCue(
                    displayStyle = chunk.trailingWaqafDisplay,
                    nativeWaqaf = chunk.trailingWaqafNative,
                    muanaqahIndex = chunk.trailingMuanaqahIndex,
                    arabicTextStyle = arabicTextStyle,
                    isDark = isDark,
                    onClick = onTap,
                )
            }

            if (chunk.hasSajdah && config.waqafLevel != WaqafLevel.STANDARD) {
                SajdahProstrationBadge(
                    isDark = isDark,
                    onClick = onTap,
                )
            }

            if (chunk.endsVerse) {
                AyahEndBadge(
                    surahNo = chunk.surahNo,
                    ayahNo = chunk.ayahNo,
                    arabicTextStyle = arabicTextStyle,
                    useLatinDigits = config.useLatinVerseNumbers,
                    onClick = onAyahBadgeClick,
                )
            }

            if (isVerseEndFlowCue) {
                WaqafDividerCue(
                    displayStyle = chunk.trailingWaqafDisplay,
                    nativeWaqaf = chunk.trailingWaqafNative,
                    muanaqahIndex = chunk.trailingMuanaqahIndex,
                    arabicTextStyle = arabicTextStyle,
                    isDark = isDark,
                    onClick = onTap,
                )
            }
        },
    ) { measurables, constraints ->
        val trailingPlaceables = ArrayList<Placeable>(measurables.size - 1)
        var trailingWidth = 0
        for (idx in 1 until measurables.size) {
            val p = measurables[idx].measure(constraints.copy(minWidth = 0, minHeight = 0))
            trailingPlaceables.add(p)
            trailingWidth += p.width
        }
        val pillMaxWidth = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - trailingWidth).coerceAtLeast(0)
        } else {
            constraints.maxWidth
        }
        val pillPlaceable = measurables[0].measure(
            constraints.copy(
                minWidth = 0,
                maxWidth = pillMaxWidth,
                minHeight = constraints.minHeight,
            )
        )
        val totalWidth = pillPlaceable.width + trailingWidth
        val totalHeight = maxOf(
            pillPlaceable.height,
            trailingPlaceables.maxOfOrNull { it.height } ?: 0,
        )
        layout(totalWidth, totalHeight) {
            if (layoutDirection == LayoutDirection.Rtl) {
                var x = totalWidth - pillPlaceable.width
                pillPlaceable.place(x, (totalHeight - pillPlaceable.height) / 2)
                for (p in trailingPlaceables) {
                    x -= p.width
                    p.place(x, (totalHeight - p.height) / 2)
                }
            } else {
                var x = 0
                pillPlaceable.place(x, (totalHeight - pillPlaceable.height) / 2)
                x += pillPlaceable.width
                for (p in trailingPlaceables) {
                    p.place(x, (totalHeight - p.height) / 2)
                    x += p.width
                }
            }
        }
    }
}

private enum class ChunkDescentTier { SHALLOW, NORMAL, DEEP }

/**
 * Classifies how far below the Arabic baseline a chunk's ink descends (tuned empirically against
 * LPMQ Isep Misbah glyph bounds) so each visual line reserves only the bottom padding it needs,
 * while keeping every chunk pill on the same line 100% uniform in height.
 */
private fun computeChunkDescentTier(chunk: GuidedChunk): ChunkDescentTier {
    var tier = ChunkDescentTier.SHALLOW
    for (word in chunk.words) {
        if (word.hasMidVerseNunWiqayah) {
            return ChunkDescentTier.DEEP
        }
        val text = word.displayText
        var lastBaseIdx = -1
        for (i in text.indices) {
            val c = text[i]
            if (!isArabicDiacriticForCueAnchor(c) && c.code in 0x0621..0x064A) {
                lastBaseIdx = i
            }
        }
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (isArabicDiacriticForCueAnchor(ch) || ch.code !in 0x0621..0x064A) {
                i++
                continue
            }
            val isWordFinal = (i == lastBaseIdx)
            var j = i + 1
            var hasLowMark = false
            var hasDeepMark = false
            while (j < text.length && isArabicDiacriticForCueAnchor(text[j])) {
                when (text[j].code) {
                    0x0650, 0x0655 -> hasLowMark = true // kasra, hamza below
                    0x064D, 0x0656, 0x06EA, 0x06E3 -> { // kasratan, subscript alif, imalah, low sin
                        hasLowMark = true
                        hasDeepMark = true
                    }
                }
                j++
            }
            val cp = ch.code
            val isDeepFinalLetter = cp == 0x062C || cp == 0x062D || cp == 0x062E ||
                    cp == 0x0639 || cp == 0x063A || cp == 0x064A || cp == 0x0649 ||
                    cp == 0x0645 || cp == 0x0642 || cp == 0x0635 || cp == 0x0636
            val isDescenderOrBelowDot = isDeepFinalLetter ||
                    cp == 0x0628 || cp == 0x0631 || cp == 0x0632 || cp == 0x0648 ||
                    cp == 0x0646 || cp == 0x0644 || cp == 0x0633 || cp == 0x0634

            if ((isWordFinal && isDeepFinalLetter) || (isDescenderOrBelowDot && hasLowMark) || hasDeepMark) {
                return ChunkDescentTier.DEEP
            }
            if (cp == 0x0631 || cp == 0x0632 || cp == 0x0648 || (isWordFinal && isDescenderOrBelowDot) || hasLowMark) {
                tier = ChunkDescentTier.NORMAL
            }
            i = j
        }
    }
    return tier
}

/**
 * RTL-aware flow layout for [GuidedChunkCell]s that enforces uniform pill height & bottom padding
 * within each visual line while allowing shallower lines (without deep descenders) to stay compact.
 */
@Composable
private fun GuidedChunkFlowLayout(
    horizontalGap: Dp,
    verticalGap: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier,
        content = content,
    ) { measurables, constraints ->
        if (measurables.isEmpty()) {
            return@Layout layout(constraints.minWidth, constraints.minHeight) {}
        }
        val maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
        val hGap = horizontalGap.roundToPx()
        val vGap = verticalGap.roundToPx()

        val tiers = Array(measurables.size) { idx ->
            measurables[idx].layoutId as? ChunkDescentTier ?: ChunkDescentTier.NORMAL
        }
        val intrinsicWidths = IntArray(measurables.size) { idx ->
            measurables[idx].maxIntrinsicWidth(Constraints.Infinity).coerceAtMost(maxWidth)
        }

        // Pack chunks into visual lines first so each line can share its exact required descent tier.
        val rows = ArrayList<MutableList<Int>>()
        var currentRow = ArrayList<Int>()
        var currentRowWidth = 0
        for (i in measurables.indices) {
            val w = intrinsicWidths[i]
            val needed = if (currentRow.isEmpty()) w else currentRowWidth + hGap + w
            if (currentRow.isNotEmpty() && needed > maxWidth) {
                rows.add(currentRow)
                currentRow = ArrayList()
                currentRowWidth = 0
            }
            currentRow.add(i)
            currentRowWidth = if (currentRow.size == 1) w else currentRowWidth + hGap + w
        }
        if (currentRow.isNotEmpty()) {
            rows.add(currentRow)
        }

        val placeables = arrayOfNulls<Placeable>(measurables.size)
        val rowHeights = IntArray(rows.size)
        var totalHeight = 0

        for ((rowIdx, row) in rows.withIndex()) {
            val rowTier = row.maxOf { tiers[it] }
            val leadIdx = row.first { tiers[it] == rowTier }
            val leadPlaceable = measurables[leadIdx].measure(
                Constraints(minWidth = 0, maxWidth = maxWidth, minHeight = 0, maxHeight = Constraints.Infinity)
            )
            placeables[leadIdx] = leadPlaceable
            val targetMinHeight = if (row.size > 1) leadPlaceable.height else 0

            var rowMaxH = leadPlaceable.height
            for (idx in row) {
                if (idx == leadIdx) continue
                val p = measurables[idx].measure(
                    Constraints(
                        minWidth = 0,
                        maxWidth = maxWidth,
                        minHeight = targetMinHeight,
                        maxHeight = Constraints.Infinity,
                    )
                )
                placeables[idx] = p
                if (p.height > rowMaxH) rowMaxH = p.height
            }
            rowHeights[rowIdx] = rowMaxH
            totalHeight += rowMaxH
            if (rowIdx > 0) totalHeight += vGap
        }

        val layoutWidth = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            rows.maxOf { row ->
                row.sumOf { placeables[it]!!.width } + hGap * (row.size - 1).coerceAtLeast(0)
            }.coerceAtLeast(constraints.minWidth)
        }

        layout(layoutWidth, totalHeight.coerceAtLeast(constraints.minHeight)) {
            var y = 0
            for ((rowIdx, row) in rows.withIndex()) {
                val rowH = rowHeights[rowIdx]
                if (layoutDirection == LayoutDirection.Rtl) {
                    var x = layoutWidth
                    for (idx in row) {
                        val p = placeables[idx]!!
                        x -= p.width
                        p.place(x, y)
                        x -= hGap
                    }
                } else {
                    var x = 0
                    for (idx in row) {
                        val p = placeables[idx]!!
                        p.place(x, y)
                        x += p.width + hGap
                    }
                }
                y += rowH + vGap
            }
        }
    }
}

@Composable
internal fun GuidedWordCell(
    word: GuidedWord,
    config: GuidedReadingConfig,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    wordKey: String? = null,
    isInFocusedChunk: Boolean = false,
) {
    val baseColor = colorScheme.onBackground
    val ghunnahBlue = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
    val qalqalahColor = if (isDark) Color(0xFF34D399) else Color(0xFF0D9488)
    val madd6WaveColor = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)

    val visibleMaddBadges = remember(
        word.maddBadges,
        config.showMadd456,
        config.showMadd4OnlyWhenNoWave,
        config.showMadd2,
    ) {
        word.maddBadges.filter { badge ->
            when {
                badge.isOptionalTwoBeat || badge.label == "2" -> config.showMadd2
                badge.label == "4" && badge.hasWavyMaddSign && config.showMadd4OnlyWhenNoWave -> false
                else -> config.showMadd456
            }
        }.distinctBy { it.label }
    }

    val appLocale = LocalAppLocale.current
    val isIndonesian = appLocale.language == "id" || appLocale.language == "in"
    val showTaMarbutahCue = config.stopHarakahDimEnabled && word.stopEnding == StopEndingTreatment.TA_MARBUTAH_TO_HA
    val taMarbutahHasUpperMark = showTaMarbutahCue && remember(word.displayText) {
        val taIdx = word.displayText.lastIndexOf('\u0629')
        if (taIdx < 0) false
        else (taIdx + 1 until word.displayText.length).any { i ->
            when (word.displayText[i]) {
                '\u064B', // fathatain ً
                '\u064C', // dammatain ٌ
                '\u064E', // fathah َ
                '\u064F', // dammah ُ
                '\u06E2', // small high meem ۢ
                '\u08F0', // open fathatain
                '\u08F1', // open dammatain
                    -> true
                else -> false
            }
        }
    }
    // Script-aware Iqlab cue: scripts with native Iqlab meem (LPMQ/MSI ۢ U+06E2, Uthmani ۢ/ۭ U+06ED)
    // already render the small mim on the exact letter in Ghunnah blue, so avoid duplicating Arabic م
    // overhead — show only the compact Latin 'm' pill when phonetic labels are on (or nothing when off).
    // Plain scripts without native ۢ/ۭ automatically fall back to م · m (or م).
    val hasNativeIqlabMeem = remember(word.displayText) {
        '\u06E2' in word.displayText || '\u06ED' in word.displayText
    }
    val showIqlabCue = config.ghunnahAccentEnabled &&
            word.hasIqlab &&
            (!hasNativeIqlabMeem || config.showCuePhoneticLabels)
    val iqlabArabicCue = if (hasNativeIqlabMeem) null else "م"
    val isIqlabAtWordEnd = showIqlabCue && remember(word.displayText) {
        val meemIdx = word.displayText.indexOfFirst { it == '\u06E2' || it == '\u06ED' }
        val lastBaIdx = word.displayText.lastIndexOf('\u0628')
        if (meemIdx >= 0) {
            lastBaIdx < meemIdx
        } else {
            val nunIdx = word.displayText.indexOf('\u0646')
            !(nunIdx >= 0 && lastBaIdx > nunIdx)
        }
    }
    val showNunWiqayahCue = config.dimTanwinNunWiqayah && word.hasMidVerseNunWiqayah
    val gharibBadge = if (config.waqafLevel != WaqafLevel.STANDARD) word.localizedGharibBadge(isIndonesian) else null
    val gharibAmber = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val badgeAlign = when {
        isIqlabAtWordEnd && gharibBadge == null && visibleMaddBadges.isEmpty() ->
            OverheadCueAlign.END
        else -> OverheadCueAlign.CENTER
    }

    val doubleMimUnstacked = arabicTextStyle.fontFeatureSettings.let { features ->
        features != null && (features.contains("ss05 0") || features.contains("liga 0"))
    }
    val renderLayers = remember(
        word.displayText,
        word.spans,
        word.partialTanwinDim,
        word.ghostStartVowel,
        baseColor,
        ghunnahBlue,
        qalqalahColor,
        madd6WaveColor,
        config.silentDimAlpha,
        config.stopHarakahDimEnabled,
        config.dimTanwinIdgham,
        config.dimTanwinMadIwad,
        config.dimTanwinNunWiqayah,
        config.boldMadd6WaveEnabled,
        config.ghostVowelsEnabled,
        config.ghunnahAccentEnabled,
        config.qalqalahDotEnabled,
        doubleMimUnstacked,
    ) {
        buildGuidedWordRenderLayers(
            word = word,
            baseColor = baseColor,
            ghunnahColor = ghunnahBlue,
            qalqalahColor = qalqalahColor,
            madd6WaveColor = madd6WaveColor,
            config = config,
            ligaturesDisabled = doubleMimUnstacked,
        )
    }

    val cueAnchorCharIndex: Int? = remember(
        renderLayers.base.text,
        showIqlabCue,
        gharibBadge,
        visibleMaddBadges,
    ) {
        val text = renderLayers.base.text
        if (text.isEmpty()) return@remember null
        val cueCount = (if (showIqlabCue) 1 else 0) +
                (if (gharibBadge != null) 1 else 0) +
                (if (visibleMaddBadges.isNotEmpty()) 1 else 0)
        if (cueCount != 1) return@remember null

        when {
            showIqlabCue -> {
                val meemIdx = text.indexOfFirst { it == '\u06E2' || it == '\u06ED' }
                if (meemIdx > 0) {
                    var base = meemIdx - 1
                    while (base > 0 && isArabicDiacriticForCueAnchor(text[base])) base--
                    // Handle rare MSI placement where ۢ sits after بِ (e.g. 3:112 الْاَنْبِۢيَاۤءَ)
                    if (text[base] == '\u0628' && base > 0) {
                        var prevBase = base - 1
                        while (prevBase > 0 && isArabicDiacriticForCueAnchor(text[prevBase])) prevBase--
                        if (text[prevBase] == '\u0646') base = prevBase
                    }
                    base
                } else {
                    val baIdx = text.indexOf('\u0628')
                    val nunBeforeBa = if (baIdx > 0) text.lastIndexOf('\u0646', baIdx - 1) else -1
                    if (nunBeforeBa >= 0) nunBeforeBa
                    else text.indexOfLast { !isArabicDiacriticForCueAnchor(it) }.takeIf { it >= 0 }
                }
            }

            else -> null
        }
    }

    val arabicFontSp = arabicTextStyle.fontSize.value
    val cueArabicFontSp = (arabicFontSp * 0.44f).coerceIn(11f, 24f)
    val cueLabelFontSp = (arabicFontSp * 0.34f).coerceIn(9.5f, 17f)
    val maddBadgeFontSp = (arabicFontSp * 0.38f).coerceIn(10f, 20f)
    val pacerRegistry = LocalPacerAnchorRegistry.current
    val flightController = LocalReaderWordFlight.current
    val flightKey = remember(word.surahNo, word.ayahNo, word.wordIndexInAyah) {
        WordFlightKey(word.surahNo, word.ayahNo, word.wordIndexInAyah)
    }
    val trackPosition = (pacerRegistry != null && wordKey != null) || flightController != null
    val density = LocalDensity.current
    val fontSizePx = with(density) { arabicTextStyle.fontSize.toPx() }
    val primaryColor = colorScheme.primary
    val resolvedArabicStyle = LocalTextStyle.current.merge(arabicTextStyle).let { style ->
        val withColor = if (style.color == Color.Unspecified) style.copy(color = baseColor) else style
        if (renderLayers.disableStandardLigatures) {
            // Split-color special word ligatures (اللّٰهُمَّ / فَلِلّٰهِ / فَكُلَا): turn off only
            // ss09 (special word ligatures) on LPMQ so shaddah+harakah and other sets stay intact.
            val current = withColor.fontFeatureSettings
            val updated = when {
                current == null -> "liga 0"
                current.contains("ss09 1") -> current.replace("ss09 1", "ss09 0")
                else -> current
            }
            withColor.copy(fontFeatureSettings = updated)
        } else {
            withColor
        }
    }

    if (pacerRegistry != null && wordKey != null) {
        DisposableEffect(pacerRegistry, wordKey) {
            onDispose { pacerRegistry.unregister(wordKey) }
        }
    }
    if (flightController != null) {
        DisposableEffect(flightController, flightKey) {
            onDispose { flightController.unregisterWord(ReaderMode.Guided, flightKey) }
        }
    }
    var latestWordRootPos by remember(wordKey, flightKey, word.displayText) { mutableStateOf<Offset?>(null) }
    var latestTextLayout by remember(wordKey, flightKey, word.displayText) { mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null) }
    var latestTextOffset by remember(wordKey, flightKey, word.displayText) { mutableStateOf(Offset.Zero) }

    fun syncWordAnchors() {
        val pos = latestWordRootPos ?: return
        val layout = latestTextLayout ?: return
        if (pacerRegistry != null && wordKey != null) {
            pacerRegistry.register(
                PacerWordAnchor(
                    wordKey = wordKey,
                    rootTopLeft = pos,
                    textOffset = latestTextOffset,
                    textLayoutResult = layout,
                    ghostInsertPos = renderLayers.ghostInsertPos,
                    fontSizePx = fontSizePx,
                )
            )
        }
        if (flightController != null) {
            val topLeft = pos + latestTextOffset
            flightController.registerWord(
                mode = ReaderMode.Guided,
                entry = WordFlightEntry(
                    key = flightKey,
                    text = word.displayText,
                    annotatedText = renderLayers.base,
                    crispOverlayText = renderLayers.crispOverlay,
                    anchorX = topLeft.x + layout.size.width * 0.5f,
                    baselineY = topLeft.y + layout.firstBaseline,
                    widthPx = layout.size.width.toFloat(),
                    heightPx = layout.size.height.toFloat(),
                    baselineOffsetPx = layout.firstBaseline,
                    fontSizePx = fontSizePx,
                    textStyle = resolvedArabicStyle,
                    isFocused = isInFocusedChunk,
                ),
            )
        }
    }

    LaunchedEffect(
        pacerRegistry,
        flightController,
        wordKey,
        flightKey,
        latestWordRootPos,
        latestTextLayout,
        latestTextOffset,
        renderLayers.ghostInsertPos,
        renderLayers.base,
        renderLayers.crispOverlay,
        resolvedArabicStyle,
        fontSizePx,
        isInFocusedChunk,
    ) {
        syncWordAnchors()
    }

    // Authentic MSI Arabic Word — extra 2dp horizontal breathing room prevents leftward Arabic tail
    // overhang (final ن, ي, س, ق, ل) from crowding or clipping at chunk edges.
    // Custom Layout explicitly exports ONLY the main Arabic word's FirstBaseline so overhead cues
    // (هْ / Madd badges) can NEVER hijack FlowRow's alignByBaseline() via FirstBaseline's min merger.
    Layout(
        modifier = modifier.padding(horizontal = 2.dp),
        content = {
            val hasMadd6Overlay = renderLayers.madd6WaveFull != null &&
                    renderLayers.madd6WaveMask != null &&
                    renderLayers.baseWithoutMadd6Wave != null
            val needsUnifiedCanvas = hasMadd6Overlay || renderLayers.crispOverlay != null

            val wordBoxModifier = Modifier
                .layoutId("word")
                .then(
                    if (flightController != null) {
                        Modifier
                            .drawBehind {
                                if (flightController.isWordLandedHighlight(flightKey)) {
                                    val glowAlpha = flightController.landedHighlightAlpha.value.coerceIn(0f, 1f)
                                    val padX = 4.dp.toPx()
                                    val padY = 2.dp.toPx()
                                    val radius = 8.dp.toPx()
                                    val baselineY = latestTextLayout?.firstBaseline ?: (size.height * 0.72f)
                                    val top = (baselineY - fontSizePx * 0.92f - padY).coerceAtLeast(0f)
                                    val h = fontSizePx * 1.28f + padY * 2f
                                    val fill = if (isDark) primaryColor.alpha(0.28f * glowAlpha) else Color(0xFFFFF3CC).alpha(glowAlpha)
                                    val border = if (isDark) primaryColor.alpha(0.65f * glowAlpha) else Color(0xFFD97706).alpha(0.55f * glowAlpha)
                                    drawRoundRect(
                                        color = fill,
                                        topLeft = Offset(-padX, top),
                                        size = androidx.compose.ui.geometry.Size(size.width + padX * 2f, h),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                                    )
                                    drawRoundRect(
                                        color = border,
                                        topLeft = Offset(-padX, top),
                                        size = androidx.compose.ui.geometry.Size(size.width + padX * 2f, h),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                                        style = Stroke(width = 1.dp.toPx()),
                                    )
                                }
                            }
                            .graphicsLayer {
                                alpha = if (flightController.isTargetWordHidden(ReaderMode.Guided, flightKey)) 0f else 1f
                            }
                    } else {
                        Modifier
                    }
                )
            if (needsUnifiedCanvas) {
                GuidedWordOverlayCanvas(
                    baseText = renderLayers.baseWithoutMadd6Wave ?: renderLayers.base,
                    crispOverlay = renderLayers.crispOverlay,
                    waveFullText = renderLayers.madd6WaveFull,
                    waveMaskText = renderLayers.madd6WaveMask,
                    arabicTextStyle = resolvedArabicStyle,
                    modifier = wordBoxModifier,
                    onAnchorPositioned = if (trackPosition) { pos ->
                        latestWordRootPos = pos
                        syncWordAnchors()
                    } else null,
                    onAnchorLayout = if (trackPosition || cueAnchorCharIndex != null || showNunWiqayahCue || (showTaMarbutahCue && !taMarbutahHasUpperMark)) {
                        { layout, offset ->
                            latestTextLayout = layout
                            latestTextOffset = offset
                            if (trackPosition) {
                                syncWordAnchors()
                            }
                        }
                    } else null,
                )
            } else {
                Text(
                    text = renderLayers.base,
                    style = resolvedArabicStyle,
                    softWrap = false,
                    maxLines = 1,
                    onTextLayout = { layout ->
                        latestTextLayout = layout
                        latestTextOffset = Offset.Zero
                        if (trackPosition) {
                            syncWordAnchors()
                        }
                    },
                    modifier = wordBoxModifier.then(
                        if (trackPosition) {
                            Modifier.onGloballyPositioned { coords ->
                                latestWordRootPos = coords.positionInRoot()
                                syncWordAnchors()
                            }
                        } else {
                            Modifier
                        }
                    ),
                )
            }

            if (visibleMaddBadges.isNotEmpty() || showIqlabCue || gharibBadge != null) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.layoutId("overhead"),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showIqlabCue) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                if (iqlabArabicCue != null) {
                                    Text(
                                        text = iqlabArabicCue,
                                        fontFamily = arabicTextStyle.fontFamily,
                                        fontSize = cueArabicFontSp.sp,
                                        lineHeight = (cueArabicFontSp * 1.15f).sp,
                                        color = ghunnahBlue,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                if (config.showCuePhoneticLabels) {
                                    Text(
                                        text = "m",
                                        fontSize = cueLabelFontSp.sp,
                                        lineHeight = (cueLabelFontSp * 1.1f).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ghunnahBlue,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                        if (gharibBadge != null) {
                            Text(
                                text = gharibBadge,
                                fontSize = cueLabelFontSp.sp,
                                lineHeight = (cueLabelFontSp * 1.15f).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = gharibAmber,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        visibleMaddBadges.forEach { badge ->
                            Text(
                                text = badge.label,
                                fontSize = maddBadgeFontSp.sp,
                                lineHeight = (maddBadgeFontSp * 1.15f).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = baseColor.alpha(0.58f),
                            )
                        }
                    }
                }
            }

            // Ta Marbutah stop cue (هْ) placed to the upper-left of the final ة's harakah
            // (beside dammah/dammatain/fathah instead of stacked on top of it) so it never
            // collides with tall stacked marks (ـةٌ) and adds zero vertical height.
            if (showTaMarbutahCue) {
                val neutralCueFg = baseColor.alpha(if (isDark) 0.78f else 0.72f)
                if (config.showCuePhoneticLabels) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.layoutId("ta_marbutah"),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "h",
                                fontSize = cueLabelFontSp.sp,
                                lineHeight = (cueLabelFontSp * 1.1f).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = neutralCueFg.alpha(0.75f),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.alignByBaseline(),
                            )
                            Text(
                                text = "هْ",
                                fontFamily = arabicTextStyle.fontFamily,
                                fontSize = cueArabicFontSp.sp,
                                lineHeight = (cueArabicFontSp * 1.15f).sp,
                                color = neutralCueFg,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.alignByBaseline(),
                            )
                        }
                    }
                } else {
                    Text(
                        text = "هْ",
                        fontFamily = arabicTextStyle.fontFamily,
                        fontSize = cueArabicFontSp.sp,
                        lineHeight = (cueArabicFontSp * 1.15f).sp,
                        color = neutralCueFg,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.layoutId("ta_marbutah"),
                    )
                }
            }

            // Subscript Nun Wiqayah (نِ) at the bottom under opening Alif — matches authentic
            // Kemenag Mushaf Standar Indonesia placement, with no pill box or border.
            if (showNunWiqayahCue) {
                val nunColor = baseColor.alpha(if (isDark) 0.80f else 0.76f)
                val nunArabicSp = (arabicFontSp * 0.46f).coerceIn(11f, 24f)
                if (config.showCuePhoneticLabels) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.layoutId("nun_wiqayah"),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "+ni",
                                fontSize = (cueLabelFontSp * 0.92f).sp,
                                lineHeight = (cueLabelFontSp * 1.1f).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = nunColor.alpha(0.75f),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.alignByBaseline(),
                            )
                            Text(
                                text = "نِ",
                                fontFamily = arabicTextStyle.fontFamily,
                                fontSize = nunArabicSp.sp,
                                lineHeight = (nunArabicSp * 1.45f).sp,
                                color = nunColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.alignByBaseline(),
                            )
                        }
                    }
                } else {
                    Text(
                        text = "نِ",
                        fontFamily = arabicTextStyle.fontFamily,
                        fontSize = nunArabicSp.sp,
                        lineHeight = (nunArabicSp * 1.45f).sp,
                        color = nunColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.layoutId("nun_wiqayah"),
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val wordMeasurable = measurables.first { it.layoutId == "word" }
        val badgeMeasurable = measurables.firstOrNull { it.layoutId == "overhead" }
        val taMeasurable = measurables.firstOrNull { it.layoutId == "ta_marbutah" }
        val nunMeasurable = measurables.firstOrNull { it.layoutId == "nun_wiqayah" }

        val wordPlaceable = wordMeasurable.measure(constraints)
        val badgePlaceable = badgeMeasurable?.measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val taPlaceable = taMeasurable?.measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val nunPlaceable = nunMeasurable?.measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val taGapPx = if (taPlaceable != null && taMarbutahHasUpperMark) {
            (fontSizePx * 0.09f).roundToInt().coerceAtLeast(2.dp.roundToPx())
        } else {
            0
        }
        val taSideWidth = if (taPlaceable != null && taMarbutahHasUpperMark) taPlaceable.width + taGapPx else 0
        val width = maxOf(
            wordPlaceable.width + taSideWidth,
            badgePlaceable?.width ?: 0,
            taPlaceable?.width ?: 0,
            nunPlaceable?.width ?: 0,
        )
        val wordBaseline = wordPlaceable[FirstBaseline]
        // Trim unused excess descent below baseline so shallow lines stay compact; deep descenders
        // draw unclipped into the pill's per-line descent padding supplied by GuidedChunkFlowLayout.
        val height = if (wordBaseline != AlignmentLine.Unspecified) {
            (wordBaseline + fontSizePx * 0.44f).roundToInt().coerceAtMost(wordPlaceable.height)
        } else {
            wordPlaceable.height
        }
        val alignmentLines: Map<AlignmentLine, Int> = if (wordBaseline != AlignmentLine.Unspecified) {
            mapOf(FirstBaseline to wordBaseline)
        } else {
            emptyMap()
        }
        layout(width, height, alignmentLines) {
            val wordX = if (layoutDirection == LayoutDirection.Rtl) {
                width - wordPlaceable.width
            } else {
                0
            }
            wordPlaceable.place(wordX, 0)
            if (taPlaceable != null) {
                val taX = if (taMarbutahHasUpperMark) {
                    if (layoutDirection == LayoutDirection.Rtl) {
                        (wordX - taGapPx - taPlaceable.width).coerceAtLeast(0)
                    } else {
                        wordX + wordPlaceable.width + taGapPx
                    }
                } else {
                    val anchoredTaX = latestTextLayout?.let { tl ->
                        val taIdx = tl.layoutInput.text.lastIndexOf('\u0629')
                        if (taIdx in 0 until tl.layoutInput.text.length) {
                            val box = tl.getBoundingBox(taIdx)
                            if (box.width > 0f) {
                                val targetCenterX = wordX + latestTextOffset.x + (box.left + box.right) / 2f
                                (targetCenterX - taPlaceable.width / 2f)
                                    .roundToInt()
                                    .coerceIn(0, (width - taPlaceable.width).coerceAtLeast(0))
                            } else null
                        } else null
                    }
                    anchoredTaX ?: if (layoutDirection == LayoutDirection.Rtl) {
                        wordX.coerceIn(0, (width - taPlaceable.width).coerceAtLeast(0))
                    } else {
                        (wordX + wordPlaceable.width - taPlaceable.width)
                            .coerceIn(0, (width - taPlaceable.width).coerceAtLeast(0))
                    }
                }
                val taBaseline = taPlaceable[FirstBaseline]
                val taY = if (wordBaseline != AlignmentLine.Unspecified && taBaseline != AlignmentLine.Unspecified) {
                    // When ة carries an upper harakah (ٌ/ُ/ً/َ), sit beside it to the upper-left;
                    // when space above ة is open (ٍ/ِ/bare), center cleanly right above ة's two dots.
                    val baselineLiftEm = if (taMarbutahHasUpperMark) 0.68f else 0.72f
                    val targetTaBaselineY = (wordBaseline - fontSizePx * baselineLiftEm)
                        .coerceAtLeast(fontSizePx * 0.34f)
                    (targetTaBaselineY - taBaseline).roundToInt()
                } else {
                    0
                }
                taPlaceable.place(taX, taY)
            }
            if (badgePlaceable != null) {
                val anchoredX = cueAnchorCharIndex?.let { idx ->
                    val tl = latestTextLayout
                    if (tl != null && idx in 0 until tl.layoutInput.text.length) {
                        val box = tl.getBoundingBox(idx)
                        if (box.width > 0f) {
                            val targetCenterX = wordX + latestTextOffset.x + (box.left + box.right) / 2f
                            (targetCenterX - badgePlaceable.width / 2f)
                                .roundToInt()
                                .coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                        } else null
                    } else null
                }
                val badgeX = anchoredX ?: when (badgeAlign) {
                    OverheadCueAlign.END -> if (layoutDirection == LayoutDirection.Rtl) {
                        wordX.coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                    } else {
                        (wordX + wordPlaceable.width - badgePlaceable.width)
                            .coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                    }

                    OverheadCueAlign.START -> if (layoutDirection == LayoutDirection.Rtl) {
                        (wordX + wordPlaceable.width - badgePlaceable.width)
                            .coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                    } else {
                        wordX.coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                    }

                    OverheadCueAlign.CENTER -> (wordX + (wordPlaceable.width - badgePlaceable.width) / 2)
                        .coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                }
                badgePlaceable.place(badgeX, 0)
            }
            if (nunPlaceable != null) {
                val anchoredNunX = latestTextLayout?.let { tl ->
                    if (tl.layoutInput.text.isNotEmpty()) {
                        val box = tl.getBoundingBox(0)
                        if (box.width > 0f) {
                            val targetCenterX = wordX + latestTextOffset.x + (box.left + box.right) / 2f
                            (targetCenterX - nunPlaceable.width / 2f)
                                .roundToInt()
                                .coerceIn(0, (width - nunPlaceable.width).coerceAtLeast(0))
                        } else null
                    } else null
                }
                val nunX = anchoredNunX ?: if (layoutDirection == LayoutDirection.Rtl) {
                    width - nunPlaceable.width
                } else {
                    0
                }
                val nunBaseline = nunPlaceable[FirstBaseline]
                val nunY = if (wordBaseline != AlignmentLine.Unspecified) {
                    val targetSubBaselineY = wordBaseline + fontSizePx * 0.42f
                    if (nunBaseline != AlignmentLine.Unspecified) {
                        (targetSubBaselineY - nunBaseline).roundToInt()
                    } else {
                        (wordBaseline + fontSizePx * 0.08f).roundToInt()
                    }
                } else {
                    (height - nunPlaceable.height).coerceAtLeast(0)
                }
                nunPlaceable.place(nunX, nunY)
            }
        }
    }
}

private enum class OverheadCueAlign { START, CENTER, END }

private fun isArabicDiacriticForCueAnchor(ch: Char): Boolean {
    val cp = ch.code
    return (cp in 0x064B..0x065F) || cp == 0x0670 || (cp in 0x06D6..0x06ED) || (cp in 0x08D4..0x08FF)
}

/**
 * Unified HarfBuzz-aligned word renderer for words with a crisp overlay (stop-harakah dimming,
 * silent tanwin dimming) and/or a Mad Lazim (6-beat `ۤ`) violet wave.
 * Measuring all layers with ONE [TextMeasurer], ONE [TextStyle], shared [FirstBaseline], and
 * shared RTL right-edge guarantees 0px drift across Skia and Android.
 */
@Composable
private fun GuidedWordOverlayCanvas(
    baseText: AnnotatedString,
    crispOverlay: AnnotatedString?,
    waveFullText: AnnotatedString?,
    waveMaskText: AnnotatedString?,
    arabicTextStyle: TextStyle,
    modifier: Modifier = Modifier,
    onAnchorPositioned: ((Offset) -> Unit)? = null,
    onAnchorLayout: ((androidx.compose.ui.text.TextLayoutResult, Offset) -> Unit)? = null,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val maskFringePx = with(density) { 1.0.dp.toPx() }

    val baseLayout = remember(baseText, arabicTextStyle, layoutDirection) {
        textMeasurer.measure(
            text = baseText,
            style = arabicTextStyle,
            softWrap = false,
            maxLines = 1,
            layoutDirection = layoutDirection,
        )
    }
    val crispLayout = remember(crispOverlay, arabicTextStyle, layoutDirection) {
        crispOverlay?.let {
            textMeasurer.measure(
                text = it,
                style = arabicTextStyle,
                softWrap = false,
                maxLines = 1,
                layoutDirection = layoutDirection,
            )
        }
    }
    val waveFullLayout = remember(waveFullText, arabicTextStyle, layoutDirection) {
        waveFullText?.let {
            textMeasurer.measure(
                text = it,
                style = arabicTextStyle,
                softWrap = false,
                maxLines = 1,
                layoutDirection = layoutDirection,
            )
        }
    }
    val waveMaskLayout = remember(waveMaskText, arabicTextStyle, layoutDirection) {
        waveMaskText?.let {
            textMeasurer.measure(
                text = it,
                style = arabicTextStyle,
                softWrap = false,
                maxLines = 1,
                layoutDirection = layoutDirection,
            )
        }
    }

    val widthPx = maxOf(
        baseLayout.size.width,
        crispLayout?.size?.width ?: 0,
        waveFullLayout?.size?.width ?: 0,
    )
    val targetBaseline = maxOf(
        baseLayout.firstBaseline,
        waveFullLayout?.firstBaseline ?: 0f,
        crispLayout?.firstBaseline ?: 0f,
    )
    val maxBelowBaseline = maxOf(
        baseLayout.size.height - baseLayout.firstBaseline,
        waveFullLayout?.let { it.size.height - it.firstBaseline } ?: 0f,
        crispLayout?.let { it.size.height - it.firstBaseline } ?: 0f,
    )
    val heightPx = ceil(targetBaseline + maxBelowBaseline).toInt()
    val canvasWidthDp = with(density) { widthPx.toDp() }
    val canvasHeightDp = with(density) { heightPx.toDp() }
    val baselinePx = targetBaseline.roundToInt()

    fun offsetFor(layout: androidx.compose.ui.text.TextLayoutResult): Offset {
        val x = if (layoutDirection == LayoutDirection.Rtl) {
            (widthPx - layout.size.width).toFloat()
        } else {
            0f
        }
        return Offset(x, targetBaseline - layout.firstBaseline)
    }

    val anchorLayoutResult = waveFullLayout ?: baseLayout
    if (onAnchorLayout != null) {
        val anchorOffset = offsetFor(anchorLayoutResult)
        LaunchedEffect(anchorLayoutResult, anchorOffset, onAnchorLayout) {
            onAnchorLayout(anchorLayoutResult, anchorOffset)
        }
    }

    Box(
        modifier = modifier
            .size(width = canvasWidthDp, height = canvasHeightDp)
            .then(
                if (onAnchorPositioned != null) {
                    Modifier.onGloballyPositioned { coords ->
                        onAnchorPositioned(coords.positionInRoot())
                    }
                } else {
                    Modifier
                }
            )
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(
                    placeable.width,
                    placeable.height,
                    alignmentLines = mapOf(FirstBaseline to baselinePx),
                ) {
                    placeable.place(0, 0)
                }
            },
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawText(textLayoutResult = baseLayout, topLeft = offsetFor(baseLayout))
            if (crispLayout != null) {
                drawText(textLayoutResult = crispLayout, topLeft = offsetFor(crispLayout))
            }
        }
        if (waveFullLayout != null && waveMaskLayout != null) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
            ) {
                val waveMaskOffset = offsetFor(waveMaskLayout)
                drawText(textLayoutResult = waveFullLayout, topLeft = offsetFor(waveFullLayout))
                drawText(
                    textLayoutResult = waveMaskLayout,
                    topLeft = waveMaskOffset,
                    blendMode = BlendMode.DstOut,
                )
                drawText(
                    textLayoutResult = waveMaskLayout,
                    topLeft = waveMaskOffset,
                    drawStyle = Stroke(
                        width = maskFringePx,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                    blendMode = BlendMode.DstOut,
                )
            }
        }
    }
}

@Composable
private fun GuidedSurahSeparator(surahNo: Int) {
    val surahName by produceState<String?>(null, surahNo) {
        value = withContext(Dispatchers.IO) {
            DatabaseProvider.getQuranRepository()
                .getSurahWithLocalizations(surahNo)
                ?.getCurrentName()
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = colorScheme.outlineVariant.alpha(0.5f),
        )
        Surface(
            shape = CircleShape,
            color = colorScheme.surfaceContainerHigh,
        ) {
            Text(
                text = surahName?.let { "$surahNo · $it" } ?: surahNo.toString(),
                style = typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = colorScheme.outlineVariant.alpha(0.5f),
        )
    }
}

private data class GuidedWordRenderLayers(
    val base: AnnotatedString,
    val crispOverlay: AnnotatedString?,
    val baseWithoutMadd6Wave: AnnotatedString? = null,
    val madd6WaveFull: AnnotatedString? = null,
    val madd6WaveMask: AnnotatedString? = null,
    val ghostInsertPos: Int = -1,
    val disableStandardLigatures: Boolean = false,
)

/**
 * LPMQ-specific safeguard: LPMQ Isep Misbah packs a handful of multi-letter words into single
 * OpenType `liga` glyphs (`مم` -> `uniFCD1`, `لله` -> `uniFDF2`, `اللهم` -> `allahumma`,
 * `فلله` -> `falillahi`, `كلا` -> `_1124`). When Guided Mode places a color boundary strictly
 * inside one of those ligatures (e.g., black `مِ` + Ghunnah-blue `مَّ` in `وَمِمَّا`), Skia
 * vertically clip-splits the single glyph and chops off floating diacritics like the shaddah.
 * Disabling `'liga' 0` ONLY on those split words preserves authentic cursive joining while
 * separating each letter into its own HarfBuzz cluster.
 */
private fun hasColorSplitInsideLpmqLigature(
    text: String,
    colorBoundaries: Set<Int>,
): Boolean {
    if (colorBoundaries.isEmpty() || text.length < 2) return false
    val baseChars = ArrayList<Char>(text.length)
    val baseIndices = ArrayList<Int>(text.length)
    for (i in text.indices) {
        if (!isArabicCombiningMark(text[i])) {
            baseChars.add(text[i])
            baseIndices.add(i)
        }
    }
    if (baseChars.size < 2) return false

    fun hasBoundaryStrictlyBetween(firstBasePos: Int, lastBasePos: Int): Boolean {
        val startCharIdx = baseIndices[firstBasePos]
        val endCharIdx = baseIndices[lastBasePos]
        return colorBoundaries.any { it in (startCharIdx + 1)..endCharIdx }
    }

    for (i in baseChars.indices) {
        // 1. Consecutive Mim + Mim (`مم` -> uniFCD1: وَمِمَّا, مِمَّنْ, اُمَمًا, etc.)
        if (i + 1 < baseChars.size &&
            baseChars[i] == '\u0645' && baseChars[i + 1] == '\u0645' &&
            hasBoundaryStrictlyBetween(i, i + 1)
        ) {
            return true
        }
        // 2. Lafzul Jalalah (`لله` -> uniFDF2; with optional leading `ف` -> falillahi,
        //    or `اللهم` -> allahumma)
        if (i + 2 < baseChars.size &&
            baseChars[i] == '\u0644' && baseChars[i + 1] == '\u0644' && baseChars[i + 2] == '\u0647'
        ) {
            val startPos = when {
                i > 0 && baseChars[i - 1] == '\u0641' -> i - 1 // فَلِلّٰهِ
                i > 0 && (baseChars[i - 1] == '\u0627' || baseChars[i - 1] == '\u0671') &&
                    i + 3 < baseChars.size && baseChars[i + 3] == '\u0645' -> i - 1 // اللّٰهُمَّ
                else -> i
            }
            val endPos = if (i + 3 < baseChars.size && baseChars[i + 3] == '\u0645') i + 3 else i + 2
            if (hasBoundaryStrictlyBetween(startPos, endPos)) return true
        }
        // 3. Kaf + Lam + Alif (`كلا` -> _1124: فَكُلَا, كُلَا, وَكُلَا)
        if (i + 2 < baseChars.size &&
            baseChars[i] == '\u0643' && baseChars[i + 1] == '\u0644' && baseChars[i + 2] == '\u0627' &&
            hasBoundaryStrictlyBetween(i, i + 2)
        ) {
            return true
        }
    }
    return false
}

private const val SMALL_HIGH_MADDA_CHAR = '\u06E4'

private fun isArabicCombiningMark(ch: Char): Boolean {
    val cp = ch.code
    return (cp in 0x064B..0x065F) ||
            cp == 0x0670 ||
            (cp in 0x06D6..0x06ED && cp != 0x06DE && cp != 0x06E9) ||
            (cp in 0x08D4..0x08FF)
}

private fun isTanwinDimEnabled(
    dim: PartialTanwinDim,
    config: GuidedReadingConfig,
): Boolean = when (dim.reason) {
    TanwinDimReason.IDGHAM -> config.dimTanwinIdgham
    TanwinDimReason.MAD_IWAD -> config.dimTanwinMadIwad
    TanwinDimReason.NUN_WIQAYAH -> config.dimTanwinNunWiqayah
}

private fun buildGuidedWordRenderLayers(
    word: GuidedWord,
    baseColor: Color,
    ghunnahColor: Color,
    qalqalahColor: Color,
    madd6WaveColor: Color,
    config: GuidedReadingConfig,
    ligaturesDisabled: Boolean = false,
): GuidedWordRenderLayers {
    val rawText = word.displayText
    val ghostVowelChar = if (config.ghostVowelsEnabled) {
        when (word.ghostStartVowel) {
            "a" -> '\u064E' // Fathah
            "i" -> '\u0650' // Kasrah
            "u" -> '\u064F' // Dammah
            else -> null
        }
    } else null

    // Insert the opening harakah natively on bare Hamzatul Wasl (no extra offscreen layer needed;
    // keeps HarfBuzz shaping & silent-letter dimming 100% consistent across all Android versions/DPIs).
    val ghostInsertPos = if (ghostVowelChar != null) {
        val alifIdx = rawText.indexOfFirst { it == '\u0627' || it == '\u0671' }
        if (alifIdx in rawText.indices) alifIdx + 1 else -1
    } else -1

    val text = if (ghostInsertPos >= 0 && ghostVowelChar != null) {
        buildString(rawText.length + 1) {
            append(rawText, 0, ghostInsertPos)
            append(ghostVowelChar)
            append(rawText, ghostInsertPos, rawText.length)
        }
    } else {
        rawText
    }
    fun mapIdx(origIdx: Int): Int =
        if (ghostInsertPos >= 0 && origIdx >= ghostInsertPos) origIdx + 1 else origIdx

    val mappedSpans = if (ghostInsertPos >= 0) {
        word.spans.map { span ->
            span.copy(
                startIndex = mapIdx(span.startIndex),
                endIndexExclusive = mapIdx(span.endIndexExclusive),
            )
        }
    } else {
        word.spans
    }

    val mappedTanwinDim = word.partialTanwinDim?.let { dim ->
        if (ghostInsertPos >= 0) {
            dim.copy(
                clusterBaseIndex = mapIdx(dim.clusterBaseIndex),
                clusterEndExclusive = mapIdx(dim.clusterEndExclusive),
                tanwinCharIndex = mapIdx(dim.tanwinCharIndex),
            )
        } else {
            dim
        }
    }

    if (mappedSpans.isEmpty() && mappedTanwinDim == null) {
        return GuidedWordRenderLayers(AnnotatedString(text), null, ghostInsertPos = ghostInsertPos)
    }

    val dimColor = baseColor.copy(alpha = config.silentDimAlpha)
    val stopSpans = if (config.stopHarakahDimEnabled && config.silentDimAlpha < 0.99f) {
        mappedSpans.filter { it.role == CharVisualRole.STOP_HARAKAH }
    } else {
        emptyList()
    }

    // Find intact grapheme cluster that owns STOP_HARAKAH marks (never split a mark from its base letter!)
    var stopClusterBaseStart = -1
    if (stopSpans.isNotEmpty()) {
        val firstStop = stopSpans.minOf { it.startIndex }.coerceIn(0, text.length)
        if (firstStop > 0) {
            var baseIdx = firstStop - 1
            while (baseIdx > 0 && isArabicCombiningMark(text[baseIdx])) {
                baseIdx--
            }
            if (!isArabicCombiningMark(text[baseIdx])) {
                stopClusterBaseStart = baseIdx
            }
        }
    }

    val activeTanwinDim = mappedTanwinDim?.takeIf {
        config.silentDimAlpha < 0.99f && isTanwinDimEnabled(it, config)
    }

    // LPMQ two-layer stacked Mim-Mim (`uniFCD1`) Ghunnah safeguard:
    // When black `مِ` precedes Ghunnah-blue `مَّ` (e.g. وَمِمَّا, مِمَّنْ), Skia's single-pass
    // mid-cluster clip chops off the right prong of the blue shaddah. Instead, paint the ENTIRE
    // `مِمَّ` ligature as one unbroken blue span on Layer 1 (keeping shaddah 100% unclipped) and
    // repaint only the leading `مِ` in crisp black on Layer 2 (with `مَّ` transparent).
    // Skipped when ligatures are globally disabled because `مـم` is already laid side-by-side.
    val splitMimGhunnahLigatures: List<Pair<Int, Int>> = if (config.ghunnahAccentEnabled && !ligaturesDisabled) {
        val pairs = ArrayList<Pair<Int, Int>>()
        var prevBaseChar = '\u0000'
        var prevBaseIdx = -1
        for (i in text.indices) {
            val ch = text[i]
            if (isArabicCombiningMark(ch)) continue
            if (prevBaseChar == '\u0645' && ch == '\u0645') {
                val secondIsGhunnah = mappedSpans.any {
                    it.role == CharVisualRole.GHUNNAH_ACCENT && it.startIndex == i
                }
                val firstHasSpecialColor = mappedSpans.any { span ->
                    when (span.role) {
                        CharVisualRole.GHUNNAH_ACCENT -> config.ghunnahAccentEnabled && prevBaseIdx in span.startIndex until span.endIndexExclusive
                        CharVisualRole.QALQALAH -> config.qalqalahDotEnabled && prevBaseIdx in span.startIndex until span.endIndexExclusive
                        CharVisualRole.SILENT_LETTER -> config.silentDimAlpha < 0.99f && prevBaseIdx in span.startIndex until span.endIndexExclusive
                        else -> false
                    }
                } || stopClusterBaseStart == prevBaseIdx ||
                    (activeTanwinDim != null && prevBaseIdx in activeTanwinDim.clusterBaseIndex until activeTanwinDim.clusterEndExclusive)
                val secondHasStopOrTanwin = stopClusterBaseStart == i ||
                    (activeTanwinDim != null && i in activeTanwinDim.clusterBaseIndex until activeTanwinDim.clusterEndExclusive)
                if (secondIsGhunnah && !firstHasSpecialColor && !secondHasStopOrTanwin) {
                    pairs.add(prevBaseIdx to i)
                }
            }
            prevBaseChar = ch
            prevBaseIdx = i
        }
        pairs
    } else {
        emptyList()
    }
    val mimLeadBySecondStart = if (splitMimGhunnahLigatures.isNotEmpty()) {
        splitMimGhunnahLigatures.associate { (first, second) -> second to first }
    } else {
        emptyMap()
    }
    // Extend each Layer-2 black repaint backward across any plain baseColor prefix (e.g. `وَ`
    // before `مِ` in `وَمِمَّا`) so Skia does not clip the rightward-overhanging kasrah `ِ` at
    // the `وَ`/`مِ` boundary. We also make that prefix transparent on Layer 1 so it is drawn once.
    val mimOverlayBlackRanges: List<Pair<Int, Int>> = splitMimGhunnahLigatures.map { (firstMimStart, secondMimStart) ->
        var prefixStart = firstMimStart
        while (prefixStart > 0) {
            val prevIdx = prefixStart - 1
            val prevHasSpecial = mappedSpans.any { span ->
                when (span.role) {
                    CharVisualRole.GHUNNAH_ACCENT -> config.ghunnahAccentEnabled && prevIdx in span.startIndex until span.endIndexExclusive
                    CharVisualRole.QALQALAH -> config.qalqalahDotEnabled && prevIdx in span.startIndex until span.endIndexExclusive
                    CharVisualRole.SILENT_LETTER -> config.silentDimAlpha < 0.99f && prevIdx in span.startIndex until span.endIndexExclusive
                    else -> false
                }
            } || (stopClusterBaseStart in 0..prevIdx) ||
                (activeTanwinDim != null && prevIdx in activeTanwinDim.clusterBaseIndex until activeTanwinDim.clusterEndExclusive)
            if (prevHasSpecial) break
            prefixStart = prevIdx
        }
        prefixStart to secondMimStart
    }

    // Distinct zero-alpha colors so Skia/HarfBuzz keeps IDENTICAL run boundaries across all layers
    val transparentNormal = Color(0x00000000)
    val transparentGhunnah = Color(0x00000001)
    val transparentQalqalah = Color(0x00000002)
    val transparentSilent = Color(0x00000003)

    val activeColorBoundaries = HashSet<Int>()
    fun recordBoundaryRange(s: Int, e: Int) {
        if (e > s) {
            if (s in 1 until text.length) activeColorBoundaries.add(s)
            if (e in 1 until text.length) activeColorBoundaries.add(e)
        }
    }

    val baseAnnotated = buildAnnotatedString {
        append(text)
        addStyle(SpanStyle(color = baseColor), 0, text.length)
        // Hide any plain prefix that Layer 2 will draw together with `مِ` (avoids AA double-draw)
        for ((prefixStart, firstMimStart) in splitMimGhunnahLigatures.indices.map { i ->
            mimOverlayBlackRanges[i].first to splitMimGhunnahLigatures[i].first
        }) {
            if (firstMimStart > prefixStart) {
                addStyle(SpanStyle(color = transparentNormal), prefixStart, firstMimStart)
            }
        }
        // Apply Ghunnah soft-blue accents (whole grapheme clusters; expanded across stacked `مم`
        // ligatures on Layer 1 so shaddah renders 100% unclipped, then leading `مِ` is repainted
        // in crisp black on Layer 2).
        if (config.ghunnahAccentEnabled) {
            for (span in mappedSpans) {
                if (span.role == CharVisualRole.GHUNNAH_ACCENT) {
                    val rawS = span.startIndex.coerceIn(0, text.length)
                    val s = mimLeadBySecondStart[rawS] ?: rawS
                    val e = span.endIndexExclusive.coerceIn(s, text.length)
                    if (e > s) {
                        addStyle(SpanStyle(color = ghunnahColor), s, e)
                        recordBoundaryRange(s, e)
                    }
                }
            }
        }
        // Apply Qalqalah soft-teal tint directly on the bouncing letter (whole grapheme clusters)
        if (config.qalqalahDotEnabled) {
            for (span in mappedSpans) {
                if (span.role == CharVisualRole.QALQALAH) {
                    val s = span.startIndex.coerceIn(0, text.length)
                    val e = span.endIndexExclusive.coerceIn(s, text.length)
                    if (e > s) {
                        addStyle(SpanStyle(color = qalqalahColor), s, e)
                        recordBoundaryRange(s, e)
                    }
                }
            }
        }
        // Apply ultra-ghost dimming for silent letters (whole grapheme clusters)
        if (config.silentDimAlpha < 0.99f) {
            for (span in mappedSpans) {
                if (span.role == CharVisualRole.SILENT_LETTER) {
                    val s = span.startIndex.coerceIn(0, text.length)
                    val e = span.endIndexExclusive.coerceIn(s, text.length)
                    if (e > s) {
                        addStyle(SpanStyle(color = dimColor), s, e)
                        recordBoundaryRange(s, e)
                    }
                }
            }
        }
        // Dim ENTIRE stop-harakah cluster (base + harakah together) so HarfBuzz keeps exact GPOS anchoring!
        if (stopClusterBaseStart in 0 until text.length) {
            addStyle(SpanStyle(color = dimColor), stopClusterBaseStart, text.length)
            recordBoundaryRange(stopClusterBaseStart, text.length)
        }
        // Dim ENTIRE silent-tanwin cluster (base + double tanwin together) so Layer 2 can overlay single vowel!
        if (activeTanwinDim != null) {
            val s = activeTanwinDim.clusterBaseIndex.coerceIn(0, text.length)
            val e = activeTanwinDim.clusterEndExclusive.coerceIn(s, text.length)
            if (e > s) {
                addStyle(SpanStyle(color = dimColor), s, e)
                recordBoundaryRange(s, e)
            }
        }
    }
    val disableStandardLigatures = hasColorSplitInsideLpmqLigature(text, activeColorBoundaries)

    fun crispColorForCluster(baseStart: Int): Color {
        val hasQalqalah = config.qalqalahDotEnabled && mappedSpans.any {
            it.role == CharVisualRole.QALQALAH && it.startIndex == baseStart
        }
        val hasGhunnah = config.ghunnahAccentEnabled && mappedSpans.any {
            it.role == CharVisualRole.GHUNNAH_ACCENT && it.startIndex == baseStart
        }
        return when {
            hasQalqalah -> qalqalahColor
            hasGhunnah -> ghunnahColor
            else -> baseColor
        }
    }

    // --- Layer 2: Crisp Overlay for Stop-Harakah, Silent-Tanwin, and/or Stacked Mim-Mim Ligature Recolor ---
    val crispOverlay: AnnotatedString? = if (
        stopClusterBaseStart in 0 until text.length ||
        activeTanwinDim != null ||
        splitMimGhunnahLigatures.isNotEmpty()
    ) {
        val stopCharIndices = HashSet<Int>()
        for (span in stopSpans) {
            val s = span.startIndex.coerceIn(0, text.length)
            val e = span.endIndexExclusive.coerceIn(s, text.length)
            for (i in s until e) stopCharIndices.add(i)
        }

        // Map original index -> overlay index while stripping STOP_HARAKAH and replacing silent tanwin with single vowel
        val indexMap = IntArray(text.length + 1)
        val overlayText = buildString(text.length) {
            for (i in text.indices) {
                indexMap[i] = length
                if (i in stopCharIndices) continue
                if (activeTanwinDim != null && i == activeTanwinDim.tanwinCharIndex) {
                    append(activeTanwinDim.replacementSingleVowel)
                } else {
                    append(text[i])
                }
            }
            indexMap[text.length] = length
        }

        buildAnnotatedString {
            append(overlayText)
            // Mirror all original run boundaries invisibly so shaping & advance widths match Layer 1 identically!
            addStyle(SpanStyle(color = transparentNormal), 0, overlayText.length)
            if (config.ghunnahAccentEnabled) {
                for (span in mappedSpans) {
                    if (span.role == CharVisualRole.GHUNNAH_ACCENT) {
                        val s = indexMap[span.startIndex.coerceIn(0, text.length)]
                        val e = indexMap[span.endIndexExclusive.coerceIn(0, text.length)]
                        if (e > s) addStyle(SpanStyle(color = transparentGhunnah), s, e)
                    }
                }
            }
            if (config.qalqalahDotEnabled) {
                for (span in mappedSpans) {
                    if (span.role == CharVisualRole.QALQALAH) {
                        val s = indexMap[span.startIndex.coerceIn(0, text.length)]
                        val e = indexMap[span.endIndexExclusive.coerceIn(0, text.length)]
                        if (e > s) addStyle(SpanStyle(color = transparentQalqalah), s, e)
                    }
                }
            }
            if (config.silentDimAlpha < 0.99f) {
                for (span in mappedSpans) {
                    if (span.role == CharVisualRole.SILENT_LETTER) {
                        val s = indexMap[span.startIndex.coerceIn(0, text.length)]
                        val e = indexMap[span.endIndexExclusive.coerceIn(0, text.length)]
                        if (e > s) addStyle(SpanStyle(color = transparentSilent), s, e)
                    }
                }
            }
            // Repaint leading prefix + `مِ` in crisp black over Layer 1's unbroken blue `مِمَّ`
            // ligature so both the rightward-overhanging kasrah `ِ` and the blue shaddah `َّ` stay
            // 100% unclipped.
            for ((prefixStart, secondMimStart) in mimOverlayBlackRanges) {
                val s = indexMap[prefixStart.coerceIn(0, text.length)]
                val e = indexMap[secondMimStart.coerceIn(0, text.length)]
                if (e > s) {
                    addStyle(SpanStyle(color = baseColor), s, e)
                }
            }
            // Crisp final base letter on STOP_HARAKAH
            if (stopClusterBaseStart in 0 until text.length) {
                val s = indexMap[stopClusterBaseStart]
                val e = overlayText.length
                if (e > s) {
                    addStyle(SpanStyle(color = crispColorForCluster(stopClusterBaseStart)), s, e)
                }
            }
            // Crisp single-vowel cluster on silent tanwin (e.g. `ـَ` crisp over faded `ـً`)
            if (activeTanwinDim != null) {
                val s = indexMap[activeTanwinDim.clusterBaseIndex.coerceIn(0, text.length)]
                val e = indexMap[activeTanwinDim.clusterEndExclusive.coerceIn(0, text.length)]
                if (e > s) {
                    addStyle(SpanStyle(color = crispColorForCluster(activeTanwinDim.clusterBaseIndex)), s, e)
                }
            }
        }
    } else null

    // --- Layer 3: Tinted `ۤ` Wavy Line Overlay for Mad Lazim (6 beats) ---
    val madd6Spans = if (config.boldMadd6WaveEnabled) {
        mappedSpans.filter { it.role == CharVisualRole.MADD6_WAVE }
    } else {
        emptyList()
    }

    var baseWithoutMadd6Wave: AnnotatedString? = null
    var madd6WaveFull: AnnotatedString? = null
    var madd6WaveMask: AnnotatedString? = null

    if (madd6Spans.isNotEmpty()) {
        val waveIndicesToStrip = HashSet<Int>()
        for (span in madd6Spans) {
            val s = span.startIndex.coerceIn(0, text.length)
            val e = span.endIndexExclusive.coerceIn(s, text.length)
            for (i in s until e) {
                if (text[i] == SMALL_HIGH_MADDA_CHAR) {
                    waveIndicesToStrip.add(i)
                }
            }
        }

        if (waveIndicesToStrip.isNotEmpty()) {
            // Visually identical 1-LSB color variants per base role so HarfBuzz keeps 100% IDENTICAL
            // cursive ligature & run boundaries across baseWithoutWave, waveFull, and waveMask!
            fun nudgeRgb(color: Color, delta: Int): Color {
                val b = ((color.blue * 255f).roundToInt() xor delta).coerceIn(0, 255)
                return color.copy(blue = b / 255f)
            }
            val waveNormal = madd6WaveColor
            val waveGhunnah = nudgeRgb(madd6WaveColor, 1)
            val waveQalqalah = nudgeRgb(madd6WaveColor, 2)
            val waveSilent = nudgeRgb(madd6WaveColor, 3)
            val waveStop = nudgeRgb(madd6WaveColor, 4)

            val maskNormal = Color(0xFF000000)
            val maskGhunnah = Color(0xFF000001)
            val maskQalqalah = Color(0xFF000002)
            val maskSilent = Color(0xFF000003)
            val maskStop = Color(0xFF000004)

            madd6WaveFull = buildAnnotatedString {
                append(text)
                addStyle(SpanStyle(color = waveNormal), 0, text.length)
                if (config.ghunnahAccentEnabled) {
                    for (span in mappedSpans) {
                        if (span.role == CharVisualRole.GHUNNAH_ACCENT) {
                            val s = span.startIndex.coerceIn(0, text.length)
                            val e = span.endIndexExclusive.coerceIn(s, text.length)
                            if (e > s) addStyle(SpanStyle(color = waveGhunnah), s, e)
                        }
                    }
                }
                if (config.qalqalahDotEnabled) {
                    for (span in mappedSpans) {
                        if (span.role == CharVisualRole.QALQALAH) {
                            val s = span.startIndex.coerceIn(0, text.length)
                            val e = span.endIndexExclusive.coerceIn(s, text.length)
                            if (e > s) addStyle(SpanStyle(color = waveQalqalah), s, e)
                        }
                    }
                }
                if (config.silentDimAlpha < 0.99f) {
                    for (span in mappedSpans) {
                        if (span.role == CharVisualRole.SILENT_LETTER) {
                            val s = span.startIndex.coerceIn(0, text.length)
                            val e = span.endIndexExclusive.coerceIn(s, text.length)
                            if (e > s) addStyle(SpanStyle(color = waveSilent), s, e)
                        }
                    }
                }
                if (stopClusterBaseStart in 0 until text.length) {
                    addStyle(SpanStyle(color = waveStop), stopClusterBaseStart, text.length)
                }
                if (activeTanwinDim != null) {
                    val s = activeTanwinDim.clusterBaseIndex.coerceIn(0, text.length)
                    val e = activeTanwinDim.clusterEndExclusive.coerceIn(s, text.length)
                    if (e > s) addStyle(SpanStyle(color = waveStop), s, e)
                }
            }

            val maskMap = IntArray(text.length + 1)
            val maskString = buildString(text.length) {
                for (i in text.indices) {
                    maskMap[i] = length
                    if (i !in waveIndicesToStrip) append(text[i])
                }
                maskMap[text.length] = length
            }

            baseWithoutMadd6Wave = buildAnnotatedString {
                append(maskString)
                addStyle(SpanStyle(color = baseColor), 0, maskString.length)
                if (config.ghunnahAccentEnabled) {
                    for (span in mappedSpans) {
                        if (span.role == CharVisualRole.GHUNNAH_ACCENT) {
                            val s = maskMap[span.startIndex.coerceIn(0, text.length)]
                            val e = maskMap[span.endIndexExclusive.coerceIn(0, text.length)]
                            if (e > s) addStyle(SpanStyle(color = ghunnahColor), s, e)
                        }
                    }
                }
                if (config.qalqalahDotEnabled) {
                    for (span in mappedSpans) {
                        if (span.role == CharVisualRole.QALQALAH) {
                            val s = maskMap[span.startIndex.coerceIn(0, text.length)]
                            val e = maskMap[span.endIndexExclusive.coerceIn(0, text.length)]
                            if (e > s) addStyle(SpanStyle(color = qalqalahColor), s, e)
                        }
                    }
                }
                if (config.silentDimAlpha < 0.99f) {
                    for (span in mappedSpans) {
                        if (span.role == CharVisualRole.SILENT_LETTER) {
                            val s = maskMap[span.startIndex.coerceIn(0, text.length)]
                            val e = maskMap[span.endIndexExclusive.coerceIn(0, text.length)]
                            if (e > s) addStyle(SpanStyle(color = dimColor), s, e)
                        }
                    }
                }
                if (stopClusterBaseStart in 0 until text.length) {
                    val s = maskMap[stopClusterBaseStart]
                    if (maskString.length > s) addStyle(SpanStyle(color = dimColor), s, maskString.length)
                }
                if (activeTanwinDim != null) {
                    val s = maskMap[activeTanwinDim.clusterBaseIndex.coerceIn(0, text.length)]
                    val e = maskMap[activeTanwinDim.clusterEndExclusive.coerceIn(0, text.length)]
                    if (e > s) addStyle(SpanStyle(color = dimColor), s, e)
                }
            }

            madd6WaveMask = buildAnnotatedString {
                append(maskString)
                addStyle(SpanStyle(color = maskNormal), 0, maskString.length)
                if (config.ghunnahAccentEnabled) {
                    for (span in mappedSpans) {
                        if (span.role == CharVisualRole.GHUNNAH_ACCENT) {
                            val s = maskMap[span.startIndex.coerceIn(0, text.length)]
                            val e = maskMap[span.endIndexExclusive.coerceIn(0, text.length)]
                            if (e > s) addStyle(SpanStyle(color = maskGhunnah), s, e)
                        }
                    }
                }
                if (config.qalqalahDotEnabled) {
                    for (span in mappedSpans) {
                        if (span.role == CharVisualRole.QALQALAH) {
                            val s = maskMap[span.startIndex.coerceIn(0, text.length)]
                            val e = maskMap[span.endIndexExclusive.coerceIn(0, text.length)]
                            if (e > s) addStyle(SpanStyle(color = maskQalqalah), s, e)
                        }
                    }
                }
                if (config.silentDimAlpha < 0.99f) {
                    for (span in mappedSpans) {
                        if (span.role == CharVisualRole.SILENT_LETTER) {
                            val s = maskMap[span.startIndex.coerceIn(0, text.length)]
                            val e = maskMap[span.endIndexExclusive.coerceIn(0, text.length)]
                            if (e > s) addStyle(SpanStyle(color = maskSilent), s, e)
                        }
                    }
                }
                if (stopClusterBaseStart in 0 until text.length) {
                    val s = maskMap[stopClusterBaseStart]
                    if (maskString.length > s) addStyle(SpanStyle(color = maskStop), s, maskString.length)
                }
                if (activeTanwinDim != null) {
                    val s = maskMap[activeTanwinDim.clusterBaseIndex.coerceIn(0, text.length)]
                    val e = maskMap[activeTanwinDim.clusterEndExclusive.coerceIn(0, text.length)]
                    if (e > s) addStyle(SpanStyle(color = maskStop), s, e)
                }
            }
        }
    }

    return GuidedWordRenderLayers(
        base = baseAnnotated,
        crispOverlay = crispOverlay,
        baseWithoutMadd6Wave = baseWithoutMadd6Wave,
        madd6WaveFull = madd6WaveFull,
        madd6WaveMask = madd6WaveMask,
        ghostInsertPos = ghostInsertPos,
        disableStandardLigatures = disableStandardLigatures,
    )
}

@Composable
internal fun WaqafDividerCue(
    displayStyle: WaqafDisplayStyle,
    nativeWaqaf: String,
    muanaqahIndex: Int?,
    arabicTextStyle: TextStyle,
    isDark: Boolean = ThemeUtils.observeDarkTheme(),
    onClick: () -> Unit,
) {
    when (displayStyle) {
        WaqafDisplayStyle.SOLID_STOP -> {
            // Soft muted red stop square (■)
            val stopRed = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .size(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(stopRed.alpha(if (isDark) 0.18f else 0.12f))
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(stopRed.alpha(0.88f)),
                )
            }
        }

        WaqafDisplayStyle.DASHED_OPTIONAL -> {
            // Combined intuitive "Stop / Continue" badge (■ / <<) for optional pauses (ج / صلى) in Intermediate mode
            val stopRed = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
            val flowGreen = if (isDark) Color(0xFF4ADE80) else Color(0xFF16A34A)
            val slashColor = colorScheme.onSurfaceVariant.alpha(if (isDark) 0.65f else 0.55f)
            val bg = colorScheme.surfaceVariant.alpha(if (isDark) 0.55f else 0.70f)
            val border = colorScheme.outlineVariant.alpha(if (isDark) 0.55f else 0.60f)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 5.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(bg)
                        .border(0.75.dp, border, RoundedCornerShape(6.dp))
                        .clickable(onClick = onClick)
                        .padding(horizontal = 5.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                ) {
                    // Red stop square (■)
                    Box(
                        modifier = Modifier
                            .size(7.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(stopRed.alpha(0.88f)),
                    )
                    // Clean diagonal slash (/)
                    Canvas(modifier = Modifier.size(width = 5.dp, height = 10.dp)) {
                        drawLine(
                            color = slashColor,
                            start = Offset(size.width * 0.85f, size.height * 0.12f),
                            end = Offset(size.width * 0.15f, size.height * 0.88f),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                    // Green RTL double chevron (<<)
                    Canvas(modifier = Modifier.size(11.dp)) {
                        val stroke = Stroke(
                            width = 1.55.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        )
                        val h = size.height
                        val w = size.width
                        val p1 = Path().apply {
                            moveTo(w * 0.85f, h * 0.22f)
                            lineTo(w * 0.52f, h * 0.50f)
                            lineTo(w * 0.85f, h * 0.78f)
                        }
                        val p2 = Path().apply {
                            moveTo(w * 0.48f, h * 0.22f)
                            lineTo(w * 0.15f, h * 0.50f)
                            lineTo(w * 0.48f, h * 0.78f)
                        }
                        drawPath(p1, color = flowGreen.alpha(0.9f), style = stroke)
                        drawPath(p2, color = flowGreen.alpha(0.9f), style = stroke)
                    }
                }
            }
        }

        WaqafDisplayStyle.NO_STOP_FLOW -> {
            // Muted green RTL fast-forward double chevron pointing LEFT (⏪ — keep reading!)
            val flowGreen = if (isDark) Color(0xFF4ADE80) else Color(0xFF16A34A)
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(flowGreen.alpha(if (isDark) 0.16f else 0.12f))
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    val stroke = Stroke(
                        width = 1.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    )
                    val h = size.height
                    val w = size.width
                    // Left-pointing chevron 1 (rightmost)
                    val p1 = Path().apply {
                        moveTo(w * 0.85f, h * 0.22f)
                        lineTo(w * 0.52f, h * 0.50f)
                        lineTo(w * 0.85f, h * 0.78f)
                    }
                    // Left-pointing chevron 2 (leftmost)
                    val p2 = Path().apply {
                        moveTo(w * 0.48f, h * 0.22f)
                        lineTo(w * 0.15f, h * 0.50f)
                        lineTo(w * 0.48f, h * 0.78f)
                    }
                    drawPath(p1, color = flowGreen.alpha(0.9f), style = stroke)
                    drawPath(p2, color = flowGreen.alpha(0.9f), style = stroke)
                }
            }
        }

        WaqafDisplayStyle.MUANAQAH_PAIR -> {
            // Glanceable paired stop pill with authentic 3-dot Mu'anaqah mark (∴) + "Pick one"
            val pillText = stringResource(Res.string.guided_muanaqah_pill)
            val tint = colorScheme.tertiary
            val bg = tint.alpha(if (isDark) 0.18f else 0.11f)
            val border = tint.alpha(if (isDark) 0.38f else 0.28f)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 5.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(1.dp, border, CircleShape)
                        .clickable(onClick = onClick)
                        .padding(horizontal = 8.dp, vertical = 3.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    // Authentic 3-dot triangle (∴) matching Mushaf Mu'anaqah sign
                    Canvas(modifier = Modifier.size(width = 10.dp, height = 9.dp)) {
                        val r = size.height * 0.18f
                        drawCircle(color = tint, radius = r, center = Offset(size.width * 0.50f, size.height * 0.22f))
                        drawCircle(color = tint, radius = r, center = Offset(size.width * 0.22f, size.height * 0.78f))
                        drawCircle(color = tint, radius = r, center = Offset(size.width * 0.78f, size.height * 0.78f))
                    }
                    Text(
                        text = pillText,
                        style = typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = tint,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        WaqafDisplayStyle.SAKTAH_BADGE -> {
            // Glanceable Saktah pill matching Sajdah / Pacer amber palette: pause bars + "Pause, no breath"
            val pillText = stringResource(Res.string.guided_saktah_pill)
            val saktahAmber = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
            val bg = saktahAmber.alpha(if (isDark) 0.18f else 0.13f)
            val border = saktahAmber.alpha(if (isDark) 0.38f else 0.30f)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 5.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(1.dp, border, CircleShape)
                        .clickable(onClick = onClick)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(
                            modifier = Modifier
                                .width(2.2.dp)
                                .height(9.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(saktahAmber),
                        )
                        Box(
                            modifier = Modifier
                                .width(2.2.dp)
                                .height(9.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(saktahAmber),
                        )
                    }
                    Text(
                        text = pillText,
                        style = typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = saktahAmber,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        WaqafDisplayStyle.NATIVE_GLYPH -> {
            if (nativeWaqaf.isNotBlank()) {
                Text(
                    text = nativeWaqaf,
                    style = arabicTextStyle,
                    color = colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
            }
        }

        WaqafDisplayStyle.NONE -> {}
    }
}

@Composable
private fun SajdahProstrationBadge(
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val label = stringResource(Res.string.guided_sajdah_label)
    val pillText = stringResource(Res.string.guided_sajdah_pill)
    val tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val bg = tint.alpha(if (isDark) 0.18f else 0.13f)
    val border = tint.alpha(if (isDark) 0.38f else 0.30f)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier
                .padding(start = 6.dp)
                .clip(CircleShape)
                .background(bg)
                .border(1.dp, border, CircleShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 9.dp, vertical = 4.dp)
                .semantics { contentDescription = label },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            // Clean geometric filled prostration (sujud) silhouette
            Canvas(modifier = Modifier.size(width = 30.dp, height = 18.dp)) {
                val w = size.width
                val h = size.height
                val floorY = h * 0.90f

                // Detached circular head resting on baseline (right)
                val headR = h * 0.205f
                drawCircle(
                    color = tint,
                    radius = headR,
                    center = Offset(w * 0.85f, floorY - headR),
                )

                // Solid filled prostrating body silhouette (foot -> shin -> thigh -> hip -> back -> shoulder -> arm -> flat palm)
                val footR = h * 0.098f
                val footCx = w * 0.10f
                val footCy = floorY - footR
                val body = Path().apply {
                    moveTo(footCx, floorY)
                    arcTo(
                        rect = Rect(
                            left = footCx - footR,
                            top = footCy - footR,
                            right = footCx + footR,
                            bottom = footCy + footR,
                        ),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false,
                    )
                    // Top of shin -> vertical thigh up to rounded hip
                    lineTo(w * 0.24f, floorY - 2f * footR)
                    lineTo(w * 0.24f, h * 0.34f)
                    quadraticTo(w * 0.24f, h * 0.09f, w * 0.41f, h * 0.14f)
                    // Sloped back down to rounded shoulder cap
                    lineTo(w * 0.69f, h * 0.34f)
                    quadraticTo(w * 0.78f, h * 0.43f, w * 0.72f, h * 0.56f)
                    quadraticTo(w * 0.67f, h * 0.63f, w * 0.60f, h * 0.61f)
                    // Forearm down to flat palm on baseline
                    lineTo(w * 0.66f, floorY - h * 0.09f)
                    quadraticTo(w * 0.71f, floorY - h * 0.09f, w * 0.71f, floorY)
                    lineTo(w * 0.56f, floorY)
                    // Outer forearm back up to rounded elbow -> underside of torso
                    lineTo(w * 0.46f, h * 0.64f)
                    quadraticTo(w * 0.44f, h * 0.56f, w * 0.48f, h * 0.51f)
                    lineTo(w * 0.36f, h * 0.45f)
                    // Inner thigh straight down to rounded knee on baseline
                    lineTo(w * 0.36f, floorY - h * 0.07f)
                    quadraticTo(w * 0.36f, floorY, w * 0.31f, floorY)
                    lineTo(footCx, floorY)
                    close()
                }
                drawPath(path = body, color = tint)
            }

            Text(
                text = pillText,
                style = typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun AyahEndBadge(
    surahNo: Int,
    ayahNo: Int,
    arabicTextStyle: TextStyle,
    useLatinDigits: Boolean = false,
    onClick: () -> Unit,
) {
    val inkColor = colorScheme.onBackground
    val badgeStyle = remember(arabicTextStyle, inkColor) {
        arabicTextStyle.copy(
            color = inkColor,
            lineHeight = arabicTextStyle.fontSize * 1.55f,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both,
            ),
            platformStyle = platformTextStyle(includeFontPadding = false),
        )
    }

    Box(
        modifier = Modifier
            .padding(start = 6.dp, end = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        AyahEndMarker(
            ayahNo = ayahNo,
            arabicTextStyle = badgeStyle,
            useLatinDigits = useLatinDigits,
            flightMode = ReaderMode.Guided,
            flightSurahNo = surahNo,
        )
    }
}

private fun findNearestChunk(
    bounds: Map<String, Rect>,
    rootX: Float,
    rootY: Float,
): String? {
    if (bounds.isEmpty()) return null
    var bestId: String? = null
    var bestScore = Float.MAX_VALUE

    for ((id, rect) in bounds) {
        if (rect.width <= 0f || rect.height <= 0f) continue
        // Strongly weight vertical line distance so pointer snaps cleanly along the current line
        val dy = when {
            rootY < rect.top -> rect.top - rootY
            rootY > rect.bottom -> rootY - rect.bottom
            else -> 0f
        }
        val dx = when {
            rootX < rect.left -> rect.left - rootX
            rootX > rect.right -> rootX - rect.right
            else -> 0f
        }
        // Only snap within a comfortable band around the line (~110px vertically)
        if (dy > 110f) continue
        val score = dy * 4f + dx
        if (score < bestScore) {
            bestScore = score
            bestId = id
        }
    }
    return bestId
}
