package com.quranapp.android.screens.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalDensity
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
import com.quranapp.android.components.common.dialogs.SimpleTooltip
import com.quranapp.android.components.common.dialogs.SimpleTooltipPosition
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
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_chevron_down
import com.quranapp.android.generated.resources.exitFullscreen
import com.quranapp.android.generated.resources.ic_shrink
import com.quranapp.android.generated.resources.tajweedColors
import com.quranapp.android.generated.resources.tajweed_connected_madd
import com.quranapp.android.generated.resources.tajweed_ghunna
import com.quranapp.android.generated.resources.tajweed_necessary_madd
import com.quranapp.android.generated.resources.tajweed_normal_madd
import com.quranapp.android.generated.resources.tajweed_qalqala
import com.quranapp.android.generated.resources.tajweed_separated_madd
import com.quranapp.android.generated.resources.tajweed_silent_letter
import com.quranapp.android.generated.resources.tajweed_tafkhim
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.ComposeUiConfig
import com.quranapp.android.utils.reader.LocalVerseActions
import com.quranapp.android.utils.reader.QuranScriptUtils
import com.quranapp.android.utils.reader.ReaderLaunchParams
import com.quranapp.android.viewmodel.ReaderViewModel
import com.quranapp.android.viewmodel.RecitationPlayerViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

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

    var isFullscreen by rememberSaveable { mutableStateOf(false) }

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
            isFullscreen && !isAudioActive -> MiniPlayerVisibility.HIDDEN
            else -> MiniPlayerVisibility.HIDDEN_BY_DEFAULT
        }
    )

    val miniPlayerHeight = if (playerVisibilityState.isVisible) MINI_PLAYER_HEIGHT else 0.dp

    val showTwoPane = isExpandedTwoPane()

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = isFullscreen,
    ) {
        isFullscreen = false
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
        val attachTopBarScroll = !isFullscreen && !isDesktop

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

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (shouldKeepScreenOn) Modifier.keepScreenOn() else Modifier)
                    .then(
                        if (attachTopBarScroll) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                        else Modifier
                    ),
                topBar = {
                    if (!isFullscreen) {
                        ReaderAppBar(
                            readerVm = readerVm,
                            isWideScreen = showTwoPane,
                            scrollBehavior = scrollBehavior,
                            onEnterFullscreen = { isFullscreen = true },
                        )
                    }
                },
                containerColor = when {
                    isDark -> colorScheme.background
                    usesFlowingPages && !guidedChunkBoxesEnabled -> Color.White
                    usesFlowingPages -> Color(0xFFFAF9F6)
                    else -> colorScheme.surface
                },
                contentWindowInsets = WindowInsets.systemBars.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Top
                ),
            ) { padding ->
                val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues()
                    .calculateBottomPadding()
                // Only read scrollBehavior.state.collapsedFraction when the bottom inset actually
                // depends on it; otherwise reading it here recomposes the entire reader on every
                // scroll pixel while the top app bar collapses or expands.
                val bottomInset = if (miniPlayerHeight > 0.dp && !isAudioActive) {
                    readerBottomInset(
                        navBarBottomInset,
                        miniPlayerHeight,
                        scrollBehavior.state.collapsedFraction,
                    )
                } else {
                    readerBottomInset(
                        navBarBottomInset,
                        miniPlayerHeight,
                        0f,
                    )
                }

                val contentModifier = Modifier
                    .padding(padding)
                    .padding(bottom = bottomInset)

                if (showTwoPane && !isFullscreen) {
                    Row(
                        modifier = contentModifier.fillMaxSize(),
                    ) {
                        ReaderWideSidebar(
                            readerVm = readerVm,
                        )

                        VerticalDivider(color = colorScheme.outlineVariant.alpha(0.6f))

                        ReaderContentColumn(
                            modifier = Modifier.weight(1f),
                            isFullscreen = isFullscreen,
                            isWideScreen = true,
                            readerMode = readerMode,
                            readerVm = readerVm,
                            scrollBehavior = scrollBehavior,
                            isSyncing = syncIndicatorLocked,
                            onSyncRequest = onSyncRequestHandler,
                            onSyncStateChanged = { isSyncing = it },
                        )
                    }
                } else {
                    ReaderContentColumn(
                        modifier = contentModifier,
                        isFullscreen = isFullscreen,
                        isWideScreen = false,
                        readerMode = readerMode,
                        readerVm = readerVm,
                        scrollBehavior = scrollBehavior,
                        isSyncing = syncIndicatorLocked,
                        onSyncRequest = onSyncRequestHandler,
                        onSyncStateChanged = { isSyncing = it },
                    )
                }
            }

            ReaderCollapsedChrome(
                scrollBehavior = scrollBehavior,
                miniPlayerHeight = miniPlayerHeight,
                isAudioActive = isAudioActive,
                isFullscreen = isFullscreen,
                onChangeFullscreen = { isFullscreen = it },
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderContentColumn(
    modifier: Modifier,
    isFullscreen: Boolean,
    isWideScreen: Boolean,
    readerMode: ReaderMode?,
    readerVm: ReaderViewModel,
    scrollBehavior: TopAppBarScrollBehavior,
    isSyncing: Boolean,
    onSyncRequest: (Boolean) -> Unit,
    onSyncStateChanged: (Boolean) -> Unit,
) {
    Column(modifier = modifier) {
        if ((isFullscreen || isWideScreen) && readerMode == ReaderMode.Reading) {
            FullscreenReaderHeader(
                readerVm = readerVm,
            )
            HorizontalDivider(
                color = colorScheme.outlineVariant.copy(alpha = 0.4f),
            )
        }

        ReaderLayout(
            readerVm = readerVm,
            nestedScrollConnection = if (!isFullscreen && !Platform.environment.isDesktop) {
                scrollBehavior.nestedScrollConnection
            } else {
                null
            },
            isSyncing = isSyncing,
            onSyncRequest = onSyncRequest,
            onSyncStateChanged = onSyncStateChanged,
        )
    }
}

@Composable
private fun ReaderWideSidebar(
    readerVm: ReaderViewModel,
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
        )
    }
}

