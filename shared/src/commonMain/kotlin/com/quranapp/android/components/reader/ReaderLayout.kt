package com.quranapp.android.components.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtLeast
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.common.Loader
import com.quranapp.android.components.reader.guided.ReaderLayoutGuided
import com.quranapp.android.components.reader.navigator.ReaderFooterNavigator
import com.quranapp.android.db.entities.user.BookmarkKey
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.uthmanic_hafs
import com.quranapp.android.generated.resources.vector_1
import com.quranapp.android.models.ChapterVersePair
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.MUSHAF_FONT_WIDTH_DP_MAX
import com.quranapp.android.utils.reader.ReaderTextSizeUtils
import com.quranapp.android.viewmodel.ReaderUiState
import com.quranapp.android.viewmodel.ReaderViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReaderLayout(
    readerVm: ReaderViewModel,
    nestedScrollConnection: NestedScrollConnection?,
    bottomContentInset: Dp = 0.dp,
    isSyncing: Boolean = false,
    onSyncRequest: (Boolean) -> Unit = {},
    onSyncStateChanged: (Boolean) -> Unit = {},
) {
    val uiState by readerVm.uiState.collectAsStateWithLifecycle()
    val readerMode by readerVm.readerMode.collectAsState()
    if (readerMode == null) {
        return Loader(fill = true)
    }

    val highlightedVerse = readerVm.transientHighlightedVerse
    val highlightAlpha = remember { Animatable(1f) }
    val highlightAlphaState = remember(highlightAlpha) {
        derivedStateOf { highlightAlpha.value }
    }
    val transientHighlight = remember(highlightedVerse, highlightAlphaState) {
        TransientVerseHighlight(highlightedVerse, highlightAlphaState)
    }

    LaunchedEffect(highlightedVerse) {
        if (highlightedVerse == null) {
            highlightAlpha.snapTo(1f)
            return@LaunchedEffect
        }

        highlightAlpha.snapTo(1f)
        delay(220.milliseconds)
        highlightAlpha.animateTo(0.25f, tween(260))
        highlightAlpha.animateTo(0.85f, tween(240))
        highlightAlpha.animateTo(0f, tween(520))
    }

    val flightController = remember { ReaderWordFlightController() }
    var activeMode by remember { mutableStateOf(readerMode) }
    val navigateToVerseForFlight by readerVm.navigateToVerse.collectAsStateWithLifecycle()

    LaunchedEffect(readerMode) {
        val prev = activeMode
        if (prev != null && readerMode != null && prev != readerMode) {
            val startedWordFlight = if (flightController.isEligibleModePair(prev, readerMode)) {
                flightController.beginCapture(from = prev, to = readerMode!!)
            } else {
                flightController.cancel()
                false
            }
            readerVm.handleModeTransition(
                to = readerMode!!,
                highlightAfterNavigation = !startedWordFlight,
            )
            activeMode = readerMode
            flightController.markNavigationDispatched()
        } else if (activeMode == null && readerMode != null) {
            activeMode = readerMode
        }
    }

    LaunchedEffect(flightController.transitionId) {
        if (flightController.phase != WordFlightPhase.PREPARING) return@LaunchedEffect

        val ready = withTimeoutOrNull(900L) {
            snapshotFlow {
                val dispatched = flightController.navigationDispatched
                val navPending = navigateToVerseForFlight != null
                val rev = flightController.preparingRevision
                dispatched && !navPending && rev >= 0 && flightController.hasReadyTargetMatches()
            }.first { it }
        } != null

        if (!ready) {
            flightController.finishWithoutFlight()
            return@LaunchedEffect
        }

        // Wait one frame after scroll settles so all visible destination words report final bounds
        withFrameNanos {}

        if (flightController.lockTargetsAndStartFlight()) {
            flightController.runFlightAndPostLandHighlight()
        } else {
            flightController.finishWithoutFlight()
        }
    }

    val isDark = ThemeUtils.observeDarkTheme()
    val primaryColor = MaterialTheme.colorScheme.primary
    val kfgqpcFont = Font(Res.font.uthmanic_hafs)
    val kfgqpcFontFamily = remember(kfgqpcFont) { FontFamily(kfgqpcFont) }

    CompositionLocalProvider(
        LocalTransientVerseHighlight provides transientHighlight,
        LocalReaderWordFlight provides flightController,
        LocalKfgqpcFontFamily provides kfgqpcFontFamily,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    flightController.containerRootTopLeft = coords.positionInRoot()
                    flightController.containerSize = coords.size
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = when (flightController.phase) {
                            WordFlightPhase.IDLE -> 1f
                            WordFlightPhase.PREPARING -> 0f
                            WordFlightPhase.FLYING -> {
                                val p = flightController.flightProgress.value
                                ((p - 0.14f) / 0.86f).coerceIn(0f, 1f)
                            }
                        }
                    },
            ) {
                when (activeMode) {
                    ReaderMode.Guided -> {
                        ReaderLayoutGuided(
                            readerVm = readerVm,
                            nestedScrollConnection = nestedScrollConnection,
                            bottomContentInset = bottomContentInset,
                            isSyncing = isSyncing,
                            onSyncRequest = onSyncRequest,
                            onSyncStateChanged = onSyncStateChanged,
                        )
                    }

                    ReaderMode.Reading -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxHeight()) {
                            val contentWidth = maxWidth
                                .coerceAtMost(MUSHAF_FONT_WIDTH_DP_MAX.dp)
                                .coerceAtLeast(1.dp)

                            ReaderLayoutPageMode(
                                readerVm = readerVm,
                                contentWidth = contentWidth,
                                nestedScrollConnection = nestedScrollConnection,
                                bottomContentInset = bottomContentInset,
                                onSyncStateChanged = onSyncStateChanged,
                            )
                        }
                    }

                    else -> ReaderLayoutVerseMode(
                        readerVm = readerVm,
                        uiState = uiState,
                        nestedScrollConnection = nestedScrollConnection,
                        bottomContentInset = bottomContentInset,
                        onSyncStateChanged = onSyncStateChanged,
                    )
                }
            }

            ReaderWordFlightOverlay(
                controller = flightController,
                isDark = isDark,
                primaryColor = primaryColor,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReaderLayoutVerseMode(
    readerVm: ReaderViewModel,
    uiState: ReaderUiState,
    nestedScrollConnection: NestedScrollConnection?,
    bottomContentInset: Dp = 0.dp,
    onSyncStateChanged: (Boolean) -> Unit,
) {
    val listState = rememberLazyListState()
    val prepared by readerVm.verseByVersePrepared.collectAsStateWithLifecycle()
    val items = prepared.items

    val allBookmarks by readerVm.userRepository.getBookmarksFlow()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val mainRecitation by readerVm.mainRecitation.collectAsStateWithLifecycle()
    val isDark = ThemeUtils.observeDarkTheme()
    val useLatinVerseNumbers = GuidedReadingPreferences.observeUseLatinVerseNumbers()
    val showJuzHizbDividers = ReaderPreferences.observeShowJuzHizbDividers()

    val bookmarkedVerseKeys = remember(allBookmarks) {
        allBookmarks.map {
            BookmarkKey(
                chapterNo = it.chapterNo,
                fromVerse = it.fromVerseNo,
                toVerse = it.toVerseNo
            )
        }.toHashSet()
    }

    val navigateToVerseState = readerVm.navigateToVerse.collectAsStateWithLifecycle()
    val navigateToVerse by navigateToVerseState
    val isNavigating = remember(navigateToVerseState) {
        { navigateToVerseState.value != null }
    }

    LaunchedEffect(listState, items) {
        listState.onScrollIdle(isNavigating = isNavigating) {
            val visibleItems = listState.layoutInfo.visibleItemsInfo

            for (visibleItem in visibleItems) {
                val verseItem = items.getOrNull(visibleItem.index) as? ReaderLayoutItem.VerseUI
                    ?: continue
                readerVm.updateLastKnownVerse(ChapterVersePair(verseItem.verse))
                break
            }
        }
    }

    LaunchedEffect(uiState.viewType) {
        snapshotFlow { uiState.viewType }
            .distinctUntilChanged()
            .collect {
                if (!isNavigating()) {
                    listState.scrollToItem(0)
                }
            }
    }

    var autoScrollSpeed by readerVm.autoScrollSpeed
    var playerVerseSync by readerVm.playerVerseSync
    val playerState = LocalRecitation.current

    LaunchedEffect(listState, autoScrollSpeed, playerVerseSync, items, playerState) {
        if (autoScrollSpeed != null || !playerVerseSync) return@LaunchedEffect

        snapshotFlow {
            playerState.isAnyPlayingState.value to playerState.playingVerseState.value
        }
            .distinctUntilChanged()
            .collectLatest { [isPlaying, playingVerse] ->
                if (!isPlaying || !playingVerse.isValid) return@collectLatest

                val currentPlayingIndex = items.indexOfFirst { item ->
                    item is ReaderLayoutItem.VerseUI &&
                            item.verse.chapterNo == playingVerse.chapterNo &&
                            item.verse.verseNo == playingVerse.verseNo
                }

                if (currentPlayingIndex >= 0) {
                    val layoutInfo = listState.layoutInfo
                    val playingItem = layoutInfo.visibleItemsInfo
                        .firstOrNull { it.index == currentPlayingIndex }

                    val isFullyVisible = playingItem != null &&
                            playingItem.offset >= layoutInfo.viewportStartOffset &&
                            playingItem.offset + playingItem.size <= layoutInfo.viewportEndOffset

                    if (!isFullyVisible) {
                        listState.animateScrollToItem(
                            index = currentPlayingIndex
                        )
                    }
                }
            }
    }

    LaunchedEffect(listState, items, playerState) {
        snapshotFlow {
            val playingVerse = playerState.playingVerseState.value
            if (!playingVerse.isValid) return@snapshotFlow false

            val idx = items.indexOfFirst { item ->
                item is ReaderLayoutItem.VerseUI &&
                        item.verse.chapterNo == playingVerse.chapterNo &&
                        item.verse.verseNo == playingVerse.verseNo
            }

            idx >= 0
        }
            .distinctUntilChanged()
            .collect { onSyncStateChanged(it) }
    }

    LaunchedEffect(navigateToVerse, items) {
        val (chapterNo, verseNo) = navigateToVerse ?: return@LaunchedEffect

        val idx = items.indexOfFirst { item ->
            item is ReaderLayoutItem.VerseUI &&
                    item.verse.chapterNo == chapterNo &&
                    item.verse.verseNo == verseNo
        }

        if (idx >= 0) {
            val optimalIdx = items.findOptimalScrollIndex(idx)
            listState.scrollToItem(optimalIdx)
            readerVm.completeVerseNavigation(ChapterVersePair(chapterNo, verseNo))
        }
    }

    val scope = rememberCoroutineScope()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val latestArabicSizeMult by rememberUpdatedState(arabicSizeMult)
    var pinchZoomMult by remember { mutableStateOf<Float?>(null) }

    // Live-scale Arabic text styles during a 2-finger pinch without triggering full IO rebuilds
    // until the user lifts their fingers.
    val effectiveTextStyles = remember(prepared.textStyles, pinchZoomMult, arabicSizeMult) {
        val activePinch = pinchZoomMult ?: return@remember prepared.textStyles
        val ratio = (activePinch / arabicSizeMult.coerceAtLeast(0.1f)).coerceIn(0.25f, 4.0f)
        prepared.textStyles.mapValues { (_, style) ->
            style.copy(
                fontSize = style.fontSize * ratio,
                lineHeight = style.lineHeight * ratio,
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                // 2-finger pinch-to-zoom for Arabic font size (never interferes with 1-finger scroll)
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
                                    ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MIN,
                                    ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MAX,
                                )
                                pinchZoomMult = currentScale
                                event.changes.forEach { it.consume() }
                            }
                        } else if (isPinching) {
                            val finalScale = ((currentScale * 20f).roundToInt() / 20f).coerceIn(
                                ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MIN,
                                ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MAX,
                            )
                            isPinching = false
                            pinchZoomMult = null
                            scope.launch {
                                ReaderPreferences.setArabicTextSizeMultiplier(finalScale)
                            }
                        }
                    }
                }
            },
    ) {
        TextStyleProvider(effectiveTextStyles) {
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
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp + bottomContentInset)
            ) {
                items(
                    items = items,
                    key = { item -> item.key },
                    contentType = { item -> item::class },
                ) { item ->
                    Box(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                        TranslationRow(
                            readerVm = readerVm,
                            item = item,
                            bookmarkedVerseKeys = bookmarkedVerseKeys,
                            mainRecitationVerse = mainRecitation?.let {
                                ChapterVersePair(it.chapterNo, it.fromVerseNo)
                            },
                            isDark = isDark,
                            useLatinVerseNumbers = useLatinVerseNumbers,
                            showJuzHizbDividers = showJuzHizbDividers,
                        )
                    }
                }

                if (uiState.viewType != null && items.isNotEmpty()) {
                    item(key = "verse_reader_nav_footer") {
                        val viewType = uiState.viewType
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
            val pct = ReaderTextSizeUtils.calculateProgressText(pinchZoomMult ?: arabicSizeMult)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.inverseSurface.alpha(0.88f),
                shadowElevation = 4.dp,
            ) {
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun TranslationRow(
    readerVm: ReaderViewModel,
    item: ReaderLayoutItem,
    bookmarkedVerseKeys: Set<BookmarkKey>,
    mainRecitationVerse: ChapterVersePair?,
    isDark: Boolean,
    useLatinVerseNumbers: Boolean,
    showJuzHizbDividers: Boolean,
) {
    when (item) {
        is ReaderLayoutItem.Bismillah -> Bismillah()
        is ReaderLayoutItem.ChapterInfo -> ChapterInfoCard(item.chapterNo)
        is ReaderLayoutItem.ChapterTitle -> ChapterTitle(item.chapterNo)
        is ReaderLayoutItem.SectionMarker -> SectionMarkerRow(item)
        is ReaderLayoutItem.DivisionMarker -> {
            if (showJuzHizbDividers) {
                JuzHizbDivider(juzNo = item.juzNo, hizbNo = item.hizbNo)
            }
        }
        is ReaderLayoutItem.VerseUI -> {
            val isBookmarked = BookmarkKey(
                chapterNo = item.verse.chapterNo,
                fromVerse = item.verse.verseNo,
                toVerse = item.verse.verseNo
            ) in bookmarkedVerseKeys
            val isLastRecitation = mainRecitationVerse != null &&
                    mainRecitationVerse.chapterNo == item.verse.chapterNo &&
                    mainRecitationVerse.verseNo == item.verse.verseNo

            VerseView(
                verseUi = item,
                isBookmarked = isBookmarked,
                isLastRecitation = isLastRecitation,
                showDivider = item.showDivider,
                isDark = isDark,
                useLatinVerseNumbers = useLatinVerseNumbers,
            )
        }
    }
}

@Composable
private fun SectionMarkerRow(marker: ReaderLayoutItem.SectionMarker) {
    if (marker.text.isEmpty()) return

    val decorationTint = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {

        Image(
            painterResource(Res.drawable.vector_1),
            contentDescription = null,
            modifier = Modifier.height(24.dp),
            colorFilter = ColorFilter.tint(decorationTint)
        )

        Text(
            text = marker.text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp),
            textAlign = TextAlign.Center
        )

        Image(
            painterResource(Res.drawable.vector_1),
            contentDescription = null,
            modifier = Modifier
                .height(24.dp)
                .scale(-1f, 1f),
            colorFilter = ColorFilter.tint(decorationTint)
        )
    }
}

private fun List<ReaderLayoutItem>.findOptimalScrollIndex(targetIndex: Int): Int {
    if (targetIndex <= 0) return targetIndex.fastCoerceAtLeast(0)

    var optimalIndex = targetIndex
    var i = targetIndex - 1

    while (i >= 0) {
        when (this[i]) {
            is ReaderLayoutItem.ChapterInfo,
            is ReaderLayoutItem.Bismillah,
            is ReaderLayoutItem.ChapterTitle,
            is ReaderLayoutItem.DivisionMarker -> {
                optimalIndex = i
                i--
            }

            else -> break
        }
    }

    return optimalIndex
}

@Composable
internal fun Modifier.readerAutoScroll(
    listState: LazyListState,
    readerVm: ReaderViewModel,
): Modifier {
    var autoScrollSpeed by readerVm.autoScrollSpeed

    LaunchedEffect(listState, autoScrollSpeed) {
        val speed = autoScrollSpeed ?: return@LaunchedEffect
        // Scale scroll delta by actual frame time so auto-scroll is smooth at 60Hz, 120Hz, and 144Hz.
        val pxPerMs = (speed / 2f) / 16f
        var lastFrameNanos = 0L
        while (true) {
            var deltaPx = 0f
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaMs = ((frameNanos - lastFrameNanos) / 1_000_000f).coerceIn(0f, 64f)
                    deltaPx = pxPerMs * deltaMs
                }
                lastFrameNanos = frameNanos
            }
            if (deltaPx > 0f) {
                listState.scrollBy(deltaPx)
            }
        }
    }

    if (autoScrollSpeed == null) return this

    return pointerInput(autoScrollSpeed) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                if (event.changes.any { it.pressed }) {
                    autoScrollSpeed = null
                }
            }
        }
    }
}
