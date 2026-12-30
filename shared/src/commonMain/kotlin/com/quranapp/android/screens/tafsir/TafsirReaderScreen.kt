package com.quranapp.android.screens.tafsir

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.api.models.tafsir.TafsirModel
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.reader.dialogs.QuickReference
import com.quranapp.android.components.reader.dialogs.QuickReferenceData
import com.quranapp.android.components.reader.navigator.ChapterVerseNavigator
import com.quranapp.android.components.tafsir.dialogs.TafsirTextSizeSheet
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_chevron_down
import com.quranapp.android.generated.resources.dr_icon_chevron_left
import com.quranapp.android.generated.resources.dr_icon_info
import com.quranapp.android.generated.resources.dr_icon_no_internet
import com.quranapp.android.generated.resources.dr_icon_share
import com.quranapp.android.generated.resources.dr_icon_translations
import com.quranapp.android.generated.resources.icon_font_size
import com.quranapp.android.generated.resources.readingTafsirMultiVerses
import com.quranapp.android.generated.resources.strLabelRetry
import com.quranapp.android.generated.resources.strLabelShare
import com.quranapp.android.generated.resources.strLabelTop
import com.quranapp.android.generated.resources.strLabelVerseNo
import com.quranapp.android.generated.resources.strMsgNoInternet
import com.quranapp.android.generated.resources.strMsgNoInternetLong
import com.quranapp.android.generated.resources.strTitleSelectTafsir
import com.quranapp.android.generated.resources.tafsir_section_arabic
import com.quranapp.android.generated.resources.tafsir_section_translation
import com.quranapp.android.generated.resources.tafsir_section_transliteration
import com.quranapp.android.generated.resources.titleReaderTextSizeTafsir
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.appFontFamily
import com.quranapp.android.theme.fontArabic
import com.quranapp.android.theme.fontUrdu
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.miscellenous.htmlToPlainText
import com.quranapp.android.utils.miscellenous.isRtlLanguageCode
import com.quranapp.android.utils.quran.parser.ParserUtils.compressVerseRefsByChapter
import com.quranapp.android.utils.reader.FontResolver
import com.quranapp.android.utils.reader.QuranScripts
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import com.quranapp.android.utils.reader.buildTranslationAnnotatedString
import com.quranapp.android.utils.reader.factory.ReaderFactory
import com.quranapp.android.utils.reader.getQuranScriptVerseTextSizeMediumSp
import com.quranapp.android.utils.reader.isKFQPCScript
import com.quranapp.android.utils.reader.isQuranAtlasScript
import com.quranapp.android.utils.tafsir.TafsirUtils
import com.quranapp.android.viewmodel.TafsirContentState
import com.quranapp.android.viewmodel.TafsirReaderEvent
import com.quranapp.android.viewmodel.TafsirReaderUiState
import com.quranapp.android.viewmodel.TafsirReaderViewModel
import com.quranapp.android.viewmodel.TafsirVerseData
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TafsirReaderScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel = appViewModel<TafsirReaderViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showChapterVerseNavigator by rememberSaveable { mutableStateOf(false) }
    var showFontSizeSheet by rememberSaveable { mutableStateOf(false) }

    val onEvent = viewModel::onEvent
    var quickRefData by remember { mutableStateOf<QuickReferenceData?>(null) }
    val translationSlugs = ReaderPreferences.observeTranslations()
    val scope = rememberCoroutineScope()

    val isDark = ThemeUtils.observeDarkTheme()
    val scriptCode = ReaderPreferences.observeQuranScript()
    val arabicEnabled = ReaderPreferences.observeArabicTextEnabled()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val translationSizeMult = ReaderPreferences.observeTranlationTextSizeMultiplier()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val colorVisionMode = GuidedReadingPreferences.observeColorVisionMode()
    val collapsedSections = ReaderPreferences.observeTafsirCollapsedSections()
    val arabicFeatureSettings = remember(ligatureConfig, scriptCode) {
        arabicFontFeatureSettings(ligatureConfig, scriptCode)
    }
    val qalqalahColor = remember(colorVisionMode, isDark) {
        Color(colorVisionMode.palette(isDark).qalqalahArgb)
    }

    var showScrollToTop by remember { mutableStateOf(false) }
    var scrollToTopAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val pageCount = uiState.totalVerses.coerceAtLeast(1)
    val initialPage = (uiState.verseNo - 1).coerceIn(0, pageCount - 1)
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pageCount },
    )

    // Sync programmatic chapter/verse jumps (e.g., from ChapterVerseNavigator or initial load)
    LaunchedEffect(uiState.chapterNo, uiState.verseNo, pageCount) {
        if (uiState.verseNo in 1..pageCount) {
            val targetPage = uiState.verseNo - 1
            if (pagerState.currentPage != targetPage && !pagerState.isScrollInProgress) {
                pagerState.scrollToPage(targetPage)
            }
        }
    }

    // Sync user horizontal swipe -> ViewModel active verse
    LaunchedEffect(pagerState, uiState.chapterNo, pageCount) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                val targetVerse = settled + 1
                if (uiState.chapterNo >= 1 && targetVerse in 1..pageCount) {
                    onEvent(TafsirReaderEvent.SelectVerse(targetVerse))
                }
            }
    }

    val activeTafsirRange = remember(uiState.chapterNo, uiState.verseNo, uiState.activeContentState) {
        when (val c = uiState.activeContentState) {
            is TafsirContentState.Success ->
                TafsirUtils.tafsirVerseRangeInChapter(c.tafsir, uiState.chapterNo)

            else -> null
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            Column {
                TafsirTopBar(
                    uiState = uiState,
                    isDark = isDark,
                    onOpenChapterVerseNavigator = { showChapterVerseNavigator = true },
                    onShare = when (val s = uiState.activeContentState) {
                        is TafsirContentState.Success -> {
                            { scope.launch { shareTafsir(uiState, s.tafsir) } }
                        }

                        else -> null
                    },
                )
                if (uiState.totalVerses > 1) {
                    TafsirAyahTabRow(
                        totalVerses = uiState.totalVerses,
                        activeVerseNo = (pagerState.currentPage + 1).coerceIn(1, uiState.totalVerses),
                        groupedRange = activeTafsirRange,
                        isDark = isDark,
                        onSelectVerse = { targetVerse ->
                            scope.launch {
                                pagerState.animateScrollToPage(targetVerse - 1)
                            }
                        },
                    )
                }
            }
        },
        floatingActionButton = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AnimatedVisibility(
                    visible = showScrollToTop,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                ) {
                    FloatingActionButton(
                        onClick = { scrollToTopAction?.invoke() },
                        containerColor = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer,
                        elevation = FloatingActionButtonDefaults.elevation(2.dp),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.dr_icon_chevron_left),
                            contentDescription = stringResource(Res.string.strLabelTop),
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(90f),
                        )
                    }
                }

                FloatingActionButton(
                    onClick = { showFontSizeSheet = true },
                    containerColor = colorScheme.primaryContainer,
                    contentColor = colorScheme.onPrimaryContainer,
                    elevation = FloatingActionButtonDefaults.elevation(2.dp),
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.icon_font_size),
                        contentDescription = stringResource(Res.string.titleReaderTextSizeTafsir),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues.withoutBottom()),
        ) {
            if (uiState.chapterNo < 1 || uiState.totalVerses < 1) {
                when (val s = uiState.activeContentState) {
                    is TafsirContentState.Error -> ErrorContent(
                        message = s.message,
                        canRetry = s.canRetry,
                        onRetry = { onEvent(TafsirReaderEvent.Retry(uiState.verseNo.coerceAtLeast(1))) },
                    )

                    is TafsirContentState.NoInternet -> NoInternetContent(
                        onRetry = { onEvent(TafsirReaderEvent.Retry(uiState.verseNo.coerceAtLeast(1))) },
                    )

                    else -> LoadingContent()
                }
            } else {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    key = { page -> "${uiState.chapterNo}:${page + 1}" },
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    val verseNo = page + 1
                    val isCurrentPage = pagerState.currentPage == page
                    val pageContentState = uiState.pagesByVerse[verseNo] ?: TafsirContentState.Loading
                    val verseData = uiState.verseDataByVerse[verseNo]

                    LaunchedEffect(uiState.tafsirKey, uiState.chapterNo, verseNo) {
                        viewModel.ensurePageLoaded(verseNo)
                    }

                    TafsirVersePage(
                        chapterName = uiState.chapterMeta?.getCurrentName().orEmpty(),
                        chapterNo = uiState.chapterNo,
                        verseNo = verseNo,
                        tafsirKey = uiState.tafsirKey,
                        tafsirLangCode = uiState.tafsirInfo?.langCode ?: "en",
                        textSizeMultiplier = uiState.textSizeMultiplier,
                        verseData = verseData,
                        contentState = pageContentState,
                        scriptCode = scriptCode,
                        arabicEnabled = arabicEnabled,
                        arabicSizeMult = arabicSizeMult,
                        translationSizeMult = translationSizeMult,
                        arabicFeatureSettings = arabicFeatureSettings,
                        qalqalahColor = qalqalahColor,
                        isDark = isDark,
                        collapsedSections = collapsedSections,
                        onToggleSectionCollapsed = { key ->
                            scope.launch { ReaderPreferences.toggleTafsirSectionCollapsed(key) }
                        },
                        isActivePage = isCurrentPage,
                        onShowScrollToTopChanged = { shouldShow ->
                            if (isCurrentPage) showScrollToTop = shouldShow
                        },
                        onRegisterScrollToTop = { action ->
                            if (isCurrentPage) scrollToTopAction = action
                        },
                        onRetry = { onEvent(TafsirReaderEvent.Retry(verseNo)) },
                        onOpenReference = { refChapter, refVerses ->
                            quickRefData = QuickReferenceData(
                                slugs = translationSlugs,
                                chapterNo = refChapter,
                                verses = refVerses,
                            )
                        },
                    )
                }
            }
        }
    }

    val initialVerseNos = remember(uiState.chapterNo, uiState.verseNo, activeTafsirRange) {
        activeTafsirRange?.let { (it.first..it.last).toSet() } ?: setOf(uiState.verseNo)
    }

    ChapterVerseNavigator(
        isOpen = showChapterVerseNavigator,
        onDismiss = { showChapterVerseNavigator = false },
        selectedChapterNo = uiState.chapterNo.takeIf { it >= 1 },
        selectedVerseNos = initialVerseNos,
        onVerseSelected = { chapterNo, verseNo ->
            viewModel.onEvent(
                TafsirReaderEvent.Init(
                    uiState.tafsirKey.ifBlank { null },
                    chapterNo,
                    verseNo,
                )
            )
        },
    )

    TafsirTextSizeSheet(
        isOpen = showFontSizeSheet,
        onDismiss = { showFontSizeSheet = false },
        textSizeMultiplier = uiState.textSizeMultiplier,
        onUpdateTextSize = { multiplier ->
            viewModel.onEvent(TafsirReaderEvent.UpdateTextSize(multiplier))
        },
    )

    QuickReference(
        data = quickRefData,
        onOpenInReader = { chapterNo, range ->
            quickRefData = null
            Platform.navigator.navigate(
                AppRoute.Reader(
                    ReaderFactory.verseRange(chapterNo, range.first, range.last)
                )
            )
        },
        onClose = { quickRefData = null },
    )
}

