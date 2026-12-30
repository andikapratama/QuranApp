package com.quranapp.android.components.reader

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.common.MissingResourceBanner
import com.quranapp.android.generated.resources.dr_icon_download
import com.quranapp.android.generated.resources.remedy_download_wbw_audio
import com.quranapp.android.generated.resources.strLabelRetry
import com.quranapp.android.navigation.SettingRoutes
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.common.dialogs.WaitingDialog
import com.quranapp.android.components.reader.dialogs.BookmarkViewerData
import com.quranapp.android.components.reader.dialogs.BookmarkViewerSheet
import com.quranapp.android.components.reader.dialogs.FootnotePresenter
import com.quranapp.android.components.reader.dialogs.FootnotePresenterData
import com.quranapp.android.components.reader.dialogs.QuickReference
import com.quranapp.android.components.reader.dialogs.QuickReferenceData
import com.quranapp.android.components.reader.dialogs.VerseOptionsSheet
import com.quranapp.android.components.reader.dialogs.WbwSheet
import com.quranapp.android.components.reader.dialogs.WbwSheetData
import com.quranapp.android.db.entities.quran.AyahWordEntity
import com.quranapp.android.db.relations.VerseWithDetails
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.last_recitation_set_toast
import com.quranapp.android.generated.resources.msgPreparingPrebuiltAtlas
import com.quranapp.android.generated.resources.strMsgNoInternetLong
import com.quranapp.android.generated.resources.wbwAudioCouldNotPlay
import com.quranapp.android.generated.resources.wbwAudioTimingsCouldNotLoad
import com.quranapp.android.models.ChapterVersePair
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.platform.Platform
import com.quranapp.android.platform.mediaplayer.WbwAudioPlayResult
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.utils.app.Logger
import com.quranapp.android.utils.mediaplayer.RecitationController
import com.quranapp.android.utils.miscellenous.isRtlLanguageCode
import com.quranapp.android.utils.quran.QuranMeta
import com.quranapp.android.utils.reader.LocalVerseActions
import com.quranapp.android.utils.reader.VerseActions
import com.quranapp.android.utils.reader.atlas.LocalQuranAtlasBundle
import com.quranapp.android.utils.reader.atlas.QuranAtlasLoader
import com.quranapp.android.utils.reader.factory.ReaderFactory
import com.quranapp.android.utils.wbw.WbwManager
import com.quranapp.android.viewmodel.ReaderProviderViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

val LocalReaderViewModel = staticCompositionLocalOf<ReaderProviderViewModel> {
    error("ReaderProviderViewModel not provided")
}

data class TransientVerseHighlight(
    val verse: ChapterVersePair?,
    val alpha: State<Float>,
)

private val defaultTransientVerseHighlight = TransientVerseHighlight(
    verse = null,
    alpha = mutableFloatStateOf(1f),
)
val LocalTransientVerseHighlight = staticCompositionLocalOf {
    defaultTransientVerseHighlight
}

data class LocalRecitationStateData(
    val controller: RecitationController,
    val isAnyPlayingState: State<Boolean>,
    val playingVerseState: State<ChapterVersePair>,
    val playingWordIndexState: State<Int>,
)

val LocalRecitation = staticCompositionLocalOf<LocalRecitationStateData> {
    error("LocalRecitationState not provided")
}

data class LocalWbwStateData(
    val isWbwRtl: Boolean,
    val activeTooltipWord: AyahWordEntity?,
    val onDismissTooltip: () -> Unit,
    val onForcePlay: (AyahWordEntity) -> Unit,
    val onWordClick: (AyahWordEntity) -> Unit,
    val isWbwAudioLoading: (Int, Int, Int) -> Boolean,
    val toggleWbwSheet: (WbwSheetData?) -> Unit,
    val isWbwSheetOpen: Boolean,
)

val LocalWbwState = staticCompositionLocalOf<LocalWbwStateData> {
    error("LocalWbwState not provided")
}

val LocalOnVersePlay = staticCompositionLocalOf<(() -> Unit)?> { null }

