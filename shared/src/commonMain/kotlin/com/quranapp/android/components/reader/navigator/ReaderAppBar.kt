package com.quranapp.android.components.reader.navigator

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.ChapterIcon
import com.quranapp.android.components.JuzIcon
import com.quranapp.android.components.common.dialogs.SimpleTooltip
import com.quranapp.android.components.reader.guided.BeatPacerIcon
import com.quranapp.android.components.reader.guided.GuidedAssistSheet
import com.quranapp.android.components.reader.guided.GuidedLegendSheet
import com.quranapp.android.components.reader.guided.presetShortLabel
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.col_moon_star
import com.quranapp.android.generated.resources.col_sun
import com.quranapp.android.generated.resources.dr_icon_chevron_down
import com.quranapp.android.generated.resources.dr_icon_chevron_left
import com.quranapp.android.generated.resources.dr_icon_help
import com.quranapp.android.generated.resources.dr_icon_settings
import com.quranapp.android.generated.resources.dr_icon_translations
import com.quranapp.android.generated.resources.guided_assist_chip
import com.quranapp.android.generated.resources.guided_legend_chip
import com.quranapp.android.generated.resources.guided_pacer_chip
import com.quranapp.android.generated.resources.reader_mode_guided
import com.quranapp.android.generated.resources.reader_mode_mushaf
import com.quranapp.android.generated.resources.reader_mode_vbv
import com.quranapp.android.generated.resources.theme_dark
import com.quranapp.android.generated.resources.theme_light
import com.quranapp.android.generated.resources.theme_switch_to_dark
import com.quranapp.android.generated.resources.theme_switch_to_light
import com.quranapp.android.generated.resources.enterFullscreen
import com.quranapp.android.generated.resources.ic_expand
import com.quranapp.android.generated.resources.ic_mode_mushaf
import com.quranapp.android.generated.resources.ic_mode_verse
import com.quranapp.android.generated.resources.ic_reading_flow
import com.quranapp.android.generated.resources.ic_recitation_flag
import com.quranapp.android.generated.resources.ic_recitation_flag_filled
import com.quranapp.android.generated.resources.labelHizbNo
import com.quranapp.android.generated.resources.last_recitation_current_badge
import com.quranapp.android.generated.resources.last_recitation_set_action
import com.quranapp.android.generated.resources.strDescGoBack
import com.quranapp.android.generated.resources.strLabelJuzNo
import com.quranapp.android.generated.resources.strLabelPageNo
import com.quranapp.android.generated.resources.strLabelSelectTranslations
import com.quranapp.android.generated.resources.strTitleReaderHizb
import com.quranapp.android.generated.resources.strTitleSettings
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.platform.AppThemeMode
import com.quranapp.android.platform.Platform
import com.quranapp.android.platform.rememberBackInvoker
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.miscellenous.Keys
import com.quranapp.android.utils.reader.toQuranMushafId
import com.quranapp.android.viewmodel.ReaderUiState
import com.quranapp.android.viewmodel.ReaderViewModel
import com.quranapp.android.viewmodel.ReaderViewType
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

internal data class ReaderAppBarDimensions(
    val statusBarHeight: Dp,
    val toolbarHeight: Dp,
    val headerHeight: Dp,
    val dividerHeight: Dp,
    val dividerCount: Int,
) {
    /** Toolbar, sticky header, and dividers. The status bar is not part of this range. */
    val collapsibleHeight: Dp
        get() = toolbarHeight + headerHeight + (dividerHeight * dividerCount)
}

