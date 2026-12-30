package com.quranapp.android.screens.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.quranapp.android.components.player.MINI_PLAYER_HEIGHT
import com.quranapp.android.components.player.MiniPlayerVisibility
import com.quranapp.android.components.player.RecitationPlayerSheet
import com.quranapp.android.components.player.RecitationPlayerVisibilityState
import com.quranapp.android.components.player.rememberMiniPlayerVisibilityState
import com.quranapp.android.components.reader.ReaderLayout
import com.quranapp.android.components.reader.ReaderProvider
import com.quranapp.android.components.reader.guided.GuidedAudioSpotlightOverlay
import com.quranapp.android.components.reader.navigator.FullscreenReaderHeader
import com.quranapp.android.components.reader.navigator.ReaderAppBar
import com.quranapp.android.components.reader.navigator.ReaderNavigator
import com.quranapp.android.components.reader.navigator.rememberAppBarDimensions
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.extensions.isExpandedTwoPane
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.ComposeUiConfig
import com.quranapp.android.utils.reader.LocalVerseActions
import com.quranapp.android.utils.reader.ReaderLaunchParams
import com.quranapp.android.utils.reader.ReaderTextSizeUtils
import com.quranapp.android.viewmodel.ReaderViewModel
import com.quranapp.android.viewmodel.RecitationPlayerViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    params: ReaderLaunchParams,
    launchRequestKey: Any? = params.toInitSignature(),
) {
    val readerVm = appViewModel<ReaderViewModel>()

    val lifecycleOwner = LocalLifecycleOwner.current

    val textMeasurer = rememberTextMeasurer()
    val colors by rememberUpdatedState(MaterialTheme.colorScheme)
    val type by rememberUpdatedState(MaterialTheme.typography)
    val density = LocalDensity.current

    val isDark = ThemeUtils.observeDarkTheme()
    val shouldKeepScreenOn = ReaderPreferences.observeKeepScreenOn()

    val scope = rememberCoroutineScope()

    var playerVerseSyncPref by readerVm.playerVerseSync
    var isSyncing by rememberSaveable { mutableStateOf(false) }
    val syncIndicatorLocked = playerVerseSyncPref && isSyncing

    val readerMode by readerVm.readerMode.collectAsStateWithLifecycle()
    val usesFlowingPages = readerMode == ReaderMode.Guided
    val guidedChunkBoxesEnabled = GuidedReadingPreferences.observeChunkBoxesEnabled()

    val recitationVm = appViewModel<RecitationPlayerViewModel>()
    val recitationState by recitationVm.state.collectAsStateWithLifecycle()
    val isRecitationPlaying by recitationVm.isPlaying.collectAsStateWithLifecycle()
    val isRecitationLoading by recitationVm.isLoading.collectAsStateWithLifecycle()
    val isAudioActive = isRecitationPlaying || isRecitationLoading

    // In Guided Mode, the unified bottom dock + Guided Audio Spotlight replace the separate dark MiniPlayer
    // so two bottom bars never stack or duplicate playback controls.
    val isGuidedMode = readerMode == ReaderMode.Guided
    val playerVisibilityState = rememberMiniPlayerVisibilityState(
        visibility = when {
            isGuidedMode -> MiniPlayerVisibility.HIDDEN
            else -> MiniPlayerVisibility.HIDDEN_BY_DEFAULT
        }
    )

    val miniPlayerHeight = if (playerVisibilityState.isVisible) MINI_PLAYER_HEIGHT else 0.dp

    val showTwoPane = isExpandedTwoPane()
    val wideSidebarOpen = ReaderPreferences.observeWideSidebarOpen()
    var compactSidebarOpen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(showTwoPane) {
        if (showTwoPane) {
            compactSidebarOpen = false
        }
    }

    val isSidebarOpen = if (showTwoPane) wideSidebarOpen else compactSidebarOpen
    val toggleSidebar: () -> Unit = {
        if (showTwoPane) {
            scope.launch { ReaderPreferences.setWideSidebarOpen(!wideSidebarOpen) }
        } else {
            compactSidebarOpen = !compactSidebarOpen
        }
    }

    val onSyncRequestHandler: (Boolean) -> Unit = { forceJump ->
        val willSync = if (forceJump) true else !syncIndicatorLocked
        playerVerseSyncPref = willSync

        if (willSync) {
            scope.launch { readerVm.syncToPlayingVerse() }
        }
    }

    LaunchedEffect(readerMode) {
        if (readerMode != ReaderMode.Guided) {
            readerVm.guidedSpotlightOpen.value = false
        }
    }

    LaunchedEffect(launchRequestKey) {
        isSyncing = false
        readerVm.guidedSpotlightOpen.value = false
        readerVm.initReaderIfNeeded(params, launchRequestKey)
    }

    ReaderProvider(
        onVersePlay = { playerVerseSyncPref = true },
    ) {
        val verseActions = LocalVerseActions.current

        LaunchedEffect(lifecycleOwner, colors, type, density) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                readerVm.observeChanges(
                    uiConfig = ComposeUiConfig(
                        colors = colors,
                        type = type,
                        textMeasurer = textMeasurer,
                        density = density,
                    ),
                    verseActions
                )
            }
        }

        val appBarDims = rememberAppBarDimensions(showTwoPane)
        val density = LocalDensity.current
        val isDesktop = Platform.environment.isDesktop
        val attachTopBarScroll = !isDesktop

        val readerTopBarState = rememberTopAppBarState(
            initialHeightOffsetLimit = if (isDesktop) {
                0f
            } else {
                with(density) { -appBarDims.collapsibleHeight.toPx() }
            },
        )
        val scrollBehavior = if (isDesktop) {
            TopAppBarDefaults.pinnedScrollBehavior(readerTopBarState)
        } else {
            TopAppBarDefaults.enterAlwaysScrollBehavior(readerTopBarState)
        }

        val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
        val latestArabicSizeMult by rememberUpdatedState(arabicSizeMult)
        var keyboardZoomToastPct by remember { mutableStateOf<Int?>(null) }
        var keyboardZoomToastEpoch by remember { mutableStateOf(0) }

        LaunchedEffect(keyboardZoomToastEpoch) {
            if (keyboardZoomToastEpoch == 0) return@LaunchedEffect
            delay(1100L)
            keyboardZoomToastPct = null
        }

        fun applyKeyboardZoom(targetMult: Float) {
            val snapped = ((targetMult * 20f).roundToInt() / 20f).coerceIn(
                ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MIN,
                ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_MAX,
            )
            keyboardZoomToastPct = ReaderTextSizeUtils.calculateProgressText(snapped)
            keyboardZoomToastEpoch++
            scope.launch {
                ReaderPreferences.setArabicTextSizeMultiplier(snapped)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    if (event.key == Key.Escape && compactSidebarOpen) {
                        compactSidebarOpen = false
                        return@onPreviewKeyEvent true
                    }
                    if ((event.isMetaPressed || event.isCtrlPressed) && !event.isAltPressed) {
                        when (event.key) {
                            Key.Equals, Key.Plus, Key.NumPadAdd -> {
                                applyKeyboardZoom(latestArabicSizeMult + 0.10f)
                                return@onPreviewKeyEvent true
                            }
                            Key.Minus, Key.NumPadSubtract -> {
                                applyKeyboardZoom(latestArabicSizeMult - 0.10f)
                                return@onPreviewKeyEvent true
                            }
                            Key.Zero, Key.NumPad0 -> {
                                applyKeyboardZoom(ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_DEFAULT)
                                return@onPreviewKeyEvent true
                            }
                        }
                    }
                    false
                },
        ) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (shouldKeepScreenOn) Modifier.keepScreenOn() else Modifier)
                    .then(
                        if (attachTopBarScroll) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                        else Modifier
                    ),
                topBar = {
                    ReaderAppBar(
                        readerVm = readerVm,
                        isWideScreen = showTwoPane,
                        isSidebarOpen = isSidebarOpen,
                        onToggleSidebar = toggleSidebar,
                        scrollBehavior = scrollBehavior,
                    )
                },
                containerColor = when {
                    isDark -> colorScheme.background
                    usesFlowingPages && !guidedChunkBoxesEnabled -> Color.White
                    usesFlowingPages -> Color(0xFFFAF9F6)
                    else -> Color.White
                },
                contentWindowInsets = WindowInsets.systemBars.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Top
                ),
            ) { padding ->
                val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues()
                    .calculateBottomPadding()
                // Let scrollable reader content flow behind the bottom navigation bar (and
                // collapsible MiniPlayer) without clipping, while padding scroll content and
                // floating docks clear of the navigation bar. This also avoids reading
                // scrollBehavior.state.collapsedFraction during composition on scroll frames.
                val bottomContentInset = navBarBottomInset + miniPlayerHeight
                val contentModifier = Modifier.padding(padding)

                if (showTwoPane) {
                    Row(
                        modifier = contentModifier.fillMaxSize(),
                    ) {
                        AnimatedVisibility(
                            visible = wideSidebarOpen,
                            enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                            exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut(),
                        ) {
                            Row(modifier = Modifier.fillMaxHeight()) {
                                ReaderWideSidebar(
                                    readerVm = readerVm,
                                    bottomContentInset = navBarBottomInset,
                                )

                                VerticalDivider(color = colorScheme.outlineVariant.alpha(0.6f))
                            }
                        }

                        ReaderContentColumn(
                            modifier = Modifier.weight(1f),
                            isWideScreen = true,
                            readerMode = readerMode,
                            readerVm = readerVm,
                            scrollBehavior = scrollBehavior,
                            bottomContentInset = bottomContentInset,
                            isSyncing = syncIndicatorLocked,
                            onSyncRequest = onSyncRequestHandler,
                            onSyncStateChanged = { isSyncing = it },
                        )
                    }
                } else {
                    NavigationBackHandler(
                        state = rememberNavigationEventState(NavigationEventInfo.None),
                        isBackEnabled = compactSidebarOpen,
                    ) {
                        compactSidebarOpen = false
                    }

                    BoxWithConstraints(
                        modifier = contentModifier.fillMaxSize(),
                    ) {
                        val compactSidebarWidth = (maxWidth * 0.84f).coerceIn(256.dp, 308.dp)

                        ReaderContentColumn(
                            modifier = Modifier.fillMaxSize(),
                            isWideScreen = false,
                            readerMode = readerMode,
                            readerVm = readerVm,
                            scrollBehavior = scrollBehavior,
                            bottomContentInset = bottomContentInset,
                            isSyncing = syncIndicatorLocked,
                            onSyncRequest = onSyncRequestHandler,
                            onSyncStateChanged = { isSyncing = it },
                        )

                        AnimatedVisibility(
                            visible = compactSidebarOpen,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(colorScheme.scrim.alpha(0.36f))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { compactSidebarOpen = false },
                                    ),
                            )
                        }

                        AnimatedVisibility(
                            visible = compactSidebarOpen,
                            enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
                            exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(),
                            modifier = Modifier.align(Alignment.CenterStart),
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(compactSidebarWidth),
                                color = colorScheme.surfaceContainerLow,
                                shadowElevation = 8.dp,
                            ) {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                        ReaderNavigator(
                                            readerVm = readerVm,
                                            isInModal = false,
                                            compact = true,
                                            bottomContentInset = navBarBottomInset,
                                            onClose = { compactSidebarOpen = false },
                                        )
                                    }
                                    VerticalDivider(color = colorScheme.outlineVariant.alpha(0.6f))
                                }
                            }
                        }
                    }
                }
            }

            ReaderCollapsedChrome(
                scrollBehavior = scrollBehavior,
                miniPlayerHeight = miniPlayerHeight,
                isAudioActive = isAudioActive,
                playerVisibilityState = playerVisibilityState,
                isSyncing = syncIndicatorLocked,
                onSyncRequest = onSyncRequestHandler,
            )

            // Full-screen Guided Audio Spotlight overlay (rendered above top bar & reader)
            val spotlightOpen = isGuidedMode && readerVm.guidedSpotlightOpen.value
            AnimatedVisibility(
                visible = spotlightOpen,
                enter = slideInVertically(initialOffsetY = { it / 6 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 6 }) + fadeOut(),
                modifier = Modifier.fillMaxSize(),
            ) {
                val spotlightVerse = recitationState.currentVerse
                    .takeIf { it.isValid && (isAudioActive || readerVm.guidedSpotlightVerse.value == null) }
                    ?: readerVm.guidedSpotlightVerse.value
                    ?: readerVm.lastKnownVerse
                    ?: recitationState.currentVerse
                GuidedAudioSpotlightOverlay(
                    verse = spotlightVerse,
                    isPlaying = isRecitationPlaying,
                    isLoading = isRecitationLoading,
                    controller = recitationVm.controller,
                    onClose = { readerVm.guidedSpotlightOpen.value = false },
                    onOpenInReader = { target ->
                        readerVm.guidedSpotlightOpen.value = false
                        playerVerseSyncPref = true
                        scope.launch {
                            if (target == recitationState.currentVerse && target.isValid) {
                                readerVm.syncToPlayingVerse()
                            } else if (target.isValid) {
                                readerVm.requestVerseNavigation(target.chapterNo, target.verseNo)
                            }
                        }
                    },
                )
            }

            // Brief floating zoom indicator after Desktop Cmd/Ctrl +/-/0 keyboard shortcuts
            AnimatedVisibility(
                visible = keyboardZoomToastPct != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 68.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.inverseSurface.alpha(0.88f),
                    shadowElevation = 4.dp,
                ) {
                    Text(
                        text = "${keyboardZoomToastPct ?: 100}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.inverseOnSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderContentColumn(
    modifier: Modifier,
    isWideScreen: Boolean,
    readerMode: ReaderMode?,
    readerVm: ReaderViewModel,
    scrollBehavior: TopAppBarScrollBehavior,
    bottomContentInset: Dp,
    isSyncing: Boolean,
    onSyncRequest: (Boolean) -> Unit,
    onSyncStateChanged: (Boolean) -> Unit,
) {
    Column(modifier = modifier) {
        if (isWideScreen && readerMode == ReaderMode.Reading) {
            FullscreenReaderHeader(
                readerVm = readerVm,
            )
            HorizontalDivider(
                color = colorScheme.outlineVariant.copy(alpha = 0.4f),
            )
        }

        ReaderLayout(
            readerVm = readerVm,
            nestedScrollConnection = if (!Platform.environment.isDesktop) {
                scrollBehavior.nestedScrollConnection
            } else {
                null
            },
            bottomContentInset = bottomContentInset,
            isSyncing = isSyncing,
            onSyncRequest = onSyncRequest,
            onSyncStateChanged = onSyncStateChanged,
        )
    }
}

@Composable
private fun ReaderWideSidebar(
    readerVm: ReaderViewModel,
    bottomContentInset: Dp = 0.dp,
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(360.dp)
            .background(colorScheme.surfaceContainerLow),
    ) {
        ReaderNavigator(
            readerVm = readerVm,
            isInModal = false,
            onClose = {},
            bottomContentInset = bottomContentInset,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BoxScope.ReaderCollapsedChrome(
    scrollBehavior: TopAppBarScrollBehavior,
    miniPlayerHeight: Dp,
    isAudioActive: Boolean,
    playerVisibilityState: RecitationPlayerVisibilityState,
    isSyncing: Boolean,
    onSyncRequest: (Boolean) -> Unit,
) {
    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues()
        .calculateBottomPadding()
    val playerCollapsedFraction = if (isAudioActive || miniPlayerHeight <= 0.dp) {
        0f
    } else {
        scrollBehavior.state.collapsedFraction
    }

    RecitationPlayerSheet(
        collapsedBottomInset = navBarBottomInset,
        barsCollapsedFraction = playerCollapsedFraction,
        playerVisibilityState = playerVisibilityState,
        isSyncing = isSyncing,
        onSyncRequest = onSyncRequest,
    )
}