@Composable
private fun TafsirAyahTabRow(
    totalVerses: Int,
    activeVerseNo: Int,
    groupedRange: IntRange?,
    isDark: Boolean,
    onSelectVerse: (Int) -> Unit,
) {
    val listState = rememberLazyListState()
    val verses = remember(totalVerses) { (1..totalVerses).toList() }

    LaunchedEffect(activeVerseNo, totalVerses) {
        val targetIndex = (activeVerseNo - 1).coerceIn(0, (totalVerses - 1).coerceAtLeast(0))
        listState.animateScrollToItem(
            index = (targetIndex - 1).coerceAtLeast(0),
        )
    }

    Surface(
        color = if (isDark) colorScheme.surface else Color.White,
        tonalElevation = 0.dp,
    ) {
        Column {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(verses, key = { it }) { verseNo ->
                    val isSelected = verseNo == activeVerseNo
                    val isInActiveGroup = !isSelected && groupedRange != null &&
                            groupedRange.first != groupedRange.last &&
                            verseNo in groupedRange

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            isSelected -> colorScheme.primary
                            isInActiveGroup -> colorScheme.primaryContainer.alpha(0.55f)
                            else -> colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                isSelected -> colorScheme.primary
                                isInActiveGroup -> colorScheme.primary.alpha(0.45f)
                                else -> colorScheme.outlineVariant.alpha(0.6f)
                            },
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectVerse(verseNo) },
                    ) {
                        Text(
                            text = stringResource(Res.string.strLabelVerseNo, verseNo),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = when {
                                isSelected -> colorScheme.onPrimary
                                isInActiveGroup -> colorScheme.onPrimaryContainer
                                else -> colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }
            HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
        }
    }
}

