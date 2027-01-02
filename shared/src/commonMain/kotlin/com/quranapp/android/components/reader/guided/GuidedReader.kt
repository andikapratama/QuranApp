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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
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
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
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
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.quranapp.android.components.common.Loader
import com.quranapp.android.components.common.dialogs.SimpleTooltip
import com.quranapp.android.components.reader.LocalOnVersePlay
import com.quranapp.android.components.reader.AyahEndMarker
import com.quranapp.android.components.reader.LocalReaderWordFlight
import com.quranapp.android.components.reader.QuranAtlasLayout
import com.quranapp.android.components.reader.QuranAtlasText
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
import com.quranapp.android.db.entities.quran.RevelationType
import com.quranapp.android.db.relations.SurahWithLocalizations
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.copiedToClipboard
import com.quranapp.android.generated.resources.dr_icon_close
import com.quranapp.android.generated.resources.dr_icon_info
import com.quranapp.android.generated.resources.guided_copy_chunk
import com.quranapp.android.generated.resources.guided_dismiss_hint
import com.quranapp.android.generated.resources.guided_learn_rule
import com.quranapp.android.generated.resources.guided_muanaqah_pill
import com.quranapp.android.generated.resources.guided_pacer_practice_chunk
import com.quranapp.android.generated.resources.guided_pacer_stop_practice
import com.quranapp.android.generated.resources.guided_pause_verse
import com.quranapp.android.generated.resources.guided_play_chunk
import com.quranapp.android.api.models.mediaplayer.ChapterTimingMetadata
import com.quranapp.android.generated.resources.guided_play_chunk_short
import com.quranapp.android.generated.resources.guided_play_verse
import com.quranapp.android.generated.resources.guided_play_verse_short
import com.quranapp.android.generated.resources.guided_sajdah_label
import com.quranapp.android.generated.resources.guided_sajdah_pill
import com.quranapp.android.generated.resources.guided_saktah_pill
import com.quranapp.android.generated.resources.guided_stop_chunk
import com.quranapp.android.generated.resources.guided_surah_header_info
import com.quranapp.android.generated.resources.guided_surah_header_meta
import com.quranapp.android.generated.resources.guided_surah_header_tafsir
import com.quranapp.android.generated.resources.ic_book_open_text
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.generated.resources.ic_recitation_flag_filled
import com.quranapp.android.generated.resources.last_recitation_current_badge
import com.quranapp.android.generated.resources.icon_copy
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.generated.resources.strTitleMadani
import com.quranapp.android.generated.resources.strTitleMakki
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.models.ChapterVersePair
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.preferences.RecitationPreferences
import com.quranapp.android.reader.guided.BreathRecoveryGuidance
import com.quranapp.android.reader.guided.CharVisualRole
import com.quranapp.android.reader.guided.ChunkTransliterationAligner
import com.quranapp.android.reader.guided.EchoPracticePhase
import com.quranapp.android.reader.guided.GuidedAyah
import com.quranapp.android.reader.guided.GuidedBeatPacer
import com.quranapp.android.reader.guided.GuidedChunk
import com.quranapp.android.reader.guided.GuidedColorVisionMode
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.reader.guided.GuidedScriptLoader
import com.quranapp.android.reader.guided.GuidedTranslationMode
import com.quranapp.android.reader.guided.GuidedTransliterationMode
import com.quranapp.android.reader.guided.GuidedWbwTranslationRepository
import com.quranapp.android.reader.guided.GuidedWord
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.reader.guided.PacerBeatKind
import com.quranapp.android.reader.guided.PacerBeatSound
import com.quranapp.android.reader.guided.computeAudioSyncedBeat
import com.quranapp.android.reader.guided.computePacerAudioBeat
import com.quranapp.android.reader.guided.normalizeChapterPositionMs
import com.quranapp.android.reader.guided.PacerTempoPreset
import com.quranapp.android.reader.guided.PacerTimeline
import com.quranapp.android.reader.guided.PartialTanwinDim
import com.quranapp.android.reader.guided.StopEndingTreatment
import com.quranapp.android.reader.guided.TanwinDimReason
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.reader.guided.WaqafLevel
import com.quranapp.android.reader.guided.WaqafMark
import com.quranapp.android.screens.tajweed.TajweedRouteExtras
import com.quranapp.android.tajweed.TajweedCurriculum
import com.quranapp.android.tajweed.localized
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.platformTextStyle
import com.quranapp.android.utils.miscellenous.Keys
import com.quranapp.android.utils.quran.QuranMeta
import com.quranapp.android.utils.reader.FontResolver
import com.quranapp.android.utils.reader.QuranScripts
import com.quranapp.android.utils.reader.TranslUtils
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import com.quranapp.android.utils.reader.atlas.LocalQuranAtlasBundle
import com.quranapp.android.utils.reader.buildTranslationAnnotatedString
import com.quranapp.android.utils.reader.getQuranScriptVerseTextSizeMediumSp
import com.quranapp.android.viewmodel.ReaderViewModel
import com.quranapp.android.viewmodel.ReaderViewType
import com.quranapp.android.viewmodel.RecitationPlayerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.concurrent.Volatile
import kotlin.math.abs
import kotlin.math.ceil

internal data class FlowChunkEntry(
    val surahNo: Int,
    val ayahNo: Int,
    val chunk: GuidedChunk,
    val totalWordsInAyah: Int,
    val transliteration: String?,
    val translation: String?,
    val chunkIndexInAyah: Int,
    val totalChunksInAyah: Int,
)

/**
 * Packs a continuous run of [FlowChunkEntry]s into single visual rows so every verse flows
 * immediately after the previous verse number without artificial mid-line breaks at fixed
 * word-count boundaries, while keeping every LazyColumn item compact (1 visual line).
 */
internal fun packFlowEntriesIntoLines(
    entries: List<FlowChunkEntry>,
    availableRowWidthPx: Int,
    horizontalGapPx: Int,
    measureChunkWidthPx: (FlowChunkEntry) -> Int,
): List<List<FlowChunkEntry>> {
    if (entries.isEmpty()) return emptyList()
    val maxW = availableRowWidthPx.coerceAtLeast(1)
    val gap = horizontalGapPx.coerceAtLeast(0)
    val rows = ArrayList<List<FlowChunkEntry>>()
    var currentRow = ArrayList<FlowChunkEntry>()
    var currentWidth = 0
    for (entry in entries) {
        val w = measureChunkWidthPx(entry).coerceAtLeast(1)
        val needed = if (currentRow.isEmpty()) w else currentWidth + gap + w
        if (currentRow.isNotEmpty() && needed > maxW) {
            rows.add(currentRow)
            currentRow = ArrayList()
            currentWidth = 0
        }
        currentRow.add(entry)
        currentWidth = if (currentRow.size == 1) w else currentWidth + gap + w
    }
    if (currentRow.isNotEmpty()) {
        rows.add(currentRow)
    }
    return rows
}

private sealed class GuidedRawItem {
    data class SurahSeparator(val surahNo: Int) : GuidedRawItem()
    data class DivisionMarker(
        val surahNo: Int,
        val ayahNo: Int,
        val juzNo: Int?,
        val hizbNo: Int?,
    ) : GuidedRawItem()
    data class AyahBlock(val block: GuidedListItem.AyahBlock) : GuidedRawItem()
    data class ContinuousRun(
        val surahNo: Int,
        val ayahs: List<GuidedListItem.AyahBlock>,
    ) : GuidedRawItem()
}

private sealed class GuidedListItem {
    abstract val key: String

    data class SurahSeparator(val surahNo: Int, override val key: String = "g_surah_sep_$surahNo") : GuidedListItem()
    data class DivisionMarker(
        val surahNo: Int,
        val ayahNo: Int,
        val juzNo: Int?,
        val hizbNo: Int?,
        override val key: String = "g_div_${surahNo}_${ayahNo}",
    ) : GuidedListItem()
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
        val chunks: List<FlowChunkEntry>,
        override val key: String = "g_line_${surahNo}_${chunks.first().chunk.id}",
    ) : GuidedListItem()
}

internal data class ChunkHintBanner(
    val chunkId: String,
    val chunk: GuidedChunk,
    val chunkArabic: String,
    val startWordIdx: Int,
    val endWordIdx: Int,
    val totalWordsInAyah: Int,
    val transliterationRaw: String?,
    val translationText: String?,
    val hintText: String?,
    val verse: ChapterVersePair,
    val chunkIndexInAyah: Int = 1,
    val totalChunksInAyah: Int = 1,
    val waqafMark: WaqafMark? = null,
    val breathRecovery: BreathRecoveryGuidance? = null,
    val relatedLessonId: String? = null,
    val relatedLessonTitle: String? = null,
)

private fun buildChunkHintBanner(
    chunk: GuidedChunk,
    totalWordsInAyah: Int,
    chunkIndexInAyah: Int = 1,
    totalChunksInAyah: Int = 1,
    transliterationRaw: String?,
    translationText: String?,
    isIndonesian: Boolean,
    breathRecovery: BreathRecoveryGuidance? = null,
    overrideHintText: String? = null,
): ChunkHintBanner {
    val lesson = TajweedCurriculum.lessonForChunk(chunk)?.localized(isIndonesian)
    val startWord = chunk.words.firstOrNull()?.wordIndexInAyah ?: 0
    val endWord = chunk.words.lastOrNull()?.wordIndexInAyah ?: startWord
    return ChunkHintBanner(
        chunkId = chunk.id,
        chunk = chunk,
        chunkArabic = chunk.words.joinToString(" ") { it.displayText },
        startWordIdx = startWord,
        endWordIdx = endWord,
        totalWordsInAyah = totalWordsInAyah.coerceAtLeast(endWord + 1),
        transliterationRaw = transliterationRaw,
        translationText = translationText,
        hintText = overrideHintText ?: chunk.primaryRuleHint(isIndonesian = isIndonesian),
        verse = ChapterVersePair(chunk.surahNo, chunk.ayahNo),
        chunkIndexInAyah = chunkIndexInAyah,
        totalChunksInAyah = totalChunksInAyah,
        waqafMark = chunk.activeWaqafMark,
        breathRecovery = breathRecovery,
        relatedLessonId = lesson?.id,
        relatedLessonTitle = lesson?.title,
    )
}

private val LocalGuidedLastRecitationVerse =
    staticCompositionLocalOf<ChapterVersePair?> { null }

internal val LocalGuidedTextMeasurer =
    staticCompositionLocalOf<TextMeasurer?> { null }

private val LocalGuidedPillTopPadding =
    compositionLocalOf<Dp> { 4.dp }

private class ContainerRootRef {
    var left: Float = 0f
    var top: Float = 0f
    var height: Float = 0f
}

private class PacerBarTopRef {
    var top: Float? = null
}

private class ChunkPillLayoutData {
    var rowPillHeightPx: Int = 0
}

private class GuidedWordAnchorRef {
    var rootPos: Offset? = null
    var layout: TextLayoutResult? = null
    var crispLayout: TextLayoutResult? = null
    var atlasLayout: QuranAtlasLayout? = null
    var offset: Offset = Offset.Zero
    var scale: Float = 1f
}

/**
 * Lock-free in-memory cache of the most recent analyzed Guided Mode raw lists (up to 3 entries)
 * so switching Study <-> Guided or resizing/zooming renders on frame 0 without re-analysis.
 */
private object GuidedListCache {
    @Volatile
    private var entries: List<Pair<Any, List<GuidedRawItem>>> = emptyList()

    fun get(key: Any): List<GuidedRawItem>? = entries.firstOrNull { it.first == key }?.second

    fun put(key: Any, items: List<GuidedRawItem>) {
        val updated = ArrayList<Pair<Any, List<GuidedRawItem>>>(3)
        updated.add(key to items)
        for (entry in entries) {
            if (entry.first != key && updated.size < 3) {
                updated.add(entry)
            }
        }
        entries = updated
    }
}

/**
 * UI-thread width cache for canonical 28sp Arabic word advances and inline subtext/pill labels
 * used by [packFlowEntriesIntoLines]. Because TrueType/OpenType glyph advances scale linearly
 * with font size, zooming or window resizing repacks visual rows with zero re-shaping.
 */
private object GuidedWordWidthCache {
    const val BASE_ARABIC_SP = 28f
    private var arabicKey: Any? = null
    private var arabicWidths = HashMap<String, Int>(2048)
    private var labelKey: Any? = null
    private var labelWidths = HashMap<String, Int>(512)

    fun measureArabicWordAtBase(
        cacheKey: Any,
        wordText: String,
        baseStyle: TextStyle,
        textMeasurer: TextMeasurer,
        lookupKey: String = wordText,
    ): Int {
        if (arabicKey != cacheKey) {
            arabicKey = cacheKey
            arabicWidths = HashMap(2048)
        }
        arabicWidths[lookupKey]?.let { return it }
        val w = textMeasurer.measure(
            text = wordText,
            style = baseStyle,
            softWrap = false,
            maxLines = 1,
        ).size.width
        arabicWidths[lookupKey] = w
        return w
    }

    fun measureLabel(
        cacheKey: Any,
        text: String,
        style: TextStyle,
        textMeasurer: TextMeasurer,
    ): Int {
        if (labelKey != cacheKey) {
            labelKey = cacheKey
            labelWidths = HashMap(512)
        }
        val key = "${style.fontSize.value}:$text"
        labelWidths[key]?.let { return it }
        val w = textMeasurer.measure(
            text = text,
            style = style,
            softWrap = false,
            maxLines = 1,
        ).size.width
        labelWidths[key] = w
        return w
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReaderLayoutGuided(
    readerVm: ReaderViewModel,
    nestedScrollConnection: NestedScrollConnection?,
    bottomContentInset: Dp = 0.dp,
    isSyncing: Boolean = false,
    onSyncRequest: (Boolean) -> Unit = {},
    onSyncStateChanged: (Boolean) -> Unit = {},
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val containerMaxWidthPx = constraints.maxWidth
    val uiState by readerVm.uiState.collectAsStateWithLifecycle()
    val viewType = uiState.viewType
    val config = GuidedReadingPreferences.observeConfig()
    val pacerBeatMs = GuidedReadingPreferences.observePacerBeatMs()
    val pacerTickSoundEnabled = GuidedReadingPreferences.observePacerTickSoundEnabled()
    val pacerHapticEnabled = GuidedReadingPreferences.observePacerHapticEnabled()
    val supportsPacerHaptics = remember { PacerBeatSound.supportsHaptics() }
    val pacerShowTranslit = GuidedReadingPreferences.observePacerShowTranslit()
    val pacerShowTranslation = GuidedReadingPreferences.observePacerShowTranslation()
    val pacerSyncAudio = GuidedReadingPreferences.observePacerSyncAudio()
    val reciterAudioSpeed = RecitationPreferences.observeSpeed()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val showJuzHizbDividers = ReaderPreferences.observeShowJuzHizbDividers()
    val selectedScript = ReaderPreferences.observeQuranScript()
    val effectiveScript = GuidedScriptLoader.resolveEffectiveScript(selectedScript)
    val isLpmqScript = effectiveScript == QuranScripts.LPMQ_MSI
    val atlasBundle = if (effectiveScript == QuranScripts.DK_INDOPAK) LocalQuranAtlasBundle.current else null
    val isDark = ThemeUtils.observeDarkTheme()
    val appLocale = LocalAppLocale.current
    val isIndonesian = appLocale.language == "id" || appLocale.language == "in"
    val sajdahHintText = stringResource(Res.string.guided_sajdah_label)
    var echoAudioErrorReason by remember { mutableStateOf<ChunkAudioFailureReason?>(null) }
    val playerState = LocalRecitation.current
    val playingVerse = playerState.playingVerseState.value
    val isAnyPlaying = playerState.isAnyPlayingState.value
    val rawPlayingWordIndex = playerState.playingWordIndexState.value
    val chunkAudioPlayer = remember { GuidedChunkAudioPlayer() }
    DisposableEffect(chunkAudioPlayer) {
        onDispose { chunkAudioPlayer.release() }
    }

    // Live 2-finger pinch-to-zoom state
    var pinchZoomMult by remember { mutableStateOf<Float?>(null) }
    val effectiveArabicSizeMult = pinchZoomMult ?: arabicSizeMult
    val latestArabicSizeMult by rememberUpdatedState(arabicSizeMult)

    val lpmqFontFamily = com.quranapp.android.theme.rememberLpmqFontFamily()
    val uthmaniFontFamily = com.quranapp.android.theme.rememberUthmaniFontFamily()
    val activeVectorFontFamily = if (isLpmqScript) lpmqFontFamily else uthmaniFontFamily
    val sharedTextMeasurer = rememberTextMeasurer(cacheSize = 256)
    val scriptBaseSp = effectiveScript.getQuranScriptVerseTextSizeMediumSp()
    val baseFontSizeSp = (scriptBaseSp * effectiveArabicSizeMult).coerceIn(
        14f,
        com.quranapp.android.utils.reader.ReaderTextSizeUtils.ARABIC_FONT_MAX_SP,
    )
    val effectiveFontFeatures = if (isLpmqScript) arabicFontFeatureSettings(ligatureConfig) else null
    val arabicTextStyle = remember(activeVectorFontFamily, baseFontSizeSp, effectiveFontFeatures) {
        TextStyle(
            fontFamily = activeVectorFontFamily,
            fontSize = baseFontSizeSp.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = effectiveFontFeatures,
            // Alignment.Bottom puts extra leading ABOVE the baseline (tall harakat + overhead cues)
            // so we don't waste empty space below the baseline; per-line descent tiers handle bottom padding.
            lineHeight = (baseFontSizeSp * 1.96f).sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Bottom,
                trim = LineHeightStyle.Trim.None,
            ),
        )
    }

    val guidedCacheKey = remember(
        viewType,
        effectiveScript,
        if (effectiveScript == QuranScripts.KFQPC_V2) isDark else false,
        if (effectiveScript == QuranScripts.DK_INDOPAK) (atlasBundle != null) else false,
        config.waqafLevel,
        config.silentDimAlpha,
        config.dimLafdzulJalalahAlif,
        config.stopHarakahDimEnabled,
        config.dimTaMarbutahDots,
        config.dimIqlabSilentNun,
        config.dimIdghamKamilNun,
        config.highlightSadSinCue,
        config.highlightGharibMarks,
        config.ghostVowelsEnabled,
        config.showGharibCues,
        config.boldMadd6WaveEnabled,
        config.ghunnahAccentEnabled,
        config.qalqalahDotEnabled,
        config.transliterationMode,
        config.transliterationStyle,
        config.translationMode,
        pacerShowTranslit,
        pacerShowTranslation,
        showJuzHizbDividers,
        appLocale.language,
    ) {
        listOf(
            viewType,
            effectiveScript,
            if (effectiveScript == QuranScripts.KFQPC_V2) isDark else false,
            if (effectiveScript == QuranScripts.DK_INDOPAK) (atlasBundle != null) else false,
            config.waqafLevel,
            config.silentDimAlpha,
            config.dimLafdzulJalalahAlif,
            config.stopHarakahDimEnabled,
            config.dimTaMarbutahDots,
            config.dimIqlabSilentNun,
            config.dimIdghamKamilNun,
            config.highlightSadSinCue,
            config.highlightGharibMarks,
            config.ghostVowelsEnabled,
            config.showGharibCues,
            config.boldMadd6WaveEnabled,
            config.ghunnahAccentEnabled,
            config.qalqalahDotEnabled,
            config.transliterationMode,
            config.transliterationStyle,
            config.translationMode,
            pacerShowTranslit,
            pacerShowTranslation,
            showJuzHizbDividers,
            appLocale.language,
        )
    }
    val initialCachedRawItems = remember(guidedCacheKey) {
        if (viewType == null) null else GuidedListCache.get(guidedCacheKey)
    }

    val rawItems by produceState<List<GuidedRawItem>?>(
        initialValue = initialCachedRawItems,
        guidedCacheKey,
    ) {
        if (viewType == null) {
            value = null
            return@produceState
        }
        GuidedListCache.get(guidedCacheKey)?.let { cached ->
            value = cached
            return@produceState
        }

        val built = withContext(Dispatchers.Default) {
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
                            slugs = listOf(config.transliterationStyle.translationSlug),
                            ayahIds = ayahIds,
                        )
                        .mapValues { (_, list) -> list.firstOrNull()?.text.orEmpty() }
                }
            } else {
                emptyMap()
            }

            val useContinuousFlow =
                    config.transliterationMode != GuidedTransliterationMode.PER_AYAH &&
                    config.translationMode != GuidedTranslationMode.PER_AYAH

