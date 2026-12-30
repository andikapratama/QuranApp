package com.quranapp.android.components.reader.navigator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtLeast
import com.quranapp.android.components.common.Loader
import com.quranapp.android.components.common.SearchTextField
import com.quranapp.android.db.entities.quran.SurahEntity
import com.quranapp.android.db.relations.SurahWithLocalizations
import com.quranapp.android.extensions.verticalFadingEdge
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_search
import com.quranapp.android.generated.resources.reader_nav_ayah_hint
import com.quranapp.android.generated.resources.strHintSearchChapter
import com.quranapp.android.generated.resources.strLabelVerseNo
import com.quranapp.android.locale.LocalAppLocale

import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.theme.alpha
import com.quranapp.android.utils.quran.QuranMeta
import com.quranapp.android.viewmodel.ReaderViewModel
import com.quranapp.android.viewmodel.ReaderViewType
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChapterNavigatorList(
    readerVm: ReaderViewModel,
    onChapterSelected: (Int) -> Unit,
    onVerseSelected: (Int, Int) -> Unit,
    compact: Boolean = false,
    bottomContentInset: Dp = 0.dp,
) {
    val surahs by readerVm.surahs.collectAsState()
    val readerMode by readerVm.readerMode.collectAsState()
    val chapterViewState =
        readerVm.uiState.collectAsState().value.viewType as? ReaderViewType.Chapter

    val mushafSession by readerVm.mushafSession.collectAsState()
    val currentMushafId = mushafSession.layout.toMushafId()
    val currentPageNo = mushafSession.currentPageNo

    val activeChapterNo by produceState<Int?>(
        chapterViewState?.chapterNo,
        chapterViewState?.chapterNo,
        currentPageNo,
        currentMushafId
    ) {
        value = when {
            chapterViewState?.chapterNo != null && (readerMode == ReaderMode.VerseByVerse || readerMode == ReaderMode.Guided) -> chapterViewState.chapterNo

            currentPageNo != null -> {
                val firstAyahId = readerVm.repository.getFirstAyahIdOnPage(
                    currentMushafId, currentPageNo
                )

                firstAyahId?.let { QuranMeta.getVerseNoFromAyahId(it).first }
            }

            else -> null
        }
    }

    if (surahs.isEmpty()) return Loader(true)

    Row(modifier = Modifier.fillMaxHeight()) {
        ChapterList(
            readerVm = readerVm,
            surahs = surahs,
            activeChapterNo = activeChapterNo,
            onChapterSelected = onChapterSelected,
            compact = compact,
            bottomContentInset = bottomContentInset,
        )

        if (compact) {
            VerticalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
        }

        ChapterVerseList(
            currentChapter = activeChapterNo?.let { surahs.getOrNull(it - 1) }?.surah,
            activeVerseNo = readerVm.lastKnownVerse
                ?.takeIf { it.chapterNo == activeChapterNo }
                ?.verseNo,
            onVerseSelected = onVerseSelected,
            compact = compact,
            bottomContentInset = bottomContentInset,
        )
    }
}