@Composable
fun ReaderProvider(
    onVersePlay: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val viewModel = appViewModel<ReaderProviderViewModel>()

    val coroutineScope = rememberCoroutineScope()
    val bundle by viewModel.atlasBundle.collectAsStateWithLifecycle()
    val isAtlasImporting by QuranAtlasLoader.isImporting.collectAsStateWithLifecycle()

    val controller = viewModel.controller

    val playingVerseState = controller.currentVerseState.collectAsStateWithLifecycle()

    val playingWordIndexState = controller.wordIndexState.collectAsStateWithLifecycle()
    val isPlayingState = controller.isPlayingState.collectAsStateWithLifecycle()

    val localRecitationState = remember(controller) {
        LocalRecitationStateData(
            controller = controller,
            isAnyPlayingState = isPlayingState,
            playingVerseState = playingVerseState,
            playingWordIndexState = playingWordIndexState,
        )
    }

    var bookmarkViewerData by remember { mutableStateOf<BookmarkViewerData?>(null) }
    var footnotePresenterData by remember { mutableStateOf<FootnotePresenterData?>(null) }
    var verseOptionsVerse by remember { mutableStateOf<VerseWithDetails?>(null) }
    var quickReferenceData by remember { mutableStateOf<QuickReferenceData?>(null) }
    var wbwSheetData by remember { mutableStateOf<WbwSheetData?>(null) }

    var wbwWordLoadingKey by remember { mutableStateOf<String?>(null) }

    var activeTooltipWord by remember { mutableStateOf<AyahWordEntity?>(null) }

    val wbwId = ReaderPreferences.observeWbwId()
    val isWbwRtl by produceState<Boolean>(false, wbwId) {
        val wbwInfo = WbwManager.getAvailable(false)?.wbw?.firstOrNull {
            it.id == wbwId
        }

        value = wbwInfo?.langCode?.isRtlLanguageCode() ?: false
    }

    var wbwAudioError by remember { mutableStateOf<Pair<String, AyahWordEntity>?>(null) }

    fun playWord(word: AyahWordEntity) {
        val [chapterNo, verseNo] = QuranMeta.getVerseNoFromAyahId(word.ayahId)
        wbwAudioError = null

        coroutineScope.launch {
            val key = "$chapterNo:$verseNo:${word.wordIndex}"
            wbwWordLoadingKey = key

            try {
                when (Platform.audio.playWbwWord(
                    chapterNo,
                    verseNo,
                    word.wordIndex,
                )) {
                    WbwAudioPlayResult.Success -> Unit
                    WbwAudioPlayResult.NoInternet -> {
                        wbwAudioError = getString(Res.string.strMsgNoInternetLong) to word
                    }

                    WbwAudioPlayResult.TimingsNotLoaded -> {
                        wbwAudioError = getString(Res.string.wbwAudioTimingsCouldNotLoad) to word
                    }

                    WbwAudioPlayResult.Unknown,
                    WbwAudioPlayResult.InvalidTiming,
                    WbwAudioPlayResult.NoChapterAudio -> {
                        wbwAudioError = getString(Res.string.wbwAudioCouldNotPlay) to word
                    }
                }
            } finally {
                if (wbwWordLoadingKey == key) {
                    wbwWordLoadingKey = null
                }
            }
        }
    }

    val localWbwState = remember(isWbwRtl, wbwWordLoadingKey, activeTooltipWord, wbwSheetData) {
        LocalWbwStateData(
            isWbwRtl = isWbwRtl,
            isWbwAudioLoading = { chapterNo, verseNo, wordIndex ->
                wbwWordLoadingKey == "$chapterNo:$verseNo:$wordIndex"
            },
            activeTooltipWord = activeTooltipWord,
            onDismissTooltip = { activeTooltipWord = null },
            onForcePlay = ::playWord,
            onWordClick = { word ->
                coroutineScope.launch {
                    val shouldPlay = ReaderPreferences.getWbwRecitationEnabled()

                    if (shouldPlay) {
                        playWord(word)
                    }

                    val tooltipEnabled =
                        ReaderPreferences.getWbwTooltipShowTranslation() || ReaderPreferences.getWbwTooltipShowTransliteration()

                    activeTooltipWord = if (tooltipEnabled) {
                        word
                    } else {
                        null
                    }
                }
            },
            toggleWbwSheet = { data ->
                wbwSheetData = data
            },
            isWbwSheetOpen = wbwSheetData != null,
        )
    }

    CompositionLocalProvider(
        LocalReaderViewModel provides viewModel,
        LocalQuranAtlasBundle provides bundle,
        LocalVerseActions provides remember {
            VerseActions(
                onReferenceClick = { slugs, chapterNo, verses ->
                    quickReferenceData = QuickReferenceData(slugs, chapterNo, verses)
                },
                onVerseOption = { verse -> verseOptionsVerse = verse },
                onFootnoteClick = { verse, footnote ->
                    Logger.d("FOOTNOTE", verse, footnote)
                    footnotePresenterData = FootnotePresenterData(
                        verse, footnote
                    )
                },
                onBookmarkRequest = { chapterNo, verseRange ->
                    coroutineScope.launch {
                        val alreadySaved = viewModel.userRepository.isBookmarked(chapterNo, verseRange)
                        if (!alreadySaved) {
                            viewModel.userRepository.addToBookmark(
                                chapterNo = chapterNo,
                                verseRange = verseRange,
                                note = null,
                            )
                        }
                        // Always open the compact sheet with suggested verse topics & quick emoji tags ready.
                        bookmarkViewerData = BookmarkViewerData(
                            chapterNo = chapterNo,
                            fromVerse = verseRange.first,
                            toVerse = verseRange.last,
                            showOpenInReaderButton = false,
                        )
                    }
                },
                onSetLastRecitation = { chapterNo, verseNo ->
                    coroutineScope.launch {
                        val mode = ReaderPreferences.getReaderMode()
                        viewModel.userRepository.setMainRecitationAtVerse(
                            chapterNo = chapterNo,
                            verseNo = verseNo,
                            readerMode = mode,
                        )
                        Platform.system.shortcutManager.pushLastVersesShortcut(
                            readType = com.quranapp.android.utils.reader.ReadType.Chapter.value,
                            readerMode = mode.value,
                            chapterNo = chapterNo,
                            fromVerseNo = verseNo,
                            divisionNo = 0,
                        )
                        val chapterName = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            viewModel.repository.getChapterName(chapterNo)
                        }
                        Platform.messages.show(
                            getString(Res.string.last_recitation_set_toast, chapterName, chapterNo, verseNo),
                        )
                    }
                },)
        },
        LocalRecitation provides localRecitationState,
        LocalOnVersePlay provides onVersePlay,
        LocalWbwState provides localWbwState,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()

            wbwAudioError?.let { (message, failedWord) ->
                MissingResourceBanner(
                    message = message,
                    primaryActionLabel = stringResource(Res.string.remedy_download_wbw_audio),
                    primaryActionIcon = Res.drawable.dr_icon_download,
                    onPrimaryAction = {
                        wbwAudioError = null
                        Platform.navigator.navigate(
                            SettingRoutes.screen(SettingRoutes.WWB)
                        )
                    },
                    secondaryActionLabel = stringResource(Res.string.strLabelRetry),
                    onSecondaryAction = { playWord(failedWord) },
                    onDismiss = { wbwAudioError = null },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 560.dp)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                )
            }
        }

        WaitingDialog(
            isOpen = isAtlasImporting,
            text = stringResource(Res.string.msgPreparingPrebuiltAtlas)
        )

        VerseOptionsSheet(
            vwd = verseOptionsVerse,
            onFootnotes = { v ->
                verseOptionsVerse = null
                footnotePresenterData = FootnotePresenterData(v, null)
            },
            onClose = { verseOptionsVerse = null },
        )

        FootnotePresenter(footnotePresenterData) {
            footnotePresenterData = null
        }

        BookmarkViewerSheet(bookmarkViewerData) {
            bookmarkViewerData = null
        }

        WbwSheet(
            data = wbwSheetData,
            onDismiss = { wbwSheetData = null },
        )
    }

    // Should stay outside the composition provider
    QuickReference(
        data = quickReferenceData,
        onOpenInReader = { chapterNo, range ->
            quickReferenceData = null
            Platform.navigator.navigate(
                AppRoute.Reader(
                    ReaderFactory.verseRange(
                        chapterNo,
                        range.first,
                        range.last
                    )
                )
            )
        },
        onClose = {
            quickReferenceData = null
        },
    )
}
