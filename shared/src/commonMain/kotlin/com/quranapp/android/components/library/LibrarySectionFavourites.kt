package com.quranapp.android.components.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.common.dialogs.AlertDialog
import com.quranapp.android.components.common.dialogs.AlertDialogAction
import com.quranapp.android.components.common.dialogs.AlertDialogActionStyle
import com.quranapp.android.components.reader.navigator.ChapterCard
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.favourites
import com.quranapp.android.generated.resources.icon_star_filled
import com.quranapp.android.generated.resources.msgNoFavouriteChapters
import com.quranapp.android.generated.resources.strLabelCancel
import com.quranapp.android.generated.resources.strLabelRemove
import com.quranapp.android.generated.resources.titleRemoveFromFavourites
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.platform.Platform
import com.quranapp.android.utils.reader.factory.ReaderFactory
import com.quranapp.android.viewmodel.ReaderIndexViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun LibrarySectionFavourites() {
    val viewModel = appViewModel<ReaderIndexViewModel>()
    val surahs by viewModel.surahs.collectAsState()
    val favChapters by viewModel.favouriteChapters.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val favSurahs = remember(surahs, favChapters) {
        favChapters.mapNotNull { chapterNo ->
            surahs.find { it.surah.surahNo == chapterNo }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle(
            iconRes = Res.drawable.icon_star_filled,
            title = stringResource(Res.string.favourites),
            headerRightContent = null,
        )

        if (favSurahs.isEmpty()) {
            SectionEmptyMessage(
                message = stringResource(Res.string.msgNoFavouriteChapters),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                favSurahs.forEach { surah ->
                    var confirmRemove by remember(surah.surah.surahNo) { mutableStateOf(false) }

                    ChapterCard(
                        surah = surah,
                        isFavourite = true,
                        onClick = {
                            Platform.navigator.navigate(
                                AppRoute.Reader(
                                    ReaderFactory.chapter(surah.surah.surahNo)
                                )
                            )
                        },
                        onToggleFavourite = { confirmRemove = true },
                    )

                    if (confirmRemove) {
                        AlertDialog(
                            isOpen = true,
                            onClose = { confirmRemove = false },
                            title = stringResource(Res.string.titleRemoveFromFavourites),
                            actions = listOf(
                                AlertDialogAction(
                                    text = stringResource(Res.string.strLabelCancel),
                                ),
                                AlertDialogAction(
                                    text = stringResource(Res.string.strLabelRemove),
                                    style = AlertDialogActionStyle.Danger,
                                    onClick = {
                                        scope.launch {
                                            viewModel.removeFromFavourites(
                                                surah.surah.surahNo,
                                                favChapters,
                                            )
                                        }
                                    },
                                ),
                            ),
                        ) {
                            Text(
                                text = surah.getCurrentName(),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}
