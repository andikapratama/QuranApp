package com.quranapp.android.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.Color
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.CompositionLocalProvider
import com.quranapp.android.components.reader.LocalReaderWordFlight
import com.quranapp.android.components.reader.guided.LocalGuidedTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_arrow_left
import com.quranapp.android.generated.resources.dr_icon_check_circle
import com.quranapp.android.generated.resources.dr_icon_quran_script
import com.quranapp.android.generated.resources.dr_icon_read_quran
import com.quranapp.android.generated.resources.dr_icon_theme
import com.quranapp.android.generated.resources.icon_playback_speed
import com.quranapp.android.generated.resources.onboard_step_chunks_desc
import com.quranapp.android.generated.resources.onboard_step_chunks_title
import com.quranapp.android.generated.resources.onboard_step_cues_desc
import com.quranapp.android.generated.resources.onboard_step_cues_title
import com.quranapp.android.generated.resources.onboard_step_setup_desc
import com.quranapp.android.generated.resources.onboard_step_setup_title
import com.quranapp.android.generated.resources.onboard_step_tools_desc
import com.quranapp.android.generated.resources.onboard_step_tools_title
import com.quranapp.android.generated.resources.onboard_step_welcome_desc
import com.quranapp.android.generated.resources.onboard_step_welcome_title
import com.quranapp.android.generated.resources.strLabelBack
import com.quranapp.android.generated.resources.strLabelClose
import com.quranapp.android.generated.resources.strLabelDone
import com.quranapp.android.generated.resources.strLabelNext
import com.quranapp.android.generated.resources.strLabelSkip
import com.quranapp.android.generated.resources.strLabelStart
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.preferences.AppActionsPreferences
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.type
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val onboardingIcons = listOf(
    Res.drawable.dr_icon_read_quran,
    Res.drawable.dr_icon_quran_script,
    Res.drawable.dr_icon_theme,
    Res.drawable.icon_playback_speed,
    Res.drawable.dr_icon_check_circle,
)