@Composable
private fun TafsirVersePage(
    chapterName: String,
    chapterNo: Int,
    verseNo: Int,
    tafsirKey: String,
    tafsirLangCode: String,
    textSizeMultiplier: Float,
    verseData: TafsirVerseData?,
    contentState: TafsirContentState,
    scriptCode: String,
    arabicEnabled: Boolean,
    arabicSizeMult: Float,
    translationSizeMult: Float,
    arabicFeatureSettings: String?,
    qalqalahColor: Color,
    isDark: Boolean,
    collapsedSections: Set<String>,
    onToggleSectionCollapsed: (String) -> Unit,
    isActivePage: Boolean,
    onShowScrollToTopChanged: (Boolean) -> Unit,
    onRegisterScrollToTop: (() -> Unit) -> Unit,
    onRetry: () -> Unit,
    onOpenReference: (chapterNo: Int, verses: String) -> Unit,
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(scrollState, isActivePage) {
        if (isActivePage) {
            onRegisterScrollToTop {
                scope.launch { scrollState.animateScrollTo(0) }
            }
            snapshotFlow { scrollState.value > 400 }
                .distinctUntilChanged()
                .collect { shouldShow -> onShowScrollToTopChanged(shouldShow) }
        }
    }

    val versePageNo = verseData?.pageNo ?: 1
    val arabicFontFamily = remember(scriptCode, versePageNo, isDark) {
        if (scriptCode.isQuranAtlasScript()) {
            FontResolver.fontFamily(QuranScripts.LPMQ_MSI, 1, isDark)
        } else {
            FontResolver.fontFamily(scriptCode, versePageNo, isDark)
        }
    }
    // Inline Arabic quotes inside tafsir commentary should never use a page-specific KFQPC glyph font
    val inlineArabicFontFamily = remember(scriptCode, isDark) {
        if (scriptCode.isKFQPCScript() || scriptCode.isQuranAtlasScript()) {
            FontResolver.fontFamily(QuranScripts.LPMQ_MSI, 1, isDark)
        } else {
            FontResolver.fontFamily(scriptCode, 1, isDark)
        }
    }

    val arabicBaseSp = remember(scriptCode) {
        scriptCode.getQuranScriptVerseTextSizeMediumSp()
    }
    val arabicFontSizeSp = (arabicBaseSp * arabicSizeMult).coerceIn(16f, 56f)

    SelectionContainer(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
            if (verseData != null) {
                TafsirVerseCard(
                    chapterName = chapterName,
                    verseData = verseData,
                    arabicEnabled = arabicEnabled,
                    arabicFontFamily = arabicFontFamily,
                    arabicFontSizeSp = arabicFontSizeSp,
                    arabicFeatureSettings = arabicFeatureSettings,
                    translationSizeMult = translationSizeMult,
                    qalqalahColor = qalqalahColor,
                    isDark = isDark,
                    collapsedSections = collapsedSections,
                    onToggleSectionCollapsed = onToggleSectionCollapsed,
                    onOpenReference = onOpenReference,
                )
            }

            when (contentState) {
                is TafsirContentState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = colorScheme.primary,
                            modifier = Modifier.size(34.dp),
                            strokeWidth = 3.dp,
                        )
                    }
                }

                is TafsirContentState.Success -> {
                    TafsirBodyContent(
                        tafsir = contentState.tafsir,
                        tafsirKey = tafsirKey,
                        langCode = tafsirLangCode,
                        textSizeMultiplier = textSizeMultiplier,
                        inlineArabicFontFamily = inlineArabicFontFamily,
                        arabicSizeMult = arabicSizeMult,
                        arabicFeatureSettings = arabicFeatureSettings,
                        onOpenReference = onOpenReference,
                    )
                }

                is TafsirContentState.Error -> {
                    ErrorContent(
                        message = contentState.message,
                        canRetry = contentState.canRetry,
                        onRetry = onRetry,
                    )
                }

                is TafsirContentState.NoInternet -> {
                    NoInternetContent(onRetry = onRetry)
                }
            }

            Spacer(modifier = Modifier.height(96.dp))
            }
        }
    }
}