@Composable
internal fun rememberAppBarDimensions(isWideScreen: Boolean): ReaderAppBarDimensions {
    val statusBarHeight = TopAppBarDefaults.windowInsets.asPaddingValues().calculateTopPadding()
    val toolbarHeight = TopAppBarDefaults.TopAppBarExpandedHeight

    return remember(isWideScreen, statusBarHeight) {
        ReaderAppBarDimensions(
            statusBarHeight = statusBarHeight,
            toolbarHeight = toolbarHeight,
            headerHeight = if (isWideScreen) 0.dp else 52.dp,
            dividerHeight = 1.dp,
            dividerCount = if (isWideScreen) 1 else 2,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderAppBar(
    readerVm: ReaderViewModel,
    isWideScreen: Boolean,
    scrollBehavior: TopAppBarScrollBehavior,
    onEnterFullscreen: () -> Unit = {},
) {
    val appBarDims = rememberAppBarDimensions(isWideScreen)

    val invokeBack = rememberBackInvoker()
    val uiState by readerVm.uiState.collectAsStateWithLifecycle()
    val readerMode by readerVm.readerMode.collectAsState()
    var showNavigatorSheet by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(true)

    val density = LocalDensity.current
    val statusBarPx = with(density) { appBarDims.statusBarHeight.roundToPx() }
    val collapsiblePx = with(density) { appBarDims.collapsibleHeight.roundToPx() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clipToBounds()
            .readerAppBarHeight(scrollBehavior, statusBarPx, collapsiblePx),
        shadowElevation = if (isWideScreen) 4.dp else 0.dp,
        color = colorScheme.surfaceContainer
    ) {
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .offset(y = appBarDims.statusBarHeight)
                    .requiredHeight(appBarDims.collapsibleHeight)
            ) {
                CenterAlignedTopAppBar(
                    modifier = Modifier.height(appBarDims.toolbarHeight),
                    windowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colorScheme.surfaceContainer,
                        scrolledContainerColor = colorScheme.surfaceContainer,
                    ),
                    title = {
                        ModeTabs(readerVm, readerMode)
                    },
                    navigationIcon = {
                        SimpleTooltip(text = stringResource(Res.string.strDescGoBack)) {
                            IconButton(
                                onClick = {
                                    invokeBack()
                                }
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.dr_icon_chevron_left),
                                    contentDescription = stringResource(Res.string.strDescGoBack),
                                )
                            }
                        }
                    },
                    actions = {
                        if (isWideScreen) {
                            when (readerMode) {
                                ReaderMode.Guided -> {
                                    StickyHeaderModeGuided(readerVm, uiState, true) {}
                                }

                                ReaderMode.Reading -> Unit

                                else -> {
                                    StickyHeaderModeVbV(readerVm, uiState, true) {}
                                }
                            }
                        }

                        val mainRecitation by readerVm.mainRecitation.collectAsStateWithLifecycle()
                        val actionScope = rememberCoroutineScope()
                        val currentTargetVerse = readerVm.lastKnownVerse
                            ?: (uiState.viewType as? ReaderViewType.Chapter)?.let {
                                com.quranapp.android.models.ChapterVersePair(it.chapterNo, 1)
                            }
                        val isCurrentLastRecitation = mainRecitation != null &&
                            currentTargetVerse != null &&
                            mainRecitation?.chapterNo == currentTargetVerse.chapterNo &&
                            mainRecitation?.fromVerseNo == currentTargetVerse.verseNo
                        val flagLabel = stringResource(
                            if (isCurrentLastRecitation) Res.string.last_recitation_current_badge
                            else Res.string.last_recitation_set_action
                        )
                        if (currentTargetVerse != null) {
                            SimpleTooltip(text = flagLabel) {
                                IconButton(
                                    onClick = {
                                        actionScope.launch {
                                            readerVm.markLastRecitation(
                                                chapterNo = currentTargetVerse.chapterNo,
                                                verseNo = currentTargetVerse.verseNo,
                                            )
                                        }
                                    },
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            if (isCurrentLastRecitation) Res.drawable.ic_recitation_flag_filled
                                            else Res.drawable.ic_recitation_flag
                                        ),
                                        contentDescription = flagLabel,
                                        tint = if (isCurrentLastRecitation) colorScheme.primary else colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }

                        val isDarkTheme = ThemeUtils.observeDarkTheme()
                        val themeScope = rememberCoroutineScope()
                        SimpleTooltip(
                            text = stringResource(if (isDarkTheme) Res.string.theme_light else Res.string.theme_dark),
                        ) {
                            IconButton(
                                onClick = {
                                    val nextMode = if (isDarkTheme) AppThemeMode.Light else AppThemeMode.Dark
                                    themeScope.launch {
                                        ThemeUtils.setThemeMode(nextMode)
                                        ThemeUtils.applyNightMode(nextMode)
                                    }
                                },
                            ) {
                                Icon(
                                    painter = painterResource(
                                        if (isDarkTheme) Res.drawable.col_sun else Res.drawable.col_moon_star
                                    ),
                                    contentDescription = stringResource(
                                        if (isDarkTheme) Res.string.theme_switch_to_light else Res.string.theme_switch_to_dark,
                                    ),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        SimpleTooltip(text = stringResource(Res.string.enterFullscreen)) {
                            IconButton(onClick = onEnterFullscreen) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_expand),
                                    contentDescription = stringResource(Res.string.enterFullscreen),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        SimpleTooltip(text = stringResource(Res.string.strTitleSettings)) {
                            IconButton(
                                onClick = {
                                    openReaderSetting(null)
                                },
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.dr_icon_settings),
                                    contentDescription = stringResource(Res.string.strTitleSettings),
                                )
                            }
                        }
                    },
                )

                HorizontalDivider(
                    thickness = appBarDims.dividerHeight,
                    color = colorScheme.outlineVariant.alpha(0.5f)
                )

                if (!isWideScreen) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(appBarDims.headerHeight),
                        contentAlignment = Alignment.Center
                    ) {
                        when (readerMode) {
                            ReaderMode.Guided -> {
                                StickyHeaderModeGuided(readerVm, uiState, false) {
                                    if (!isWideScreen) {
                                        showNavigatorSheet = true
                                    }
                                }
                            }

                            ReaderMode.Reading -> {
                                StickyHeaderModeMushaf(readerVm) {
                                    if (!isWideScreen) {
                                        showNavigatorSheet = true
                                    }
                                }
                            }

                            else -> {
                                StickyHeaderModeVbV(readerVm, uiState, false) {
                                    if (!isWideScreen) {
                                        showNavigatorSheet = true
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        thickness = appBarDims.dividerHeight,
                        color = colorScheme.outlineVariant.alpha(0.5f)
                    )
                }
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(appBarDims.statusBarHeight)
                    .background(colorScheme.surfaceContainer)
            )
        }
    }

    if (showNavigatorSheet && !isWideScreen) {
        ModalBottomSheet(
            onDismissRequest = { showNavigatorSheet = false },
            sheetState = sheetState,
            scrimColor = colorScheme.scrim.alpha(0.5f),
            containerColor = colorScheme.background,
            contentColor = colorScheme.onSurface,
            dragHandle = null,
            sheetGesturesEnabled = false,
            contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom) },
        ) {
            ReaderNavigator(
                readerVm = readerVm,
                isInModal = true,
            ) { showNavigatorSheet = false }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private fun Modifier.readerAppBarHeight(
    scrollBehavior: TopAppBarScrollBehavior,
    statusBarPx: Int,
    collapsiblePx: Int,
): Modifier = layout { measurable, constraints ->
    // Read during measure so scrolling does not recompose the bar.
    val chromePx = (collapsiblePx + scrollBehavior.state.heightOffset)
        .roundToInt()
        .coerceIn(0, collapsiblePx)

    val height = statusBarPx + chromePx
    val width = constraints.maxWidth

    val placeable = measurable.measure(
        constraints.copy(
            minWidth = width,
            maxWidth = width,
            minHeight = height,
            maxHeight = height,
        )
    )

    layout(width, height) {
        placeable.place(0, 0)
    }
}

@Composable
private fun ModeTabs(
    readerVm: ReaderViewModel,
    readerMode: ReaderMode?
) {
    val scope = rememberCoroutineScope()
    val visibleModes = remember {
        listOf(
            ReaderMode.Guided,
            ReaderMode.VerseByVerse,
        )
    }
    val showLabels = true

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(colorScheme.background)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        visibleModes.forEach { mode ->
            val isSelected = mode == readerMode
            val label = when (mode) {
                ReaderMode.Guided -> stringResource(Res.string.reader_mode_guided)
                ReaderMode.VerseByVerse -> stringResource(Res.string.reader_mode_vbv)
                ReaderMode.Reading -> stringResource(Res.string.reader_mode_mushaf)
            }

            SimpleTooltip(label) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (isSelected) colorScheme.surfaceContainer else Color.Transparent,
                        )
                        .border(
                            1.dp,
                            if (isSelected) colorScheme.outline.alpha(0.14f) else Color.Transparent,
                            RoundedCornerShape(999.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                scope.launch {
                                    ReaderPreferences.setReaderMode(mode)
                                }
                            },
                        )
                        .padding(
                            horizontal = if (showLabels) 12.dp else 13.dp,
                            vertical = 5.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        painterResource(
                            when (mode) {
                                ReaderMode.Guided -> Res.drawable.ic_reading_flow
                                ReaderMode.VerseByVerse -> Res.drawable.ic_mode_verse
                                ReaderMode.Reading -> Res.drawable.ic_mode_mushaf
                            },
                        ),
                        contentDescription = label,
                        modifier = Modifier.size(if (showLabels) 18.dp else 22.dp),
                        tint = if (isSelected) colorScheme.primary else colorScheme.onSurface.alpha(0.62f),
                    )
                    if (showLabels) {
                        Text(
                            text = label,
                            style = typography.labelMedium,
                            maxLines = 1,
                            color = if (isSelected) colorScheme.onSurface else colorScheme.onSurface.alpha(0.68f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StickyHeaderModeGuided(
    readerVm: ReaderViewModel,
    uiState: ReaderUiState,
    isWideScreen: Boolean,
    onNavigatorRequest: () -> Unit,
) {
    val guidedConfig = GuidedReadingPreferences.observeConfig()
    var showAssistSheet by rememberSaveable { mutableStateOf(false) }
    var showLegendSheet by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .then(if (isWideScreen) Modifier else Modifier.fillMaxWidth())
            .padding(horizontal = if (isWideScreen) 4.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isWideScreen) 8.dp else 6.dp),
    ) {
        Row(
            modifier = Modifier
                .clip(shapes.extraLarge)
                .background(colorScheme.primaryContainer.alpha(0.65f))
                .clickable { showAssistSheet = true }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(Res.string.guided_assist_chip, presetShortLabel(guidedConfig.preset)),
                style = typography.labelMedium,
                color = colorScheme.onPrimaryContainer,
                maxLines = 1,
            )
            Icon(
                painter = painterResource(Res.drawable.dr_icon_chevron_down),
                contentDescription = null,
                tint = colorScheme.onPrimaryContainer,
                modifier = Modifier.size(14.dp),
            )
        }

        val isPacerOpen by readerVm.guidedPacerOpen
        Row(
            modifier = Modifier
                .clip(shapes.extraLarge)
                .background(
                    if (isPacerOpen) colorScheme.primary
                    else colorScheme.secondaryContainer.alpha(0.65f)
                )
                .clickable { readerVm.guidedPacerOpen.value = !isPacerOpen }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            BeatPacerIcon(
                tint = if (isPacerOpen) colorScheme.onPrimary else colorScheme.onSecondaryContainer,
                size = 15.dp,
            )
            Text(
                text = stringResource(Res.string.guided_pacer_chip),
                style = typography.labelMedium,
                color = if (isPacerOpen) colorScheme.onPrimary else colorScheme.onSecondaryContainer,
                maxLines = 1,
            )
        }

        val legendLabel = stringResource(Res.string.guided_legend_chip)
        SimpleTooltip(text = legendLabel) {
            Row(
                modifier = Modifier
                    .clip(shapes.extraLarge)
                    .background(colorScheme.surfaceContainerHigh.alpha(0.85f))
                    .border(1.dp, colorScheme.outlineVariant.alpha(0.65f), shapes.extraLarge)
                    .clickable { showLegendSheet = true }
                    .padding(horizontal = if (isWideScreen) 10.dp else 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_help),
                    contentDescription = legendLabel,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                )
                if (isWideScreen) {
                    Text(
                        text = legendLabel,
                        style = typography.labelMedium,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }

        if (!isWideScreen) {
            Spacer(Modifier.weight(1f))

            TextButton(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = colorScheme.primary,
                ),
                onClick = onNavigatorRequest,
            ) {
                Icon(
                    painterResource(Res.drawable.dr_icon_chevron_down),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(18.dp),
                )

                when (val vt = uiState.viewType) {
                    is ReaderViewType.Juz -> JuzIcon(
                        juzNo = vt.juzNo,
                        fontSize = 22.sp,
                        color = colorScheme.primary,
                    )

                    is ReaderViewType.Hizb -> Text(
                        text = stringResource(Res.string.labelHizbNo, vt.hizbNo),
                        style = typography.labelLarge,
                        color = colorScheme.primary,
                    )

                    is ReaderViewType.Chapter -> ChapterIcon(
                        modifier = Modifier.padding(top = 8.dp),
                        chapterNo = vt.chapterNo,
                        fontSize = 32.sp,
                        color = colorScheme.primary,
                    )

                    null -> {}
                }
            }
        }
    }

    GuidedAssistSheet(
        isOpen = showAssistSheet,
        config = guidedConfig,
        onDismiss = { showAssistSheet = false },
        onOpenLegend = {
            showAssistSheet = false
            showLegendSheet = true
        },
    )

    GuidedLegendSheet(
        isOpen = showLegendSheet,
        config = guidedConfig,
        onDismiss = { showLegendSheet = false },
        onOpenAssist = {
            showLegendSheet = false
            showAssistSheet = true
        },
    )
}

@Composable
private fun StickyHeaderModeVbV(
    readerVm: ReaderViewModel,
    uiState: ReaderUiState,
    isWideScreen: Boolean,
    onNavigatorRequest: () -> Unit
) {
    Row(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SimpleTooltip(text = stringResource(Res.string.strLabelSelectTranslations)) {
            IconButton(
                onClick = {
                    openReaderSetting(SettingRoutes.TRANSLATIONS)
                }
            ) {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_translations),
                    contentDescription = stringResource(Res.string.strLabelSelectTranslations),
                    tint = colorScheme.onSurface.alpha(0.75f)
                )
            }
        }

        if (!isWideScreen) {
            Spacer(
                Modifier.weight(1f)
            )

            TextButton(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = colorScheme.primary
                ),
                onClick = onNavigatorRequest,
            ) {
                Icon(
                    painterResource(Res.drawable.dr_icon_chevron_down),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(18.dp)
                )

                when (val vt = uiState.viewType) {
                    is ReaderViewType.Juz -> JuzIcon(
                        juzNo = vt.juzNo,
                        fontSize = 22.sp,
                        color = colorScheme.primary
                    )

                    is ReaderViewType.Hizb -> Text(
                        text = stringResource(Res.string.labelHizbNo, vt.hizbNo),
                        style = typography.labelLarge,
                        color = colorScheme.primary,
                    )

                    is ReaderViewType.Chapter -> ChapterIcon(
                        modifier = Modifier.padding(top = 8.dp),
                        chapterNo = vt.chapterNo,
                        fontSize = 32.sp,
                        color = colorScheme.primary
                    )

                    null -> {}
                }
            }
        }
    }
}

@Composable
private fun StickyHeaderModeMushaf(
    readerVm: ReaderViewModel,
    onNavigatorRequest: () -> Unit
) {
    val mushafSession by readerVm.mushafSession.collectAsState()
    val currentPageNo = mushafSession.currentPageNo
    val scriptCode = ReaderPreferences.observeQuranScript()
    val scriptVariant = ReaderPreferences.observeQuranScriptVariant()

    val chaptersOfPage by produceState(
        initialValue = "",
        currentPageNo,
        scriptCode,
        scriptVariant,
    ) {
        val pageNo = currentPageNo
        if (pageNo == null || pageNo <= 0) {
            value = ""
            return@produceState
        }
        val mushafId = scriptCode.toQuranMushafId(scriptVariant)
        if (mushafId <= 0) {
            value = ""
            return@produceState
        }
        value = readerVm.repository.getChapterNamesOnMushafPage(
            mushafId,
            pageNo,
        )
    }

    val pageDivisionLabel by produceState(
        initialValue = "",
        currentPageNo,
        scriptCode,
        scriptVariant,
    ) {
        val pageNo = currentPageNo

        if (pageNo == null || pageNo <= 0) {
            value = ""
            return@produceState
        }

        val mushafId = scriptCode.toQuranMushafId(scriptVariant)

        if (mushafId <= 0) {
            value = ""
            return@produceState
        }

        val juzNo = readerVm.repository.getJuzForMushafPages(mushafId, listOf(pageNo))[pageNo]
            ?: 0
        val hizbNos = readerVm.repository.getHizbForMushafPages(mushafId, listOf(pageNo))[pageNo]
            .orEmpty()
            .filter { it > 0 }
            .distinct()
            .sorted()

        value = buildString {
            if (juzNo > 0) {
                append(getString(Res.string.strLabelJuzNo, juzNo))
            }

            if (hizbNos.isNotEmpty()) {
                if (isNotEmpty()) append(" \u2022 ")
                append(getString(Res.string.strTitleReaderHizb))
                append(" ")
                append(hizbNos.joinToString(" / "))
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            chaptersOfPage,
            style = typography.labelMedium.copy(
                lineHeightStyle = LineHeightStyle.Default.copy(
                    mode = LineHeightStyle.Mode.Tight,
                    alignment = LineHeightStyle.Alignment.Center,
                )
            ),
            modifier = Modifier.weight(0.4f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = colorScheme.onSurface.alpha(0.85f)
        )

        Box(
            Modifier.weight(0.6f),
            contentAlignment = Alignment.CenterEnd,
        ) {
            TextButton(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = colorScheme.onSurface
                ),
                onClick = onNavigatorRequest,
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                ) {
                    if (currentPageNo != null) {
                        Text(
                            stringResource(Res.string.strLabelPageNo, currentPageNo),
                            style = typography.labelLarge.copy(
                                lineHeightStyle = LineHeightStyle.Default.copy(
                                    mode = LineHeightStyle.Mode.Tight,
                                    alignment = LineHeightStyle.Alignment.Center,
                                )
                            ),
                            color = colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (pageDivisionLabel.isNotBlank()) {
                        Text(
                            text = pageDivisionLabel,
                            style = typography.labelSmall.copy(
                                lineHeightStyle = LineHeightStyle.Default.copy(
                                    mode = LineHeightStyle.Mode.Tight,
                                    alignment = LineHeightStyle.Alignment.Center,
                                )
                            ),
                            color = colorScheme.onSurface.alpha(0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Icon(
                    painterResource(Res.drawable.dr_icon_chevron_down),
                    contentDescription = null,
                    tint = colorScheme.primary,
                )
            }
        }
    }
}

@Composable
fun FullscreenReaderHeader(
    modifier: Modifier = Modifier,
    readerVm: ReaderViewModel,
) {
    val mushafSession by readerVm.mushafSession.collectAsState()
    val currentPageNo = mushafSession.currentPageNo
    val scriptCode = ReaderPreferences.observeQuranScript()
    val scriptVariant = ReaderPreferences.observeQuranScriptVariant()

    val chapterName by produceState(
        initialValue = "",
        currentPageNo,
        scriptCode,
        scriptVariant,
    ) {
        val pageNo = currentPageNo
        if (pageNo == null || pageNo <= 0) {
            value = ""
            return@produceState
        }

        val mushafId = scriptCode.toQuranMushafId(scriptVariant)
        if (mushafId <= 0) {
            value = ""
            return@produceState
        }

        value = readerVm.repository.getChapterNamesOnMushafPage(mushafId, pageNo)
    }

    val juzHizb by produceState(
        initialValue = "",
        currentPageNo,
        scriptCode,
        scriptVariant,
    ) {
        val pageNo = currentPageNo
        if (pageNo == null || pageNo <= 0) {
            value = ""
            return@produceState
        }

        val mushafId = scriptCode.toQuranMushafId(scriptVariant)
        if (mushafId <= 0) {
            value = ""
            return@produceState
        }

        val juzNo = readerVm.repository.getJuzForMushafPages(mushafId, listOf(pageNo))[pageNo] ?: 0
        val hizbNos = readerVm.repository.getHizbForMushafPages(mushafId, listOf(pageNo))[pageNo]
            .orEmpty()
            .filter { it > 0 }
            .distinct()
            .sorted()

        value = buildString {
            if (juzNo > 0) {
                append(getString(Res.string.strLabelJuzNo, juzNo))
            }

            if (hizbNos.isNotEmpty()) {
                if (isNotEmpty()) append(" • ")
                append(getString(Res.string.strTitleReaderHizb))
                append(" ")
                append(hizbNos.joinToString(" / "))
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = chapterName,
            modifier = Modifier
                .weight(1f)
                .basicMarquee(
                    initialDelayMillis = 900,
                    repeatDelayMillis = 1_200,
                ),
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurface.alpha(0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
        )

        Text(
            text = currentPageNo?.let { stringResource(Res.string.strLabelPageNo, it) }
                .orEmpty(),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )

        Text(
            text = juzHizb,
            modifier = Modifier
                .weight(1f)
                .basicMarquee(
                    initialDelayMillis = 900,
                    repeatDelayMillis = 1_200,
                ),
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurface.alpha(0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
        )
    }
}

fun openReaderSetting(destination: String?) {
    Platform.navigator.navigate(
        SettingRoutes.screen(destination)
    )
}