private val onboardingItems = listOf(
    Res.string.onboard_step_welcome_title to Res.string.onboard_step_welcome_desc,
    Res.string.onboard_step_chunks_title to Res.string.onboard_step_chunks_desc,
    Res.string.onboard_step_cues_title to Res.string.onboard_step_cues_desc,
    Res.string.onboard_step_tools_title to Res.string.onboard_step_tools_desc,
    Res.string.onboard_step_setup_title to Res.string.onboard_step_setup_desc,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    isReplay: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val pageCount = onboardingItems.size

    var savedPage by rememberSaveable { mutableIntStateOf(0) }
    val pagerState = rememberPagerState(
        initialPage = savedPage.coerceIn(0, pageCount - 1),
        pageCount = { pageCount },
    )

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collectLatest { savedPage = it }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = pagerState.currentPage > 0,
    ) {
        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
    }

    val onNext: () -> Unit = {
        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
    }
    val onBack: () -> Unit = {
        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
    }

    var completing by remember { mutableStateOf(false) }
    val handleComplete: () -> Unit = {
        if (isReplay) {
            onComplete()
        } else if (!completing) {
            completing = true
            scope.launch {
                withContext(Dispatchers.IO) {
                    AppActionsPreferences.setRequireOnboarding(false)
                }
                onComplete()
            }
        }
    }

    val isDark = ThemeUtils.observeDarkTheme()
    val sharedTextMeasurer = rememberTextMeasurer(cacheSize = 128)
    val rootFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { rootFocusRequester.requestFocus() }
    }

    CompositionLocalProvider(
        LocalReaderWordFlight provides null,
        LocalGuidedTextMeasurer provides sharedTextMeasurer,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(rootFocusRequester)
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionLeft -> {
                            if (pagerState.currentPage > 0) {
                                onBack()
                                true
                            } else false
                        }
                        Key.DirectionRight -> {
                            if (pagerState.currentPage < onboardingItems.lastIndex) {
                                onNext()
                                true
                            } else false
                        }
                        Key.Escape -> {
                            if (isReplay) {
                                handleComplete()
                                true
                            } else false
                        }
                        else -> false
                    }
                },
            color = if (isDark) colorScheme.background else Color.White,
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val useTwoPane = maxWidth > maxHeight && maxWidth >= 720.dp
                if (useTwoPane) {
                    OnboardingTwoPaneLayout(
                        pagerState = pagerState,
                        isDark = isDark,
                        isReplay = isReplay,
                        onComplete = handleComplete,
                        onNext = onNext,
                        onBack = onBack,
                    )
                } else {
                    OnboardingPortraitLayout(
                        pagerState = pagerState,
                        isDark = isDark,
                        isCompact = maxHeight < 700.dp,
                        isReplay = isReplay,
                        onComplete = handleComplete,
                        onNext = onNext,
                        onBack = onBack,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OnboardingPortraitLayout(
    pagerState: PagerState,
    isDark: Boolean,
    isCompact: Boolean,
    isReplay: Boolean,
    onComplete: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    val page = pagerState.currentPage
    val isLast = page == onboardingItems.lastIndex
    val chromeBg = if (isDark) colorScheme.surfaceContainer else Color.White

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .background(chromeBg)
                .statusBarsPadding()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 10.dp,
                    bottom = if (isCompact) 14.dp else 18.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StepHeaderRow(
                page = page,
                total = onboardingItems.size,
                isReplay = isReplay,
                onSkip = onComplete,
            )

            Spacer(Modifier.height(if (isCompact) 10.dp else 14.dp))

            OnboardingHero(
                page = page,
                iconBoxSize = if (isCompact) 48.dp else 58.dp,
                iconSize = if (isCompact) 24.dp else 28.dp,
                iconCorner = if (isCompact) 14.dp else 18.dp,
                titleStyle = if (isCompact) MaterialTheme.typography.titleMedium
                else MaterialTheme.typography.titleLarge,
                descStyle = if (isCompact) MaterialTheme.typography.bodySmall
                else MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                spacerAfterIcon = if (isCompact) 8.dp else 12.dp,
                spacerAfterTitle = 4.dp,
            )
        }
        if (!isDark) {
            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            userScrollEnabled = true,
            verticalAlignment = Alignment.Top,
        ) { OnboardingPage(pageIndex = it, isCurrentPage = pagerState.currentPage == it) }

        if (!isDark) {
            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f))
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = chromeBg,
            shadowElevation = if (isDark) 8.dp else 0.dp,
        ) {
            OnboardingNavBar(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                pageCount = onboardingItems.size,
                currentPage = page,
                isLastPage = isLast,
                isReplay = isReplay,
                onBack = onBack,
                onNext = onNext,
                onComplete = onComplete,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OnboardingTwoPaneLayout(
    pagerState: PagerState,
    isDark: Boolean,
    isReplay: Boolean,
    onComplete: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    val page = pagerState.currentPage
    val isLast = page == onboardingItems.lastIndex

    Row(
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .weight(0.38f)
                .fillMaxHeight()
                .background(colorScheme.surfaceContainer)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            StepHeaderRow(
                page = page,
                total = onboardingItems.size,
                isReplay = isReplay,
                onSkip = onComplete,
            )

            OnboardingHero(
                page = page,
                iconBoxSize = 64.dp,
                iconSize = 32.dp,
                iconCorner = 18.dp,
                titleStyle = MaterialTheme.typography.headlineSmall,
                descStyle = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Start,
                spacerAfterIcon = 18.dp,
                spacerAfterTitle = 8.dp,
            )

            OnboardingNavBar(
                modifier = Modifier.fillMaxWidth(),
                pageCount = onboardingItems.size,
                currentPage = page,
                isLastPage = isLast,
                isReplay = isReplay,
                onBack = onBack,
                onNext = onNext,
                onComplete = onComplete,
            )
        }

        Box(
            modifier = Modifier
                .weight(0.62f)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 680.dp),
                userScrollEnabled = true,
                verticalAlignment = Alignment.Top,
            ) { OnboardingPage(pageIndex = it, isCurrentPage = pagerState.currentPage == it) }
        }
    }
}