private const val TAFSIR_SECTION_ARABIC_KEY = "arabic"

private val tafsirLeadingWaqafPattern = Regex("""[ \t]+([\u06D6-\u06DB])""")
private val tafsirMultiSpacePattern = Regex("""[ \t]{2,}""")

/**
 * Binds waqaf combining marks (U+06D6..U+06DB) to the preceding word with a non-breaking space
 * so RTL paragraph wrapping never starts a new line with a floating waqaf sign protruding outside
 * the right margin (e.g., 5:2 `وَالْعُدْوَانِ ۖوَاتَّقُوا`).
 */
internal fun normalizeArabicWaqafSpacing(text: String): String {
    if (text.isBlank()) return text
    return tafsirMultiSpacePattern.replace(
        tafsirLeadingWaqafPattern.replace(text, "\u00A0$1 "),
        " ",
    ).trim()
}

@Composable
private fun TafsirCollapsibleSectionHeader(
    title: String,
    isExpanded: Boolean,
    isUrdu: Boolean = false,
    onToggle: () -> Unit,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 0f else -90f,
        label = "tafsir_section_chevron",
    )
    DisableSelection {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                fontFamily = if (isUrdu) fontUrdu else appFontFamily,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(Res.drawable.dr_icon_chevron_down),
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant.alpha(0.8f),
                modifier = Modifier
                    .size(16.dp)
                    .rotate(chevronRotation),
            )
        }
    }
}