private fun readerBottomInset(
    navBarBottomInset: Dp,
    miniPlayerHeight: Dp,
    collapsedFraction: Float,
): Dp {
    return if (miniPlayerHeight > 0.dp) {
        (navBarBottomInset + miniPlayerHeight) * (1f - collapsedFraction)
    } else {
        navBarBottomInset
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BoxScope.ReaderCollapsedChrome(
    scrollBehavior: TopAppBarScrollBehavior,
    miniPlayerHeight: Dp,
    isAudioActive: Boolean,
    isFullscreen: Boolean,
    onChangeFullscreen: (Boolean) -> Unit,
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

    FloatingBar(
        isFullscreen = isFullscreen,
        onChangeFullscreen = onChangeFullscreen,
    )

    RecitationPlayerSheet(
        collapsedBottomInset = navBarBottomInset,
        barsCollapsedFraction = playerCollapsedFraction,
        playerVisibilityState = playerVisibilityState,
        isSyncing = isSyncing,
        onSyncRequest = onSyncRequest,
    )
}

@Composable
private fun BoxScope.FloatingBar(
    isFullscreen: Boolean,
    onChangeFullscreen: (Boolean) -> Unit,
) {
    // In fullscreen mode, keep Exit Fullscreen cleanly in the top-end corner so it never overlaps
    // bottom controls (Beat Pacer, Focus Info Box, or Recitation Mini-Player).
    if (isFullscreen) {
        val statusTopInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        FloatingPillButton(
            tooltip = stringResource(Res.string.exitFullscreen),
            onClick = { onChangeFullscreen(false) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = statusTopInset + 8.dp, end = 12.dp)
                .alpha(0.78f),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_shrink),
                contentDescription = stringResource(Res.string.exitFullscreen),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun FloatingPillButton(
    tooltip: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    SimpleTooltip(
        text = tooltip,
        position = SimpleTooltipPosition.Above,
    ) {
        TextButton(
            onClick = onClick,
            modifier = modifier.height(32.dp),
            shape = shapes.extraLarge,
            colors = ButtonDefaults.textButtonColors(
                containerColor = colorScheme.surfaceContainer,
                contentColor = colorScheme.onSurface
            ),
            border = BorderStroke(1.dp, colorScheme.outlineVariant),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 2.dp
            ),
            contentPadding = PaddingValues(vertical = 0.dp, horizontal = 16.dp)
        ) {
            content()
        }
    }
}
