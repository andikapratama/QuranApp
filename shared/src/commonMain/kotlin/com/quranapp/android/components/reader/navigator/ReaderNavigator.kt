package com.quranapp.android.components.reader.navigator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.reader.ReaderLayoutItem
import com.quranapp.android.models.ChapterVersePair
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.utils.reader.ReaderIntentData
import com.quranapp.android.utils.reader.ReaderLaunchParams
import com.quranapp.android.viewmodel.ReaderViewModel
import com.quranapp.android.viewmodel.ReaderViewType
import kotlinx.coroutines.launch

@Composable
fun ReaderNavigator(
    readerVm: ReaderViewModel,
    isInModal: Boolean,
    compact: Boolean = false,
    bottomContentInset: Dp = 0.dp,
    onClose: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val readerMode by readerVm.readerMode.collectAsState()

    fun navigateChapter(chapterNo: Int) {
        scope.launch {
            when (readerMode) {
                ReaderMode.Reading -> {
                    val page = readerVm.resolvePageNo(chapterNo, 1)
                    if (page != null) readerVm.requestPageNavigation(page)
                }

                else -> {
                    readerVm.initReader(ReaderLaunchParams(ReaderIntentData.FullChapter(chapterNo)))
                }
            }

            onClose()
        }
    }

    fun navigateVerse(chapterNo: Int, verseNo: Int) {
        scope.launch {
            when (readerMode) {
                ReaderMode.Reading -> {
                    readerVm.requestVerseNavigation(chapterNo, verseNo)
                }

                ReaderMode.Guided -> {
                    val vt = readerVm.uiState.value.viewType
                    val isInCurrentChapter = vt is ReaderViewType.Chapter && vt.chapterNo == chapterNo
                    if (isInCurrentChapter) {
                        readerVm.requestVerseNavigation(chapterNo, verseNo)
                    } else {
                        readerVm.initReader(
                            ReaderLaunchParams(
                                ReaderIntentData.FullChapter(
                                    chapterNo,
                                    ChapterVersePair(chapterNo, verseNo)
                                )
                            )
                        )
                    }
                }

                else -> {
                    val isInCurrentView = readerVm.verseByVersePrepared.value.items.any { item ->
                        item is ReaderLayoutItem.VerseUI &&
                                item.verse.chapterNo == chapterNo &&
                                item.verse.verseNo == verseNo
                    }

                    if (isInCurrentView) {
                        readerVm.requestVerseNavigation(chapterNo, verseNo)
                    } else {
                        readerVm.initReader(
                            ReaderLaunchParams(
                                ReaderIntentData.FullChapter(
                                    chapterNo,
                                    ChapterVersePair(chapterNo, verseNo)
                                )
                            )
                        )
                    }
                }
            }

            onClose()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(if (isInModal) 0.9f else 1f)
            .then(if (!isInModal) Modifier.background(colorScheme.surfaceContainer) else Modifier)
    ) {
        ChapterNavigatorList(
            readerVm = readerVm,
            onChapterSelected = ::navigateChapter,
            onVerseSelected = ::navigateVerse,
            compact = compact,
            bottomContentInset = bottomContentInset,
        )
    }
}