@Composable
private fun TafsirVerseCard(
    chapterName: String,
    verseData: TafsirVerseData,
    arabicEnabled: Boolean,
    arabicFontFamily: FontFamily,
    arabicFontSizeSp: Float,
    arabicFeatureSettings: String?,
    translationSizeMult: Float,
    qalqalahColor: Color,
    isDark: Boolean,
    collapsedSections: Set<String>,
    onToggleSectionCollapsed: (String) -> Unit,
    onOpenReference: (chapterNo: Int, verses: String) -> Unit,
) {
    val appLocale = LocalAppLocale.current
    val cardBg = if (isDark) colorScheme.surfaceContainerLow else Color.White
    val borderColor = colorScheme.outlineVariant.alpha(if (isDark) 0.45f else 0.55f)
    val dividerColor = colorScheme.outlineVariant.alpha(if (isDark) 0.35f else 0.42f)
    val cardShape = RoundedCornerShape(14.dp)
    val refLabel = appLocale.format(
        $$"%1$s %2$d:%3$d",
        chapterName,
        verseData.chapterNo,
        verseData.verseNo,
    )

    val hasArabic = arabicEnabled && verseData.arabicText.isNotBlank()
    val displayArabic = remember(verseData.arabicText) {
        normalizeArabicWaqafSpacing(verseData.arabicText)
    }
    val arabicExpanded = TAFSIR_SECTION_ARABIC_KEY !in collapsedSections
    val arabicHeaderTitle = stringResource(Res.string.tafsir_section_arabic)
    val fallbackTranslitTitle = stringResource(Res.string.tafsir_section_transliteration)
    val fallbackTranslationTitle = stringResource(Res.string.tafsir_section_translation)

    // Use background + border instead of Surface so rounded shape never clips wide LPMQ glyphs
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardBg, cardShape)
            .border(1.dp, borderColor, cardShape),
    ) {
        DisableSelection {
            Text(
                text = refLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
            )
        }

        if (hasArabic) {
            HorizontalDivider(color = dividerColor)
            TafsirCollapsibleSectionHeader(
                title = arabicHeaderTitle,
                isExpanded = arabicExpanded,
                onToggle = { onToggleSectionCollapsed(TAFSIR_SECTION_ARABIC_KEY) },
            )
            AnimatedVisibility(
                visible = arabicExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = displayArabic,
                        style = TextStyle(
                            fontFamily = arabicFontFamily,
                            fontSize = arabicFontSizeSp.sp,
                            lineHeight = (arabicFontSizeSp * 2.1f).sp,
                            color = colorScheme.onSurface,
                            textAlign = TextAlign.Start,
                            textDirection = TextDirection.Rtl,
                            fontFeatureSettings = arabicFeatureSettings,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.None,
                            ),
                        ),
                        overflow = TextOverflow.Visible,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 14.dp),
                    )
                }
            }
        }

        if (verseData.translations.isNotEmpty()) {
            val colors = colorScheme
            val translBaseSp = (15f * translationSizeMult).coerceIn(12f, 30f)

            verseData.translations.forEach { item ->
                val sectionKey = item.translation.bookSlug
                val isExpanded = sectionKey !in collapsedSections
                val sectionTitle = item.displayName
                    .trimStart { it == '—' || it == '–' || it == '-' || it.isWhitespace() }
                    .ifBlank {
                        if (item.isTransliteration) fallbackTranslitTitle else fallbackTranslationTitle
                    }
                val annotated = remember(item.translation.text, item.translation.bookSlug, qalqalahColor, colors) {
                    buildTranslationAnnotatedString(
                        translation = item.translation,
                        colorScheme = colors,
                        actions = com.quranapp.android.utils.reader.VerseActions(
                            onReferenceClick = { _, ch, vs -> onOpenReference(ch, vs) },
                        ),
                        qalqalahColor = if (item.isTransliteration) qalqalahColor else null,
                    )
                }

                HorizontalDivider(color = dividerColor)
                TafsirCollapsibleSectionHeader(
                    title = sectionTitle,
                    isExpanded = isExpanded,
                    isUrdu = item.isUrdu,
                    onToggle = { onToggleSectionCollapsed(sectionKey) },
                )
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Text(
                        text = annotated,
                        style = TextStyle(
                            fontFamily = if (item.isUrdu) fontUrdu else appFontFamily,
                            fontSize = translBaseSp.sp,
                            lineHeight = (translBaseSp * if (item.isUrdu) 1.9f else 1.55f).sp,
                            fontStyle = if (item.isTransliteration) FontStyle.Italic else FontStyle.Normal,
                            color = if (item.isTransliteration) colorScheme.onSurfaceVariant else colorScheme.onSurface,
                            textDirection = if (item.isUrdu) TextDirection.Rtl else TextDirection.Content,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 14.dp),
                    )
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun TafsirBodyContent(
    tafsir: TafsirModel,
    tafsirKey: String,
    langCode: String,
    textSizeMultiplier: Float,
    inlineArabicFontFamily: FontFamily,
    arabicSizeMult: Float,
    arabicFeatureSettings: String?,
    onOpenReference: (chapterNo: Int, verses: String) -> Unit,
) {
    val isRtl = langCode.isRtlLanguageCode()
    val isUrdu = TafsirUtils.isUrdu(tafsirKey)
    val isArabicTafsir = TafsirUtils.isArabic(tafsirKey)
    val bodyFontFamily = when {
        isUrdu -> fontUrdu
        isArabicTafsir -> fontArabic
        else -> appFontFamily
    }
    val baseFontSp = (16f * textSizeMultiplier).coerceIn(12f, 34f)
    val lineHeightMult = when {
        isUrdu -> 2.15f
        isRtl -> 1.85f
        else -> 1.65f
    }
    val inlineArabicSp = (baseFontSp * 1.25f * arabicSizeMult.coerceIn(0.8f, 1.5f)).coerceIn(18f, 44f)
    val linkColor = colorScheme.primary
    val primaryHeadingColor = colorScheme.primary
    val onSurfaceColor = colorScheme.onSurface

    val blocks = remember(
        tafsir.text,
        linkColor,
        inlineArabicFontFamily,
        inlineArabicSp,
        arabicFeatureSettings,
        isArabicTafsir,
    ) {
        parseTafsirHtmlBlocks(
            rawHtml = tafsir.text,
            linkColor = linkColor,
            arabicFontFamily = inlineArabicFontFamily,
            arabicFontSizeSp = inlineArabicSp,
            arabicFeatureSettings = arabicFeatureSettings,
            stylePlainArabicRuns = !isArabicTafsir,
        )
    }

    val multiVerseAlert = stringResource(Res.string.readingTafsirMultiVerses)
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (tafsir.verses.size > 1) {
                val compressed = remember(tafsir.verses) {
                    compressVerseRefsByChapter(tafsir.verses).joinToString(", ")
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = buildAnnotatedString {
                            pushStyle(SpanStyle(fontWeight = FontWeight.SemiBold))
                            append(multiVerseAlert)
                            pop()
                            append(" ")
                            append(compressed)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            blocks.forEach { block ->
                when (block) {
                    is TafsirBlock.Heading -> {
                        val headingSp = (baseFontSp * if (block.level <= 1) 1.32f else 1.15f)
                        Text(
                            text = block.text,
                            style = TextStyle(
                                fontFamily = bodyFontFamily,
                                fontSize = headingSp.sp,
                                lineHeight = (headingSp * 1.45f).sp,
                                fontWeight = FontWeight.Bold,
                                color = if (block.level <= 1) primaryHeadingColor else onSurfaceColor,
                                textDirection = if (isRtl) TextDirection.Rtl else TextDirection.Content,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                        )
                    }

                    is TafsirBlock.ArabicParagraph -> {
                        val normalizedArabic = remember(block.text) {
                            normalizeArabicWaqafSpacing(block.text)
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = normalizedArabic,
                                style = TextStyle(
                                    fontFamily = inlineArabicFontFamily,
                                    fontSize = inlineArabicSp.sp,
                                    lineHeight = (inlineArabicSp * 2.0f).sp,
                                    color = onSurfaceColor,
                                    textAlign = TextAlign.Start,
                                    textDirection = TextDirection.Rtl,
                                    fontFeatureSettings = arabicFeatureSettings,
                                ),
                                overflow = TextOverflow.Visible,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                            )
                        }
                    }

                    is TafsirBlock.Paragraph -> {
                        ClickableText(
                            text = block.text,
                            style = TextStyle(
                                fontFamily = bodyFontFamily,
                                fontSize = baseFontSp.sp,
                                lineHeight = (baseFontSp * lineHeightMult).sp,
                                color = colorScheme.onBackground,
                                textDirection = if (isRtl) TextDirection.Rtl else TextDirection.Content,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { offset ->
                                val ref = block.text
                                    .getStringAnnotations(TAFSIR_REF_TAG, offset, offset)
                                    .firstOrNull()?.item ?: return@ClickableText
                                val parts = ref.split("/")
                                val ch = parts.getOrNull(0)?.toIntOrNull() ?: return@ClickableText
                                val vs = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: return@ClickableText
                                onOpenReference(ch, vs)
                            },
                        )
                    }

                    is TafsirBlock.Quote -> {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ClickableText(
                                text = block.text,
                                style = TextStyle(
                                    fontFamily = bodyFontFamily,
                                    fontSize = baseFontSp.sp,
                                    lineHeight = (baseFontSp * lineHeightMult).sp,
                                    color = colorScheme.onSurface,
                                    textDirection = if (isRtl) TextDirection.Rtl else TextDirection.Content,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                onClick = { offset ->
                                    val ref = block.text
                                        .getStringAnnotations(TAFSIR_REF_TAG, offset, offset)
                                        .firstOrNull()?.item ?: return@ClickableText
                                    val parts = ref.split("/")
                                    val ch = parts.getOrNull(0)?.toIntOrNull() ?: return@ClickableText
                                    val vs = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: return@ClickableText
                                    onOpenReference(ch, vs)
                                },
                            )
                        }
                    }

                    is TafsirBlock.Divider -> {
                        HorizontalDivider(
                            color = colorScheme.outlineVariant.alpha(0.6f),
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

private const val TAFSIR_REF_TAG = "tafsir_verse_ref"

private sealed interface TafsirBlock {
    data class Heading(val level: Int, val text: AnnotatedString) : TafsirBlock
    data class ArabicParagraph(val text: String) : TafsirBlock
    data class Paragraph(val text: AnnotatedString) : TafsirBlock
    data class Quote(val text: AnnotatedString) : TafsirBlock
    data object Divider : TafsirBlock
}

private val tafsirStyleOrScriptPattern = Regex(
    """<(style|script)\b[^>]*>.*?</\1>""",
    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
)
private val tafsirBlockSplitPattern = Regex(
    """<h([1-4])\b[^>]*>(.*?)</h\1>|<blockquote\b[^>]*>(.*?)</blockquote>|<hr\b[^>]*/?>|<(p|div|li)\b([^>]*)>(.*?)</\4>""",
    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
)
private val tafsirReferenceTagPattern = Regex(
    """<reference\b([^>]*)>(.*?)</reference>""",
    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
)
private val tafsirAnchorRefPattern = Regex(
    """<a\b[^>]*href\s*=\s*["']https?://quranapp\.verse\.ref/([^"']+)["'][^>]*>(.*?)</a>""",
    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
)
private val referenceChapterAttrPattern = Regex(
    """\bchapter\s*=\s*(?:"([^"]*)"|'([^']*)')""",
    RegexOption.IGNORE_CASE,
)
private val referenceVersesAttrPattern = Regex(
    """\bverses\s*=\s*(?:"([^"]*)"|'([^']*)')""",
    RegexOption.IGNORE_CASE,
)
private val tafsirInlineTagPattern = Regex("""<(/?)([a-zA-Z0-9]+)\b([^>]*)>""")
private val tafsirArabicRunPattern = Regex("""[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF][\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\s\u0640\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED]*""")

private fun referenceAttr(attrs: String, pattern: Regex): String? {
    val match = pattern.find(attrs) ?: return null
    return match.groupValues[1].ifEmpty { match.groupValues[2] }
}

private fun isPredominantlyArabic(text: String): Boolean {
    var arabicLetters = 0
    var otherLetters = 0
    for (ch in text) {
        if (ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\u08A0'..'\u08FF' || ch in '\uFB50'..'\uFEFF') {
            arabicLetters++
        } else if (ch.isLetter()) {
            otherLetters++
        }
    }
    return arabicLetters >= 2 && arabicLetters > otherLetters * 3
}

private fun parseTafsirHtmlBlocks(
    rawHtml: String,
    linkColor: Color,
    arabicFontFamily: FontFamily,
    arabicFontSizeSp: Float,
    arabicFeatureSettings: String?,
    stylePlainArabicRuns: Boolean,
): List<TafsirBlock> {
    val cleaned = tafsirStyleOrScriptPattern.replace(rawHtml, "").trim()
    if (cleaned.isEmpty()) return emptyList()

    val blocks = ArrayList<TafsirBlock>()
    var cursor = 0

    fun appendLooseText(rawFragment: String) {
        val trimmed = rawFragment.trim()
        if (trimmed.isEmpty()) return
        val annotated = parseInlineTafsirHtml(
            fragment = trimmed,
            linkColor = linkColor,
            arabicFontFamily = arabicFontFamily,
            arabicFontSizeSp = arabicFontSizeSp,
            arabicFeatureSettings = arabicFeatureSettings,
            stylePlainArabicRuns = stylePlainArabicRuns,
        )
        if (annotated.text.isNotBlank()) {
            if (stylePlainArabicRuns && isPredominantlyArabic(annotated.text)) {
                blocks.add(TafsirBlock.ArabicParagraph(annotated.text.trim()))
            } else {
                blocks.add(TafsirBlock.Paragraph(annotated))
            }
        }
    }

    for (match in tafsirBlockSplitPattern.findAll(cleaned)) {
        if (match.range.first > cursor) {
            appendLooseText(cleaned.substring(cursor, match.range.first))
        }
        val full = match.value
        val headingLevel = match.groupValues[1]
        val headingBody = match.groupValues[2]
        val quoteBody = match.groupValues[3]
        val containerTag = match.groupValues[4].lowercase()
        val containerAttrs = match.groupValues[5]
        val containerBody = match.groupValues[6]

        when {
            headingLevel.isNotEmpty() -> {
                val annotated = parseInlineTafsirHtml(
                    fragment = headingBody,
                    linkColor = linkColor,
                    arabicFontFamily = arabicFontFamily,
                    arabicFontSizeSp = arabicFontSizeSp,
                    arabicFeatureSettings = arabicFeatureSettings,
                    stylePlainArabicRuns = stylePlainArabicRuns,
                )
                if (annotated.text.isNotBlank()) {
                    blocks.add(TafsirBlock.Heading(headingLevel.toIntOrNull() ?: 2, annotated))
                }
            }

            full.startsWith("<hr", ignoreCase = true) -> {
                blocks.add(TafsirBlock.Divider)
            }

            quoteBody.isNotEmpty() -> {
                val annotated = parseInlineTafsirHtml(
                    fragment = quoteBody,
                    linkColor = linkColor,
                    arabicFontFamily = arabicFontFamily,
                    arabicFontSizeSp = arabicFontSizeSp,
                    arabicFeatureSettings = arabicFeatureSettings,
                    stylePlainArabicRuns = stylePlainArabicRuns,
                )
                if (annotated.text.isNotBlank()) {
                    blocks.add(TafsirBlock.Quote(annotated))
                }
            }

            containerTag.isNotEmpty() -> {
                val isArabicContainer = containerAttrs.contains("arabic", ignoreCase = true) ||
                        containerAttrs.contains("uthmani", ignoreCase = true)
                val prefix = if (containerTag == "li") "• " else ""
                val annotated = parseInlineTafsirHtml(
                    fragment = prefix + containerBody,
                    linkColor = linkColor,
                    arabicFontFamily = arabicFontFamily,
                    arabicFontSizeSp = arabicFontSizeSp,
                    arabicFeatureSettings = arabicFeatureSettings,
                    stylePlainArabicRuns = stylePlainArabicRuns,
                )
                if (annotated.text.isNotBlank()) {
                    if ((isArabicContainer || (stylePlainArabicRuns && isPredominantlyArabic(annotated.text))) &&
                        annotated.getStringAnnotations(TAFSIR_REF_TAG, 0, annotated.length).isEmpty()
                    ) {
                        blocks.add(TafsirBlock.ArabicParagraph(annotated.text.trim()))
                    } else {
                        blocks.add(TafsirBlock.Paragraph(annotated))
                    }
                }
            }
        }
        cursor = match.range.last + 1
    }

    if (cursor < cleaned.length) {
        appendLooseText(cleaned.substring(cursor))
    }

    return blocks
}

private fun parseInlineTafsirHtml(
    fragment: String,
    linkColor: Color,
    arabicFontFamily: FontFamily,
    arabicFontSizeSp: Float,
    arabicFeatureSettings: String?,
    stylePlainArabicRuns: Boolean,
): AnnotatedString {
    // Normalize <reference chapter="X" verses="Y">...</reference> to <a href="https://quranapp.verse.ref/X/Y">...</a>
    val normalized = tafsirReferenceTagPattern.replace(fragment) { m ->
        val attrs = m.groupValues[1]
        val inner = m.groupValues[2]
        val ch = referenceAttr(attrs, referenceChapterAttrPattern)?.trim()?.toIntOrNull()
        val vs = referenceAttr(attrs, referenceVersesAttrPattern)?.trim().orEmpty()
        if (ch == null || vs.isEmpty()) inner
        else """<a href="https://quranapp.verse.ref/$ch/$vs">$inner</a>"""
    }

    val inlineSpanSp = (arabicFontSizeSp * 0.78f).coerceIn(16f, 28f)
    val arabicSpanStyle = SpanStyle(
        fontFamily = arabicFontFamily,
        fontSize = inlineSpanSp.sp,
        fontFeatureSettings = arabicFeatureSettings,
    )

    return buildAnnotatedString {
        var boldDepth = 0
        var italicDepth = 0
        var arabicDepth = 0
        var activeRefTarget: String? = null
        var activeRefStart = -1

        fun appendStyledText(raw: String) {
            val decoded = decodeHtmlEntities(raw)
            if (decoded.isEmpty()) return
            val start = length
            append(decoded)
            val end = length
            if (boldDepth > 0) {
                addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, end)
            }
            if (italicDepth > 0) {
                addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, end)
            }
            if (arabicDepth > 0) {
                addStyle(arabicSpanStyle, start, end)
            } else if (stylePlainArabicRuns) {
                for (arMatch in tafsirArabicRunPattern.findAll(decoded)) {
                    val runStart = start + arMatch.range.first
                    val runEnd = start + arMatch.range.last + 1
                    addStyle(arabicSpanStyle, runStart, runEnd)
                }
            }
        }

        var cursor = 0
        for (match in tafsirInlineTagPattern.findAll(normalized)) {
            if (match.range.first > cursor) {
                appendStyledText(normalized.substring(cursor, match.range.first))
            }
            val isClosing = match.groupValues[1] == "/"
            val tagName = match.groupValues[2].lowercase()
            val attrs = match.groupValues[3]

            when (tagName) {
                "br" -> append("\n")
                "b", "strong" -> boldDepth = if (isClosing) (boldDepth - 1).coerceAtLeast(0) else boldDepth + 1
                "i", "em" -> italicDepth = if (isClosing) (italicDepth - 1).coerceAtLeast(0) else italicDepth + 1
                "span" -> {
                    if (!isClosing && (attrs.contains("arabic", ignoreCase = true) || attrs.contains("uthmani", ignoreCase = true))) {
                        arabicDepth++
                    } else if (isClosing && arabicDepth > 0) {
                        arabicDepth--
                    }
                }
                "a" -> {
                    if (!isClosing) {
                        val refMatch = tafsirAnchorRefPattern.find(match.value + "</a>")
                        val target = refMatch?.groupValues?.getOrNull(1)
                        if (!target.isNullOrBlank()) {
                            activeRefTarget = target
                            activeRefStart = length
                        }
                    } else if (activeRefTarget != null && activeRefStart >= 0 && length > activeRefStart) {
                        addStyle(
                            SpanStyle(
                                color = linkColor,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline,
                            ),
                            activeRefStart,
                            length,
                        )
                        addStringAnnotation(TAFSIR_REF_TAG, activeRefTarget!!, activeRefStart, length)
                        activeRefTarget = null
                        activeRefStart = -1
                    }
                }
            }
            cursor = match.range.last + 1
        }
        if (cursor < normalized.length) {
            appendStyledText(normalized.substring(cursor))
        }
    }
}

private fun decodeHtmlEntities(input: String): String =
    input
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")

@Composable
private fun TafsirTopBar(
    uiState: TafsirReaderUiState,
    isDark: Boolean,
    onOpenChapterVerseNavigator: () -> Unit,
    onShare: (() -> Unit)? = null,
) {
    val appLocale = LocalAppLocale.current
    val chapterName = uiState.chapterMeta?.let { it.getCurrentName() } ?: ""
    val chapterNo = uiState.chapterNo
    val verseNo = uiState.verseNo

    AppBar(
        bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
        shadowElevation = if (isDark) 4.dp else 0.dp,
        titleContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenChapterVerseNavigator),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = uiState.tafsirInfo?.name ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = appLocale.format(
                            $$"%1$s %2$d:%3$d",
                            chapterName,
                            chapterNo,
                            verseNo,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    Icon(
                        painterResource(Res.drawable.dr_icon_chevron_down),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        },
        actions = {
            if (onShare != null) {
                IconButton(onClick = onShare) {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_share),
                        contentDescription = stringResource(Res.string.strLabelShare),
                        tint = colorScheme.onSurface,
                    )
                }
            }
            IconButton(
                onClick = {
                    Platform.navigator.navigate(
                        SettingRoutes.screen(SettingRoutes.TAFSIR)
                    )
                },
            ) {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_translations),
                    contentDescription = stringResource(Res.string.strTitleSelectTafsir),
                    tint = colorScheme.onSurface,
                )
            }
        },
    )
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = colorScheme.primary,
            modifier = Modifier.size(40.dp),
            strokeWidth = 3.dp,
        )
    }
}

@Composable
private fun ErrorContent(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.dr_icon_info),
                contentDescription = null,
                tint = colorScheme.error,
                modifier = Modifier.size(56.dp),
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            if (canRetry) {
                Spacer(modifier = Modifier.height(20.dp))
                TextButton(onClick = onRetry) {
                    Text(
                        text = stringResource(Res.string.strLabelRetry),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun NoInternetContent(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.dr_icon_no_internet),
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(72.dp),
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(Res.string.strMsgNoInternet),
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.strMsgNoInternetLong),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            TextButton(onClick = onRetry) {
                Text(
                    text = stringResource(Res.string.strLabelRetry),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

private suspend fun shareTafsir(
    uiState: TafsirReaderUiState,
    tafsir: TafsirModel,
) {
    val plain = tafsir.text.htmlToPlainText()
        .replace('\u00A0', ' ')
        .trim()
    if (plain.isEmpty()) return

    val chapterName = uiState.chapterMeta?.let { it.getCurrentName() } ?: ""
    val ref = "${uiState.chapterNo}:${uiState.verseNo}"
    val text = buildString {
        uiState.tafsirInfo?.name?.let { append(it).append('\n') }
        append(chapterName).append(' ').append(ref).append("\n\n")
        append(plain)
    }

    Platform.links.shareText(
        text,
        getString(Res.string.strLabelShare),
    )
}