@Composable
private fun StepHeaderRow(
    page: Int,
    total: Int,
    isReplay: Boolean,
    onSkip: () -> Unit,
) {
    val appLocale = LocalAppLocale.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colorScheme.primaryContainer)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Text(
                appLocale.format(
                    "%d / %d",
                    page + 1,
                    total,
                ),
                color = colorScheme.onPrimaryContainer,
                style = type.labelSmall,
            )
        }

        TextButton(onClick = onSkip, shape = RoundedCornerShape(50)) {
            Text(
                text = stringResource(if (isReplay) Res.string.strLabelClose else Res.string.strLabelSkip),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OnboardingHero(
    page: Int,
    iconBoxSize: Dp,
    iconSize: Dp,
    iconCorner: Dp,
    titleStyle: androidx.compose.ui.text.TextStyle,
    descStyle: androidx.compose.ui.text.TextStyle,
    textAlign: TextAlign,
    spacerAfterIcon: Dp,
    spacerAfterTitle: Dp,
) {
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 6 })
                .togetherWith(fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { -it / 6 })
        },
        label = "onboardingHero",
    ) { p ->
        val item = onboardingItems[p]
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (textAlign == TextAlign.Center) Alignment.CenterHorizontally
            else Alignment.Start,
        ) {
            Box(
                modifier = Modifier
                    .size(iconBoxSize)
                    .clip(RoundedCornerShape(iconCorner))
                    .background(colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(onboardingIcons[p]),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = colorScheme.primary,
                )
            }

            Spacer(Modifier.height(spacerAfterIcon))

            Text(
                text = stringResource(item.first),
                style = titleStyle,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                textAlign = textAlign,
            )
            Spacer(Modifier.height(spacerAfterTitle))
            Text(
                text = stringResource(item.second),
                style = descStyle,
                color = colorScheme.onSurfaceVariant,
                textAlign = textAlign,
            )
        }
    }
}

@Composable
private fun OnboardingPage(pageIndex: Int, isCurrentPage: Boolean) {
    when (pageIndex) {
        0 -> OnboardingWelcomePage()
        1 -> OnboardingChunksPage()
        2 -> OnboardingVisualCuesPage(isCurrentPage = isCurrentPage)
        3 -> OnboardingToolsPage(isCurrentPage = isCurrentPage)
        4 -> OnboardingSetupPage()
    }
}

@Composable
private fun OnboardingNavBar(
    modifier: Modifier = Modifier,
    pageCount: Int,
    currentPage: Int,
    isLastPage: Boolean,
    isReplay: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (currentPage > 0) colorScheme.surfaceContainerHigh
                    else colorScheme.surfaceContainerHigh.copy(alpha = 0f)
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (currentPage > 0) {
                IconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface,
                    ),
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_arrow_left),
                        contentDescription = stringResource(Res.string.strLabelBack),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(pageCount) { i ->
                val selected = i == currentPage
                val dotWidth by animateDpAsState(
                    targetValue = if (selected) 24.dp else 6.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "dot$i",
                )
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(dotWidth)
                        .clip(CircleShape)
                        .background(
                            if (selected) colorScheme.primary
                            else colorScheme.outlineVariant.alpha(0.5f)
                        ),
                )
            }
        }

        Button(
            onClick = if (isLastPage) onComplete else onNext,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 4.dp,
            ),
        ) {
            Text(
                text = when {
                    isLastPage && isReplay -> stringResource(Res.string.strLabelDone)
                    isLastPage -> stringResource(Res.string.strLabelStart)
                    else -> stringResource(Res.string.strLabelNext)
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
