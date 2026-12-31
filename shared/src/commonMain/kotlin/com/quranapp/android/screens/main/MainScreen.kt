package com.quranapp.android.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.quranapp.android.components.MainBottomNavigationBar
import com.quranapp.android.components.MainDestination
import com.quranapp.android.components.MainDestinationTopBar
import com.quranapp.android.components.MainNavigationRail
import com.quranapp.android.components.library.LibrarySectionBookmarks
import com.quranapp.android.components.library.LibrarySectionFavourites
import com.quranapp.android.components.library.LibrarySectionReadHistory
import com.quranapp.android.components.mainBottomNavigationOuterHeight
import com.quranapp.android.components.miscellenous.LastCrashReportDialog
import com.quranapp.android.components.player.MINI_PLAYER_HEIGHT
import com.quranapp.android.components.player.MiniPlayerVisibility
import com.quranapp.android.components.player.RecitationPlayerSheet
import com.quranapp.android.components.player.rememberMiniPlayerVisibilityState
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.library
import com.quranapp.android.generated.resources.nav_learn
import com.quranapp.android.screens.reader.ReaderIndexScreen
import com.quranapp.android.screens.tajweed.TajweedHubContent
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainScreen(
    requestedDestination: MainDestination? = null,
    requestedDestinationEpoch: Int = 0,
) {
    var currentDestination by rememberSaveable {
        mutableStateOf(requestedDestination ?: MainDestination.QURAN)
    }

    LaunchedEffect(requestedDestination, requestedDestinationEpoch) {
        if (requestedDestination != null && requestedDestinationEpoch > 0) {
            currentDestination = requestedDestination
        }
    }

    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomBarOuterHeight = mainBottomNavigationOuterHeight()
    val playerVisibilityState = rememberMiniPlayerVisibilityState(MiniPlayerVisibility.HIDDEN_BY_DEFAULT)

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = currentDestination != MainDestination.QURAN,
        onBackCompleted = { currentDestination = MainDestination.QURAN },
    )

    LastCrashReportDialog()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 720.dp
        val contentBottomInset = if (useNavigationRail) navBarBottomInset else bottomBarOuterHeight
        val destinationBottomInset = contentBottomInset +
            if (playerVisibilityState.isVisible) MINI_PLAYER_HEIGHT else 0.dp

        if (useNavigationRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                MainNavigationRail(
                    currentDestination = currentDestination,
                    onSelectDestination = { currentDestination = it },
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                ) {
                    MainDestinationContent(
                        destination = currentDestination,
                        bottomBarInset = destinationBottomInset,
                    )

                    RecitationPlayerSheet(
                        collapsedBottomInset = contentBottomInset,
                        playerVisibilityState = playerVisibilityState,
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                MainDestinationContent(
                    destination = currentDestination,
                    bottomBarInset = destinationBottomInset,
                )

                RecitationPlayerSheet(
                    collapsedBottomInset = contentBottomInset,
                    playerVisibilityState = playerVisibilityState,
                )

                MainBottomNavigationBar(
                    currentDestination = currentDestination,
                    onSelectDestination = { currentDestination = it },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

@Composable
private fun MainDestinationContent(
    destination: MainDestination,
    bottomBarInset: Dp,
) {
    when (destination) {
        MainDestination.QURAN -> {
            ReaderIndexScreen(bottomBarInset = bottomBarInset)
        }

        MainDestination.LEARN -> {
            LearnHomeScreen(bottomBarInset = bottomBarInset)
        }

        MainDestination.LIBRARY -> {
            LibraryHomeScreen(bottomBarInset = bottomBarInset)
        }
    }
}

@Composable
private fun LearnHomeScreen(
    bottomBarInset: Dp,
) {
    val isDark = ThemeUtils.observeDarkTheme()
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) colorScheme.background else Color.White),
    ) {
        MainDestinationTopBar(title = stringResource(Res.string.nav_learn))

        TajweedHubContent(
            listState = listState,
            contentTopPadding = 16.dp,
            bottomBarInset = bottomBarInset,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LibraryHomeScreen(
    bottomBarInset: Dp,
) {
    val isDark = ThemeUtils.observeDarkTheme()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) colorScheme.background else Color.White),
    ) {
        MainDestinationTopBar(title = stringResource(Res.string.library))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .verticalScroll(scrollState),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth()
                    .padding(
                        top = 20.dp,
                        bottom = bottomBarInset + 32.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                LibrarySectionReadHistory()
                LibrarySectionBookmarks()
                LibrarySectionFavourites()
            }
        }
    }
}
