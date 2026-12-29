package com.quranapp.android.screens.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.MainDestinationTopBar
import com.quranapp.android.components.common.Chip
import com.quranapp.android.components.common.Loader
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.components.library.iconRes
import com.quranapp.android.components.library.subtitleLabel
import com.quranapp.android.components.library.titleLabel
import com.quranapp.android.components.player.MINI_PLAYER_HEIGHT
import com.quranapp.android.components.player.rememberMiniPlayerVisibilityState
import com.quranapp.android.components.reader.navigator.ChapterCard
import com.quranapp.android.components.reader.navigator.FilterField
import com.quranapp.android.components.reader.navigator.HizbCard
import com.quranapp.android.components.reader.navigator.JuzCard
import com.quranapp.android.db.relations.NavigationUnit
import com.quranapp.android.db.relations.SurahWithLocalizations
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.any
import com.quranapp.android.generated.resources.chapterFilterLengthLong
import com.quranapp.android.generated.resources.chapterFilterLengthMedium
import com.quranapp.android.generated.resources.chapterFilterLengthShort
import com.quranapp.android.generated.resources.chapterFilters
import com.quranapp.android.generated.resources.clearFilters
import com.quranapp.android.generated.resources.continue_reading
import com.quranapp.android.generated.resources.dr_icon_chevron_right
import com.quranapp.android.generated.resources.dr_icon_filter
import com.quranapp.android.generated.resources.dr_icon_history
import com.quranapp.android.generated.resources.dr_icon_read_quran
import com.quranapp.android.generated.resources.dr_icon_sort
import com.quranapp.android.generated.resources.filterSectionLength
import com.quranapp.android.generated.resources.home_history
import com.quranapp.android.generated.resources.home_start_reading_fatihah
import com.quranapp.android.generated.resources.ic_recitation_flag
import com.quranapp.android.generated.resources.ic_recitation_flag_filled
import com.quranapp.android.generated.resources.last_recitation_empty_hint
import com.quranapp.android.generated.resources.last_recitation_progress_ayahs
import com.quranapp.android.generated.resources.last_recitation_recent_label
import com.quranapp.android.generated.resources.last_recitation_title
import com.quranapp.android.generated.resources.reader_mode_guided
import com.quranapp.android.generated.resources.reader_mode_mushaf
import com.quranapp.android.generated.resources.reader_mode_vbv
import com.quranapp.android.generated.resources.sajda
import com.quranapp.android.generated.resources.strHintSearchBy
import com.quranapp.android.generated.resources.strHintSearchChapter
import com.quranapp.android.generated.resources.strHintSearchHizb
import com.quranapp.android.generated.resources.strLabelDone
import com.quranapp.android.generated.resources.strTitleChapInfoRevType
import com.quranapp.android.generated.resources.strTitleFilters
import com.quranapp.android.generated.resources.strTitleHolyQuran
import com.quranapp.android.generated.resources.strTitleMadani
import com.quranapp.android.generated.resources.strTitleMakki
import com.quranapp.android.generated.resources.strTitleReaderChapters
import com.quranapp.android.generated.resources.strTitleReaderHizb
import com.quranapp.android.generated.resources.strTitleReaderJuz
import com.quranapp.android.generated.resources.withSajda
import com.quranapp.android.generated.resources.withoutSajda
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.tightTextStyle
import com.quranapp.android.utils.quran.QuranMeta
import com.quranapp.android.utils.reader.ReaderChapterIndexFilters
import com.quranapp.android.utils.reader.ReaderChapterLengthFilter
import com.quranapp.android.utils.reader.ReaderChapterRevelationFilter
import com.quranapp.android.utils.reader.ReaderChapterSajdaFilter
import com.quranapp.android.utils.reader.factory.ReaderFactory
import com.quranapp.android.utils.reader.filteredByChapterIndex
import com.quranapp.android.viewmodel.ReadHistoryViewModel
import com.quranapp.android.viewmodel.ReaderIndexViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private enum class ReaderIndexTab {
    chapters,
    juz,
    hizb,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderIndexScreen(
    bottomBarInset: Dp = 0.dp,
) {
    val viewModel = appViewModel<ReaderIndexViewModel>()

    val surahs by viewModel.surahs.collectAsState()
    val juzs by viewModel.juzs.collectAsState()
    val hizbs by viewModel.hizbs.collectAsState()

    val tabs = remember {
        listOf(
            ReaderIndexTab.chapters,
            ReaderIndexTab.juz,
            ReaderIndexTab.hizb,
        )
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val listReversed = remember { mutableStateMapOf<ReaderIndexTab, Boolean>() }

    val chaptersListState = rememberLazyGridState()
    val juzListState = rememberLazyGridState()
    val hizbListState = rememberLazyGridState()

    val scope = rememberCoroutineScope()

    val playerVisibilityState = rememberMiniPlayerVisibilityState()
    val listBottomPadding = bottomBarInset +
        (if (playerVisibilityState.isVisible) MINI_PLAYER_HEIGHT else 0.dp) +
        20.dp

    fun toggleSort(tab: ReaderIndexTab, state: LazyGridState) {
        listReversed[tab] = !listReversed.getOrDefault(tab, false)
        scope.launch { state.scrollToItem(0) }
    }

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
            WindowInsetsSides.Horizontal,
        ),
        topBar = {
            Column {
                MainDestinationTopBar(
                    title = stringResource(Res.string.strTitleHolyQuran),
                )
                ReaderIndexTabs(
                    selectedTabIndex = pagerState.currentPage,
                    onTabSelected = { index ->
                        if (index == pagerState.currentPage) {
                            scope.launch {
                                when (index) {
                                    0 -> chaptersListState.animateScrollToItem(0)
                                    1 -> juzListState.animateScrollToItem(0)
                                    2 -> hizbListState.animateScrollToItem(0)
                                }
                            }
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                    },
                )
            }
        },
    ) { paddingValues ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) { page ->
            when (page) {
                0 -> ReaderIndexChaptersList(
                    viewModel = viewModel,
                    surahs = surahs,
                    reversed = listReversed.getOrDefault(ReaderIndexTab.chapters, false),
                    onToggleSort = { toggleSort(ReaderIndexTab.chapters, chaptersListState) },
                    listState = chaptersListState,
                    bottomPadding = listBottomPadding,
                )

                1 -> ReaderIndexJuzList(
                    viewModel = viewModel,
                    juzs = juzs,
                    reversed = listReversed.getOrDefault(ReaderIndexTab.juz, false),
                    onToggleSort = { toggleSort(ReaderIndexTab.juz, juzListState) },
                    listState = juzListState,
                    bottomPadding = listBottomPadding,
                )

                2 -> ReaderIndexHizbList(
                    viewModel = viewModel,
                    hizbs = hizbs,
                    reversed = listReversed.getOrDefault(ReaderIndexTab.hizb, false),
                    onToggleSort = { toggleSort(ReaderIndexTab.hizb, hizbListState) },
                    listState = hizbListState,
                    bottomPadding = listBottomPadding,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderIndexTabs(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabLabels = listOf(
        stringResource(Res.string.strTitleReaderChapters),
        stringResource(Res.string.strTitleReaderJuz),
        stringResource(Res.string.strTitleReaderHizb),
    )

    PrimaryTabRow(
        selectedTabIndex = selectedTabIndex,
        modifier = modifier.fillMaxWidth(),
        containerColor = colorScheme.surfaceContainer,
        contentColor = colorScheme.primary,
    ) {
        tabLabels.forEachIndexed { index, titleText ->
            val isSelected = selectedTabIndex == index
            Tab(
                selected = isSelected,
                selectedContentColor = colorScheme.primary,
                unselectedContentColor = colorScheme.onSurfaceVariant,
                onClick = { onTabSelected(index) },
                text = {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderIndexChaptersList(
    viewModel: ReaderIndexViewModel,
    surahs: List<SurahWithLocalizations>,
    reversed: Boolean,
    onToggleSort: () -> Unit,
    listState: LazyGridState,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val favChapters by viewModel.favouriteChapters.collectAsStateWithLifecycle()

    val chapterFilters by viewModel.chapterIndexFilters.collectAsState()
    val surahNosWithSajdah by viewModel.surahNosWithSajdah.collectAsState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filteredSurahs by remember { mutableStateOf(surahs) }
    var filterSheetOpen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(
        searchQuery,
        surahs,
        reversed,
        chapterFilters,
        surahNosWithSajdah,
    ) {
        val query = searchQuery.lowercase().trim()
        val searched = if (query.isEmpty()) {
            surahs
        } else {
            val surahNos = viewModel.repository.searchSurahNos(query)
            surahs.filter { it.surah.surahNo in surahNos }
        }
        val filtered = searched.filteredByChapterIndex(chapterFilters, surahNosWithSajdah)
        filteredSurahs = if (reversed) filtered.reversed() else filtered
    }

    if (surahs.isEmpty()) return Loader(true)

    val isFilterApplied = !chapterFilters.isDefault()

    BoxWithConstraints {
        val cellCount = if (maxWidth < 600.dp) 1 else 2

        Box(modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(cellCount),
                state = listState,
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = bottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "home_last_read_shortcut", span = { GridItemSpan(maxLineSpan) }) {
                    HomeLastReadShortcutCard(
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterField(
                            modifier = Modifier.weight(1f),
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            hint = stringResource(Res.string.strHintSearchChapter),
                            keyboardType = KeyboardType.Text,
                        )

                        BadgedBox(
                            badge = {
                                if (isFilterApplied) {
                                    Badge()
                                }
                            }
                        ) {
                            IconButton(
                                onClick = { filterSheetOpen = true },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.dr_icon_filter),
                                    contentDescription = stringResource(Res.string.chapterFilters),
                                    tint = if (isFilterApplied) colorScheme.primary else colorScheme.onBackground
                                )
                            }
                        }

                        InlineSortButton(
                            reversed = reversed,
                            onClick = onToggleSort,
                        )
                    }
                }

                items(filteredSurahs, key = { it.surah.surahNo }) { surah ->
                    val isFav = favChapters.contains(surah.surah.surahNo)

                    ChapterCard(
                        surah = surah,
                        isFavourite = isFav,
                        onClick = {
                            Platform.navigator.navigate(AppRoute.Reader(ReaderFactory.chapter(surah.surah.surahNo)))
                        },
                        onToggleFavourite = {
                            scope.launch {
                                if (isFav) {
                                    viewModel.removeFromFavourites(
                                        surah.surah.surahNo,
                                        favChapters
                                    )
                                } else {
                                    viewModel.addToFavourites(
                                        surah.surah.surahNo,
                                        favChapters
                                    )
                                }
                            }
                        }
                    )
                }
            }

            ReaderIndexChapterFiltersSheet(
                isOpen = filterSheetOpen,
                onDismiss = { filterSheetOpen = false },
                filters = chapterFilters,
                onSetFilters = { viewModel.setChapterIndexFilters(it) },
            )
        }
    }
}

@Composable
private fun HomeLastReadShortcutCard(
    modifier: Modifier = Modifier,
) {
    val historyViewModel = appViewModel<ReadHistoryViewModel>()
    val chapterNames by historyViewModel.chapterNames.collectAsStateWithLifecycle()
    val mainHistory by historyViewModel.mainHistory.collectAsStateWithLifecycle()
    val recentHistories by historyViewModel.recentHistories.collectAsStateWithLifecycle()
    val latestRecent = recentHistories.firstOrNull { !it.isMain }

    if (mainHistory == null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = colorScheme.primaryContainer.alpha(0.55f),
            border = BorderStroke(1.dp, colorScheme.primary.alpha(0.22f)),
            onClick = {
                Platform.navigator.navigate(
                    AppRoute.Reader(
                        ReaderFactory.chapter(1) {
                            readerMode = ReaderMode.Guided
                        }
                    )
                )
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.primary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_recitation_flag),
                                contentDescription = null,
                                tint = colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.last_recitation_title),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                        )
                        Text(
                            text = stringResource(Res.string.home_start_reading_fatihah),
                            style = MaterialTheme.typography.titleSmall.merge(tightTextStyle),
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(Res.string.last_recitation_empty_hint),
                            style = MaterialTheme.typography.bodySmall.merge(tightTextStyle),
                            color = colorScheme.onSurface.alpha(0.75f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_chevron_right),
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                if (latestRecent != null) {
                    val recentChapterName = chapterNames[latestRecent.chapterNo].orEmpty()
                    val recentTitle = latestRecent.titleLabel(recentChapterName)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colorScheme.surface.alpha(0.75f),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clip(CircleShape)
                                .clickable {
                                    ReaderFactory.fromHistory(latestRecent)?.let {
                                        Platform.navigator.navigate(AppRoute.Reader(it))
                                    }
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.dr_icon_history),
                                    contentDescription = null,
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = stringResource(Res.string.last_recitation_recent_label, recentTitle),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = colorScheme.surface.alpha(0.75f),
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .clip(CircleShape)
                                .clickable {
                                    Platform.navigator.navigate(AppRoute.Screen(AppRoutes.READ_HISTORY))
                                },
                        ) {
                            Text(
                                text = stringResource(Res.string.home_history),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val lastRead = mainHistory!!
    val chapterName = chapterNames[lastRead.chapterNo].orEmpty()
    val readerMode = ReaderMode.fromValue(lastRead.readerMode)
    val title = lastRead.titleLabel(chapterName)
    val subtitle = lastRead.subtitleLabel(chapterName)
    val modeLabel = when (readerMode) {
        ReaderMode.Guided -> stringResource(Res.string.reader_mode_guided)
        ReaderMode.VerseByVerse -> stringResource(Res.string.reader_mode_vbv)
        ReaderMode.Reading -> stringResource(Res.string.reader_mode_guided)
    }
    val globalAyahIndex = QuranMeta.getGlobalAyahIndex(lastRead.chapterNo, lastRead.fromVerseNo)
    val progressFraction = QuranMeta.getQuranProgressFraction(lastRead.chapterNo, lastRead.fromVerseNo)
    val progressPct = ((progressFraction * 1000f).toInt() / 10.0)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.primaryContainer.alpha(0.55f),
        border = BorderStroke(1.dp, colorScheme.primary.alpha(0.24f)),
        onClick = {
            ReaderFactory.fromHistory(lastRead)?.let {
                Platform.navigator.navigate(AppRoute.Reader(it))
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.primary,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_recitation_flag_filled),
                            contentDescription = null,
                            tint = colorScheme.onPrimary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.last_recitation_title),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                        )
                        Text(
                            text = "· $modeLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.merge(tightTextStyle),
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.merge(tightTextStyle),
                            color = colorScheme.onSurface.alpha(0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = colorScheme.surface.alpha(0.75f),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            Platform.navigator.navigate(AppRoute.Screen(AppRoutes.READ_HISTORY))
                        },
                ) {
                    Text(
                        text = stringResource(Res.string.home_history),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            if (globalAyahIndex > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = colorScheme.primary,
                        trackColor = colorScheme.primary.alpha(0.16f),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(Res.string.last_recitation_progress_ayahs, globalAyahIndex),
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurface.alpha(0.70f),
                        )
                        Text(
                            text = "$progressPct%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderIndexChapterFiltersSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    filters: ReaderChapterIndexFilters,
    onSetFilters: (ReaderChapterIndexFilters) -> Unit,
) {
    BottomSheet(
        isOpen = isOpen,
        onDismiss = onDismiss,
        icon = Res.drawable.dr_icon_filter,
        title = stringResource(Res.string.strTitleFilters),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(Res.string.strTitleChapInfoRevType),
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Chip(
                    selected = filters.revelation == ReaderChapterRevelationFilter.any,
                    onClick = {
                        onSetFilters(filters.copy(revelation = ReaderChapterRevelationFilter.any))
                    },
                    label = { Text(stringResource(Res.string.any)) },
                )
                Chip(
                    selected = filters.revelation == ReaderChapterRevelationFilter.meccan,
                    onClick = {
                        onSetFilters(filters.copy(revelation = ReaderChapterRevelationFilter.meccan))
                    },
                    label = { Text(stringResource(Res.string.strTitleMakki)) },
                )
                Chip(
                    selected = filters.revelation == ReaderChapterRevelationFilter.medinan,
                    onClick = {
                        onSetFilters(filters.copy(revelation = ReaderChapterRevelationFilter.medinan))
                    },
                    label = { Text(stringResource(Res.string.strTitleMadani)) },
                )
            }

            Text(
                text = stringResource(Res.string.sajda),
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Chip(
                    selected = filters.sajda == ReaderChapterSajdaFilter.any,
                    onClick = {
                        onSetFilters(filters.copy(sajda = ReaderChapterSajdaFilter.any))
                    },
                    label = { Text(stringResource(Res.string.any)) },
                )
                Chip(
                    selected = filters.sajda == ReaderChapterSajdaFilter.withSajda,
                    onClick = {
                        onSetFilters(filters.copy(sajda = ReaderChapterSajdaFilter.withSajda))
                    },
                    label = { Text(stringResource(Res.string.withSajda)) },
                )
                Chip(
                    selected = filters.sajda == ReaderChapterSajdaFilter.withoutSajda,
                    onClick = {
                        onSetFilters(filters.copy(sajda = ReaderChapterSajdaFilter.withoutSajda))
                    },
                    label = { Text(stringResource(Res.string.withoutSajda)) },
                )
            }

            Text(
                text = stringResource(Res.string.filterSectionLength),
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Chip(
                    selected = filters.length == ReaderChapterLengthFilter.any,
                    onClick = {
                        onSetFilters(filters.copy(length = ReaderChapterLengthFilter.any))
                    },
                    label = { Text(stringResource(Res.string.any)) },
                )
                Chip(
                    selected = filters.length == ReaderChapterLengthFilter.short,
                    onClick = {
                        onSetFilters(filters.copy(length = ReaderChapterLengthFilter.short))
                    },
                    label = { Text(stringResource(Res.string.chapterFilterLengthShort)) },
                )
                Chip(
                    selected = filters.length == ReaderChapterLengthFilter.medium,
                    onClick = {
                        onSetFilters(filters.copy(length = ReaderChapterLengthFilter.medium))
                    },
                    label = { Text(stringResource(Res.string.chapterFilterLengthMedium)) },
                )
                Chip(
                    selected = filters.length == ReaderChapterLengthFilter.long,
                    onClick = {
                        onSetFilters(filters.copy(length = ReaderChapterLengthFilter.long))
                    },
                    label = { Text(stringResource(Res.string.chapterFilterLengthLong)) },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorScheme.surfaceContainer)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { onSetFilters(ReaderChapterIndexFilters.Default) },
            ) {
                Text(stringResource(Res.string.clearFilters))
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text(stringResource(Res.string.strLabelDone))
            }
        }
    }
}

@Composable
private fun ReaderIndexJuzList(
    viewModel: ReaderIndexViewModel,
    juzs: List<NavigationUnit>,
    reversed: Boolean,
    onToggleSort: () -> Unit,
    listState: LazyGridState,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filteredJuzs by remember { mutableStateOf(juzs) }

    LaunchedEffect(searchQuery, juzs, reversed) {
        val query = searchQuery.lowercase().trim()
        val base = if (query.isEmpty()) {
            juzs
        } else {
            val surahNos = viewModel.repository.searchSurahNos(query)
            juzs.filter { juz ->
                juz.unitNo.toString().contains(query)
                        || juz.ranges.any { it.surah.surah.surahNo in surahNos }
            }
        }
        filteredJuzs = if (reversed) base.reversed() else base
    }

    if (juzs.isEmpty()) return Loader(true)

    BoxWithConstraints {
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (maxWidth < 600.dp) 1 else 2),
            state = listState,
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = bottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterField(
                        modifier = Modifier.weight(1f),
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        hint = stringResource(Res.string.strHintSearchBy),
                        keyboardType = KeyboardType.Text,
                    )
                    InlineSortButton(
                        reversed = reversed,
                        onClick = onToggleSort,
                    )
                }
            }

            items(filteredJuzs, key = { it.unitNo }) { juz ->
                JuzCard(
                    juz = juz,
                    onClick = {
                        Platform.navigator.navigate(AppRoute.Reader(ReaderFactory.juz(juz.unitNo)))
                    },
                )
            }
        }
    }
}

@Composable
private fun ReaderIndexHizbList(
    viewModel: ReaderIndexViewModel,
    hizbs: List<NavigationUnit>,
    reversed: Boolean,
    onToggleSort: () -> Unit,
    listState: LazyGridState,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filteredHizbs by remember { mutableStateOf(hizbs) }

    LaunchedEffect(searchQuery, hizbs, reversed) {
        val query = searchQuery.lowercase().trim()
        val base = if (query.isEmpty()) {
            hizbs
        } else {
            val surahNos = viewModel.repository.searchSurahNos(query)
            hizbs.filter { hizb ->
                hizb.unitNo.toString().contains(query)
                        || hizb.ranges.any { it.surah.surah.surahNo in surahNos }
            }
        }
        filteredHizbs = if (reversed) base.reversed() else base
    }

    if (hizbs.isEmpty()) return Loader(true)

    BoxWithConstraints {
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (maxWidth < 300.dp) 1 else 2),
            state = listState,
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = bottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterField(
                        modifier = Modifier.weight(1f),
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        hint = stringResource(Res.string.strHintSearchHizb),
                        keyboardType = KeyboardType.Text,
                    )
                    InlineSortButton(
                        reversed = reversed,
                        onClick = onToggleSort,
                    )
                }
            }

            items(filteredHizbs, key = { it.unitNo }) { hizb ->
                HizbCard(
                    hizb = hizb,
                    onClick = {
                        Platform.navigator.navigate(AppRoute.Reader(ReaderFactory.hizb(hizb.unitNo)))
                    }
                )
            }
        }
    }
}

@Composable
private fun InlineSortButton(
    reversed: Boolean,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(44.dp),
    ) {
        Icon(
            painter = painterResource(Res.drawable.dr_icon_sort),
            contentDescription = null,
            tint = if (reversed) colorScheme.primary else colorScheme.onBackground,
            modifier = Modifier.size(22.dp),
        )
    }
}