            val items = ArrayList<GuidedRawItem>()
            for ((surahNo, ayahRange) in ranges) {
                val analyzedAyahs = GuidedScriptLoader.loadAyahRange(
                    surahNo = surahNo,
                    fromAyah = ayahRange.first,
                    toAyah = ayahRange.last,
                    effectiveScript = effectiveScript,
                    config = config,
                    isDark = isDark,
                    quranRepo = readerVm.repository,
                )
                val divisionStarts: Map<Int, Pair<Int?, Int?>> = if (showJuzHizbDividers) {
                    withContext(Dispatchers.IO) {
                        readerVm.repository.getAyahDivisionStartsInRange(
                            surahNo = surahNo,
                            fromAyah = ayahRange.first,
                            toAyah = ayahRange.last,
                        )
                    }
                } else {
                    emptyMap()
                }
                val emittedAyah1Division = ayahRange.first == 1 && divisionStarts.containsKey(1)
                if (emittedAyah1Division) {
                    divisionStarts[1]?.let { (juzNo, hizbNo) ->
                        items.add(
                            GuidedRawItem.DivisionMarker(
                                surahNo = surahNo,
                                ayahNo = 1,
                                juzNo = juzNo,
                                hizbNo = hizbNo,
                            )
                        )
                    }
                }
                if (ayahRange.first == 1) {
                    items.add(GuidedRawItem.SurahSeparator(surahNo))
                }
                val flowBuffer = ArrayList<GuidedListItem.AyahBlock>()

                fun flushFlowBuffer() {
                    if (flowBuffer.isNotEmpty()) {
                        items.add(
                            GuidedRawItem.ContinuousRun(
                                surahNo = surahNo,
                                ayahs = flowBuffer.toList(),
                            )
                        )
                        flowBuffer.clear()
                    }
                }

                for (analyzed in analyzedAyahs) {
                    if (!(emittedAyah1Division && analyzed.ayahNo == 1)) {
                        divisionStarts[analyzed.ayahNo]?.let { (juzNo, hizbNo) ->
                            flushFlowBuffer()
                            items.add(
                                GuidedRawItem.DivisionMarker(
                                    surahNo = analyzed.surahNo,
                                    ayahNo = analyzed.ayahNo,
                                    juzNo = juzNo,
                                    hizbNo = hizbNo,
                                )
                            )
                        }
                    }
                    val rawTranslit = if (needsTranslit) {
                        translitByAyahId[QuranMeta.getAyahId(analyzed.surahNo, analyzed.ayahNo)]
                            ?.takeIf { it.isNotBlank() }
                    } else null
                    val chunkTranslits = if (needsTranslit) {
                        ChunkTransliterationAligner.align(analyzed.chunks, rawTranslit)
                    } else {
                        emptyList()
                    }
                    val wbwWords = if (needsTranslation) {
                        GuidedWbwTranslationRepository.getWordTranslations(analyzed.surahNo, analyzed.ayahNo)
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
                    } else {
                        items.add(GuidedRawItem.AyahBlock(block))
                    }
                }
                flushFlowBuffer()
            }
            items
        }
        GuidedListCache.put(guidedCacheKey, built)
        value = built
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val labelSmallStyle = typography.labelSmall
    val muanaqahPillText = stringResource(Res.string.guided_muanaqah_pill)
    val saktahPillText = stringResource(Res.string.guided_saktah_pill)
    val sajdahPillText = stringResource(Res.string.guided_sajdah_pill)

    // Pack continuous runs into exact single visual rows using cached canonical 28sp word widths.
    // Keyed on settled `arabicSizeMult` (not live `pinchZoomMult`) so 120fps pinch never thrashes rows.
    val settledFontSizeSp = (scriptBaseSp * arabicSizeMult).coerceIn(
        14f,
        com.quranapp.android.utils.reader.ReaderTextSizeUtils.ARABIC_FONT_MAX_SP,
    )
    val flowAvailableWidthPx = remember(containerMaxWidthPx, density) {
        val maxColPx = minOf(containerMaxWidthPx, with(density) { 920.dp.roundToPx() })
        (maxColPx - with(density) { 28.dp.roundToPx() }).coerceAtLeast(1)
    }
    val listItems: List<GuidedListItem>? = remember(
        rawItems,
        flowAvailableWidthPx,
        settledFontSizeSp,
        effectiveScript,
        atlasBundle,
        isDark,
        config.chunkBoxesEnabled,
        config.chunkGapDp,
        config.transliterationMode,
        config.translationMode,
        config.waqafLevel,
        effectiveFontFeatures,
        activeVectorFontFamily,
        density,
        labelSmallStyle,
        muanaqahPillText,
        saktahPillText,
        sajdahPillText,
    ) {
        val raw = rawItems ?: return@remember null
        val baseMeasureStyle = TextStyle(
            fontFamily = activeVectorFontFamily,
            fontSize = GuidedWordWidthCache.BASE_ARABIC_SP.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = effectiveFontFeatures,
        )
        val arabicCacheKey = listOf(effectiveScript, activeVectorFontFamily, effectiveFontFeatures, isDark, density.density, density.fontScale)
        val labelCacheKey = listOf(labelSmallStyle.fontFamily, density.density, density.fontScale)
        val fontScaleRatio = settledFontSizeSp / GuidedWordWidthCache.BASE_ARABIC_SP
        val fontSizePx = with(density) { settledFontSizeSp.sp.toPx() }
        val iconScale = (settledFontSizeSp / 28f).coerceIn(0.85f, 1.85f)
        val pillScale = 1f + ((settledFontSizeSp - 28f) / 56f).coerceIn(0f, 1f) * 0.45f

        val hasPerChunkTranslit = config.transliterationMode == GuidedTransliterationMode.PER_CHUNK
        val hasPerChunkTransl = config.translationMode == GuidedTranslationMode.PER_CHUNK
        val hasPerChunkSubtext = hasPerChunkTranslit || hasPerChunkTransl
        val effectiveHGapDp = when {
            config.chunkBoxesEnabled -> config.chunkGapDp.dp
            hasPerChunkSubtext -> (config.chunkGapDp * 0.45f).coerceIn(5f, 8f).dp
            else -> (config.chunkGapDp * 0.22f).coerceIn(1.5f, 4f).dp
        }
        val hGapPx = with(density) { effectiveHGapDp.roundToPx() }
        val pillHPaddingPx = with(density) { (if (config.chunkBoxesEnabled) 28.dp else 4.dp).roundToPx() }
        val wordHPaddingPx = with(density) { ((settledFontSizeSp * 0.11f).dp.coerceAtLeast(3.dp) * 2).roundToPx() }
        val interItemGapPx = with(density) { 1.dp.roundToPx() }
        val safetyMarginPx = with(density) { 2.dp.roundToPx() }
        val ayahBadgeWidthPx = ceil(
            fontSizePx * 1.06f * (1595f / 2048f) + with(density) { 10.dp.toPx() }
        ).toInt()

        val label12Style = labelSmallStyle.copy(fontSize = 12.sp)
        val label11Style = labelSmallStyle.copy(fontSize = 11.sp)
        val pillLabelSp = (labelSmallStyle.fontSize.value * pillScale).sp
        val pillBadgeLabelStyle = labelSmallStyle.copy(
            fontSize = pillLabelSp,
            fontWeight = FontWeight.SemiBold,
        )

        fun waqafCueWidthPx(chunk: GuidedChunk): Int {
            return when (chunk.trailingWaqafDisplay) {
                WaqafDisplayStyle.NONE -> 0
                WaqafDisplayStyle.SOLID_STOP -> with(density) {
                    (20f * iconScale + 12f * iconScale.coerceAtMost(1.4f)).dp.roundToPx()
                }
                WaqafDisplayStyle.NO_STOP_FLOW -> with(density) {
                    (20f * iconScale + 8f * iconScale.coerceAtMost(1.4f)).dp.roundToPx()
                }
                WaqafDisplayStyle.OPTIONAL_PREFER_STOP -> with(density) {
                    val inner = (2f * 3.0f + 2.4f + 4.5f + 8.0f + 7f + 12f) * iconScale
                    (inner + 10f * iconScale.coerceAtMost(1.4f)).dp.roundToPx()
                }
                WaqafDisplayStyle.DASHED_OPTIONAL -> with(density) {
                    val inner = (2f * 2.3f + 2.0f + 4.5f + 11.0f + 7f + 12f) * iconScale
                    (inner + 10f * iconScale.coerceAtMost(1.4f)).dp.roundToPx()
                }
                WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE -> with(density) {
                    val inner = (2f * 1.7f + 1.4f + 4.5f + 15.5f + 7f + 12f) * iconScale
                    (inner + 10f * iconScale.coerceAtMost(1.4f)).dp.roundToPx()
                }
                WaqafDisplayStyle.MUANAQAH_PAIR -> {
                    val textW = GuidedWordWidthCache.measureLabel(
                        labelCacheKey, muanaqahPillText, pillBadgeLabelStyle, sharedTextMeasurer,
                    )
                    with(density) { (10f + 31f * pillScale).dp.roundToPx() } + textW
                }
                WaqafDisplayStyle.SAKTAH_BADGE -> {
                    val textW = GuidedWordWidthCache.measureLabel(
                        labelCacheKey, saktahPillText, pillBadgeLabelStyle, sharedTextMeasurer,
                    )
                    with(density) { (10f + 29.4f * pillScale).dp.roundToPx() } + textW
                }
                WaqafDisplayStyle.NATIVE_GLYPH -> {
                    if (chunk.trailingWaqafNative.isBlank()) 0
                    else {
                        val baseW = GuidedWordWidthCache.measureArabicWordAtBase(
                            arabicCacheKey, chunk.trailingWaqafNative, baseMeasureStyle, sharedTextMeasurer,
                        )
                        ceil(baseW * fontScaleRatio).toInt() + with(density) { 4.dp.roundToPx() }
                    }
                }
            }
        }

        val sajdahBadgeWidthPx = lazy(LazyThreadSafetyMode.NONE) {
            val textW = GuidedWordWidthCache.measureLabel(
                labelCacheKey, sajdahPillText, pillBadgeLabelStyle, sharedTextMeasurer,
            )
            with(density) { (6f + 53f * pillScale).dp.roundToPx() } + textW
        }

        fun measureChunkWidthPx(entry: FlowChunkEntry): Int {
            val chunk = entry.chunk
            var rowW = 0
            var itemCount = 0
            for (word in chunk.words) {
                val wordW = when {
                    atlasBundle != null && !word.atlasPlacements.isNullOrEmpty() -> {
                        val totalAdvanceFu = word.atlasPlacements.sumOf { it.xAdvanceFu }
                        ceil(totalAdvanceFu * (fontSizePx / atlasBundle.meta.font.unitsPerEm))
                            .toInt()
                            .coerceAtLeast(1) + wordHPaddingPx
                    }

                    !word.scriptGlyphText.isNullOrEmpty() && word.mushafPageNo > 0 -> {
                        val pageFont = FontResolver.fontFamily(QuranScripts.KFQPC_V2, word.mushafPageNo, isDark)
                        val baseW = if (pageFont != FontFamily.Default) {
                            GuidedWordWidthCache.measureArabicWordAtBase(
                                cacheKey = arabicCacheKey,
                                wordText = word.scriptGlyphText,
                                baseStyle = baseMeasureStyle.copy(fontFamily = pageFont, fontFeatureSettings = null),
                                textMeasurer = sharedTextMeasurer,
                                lookupKey = "p${word.mushafPageNo}:${word.scriptGlyphText}",
                            )
                        } else {
                            GuidedWordWidthCache.measureArabicWordAtBase(
                                cacheKey = arabicCacheKey,
                                wordText = word.displayText,
                                baseStyle = baseMeasureStyle,
                                textMeasurer = sharedTextMeasurer,
                            )
                        }
                        ceil(baseW * fontScaleRatio).toInt() + wordHPaddingPx
                    }

                    else -> {
                        val baseW = GuidedWordWidthCache.measureArabicWordAtBase(
                            cacheKey = arabicCacheKey,
                            wordText = word.displayText,
                            baseStyle = baseMeasureStyle,
                            textMeasurer = sharedTextMeasurer,
                        )
                        ceil(baseW * fontScaleRatio).toInt() + wordHPaddingPx
                    }
                }
                rowW += wordW
                itemCount++
            }
            val waqafW = waqafCueWidthPx(chunk)
            if (waqafW > 0) {
                rowW += waqafW
                itemCount++
            }
            if (chunk.endsVerse) {
                rowW += ayahBadgeWidthPx
                itemCount++
            }
            if (chunk.hasSajdah && config.waqafLevel != WaqafLevel.STANDARD) {
                rowW += sajdahBadgeWidthPx.value
                itemCount++
            }
            if (itemCount > 1) {
                rowW += (itemCount - 1) * interItemGapPx
            }
            var contentW = rowW
            val maxInnerW = (flowAvailableWidthPx - pillHPaddingPx).coerceAtLeast(1)
            if (hasPerChunkTranslit) {
                val tr = entry.transliteration?.takeIf { it.isNotBlank() }
                if (tr != null) {
                    val trW = GuidedWordWidthCache.measureLabel(
                        labelCacheKey, tr, label12Style, sharedTextMeasurer,
                    ).coerceAtMost(maxInnerW)
                    if (trW > contentW) contentW = trW
                }
            }
            if (hasPerChunkTransl) {
                val tl = entry.translation?.takeIf { it.isNotBlank() }
                if (tl != null) {
                    val tlW = GuidedWordWidthCache.measureLabel(
                        labelCacheKey, tl, label11Style, sharedTextMeasurer,
                    ).coerceAtMost(maxInnerW)
                    if (tlW > contentW) contentW = tlW
                }
            }
            return contentW + pillHPaddingPx + safetyMarginPx
        }

        val out = ArrayList<GuidedListItem>(raw.size * 4)
        for (rawItem in raw) {
            when (rawItem) {
                is GuidedRawItem.SurahSeparator -> out.add(GuidedListItem.SurahSeparator(rawItem.surahNo))
                is GuidedRawItem.DivisionMarker -> out.add(
                    GuidedListItem.DivisionMarker(
                        surahNo = rawItem.surahNo,
                        ayahNo = rawItem.ayahNo,
                        juzNo = rawItem.juzNo,
                        hizbNo = rawItem.hizbNo,
                    )
                )
                is GuidedRawItem.AyahBlock -> out.add(rawItem.block)
                is GuidedRawItem.ContinuousRun -> {
                    val flatEntries = ArrayList<FlowChunkEntry>()
                    for (block in rawItem.ayahs) {
                        val totalWords = block.ayah.chunks.sumOf { it.words.size }
                        val totalChunks = block.ayah.chunks.size
                        block.ayah.chunks.forEachIndexed { idx, chunk ->
                            flatEntries.add(
                                FlowChunkEntry(
                                    surahNo = block.ayah.surahNo,
                                    ayahNo = block.ayah.ayahNo,
                                    chunk = chunk,
                                    totalWordsInAyah = totalWords,
                                    transliteration = block.chunkTransliterations.getOrNull(idx)?.takeIf { it.isNotBlank() },
                                    translation = block.chunkTranslations.getOrNull(idx)?.takeIf { it.isNotBlank() },
                                    chunkIndexInAyah = idx + 1,
                                    totalChunksInAyah = totalChunks,
                                )
                            )
                        }
                    }
                    val packedRows = packFlowEntriesIntoLines(
                        entries = flatEntries,
                        availableRowWidthPx = flowAvailableWidthPx,
                        horizontalGapPx = hGapPx,
                        measureChunkWidthPx = ::measureChunkWidthPx,
                    )
                    for (row in packedRows) {
                        out.add(GuidedListItem.FlowGroup(surahNo = rawItem.surahNo, chunks = row))
                    }
                }
            }
        }
        out
    }

    // Pointer focus (Digital Tunjuk Ngaji) state — plain maps/refs avoid snapshot invalidations on scroll.
    val chunkBounds = remember { HashMap<String, Rect>() }
    var activeChunkId by remember { mutableStateOf<String?>(null) }
    var activeHint by remember { mutableStateOf<ChunkHintBanner?>(null) }
    var hintBannerRootTop by remember { mutableStateOf<Float?>(null) }
    val containerRootRef = remember { ContainerRootRef() }

    // Clear stale chunk bounds when content changes
    LaunchedEffect(viewType) {
        chunkBounds.clear()
        activeChunkId = null
        activeHint = null
        hintBannerRootTop = null
    }

    // Beat Pacer (Bouncing Dot / Ketukan Harakat) state — supports Full-Surah flow (metronome or Qari-synced),
    // Single-Chunk loop, Echo Practice ("Listen -> Your turn"), and live Stop Preview.
    var livePacerSpeedPreview by remember { mutableStateOf<Float?>(null) }
    val effectivePacerSpeed = livePacerSpeedPreview ?: PacerTempoPreset.speedFromBeatMs(pacerBeatMs)
    val effectivePacerBeatMs = PacerTempoPreset.beatMsFromSpeed(effectivePacerSpeed)
    val latestPacerBeatMs by rememberUpdatedState(effectivePacerBeatMs)
    val latestPacerTickSound by rememberUpdatedState(pacerTickSoundEnabled)
    val latestPacerHaptic by rememberUpdatedState(pacerHapticEnabled)
    var surahPacerOpen by readerVm.guidedPacerOpen
    var isSurahPacerPlaying by remember { mutableStateOf(false) }
    var practicingChunkId by remember { mutableStateOf<String?>(null) }
    var echoPracticeChunkId by remember { mutableStateOf<String?>(null) }
    var echoPracticePhase by remember { mutableStateOf(EchoPracticePhase.LISTEN) }
    var echoCycleToken by remember { mutableIntStateOf(0) }
    var stopPreviewWordIndex by remember { mutableStateOf<Int?>(null) }
    var pacerCurrentBeat by remember { mutableFloatStateOf(0f) }
    var pacerTimingBySurah by remember { mutableStateOf<Map<Int, ChapterTimingMetadata>>(emptyMap()) }
    val pacerBarRootTopRef = remember { PacerBarTopRef() }
    val pacerRegistry = remember { PacerAnchorRegistry() }

    val isSurahQariSyncActive = surahPacerOpen && pacerSyncAudio
    val isAnyPacerVisible = surahPacerOpen || practicingChunkId != null || echoPracticeChunkId != null
    val isMetronomePacerPlaying = (surahPacerOpen && !pacerSyncAudio && isSurahPacerPlaying) ||
        practicingChunkId != null ||
        (echoPracticeChunkId != null && echoPracticePhase == EchoPracticePhase.YOUR_TURN)
    val isAudioSyncedPacerPlaying = (isSurahQariSyncActive && isAnyPlaying) ||
        (echoPracticeChunkId != null && echoPracticePhase == EchoPracticePhase.LISTEN && chunkAudioPlayer.isPlaying)
    val isAnyPacerPlaying = isMetronomePacerPlaying || isAudioSyncedPacerPlaying

    val allChunksById = remember(rawItems) {
        val map = LinkedHashMap<String, GuidedChunk>()
        rawItems?.forEach { item ->
            when (item) {
                is GuidedRawItem.AyahBlock -> item.block.ayah.chunks.forEach { map[it.id] = it }
                is GuidedRawItem.ContinuousRun -> item.ayahs.forEach { block ->
                    block.ayah.chunks.forEach { map[it.id] = it }
                }
                else -> Unit
            }
        }
        map
    }
    val allChunkIds = remember(allChunksById) { allChunksById.keys.toList() }
    val readerFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (Platform.environment.isDesktop) {
            runCatching { readerFocusRequester.requestFocus() }
        }
    }

    val chunkTextMetaById = remember(rawItems) {
        val map = HashMap<String, Pair<String?, String?>>()
        fun indexBlock(block: GuidedListItem.AyahBlock) {
            block.ayah.chunks.forEachIndexed { idx, chunk ->
                val translit = block.chunkTransliterations.getOrNull(idx)?.takeIf { it.isNotBlank() }
                val transl = block.chunkTranslations.getOrNull(idx)?.takeIf { it.isNotBlank() }
                map[chunk.id] = translit to transl
            }
        }
        rawItems?.forEach { item ->
            when (item) {
                is GuidedRawItem.AyahBlock -> indexBlock(item.block)
                is GuidedRawItem.ContinuousRun -> item.ayahs.forEach(::indexBlock)
                else -> Unit
            }
        }
        map
    }

    val breathRecoveryByChunkId = remember(rawItems) {
        val map = HashMap<String, BreathRecoveryGuidance>()
        fun indexBlock(block: GuidedListItem.AyahBlock) {
            block.ayah.chunks.forEachIndexed { idx, chunk ->
                GuidedReadingEngine.findBreathRecoveryTarget(
                    ayah = block.ayah,
                    currentChunkIndex = idx,
                    chunkTransliterations = block.chunkTransliterations,
                )?.let { map[chunk.id] = it }
            }
        }
        rawItems?.forEach { item ->
            when (item) {
                is GuidedRawItem.AyahBlock -> indexBlock(item.block)
                is GuidedRawItem.ContinuousRun -> item.ayahs.forEach(::indexBlock)
                else -> Unit
            }
        }
        map
    }

    val totalWordsByAyah = remember(rawItems) {
        val out = HashMap<Pair<Int, Int>, Int>()
        rawItems.orEmpty().forEach { item ->
            when (item) {
                is GuidedRawItem.AyahBlock -> {
                    out[item.block.ayah.surahNo to item.block.ayah.ayahNo] =
                        item.block.ayah.chunks.sumOf { it.words.size }
                }
                is GuidedRawItem.ContinuousRun -> {
                    item.ayahs.forEach { block ->
                        out[block.ayah.surahNo to block.ayah.ayahNo] = block.ayah.chunks.sumOf { it.words.size }
                    }
                }
                else -> Unit
            }
        }
        out
    }

    val chunkPositionById = remember(rawItems) {
        val out = HashMap<String, Pair<Int, Int>>()
        fun indexAyah(ayah: GuidedAyah) {
            val total = ayah.chunks.size
            ayah.chunks.forEachIndexed { idx, chunk ->
                out[chunk.id] = (idx + 1) to total
            }
        }
        rawItems.orEmpty().forEach { item ->
            when (item) {
                is GuidedRawItem.AyahBlock -> indexAyah(item.block.ayah)
                is GuidedRawItem.ContinuousRun -> item.ayahs.forEach { indexAyah(it.ayah) }
                else -> Unit
            }
        }
        out
    }

    val activePacerTimeline: PacerTimeline = remember(allChunksById, surahPacerOpen, practicingChunkId, echoPracticeChunkId) {
        val singleChunkId = echoPracticeChunkId ?: practicingChunkId
        when {
            singleChunkId != null -> {
                val chunk = allChunksById[singleChunkId]
                if (chunk != null) {
                    GuidedBeatPacer.buildTimelineForChunk(
                        chunk = chunk,
                        isSingleChunkLoop = echoPracticeChunkId == null,
                    )
                } else PacerTimeline(emptyList(), 0f, emptyMap(), emptyList())
            }
            surahPacerOpen -> {
                GuidedBeatPacer.buildTimelineForChunks(allChunksById.values.toList(), isSingleChunkLoop = false)
            }
            else -> PacerTimeline(emptyList(), 0f, emptyMap(), emptyList())
        }
    }

    val pacerWordBeatRanges = remember(activePacerTimeline, allChunksById) {
        activePacerTimeline.buildWordBeatRanges(allChunksById)
    }

    val currentPacerStep by remember(activePacerTimeline) {
        derivedStateOf {
            if (!isAnyPacerVisible || activePacerTimeline.isEmpty) null
            else activePacerTimeline.stepAtBeat(pacerCurrentBeat)
        }
    }
    val currentPacedChunkId = currentPacerStep?.chunkId

    // Clear Stop Preview whenever focused chunk changes
    LaunchedEffect(activeChunkId) {
        stopPreviewWordIndex = null
    }

    // Reset pacer & echo when switching Surah / Juz / Hizb
    LaunchedEffect(viewType) {
        surahPacerOpen = false
        isSurahPacerPlaying = false
        practicingChunkId = null
        echoPracticeChunkId = null
        stopPreviewWordIndex = null
        pacerCurrentBeat = 0f
        pacerRegistry.clear()
    }

    // Cleanup registry when pacer closes
    LaunchedEffect(isAnyPacerVisible) {
        if (!isAnyPacerVisible) {
            pacerRegistry.clear()
        }
    }

    // Load per-word reciter timing metadata when Audio-Synced Full-Surah Pacer is open
    LaunchedEffect(isSurahQariSyncActive, viewType, playingVerse.chapterNo, currentPacedChunkId) {
        if (!isSurahQariSyncActive) return@LaunchedEffect
        val surahsNeeded = buildSet {
            if (playingVerse.isValid) add(playingVerse.chapterNo)
            currentPacedChunkId?.let { allChunksById[it]?.surahNo }?.let { add(it) }
            (viewType as? ReaderViewType.Chapter)?.chapterNo?.let { add(it) }
        }
        val settings = playerState.controller.state.value.settings
        for (surahNo in surahsNeeded) {
            if (surahNo in pacerTimingBySurah) continue
            val timing = chunkAudioPlayer.resolveChapterTrack(surahNo, settings)?.timingMetadata
            if (timing != null) {
                pacerTimingBySurah = pacerTimingBySurah + (surahNo to timing)
            }
        }
    }

    // Helper: seek or start Qari playback at a specific chunk when Qari Sync is active
    fun seekQariToChunk(chunk: GuidedChunk) {
        val targetVerse = ChapterVersePair(chunk.surahNo, chunk.ayahNo)
        val timing = pacerTimingBySurah[chunk.surahNo]?.getVerseTiming(chunk.ayahNo)
        val startWord = chunk.words.firstOrNull()?.wordIndexInAyah ?: 0
        val endWord = chunk.words.lastOrNull()?.wordIndexInAyah ?: startWord
        val totalWords = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: (endWord + 1)
        val chunkRange = if (timing != null) {
            GuidedChunkAudioPlayer.resolveSegmentBounds(
                segments = timing.getWordSegments(),
                verseStartMs = timing.startMs,
                verseEndMs = timing.endMs,
                startWordIdx = startWord,
                endWordIdx = endWord,
                totalWordsInAyah = totalWords,
                surahNo = chunk.surahNo,
                ayahNo = chunk.ayahNo,
            )
        } else null

        if (playingVerse == targetVerse && timing != null && chunkRange != null) {
            val dur = playerState.controller.durationMs
            val verseDur = (timing.endMs - timing.startMs).coerceAtLeast(0L)
            val isVerseClipped = dur > 0L && verseDur > 0L && dur <= verseDur + 1_500L
            val seekTarget = if (isVerseClipped) {
                (chunkRange.first - timing.startMs).coerceAtLeast(0L)
            } else {
                chunkRange.first
            }
            playerState.controller.seekTo(seekTarget)
            if (!isAnyPlaying) {
                playerState.controller.resume()
            }
        } else {
            playerState.controller.start(targetVerse)
        }
    }

    // When Full-Surah Pacer opens, start from focused chunk (if visible) or first visible chunk and begin playing
    LaunchedEffect(surahPacerOpen) {
        if (surahPacerOpen) {
            practicingChunkId = null
            echoPracticeChunkId = null
            stopPreviewWordIndex = null
            chunkAudioPlayer.stop()
            activeHint = null
            hintBannerRootTop = null
            val viewportTop = containerRootRef.top + 16f
            val bottomInsetPx = with(density) { bottomContentInset.toPx() }
            val viewportBottom = pacerBarRootTopRef.top
                ?: if (containerRootRef.height > 0f) containerRootRef.top + containerRootRef.height - bottomInsetPx
                else containerRootRef.top + with(density) { 480.dp.toPx() }
            fun isChunkOnScreen(id: String): Boolean {
                val rect = chunkBounds[id] ?: return false
                return rect.bottom > viewportTop && rect.top < viewportBottom
            }
            val startChunkId = activeChunkId?.takeIf(::isChunkOnScreen)
                ?: allChunksById.keys.firstOrNull(::isChunkOnScreen)
                ?: activeChunkId
                ?: allChunksById.keys.firstOrNull()
            val fullTimeline = GuidedBeatPacer.buildTimelineForChunks(allChunksById.values.toList(), isSingleChunkLoop = false)
            pacerCurrentBeat = startChunkId?.let { fullTimeline.chunkStartBeats[it] } ?: 0f
            if (pacerSyncAudio) {
                isSurahPacerPlaying = false
                val startChunk = startChunkId?.let { allChunksById[it] }
                if (startChunk != null) {
                    seekQariToChunk(startChunk)
                }
            } else {
                isSurahPacerPlaying = true
            }
        } else {
            isSurahPacerPlaying = false
            pacerBarRootTopRef.top = null
        }
    }

    // Echo Practice ("Listen -> Your turn") state machine
    LaunchedEffect(echoPracticeChunkId, echoPracticePhase, echoCycleToken) {
        val echoId = echoPracticeChunkId ?: return@LaunchedEffect
        val chunk = allChunksById[echoId] ?: run {
            echoPracticeChunkId = null
            return@LaunchedEffect
        }
        if (echoPracticePhase == EchoPracticePhase.LISTEN) {
            if (isAnyPlaying) {
                playerState.controller.pause()
            }
            pacerCurrentBeat = 0f
            val seqBefore = chunkAudioPlayer.completedChunkSeq
            val startWord = chunk.words.firstOrNull()?.wordIndexInAyah ?: 0
            val endWord = chunk.words.lastOrNull()?.wordIndexInAyah ?: startWord
            val totalWords = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: (endWord + 1)
            val started = chunkAudioPlayer.playChunk(
                chunkId = echoId,
                surahNo = chunk.surahNo,
                ayahNo = chunk.ayahNo,
                startWordIdx = startWord,
                endWordIdx = endWord,
                totalWordsInAyah = totalWords,
                settings = playerState.controller.state.value.settings,
                toggleIfSame = false,
            )
            if (!started) {
                echoAudioErrorReason = chunkAudioPlayer.lastFailureReason
                    ?: ChunkAudioFailureReason.OFFLINE_OR_NOT_DOWNLOADED
                echoPracticeChunkId = null
                return@LaunchedEffect
            }
            echoAudioErrorReason = null
            // Wait for Qari chunk audio to finish naturally
            snapshotFlow { chunkAudioPlayer.completedChunkSeq }.first { it > seqBefore }
            // Calm breath gap before switching to the user's turn
            delay(450L)
            if (echoPracticeChunkId == echoId) {
                pacerCurrentBeat = 0f
                echoPracticePhase = EchoPracticePhase.YOUR_TURN
            }
        }
    }

    // Pre-warm audio buffers & output latency probe as soon as the pacer opens so beat 1 is crisp.
    LaunchedEffect(isAnyPacerVisible) {
        if (isAnyPacerVisible) {
            PacerBeatSound.warmUp()
        }
    }

    // 60fps Audio-Synced Pacer clock: rides live Qari word timings (for both Qari-Sync Full-Surah Pacer
    // and Echo Practice LISTEN phase) so the bouncing dot follows the Qari's real cadence & Madd stretches.
    LaunchedEffect(
        isAudioSyncedPacerPlaying,
        isSurahQariSyncActive,
        echoPracticeChunkId,
        echoPracticePhase,
        activePacerTimeline,
        pacerTimingBySurah,
    ) {
        if (!isAudioSyncedPacerPlaying || activePacerTimeline.isEmpty) return@LaunchedEffect
        val total = activePacerTimeline.totalBeats.coerceAtLeast(0.1f)
        var lastAudioSyncHapticKey = -1L
        while (true) {
            withFrameNanos {
                val targetBeat: Float? = if (echoPracticeChunkId != null && echoPracticePhase == EchoPracticePhase.LISTEN) {
                    val vt = chunkAudioPlayer.activeVerseTiming
                    if (vt != null && chunkAudioPlayer.activeTotalWordsInAyah > 0) {
                        computeAudioSyncedBeat(
                            chapterPositionMs = chunkAudioPlayer.currentChapterPositionMs(),
                            verseTiming = vt,
                            surahNo = chunkAudioPlayer.activeSurahNo,
                            ayahNo = chunkAudioPlayer.activeAyahNo,
                            totalMsiWords = chunkAudioPlayer.activeTotalWordsInAyah,
                            wordBeatRanges = pacerWordBeatRanges,
                        )
                    } else null
                } else if (isSurahQariSyncActive) {
                    val v = playerState.playingVerseState.value
                    val vt = if (v.isValid) pacerTimingBySurah[v.chapterNo]?.getVerseTiming(v.verseNo) else null
                    val totalWords = if (v.isValid) totalWordsByAyah[v.chapterNo to v.verseNo] ?: 0 else 0
                    if (vt != null && totalWords > 0) {
                        val chapterMs = normalizeChapterPositionMs(
                            rawPositionMs = playerState.controller.currentPositionMs,
                            playerDurationMs = playerState.controller.durationMs,
                            verseTiming = vt,
                        )
                        computeAudioSyncedBeat(
                            chapterPositionMs = chapterMs,
                            verseTiming = vt,
                            surahNo = v.chapterNo,
                            ayahNo = v.verseNo,
                            totalMsiWords = totalWords,
                            wordBeatRanges = pacerWordBeatRanges,
                        )
                    } else if (v.isValid && totalWords > 0) {
                        val wIdx = mapReciterWordIndexToMsiWord(
                            reciterWordIndex = playerState.playingWordIndexState.value,
                            totalMsiWords = totalWords,
                        )
                        pacerWordBeatRanges[Triple(v.chapterNo, v.verseNo, wIdx)]?.first
                    } else null
                } else null

                if (targetBeat != null) {
                    val clamped = targetBeat.coerceIn(0f, (total - 0.001f).coerceAtLeast(0f))
                    val diff = clamped - pacerCurrentBeat
                    // Smooth out audio clock jitter within a word while snapping immediately on seeks/verse jumps
                    pacerCurrentBeat = if (abs(diff) > 3.5f || abs(diff) < 0.01f) {
                        clamped
                    } else {
                        pacerCurrentBeat + diff * 0.42f
                    }
                    if (latestPacerHaptic) {
                        val hIdx = activePacerTimeline.stepIndexAtBeat(pacerCurrentBeat)
                        val hStep = activePacerTimeline.steps.getOrNull(hIdx)
                        if (hStep != null &&
                            hStep.kind != PacerBeatKind.STOP_PAUSE &&
                            hStep.kind != PacerBeatKind.SAKTAH_PAUSE
                        ) {
                            val subBeat = if (hStep.bounceCount > 1) {
                                val frac = ((pacerCurrentBeat - hStep.startBeat) / hStep.beats.coerceAtLeast(0.01f))
                                    .coerceIn(0f, 0.9999f)
                                kotlin.math.floor(frac * hStep.bounceCount).toInt()
                            } else 0
                            val hKey = (hIdx.toLong() shl 8) or subBeat.toLong()
                            if (hKey != lastAudioSyncHapticKey) {
                                lastAudioSyncHapticKey = hKey
                                val isAccent = subBeat == 0 && (
                                    hStep.kind == PacerBeatKind.MADD_2 ||
                                        hStep.kind == PacerBeatKind.MADD_4 ||
                                        hStep.kind == PacerBeatKind.MADD_6 ||
                                        hStep.kind == PacerBeatKind.GHUNNAH ||
                                        hStep.kind == PacerBeatKind.QALQALAH
                                )
                                PacerBeatSound.playHaptic(accent = isAccent)
                            }
                        } else {
                            lastAudioSyncHapticKey = -1L
                        }
                    } else {
                        lastAudioSyncHapticKey = -1L
                    }
                }
            }
        }
    }

    // 60fps monotonic clock driving the Metronome Beat Pacer + latency-compensated wooden beat tick sound
    LaunchedEffect(isMetronomePacerPlaying, activePacerTimeline, practicingChunkId, echoPracticeChunkId, echoPracticePhase) {
        if (!isMetronomePacerPlaying || activePacerTimeline.isEmpty) return@LaunchedEffect
        PacerBeatSound.warmUp()
        val isLoopingChunk = practicingChunkId != null
        val isEchoYourTurn = echoPracticeChunkId != null && echoPracticePhase == EchoPracticePhase.YOUR_TURN
        val total = activePacerTimeline.totalBeats.coerceAtLeast(0.1f)
        var lastFrameNanos = 0L
        var lastTickKey = -1L
        var lastHapticKey = -1L
        var finishedEchoTurn = false
        while (!finishedEchoTurn) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaMs = ((frameNanos - lastFrameNanos) / 1_000_000f).coerceIn(0f, 100f)
                    val deltaBeats = deltaMs / latestPacerBeatMs.coerceAtLeast(100).toFloat()
                    val nextBeat = pacerCurrentBeat + deltaBeats
                    if (nextBeat >= total) {
                        when {
                            isEchoYourTurn -> {
                                pacerCurrentBeat = (total - 0.001f).coerceAtLeast(0f)
                                lastTickKey = -1L
                                lastHapticKey = -1L
                                finishedEchoTurn = true
                            }
                            isLoopingChunk -> {
                                pacerCurrentBeat = nextBeat % total
                                lastTickKey = -1L
                                lastHapticKey = -1L
                            }
                            else -> {
                                pacerCurrentBeat = 0f
                                isSurahPacerPlaying = false
                                lastTickKey = -1L
                                lastHapticKey = -1L
                            }
                        }
                    } else {
                        pacerCurrentBeat = nextBeat
                    }
                }
                if (!finishedEchoTurn && latestPacerTickSound && (isLoopingChunk || isEchoYourTurn || isSurahPacerPlaying)) {
                    val audioBeat = computePacerAudioBeat(
                        visualBeat = pacerCurrentBeat,
                        totalBeats = total,
                        beatMs = latestPacerBeatMs,
                        latencyMs = PacerBeatSound.estimatedOutputLatencyMs(),
                        isLooping = isLoopingChunk,
                    )
                    val stepIdx = if (audioBeat != null) activePacerTimeline.stepIndexAtBeat(audioBeat) else -1
                    val step = activePacerTimeline.steps.getOrNull(stepIdx)
                    if (audioBeat != null &&
                        step != null &&
                        step.kind != PacerBeatKind.STOP_PAUSE &&
                        step.kind != PacerBeatKind.SAKTAH_PAUSE
                    ) {
                        val subBeat = if (step.bounceCount > 1) {
                            val frac = ((audioBeat - step.startBeat) / step.beats.coerceAtLeast(0.01f))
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
                // Silent tactile haptic pulse lands directly on the visual beat (near-zero haptic latency)
                if (!finishedEchoTurn && latestPacerHaptic && (isLoopingChunk || isEchoYourTurn || isSurahPacerPlaying)) {
                    val hStepIdx = activePacerTimeline.stepIndexAtBeat(pacerCurrentBeat)
                    val hStep = activePacerTimeline.steps.getOrNull(hStepIdx)
                    if (hStep != null &&
                        hStep.kind != PacerBeatKind.STOP_PAUSE &&
                        hStep.kind != PacerBeatKind.SAKTAH_PAUSE
                    ) {
                        val subBeat = if (hStep.bounceCount > 1) {
                            val frac = ((pacerCurrentBeat - hStep.startBeat) / hStep.beats.coerceAtLeast(0.01f))
                                .coerceIn(0f, 0.9999f)
                            kotlin.math.floor(frac * hStep.bounceCount).toInt()
                        } else {
                            0
                        }
                        val hKey = (hStepIdx.toLong() shl 8) or subBeat.toLong()
                        if (hKey != lastHapticKey) {
                            lastHapticKey = hKey
                            val isAccent = subBeat == 0 && (
                                hStep.kind == PacerBeatKind.MADD_2 ||
                                    hStep.kind == PacerBeatKind.MADD_4 ||
                                    hStep.kind == PacerBeatKind.MADD_6 ||
                                    hStep.kind == PacerBeatKind.GHUNNAH ||
                                    hStep.kind == PacerBeatKind.QALQALAH
                            )
                            PacerBeatSound.playHaptic(accent = isAccent)
                        }
                    } else {
                        lastHapticKey = -1L
                    }
                } else {
                    lastHapticKey = -1L
                }
                lastFrameNanos = frameNanos
            }
        }
        if (finishedEchoTurn && echoPracticeChunkId != null) {
            delay(350L)
            if (echoPracticeChunkId != null) {
                echoPracticePhase = EchoPracticePhase.LISTEN
                echoCycleToken++
            }
        }
    }

    // Smoothly auto-scroll LazyColumn in Full-Surah Pacer mode so the active phrase stays comfortably in view
    LaunchedEffect(currentPacedChunkId, surahPacerOpen, isAnyPacerPlaying) {
        if (!surahPacerOpen || !isAnyPacerPlaying) return@LaunchedEffect
        val targetChunkId = currentPacedChunkId ?: return@LaunchedEffect
        val loaded = listItems ?: return@LaunchedEffect
        val clearanceBottom = with(density) { 44.dp.toPx() }
        val clearanceTop = with(density) { 18.dp.toPx() }

        var chunkRect = chunkBounds[targetChunkId]
        if (chunkRect == null) {
            val idx = loaded.indexOfFirst { item ->
                when (item) {
                    is GuidedListItem.AyahBlock -> item.ayah.chunks.any { it.id == targetChunkId }
                    is GuidedListItem.FlowGroup -> item.chunks.any { it.chunk.id == targetChunkId }
                    else -> false
                }
            }
            if (idx >= 0) {
                listState.animateScrollToItem(idx)
                withFrameNanos {}
                withFrameNanos {}
                chunkRect = chunkBounds[targetChunkId]
            }
        }
        val resolvedRect = chunkRect ?: return@LaunchedEffect
        val bottomInsetPx = with(density) { bottomContentInset.toPx() }
        val bottomGuard = pacerBarRootTopRef.top
            ?: if (containerRootRef.height > 0f) containerRootRef.top + containerRootRef.height - bottomInsetPx - with(density) { 160.dp.toPx() }
            else containerRootRef.top + with(density) { 420.dp.toPx() }

        if (resolvedRect.bottom + clearanceBottom > bottomGuard) {
            val scrollDelta = (resolvedRect.top - (containerRootRef.top + with(density) { 120.dp.toPx() }))
                .coerceAtLeast(resolvedRect.bottom + clearanceBottom - bottomGuard)
            if (scrollDelta > 4f) {
                listState.animateScrollBy(scrollDelta)
            }
        } else if (resolvedRect.top < containerRootRef.top + clearanceTop) {
            listState.animateScrollBy(resolvedRect.top - (containerRootRef.top + with(density) { 80.dp.toPx() }))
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
    LaunchedEffect(activeChunkId, rawItems) {
        val currentId = activeChunkId ?: return@LaunchedEffect
        if (activeHint == null) return@LaunchedEffect
        val loadedRaw = rawItems ?: return@LaunchedEffect
        val allBlocks = loadedRaw.asSequence().flatMap { item ->
            when (item) {
                is GuidedRawItem.AyahBlock -> sequenceOf(item.block)
                is GuidedRawItem.ContinuousRun -> item.ayahs.asSequence()
                else -> emptySequence()
            }
        }
        for (block in allBlocks) {
            val idx = block.ayah.chunks.indexOfFirst { it.id == currentId }
            if (idx >= 0) {
                val chunk = block.ayah.chunks[idx]
                val showTranslitInHint = config.transliterationMode == GuidedTransliterationMode.ON_FOCUS ||
                    config.transliterationMode == GuidedTransliterationMode.PER_AYAH
                val showTranslInHint = config.translationMode == GuidedTranslationMode.ON_FOCUS ||
                    config.translationMode == GuidedTranslationMode.PER_AYAH
                val translit = block.chunkTransliterations.getOrNull(idx)
                    ?.takeIf { it.isNotBlank() && showTranslitInHint }
                val transl = block.chunkTranslations.getOrNull(idx)
                    ?.takeIf { it.isNotBlank() && showTranslInHint }
                activeHint = buildChunkHintBanner(
                    chunk = chunk,
                    totalWordsInAyah = block.ayah.chunks.sumOf { it.words.size },
                    chunkIndexInAyah = idx + 1,
                    totalChunksInAyah = block.ayah.chunks.size,
                    transliterationRaw = translit,
                    translationText = transl,
                    isIndonesian = isIndonesian,
                    breathRecovery = breathRecoveryByChunkId[chunk.id],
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

    LaunchedEffect(listState, listItems) {
        val loaded = listItems ?: return@LaunchedEffect
        listState.onScrollIdle(isNavigating = isNavigating) {
            for (visibleItem in listState.layoutInfo.visibleItemsInfo) {
                when (val item = loaded.getOrNull(visibleItem.index)) {
                    is GuidedListItem.AyahBlock -> {
                        readerVm.updateLastKnownVerse(
                            ChapterVersePair(item.ayah.surahNo, item.ayah.ayahNo)
                        )
                        break
                    }

                    is GuidedListItem.FlowGroup -> {
                        val visibleEntry = item.chunks.firstOrNull { entry ->
                            val rect = chunkBounds[entry.chunk.id]
                            rect != null && rect.bottom > containerRootRef.top + 8f
                        } ?: item.chunks.firstOrNull()
                        if (visibleEntry != null) {
                            readerVm.updateLastKnownVerse(
                                ChapterVersePair(visibleEntry.surahNo, visibleEntry.ayahNo)
                            )
                            break
                        }
                    }

                    else -> continue
                }
            }
        }
    }

    LaunchedEffect(navigateToVerse, listItems) {
        val (chapterNo, verseNo) = navigateToVerse ?: return@LaunchedEffect
        val loaded = listItems ?: return@LaunchedEffect
        val idx = loaded.indexOfFirst { item ->
            when (item) {
                is GuidedListItem.AyahBlock ->
                    item.ayah.surahNo == chapterNo && item.ayah.ayahNo == verseNo
                is GuidedListItem.FlowGroup ->
                    item.chunks.any { it.surahNo == chapterNo && it.ayahNo == verseNo }
                else -> false
            }
        }
        if (idx >= 0) {
            val targetItem = loaded[idx]
            val isFirstAyahInItem = when (targetItem) {
                is GuidedListItem.AyahBlock -> true
                is GuidedListItem.FlowGroup ->
                    targetItem.chunks.firstOrNull()?.let {
                        it.surahNo == chapterNo && it.ayahNo == verseNo && it.chunkIndexInAyah == 1
                    } == true
                else -> false
            }
            val targetLazyIndex = if (
                isFirstAyahInItem &&
                idx > 0 &&
                (loaded[idx - 1] is GuidedListItem.SurahSeparator || loaded[idx - 1] is GuidedListItem.DivisionMarker)
            ) {
                idx - 1
            } else idx

            // Wait until LazyColumn is attached and has at least targetLazyIndex + 1 items
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > targetLazyIndex }
            listState.scrollToItem(targetLazyIndex)

            // Refine scroll to the exact chunk if the target verse starts inside a wrapped FlowGroup
            // (skip when we intentionally aligned to a preceding SurahSeparator or Juz/Hizb DivisionMarker).
            if (targetItem is GuidedListItem.FlowGroup && targetLazyIndex == idx) {
                withFrameNanos {}
                withFrameNanos {}
                val firstChunkId = targetItem.chunks
                    .firstOrNull { it.surahNo == chapterNo && it.ayahNo == verseNo }
                    ?.chunk?.id
                val chunkRect = firstChunkId?.let { chunkBounds[it] }
                if (chunkRect != null) {
                    val desiredTop = containerRootRef.top + with(density) { 16.dp.toPx() }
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
    val onVersePlay = LocalOnVersePlay.current
    val autoScrollSpeed by readerVm.autoScrollSpeed
    val playerVerseSync by readerVm.playerVerseSync
    // Guard against jumping to a previously-playing verse while an async StartCommand is in flight
    var pendingPlayVerse by remember { mutableStateOf<ChapterVersePair?>(null) }

    suspend fun scrollVerseToTop(
        loaded: List<GuidedListItem>,
        verse: ChapterVersePair,
        keepChunkVisibleId: String? = null,
    ) {
        val idx = loaded.indexOfFirst { item ->
            when (item) {
                is GuidedListItem.AyahBlock ->
                    item.ayah.surahNo == verse.chapterNo && item.ayah.ayahNo == verse.verseNo
                is GuidedListItem.FlowGroup ->
                    item.chunks.any { it.surahNo == verse.chapterNo && it.ayahNo == verse.verseNo }
                else -> false
            }
        }
        if (idx < 0) return

        val targetItem = loaded[idx]
        val firstChunkId = when (targetItem) {
            is GuidedListItem.AyahBlock -> targetItem.ayah.chunks.firstOrNull()?.id
            is GuidedListItem.FlowGroup -> targetItem.chunks
                .firstOrNull { it.surahNo == verse.chapterNo && it.ayahNo == verse.verseNo }
                ?.chunk?.id
            else -> null
        }
        val isItemVisible = listState.layoutInfo.visibleItemsInfo.any { it.index == idx }

        if (!isItemVisible || firstChunkId == null || chunkBounds[firstChunkId] == null) {
            listState.animateScrollToItem(idx)
            withFrameNanos {}
            withFrameNanos {}
        }

        val firstRect = firstChunkId?.let { chunkBounds[it] } ?: return
        val desiredTop = containerRootRef.top + with(density) { 16.dp.toPx() }
        var delta = firstRect.top - desiredTop

        // If a focused chunk inside this same (possibly long) verse would end up covered by the
        // Focus Info Box after aligning the verse start to the top, keep the focused chunk visible.
        val focusedBelongsToVerse = keepChunkVisibleId != null &&
            allChunksById[keepChunkVisibleId]?.let {
                it.surahNo == verse.chapterNo && it.ayahNo == verse.verseNo
            } == true
        if (focusedBelongsToVerse) {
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

    LaunchedEffect(listState, autoScrollSpeed, playerVerseSync, listItems, playerState) {
        val loaded = listItems ?: return@LaunchedEffect
        if (autoScrollSpeed != null || !playerVerseSync) return@LaunchedEffect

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
                        item.chunks.any {
                            it.surahNo == playingVerse.chapterNo &&
                                    it.ayahNo == playingVerse.verseNo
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
        return@BoxWithConstraints
    }

    val pointerTrackingModifier = Modifier
        .onGloballyPositioned { coords ->
            if (!coords.isAttached) return@onGloballyPositioned
            val pos = coords.positionInRoot()
            containerRootRef.left = pos.x
            containerRootRef.top = pos.y
            containerRootRef.height = coords.size.height.toFloat()
        }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val changes = event.changes

                    // Stylus / Pen native hover tracking (no contact required)
                    val stylusHover = changes.firstOrNull {
                        it.type == PointerType.Stylus && !it.pressed
                    }
                    if (stylusHover != null && (event.type == PointerEventType.Move || event.type == PointerEventType.Enter)) {
                        val rootX = containerRootRef.left + stylusHover.position.x
                        val rootY = containerRootRef.top + stylusHover.position.y
                        val hit = findNearestChunk(chunkBounds, rootX, rootY)
                        if (hit != activeChunkId) {
                            activeChunkId = hit
                        }
                        continue
                    }
                    if (event.type == PointerEventType.Exit &&
                        changes.any { it.type == PointerType.Stylus } &&
                        activeHint == null
                    ) {
                        activeChunkId = null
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
                            currentScale = (currentScale * zoom).coerceIn(
                                com.quranapp.android.utils.reader.ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MIN,
                                com.quranapp.android.utils.reader.ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MAX,
                            )
                            pinchZoomMult = currentScale
                            event.changes.forEach { it.consume() }
                        }
                    } else if (isPinching) {
                        val finalScale = ((currentScale * 20f).roundToInt() / 20f).coerceIn(
                            com.quranapp.android.utils.reader.ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MIN,
                            com.quranapp.android.utils.reader.ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MAX,
                        )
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
                                containerRootRef.left + c.position.x,
                                containerRootRef.top + c.position.y,
                            )
                            val hitChunk = chunkBounds.values.any { it.contains(rootPoint) }
                            val hitDock = hintBannerRootTop?.let { rootPoint.y >= it } == true
                            if (!hitChunk && !hitDock && (activeChunkId != null || activeHint != null || practicingChunkId != null || echoPracticeChunkId != null)) {
                                chunkAudioPlayer.stop()
                                activeChunkId = null
                                activeHint = null
                                practicingChunkId = null
                                echoPracticeChunkId = null
                                stopPreviewWordIndex = null
                            }
                        }
                        tapDownPos = null
                        tapMoved = false
                    }
                }
            }
        }

    val highlightState = LocalTransientVerseHighlight.current
    val verseActions = com.quranapp.android.utils.reader.LocalVerseActions.current
    val mainRecitation by readerVm.mainRecitation.collectAsStateWithLifecycle()
    val lastRecitationVerse = remember(mainRecitation) {
        mainRecitation?.let { ChapterVersePair(it.chapterNo, it.fromVerseNo) }
    }
    val allBookmarks by readerVm.userRepository.getBookmarksFlow()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val bookmarkedVersePairs = remember(allBookmarks) {
        allBookmarks.mapNotNull { b ->
            if (b.fromVerseNo == b.toVerseNo) ChapterVersePair(b.chapterNo, b.fromVerseNo) else null
        }.toHashSet()
    }
    val recitationVm = appViewModel<RecitationPlayerViewModel>()
    val isRecitationLoading by recitationVm.isLoading.collectAsStateWithLifecycle()
    // Hold the last valid word index during brief inter-word silence gaps so per-word spotlight never flickers
    var heldPlayingWordIndex by remember(playingVerse, isAnyPlaying) { mutableStateOf(-1) }
    LaunchedEffect(rawPlayingWordIndex, isAnyPlaying, playingVerse) {
        if (!isAnyPlaying) {
            heldPlayingWordIndex = -1
        } else if (rawPlayingWordIndex >= 0) {
            heldPlayingWordIndex = rawPlayingWordIndex
        }
    }
    val effectivePlayingWordIndex = if (rawPlayingWordIndex >= 0) rawPlayingWordIndex else heldPlayingWordIndex
    val isVerseAudioActive = isAnyPlaying || isRecitationLoading
    var audioDockVisible by rememberSaveable { mutableStateOf(isVerseAudioActive) }
    LaunchedEffect(isVerseAudioActive) {
        if (isVerseAudioActive) {
            audioDockVisible = true
        }
    }
    val pageBackgroundColor = when {
        isDark -> colorScheme.background
        config.chunkBoxesEnabled -> Color(0xFFFAF9F6)
        else -> Color.White
    }

    val effectiveActiveChunkId = when {
        echoPracticeChunkId != null -> echoPracticeChunkId
        practicingChunkId != null -> practicingChunkId
        surahPacerOpen -> currentPacedChunkId
        else -> activeChunkId
    }

    val pacerPillTopPadding by animateDpAsState(
        if (isAnyPacerVisible) {
            (22f + (baseFontSizeSp - 28f).coerceAtLeast(0f) * 0.28f).dp
        } else {
            4.dp
        }
    )

    fun dismissFocusAndPractice() {
        chunkAudioPlayer.stop()
        activeHint = null
        activeChunkId = null
        practicingChunkId = null
        echoPracticeChunkId = null
        stopPreviewWordIndex = null
        if (!audioDockVisible) {
            hintBannerRootTop = null
        }
    }

    fun closeSurahPacer() {
        if (pacerSyncAudio && isAnyPlaying) {
            playerState.controller.pause()
        }
        surahPacerOpen = false
        isSurahPacerPlaying = false
    }

    fun toggleSurahPacerPlay() {
        if (pacerSyncAudio) {
            if (isAnyPlaying) {
                playerState.controller.pause()
            } else {
                val targetChunk = (currentPacedChunkId ?: activePacerTimeline.chunkOrder.firstOrNull())
                    ?.let { allChunksById[it] }
                if (targetChunk != null) {
                    seekQariToChunk(targetChunk)
                } else {
                    playerState.controller.playPause()
                }
            }
        } else {
            if (!isSurahPacerPlaying && activePacerTimeline.totalBeats > 0f && pacerCurrentBeat >= activePacerTimeline.totalBeats) {
                pacerCurrentBeat = 0f
            }
            isSurahPacerPlaying = !isSurahPacerPlaying
        }
    }

    fun stepSurahPacer(forward: Boolean) {
        val currentId = currentPacedChunkId ?: activePacerTimeline.chunkOrder.firstOrNull() ?: return
        val beat = if (forward) {
            activePacerTimeline.nextChunkStartBeat(currentId)
        } else {
            activePacerTimeline.prevChunkStartBeat(currentId, pacerCurrentBeat)
        } ?: return
        pacerCurrentBeat = beat
        if (pacerSyncAudio) {
            val targetId = activePacerTimeline.stepAtBeat(beat)?.chunkId
            targetId?.let { allChunksById[it] }?.let(::seekQariToChunk)
        }
    }

    fun togglePlayPhrase(hint: ChunkHintBanner) {
        if (echoPracticeChunkId != null) {
            echoPracticeChunkId = null
        }
        val isPlayingThisChunk = chunkAudioPlayer.activeChunkId == hint.chunkId &&
            (chunkAudioPlayer.isPlaying || chunkAudioPlayer.isLoading)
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
                        keepChunkVisibleId = hint.chunkId,
                    )
                } else {
                    pendingPlayVerse = hint.verse
                    onVersePlay?.invoke()
                    playerState.controller.start(hint.verse)
                }
            }
        }
    }

    fun showChunkHint(
        chunk: GuidedChunk,
        chunkTranslit: String?,
        chunkTransl: String?,
    ) {
        activeChunkId = chunk.id
        echoAudioErrorReason = null
        if (practicingChunkId != null) {
            practicingChunkId = chunk.id
            pacerCurrentBeat = 0f
        }
        val showTranslitInHint = config.transliterationMode == GuidedTransliterationMode.ON_FOCUS ||
            config.transliterationMode == GuidedTransliterationMode.PER_AYAH
        val showTranslInHint = config.translationMode == GuidedTranslationMode.ON_FOCUS ||
            config.translationMode == GuidedTranslationMode.PER_AYAH
        val (chunkIdxInAyah, totalChunksInAyah) = chunkPositionById[chunk.id] ?: (1 to 1)
        activeHint = buildChunkHintBanner(
            chunk = chunk,
            totalWordsInAyah = totalWordsByAyah[chunk.surahNo to chunk.ayahNo] ?: 0,
            chunkIndexInAyah = chunkIdxInAyah,
            totalChunksInAyah = totalChunksInAyah,
            transliterationRaw = chunkTranslit?.takeIf { showTranslitInHint },
            translationText = chunkTransl?.takeIf { showTranslInHint },
            isIndonesian = isIndonesian,
            breathRecovery = breathRecoveryByChunkId[chunk.id],
        )
    }

    fun stepFocusedChunk(delta: Int) {
        val currentId = activeHint?.chunkId ?: activeChunkId ?: return
        val currentIdx = allChunkIds.indexOf(currentId)
        if (currentIdx < 0) return
        val nextIdx = (currentIdx + delta).coerceIn(0, allChunkIds.lastIndex)
        if (nextIdx == currentIdx) return
        val targetId = allChunkIds[nextIdx]
        val targetChunk = allChunksById[targetId] ?: return
        chunkAudioPlayer.stop()
        echoPracticeChunkId = null
        stopPreviewWordIndex = null
        val meta = chunkTextMetaById[targetId]
        showChunkHint(targetChunk, meta?.first, meta?.second)
        scope.launch {
            var rect = chunkBounds[targetId]
            if (rect == null) {
                val itemIdx = loadedItems.indexOfFirst { item ->
                    when (item) {
                        is GuidedListItem.AyahBlock -> item.ayah.chunks.any { it.id == targetId }
                        is GuidedListItem.FlowGroup -> item.chunks.any { it.chunk.id == targetId }
                        else -> false
                    }
                }
                if (itemIdx >= 0) {
                    listState.animateScrollToItem(itemIdx)
                    withFrameNanos {}
                    withFrameNanos {}
                    rect = chunkBounds[targetId]
                }
            }
            if (rect != null) {
                val topClearance = containerRootRef.top + with(density) { 18.dp.toPx() }
                if (rect.top < topClearance) {
                    listState.animateScrollBy(rect.top - (containerRootRef.top + with(density) { 80.dp.toPx() }))
                }
            }
        }
    }

    fun handleChunkTap(
        chunk: GuidedChunk,
        chunkTranslit: String?,
        chunkTransl: String?,
    ) {
        if (Platform.environment.isDesktop) {
            runCatching { readerFocusRequester.requestFocus() }
        }
        if (surahPacerOpen) {
            activePacerTimeline.chunkStartBeats[chunk.id]?.let { startBeat ->
                pacerCurrentBeat = startBeat
            }
            if (pacerSyncAudio) {
                seekQariToChunk(chunk)
            }
            return
        }
        if (echoPracticeChunkId != null && echoPracticeChunkId != chunk.id) {
            chunkAudioPlayer.stop()
            echoPracticeChunkId = null
        }
        if (activeChunkId == chunk.id && activeHint != null) {
            dismissFocusAndPractice()
        } else {
            showChunkHint(chunk, chunkTranslit, chunkTransl)
        }
    }

    fun handleChunkLongPress(
        chunk: GuidedChunk,
        chunkTranslit: String?,
        chunkTransl: String?,
    ) {
        if (Platform.environment.isDesktop) {
            runCatching { readerFocusRequester.requestFocus() }
        }
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        surahPacerOpen = false
        isSurahPacerPlaying = false
        showChunkHint(chunk, chunkTranslit, chunkTransl)
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = surahPacerOpen || activeHint != null || activeChunkId != null ||
            practicingChunkId != null || echoPracticeChunkId != null,
    ) {
        if (surahPacerOpen) {
            closeSurahPacer()
        } else {
            dismissFocusAndPractice()
        }
    }

    val activeChunkOrderIndex = remember(activeHint, activeChunkId, allChunkIds) {
        val id = activeHint?.chunkId ?: activeChunkId ?: return@remember -1
        allChunkIds.indexOf(id)
    }

    CompositionLocalProvider(
        LocalPacerAnchorRegistry provides if (isAnyPacerVisible) pacerRegistry else null,
        LocalGuidedLastRecitationVerse provides lastRecitationVerse,
        LocalGuidedTextMeasurer provides sharedTextMeasurer,
        LocalGuidedPillTopPadding provides pacerPillTopPadding,
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackgroundColor)
            .focusRequester(readerFocusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown || event.isAltPressed || event.isCtrlPressed || event.isMetaPressed) {
                    return@onKeyEvent false
                }
                when (event.key) {
                    Key.Escape -> {
                        when {
                            surahPacerOpen -> {
                                closeSurahPacer()
                                true
                            }
                            activeHint != null || activeChunkId != null || practicingChunkId != null || echoPracticeChunkId != null -> {
                                dismissFocusAndPractice()
                                true
                            }
                            audioDockVisible && !isVerseAudioActive -> {
                                audioDockVisible = false
                                true
                            }
                            else -> false
                        }
                    }
                    Key.DirectionLeft -> {
                        // RTL Arabic reading direction: Left arrow advances to the next chunk
                        when {
                            surahPacerOpen -> {
                                stepSurahPacer(forward = true)
                                true
                            }
                            activeHint != null || activeChunkId != null -> {
                                stepFocusedChunk(delta = 1)
                                true
                            }
                            else -> false
                        }
                    }
                    Key.DirectionRight -> {
                        // RTL Arabic reading direction: Right arrow steps to the previous chunk
                        when {
                            surahPacerOpen -> {
                                stepSurahPacer(forward = false)
                                true
                            }
                            activeHint != null || activeChunkId != null -> {
                                stepFocusedChunk(delta = -1)
                                true
                            }
                            else -> false
                        }
                    }
                    Key.Spacebar -> {
                        when {
                            surahPacerOpen -> {
                                toggleSurahPacerPlay()
                                true
                            }
                            activeHint != null -> {
                                activeHint?.let(::togglePlayPhrase)
                                true
                            }
                            audioDockVisible || isAnyPlaying -> {
                                playerState.controller.playPause()
                                true
                            }
                            else -> false
                        }
                    }
                    else -> false
                }
            }
            .then(pointerTrackingModifier),
    ) {
        val listBottomPadding by animateDpAsState(
            targetValue = (if (activeHint != null || audioDockVisible || surahPacerOpen) 188.dp else 20.dp) + bottomContentInset,
        )

        LazyColumn(
            state = listState,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (nestedScrollConnection == null) Modifier
                    else Modifier.nestedScroll(nestedScrollConnection)
                )
                .readerAutoScroll(listState, readerVm),
            contentPadding = PaddingValues(top = 12.dp, bottom = listBottomPadding),
        ) {
            items(
                items = loadedItems,
                key = { it.key },
                contentType = { it::class },
            ) { item ->
                Box(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                when (item) {
                    is GuidedListItem.SurahSeparator -> GuidedSurahSeparator(
                        surahNo = item.surahNo,
                        arabicFontFamily = arabicTextStyle.fontFamily,
                        arabicFontFeatureSettings = arabicTextStyle.fontFeatureSettings,
                        arabicSizeMult = effectiveArabicSizeMult,
                        effectiveScript = effectiveScript,
                        isDark = isDark,
                    )
                    is GuidedListItem.DivisionMarker -> com.quranapp.android.components.reader.JuzHizbDivider(
                        juzNo = item.juzNo,
                        hizbNo = item.hizbNo,
                    )
                    is GuidedListItem.AyahBlock -> {
                        val isPlayingThisAyah = isAnyPlaying &&
                                playingVerse.chapterNo == item.ayah.surahNo &&
                                playingVerse.verseNo == item.ayah.ayahNo
                        val ayahTotalWords = totalWordsByAyah[item.ayah.surahNo to item.ayah.ayahNo] ?: 0
                        val activeAudioWordIdx = if (isPlayingThisAyah) {
                            mapReciterWordIndexToMsiWord(
                                reciterWordIndex = effectivePlayingWordIndex,
                                totalMsiWords = ayahTotalWords,
                            )
                        } else {
                            -1
                        }
                        val isTransientHighlighted = highlightState.verse?.chapterNo == item.ayah.surahNo &&
                                highlightState.verse.verseNo == item.ayah.ayahNo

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
                            isPlayingAyah = isPlayingThisAyah,
                            activeAudioWordIndex = activeAudioWordIdx,
                            previewStopWordIndexInAyah = if (activeChunkId != null && item.ayah.chunks.any { it.id == activeChunkId }) {
                                stopPreviewWordIndex
                            } else null,
                            transientHighlightAlpha = if (isTransientHighlighted) highlightState.alpha.value else 0f,
                            onChunkBoundsChanged = { id, rect -> chunkBounds[id] = rect },
                            onChunkBoundsDisposed = { id -> chunkBounds.remove(id) },
                            onChunkTap = ::handleChunkTap,
                            onChunkLongPress = ::handleChunkLongPress,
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
                            onAyahBadgeLongPress = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch {
                                    readerVm.markLastRecitation(item.ayah.surahNo, item.ayah.ayahNo)
                                }
                            },
                        )
                    }

                    is GuidedListItem.FlowGroup -> {
                        GuidedFlowGroupView(
                            chunks = item.chunks,
                            config = config,
                            arabicTextStyle = arabicTextStyle,
                            isDark = isDark,
                            activeChunkId = effectiveActiveChunkId,
                            playingVerse = if (isAnyPlaying) playingVerse else null,
                            playingWordIndex0Based = if (isAnyPlaying) effectivePlayingWordIndex else -1,
                            previewStopChunkId = activeChunkId,
                            previewStopWordIndexInAyah = stopPreviewWordIndex,
                            transientHighlightVerse = highlightState.verse,
                            transientHighlightAlpha = highlightState.alpha.value,
                            onChunkBoundsChanged = { id, rect -> chunkBounds[id] = rect },
                            onChunkBoundsDisposed = { id -> chunkBounds.remove(id) },
                            onChunkTap = ::handleChunkTap,
                            onChunkLongPress = ::handleChunkLongPress,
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
                            onAyahBadgeLongPress = { surahNo, ayahNo ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch {
                                    readerVm.markLastRecitation(surahNo, ayahNo)
                                }
                            },
                        )
                    }
                }
                }
            }

            if (viewType != null && loadedItems.isNotEmpty()) {
                item(key = "guided_reader_nav_footer") {
                    Box(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                        ReaderFooterNavigator(
                            readerVm = readerVm,
                            viewType = viewType,
                            listState = listState,
                        )
                    }
                }
            }
        }

        // 60fps Bouncing-Dot Beat Pacer Overlay (touch-transparent, draws over LazyColumn without recomposing items)
        if (isAnyPacerVisible && !activePacerTimeline.isEmpty) {
            GuidedBeatPacerOverlayCanvas(
                timeline = activePacerTimeline,
                currentBeatProvider = { pacerCurrentBeat },
                isPlaying = isAnyPacerPlaying,
                isLooping = practicingChunkId != null && echoPracticeChunkId == null,
                registry = pacerRegistry,
                containerRootOffsetProvider = { Offset(containerRootRef.left, containerRootRef.top) },
                isDark = isDark,
                colorVisionMode = config.colorVisionMode,
                useLatinDigits = config.useLatinVerseNumbers,
                arabicFontSp = baseFontSizeSp,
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

        // Consolidated Bottom Dock: unifies Focus Info Box + Verse Audio Player into one calm adaptive card
        val showUnifiedDock = (activeHint != null || audioDockVisible) && !surahPacerOpen
        LaunchedEffect(showUnifiedDock) {
            if (!showUnifiedDock) {
                hintBannerRootTop = null
            }
        }
        AnimatedVisibility(
            visible = showUnifiedDock,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 680.dp)
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp + bottomContentInset),
        ) {
            GuidedUnifiedBottomDock(
                hint = activeHint,
                showAudioBar = audioDockVisible,
                playingVerse = playingVerse,
                isVersePlaying = isAnyPlaying,
                isVerseLoading = isRecitationLoading,
                isSyncing = isSyncing,
                controller = playerState.controller,
                chunkAudioPlayer = chunkAudioPlayer,
                practicingChunkId = practicingChunkId,
                echoPracticeChunkId = echoPracticeChunkId,
                echoPracticePhase = echoPracticePhase,
                echoAudioErrorReason = echoAudioErrorReason,
                onDismissEchoAudioError = { echoAudioErrorReason = null },
                stopPreviewWordIndex = stopPreviewWordIndex,
                arabicTextStyle = arabicTextStyle,
                config = config,
                isIndonesian = isIndonesian,
                effectivePacerSpeed = effectivePacerSpeed,
                pacerTickSoundEnabled = pacerTickSoundEnabled,
                pacerHapticEnabled = pacerHapticEnabled,
                supportsPacerHaptics = supportsPacerHaptics,
                currentPacerStep = currentPacerStep,
                isDark = isDark,
                colorVisionMode = config.colorVisionMode,
                useLatinDigits = config.useLatinVerseNumbers,
                isHintVerseBookmarked = activeHint?.verse in bookmarkedVersePairs,
                isHintVerseLastRecitation = activeHint?.verse != null && activeHint?.verse == lastRecitationVerse,
                canStepPrevChunk = activeChunkOrderIndex > 0,
                canStepNextChunk = activeChunkOrderIndex in 0 until allChunkIds.lastIndex,
                onTopMeasured = { top -> hintBannerRootTop = top },
                onStepPrevChunk = { stepFocusedChunk(delta = -1) },
                onStepNextChunk = { stepFocusedChunk(delta = 1) },
                onBookmarkHintVerse = { verse ->
                    verseActions.onBookmarkRequest?.invoke(
                        verse.chapterNo,
                        verse.verseNo..verse.verseNo,
                    )
                },
                onOpenTafsir = { verse ->
                    Platform.navigator.navigate(
                        AppRoute.Screen(
                            screen = AppRoutes.TAFSIR,
                            extras = mapOf(
                                Keys.READER_KEY_CHAPTER_NO to verse.chapterNo,
                                Keys.READER_KEY_VERSE_NO to verse.verseNo,
                            ),
                        )
                    )
                },
                onSetLastRecitationVerse = { verse ->
                    scope.launch {
                        readerVm.markLastRecitation(verse.chapterNo, verse.verseNo)
                    }
                },
                onTogglePracticeChunk = { chunkId ->
                    if (echoPracticeChunkId != null) {
                        chunkAudioPlayer.stop()
                        echoPracticeChunkId = null
                    }
                    if (practicingChunkId == chunkId) {
                        practicingChunkId = null
                    } else {
                        surahPacerOpen = false
                        isSurahPacerPlaying = false
                        pacerCurrentBeat = 0f
                        practicingChunkId = chunkId
                    }
                },
                onToggleEchoPractice = { hint ->
                    echoAudioErrorReason = null
                    if (echoPracticeChunkId == hint.chunkId) {
                        chunkAudioPlayer.stop()
                        echoPracticeChunkId = null
                    } else {
                        surahPacerOpen = false
                        isSurahPacerPlaying = false
                        practicingChunkId = null
                        stopPreviewWordIndex = null
                        pacerCurrentBeat = 0f
                        echoPracticePhase = EchoPracticePhase.LISTEN
                        echoPracticeChunkId = hint.chunkId
                        echoCycleToken++
                    }
                },
                onSelectStopPreviewWord = { wordIdx ->
                    stopPreviewWordIndex = wordIdx
                },
                onJumpToBreathRecovery = { restartChunkId ->
                    val restartChunk = allChunksById[restartChunkId] ?: return@GuidedUnifiedBottomDock
                    chunkAudioPlayer.stop()
                    echoPracticeChunkId = null
                    practicingChunkId = null
                    stopPreviewWordIndex = null
                    val meta = chunkTextMetaById[restartChunkId]
                    showChunkHint(restartChunk, meta?.first, meta?.second)
                    scope.launch {
                        val rect = chunkBounds[restartChunkId]
                        if (rect != null && rect.top < containerRootRef.top + with(density) { 18.dp.toPx() }) {
                            listState.animateScrollBy(rect.top - (containerRootRef.top + with(density) { 80.dp.toPx() }))
                        }
                    }
                },
                onSetPacerSpeed = { newSpeed ->
                    livePacerSpeedPreview = null
                    scope.launch {
                        GuidedReadingPreferences.setPacerBeatMs(
                            PacerTempoPreset.beatMsFromSpeed(newSpeed)
                        )
                    }
                },
                onTogglePacerTick = {
                    scope.launch {
                        GuidedReadingPreferences.setPacerTickSoundEnabled(!pacerTickSoundEnabled)
                    }
                },
                onTogglePacerHaptic = {
                    val next = !pacerHapticEnabled
                    if (next) PacerBeatSound.playHaptic(accent = true)
                    scope.launch {
                        GuidedReadingPreferences.setPacerHapticEnabled(next)
                    }
                },
                onPlayPhrase = ::togglePlayPhrase,
                onPlayVerseFromHint = { hint ->
                    chunkAudioPlayer.stop()
                    echoPracticeChunkId = null
                    val isPlayingThisHintVerse = isAnyPlaying &&
                        playingVerse.chapterNo == hint.verse.chapterNo &&
                        playingVerse.verseNo == hint.verse.verseNo
                    if (isPlayingThisHintVerse) {
                        playerState.controller.pause()
                    } else {
                        audioDockVisible = true
                        pendingPlayVerse = hint.verse
                        onVersePlay?.invoke()
                        playerState.controller.start(hint.verse)
                    }
                },
                onDismissHint = ::dismissFocusAndPractice,
                onDismissAudioDock = {
                    if (isAnyPlaying || isRecitationLoading) {
                        playerState.controller.pause()
                    }
                    audioDockVisible = false
                    if (activeHint == null) {
                        hintBannerRootTop = null
                    }
                },
                onSyncRequest = onSyncRequest,
                onOpenSpotlight = { targetVerse ->
                    chunkAudioPlayer.stop()
                    surahPacerOpen = false
                    isSurahPacerPlaying = false
                    practicingChunkId = null
                    echoPracticeChunkId = null
                    stopPreviewWordIndex = null
                    readerVm.guidedSpotlightVerse.value = targetVerse
                    if (!audioDockVisible || !playingVerse.isValid) {
                        audioDockVisible = true
                        onVersePlay?.invoke()
                        playerState.controller.start(targetVerse)
                    }
                    readerVm.guidedSpotlightOpen.value = true
                },
            )
        }

        // Floating Full-Surah Beat Pacer Control Bar
        AnimatedVisibility(
            visible = surahPacerOpen && activeHint == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 680.dp)
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp + bottomContentInset),
        ) {
            val activeChunkTextMeta = currentPacedChunkId?.let { chunkTextMetaById[it] }
            val pacerBarSpeed = if (pacerSyncAudio) {
                (livePacerSpeedPreview ?: reciterAudioSpeed).coerceIn(PacerTempoPreset.MIN_SPEED, PacerTempoPreset.MAX_SPEED)
            } else {
                effectivePacerSpeed
            }
            GuidedSurahPacerBar(
                isPlaying = if (pacerSyncAudio) isAnyPlaying else isSurahPacerPlaying,
                speed = pacerBarSpeed,
                tickSoundEnabled = pacerTickSoundEnabled,
                hapticEnabled = pacerHapticEnabled,
                supportsHaptics = supportsPacerHaptics,
                syncWithAudio = pacerSyncAudio,
                showTranslit = pacerShowTranslit,
                showTranslation = pacerShowTranslation,
                activeTranslitRaw = activeChunkTextMeta?.first,
                activeTranslationText = activeChunkTextMeta?.second,
                currentStep = currentPacerStep,
                isDark = isDark,
                colorVisionMode = config.colorVisionMode,
                useLatinDigits = config.useLatinVerseNumbers,
                onTogglePlay = ::toggleSurahPacerPlay,
                onPrevChunk = { stepSurahPacer(forward = false) },
                onNextChunk = { stepSurahPacer(forward = true) },
                onPreviewSpeed = { newSpeed ->
                    livePacerSpeedPreview = newSpeed
                },
                onCommitSpeed = { newSpeed ->
                    livePacerSpeedPreview = null
                    if (pacerSyncAudio) {
                        playerState.controller.setSpeed(newSpeed)
                    } else {
                        scope.launch {
                            GuidedReadingPreferences.setPacerBeatMs(
                                PacerTempoPreset.beatMsFromSpeed(newSpeed)
                            )
                        }
                    }
                },
                onToggleTickSound = {
                    scope.launch {
                        GuidedReadingPreferences.setPacerTickSoundEnabled(!pacerTickSoundEnabled)
                    }
                },
                onToggleHaptic = {
                    val next = !pacerHapticEnabled
                    if (next) PacerBeatSound.playHaptic(accent = true)
                    scope.launch {
                        GuidedReadingPreferences.setPacerHapticEnabled(next)
                    }
                },
                onToggleSyncWithAudio = {
                    val nextSync = !pacerSyncAudio
                    scope.launch {
                        GuidedReadingPreferences.setPacerSyncAudio(nextSync)
                    }
                    if (nextSync) {
                        isSurahPacerPlaying = false
                        val targetChunk = (currentPacedChunkId ?: activePacerTimeline.chunkOrder.firstOrNull())
                            ?.let { allChunksById[it] }
                        if (targetChunk != null) {
                            seekQariToChunk(targetChunk)
                        }
                    } else {
                        if (isAnyPlaying) {
                            playerState.controller.pause()
                        }
                        isSurahPacerPlaying = true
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
                onClose = ::closeSurahPacer,
                modifier = Modifier.onGloballyPositioned { coords ->
                    if (coords.isAttached) {
                        pacerBarRootTopRef.top = coords.boundsInRoot().top
                    }
                },
            )
        }
    }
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
    isPlayingAyah: Boolean,
    activeAudioWordIndex: Int = -1,
    previewStopWordIndexInAyah: Int? = null,
    transientHighlightAlpha: Float,
    onChunkBoundsChanged: (String, Rect) -> Unit,
    onChunkBoundsDisposed: (String) -> Unit,
    onChunkTap: (GuidedChunk, String?, String?) -> Unit,
    onChunkLongPress: (GuidedChunk, String?, String?) -> Unit,
    onAyahBadgeClick: () -> Unit,
    onAyahBadgeLongPress: () -> Unit = {},
) {
    val ayahBgColor = when {
        isPlayingAyah -> if (isDark) colorScheme.surfaceContainerHigh.alpha(0.32f) else Color(0xFFF3EFE6).alpha(0.65f)
        transientHighlightAlpha > 0.01f -> if (isDark) Color(0xFF33302C).alpha(0.45f * transientHighlightAlpha) else Color(0xFFEAE4D7).alpha(0.75f * transientHighlightAlpha)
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
            val hasPerChunkSubtext = config.transliterationMode == GuidedTransliterationMode.PER_CHUNK ||
                config.translationMode == GuidedTranslationMode.PER_CHUNK
            val effectiveHorizontalGap = when {
                config.chunkBoxesEnabled -> config.chunkGapDp.dp
                hasPerChunkSubtext -> (config.chunkGapDp * 0.45f).coerceIn(5f, 8f).dp
                else -> (config.chunkGapDp * 0.22f).coerceIn(1.5f, 4f).dp
            }
            GuidedChunkFlowLayout(
                modifier = Modifier.fillMaxWidth(),
                horizontalGap = effectiveHorizontalGap,
                // Vertical spacing reserves overhead pacer lane when active
                verticalGap = if (isPacerActive) {
                    (14f + (arabicTextStyle.fontSize.value - 28f).coerceAtLeast(0f) * 0.14f).dp
                } else {
                    10.dp
                },
            ) {
                ayah.chunks.forEachIndexed { chunkIdx, chunk ->
                    val isThisActive = activeChunkId == chunk.id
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
                        activeAudioWordIndex = activeAudioWordIndex,
                        previewStopWordIndexInAyah = if (isThisActive) previewStopWordIndexInAyah else null,
                        onBoundsChanged = { rect -> onChunkBoundsChanged(chunk.id, rect) },
                        onBoundsDisposed = { onChunkBoundsDisposed(chunk.id) },
                        onTap = { onChunkTap(chunk, chunkTranslit, chunkTransl) },
                        onLongPress = { onChunkLongPress(chunk, chunkTranslit, chunkTransl) },
                        onAyahBadgeClick = onAyahBadgeClick,
                        onAyahBadgeLongPress = onAyahBadgeLongPress,
                    )
                }
            }
        }

        if (!transliterationRaw.isNullOrBlank()) {
            val colors = colorScheme
            val qalqalahTint = if (config.qalqalahDotEnabled) {
                Color(config.colorVisionMode.palette(isDark).qalqalahArgb)
            } else {
                null
            }
            val formattedTranslit = remember(transliterationRaw, config.transliterationStyle, qalqalahTint, colors) {
                buildTranslationAnnotatedString(
                    text = transliterationRaw,
                    slug = config.transliterationStyle.translationSlug,
                    colorScheme = colors,
                    actions = null,
                    qalqalahColor = qalqalahTint,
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
    chunks: List<FlowChunkEntry>,
    config: GuidedReadingConfig,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
    activeChunkId: String?,
    playingVerse: ChapterVersePair?,
    playingWordIndex0Based: Int = -1,
    previewStopChunkId: String? = null,
    previewStopWordIndexInAyah: Int? = null,
    transientHighlightVerse: ChapterVersePair?,
    transientHighlightAlpha: Float,
    onChunkBoundsChanged: (String, Rect) -> Unit,
    onChunkBoundsDisposed: (String) -> Unit,
    onChunkTap: (GuidedChunk, String?, String?) -> Unit,
    onChunkLongPress: (GuidedChunk, String?, String?) -> Unit,
    onAyahBadgeClick: (surahNo: Int, ayahNo: Int) -> Unit,
    onAyahBadgeLongPress: (surahNo: Int, ayahNo: Int) -> Unit = { _, _ -> },
) {
    val isPacerActive = LocalPacerAnchorRegistry.current != null
    val rowVerticalGap = if (isPacerActive) {
        (14f + (arabicTextStyle.fontSize.value - 28f).coerceAtLeast(0f) * 0.14f).dp
    } else {
        10.dp
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = rowVerticalGap / 2),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            val hasPerChunkSubtext = config.transliterationMode == GuidedTransliterationMode.PER_CHUNK ||
                config.translationMode == GuidedTranslationMode.PER_CHUNK
            val effectiveHorizontalGap = when {
                config.chunkBoxesEnabled -> config.chunkGapDp.dp
                hasPerChunkSubtext -> (config.chunkGapDp * 0.45f).coerceIn(5f, 8f).dp
                else -> (config.chunkGapDp * 0.22f).coerceIn(1.5f, 4f).dp
            }
            GuidedChunkFlowLayout(
                modifier = Modifier.fillMaxWidth(),
                horizontalGap = effectiveHorizontalGap,
                verticalGap = rowVerticalGap,
            ) {
                chunks.forEach { entry ->
                    val chunk = entry.chunk
                    val isPlayingThisAyah = playingVerse != null &&
                            playingVerse.chapterNo == entry.surahNo &&
                            playingVerse.verseNo == entry.ayahNo
                    val isTransient = transientHighlightVerse != null &&
                            transientHighlightVerse.chapterNo == entry.surahNo &&
                            transientHighlightVerse.verseNo == entry.ayahNo &&
                            transientHighlightAlpha > 0.01f
                    val ayahHighlight = isPlayingThisAyah || isTransient
                    val activeAudioWordIdx = if (isPlayingThisAyah) {
                        mapReciterWordIndexToMsiWord(
                            reciterWordIndex = playingWordIndex0Based,
                            totalMsiWords = entry.totalWordsInAyah,
                        )
                    } else {
                        -1
                    }
                    val isThisActive = activeChunkId == chunk.id
                    val inlineChunkTranslit = if (config.transliterationMode == GuidedTransliterationMode.PER_CHUNK) {
                        entry.transliteration
                    } else null
                    val inlineChunkTransl = if (config.translationMode == GuidedTranslationMode.PER_CHUNK) {
                        entry.translation
                    } else null

                    GuidedChunkCell(
                        chunk = chunk,
                        chunkTransliteration = inlineChunkTranslit,
                        chunkTranslation = inlineChunkTransl,
                        config = config,
                        arabicTextStyle = arabicTextStyle,
                        isDark = isDark,
                        isActive = isThisActive,
                        isVerseHighlighted = ayahHighlight,
                        activeAudioWordIndex = activeAudioWordIdx,
                        previewStopWordIndexInAyah = if (previewStopChunkId == chunk.id) previewStopWordIndexInAyah else null,
                        onBoundsChanged = { rect -> onChunkBoundsChanged(chunk.id, rect) },
                        onBoundsDisposed = { onChunkBoundsDisposed(chunk.id) },
                        onTap = { onChunkTap(chunk, entry.transliteration, entry.translation) },
                        onLongPress = { onChunkLongPress(chunk, entry.transliteration, entry.translation) },
                        onAyahBadgeClick = {
                            onAyahBadgeClick(entry.surahNo, entry.ayahNo)
                        },
                        onAyahBadgeLongPress = {
                            onAyahBadgeLongPress(entry.surahNo, entry.ayahNo)
                        },
                    )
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
    isVerseHighlighted: Boolean = false,
    activeAudioWordIndex: Int = -1,
    previewStopWordIndexInAyah: Int? = null,
    onBoundsChanged: (Rect) -> Unit,
    onBoundsDisposed: () -> Unit = {},
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onAyahBadgeClick: () -> Unit,
    onAyahBadgeLongPress: () -> Unit = {},
) {
    val showBox = config.chunkBoxesEnabled
    // Borderless white pills on warm paper in light theme; neutral warm stone highlight on focus & playback
    // so zero green/amber leaks onto the reading canvas (1 color = 1 meaning).
    val hasActiveAudioWordInVerse = activeAudioWordIndex >= 0
    val pillBg = when {
        isActive -> if (isDark) colorScheme.surfaceContainerHighest else Color(0xFFF3EFE6)
        isVerseHighlighted && !hasActiveAudioWordInVerse -> if (isDark) colorScheme.surfaceContainerHigh.alpha(0.82f) else Color(0xFFECE8DF)
        isVerseHighlighted -> if (isDark) colorScheme.surfaceContainerHigh.alpha(0.58f) else Color(0xFFF7F4EC)
        showBox -> if (isDark) colorScheme.surfaceContainerHigh.alpha(0.52f) else Color.White
        else -> Color.Transparent
    }
    val pillBorder = when {
        isActive -> BorderStroke(
            1.2.dp,
            if (isDark) colorScheme.onSurfaceVariant.alpha(0.55f) else Color(0xFFA8A29E).alpha(0.85f),
        )
        showBox && isDark -> BorderStroke(
            0.75.dp,
            colorScheme.outlineVariant.alpha(0.24f),
        )
        else -> null
    }

    val isPacerActive = LocalPacerAnchorRegistry.current != null
    val pillTopPadding = LocalGuidedPillTopPadding.current
    val descentTier = remember(chunk.id, chunk.words) { computeChunkDescentTier(chunk) }
    val pillLayoutData = remember(chunk.id) { ChunkPillLayoutData() }
    val arabicFontSp = arabicTextStyle.fontSize.value
    val arabicFontSizePx = with(LocalDensity.current) { arabicTextStyle.fontSize.toPx() }
    val hasPerChunkTranslit = config.transliterationMode == GuidedTransliterationMode.PER_CHUNK
    val hasPerChunkTransl = config.translationMode == GuidedTranslationMode.PER_CHUNK
    val hasPerChunkSubtext = hasPerChunkTranslit || hasPerChunkTransl
    val arabicDescentClearance = when (descentTier) {
        ChunkDescentTier.SHALLOW -> 2.dp
        ChunkDescentTier.NORMAL -> (2f + arabicFontSp * 0.14f).dp
        ChunkDescentTier.DEEP -> (2f + arabicFontSp * 0.34f).dp
    }
    // When per-chunk subtext is visible, clear deep LPMQ descenders + kasrah BETWEEN the Arabic
    // row and the subtext (uniform per-line gap so neighbor baselines align cleanly), then keep a
    // tidy bottom margin below the subtext.
    val arabicToSubtextGap = (6f + arabicFontSp * 0.36f).dp
    val pillBottomPadding = if (hasPerChunkSubtext) 8.dp else arabicDescentClearance

    // Atomic Phonetic Chunk pill — draws its background/border at the row's uniform height
    // (`pillLayoutData.rowPillHeightPx`) written during GuidedChunkFlowLayout placement so every
    // pill on the same visual line shares an identical bottom edge without an intrinsic pre-measure.
    // All trailing cues (Waqaf, Ayah number, Sajdah) live INSIDE the Arabic FlowRow so multiline
    // chunks keep each sign anchored naturally beside the final word.
    val pillBorderStrokeWidth = pillBorder?.width
    val pillBorderBrush = pillBorder?.brush
    val interactionSource = remember(chunk.id) { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val stateOverlay = when {
        isPressed -> colorScheme.onSurface.alpha(if (isDark) 0.10f else 0.06f)
        isHovered -> colorScheme.onSurface.alpha(if (isDark) 0.06f else 0.035f)
        else -> Color.Transparent
    }
    DisposableEffect(chunk.id) {
        onDispose { onBoundsDisposed() }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .layoutId(pillLayoutData)
            .onGloballyPositioned { coords ->
                if (!coords.isAttached) return@onGloballyPositioned
                // Use unclipped root bounds (`positionInRoot` + `size`) instead of `boundsInRoot()`
                // because `boundsInRoot()` clips to the LazyColumn viewport and returns Rect.Zero
                // for offscreen chunks inside a multi-verse FlowGroup (breaking jump-to-verse & pacer).
                val pos = coords.positionInRoot()
                val effectiveH = maxOf(coords.size.height, pillLayoutData.rowPillHeightPx).toFloat()
                onBoundsChanged(
                    Rect(
                        left = pos.x,
                        top = pos.y,
                        right = pos.x + coords.size.width.toFloat(),
                        bottom = pos.y + effectiveH,
                    )
                )
            }
            .drawBehind {
                val drawH = maxOf(size.height, pillLayoutData.rowPillHeightPx.toFloat())
                val radius = 12.dp.toPx()
                val hasVisualPill = isActive || isVerseHighlighted || isPressed || isHovered
                val hOutset = if (!showBox && hasVisualPill) 5.dp.toPx() else 0f
                val pillSize = Size(size.width + hOutset * 2f, drawH)
                if (pillBg.alpha > 0f) {
                    drawRoundRect(
                        color = pillBg,
                        topLeft = Offset(-hOutset, 0f),
                        size = pillSize,
                        cornerRadius = CornerRadius(radius, radius),
                    )
                }
                if (stateOverlay.alpha > 0f) {
                    drawRoundRect(
                        color = stateOverlay,
                        topLeft = Offset(-hOutset, 0f),
                        size = pillSize,
                        cornerRadius = CornerRadius(radius, radius),
                    )
                }
                if (pillBorderStrokeWidth != null && pillBorderBrush != null) {
                    val strokePx = pillBorderStrokeWidth.toPx()
                    val half = strokePx * 0.5f
                    drawRoundRect(
                        brush = pillBorderBrush,
                        topLeft = Offset(-hOutset + half, half),
                        size = Size(
                            (pillSize.width - strokePx).coerceAtLeast(0f),
                            (drawH - strokePx).coerceAtLeast(0f),
                        ),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = strokePx),
                    )
                }
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onTap,
                onLongClick = onLongPress,
            )
            .padding(
                start = if (showBox) 14.dp else 2.dp,
                end = if (showBox) 14.dp else 2.dp,
                top = pillTopPadding,
                bottom = pillBottomPadding,
            ),
    ) {
        // Fused linked words sit closer together (1dp + 2dp cell padding each = 5dp total)
        // so connected pairs read naturally as one breath-unit via whitespace alone.
        val isVerseEndFlowCue = chunk.endsVerse && chunk.trailingWaqafDisplay == WaqafDisplayStyle.NO_STOP_FLOW
        val extraFontSp = (arabicFontSp - 28f).coerceAtLeast(0f)
        val innerRowVerticalGap = if (isPacerActive) {
            (22f + extraFontSp * 0.32f).dp
        } else {
            (4f + extraFontSp * 0.28f).dp
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(1.dp, Alignment.Start),
            verticalArrangement = Arrangement.spacedBy(innerRowVerticalGap),
        ) {
            chunk.words.forEachIndexed { wordIdx, word ->
                val isPreviewingStop = previewStopWordIndexInAyah != null &&
                    word.wordIndexInAyah == previewStopWordIndexInAyah &&
                    word.stopEnding == StopEndingTreatment.NONE &&
                    !word.isVerseEnd
                val displayWord = if (isPreviewingStop) {
                    remember(word, config) {
                        GuidedReadingEngine.analyzeWordAsEmergencyStop(word, config).stoppedWord
                    }
                } else {
                    word
                }
                val displayConfig = if (isPreviewingStop) {
                    remember(config) {
                        config.copy(
                            silentDimAlpha = if (config.silentDimAlpha >= 0.99f) 0.18f else config.silentDimAlpha,
                            stopHarakahDimEnabled = true,
                            dimTaMarbutahDots = true,
                            dimTanwinMadIwad = true,
                        )
                    }
                } else {
                    config
                }
                GuidedWordCell(
                    word = displayWord,
                    config = displayConfig,
                    arabicTextStyle = arabicTextStyle,
                    isDark = isDark,
                    wordKey = GuidedBeatPacer.wordKey(chunk.id, wordIdx),
                    isInFocusedChunk = isActive,
                    isAudioWordActive = activeAudioWordIndex >= 0 && word.wordIndexInAyah == activeAudioWordIndex,
                    modifier = Modifier.alignByBaseline(),
                )
            }
            val waqafInlineModifier = if (chunk.trailingWaqafDisplay == WaqafDisplayStyle.NATIVE_GLYPH) {
                Modifier.alignByBaseline()
            } else {
                Modifier.alignBy { measured ->
                    measured.measuredHeight / 2 + (arabicFontSizePx * 0.24f).roundToInt()
                }
            }
            if (chunk.trailingWaqafDisplay != WaqafDisplayStyle.NONE && !isVerseEndFlowCue) {
                WaqafDividerCue(
                    displayStyle = chunk.trailingWaqafDisplay,
                    nativeWaqaf = chunk.trailingWaqafNative,
                    muanaqahIndex = chunk.trailingMuanaqahIndex,
                    arabicTextStyle = arabicTextStyle,
                    isDark = isDark,
                    colorVisionMode = config.colorVisionMode,
                    modifier = waqafInlineModifier,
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
                    onLongClick = onAyahBadgeLongPress,
                    modifier = Modifier.alignByBaseline(),
                )
            }
            if (chunk.hasSajdah && config.waqafLevel != WaqafLevel.STANDARD) {
                SajdahProstrationBadge(
                    isDark = isDark,
                    colorVisionMode = config.colorVisionMode,
                    arabicFontSp = arabicFontSp,
                    modifier = Modifier
                        .alignBy { measured ->
                            measured.measuredHeight / 2 + (arabicFontSizePx * 0.24f).roundToInt()
                        }
                        .padding(start = 6.dp),
                    onClick = onTap,
                )
            }
            if (isVerseEndFlowCue) {
                WaqafDividerCue(
                    displayStyle = chunk.trailingWaqafDisplay,
                    nativeWaqaf = chunk.trailingWaqafNative,
                    muanaqahIndex = chunk.trailingMuanaqahIndex,
                    arabicTextStyle = arabicTextStyle,
                    isDark = isDark,
                    colorVisionMode = config.colorVisionMode,
                    modifier = waqafInlineModifier,
                    onClick = onTap,
                )
            }
        }

        if (hasPerChunkSubtext) {
            Spacer(modifier = Modifier.height(arabicToSubtextGap))
        }

        if (hasPerChunkTranslit) {
            Box(
                modifier = Modifier.defaultMinSize(minHeight = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (chunkTransliteration != null) {
                    val colors = colorScheme
                    val qalqalahTint = if (config.qalqalahDotEnabled) {
                        Color(config.colorVisionMode.palette(isDark).qalqalahArgb)
                    } else {
                        null
                    }
                    val formattedChunkTranslit = remember(chunkTransliteration, config.transliterationStyle, qalqalahTint, colors) {
                        buildTranslationAnnotatedString(
                            text = chunkTransliteration,
                            slug = config.transliterationStyle.translationSlug,
                            colorScheme = colors,
                            actions = null,
                            qalqalahColor = qalqalahTint,
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = formattedChunkTranslit,
                            style = typography.labelSmall,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = if (isActive) colorScheme.onSurface else colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        if (hasPerChunkTranslit && hasPerChunkTransl) {
            Spacer(modifier = Modifier.height(2.dp))
        }

        if (hasPerChunkTransl) {
            Box(
                modifier = Modifier.defaultMinSize(minHeight = 17.dp),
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
                        )
                    }
                }
            }
        }
    }
}

internal enum class ChunkDescentTier { SHALLOW, NORMAL, DEEP }

/**
 * Classifies how far below the Arabic baseline a single word or short phrase descends (tuned
 * empirically against LPMQ Isep Misbah glyph bounds) so containers reserve only the bottom
 * clearance the actual glyphs need.
 */
internal fun computeArabicTextDescentTier(text: String): ChunkDescentTier {
    var tier = ChunkDescentTier.SHALLOW
    for (token in text.split(' ')) {
        if (token.isEmpty()) continue
        var lastBaseIdx = -1
        for (i in token.indices) {
            val c = token[i]
            if (!isArabicDiacriticForCueAnchor(c) && c.code in 0x0621..0x064A) {
                lastBaseIdx = i
            }
        }
        var i = 0
        while (i < token.length) {
            val ch = token[i]
            if (isArabicDiacriticForCueAnchor(ch) || ch.code !in 0x0621..0x064A) {
                i++
                continue
            }
            val isWordFinal = (i == lastBaseIdx)
            var j = i + 1
            var hasLowMark = false
            var hasDeepMark = false
            while (j < token.length && isArabicDiacriticForCueAnchor(token[j])) {
                when (token[j].code) {
                    0x0650, 0x0655 -> hasLowMark = true // kasra, hamza below
                    0x064D, 0x0656, 0x06EA, 0x06E3, 0x06ED -> { // kasratan, subscript alif, imalah, low sin, low iqlab meem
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

internal enum class ChunkAscentTier { SHALLOW, NORMAL, TALL }

/**
 * Classifies how far above the nominal ascent box an LPMQ Arabic snippet rises so containers
 * reserve top clearance asymmetrically (only when tall ascenders or stacked upper marks exist).
 */
internal fun computeArabicTextAscentTier(text: String): ChunkAscentTier {
    var tier = ChunkAscentTier.SHALLOW
    var i = 0
    while (i < text.length) {
        val cp = text[i].code
        if (cp in 0x0621..0x064A || cp == 0x0671) {
            val isTallLetter = cp == 0x0627 || cp == 0x0622 || cp == 0x0623 || cp == 0x0625 ||
                cp == 0x0671 || cp == 0x0644 || cp == 0x0643 || cp == 0x0637 || cp == 0x0638
            var j = i + 1
            var hasShaddah = false
            var upperMarkCount = 0
            var hasMaddah = false
            var hasDaggerAlif = false
            while (j < text.length && isArabicDiacriticForCueAnchor(text[j])) {
                when (text[j].code) {
                    0x0651 -> hasShaddah = true
                    0x0653, 0x06E4 -> hasMaddah = true
                    0x0670 -> {
                        hasDaggerAlif = true
                        upperMarkCount++
                    }
                    0x064B, 0x064C, 0x064E, 0x064F, 0x0652, 0x0654, 0x0657, 0x065E, 0x0671, 0x06E1 -> upperMarkCount++
                }
                j++
            }
            if (hasMaddah || (isTallLetter && (hasShaddah || upperMarkCount >= 2)) || (hasShaddah && upperMarkCount >= 1)) {
                return ChunkAscentTier.TALL
            }
            if ((isTallLetter && upperMarkCount >= 1) || hasShaddah || hasDaggerAlif) {
                tier = ChunkAscentTier.NORMAL
            }
            i = j
        } else {
            i++
        }
    }
    return tier
}

internal fun adaptiveArabicTopClearance(text: String, fontSizeSp: Float): Dp =
    when (computeArabicTextAscentTier(text)) {
        ChunkAscentTier.SHALLOW -> 2.dp
        ChunkAscentTier.NORMAL -> (2f + fontSizeSp * 0.22f).dp
        ChunkAscentTier.TALL -> (3f + fontSizeSp * 0.34f).dp
    }

internal fun adaptiveArabicBottomClearance(text: String, fontSizeSp: Float): Dp =
    when (computeArabicTextDescentTier(text)) {
        ChunkDescentTier.SHALLOW -> 2.dp
        ChunkDescentTier.NORMAL -> (2f + fontSizeSp * 0.14f).dp
        ChunkDescentTier.DEEP -> (2f + fontSizeSp * 0.36f).dp
    }

/**
 * Classifies how far below the Arabic baseline a chunk's ink descends (tuned empirically against
 * LPMQ Isep Misbah glyph bounds) so each visual line reserves only the bottom padding it needs,
 * while keeping every chunk pill on the same line 100% uniform in height.
 */
internal fun computeChunkDescentTier(chunk: GuidedChunk): ChunkDescentTier {
    var tier = ChunkDescentTier.SHALLOW
    for (word in chunk.words) {
        if (word.hasMidVerseNunWiqayah) {
            return ChunkDescentTier.DEEP
        }
        val wordTier = computeArabicTextDescentTier(word.displayText)
        if (wordTier == ChunkDescentTier.DEEP) return ChunkDescentTier.DEEP
        if (wordTier == ChunkDescentTier.NORMAL) tier = ChunkDescentTier.NORMAL
    }
    return tier
}

/**
 * Single-pass RTL-aware flow layout for [GuidedChunkCell]s.
 * Measures every chunk exactly ONCE (zero intrinsic pre-measure passes), packs visual rows,
 * and propagates each row's uniform pill height via [ChunkPillLayoutData] before the draw phase
 * so every pill on a line shares an identical bottom edge while shallow lines stay compact.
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

        val childConstraints = Constraints(
            minWidth = 0,
            maxWidth = maxWidth,
            minHeight = 0,
            maxHeight = Constraints.Infinity,
        )
        val placeables = Array(measurables.size) { idx ->
            measurables[idx].measure(childConstraints)
        }

        val rows = ArrayList<MutableList<Int>>()
        var currentRow = ArrayList<Int>()
        var currentRowWidth = 0
        for (i in placeables.indices) {
            val w = placeables[i].width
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

        val rowHeights = IntArray(rows.size)
        var totalHeight = 0
        for ((rowIdx, row) in rows.withIndex()) {
            var rowMaxH = 0
            for (idx in row) {
                val h = placeables[idx].height
                if (h > rowMaxH) rowMaxH = h
            }
            for (idx in row) {
                (measurables[idx].layoutId as? ChunkPillLayoutData)?.rowPillHeightPx = rowMaxH
            }
            rowHeights[rowIdx] = rowMaxH
            totalHeight += rowMaxH
            if (rowIdx > 0) totalHeight += vGap
        }

        val layoutWidth = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            rows.maxOf { row ->
                row.sumOf { placeables[it].width } + hGap * (row.size - 1).coerceAtLeast(0)
            }.coerceAtLeast(constraints.minWidth)
        }

        layout(layoutWidth, totalHeight.coerceAtLeast(constraints.minHeight)) {
            var y = 0
            for ((rowIdx, row) in rows.withIndex()) {
                val rowH = rowHeights[rowIdx]
                if (layoutDirection == LayoutDirection.Rtl) {
                    var x = layoutWidth
                    for (idx in row) {
                        val p = placeables[idx]
                        x -= p.width
                        p.place(x, y)
                        x -= hGap
                    }
                } else {
                    var x = 0
                    for (idx in row) {
                        val p = placeables[idx]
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
    isAudioWordActive: Boolean = false,
) {
    val baseColor = colorScheme.onBackground
    val palette = config.colorVisionMode.palette(isDark)
    val ghunnahBlue = Color(palette.ghunnahArgb)
    val qalqalahColor = Color(palette.qalqalahArgb)
    val madd6WaveColor = Color(palette.madd6Argb)
    val rareCueColor = Color(palette.rareCueArgb)

    val appLocale = LocalAppLocale.current
    val isIndonesian = appLocale.language == "id" || appLocale.language == "in"
    // Script-aware Iqlab cue: scripts with native Iqlab meem (LPMQ/MSI ۢ U+06E2, Uthmani ۢ/ۭ U+06ED)
    // already render the small mim on the exact letter in Ghunnah accent color, so no extra overhead
    // cue is needed. Plain scripts without native ۢ/ۭ fall back to compact Arabic م.
    val hasNativeIqlabMeem = remember(word.displayText) {
        '\u06E2' in word.displayText || '\u06ED' in word.displayText
    }
    val showIqlabCue = config.ghunnahAccentEnabled &&
            word.hasIqlab &&
            !hasNativeIqlabMeem
    val isIqlabAtWordEnd = showIqlabCue && remember(word.displayText) {
        val lastBaIdx = word.displayText.lastIndexOf('\u0628')
        val nunIdx = word.displayText.indexOf('\u0646')
        !(nunIdx >= 0 && lastBaIdx > nunIdx)
    }
    val showNunWiqayahCue = config.dimTanwinNunWiqayah && word.hasMidVerseNunWiqayah
    val gharibBadge = if (config.showGharibCues && config.waqafLevel != WaqafLevel.STANDARD) {
        word.localizedGharibBadge(isIndonesian)
    } else null
    val gharibAmber = rareCueColor
    val badgeAlign = when {
        isIqlabAtWordEnd && gharibBadge == null ->
            OverheadCueAlign.END
        else -> OverheadCueAlign.CENTER
    }

    val isKfqpcWord = !word.scriptGlyphText.isNullOrEmpty() && word.mushafPageNo > 0
    val atlasBundle = if (!word.atlasPlacements.isNullOrEmpty()) LocalQuranAtlasBundle.current else null
    val isAtlasWord = atlasBundle != null && !word.atlasPlacements.isNullOrEmpty()
    val kfqpcPageFont = if (isKfqpcWord) {
        remember(word.mushafPageNo, isDark) {
            FontResolver.fontFamily(QuranScripts.KFQPC_V2, word.mushafPageNo, isDark)
        }
    } else null
    val renderKfqpc = isKfqpcWord && kfqpcPageFont != null && kfqpcPageFont != FontFamily.Default
    val isLpmqScript = !word.isUthmaniEncoding && !renderKfqpc && !isAtlasWord

    val doubleMimUnstacked = isLpmqScript && arabicTextStyle.fontFeatureSettings.let { features ->
        features != null && (features.contains("ss05 0") || features.contains("liga 0"))
    }
    val renderLayers = remember(
        word.displayText,
        word.spans,
        word.stopEnding,
        word.partialTanwinDim,
        word.ghostStartVowel,
        word.isUthmaniEncoding,
        isLpmqScript,
        baseColor,
        ghunnahBlue,
        qalqalahColor,
        madd6WaveColor,
        gharibAmber,
        config.silentDimAlpha,
        config.stopHarakahDimEnabled,
        config.dimTaMarbutahDots,
        config.dimTanwinIdgham,
        config.dimTanwinMadIwad,
        config.dimTanwinNunWiqayah,
        config.dimIqlabSilentNun,
        config.dimIdghamKamilNun,
        config.highlightSadSinCue,
        config.highlightGharibMarks,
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
            gharibAmberColor = gharibAmber,
            config = config,
            ligaturesDisabled = doubleMimUnstacked,
            isLpmqScript = isLpmqScript,
        )
    }

    val cueAnchorCharIndex: Int? = remember(
        renderLayers.base.text,
        showIqlabCue,
        gharibBadge,
        renderKfqpc,
        isAtlasWord,
    ) {
        if (renderKfqpc || isAtlasWord) return@remember null
        val text = renderLayers.base.text
        if (text.isEmpty()) return@remember null
        val cueCount = (if (showIqlabCue) 1 else 0) +
                (if (gharibBadge != null) 1 else 0)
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
    val cueArabicFontSp = (arabicFontSp * 0.44f).coerceIn(11f, 34f)
    val cueLabelFontSp = (arabicFontSp * 0.34f).coerceIn(9.5f, 24f)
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
        if (isLpmqScript && (
                renderLayers.disableDoubleMimLigature ||
                    renderLayers.disableSpecialWordLigatures ||
                    renderLayers.disableLigaFeature
                )
        ) {
            var updated = withColor.fontFeatureSettings
            if (renderLayers.disableDoubleMimLigature) {
                // Split-color stacked Mim-Mim (`مم` -> uniFCD1, e.g. 7:160 اُمَمًا, Android وَمِمَّا):
                // turn off ss05 so both mims separate cleanly without clip-splitting or fallback.
                updated = when {
                    updated == null -> "ss05 0"
                    updated.contains("ss05 1") -> updated.replace("ss05 1", "ss05 0")
                    !updated.contains("ss05") -> "$updated, ss05 0"
                    else -> updated
                }
            }
            if (renderLayers.disableSpecialWordLigatures) {
                // Split-color special word ligatures (اللّٰهُمَّ / فَلِلّٰهِ / فَكُلَا):
                // turn off only ss09 so shaddah+harakah and other sets stay intact.
                updated = when {
                    updated == null -> "ss09 0"
                    updated.contains("ss09 1") -> updated.replace("ss09 1", "ss09 0")
                    !updated.contains("ss09") -> "$updated, ss09 0"
                    else -> updated
                }
            }
            if (renderLayers.disableLigaFeature) {
                // Sad/Dad silent tanwin dimming (`بَعْضًا`, `خَالِصًا`, `مَّرِيْضًا`): disable `liga`
                // on both layers so LPMQ does not substitute single fathah `َ` into the 2.4x-wider
                // `uni064E.panjang` over short dimmed `uni064B`.
                updated = when {
                    updated == null -> "liga 0"
                    updated.contains("liga 1") -> updated.replace("liga 1", "liga 0")
                    !updated.contains("liga") -> "$updated, liga 0"
                    else -> updated
                }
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
    val anchorRef = remember(wordKey, flightKey, word.displayText) { GuidedWordAnchorRef() }
    val needsCueLayout = cueAnchorCharIndex != null || showNunWiqayahCue
    var cueLayoutState by remember(word.displayText) {
        mutableStateOf<TextLayoutResult?>(null)
    }

    fun syncWordAnchors() {
        val pos = anchorRef.rootPos ?: return
        val layout = anchorRef.layout
        val atlasLayout = anchorRef.atlasLayout
        if (pacerRegistry != null && wordKey != null && layout != null) {
            pacerRegistry.register(
                PacerWordAnchor(
                    wordKey = wordKey,
                    rootTopLeft = pos,
                    textOffset = anchorRef.offset,
                    textLayoutResult = layout,
                    ghostInsertPos = renderLayers.ghostInsertPos,
                    fontSizePx = fontSizePx,
                    scale = anchorRef.scale,
                )
            )
        }
        if (flightController != null) {
            when {
                isAtlasWord && atlasLayout != null && atlasBundle != null -> {
                    val topLeft = pos + anchorRef.offset
                    flightController.registerWord(
                        mode = ReaderMode.Guided,
                        entry = WordFlightEntry(
                            key = flightKey,
                            text = word.displayText,
                            annotatedText = null,
                            anchorX = topLeft.x + atlasLayout.boxWidthPx * 0.5f,
                            baselineY = topLeft.y + atlasLayout.firstBaselinePx,
                            widthPx = atlasLayout.boxWidthPx,
                            heightPx = atlasLayout.boxHeightPx,
                            baselineOffsetPx = atlasLayout.firstBaselinePx.toFloat(),
                            fontSizePx = fontSizePx,
                            textStyle = resolvedArabicStyle,
                            isFocused = isInFocusedChunk,
                            atlasBundle = atlasBundle,
                            atlasLayout = atlasLayout,
                            atlasColor = resolvedArabicStyle.color,
                        ),
                    )
                }

                renderKfqpc && layout != null -> {
                    val topLeft = pos + anchorRef.offset
                    val kfqpcStyle = resolvedArabicStyle.copy(
                        fontFamily = kfqpcPageFont,
                        fontFeatureSettings = null,
                    )
                    flightController.registerWord(
                        mode = ReaderMode.Guided,
                        entry = WordFlightEntry(
                            key = flightKey,
                            text = word.scriptGlyphText!!,
                            annotatedText = null,
                            anchorX = topLeft.x + layout.size.width * 0.5f,
                            baselineY = topLeft.y + layout.firstBaseline,
                            widthPx = layout.size.width.toFloat(),
                            heightPx = layout.size.height.toFloat(),
                            baselineOffsetPx = layout.firstBaseline,
                            fontSizePx = fontSizePx,
                            textStyle = kfqpcStyle,
                            isFocused = isInFocusedChunk,
                            cachedLayout = layout,
                        ),
                    )
                }

                layout != null -> {
                    val topLeft = pos + anchorRef.offset
                    flightController.registerWord(
                        mode = ReaderMode.Guided,
                        entry = WordFlightEntry(
                            key = flightKey,
                            text = word.displayText,
                            annotatedText = renderLayers.base,
                            crispOverlayText = renderLayers.crispOverlay,
                            crispAlignLeft = renderLayers.crispAlignLeft,
                            anchorX = topLeft.x + layout.size.width * 0.5f,
                            baselineY = topLeft.y + layout.firstBaseline,
                            widthPx = layout.size.width.toFloat(),
                            heightPx = layout.size.height.toFloat(),
                            baselineOffsetPx = layout.firstBaseline,
                            fontSizePx = fontSizePx,
                            textStyle = resolvedArabicStyle,
                            isFocused = isInFocusedChunk,
                            cachedLayout = if (renderLayers.isolatedMarkOverlays.isEmpty()) layout else null,
                            cachedCrispLayout = anchorRef.crispLayout,
                        ),
                    )
                }
            }
        }
    }

    if (trackPosition) {
        SideEffect {
            syncWordAnchors()
        }
    }

    // Authentic MSI Arabic Word — font-size-proportional horizontal padding (~0.24em total gap
    // between adjacent words inside a chunk) prevents leftward LPMQ tail overhangs (final م, و, ر, ي)
    // from touching the next word's leading kasrah/letters at any zoom level.
    // Custom Layout explicitly exports ONLY the main Arabic word's FirstBaseline so overhead cues
    // (هْ / Madd badges) can NEVER hijack FlowRow's alignByBaseline() via FirstBaseline's min merger.
    val wordHorizontalPadding = (arabicFontSp * 0.11f).dp.coerceAtLeast(3.dp)
    Layout(
        modifier = modifier.padding(horizontal = wordHorizontalPadding),
        content = {
            val hasIsolatedMarks = renderLayers.isolatedMarkOverlays.isNotEmpty() &&
                    renderLayers.baseWithoutIsolatedMarks != null
            val effectiveBaseText = renderLayers.baseWithoutIsolatedMarks ?: renderLayers.base
            val needsAndroidUnbrokenShaping = supportsUnbrokenArabicShaping() &&
                    hasMultipleColorRuns(effectiveBaseText, baseColor)
            val needsUnifiedCanvas = hasIsolatedMarks ||
                    renderLayers.crispOverlay != null ||
                    renderLayers.taMarbutahBodyOverlay != null ||
                    needsAndroidUnbrokenShaping

            val wordBoxModifier = Modifier
                .layoutId("word")
                .drawBehind {
                    val isFlightGlow = flightController != null && flightController.isWordLandedHighlight(flightKey)
                    if (isAudioWordActive || isFlightGlow) {
                        val glowAlpha = if (isAudioWordActive) 1f else flightController!!.landedHighlightAlpha.value.coerceIn(0f, 1f)
                        val padX = if (isAudioWordActive) 5.dp.toPx() else 4.dp.toPx()
                        val padY = if (isAudioWordActive) 3.dp.toPx() else 2.dp.toPx()
                        val radius = if (isAudioWordActive) 9.dp.toPx() else 8.dp.toPx()
                        val baselineY = anchorRef.layout?.firstBaseline
                            ?: anchorRef.atlasLayout?.firstBaselinePx?.toFloat()
                            ?: (size.height * 0.72f)
                        val top = (baselineY - fontSizePx * 0.94f - padY).coerceAtLeast(0f)
                        val h = fontSizePx * 1.32f + padY * 2f
                        val fill = when {
                            isAudioWordActive && isDark -> Color(0xFF47423C)
                            isAudioWordActive -> Color(0xFFDDD4C0)
                            isDark -> Color(0xFF33302C).alpha(0.85f * glowAlpha)
                            else -> Color(0xFFEAE4D7).alpha(glowAlpha)
                        }
                        val border = when {
                            isAudioWordActive && isDark -> Color(0xFFA8A29E).alpha(0.90f)
                            isAudioWordActive -> Color(0xFF78716C).alpha(0.85f)
                            isDark -> Color(0xFFA8A29E).alpha(0.65f * glowAlpha)
                            else -> Color(0xFF78716C).alpha(0.55f * glowAlpha)
                        }
                        val strokeW = if (isAudioWordActive) 1.4.dp.toPx() else 1.dp.toPx()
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
                            style = Stroke(width = strokeW),
                        )
                    }
                }
                .then(
                    if (flightController != null) {
                        Modifier.drawWithContent {
                            if (!flightController.isTargetWordHidden(ReaderMode.Guided, flightKey)) {
                                drawContent()
                            }
                        }
                    } else {
                        Modifier
                    }
                )
            when {
                isAtlasWord -> {
                    QuranAtlasText(
                        placements = word.atlasPlacements!!,
                        bundle = atlasBundle!!,
                        fontSize = resolvedArabicStyle.fontSize,
                        lineHeight = resolvedArabicStyle.lineHeight,
                        color = resolvedArabicStyle.color,
                        onAtlasLayout = if (trackPosition) { al ->
                            anchorRef.atlasLayout = al
                            anchorRef.layout = null
                            anchorRef.crispLayout = null
                            anchorRef.offset = Offset.Zero
                            syncWordAnchors()
                        } else null,
                        modifier = wordBoxModifier.then(
                            if (trackPosition) {
                                Modifier.onGloballyPositioned { coords ->
                                    if (!coords.isAttached) return@onGloballyPositioned
                                    anchorRef.rootPos = coords.positionInRoot()
                                    syncWordAnchors()
                                }
                            } else {
                                Modifier
                            }
                        ),
                    )
                }

                renderKfqpc -> {
                    Text(
                        text = word.scriptGlyphText!!,
                        style = resolvedArabicStyle.copy(
                            fontFamily = kfqpcPageFont,
                            fontFeatureSettings = null,
                        ),
                        softWrap = false,
                        maxLines = 1,
                        onTextLayout = { layout ->
                            anchorRef.layout = layout
                            anchorRef.crispLayout = null
                            anchorRef.offset = Offset.Zero
                            if (needsCueLayout && cueLayoutState !== layout) {
                                cueLayoutState = layout
                            }
                            if (trackPosition) {
                                syncWordAnchors()
                            }
                        },
                        modifier = wordBoxModifier.then(
                            if (trackPosition) {
                                Modifier.onGloballyPositioned { coords ->
                                    if (!coords.isAttached) return@onGloballyPositioned
                                    anchorRef.rootPos = coords.positionInRoot()
                                    syncWordAnchors()
                                }
                            } else {
                                Modifier
                            }
                        ),
                    )
                }

                needsUnifiedCanvas -> {
                    GuidedWordOverlayCanvas(
                        baseText = renderLayers.baseWithoutIsolatedMarks ?: renderLayers.base,
                        crispOverlay = renderLayers.crispOverlay,
                        crispAlignLeft = renderLayers.crispAlignLeft,
                        taMarbutahBodyOverlay = renderLayers.taMarbutahBodyOverlay,
                        taMarbutahAlignLeft = renderLayers.taMarbutahAlignLeft,
                        isolatedMarkOverlays = renderLayers.isolatedMarkOverlays,
                        arabicTextStyle = resolvedArabicStyle,
                        modifier = wordBoxModifier,
                        onAnchorPositioned = if (trackPosition) { pos ->
                            anchorRef.rootPos = pos
                            syncWordAnchors()
                        } else null,
                        onAnchorLayout = if (trackPosition || needsCueLayout || isAudioWordActive) {
                            { layout, crispLayout, offset ->
                                anchorRef.layout = layout
                                anchorRef.crispLayout = crispLayout
                                anchorRef.offset = offset
                                if (needsCueLayout && cueLayoutState !== layout) {
                                    cueLayoutState = layout
                                }
                                if (trackPosition) {
                                    syncWordAnchors()
                                }
                            }
                        } else null,
                    )
                }

                else -> {
                    Text(
                        text = renderLayers.base,
                        style = resolvedArabicStyle,
                        softWrap = false,
                        maxLines = 1,
                        onTextLayout = { layout ->
                            anchorRef.layout = layout
                            anchorRef.crispLayout = null
                            anchorRef.offset = Offset.Zero
                            if (needsCueLayout && cueLayoutState !== layout) {
                                cueLayoutState = layout
                            }
                            if (trackPosition) {
                                syncWordAnchors()
                            }
                        },
                        modifier = wordBoxModifier.then(
                            if (trackPosition) {
                                Modifier.onGloballyPositioned { coords ->
                                    if (!coords.isAttached) return@onGloballyPositioned
                                    anchorRef.rootPos = coords.positionInRoot()
                                    syncWordAnchors()
                                }
                            } else {
                                Modifier
                            }
                        ),
                    )
                }
            }

            if (showIqlabCue || gharibBadge != null) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.layoutId("overhead"),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showIqlabCue) {
                            Text(
                                text = "م",
                                fontFamily = arabicTextStyle.fontFamily,
                                fontSize = cueArabicFontSp.sp,
                                lineHeight = (cueArabicFontSp * 1.15f).sp,
                                color = ghunnahBlue,
                                maxLines = 1,
                                softWrap = false,
                            )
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
                    }
                }
            }

            // Subscript Nun Wiqayah (نِ) at the bottom under opening Alif — matches authentic
            // Kemenag Mushaf Standar Indonesia placement, with no pill box or Latin clutter.
            if (showNunWiqayahCue) {
                val nunColor = baseColor.alpha(if (isDark) 0.80f else 0.76f)
                val nunArabicSp = (arabicFontSp * 0.46f).coerceIn(11f, 36f)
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
        },
    ) { measurables, constraints ->
        val wordMeasurable = measurables.first { it.layoutId == "word" }
        val badgeMeasurable = measurables.firstOrNull { it.layoutId == "overhead" }
        val nunMeasurable = measurables.firstOrNull { it.layoutId == "nun_wiqayah" }

        // Measure the word at its natural single-line width so extra-long words at 300% on compact
        // phones never truncate; smoothly downscale only when wider than constraints.maxWidth.
        val wordPlaceable = wordMeasurable.measure(
            constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity)
        )
        val maxAvailableWidth = if (constraints.hasBoundedWidth && constraints.maxWidth > 0) {
            constraints.maxWidth
        } else {
            Int.MAX_VALUE
        }
        val wordScale = if (wordPlaceable.width > maxAvailableWidth) {
            maxAvailableWidth.toFloat() / wordPlaceable.width.toFloat()
        } else {
            1f
        }
        anchorRef.scale = wordScale
        val effectiveWordWidth = if (wordScale < 1f) maxAvailableWidth else wordPlaceable.width
        val effectiveWordHeight = if (wordScale < 1f) {
            (wordPlaceable.height * wordScale).roundToInt().coerceAtLeast(1)
        } else {
            wordPlaceable.height
        }
        val effectiveFontSizePx = fontSizePx * wordScale

        val badgePlaceable = badgeMeasurable?.measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val nunPlaceable = nunMeasurable?.measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val width = maxOf(
            effectiveWordWidth,
            badgePlaceable?.width ?: 0,
            nunPlaceable?.width ?: 0,
        )
        val rawWordBaseline = wordPlaceable[FirstBaseline]
        val wordBaseline = if (rawWordBaseline != AlignmentLine.Unspecified) {
            if (wordScale < 1f) (rawWordBaseline * wordScale).roundToInt() else rawWordBaseline
        } else {
            AlignmentLine.Unspecified
        }
        // Trim unused excess descent below baseline so shallow lines stay compact; deep descenders
        // draw unclipped into the pill's per-line descent padding supplied by GuidedChunkFlowLayout.
        val height = if (wordBaseline != AlignmentLine.Unspecified) {
            (wordBaseline + effectiveFontSizePx * 0.44f).roundToInt().coerceAtMost(effectiveWordHeight)
        } else {
            effectiveWordHeight
        }
        val alignmentLines: Map<AlignmentLine, Int> = if (wordBaseline != AlignmentLine.Unspecified) {
            mapOf(FirstBaseline to wordBaseline)
        } else {
            emptyMap()
        }
        layout(width, height, alignmentLines) {
            val wordX = if (layoutDirection == LayoutDirection.Rtl) {
                width - effectiveWordWidth
            } else {
                0
            }
            if (wordScale < 1f) {
                wordPlaceable.placeWithLayer(wordX, 0) {
                    scaleX = wordScale
                    scaleY = wordScale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
            } else {
                wordPlaceable.place(wordX, 0)
            }
            if (badgePlaceable != null) {
                val anchoredX = cueAnchorCharIndex?.let { idx ->
                    val tl = cueLayoutState ?: anchorRef.layout
                    if (tl != null && idx in 0 until tl.layoutInput.text.length) {
                        val box = tl.getBoundingBox(idx)
                        if (box.width > 0f) {
                            val targetCenterX = wordX + (anchorRef.offset.x + (box.left + box.right) / 2f) * wordScale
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
                        (wordX + effectiveWordWidth - badgePlaceable.width)
                            .coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                    }

                    OverheadCueAlign.START -> if (layoutDirection == LayoutDirection.Rtl) {
                        (wordX + effectiveWordWidth - badgePlaceable.width)
                            .coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                    } else {
                        wordX.coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                    }

                    OverheadCueAlign.CENTER -> (wordX + (effectiveWordWidth - badgePlaceable.width) / 2)
                        .coerceIn(0, (width - badgePlaceable.width).coerceAtLeast(0))
                }
                badgePlaceable.place(badgeX, 0)
            }
            if (nunPlaceable != null) {
                val anchoredNunX = (cueLayoutState ?: anchorRef.layout)?.let { tl ->
                    if (tl.layoutInput.text.isNotEmpty()) {
                        val box = tl.getBoundingBox(0)
                        if (box.width > 0f) {
                            val targetCenterX = wordX + (anchorRef.offset.x + (box.left + box.right) / 2f) * wordScale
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
                    val targetSubBaselineY = wordBaseline + effectiveFontSizePx * 0.42f
                    if (nunBaseline != AlignmentLine.Unspecified) {
                        (targetSubBaselineY - nunBaseline).roundToInt()
                    } else {
                        (wordBaseline + effectiveFontSizePx * 0.08f).roundToInt()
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
    return cp == 0x034F ||
            cp == 0x0614 || cp == 0x0615 || cp == 0x0617 ||
            (cp in 0x064B..0x065F) ||
            cp == 0x0670 ||
            (cp in 0x06D6..0x06ED) ||
            cp == 0x089C ||
            (cp in 0x08D4..0x08FF)
}

internal data class IsolatedMarkOverlay(
    val full: AnnotatedString,
    val mask: AnnotatedString,
    val tintColor: Color = Color.Unspecified,
)

/**
 * Unified HarfBuzz-aligned word renderer for words with crisp overlays (stop-harakah dimming,
 * silent tanwin dimming, Ta Marbutah dot dimming) and/or isolated tinted marks (Mad Lazim `ۤ`,
 * Iqlab `ۢ`, Sad→Sin `ۣ`, native MSI Gharib marks `۪/۫/۬`).
 * Measuring all layers with ONE [TextMeasurer], ONE [TextStyle], shared [FirstBaseline], and
 * shared RTL edge guarantees 0px drift across Skia and Android.
 */
@Composable
private fun GuidedWordOverlayCanvas(
    baseText: AnnotatedString,
    crispOverlay: AnnotatedString?,
    crispAlignLeft: Boolean = false,
    taMarbutahBodyOverlay: AnnotatedString?,
    taMarbutahAlignLeft: Boolean,
    isolatedMarkOverlays: List<IsolatedMarkOverlay>,
    arabicTextStyle: TextStyle,
    modifier: Modifier = Modifier,
    onAnchorPositioned: ((Offset) -> Unit)? = null,
    onAnchorLayout: ((TextLayoutResult, TextLayoutResult?, Offset) -> Unit)? = null,
) {
    val textMeasurer = LocalGuidedTextMeasurer.current ?: rememberTextMeasurer()
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val maskFringePx = with(density) { 1.0.dp.toPx() }
    val defaultColor = arabicTextStyle.color

    // On Android (API 31+), shape each layer via TextRunShaper in ONE unbroken HarfBuzz call
    // so ForegroundColorSpan boundaries never strip cross-character GPOS kerning or contextual
    // mark positioning (e.g. `وَّنِسَاۤءً` in 4:1). Desktop (Skia) returns null here and uses
    // TextMeasurer directly.
    val baseShaped = rememberUnbrokenArabicShapedWord(
        annotated = baseText,
        arabicTextStyle = arabicTextStyle,
        defaultColor = defaultColor,
    )
    val crispShaped = if (baseShaped != null && crispOverlay != null) {
        rememberUnbrokenArabicShapedWord(
            annotated = crispOverlay,
            arabicTextStyle = arabicTextStyle,
            defaultColor = defaultColor,
        )
    } else null
    val taBodyShaped = if (baseShaped != null && taMarbutahBodyOverlay != null) {
        rememberUnbrokenArabicShapedWord(
            annotated = taMarbutahBodyOverlay,
            arabicTextStyle = arabicTextStyle,
            defaultColor = defaultColor,
        )
    } else null
    val isolatedShaped = if (baseShaped != null && isolatedMarkOverlays.isNotEmpty()) {
        isolatedMarkOverlays.map { overlay ->
            val fullS = rememberUnbrokenArabicShapedWord(
                annotated = overlay.full,
                arabicTextStyle = arabicTextStyle,
                defaultColor = defaultColor,
                singleColorOverride = overlay.tintColor.takeIf { it != Color.Unspecified },
            )
            val maskS = rememberUnbrokenArabicShapedWord(
                annotated = overlay.mask,
                arabicTextStyle = arabicTextStyle,
                defaultColor = Color.Black,
                singleColorOverride = Color.Black,
            )
            fullS to maskS
        }
    } else emptyList()

    val useUnbrokenDrawing = baseShaped != null &&
        (crispOverlay == null || crispShaped != null) &&
        (taMarbutahBodyOverlay == null || taBodyShaped != null) &&
        (isolatedMarkOverlays.isEmpty() || isolatedShaped.all { it.first != null && it.second != null })

    // When unbroken TextRunShaper drawing is active on Android, measure plain uncolored strings
    // so StaticLayout shapes them in the SAME unbroken HarfBuzz run (matching advance width,
    // baseline, and Pacer/Cue bounding boxes to the sub-pixel).
    val baseMeasureText = remember(baseText, useUnbrokenDrawing) {
        if (useUnbrokenDrawing) AnnotatedString(baseText.text) else baseText
    }
    val crispMeasureText = remember(crispOverlay, useUnbrokenDrawing) {
        crispOverlay?.let { if (useUnbrokenDrawing) AnnotatedString(it.text) else it }
    }
    val taBodyMeasureText = remember(taMarbutahBodyOverlay, useUnbrokenDrawing) {
        taMarbutahBodyOverlay?.let { if (useUnbrokenDrawing) AnnotatedString(it.text) else it }
    }

    val baseLayout = remember(baseMeasureText, arabicTextStyle, layoutDirection) {
        textMeasurer.measure(
            text = baseMeasureText,
            style = arabicTextStyle,
            softWrap = false,
            maxLines = 1,
            layoutDirection = layoutDirection,
        )
    }
    val crispLayout = remember(crispMeasureText, arabicTextStyle, layoutDirection) {
        crispMeasureText?.let {
            textMeasurer.measure(
                text = it,
                style = arabicTextStyle,
                softWrap = false,
                maxLines = 1,
                layoutDirection = layoutDirection,
            )
        }
    }
    val taBodyLayout = remember(taBodyMeasureText, arabicTextStyle, layoutDirection) {
        taBodyMeasureText?.let {
            textMeasurer.measure(
                text = it,
                style = arabicTextStyle,
                softWrap = false,
                maxLines = 1,
                layoutDirection = layoutDirection,
            )
        }
    }
    val isolatedLayouts = remember(isolatedMarkOverlays, useUnbrokenDrawing, arabicTextStyle, layoutDirection) {
        isolatedMarkOverlays.map { overlay ->
            val fullSource = if (useUnbrokenDrawing) AnnotatedString(overlay.full.text) else overlay.full
            val maskSource = if (useUnbrokenDrawing) AnnotatedString(overlay.mask.text) else overlay.mask
            val fullL = textMeasurer.measure(
                text = fullSource,
                style = arabicTextStyle,
                softWrap = false,
                maxLines = 1,
                layoutDirection = layoutDirection,
            )
            val maskL = if (useUnbrokenDrawing) {
                fullL
            } else {
                textMeasurer.measure(
                    text = maskSource,
                    style = arabicTextStyle,
                    softWrap = false,
                    maxLines = 1,
                    layoutDirection = layoutDirection,
                )
            }
            fullL to maskL
        }
    }

    val shapedMaxWidthPx = if (useUnbrokenDrawing) {
        maxOf(
            ceil(baseShaped!!.advanceWidthPx).toInt(),
            crispShaped?.let { ceil(it.advanceWidthPx).toInt() } ?: 0,
            taBodyShaped?.let { ceil(it.advanceWidthPx).toInt() } ?: 0,
            isolatedShaped.maxOfOrNull { ceil(it.first!!.advanceWidthPx).toInt() } ?: 0,
        )
    } else 0
    val widthPx = maxOf(
        baseLayout.size.width,
        crispLayout?.size?.width ?: 0,
        taBodyLayout?.size?.width ?: 0,
        isolatedLayouts.maxOfOrNull { it.first.size.width } ?: 0,
        shapedMaxWidthPx,
    )
    val targetBaseline = maxOf(
        baseLayout.firstBaseline,
        crispLayout?.firstBaseline ?: 0f,
        taBodyLayout?.firstBaseline ?: 0f,
        isolatedLayouts.maxOfOrNull { it.first.firstBaseline } ?: 0f,
    )
    val maxBelowBaseline = maxOf(
        baseLayout.size.height - baseLayout.firstBaseline,
        crispLayout?.let { it.size.height - it.firstBaseline } ?: 0f,
        taBodyLayout?.let { it.size.height - it.firstBaseline } ?: 0f,
        isolatedLayouts.maxOfOrNull { it.first.size.height - it.first.firstBaseline } ?: 0f,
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

    fun leftXFor(advanceWidthPx: Float): Float =
        if (layoutDirection == LayoutDirection.Rtl) {
            (widthPx - advanceWidthPx).coerceAtLeast(0f)
        } else {
            0f
        }

    val anchorLayoutResult = isolatedLayouts.firstOrNull()?.first ?: baseLayout
    if (onAnchorLayout != null) {
        val anchorOffset = offsetFor(anchorLayoutResult)
        SideEffect {
            onAnchorLayout(anchorLayoutResult, crispLayout, anchorOffset)
        }
    }

    Box(
        modifier = modifier
            .size(width = canvasWidthDp, height = canvasHeightDp)
            .then(
                if (onAnchorPositioned != null) {
                    Modifier.onGloballyPositioned { coords ->
                        if (!coords.isAttached) return@onGloballyPositioned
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
            if (useUnbrokenDrawing) {
                val baseS = baseShaped!!
                drawUnbrokenArabicShapedWord(
                    shaped = baseS,
                    leftX = leftXFor(baseS.advanceWidthPx),
                    baselineY = targetBaseline,
                )
                if (crispShaped != null) {
                    val crispLeftX = if (crispAlignLeft) {
                        leftXFor(baseS.advanceWidthPx)
                    } else {
                        leftXFor(crispShaped.advanceWidthPx)
                    }
                    drawUnbrokenArabicShapedWord(
                        shaped = crispShaped,
                        leftX = crispLeftX,
                        baselineY = targetBaseline,
                    )
                }
                if (taBodyShaped != null) {
                    val taLeftX = if (taMarbutahAlignLeft) {
                        leftXFor(baseS.advanceWidthPx)
                    } else {
                        leftXFor(taBodyShaped.advanceWidthPx)
                    }
                    drawUnbrokenArabicShapedWord(
                        shaped = taBodyShaped,
                        leftX = taLeftX,
                        baselineY = targetBaseline,
                    )
                }
            } else {
                drawText(textLayoutResult = baseLayout, topLeft = offsetFor(baseLayout))
                if (crispLayout != null) {
                    val crispOffset = if (crispAlignLeft) {
                        Offset(offsetFor(baseLayout).x, targetBaseline - crispLayout.firstBaseline)
                    } else {
                        offsetFor(crispLayout)
                    }
                    drawText(textLayoutResult = crispLayout, topLeft = crispOffset)
                }
                if (taBodyLayout != null) {
                    val taOffset = if (taMarbutahAlignLeft) {
                        Offset(offsetFor(baseLayout).x, targetBaseline - taBodyLayout.firstBaseline)
                    } else {
                        offsetFor(taBodyLayout)
                    }
                    drawText(textLayoutResult = taBodyLayout, topLeft = taOffset)
                }
            }
        }
        if (useUnbrokenDrawing) {
            isolatedShaped.forEach { (fullS, maskS) ->
                if (fullS != null && maskS != null) {
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
                    ) {
                        val maskLeftX = leftXFor(maskS.advanceWidthPx)
                        drawUnbrokenArabicShapedWord(
                            shaped = fullS,
                            leftX = leftXFor(fullS.advanceWidthPx),
                            baselineY = targetBaseline,
                        )
                        drawUnbrokenArabicShapedWord(
                            shaped = maskS,
                            leftX = maskLeftX,
                            baselineY = targetBaseline,
                            dstOut = true,
                        )
                        drawUnbrokenArabicShapedWord(
                            shaped = maskS,
                            leftX = maskLeftX,
                            baselineY = targetBaseline,
                            dstOut = true,
                            strokeWidthPx = maskFringePx,
                        )
                    }
                }
            }
        } else {
            isolatedLayouts.forEach { (fullL, maskL) ->
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
                ) {
                    val maskOffset = offsetFor(maskL)
                    drawText(textLayoutResult = fullL, topLeft = offsetFor(fullL))
                    drawText(
                        textLayoutResult = maskL,
                        topLeft = maskOffset,
                        blendMode = BlendMode.DstOut,
                    )
                    drawText(
                        textLayoutResult = maskL,
                        topLeft = maskOffset,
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
}

@Composable
private fun GuidedSurahSeparator(
    surahNo: Int,
    arabicFontFamily: FontFamily?,
    arabicFontFeatureSettings: String?,
    arabicSizeMult: Float = 1f,
    effectiveScript: String = QuranScripts.LPMQ_MSI,
    isDark: Boolean = false,
) {
    val surahMeta by produceState<SurahWithLocalizations?>(null, surahNo) {
        value = withContext(Dispatchers.IO) {
            DatabaseProvider.getQuranRepository().getSurahWithLocalizations(surahNo)
        }
    }
    val bismillahDisplay by produceState<GuidedScriptLoader.BismillahDisplay?>(
        initialValue = null,
        surahNo,
        effectiveScript,
        isDark,
    ) {
        value = if (surahNo != 1 && surahNo != 9) {
            GuidedScriptLoader.loadBismillah(effectiveScript, isDark)
        } else {
            null
        }
    }
    val atlasBundle = if (effectiveScript == QuranScripts.DK_INDOPAK) LocalQuranAtlasBundle.current else null

    val surahName = surahMeta?.getCurrentName()
    val surahMeaning = surahMeta?.getCurrentMeaning()?.takeIf { it.isNotBlank() }
    val isMeccan = surahMeta?.surah?.revelationType == RevelationType.meccan
    val ayahCount = surahMeta?.surah?.ayahCount ?: QuranMeta.getChapterVerseCount(surahNo)
    val revelationLabel = stringResource(
        if (isMeccan) Res.string.strTitleMakki else Res.string.strTitleMadani,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = if (surahMeta != null) {
                "$surahNo · ${stringResource(Res.string.guided_surah_header_meta, revelationLabel, ayahCount)}"
            } else {
                surahNo.toString()
            },
            style = typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Text(
            text = surahName ?: "Surah $surahNo",
            style = typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        if (surahMeaning != null) {
            Text(
                text = surahMeaning,
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        Platform.navigator.navigate(
                            AppRoute.Screen(
                                screen = AppRoutes.CHAP_INFO,
                                extras = mapOf(Keys.READER_KEY_CHAPTER_NO to surahNo),
                            )
                        )
                    }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_info),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(Res.string.guided_surah_header_info),
                    style = typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        Platform.navigator.navigate(
                            AppRoute.Screen(
                                screen = AppRoutes.TAFSIR,
                                extras = mapOf(
                                    Keys.READER_KEY_CHAPTER_NO to surahNo,
                                    Keys.READER_KEY_VERSE_NO to 1,
                                ),
                            )
                        )
                    }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_book_open_text),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(Res.string.guided_surah_header_tafsir),
                    style = typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }

        val resolvedBismillah = bismillahDisplay
        if (resolvedBismillah != null && resolvedBismillah.text.isNotBlank()) {
            val scriptScale = effectiveScript.getQuranScriptVerseTextSizeMediumSp() / 28f
            val bismillahSp = (26f * scriptScale * arabicSizeMult).coerceIn(18f, 68f)
            val bismillahTopPadding = (10f + (bismillahSp - 26f).coerceAtLeast(0f) * 0.35f).dp
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                if (effectiveScript == QuranScripts.DK_INDOPAK &&
                    atlasBundle != null &&
                    !resolvedBismillah.atlasPlacements.isNullOrEmpty()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = bismillahTopPadding, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(
                            space = (bismillahSp * 0.22f).dp,
                            alignment = Alignment.CenterHorizontally,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (placements in resolvedBismillah.atlasPlacements) {
                            QuranAtlasText(
                                placements = placements,
                                bundle = atlasBundle,
                                fontSize = bismillahSp.sp,
                                lineHeight = (bismillahSp * 1.96f).sp,
                                color = colorScheme.onBackground,
                            )
                        }
                    }
                } else {
                    val kfqpcFont = if (effectiveScript == QuranScripts.KFQPC_V2 && resolvedBismillah.mushafPageNo > 0) {
                        remember(resolvedBismillah.mushafPageNo, isDark) {
                            FontResolver.fontFamily(QuranScripts.KFQPC_V2, resolvedBismillah.mushafPageNo, isDark)
                        }
                    } else null
                    val finalFont = if (kfqpcFont != null && kfqpcFont != FontFamily.Default) {
                        kfqpcFont
                    } else {
                        arabicFontFamily
                    }
                    val finalText = if (effectiveScript == QuranScripts.KFQPC_V2 && (kfqpcFont == null || kfqpcFont == FontFamily.Default)) {
                        "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ"
                    } else {
                        resolvedBismillah.text
                    }
                    Text(
                        text = finalText,
                        style = TextStyle(
                            fontFamily = finalFont,
                            fontSize = bismillahSp.sp,
                            lineHeight = (bismillahSp * 1.96f).sp,
                            color = colorScheme.onBackground,
                            fontFeatureSettings = if (effectiveScript == QuranScripts.LPMQ_MSI) arabicFontFeatureSettings else null,
                            textAlign = TextAlign.Center,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = bismillahTopPadding, bottom = 4.dp),
                    )
                }
            }
        }
    }
}

internal data class GuidedWordRenderLayers(
    val base: AnnotatedString,
    val crispOverlay: AnnotatedString?,
    val crispAlignLeft: Boolean = false,
    val taMarbutahBodyOverlay: AnnotatedString? = null,
    val taMarbutahAlignLeft: Boolean = false,
    val baseWithoutIsolatedMarks: AnnotatedString? = null,
    val isolatedMarkOverlays: List<IsolatedMarkOverlay> = emptyList(),
    val ghostInsertPos: Int = -1,
    val disableDoubleMimLigature: Boolean = false,
    val disableSpecialWordLigatures: Boolean = false,
    val disableLigaFeature: Boolean = false,
)

private data class LpmqSplitLigatureFlags(
    val disableDoubleMim: Boolean = false,
    val disableSpecialWords: Boolean = false,
) {
    companion object {
        val NONE = LpmqSplitLigatureFlags()
    }
}

/**
 * LPMQ-specific safeguard: LPMQ Isep Misbah packs a handful of multi-letter sequences into single
 * ligature glyphs (`مم` -> `uniFCD1` in `ss05`; `لله` -> `uniFDF2`, `اللهم` -> `allahumma`,
 * `فلله` -> `falillahi`, `كلا` -> `_1124` in `ss09`). When Guided Mode places a color boundary
 * strictly inside one of those ligatures (e.g., black `مَ` + dimmed `مًا` in `7:160 اُمَمًا`),
 * Skia vertically clip-splits the single glyph and Android drops out of unbroken `TextRunShaper`.
 * Disabling only the affected stylistic set (`ss05 0` or `ss09 0`) preserves authentic cursive
 * joining while separating each letter into its own HarfBuzz cluster.
 */
private fun detectColorSplitInsideLpmqLigature(
    text: String,
    colorBoundaries: Set<Int>,
): LpmqSplitLigatureFlags {
    if (colorBoundaries.isEmpty() || text.length < 2) return LpmqSplitLigatureFlags.NONE
    val baseChars = ArrayList<Char>(text.length)
    val baseIndices = ArrayList<Int>(text.length)
    for (i in text.indices) {
        if (!isArabicCombiningMark(text[i])) {
            baseChars.add(text[i])
            baseIndices.add(i)
        }
    }
    if (baseChars.size < 2) return LpmqSplitLigatureFlags.NONE

    fun hasBoundaryStrictlyBetween(firstBasePos: Int, lastBasePos: Int): Boolean {
        val startCharIdx = baseIndices[firstBasePos]
        val endCharIdx = baseIndices[lastBasePos]
        return colorBoundaries.any { it in (startCharIdx + 1)..endCharIdx }
    }

    var splitDoubleMim = false
    var splitSpecialWords = false

    for (i in baseChars.indices) {
        // 1. Consecutive Mim + Mim (`مم` -> uniFCD1 in ss05: اُمَمًا, وَمِمَّا, مِمَّنْ, etc.)
        if (!splitDoubleMim &&
            i + 1 < baseChars.size &&
            baseChars[i] == '\u0645' && baseChars[i + 1] == '\u0645' &&
            hasBoundaryStrictlyBetween(i, i + 1)
        ) {
            splitDoubleMim = true
        }
        // 2. Lafzul Jalalah (`لله` -> uniFDF2, `فلله` -> falillahi, `اللهم` -> allahumma in ss09)
        if (!splitSpecialWords &&
            i + 2 < baseChars.size &&
            baseChars[i] == '\u0644' && baseChars[i + 1] == '\u0644' && baseChars[i + 2] == '\u0647'
        ) {
            val startPos = when {
                i > 0 && baseChars[i - 1] == '\u0641' -> i - 1 // فَلِلّٰهِ
                i > 0 && (baseChars[i - 1] == '\u0627' || baseChars[i - 1] == '\u0671') &&
                    i + 3 < baseChars.size && baseChars[i + 3] == '\u0645' -> i - 1 // اللّٰهُمَّ
                else -> i
            }
            val endPos = if (i + 3 < baseChars.size && baseChars[i + 3] == '\u0645') i + 3 else i + 2
            if (hasBoundaryStrictlyBetween(startPos, endPos)) splitSpecialWords = true
        }
        // 3. Kaf + Lam + Alif (`كلا` -> _1124 in ss09: فَكُلَا, كُلَا, وَكُلَا)
        if (!splitSpecialWords &&
            i + 2 < baseChars.size &&
            baseChars[i] == '\u0643' && baseChars[i + 1] == '\u0644' && baseChars[i + 2] == '\u0627' &&
            hasBoundaryStrictlyBetween(i, i + 2)
        ) {
            splitSpecialWords = true
        }
        if (splitDoubleMim && splitSpecialWords) break
    }
    return if (splitDoubleMim || splitSpecialWords) {
        LpmqSplitLigatureFlags(
            disableDoubleMim = splitDoubleMim,
            disableSpecialWords = splitSpecialWords,
        )
    } else {
        LpmqSplitLigatureFlags.NONE
    }
}

private const val SMALL_HIGH_MADDA_CHAR = '\u06E4'

private fun isArabicCombiningMark(ch: Char): Boolean {
    val cp = ch.code
    return cp == 0x034F ||
            cp == 0x0614 || cp == 0x0615 || cp == 0x0617 ||
            (cp in 0x064B..0x065F) ||
            cp == 0x0670 ||
            (cp in 0x06D6..0x06ED && cp != 0x06DE && cp != 0x06E9) ||
            cp == 0x089C ||
            (cp in 0x08D4..0x08FF)
}

private fun isTanwinDimEnabled(
    dim: PartialTanwinDim,
    config: GuidedReadingConfig,
): Boolean = when (dim.reason) {
    TanwinDimReason.IDGHAM -> config.dimTanwinIdgham
    TanwinDimReason.MAD_IWAD -> config.dimTanwinMadIwad
    TanwinDimReason.NUN_WIQAYAH -> config.dimTanwinNunWiqayah
    TanwinDimReason.IQLAB -> config.dimIqlabSilentNun
}

internal fun buildGuidedWordRenderLayers(
    word: GuidedWord,
    baseColor: Color,
    ghunnahColor: Color,
    qalqalahColor: Color,
    madd6WaveColor: Color,
    gharibAmberColor: Color,
    config: GuidedReadingConfig,
    ligaturesDisabled: Boolean = false,
    isDesktop: Boolean = Platform.environment.isDesktop,
    isLpmqScript: Boolean = !word.isUthmaniEncoding,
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

    // Preserve LPMQ Lafzul Jalalah ligatures (`لله` -> uniFDF2, `فَلِلّٰهِ` -> falillahi in ss09)
    // when STOP_HARAKAH lands on final `ه`: expand stopClusterBaseStart back to the start of the
    // unbroken ligature so Layer 1 (dimmed + stop harakah) and Layer 2 (crisp without stop harakah)
    // both shape the exact same `uniFDF2`/`falillahi` glyph with 0px drift and never force `ss09 0`.
    if (isLpmqScript && stopClusterBaseStart in text.indices && text[stopClusterBaseStart] == '\u0647') {
        fun prevBaseIndex(beforeIdx: Int): Int {
            var idx = beforeIdx - 1
            while (idx >= 0 && isArabicCombiningMark(text[idx])) idx--
            return idx
        }
        val secondLamIdx = prevBaseIndex(stopClusterBaseStart)
        val firstLamIdx = if (secondLamIdx >= 0) prevBaseIndex(secondLamIdx) else -1
        if (secondLamIdx >= 0 && firstLamIdx >= 0 &&
            text[secondLamIdx] == '\u0644' && text[firstLamIdx] == '\u0644'
        ) {
            val faIdx = prevBaseIndex(firstLamIdx)
            val ligStart = if (faIdx >= 0 && text[faIdx] == '\u0641') faIdx else firstLamIdx
            val hasSpecialColorInsideLigature = mappedSpans.any { span ->
                val active = when (span.role) {
                    CharVisualRole.SILENT_LETTER -> config.silentDimAlpha < 0.99f
                    CharVisualRole.GHUNNAH_ACCENT -> config.ghunnahAccentEnabled
                    CharVisualRole.QALQALAH -> config.qalqalahDotEnabled
                    else -> false
                }
                active && span.startIndex < stopClusterBaseStart && span.endIndexExclusive > ligStart
            }
            if (!hasSpecialColorInsideLigature) {
                stopClusterBaseStart = ligStart
            }
        }
    }

    // Ta Marbutah dot dimming at stops (ة -> visually ه with dimmed ghost 2 dots):
    // Verified bit-for-bit identical body outlines between ة and ه across all 999 unique Ta Marbutah
    // words in LPMQ Isep Misbah (isolated ة, final ـة, and ta.marbuta.setelah.lam).
    val taMarbutahDotDimIdx = if (
        config.dimTaMarbutahDots &&
        config.silentDimAlpha < 0.99f &&
        word.stopEnding == StopEndingTreatment.TA_MARBUTAH_TO_HA
    ) {
        text.lastIndexOf('\u0629')
    } else {
        -1
    }
    if (taMarbutahDotDimIdx >= 0 && stopClusterBaseStart < 0) {
        // Ensure Layer 1 dims the entire ة cluster (dots + ending harakah) so Layer 2b can paint crisp dotless ه
        stopClusterBaseStart = taMarbutahDotDimIdx
    }
    val taMarbutahAlignLeft = if (taMarbutahDotDimIdx >= 0) {
        var prevBaseIdx = taMarbutahDotDimIdx - 1
        while (prevBaseIdx >= 0 && isArabicCombiningMark(text[prevBaseIdx])) prevBaseIdx--
        val prevBase = text.getOrNull(prevBaseIdx)
        prevBase == null || prevBase in setOf(
            '\u0627', '\u0623', '\u0625', '\u0622', '\u0621', '\u0671', // alif/hamzah forms
            '\u062F', '\u0630', '\u0631', '\u0632', '\u0648', '\u0624', // د ذ ر ز و ؤ
            '\u0629', '\u0649', // ة ى
        )
    } else {
        false
    }

    val activeTanwinDim = mappedTanwinDim?.takeIf {
        config.silentDimAlpha < 0.99f && isTanwinDimEnabled(it, config)
    }

    // LPMQ two-layer stacked Mim-Mim (`uniFCD1`) Ghunnah safeguard:
    // On Skia (Desktop), single-pass color spans preserve the stacked `مِمَّ` ligature and clip
    // the right prong of the blue shaddah, so we paint the whole `مِمَّ` blue on Layer 1 and
    // repaint `مِ` black on Layer 2.
    // On Android (Minikin/StaticLayout), a ForegroundColorSpan split between `مِ` and `مَّ` breaks
    // the stacked ligature into side-by-side mims: keeping Layer 1 unbroken while splitting Layer 2
    // causes stacked + unstacked layers to collide and jumble (e.g. وَمِمَّا in 2:3). Skipping the
    // 2-layer trick on Android lets single-pass shaping render clean, unclipped `مِـمَّ`.
    val splitMimGhunnahLigatures: List<Pair<Int, Int>> = if (
        isLpmqScript &&
        config.ghunnahAccentEnabled &&
        !ligaturesDisabled &&
        isDesktop
    ) {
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
    val splitLigatureFlags = if (isLpmqScript) {
        detectColorSplitInsideLpmqLigature(text, activeColorBoundaries)
    } else {
        LpmqSplitLigatureFlags.NONE
    }
    val disableLigaForSadDadTanwin = isLpmqScript &&
        activeTanwinDim != null &&
        activeTanwinDim.tanwinCharIndex in text.indices &&
        text[activeTanwinDim.tanwinCharIndex] == '\u064B' &&
        activeTanwinDim.clusterBaseIndex in text.indices &&
        (text[activeTanwinDim.clusterBaseIndex] == '\u0635' || text[activeTanwinDim.clusterBaseIndex] == '\u0636')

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

    // Collect all isolated-mark groups (each rendered via an offscreen DstOut pass with 0px HarfBuzz drift):
    // 1. Mad Lazim 6-beat violet wave (`ۤ` U+06E4)
    // 2. Iqlab small mim (`ۢ` U+06E2) in Ghunnah accent color when dimIqlabSilentNun is enabled
    // 3. Hafs mandatory ص -> س (`ۣ` U+06E3 + attached harakah on 2:245 وَيَبْصُۣطُ & 7:69 بَصْۣطَةً) in amber
    // 4. Native MSI Gharib marks (`۪` Imalah 11:41, `۫` Ishmam 12:11, `۬` Tashil 41:44) in amber
    val isolatedSpecs = ArrayList<Pair<Set<Int>, Color>>()

    val madd6Spans = if (config.boldMadd6WaveEnabled) {
        mappedSpans.filter { it.role == CharVisualRole.MADD6_WAVE }
    } else emptyList()
    if (madd6Spans.isNotEmpty()) {
        val waveIndices = HashSet<Int>()
        for (span in madd6Spans) {
            val s = span.startIndex.coerceIn(0, text.length)
            val e = span.endIndexExclusive.coerceIn(s, text.length)
            for (i in s until e) {
                val isWaveChar = text[i] == SMALL_HIGH_MADDA_CHAR ||
                    (word.isUthmaniEncoding && text[i] == '\u0653')
                if (isWaveChar) {
                    waveIndices.add(i)
                    // LPMQ ligates dagger alif (`ٰ` U+0670) or fathah (`َ` U+064E) + `ۤ` into
                    // `fatri.madwajib.2` / `fathah.madwajib` (e.g. 10:51 اٰۤلْـٰٔنَ, 89:18 تَحٰۤضُّوْنَ).
                    // Include the immediately preceding vowel mark so Layer 1 + DstOut mask strip
                    // the whole ligature cleanly instead of leaving a duplicated black mark underneath.
                    if (isLpmqScript && i > 0 && (text[i - 1] == '\u0670' || text[i - 1] == '\u064E')) {
                        waveIndices.add(i - 1)
                    }
                }
            }
        }
        if (waveIndices.isNotEmpty()) isolatedSpecs.add(waveIndices to madd6WaveColor)
    }

    if (config.dimIqlabSilentNun && word.hasIqlab) {
        val iqlabMeemIndices = HashSet<Int>()
        for (i in text.indices) {
            if (text[i] == '\u06E2' || text[i] == '\u06ED') iqlabMeemIndices.add(i)
        }
        if (iqlabMeemIndices.isNotEmpty()) {
            val iqlabTint = if (config.ghunnahAccentEnabled) ghunnahColor else baseColor
            isolatedSpecs.add(iqlabMeemIndices to iqlabTint)
        }
    }

    if (config.highlightSadSinCue && (word.surahNo to word.ayahNo) in setOf(2 to 245, 7 to 69)) {
        val sinIndices = HashSet<Int>()
        for (i in text.indices) {
            if (text[i] == '\u06E3' || text[i] == '\u06DC') {
                sinIndices.add(i)
                if (i + 1 < text.length && text[i + 1] in setOf('\u064F', '\u0652', '\u06E1', '\u064E')) {
                    sinIndices.add(i + 1)
                }
            }
        }
        if (sinIndices.isNotEmpty()) isolatedSpecs.add(sinIndices to gharibAmberColor)
    }

    if (config.highlightGharibMarks) {
        val gharibMarkIndices = HashSet<Int>()
        for (i in text.indices) {
            when (text[i]) {
                '\u06EA', '\u06EB' -> gharibMarkIndices.add(i)
                '\u06EC' -> {
                    gharibMarkIndices.add(i)
                    if (i > 0 && text[i - 1] == '\u064E') gharibMarkIndices.add(i - 1)
                }
            }
        }
        if (gharibMarkIndices.isNotEmpty()) isolatedSpecs.add(gharibMarkIndices to gharibAmberColor)
    }

    val allIsolatedIndices = HashSet<Int>()
    for ((indices, _) in isolatedSpecs) allIsolatedIndices.addAll(indices)

    // --- Layer 2: Crisp Overlay for Stop-Harakah, Silent-Tanwin, and/or Stacked Mim-Mim Ligature Recolor ---
    // When Ta Marbutah dot dimming is active on the final cluster, skip repainting ة here so its
    // 2 dots stay dimmed while Layer 2b (`taMarbutahBodyOverlay`) paints crisp dotless `ه` over the body.
    val crispStopClusterBaseStart = if (taMarbutahDotDimIdx >= 0 && stopClusterBaseStart == taMarbutahDotDimIdx) {
        -1
    } else {
        stopClusterBaseStart
    }
    val crispOverlay: AnnotatedString? = if (
        crispStopClusterBaseStart in 0 until text.length ||
        activeTanwinDim != null ||
        splitMimGhunnahLigatures.isNotEmpty()
    ) {
        val stopCharIndices = HashSet<Int>()
        for (span in stopSpans) {
            val s = span.startIndex.coerceIn(0, text.length)
            val e = span.endIndexExclusive.coerceIn(s, text.length)
            for (i in s until e) stopCharIndices.add(i)
        }

        // Map original index -> overlay index while stripping STOP_HARAKAH & isolated marks, and replacing silent tanwin
        val indexMap = IntArray(text.length + 1)
        val overlayText = buildString(text.length) {
            for (i in text.indices) {
                indexMap[i] = length
                if (i in stopCharIndices || i in allIsolatedIndices) continue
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
            // Crisp final base letter on STOP_HARAKAH (non-Ta-Marbutah, or when Ta Marbutah dot dimming is off)
            if (crispStopClusterBaseStart in 0 until text.length) {
                val s = indexMap[crispStopClusterBaseStart]
                val e = overlayText.length
                if (e > s) {
                    addStyle(SpanStyle(color = crispColorForCluster(crispStopClusterBaseStart)), s, e)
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

    // --- Layer 2b: Crisp Dotless `ه` Body Overlay for Ta Marbutah Stop Dot Dimming ---
    val taMarbutahBodyOverlay: AnnotatedString? = if (taMarbutahDotDimIdx in 0 until text.length) {
        val taOverlayText = text.substring(0, taMarbutahDotDimIdx) + '\u0647'
        buildAnnotatedString {
            append(taOverlayText)
            addStyle(SpanStyle(color = transparentNormal), 0, taMarbutahDotDimIdx)
            if (config.ghunnahAccentEnabled) {
                for (span in mappedSpans) {
                    if (span.role == CharVisualRole.GHUNNAH_ACCENT) {
                        val s = span.startIndex.coerceIn(0, taMarbutahDotDimIdx)
                        val e = span.endIndexExclusive.coerceIn(s, taMarbutahDotDimIdx)
                        if (e > s) addStyle(SpanStyle(color = transparentGhunnah), s, e)
                    }
                }
            }
            if (config.qalqalahDotEnabled) {
                for (span in mappedSpans) {
                    if (span.role == CharVisualRole.QALQALAH) {
                        val s = span.startIndex.coerceIn(0, taMarbutahDotDimIdx)
                        val e = span.endIndexExclusive.coerceIn(s, taMarbutahDotDimIdx)
                        if (e > s) addStyle(SpanStyle(color = transparentQalqalah), s, e)
                    }
                }
            }
            if (config.silentDimAlpha < 0.99f) {
                for (span in mappedSpans) {
                    if (span.role == CharVisualRole.SILENT_LETTER) {
                        val s = span.startIndex.coerceIn(0, taMarbutahDotDimIdx)
                        val e = span.endIndexExclusive.coerceIn(s, taMarbutahDotDimIdx)
                        if (e > s) addStyle(SpanStyle(color = transparentSilent), s, e)
                    }
                }
            }
            addStyle(SpanStyle(color = crispColorForCluster(taMarbutahDotDimIdx)), taMarbutahDotDimIdx, taOverlayText.length)
        }
    } else null

    // --- Layer 3: Isolated Tinted Mark Overlays (Mad Lazim ۤ, Iqlab ۢ, Sad→Sin ۣ, Gharib marks ۪/۫/۬) ---
    var baseWithoutIsolatedMarks: AnnotatedString? = null
    val isolatedMarkOverlays = ArrayList<IsolatedMarkOverlay>(isolatedSpecs.size)

    if (allIsolatedIndices.isNotEmpty()) {
        fun nudgeRgb(color: Color, delta: Int): Color {
            val b = ((color.blue * 255f).roundToInt() xor delta).coerceIn(0, 255)
            return color.copy(blue = b / 255f)
        }

        fun buildStyled(
            source: String,
            indexMap: IntArray?,
            normalColor: Color,
            ghunnahCol: Color,
            qalqalahCol: Color,
            silentCol: Color,
            stopCol: Color,
        ): AnnotatedString = buildAnnotatedString {
            fun mapIdx(i: Int): Int {
                val clamped = i.coerceIn(0, text.length)
                return indexMap?.get(clamped) ?: clamped
            }
            append(source)
            addStyle(SpanStyle(color = normalColor), 0, source.length)
            if (config.ghunnahAccentEnabled) {
                for (span in mappedSpans) {
                    if (span.role == CharVisualRole.GHUNNAH_ACCENT) {
                        val s = mapIdx(span.startIndex)
                        val e = mapIdx(span.endIndexExclusive)
                        if (e > s) addStyle(SpanStyle(color = ghunnahCol), s, e)
                    }
                }
            }
            if (config.qalqalahDotEnabled) {
                for (span in mappedSpans) {
                    if (span.role == CharVisualRole.QALQALAH) {
                        val s = mapIdx(span.startIndex)
                        val e = mapIdx(span.endIndexExclusive)
                        if (e > s) addStyle(SpanStyle(color = qalqalahCol), s, e)
                    }
                }
            }
            if (config.silentDimAlpha < 0.99f) {
                for (span in mappedSpans) {
                    if (span.role == CharVisualRole.SILENT_LETTER) {
                        val s = mapIdx(span.startIndex)
                        val e = mapIdx(span.endIndexExclusive)
                        if (e > s) addStyle(SpanStyle(color = silentCol), s, e)
                    }
                }
            }
            if (stopClusterBaseStart in 0 until text.length) {
                val s = mapIdx(stopClusterBaseStart)
                if (source.length > s) addStyle(SpanStyle(color = stopCol), s, source.length)
            }
            if (activeTanwinDim != null) {
                val s = mapIdx(activeTanwinDim.clusterBaseIndex)
                val e = mapIdx(activeTanwinDim.clusterEndExclusive)
                if (e > s) addStyle(SpanStyle(color = stopCol), s, e)
            }
        }

        val baseStripMap = IntArray(text.length + 1)
        val baseStripString = buildString(text.length) {
            for (i in text.indices) {
                baseStripMap[i] = length
                if (i !in allIsolatedIndices) append(text[i])
            }
            baseStripMap[text.length] = length
        }
        baseWithoutIsolatedMarks = buildStyled(
            source = baseStripString,
            indexMap = baseStripMap,
            normalColor = baseColor,
            ghunnahCol = ghunnahColor,
            qalqalahCol = qalqalahColor,
            silentCol = dimColor,
            stopCol = dimColor,
        )

        val maskNormal = Color(0xFF000000)
        val maskGhunnah = Color(0xFF000001)
        val maskQalqalah = Color(0xFF000002)
        val maskSilent = Color(0xFF000003)
        val maskStop = Color(0xFF000004)

        for ((targetIndices, tintColor) in isolatedSpecs) {
            val fullAnnotated = buildStyled(
                source = text,
                indexMap = null,
                normalColor = tintColor,
                ghunnahCol = nudgeRgb(tintColor, 1),
                qalqalahCol = nudgeRgb(tintColor, 2),
                silentCol = nudgeRgb(tintColor, 3),
                stopCol = nudgeRgb(tintColor, 4),
            )
            val maskMap = IntArray(text.length + 1)
            val maskString = buildString(text.length) {
                for (i in text.indices) {
                    maskMap[i] = length
                    if (i !in targetIndices) append(text[i])
                }
                maskMap[text.length] = length
            }
            val maskAnnotated = buildStyled(
                source = maskString,
                indexMap = maskMap,
                normalColor = maskNormal,
                ghunnahCol = maskGhunnah,
                qalqalahCol = maskQalqalah,
                silentCol = maskSilent,
                stopCol = maskStop,
            )
            isolatedMarkOverlays.add(
                IsolatedMarkOverlay(
                    full = fullAnnotated,
                    mask = maskAnnotated,
                    tintColor = tintColor,
                )
            )
        }
    }

    // When Layer 2 only repaints the final stop-harakah cluster (no mid-word stacked Mim-Mim
    // repaint and no silent-tanwin replacement), align it to Layer 1's LEFT edge so contextual
    // GPOS below-mark advance bonuses on trailing kasrah/tanwin-kasrah after tail letters
    // (e.g. `بِالْمَعْرُوْفِ` 4:6, `الْمَوْتِ`, `السَّمٰوٰتِ`, `السُّجُوْدِ`) stay 0px aligned.
    val crispAlignLeft = crispStopClusterBaseStart in 0 until text.length &&
        mimOverlayBlackRanges.isEmpty() &&
        activeTanwinDim == null

    return GuidedWordRenderLayers(
        base = baseAnnotated,
        crispOverlay = crispOverlay,
        crispAlignLeft = crispAlignLeft,
        taMarbutahBodyOverlay = taMarbutahBodyOverlay,
        taMarbutahAlignLeft = taMarbutahAlignLeft,
        baseWithoutIsolatedMarks = baseWithoutIsolatedMarks,
        isolatedMarkOverlays = isolatedMarkOverlays,
        ghostInsertPos = ghostInsertPos,
        disableDoubleMimLigature = splitLigatureFlags.disableDoubleMim,
        disableSpecialWordLigatures = splitLigatureFlags.disableSpecialWords,
        disableLigaFeature = disableLigaForSadDadTanwin,
    )
}

@Composable
internal fun WaqafDividerCue(
    displayStyle: WaqafDisplayStyle,
    nativeWaqaf: String,
    muanaqahIndex: Int?,
    arabicTextStyle: TextStyle,
    isDark: Boolean = ThemeUtils.observeDarkTheme(),
    colorVisionMode: GuidedColorVisionMode = GuidedColorVisionMode.DEFAULT,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val palette = colorVisionMode.palette(isDark)
    val pauseColor = Color(palette.pauseArgb)
    val flowColor = Color(palette.flowArgb)
    val arabicFontSp = arabicTextStyle.fontSize.value
    // Scale compact Waqaf icons generously with large Arabic sizes (up to 1.85x at 300%)
    // and scale text pills more gently (up to 1.45x) so elderly readers see cues effortlessly
    // without overflowing compact phone widths.
    val iconScale = (arabicFontSp / 28f).coerceIn(0.85f, 1.85f)
    val pillScale = 1f + ((arabicFontSp - 28f) / 56f).coerceIn(0f, 1f) * 0.45f
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    when (displayStyle) {
        WaqafDisplayStyle.SOLID_STOP -> {
            // Pause symbol (⏸) in dedicated pause color
            Box(
                modifier = modifier
                    .then(if (compact) Modifier else Modifier.padding(horizontal = (6f * iconScale.coerceAtMost(1.4f)).dp))
                    .size((20f * iconScale).dp)
                    .clip(RoundedCornerShape((6f * iconScale).dp))
                    .background(pauseColor.alpha(if (isDark) 0.18f else 0.12f))
                    .then(clickModifier),
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((2.2f * iconScale).dp)) {
                    Box(
                        modifier = Modifier
                            .width((2.6f * iconScale).dp)
                            .height((9.5f * iconScale).dp)
                            .clip(RoundedCornerShape((1f * iconScale).dp))
                            .background(pauseColor.alpha(0.90f)),
                    )
                    Box(
                        modifier = Modifier
                            .width((2.6f * iconScale).dp)
                            .height((9.5f * iconScale).dp)
                            .clip(RoundedCornerShape((1f * iconScale).dp))
                            .background(pauseColor.alpha(0.90f)),
                    )
                }
            }
        }

        WaqafDisplayStyle.OPTIONAL_PREFER_STOP -> {
            // Combined ⏸ / ⏪ with ⏸ noticeably larger (قلى: pausing preferred, continuing allowed)
            OptionalStopFlowCue(
                emphasis = OptionalWaqafEmphasis.PREFER_STOP,
                pauseColor = pauseColor,
                flowColor = flowColor,
                isDark = isDark,
                iconScale = iconScale,
                modifier = modifier,
                compact = compact,
                onClick = onClick,
            )
        }

        WaqafDisplayStyle.DASHED_OPTIONAL -> {
            // Combined ⏸ / ⏪ at equal balanced size (ج: pause or continue equally)
            OptionalStopFlowCue(
                emphasis = OptionalWaqafEmphasis.EQUAL,
                pauseColor = pauseColor,
                flowColor = flowColor,
                isDark = isDark,
                iconScale = iconScale,
                modifier = modifier,
                compact = compact,
                onClick = onClick,
            )
        }

        WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE -> {
            // Combined ⏸ / ⏪ with ⏪ noticeably larger (صلى: continuing preferred, pausing allowed)
            OptionalStopFlowCue(
                emphasis = OptionalWaqafEmphasis.PREFER_CONTINUE,
                pauseColor = pauseColor,
                flowColor = flowColor,
                isDark = isDark,
                iconScale = iconScale,
                modifier = modifier,
                compact = compact,
                onClick = onClick,
            )
        }

        WaqafDisplayStyle.NO_STOP_FLOW -> {
            // RTL flow double chevron pointing LEFT (⏪ — keep reading!)
            Box(
                modifier = modifier
                    .then(if (compact) Modifier else Modifier.padding(horizontal = (4f * iconScale.coerceAtMost(1.4f)).dp))
                    .size((20f * iconScale).dp)
                    .clip(RoundedCornerShape((6f * iconScale).dp))
                    .background(flowColor.alpha(if (isDark) 0.16f else 0.12f))
                    .then(clickModifier),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size((12f * iconScale).dp)) {
                    val stroke = Stroke(
                        width = (1.6f * iconScale).dp.toPx(),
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
                    drawPath(p1, color = flowColor.alpha(0.9f), style = stroke)
                    drawPath(p2, color = flowColor.alpha(0.9f), style = stroke)
                }
            }
        }

        WaqafDisplayStyle.MUANAQAH_PAIR -> {
            // Neutral pill with pause-colored 3-dot Mu'anaqah mark (∴) + "Pick one"
            val pillText = stringResource(Res.string.guided_muanaqah_pill)
            val bg = colorScheme.surfaceVariant.alpha(if (isDark) 0.55f else 0.70f)
            val border = colorScheme.outlineVariant.alpha(if (isDark) 0.55f else 0.60f)
            val labelSp = (typography.labelSmall.fontSize.value * pillScale).sp
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = modifier
                        .then(if (compact) Modifier else Modifier.padding(horizontal = 5.dp))
                        .clip(CircleShape)
                        .background(bg)
                        .border(0.75.dp, border, CircleShape)
                        .then(clickModifier)
                        .padding(horizontal = (8f * pillScale).dp, vertical = (3.5f * pillScale).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((5f * pillScale).dp),
                ) {
                    // Authentic 3-dot triangle (∴) matching Mushaf Mu'anaqah sign
                    Canvas(modifier = Modifier.size(width = (10f * pillScale).dp, height = (9f * pillScale).dp)) {
                        val r = size.height * 0.18f
                        drawCircle(color = pauseColor, radius = r, center = Offset(size.width * 0.50f, size.height * 0.22f))
                        drawCircle(color = pauseColor, radius = r, center = Offset(size.width * 0.22f, size.height * 0.78f))
                        drawCircle(color = pauseColor, radius = r, center = Offset(size.width * 0.78f, size.height * 0.78f))
                    }
                    Text(
                        text = pillText,
                        style = typography.labelSmall.copy(fontSize = labelSp, lineHeight = labelSp * 1.25f),
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        WaqafDisplayStyle.SAKTAH_BADGE -> {
            // Glanceable Saktah pill in unified Pause color: ⏸ + "No breath" / "Tahan napas"
            val pillText = stringResource(Res.string.guided_saktah_pill)
            val bg = pauseColor.alpha(if (isDark) 0.18f else 0.12f)
            val border = pauseColor.alpha(if (isDark) 0.38f else 0.28f)
            val labelSp = (typography.labelSmall.fontSize.value * pillScale).sp
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = modifier
                        .then(if (compact) Modifier else Modifier.padding(horizontal = 5.dp))
                        .clip(CircleShape)
                        .background(bg)
                        .border(1.dp, border, CircleShape)
                        .then(clickModifier)
                        .padding(horizontal = (9f * pillScale).dp, vertical = (4f * pillScale).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((5f * pillScale).dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy((2f * pillScale).dp)) {
                        Box(
                            modifier = Modifier
                                .width((2.2f * pillScale).dp)
                                .height((9f * pillScale).dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(pauseColor),
                        )
                        Box(
                            modifier = Modifier
                                .width((2.2f * pillScale).dp)
                                .height((9f * pillScale).dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(pauseColor),
                        )
                    }
                    Text(
                        text = pillText,
                        style = typography.labelSmall.copy(fontSize = labelSp, lineHeight = labelSp * 1.25f),
                        fontWeight = FontWeight.SemiBold,
                        color = pauseColor,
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
                    modifier = modifier.padding(horizontal = 2.dp),
                )
            }
        }

        WaqafDisplayStyle.NONE -> {}
    }
}

private enum class OptionalWaqafEmphasis {
    PREFER_STOP,
    EQUAL,
    PREFER_CONTINUE,
}

@Composable
private fun OptionalStopFlowCue(
    emphasis: OptionalWaqafEmphasis,
    pauseColor: Color,
    flowColor: Color,
    isDark: Boolean,
    iconScale: Float = 1f,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    // Keep both options crisp and undimmed (especially clear in dark mode); convey
    // preference unambiguously by making the preferred symbol noticeably larger.
    val iconAlpha = 0.94f
    val pauseBarWidth = (when (emphasis) {
        OptionalWaqafEmphasis.PREFER_STOP -> 3.0f
        OptionalWaqafEmphasis.EQUAL -> 2.3f
        OptionalWaqafEmphasis.PREFER_CONTINUE -> 1.7f
    } * iconScale).dp
    val pauseBarHeight = (when (emphasis) {
        OptionalWaqafEmphasis.PREFER_STOP -> 13.0f
        OptionalWaqafEmphasis.EQUAL -> 9.5f
        OptionalWaqafEmphasis.PREFER_CONTINUE -> 6.8f
    } * iconScale).dp
    val pauseBarGap = (when (emphasis) {
        OptionalWaqafEmphasis.PREFER_STOP -> 2.4f
        OptionalWaqafEmphasis.EQUAL -> 2.0f
        OptionalWaqafEmphasis.PREFER_CONTINUE -> 1.4f
    } * iconScale).dp
    val flowCanvasSize = (when (emphasis) {
        OptionalWaqafEmphasis.PREFER_STOP -> 8.0f
        OptionalWaqafEmphasis.EQUAL -> 11.0f
        OptionalWaqafEmphasis.PREFER_CONTINUE -> 15.5f
    } * iconScale).dp
    val flowStrokeWidth = (when (emphasis) {
        OptionalWaqafEmphasis.PREFER_STOP -> 1.25f
        OptionalWaqafEmphasis.EQUAL -> 1.55f
        OptionalWaqafEmphasis.PREFER_CONTINUE -> 2.0f
    } * iconScale).dp

    val slashColor = colorScheme.onSurfaceVariant.alpha(if (isDark) 0.55f else 0.45f)
    val bg = colorScheme.surfaceVariant.alpha(if (isDark) 0.55f else 0.70f)
    val border = colorScheme.outlineVariant.alpha(if (isDark) 0.55f else 0.60f)
    val cueRadius = (6f * iconScale).dp
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .then(if (compact) Modifier else Modifier.padding(horizontal = (5f * iconScale.coerceAtMost(1.4f)).dp))
                .height((22f * iconScale).dp)
                .clip(RoundedCornerShape(cueRadius))
                .background(bg)
                .border(0.75.dp, border, RoundedCornerShape(cueRadius))
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = (6f * iconScale).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((3.5f * iconScale).dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(pauseBarGap)) {
                Box(
                    modifier = Modifier
                        .width(pauseBarWidth)
                        .height(pauseBarHeight)
                        .clip(RoundedCornerShape((0.9f * iconScale).dp))
                        .background(pauseColor.alpha(iconAlpha)),
                )
                Box(
                    modifier = Modifier
                        .width(pauseBarWidth)
                        .height(pauseBarHeight)
                        .clip(RoundedCornerShape((0.9f * iconScale).dp))
                        .background(pauseColor.alpha(iconAlpha)),
                )
            }
            Canvas(modifier = Modifier.size(width = (4.5f * iconScale).dp, height = (10f * iconScale).dp)) {
                drawLine(
                    color = slashColor,
                    start = Offset(size.width * 0.85f, size.height * 0.12f),
                    end = Offset(size.width * 0.15f, size.height * 0.88f),
                    strokeWidth = (1.3f * iconScale).dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            Canvas(modifier = Modifier.size(flowCanvasSize)) {
                val stroke = Stroke(
                    width = flowStrokeWidth.toPx(),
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
                drawPath(p1, color = flowColor.alpha(iconAlpha), style = stroke)
                drawPath(p2, color = flowColor.alpha(iconAlpha), style = stroke)
            }
        }
    }
}

@Composable
internal fun SajdahProstrationBadge(
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode = GuidedColorVisionMode.DEFAULT,
    arabicFontSp: Float = 28f,
    modifier: Modifier = Modifier.padding(start = 6.dp),
    onClick: () -> Unit,
) {
    val label = stringResource(Res.string.guided_sajdah_label)
    val pillText = stringResource(Res.string.guided_sajdah_pill)
    val tint = Color(colorVisionMode.palette(isDark).rareCueArgb)
    val bg = tint.alpha(if (isDark) 0.18f else 0.13f)
    val border = tint.alpha(if (isDark) 0.38f else 0.30f)
    val pillScale = 1f + ((arabicFontSp - 28f) / 56f).coerceIn(0f, 1f) * 0.45f
    val labelSp = (typography.labelSmall.fontSize.value * pillScale).sp

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .clip(CircleShape)
                .background(bg)
                .border(1.dp, border, CircleShape)
                .clickable(onClick = onClick)
                .padding(horizontal = (9f * pillScale).dp, vertical = (4f * pillScale).dp)
                .semantics { contentDescription = label },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((5f * pillScale).dp),
        ) {
            // Clean geometric filled prostration (sujud) silhouette
            Canvas(modifier = Modifier.size(width = (30f * pillScale).dp, height = (18f * pillScale).dp)) {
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
                style = typography.labelSmall.copy(fontSize = labelSp, lineHeight = labelSp * 1.25f),
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AyahEndBadge(
    surahNo: Int,
    ayahNo: Int,
    arabicTextStyle: TextStyle,
    useLatinDigits: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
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

    val lastRecitation = LocalGuidedLastRecitationVerse.current
    val isLastRecitation = lastRecitation != null &&
        lastRecitation.chapterNo == surahNo &&
        lastRecitation.verseNo == ayahNo

    Row(
        modifier = modifier
            .padding(start = 6.dp)
            .clip(RoundedCornerShape(8.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        AyahEndMarker(
            ayahNo = ayahNo,
            arabicTextStyle = badgeStyle,
            useLatinDigits = useLatinDigits,
            flightMode = ReaderMode.Guided,
            flightSurahNo = surahNo,
        )
        if (isLastRecitation) {
            val flagSizeDp = (13f * (arabicTextStyle.fontSize.value / 28f).coerceIn(0.9f, 1.7f)).dp
            Icon(
                painter = painterResource(Res.drawable.ic_recitation_flag_filled),
                contentDescription = stringResource(Res.string.last_recitation_current_badge),
                tint = colorScheme.onBackground.alpha(0.75f),
                modifier = Modifier.size(flagSizeDp),
            )
        }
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
