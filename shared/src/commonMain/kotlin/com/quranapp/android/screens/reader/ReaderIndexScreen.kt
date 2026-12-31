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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.quranapp.android.components.reader.navigator.ChapterCard
import com.quranapp.android.components.reader.navigator.FilterField
import com.quranapp.android.db.relations.NavigationUnit
import com.quranapp.android.db.relations.SurahWithLocalizations
import com.quranapp.android.models.ChapterVersePair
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
import com.quranapp.android.generated.resources.home_jump_to_division
import com.quranapp.android.generated.resources.home_search_surah_or_juz
import com.quranapp.android.generated.resources.home_start_reading_fatihah
import com.quranapp.android.generated.resources.ic_recitation_flag
import com.quranapp.android.generated.resources.ic_recitation_flag_filled
import com.quranapp.android.generated.resources.labelHizbNo
import com.quranapp.android.generated.resources.last_recitation_empty_hint
import com.quranapp.android.generated.resources.last_recitation_progress_ayahs
import com.quranapp.android.generated.resources.last_recitation_progress_juz_ayahs
import com.quranapp.android.generated.resources.last_recitation_recent_label
import com.quranapp.android.generated.resources.last_recitation_title
import com.quranapp.android.generated.resources.reader_mode_guided
import com.quranapp.android.generated.resources.reader_mode_mushaf
import com.quranapp.android.generated.resources.reader_mode_vbv
import com.quranapp.android.generated.resources.sajda
import com.quranapp.android.generated.resources.strLabelDone
import com.quranapp.android.generated.resources.strLabelJuzNo
import com.quranapp.android.generated.resources.strTitleChapInfoRevType
import com.quranapp.android.generated.resources.strTitleFilters
import com.quranapp.android.generated.resources.strTitleHolyQuran
import com.quranapp.android.generated.resources.strTitleMadani
import com.quranapp.android.generated.resources.strTitleMakki
import com.quranapp.android.generated.resources.withSajda
import com.quranapp.android.generated.resources.withoutSajda
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderIndexScreen(
    bottomBarInset: Dp = 0.dp,
) {
    val viewModel = appViewModel<ReaderIndexViewModel>()

    val surahs by viewModel.surahs.collectAsState()
    val juzs by viewModel.juzs.collectAsState()
    val hizbs by viewModel.hizbs.collectAsState()

    var reversed by rememberSaveable { mutableStateOf(false) }
    val chaptersListState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    val listBottomPadding = bottomBarInset + 20.dp

    val isDark = ThemeUtils.observeDarkTheme()

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
            WindowInsetsSides.Horizontal,
        ),
        topBar = {
            MainDestinationTopBar(
                title = stringResource(Res.string.strTitleHolyQuran),
            )
        },
    ) { paddingValues ->
        ReaderIndexChaptersList(
            viewModel = viewModel,
            surahs = surahs,
            juzs = juzs,
            hizbs = hizbs,
            reversed = reversed,
            onToggleSort = {
                reversed = !reversed
                scope.launch { chaptersListState.scrollToItem(0) }
            },
            listState = chaptersListState,
            bottomPadding = listBottomPadding,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderIndexChaptersList(
    viewModel: ReaderIndexViewModel,
    surahs: List<SurahWithLocalizations>,
    juzs: List<NavigationUnit>,
    hizbs: List<NavigationUnit>,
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
        val parsedVerseRef = parseSurahAyahQuery(query)
        val searched = when {
            query.isEmpty() -> surahs
            parsedVerseRef != null -> surahs.filter { it.surah.surahNo == parsedVerseRef.first }
            else -> {
                val surahNos = viewModel.repository.searchSurahNos(query)
                surahs.filter { it.surah.surahNo in surahNos }
            }
        }
        val filtered = searched.filteredByChapterIndex(chapterFilters, surahNosWithSajdah)
        filteredSurahs = if (reversed) filtered.reversed() else filtered
    }

    val matchedVerse = remember(searchQuery, surahs) {
        matchVerseQuickJump(searchQuery, surahs)
    }

    val matchedDivision = remember(searchQuery, juzs, hizbs) {
        matchDivisionQuickJump(searchQuery, juzs, hizbs)
    }

    if (surahs.isEmpty()) return Loader(true)

    val isFilterApplied = !chapterFilters.isDefault()

    BoxWithConstraints(modifier = modifier) {
        val cellCount = if (maxWidth < 600.dp) 1 else 2

        Box(modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(cellCount),
                state = listState,
                modifier = Modifier.fillMaxSize(),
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
                        juzs = juzs,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                item(key = "home_search_row", span = { GridItemSpan(maxLineSpan) }) {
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
                            hint = stringResource(Res.string.home_search_surah_or_juz),
                            keyboardType = KeyboardType.Text,
                            onSubmit = {
                                when {
                                    matchedVerse != null -> {
                                        Platform.navigator.navigate(
                                            AppRoute.Reader(
                                                ReaderFactory.chapter(
                                                    matchedVerse.surahNo,
                                                    ChapterVersePair(
                                                        matchedVerse.surahNo,
                                                        matchedVerse.ayahNo,
                                                    ),
                                                )
                                            )
                                        )
                                    }

                                    matchedDivision != null -> {
                                        Platform.navigator.navigate(
                                            AppRoute.Reader(
                                                ReaderFactory.chapter(
                                                    matchedDivision.startSurahNo,
                                                    ChapterVersePair(
                                                        matchedDivision.startSurahNo,
                                                        matchedDivision.startAyahNo,
                                                    ),
                                                )
                                            )
                                        )
                                    }

                                    filteredSurahs.size == 1 -> {
                                        val surahNo = filteredSurahs.first().surah.surahNo
                                        Platform.navigator.navigate(
                                            AppRoute.Reader(ReaderFactory.chapter(surahNo))
                                        )
                                    }
                                }
                            },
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

                if (matchedVerse != null) {
                    item(key = "home_verse_jump", span = { GridItemSpan(maxLineSpan) }) {
                        VerseQuickJumpCard(
                            match = matchedVerse,
                            onClick = {
                                Platform.navigator.navigate(
                                    AppRoute.Reader(
                                        ReaderFactory.chapter(
                                            matchedVerse.surahNo,
                                            ChapterVersePair(
                                                matchedVerse.surahNo,
                                                matchedVerse.ayahNo,
                                            ),
                                        )
                                    )
                                )
                            },
                        )
                    }
                }

                if (matchedDivision != null) {
                    item(key = "home_division_jump", span = { GridItemSpan(maxLineSpan) }) {
                        DivisionQuickJumpCard(
                            match = matchedDivision,
                            onClick = {
                                Platform.navigator.navigate(
                                    AppRoute.Reader(
                                        ReaderFactory.chapter(
                                            matchedDivision.startSurahNo,
                                            ChapterVersePair(
                                                matchedDivision.startSurahNo,
                                                matchedDivision.startAyahNo,
                                            ),
                                        )
                                    )
                                )
                            },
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
    juzs: List<NavigationUnit>,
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
            color = colorScheme.primaryContainer.alpha(0.50f),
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
    val currentJuzNo = remember(lastRead.chapterNo, lastRead.fromVerseNo, juzs) {
        juzs.firstOrNull { unit ->
            unit.ranges.any { r ->
                r.surah.surah.surahNo == lastRead.chapterNo &&
                    lastRead.fromVerseNo in r.startAyah..r.endAyah
            }
        }?.unitNo
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.primaryContainer.alpha(0.50f),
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
                            text = if (currentJuzNo != null) {
                                stringResource(
                                    Res.string.last_recitation_progress_juz_ayahs,
                                    currentJuzNo,
                                    globalAyahIndex,
                                )
                            } else {
                                stringResource(Res.string.last_recitation_progress_ayahs, globalAyahIndex)
                            },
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

internal data class VerseQuickJumpMatch(
    val surahNo: Int,
    val surahName: String,
    val ayahNo: Int,
    val verseCount: Int,
)

private val SURAH_AYAH_QUERY_REGEX = Regex("^(\\d{1,3})\\s*[:.\\s/]\\s*(\\d{1,3})$")

private fun normalizeArabicDigits(input: String): String {
    if (input.none { it in '\u0660'..'\u0669' || it in '\u06F0'..'\u06F9' }) return input
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            in '\u0660'..'\u0669' -> sb.append(('0'.code + (ch.code - '\u0660'.code)).toChar())
            in '\u06F0'..'\u06F9' -> sb.append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

internal fun parseSurahAyahQuery(rawQuery: String): Pair<Int, Int>? {
    val q = normalizeArabicDigits(rawQuery.trim())
    if (q.isEmpty()) return null
    val match = SURAH_AYAH_QUERY_REGEX.matchEntire(q) ?: return null
    val surahNo = match.groupValues[1].toIntOrNull() ?: return null
    val ayahNo = match.groupValues[2].toIntOrNull() ?: return null
    if (surahNo !in QuranMeta.chapterRange || ayahNo < 1) return null
    return surahNo to ayahNo
}

private fun matchVerseQuickJump(
    rawQuery: String,
    surahs: List<SurahWithLocalizations>,
): VerseQuickJumpMatch? {
    val (surahNo, ayahNo) = parseSurahAyahQuery(rawQuery) ?: return null
    val surah = surahs.firstOrNull { it.surah.surahNo == surahNo } ?: return null
    if (ayahNo !in 1..surah.surah.ayahCount) return null
    return VerseQuickJumpMatch(
        surahNo = surahNo,
        surahName = surah.getCurrentName(),
        ayahNo = ayahNo,
        verseCount = surah.surah.ayahCount,
    )
}

@Composable
private fun VerseQuickJumpCard(
    match: VerseQuickJumpMatch,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.primaryContainer.alpha(0.50f),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.dr_icon_read_quran),
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = stringResource(
                        Res.string.home_jump_to_division,
                        "${match.surahName} ${match.surahNo}:${match.ayahNo}",
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${match.surahNo}:${match.ayahNo} / ${match.verseCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurface.alpha(0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                painter = painterResource(Res.drawable.dr_icon_chevron_right),
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private data class DivisionQuickJumpMatch(
    val isJuz: Boolean,
    val unitNo: Int,
    val startSurahNo: Int,
    val startSurahName: String,
    val startAyahNo: Int,
)

private val JUZ_QUERY_REGEX = Regex("^(?:juz|j)\\s*(\\d{1,2})$", RegexOption.IGNORE_CASE)
private val HIZB_QUERY_REGEX = Regex("^(?:hizb|h)\\s*(\\d{1,2})$", RegexOption.IGNORE_CASE)

private fun matchDivisionQuickJump(
    rawQuery: String,
    juzs: List<NavigationUnit>,
    hizbs: List<NavigationUnit>,
): DivisionQuickJumpMatch? {
    val q = rawQuery.trim()
    if (q.isEmpty()) return null

    JUZ_QUERY_REGEX.matchEntire(q)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { juzNo ->
        val unit = juzs.firstOrNull { it.unitNo == juzNo } ?: return null
        val first = unit.ranges.firstOrNull() ?: return null
        return DivisionQuickJumpMatch(
            isJuz = true,
            unitNo = juzNo,
            startSurahNo = first.surah.surah.surahNo,
            startSurahName = first.surah.getCurrentName(),
            startAyahNo = first.startAyah,
        )
    }

    HIZB_QUERY_REGEX.matchEntire(q)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { hizbNo ->
        val unit = hizbs.firstOrNull { it.unitNo == hizbNo } ?: return null
        val first = unit.ranges.firstOrNull() ?: return null
        return DivisionQuickJumpMatch(
            isJuz = false,
            unitNo = hizbNo,
            startSurahNo = first.surah.surah.surahNo,
            startSurahName = first.surah.getCurrentName(),
            startAyahNo = first.startAyah,
        )
    }

    return null
}

@Composable
private fun DivisionQuickJumpCard(
    match: DivisionQuickJumpMatch,
    onClick: () -> Unit,
) {
    val divisionLabel = if (match.isJuz) {
        stringResource(Res.string.strLabelJuzNo, match.unitNo)
    } else {
        stringResource(Res.string.labelHizbNo, match.unitNo)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.primaryContainer.alpha(0.50f),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "۞",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.primary,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = stringResource(Res.string.home_jump_to_division, divisionLabel),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${match.startSurahName} ${match.startSurahNo}:${match.startAyahNo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurface.alpha(0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                painter = painterResource(Res.drawable.dr_icon_chevron_right),
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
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