@Composable
private fun RowScope.ChapterList(
    readerVm: ReaderViewModel,
    surahs: List<SurahWithLocalizations>,
    activeChapterNo: Int?,
    onChapterSelected: (Int) -> Unit,
    compact: Boolean = false,
    bottomContentInset: Dp = 0.dp,
) {
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = ((activeChapterNo ?: 1) - 1).fastCoerceAtLeast(0),
        initialFirstVisibleItemScrollOffset = -100
    )

    var filteredSurahs by remember { mutableStateOf(surahs) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(searchQuery, surahs) {
        val query = searchQuery.lowercase().trim()

        if (query.isEmpty()) {
            filteredSurahs = surahs
        } else {
            val surahNos = readerVm.repository.searchSurahNos(query)

            filteredSurahs = surahs.filter { surah ->
                surah.surah.surahNo in surahNos
            }

            gridState.readerNavigatorScrollToIndex(0)
        }
    }

    LaunchedEffect(activeChapterNo) {
        val index = ((activeChapterNo ?: 1) - 1).fastCoerceAtLeast(0)
        gridState.readerNavigatorScrollToIndex(index)
    }

    Column(
        Modifier.weight(1f)
    ) {
        Box(
            modifier = Modifier.padding(
                start = if (compact) 10.dp else 16.dp,
                end = if (compact) 8.dp else 16.dp,
                top = if (compact) 10.dp else 16.dp,
                bottom = if (compact) 6.dp else 8.dp,
            )
        ) {
            FilterField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                hint = stringResource(Res.string.strHintSearchChapter),
                keyboardType = KeyboardType.Text,
                compact = compact,
            )
        }

        BoxWithConstraints(
            Modifier.verticalFadingEdge(gridState)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (compact || maxWidth < 800.dp) 1 else 2),
                modifier = Modifier.fillMaxWidth(),
                state = gridState,
                contentPadding = PaddingValues(
                    start = if (compact) 10.dp else 16.dp,
                    end = if (compact) 8.dp else 16.dp,
                    top = if (compact) 6.dp else 16.dp,
                    bottom = 64.dp + bottomContentInset
                ),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp),
            ) {
                items(filteredSurahs, key = { it.surah.surahNo }) { surah ->
                    val isCurrent = activeChapterNo == surah.surah.surahNo
                    if (compact) {
                        CompactChapterRow(
                            surah = surah,
                            isCurrent = isCurrent,
                            onClick = { onChapterSelected(surah.surah.surahNo) },
                        )
                    } else {
                        ChapterCard(
                            surah,
                            isCurrent = isCurrent,
                            iconWithPrefix = false,
                            onClick = {
                                onChapterSelected(surah.surah.surahNo)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactChapterRow(
    surah: SurahWithLocalizations,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val appLocale = LocalAppLocale.current
    val shape = RoundedCornerShape(10.dp)
    val bgColor = if (isCurrent) {
        colorScheme.primaryContainer.alpha(0.55f)
    } else {
        colorScheme.surface
    }
    val borderColor = if (isCurrent) {
        colorScheme.primary
    } else {
        colorScheme.outlineVariant.alpha(0.35f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor, shape)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(
                    color = if (isCurrent) colorScheme.primary else colorScheme.surfaceContainerHigh,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = appLocale.format("%d", surah.surah.surahNo),
                style = typography.labelSmall,
                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isCurrent) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = surah.getCurrentName(),
                style = typography.labelLarge,
                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isCurrent) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val meaning = surah.getCurrentMeaning()
            if (meaning.isNotEmpty()) {
                Text(
                    text = meaning,
                    style = typography.labelSmall,
                    color = colorScheme.onSurfaceVariant.alpha(0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ChapterVerseList(
    currentChapter: SurahEntity?,
    activeVerseNo: Int?,
    onVerseSelected: (Int, Int) -> Unit,
    compact: Boolean = false,
    bottomContentInset: Dp = 0.dp,
) {
    if (currentChapter == null) return

    val state = rememberLazyListState(
        initialFirstVisibleItemIndex = ((activeVerseNo ?: 1) - 1).fastCoerceAtLeast(0),
        initialFirstVisibleItemScrollOffset = -100,
    )

    val ayahs = (1..currentChapter.ayahCount).toList()
    var searchQuery by remember { mutableStateOf("") }
    var filteredAyahs by remember {
        mutableStateOf(ayahs)
    }

    LaunchedEffect(ayahs, searchQuery) {
        val query = searchQuery.lowercase().trim()

        if (query.isEmpty()) {
            filteredAyahs = ayahs
        } else {
            filteredAyahs = ayahs.filter { ayahNo ->
                ayahNo.toString().contains(query)
            }

            state.readerNavigatorScrollToIndex(0)
        }
    }

    LaunchedEffect(filteredAyahs, activeVerseNo, searchQuery) {
        if (searchQuery.isNotBlank() || activeVerseNo == null) return@LaunchedEffect

        val idx = filteredAyahs.indexOf(activeVerseNo)
        if (idx >= 0) state.readerNavigatorScrollToIndex(idx)
    }

    Column(
        modifier = Modifier
            .width(if (compact) 76.dp else 100.dp)
    ) {
        Box(
            modifier = Modifier.padding(
                start = if (compact) 6.dp else 8.dp,
                end = if (compact) 8.dp else 8.dp,
                top = if (compact) 10.dp else 16.dp,
                bottom = if (compact) 6.dp else 8.dp,
            )
        ) {
            FilterField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                },
                hint = if (compact) "#" else stringResource(Res.string.reader_nav_ayah_hint),
                keyboardType = KeyboardType.Number,
                showLeading = false,
                compact = compact,
            )
        }

        Box(
            Modifier.verticalFadingEdge(state)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
                contentPadding = PaddingValues(
                    start = if (compact) 6.dp else 8.dp,
                    end = 8.dp,
                    top = if (compact) 6.dp else 8.dp,
                    bottom = 64.dp + bottomContentInset
                ),
                state = state
            ) {
                items(filteredAyahs) { verseNo ->
                    val isActive = verseNo == activeVerseNo

                    if (compact) {
                        val chipShape = RoundedCornerShape(8.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(chipShape)
                                .background(
                                    color = if (isActive) colorScheme.primary else colorScheme.surface,
                                    shape = chipShape,
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isActive) colorScheme.primary else colorScheme.outlineVariant.alpha(0.35f),
                                    shape = chipShape,
                                )
                                .clickable {
                                    onVerseSelected(currentChapter.surahNo, verseNo)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = verseNo.toString(),
                                style = typography.labelLarge,
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isActive) colorScheme.onPrimary else colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        Card(
                            onClick = {
                                onVerseSelected(currentChapter.surahNo, verseNo)
                            },
                            modifier = Modifier
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colorScheme.surface
                            ),
                            border = if (isActive) BorderStroke(1.dp, colorScheme.primary) else null,
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        ) {
                            Text(
                                stringResource(Res.string.strLabelVerseNo, verseNo),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                style = typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FilterField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    showLeading: Boolean = true,
    compact: Boolean = false,
) {
    SearchTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = hint,
        minHeight = if (compact) 38.dp else 44.dp,
        horizontalPadding = if (compact && !showLeading) 8.dp else if (compact) 10.dp else 12.dp,
        verticalPadding = if (compact) 8.dp else 10.dp,
        shape = RoundedCornerShape(if (compact) 10.dp else 12.dp),
        leadingIcon = if (showLeading) {
            {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_search),
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 16.dp else 20.dp),
                    tint = colorScheme.onSurface.alpha(0.5f)
                )
            }
        } else null,
        keyboardType = keyboardType,
        modifier = modifier
    )
}

internal suspend fun LazyGridState.readerNavigatorScrollToIndex(index: Int) {
    if (layoutInfo.visibleItemsInfo.any { it.index == index }) return
    scrollToItem(index, -100)
}

internal suspend fun LazyListState.readerNavigatorScrollToIndex(index: Int) {
    if (layoutInfo.visibleItemsInfo.any { it.index == index }) return
    scrollToItem(index, -100)
}
