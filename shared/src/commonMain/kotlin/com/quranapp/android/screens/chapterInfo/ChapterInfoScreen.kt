package com.quranapp.android.screens.chapterInfo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.ChapterIcon
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.reader.dialogs.QuickReference
import com.quranapp.android.components.reader.dialogs.QuickReferenceData
import com.quranapp.android.components.reader.dialogs.QuickReferenceVerses
import com.quranapp.android.components.reader.navigator.ChapterVerseNavigator
import com.quranapp.android.db.entities.quran.RevelationType
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.chapter_info_source
import com.quranapp.android.generated.resources.dr_icon_chevron_down
import com.quranapp.android.generated.resources.dr_icon_info
import com.quranapp.android.generated.resources.strLabelRetry
import com.quranapp.android.generated.resources.strTitleAboutSurah
import com.quranapp.android.generated.resources.strTitleChapInfoJuzNo
import com.quranapp.android.generated.resources.strTitleChapInfoRevOrder
import com.quranapp.android.generated.resources.strTitleChapInfoRevType
import com.quranapp.android.generated.resources.strTitleChapInfoRukus
import com.quranapp.android.generated.resources.strTitleMadani
import com.quranapp.android.generated.resources.strTitleMakki
import com.quranapp.android.generated.resources.verses
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.appFontFamily
import com.quranapp.android.theme.fontArabic
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.factory.ReaderFactory
import com.quranapp.android.viewmodel.ChapterInfoContentState
import com.quranapp.android.viewmodel.ChapterInfoEvent
import com.quranapp.android.viewmodel.ChapterInfoUiState
import com.quranapp.android.viewmodel.ChapterInfoViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChapterInfoScreen(
    initialChapterNo: Int,
    initialLanguage: String?,
    modifier: Modifier = Modifier,
) {
    val viewModel = appViewModel<ChapterInfoViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val onEvent = viewModel::onEvent
    val appLocale = LocalAppLocale.current
    val isDark = ThemeUtils.observeDarkTheme()

    val resolvedLanguage = remember(initialLanguage, appLocale.language) {
        initialLanguage?.takeIf { it.isNotBlank() } ?: appLocale.language
    }

    LaunchedEffect(initialChapterNo, resolvedLanguage) {
        onEvent(ChapterInfoEvent.Init(initialChapterNo, resolvedLanguage))
    }

    var quickRefData by remember { mutableStateOf<QuickReferenceData?>(null) }
    var showChapterNavigator by rememberSaveable { mutableStateOf(false) }
    val translationSlugs = ReaderPreferences.observeTranslations()

    Scaffold(
        modifier = modifier,
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            Column {
                ChapterInfoTopBar(
                    uiState = uiState,
                    isDark = isDark,
                    onOpenChapterNavigator = { showChapterNavigator = true },
                )
                HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
            }
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues.withoutBottom()),
        ) {
            when (val contentState = uiState.contentState) {
                is ChapterInfoContentState.Loading -> LoadingContent()

                is ChapterInfoContentState.Success -> {
                    ChapterInfoNativeContent(
                        uiState = uiState,
                        contentState = contentState,
                        isDark = isDark,
                        onOpenReference = { chapterNo, fromVerse, toVerse ->
                            quickRefData = QuickReferenceData(
                                slugs = translationSlugs,
                                chapterNo = chapterNo,
                                parsedVerses = QuickReferenceVerses.Range(
                                    chapterNo,
                                    fromVerse..toVerse,
                                ),
                            )
                        },
                    )
                }

                is ChapterInfoContentState.Error -> {
                    ErrorContent(
                        message = contentState.message,
                        canRetry = contentState.canRetry,
                        onRetry = { onEvent(ChapterInfoEvent.Retry) },
                    )
                }

                is ChapterInfoContentState.InvalidParams -> {
                    InvalidParamsContent()
                }
            }
        }
    }

    ChapterVerseNavigator(
        isOpen = showChapterNavigator,
        onDismiss = { showChapterNavigator = false },
        selectedChapterNo = uiState.chapterNo.takeIf { it >= 1 },
        selectedVerseNos = emptySet(),
        onChapterSelected = { chapterNo ->
            onEvent(ChapterInfoEvent.Init(chapterNo, resolvedLanguage))
        },
    )

    QuickReference(
        data = quickRefData,
        onOpenInReader = { chapterNo, range ->
            quickRefData = null
            Platform.navigator.navigate(
                AppRoute.Reader(
                    ReaderFactory.verseRange(
                        chapterNo,
                        range.first,
                        range.last,
                    )
                )
            )
        },
        onClose = { quickRefData = null },
    )
}

@Composable
private fun ChapterInfoTopBar(
    uiState: ChapterInfoUiState,
    isDark: Boolean,
    onOpenChapterNavigator: () -> Unit,
) {
    val appLocale = LocalAppLocale.current
    val chapterName = uiState.swl?.getCurrentName().orEmpty()
    val chapterNo = uiState.chapterNo

    AppBar(
        title = stringResource(Res.string.strTitleAboutSurah),
        bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
        shadowElevation = 0.dp,
        actions = {
            TextButton(onClick = onOpenChapterNavigator) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (chapterNo >= 1) {
                            if (chapterName.isNotEmpty()) {
                                appLocale.format(
                                    $$"%1$d. %2$s",
                                    chapterNo,
                                    chapterName,
                                )
                            } else {
                                appLocale.format("%d", chapterNo)
                            }
                        } else {
                            ""
                        },
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_chevron_down),
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Suppress("DEPRECATION")
@Composable
private fun ChapterInfoNativeContent(
    uiState: ChapterInfoUiState,
    contentState: ChapterInfoContentState.Success,
    isDark: Boolean,
    onOpenReference: (Int, Int, Int) -> Unit,
) {
    val meta = uiState.swl ?: return
    val surah = meta.surah
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState.chapterNo, contentState.langCode) {
        scrollState.scrollTo(0)
    }

    val linkColor = colorScheme.primary
    val blocks = remember(contentState.contentHtml, linkColor, uiState.chapterNo, surah.ayahCount) {
        parseChapterInfoHtml(
            rawHtml = contentState.contentHtml,
            linkColor = linkColor,
            arabicFontFamily = fontArabic,
            chapterNo = uiState.chapterNo,
            maxVerseNo = surah.ayahCount,
        )
    }

    val isMeccan = surah.revelationType == RevelationType.meccan
    val revTypeLabel = stringResource(
        if (isMeccan) Res.string.strTitleMakki else Res.string.strTitleMadani,
    )
    val juzStr = remember(uiState.juzNos) {
        when {
            uiState.juzNos.isEmpty() -> "—"
            uiState.juzNos.size == 1 -> uiState.juzNos.first().toString()
            else -> "${uiState.juzNos.first()}–${uiState.juzNos.last()}"
        }
    }
    val surahName = meta.getCurrentName()
    val surahMeaning = meta.getCurrentMeaning().takeIf { it.isNotBlank() }

    val statItems = listOf(
        stringResource(Res.string.verses) to surah.ayahCount.toString(),
        stringResource(Res.string.strTitleChapInfoRevType) to revTypeLabel,
        stringResource(Res.string.strTitleChapInfoJuzNo) to juzStr,
        stringResource(Res.string.strTitleChapInfoRevOrder) to "#${surah.revelationOrder}",
        stringResource(Res.string.strTitleChapInfoRukus) to surah.rukusCount.toString(),
    )

    val handleLinkClick: (androidx.compose.ui.text.AnnotatedString, Int) -> Unit = { annotated, offset ->
        val ref = annotated
            .getStringAnnotations(CHAPTER_INFO_REF_TAG, offset, offset)
            .firstOrNull()?.item
        if (ref != null) {
            val parts = ref.split(":")
            val ch = parts.getOrNull(0)?.toIntOrNull()
            val from = parts.getOrNull(1)?.toIntOrNull()
            val to = parts.getOrNull(2)?.toIntOrNull() ?: from
            if (ch != null && from != null && to != null) {
                onOpenReference(ch, from, to)
            }
        }
    }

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
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                // Editorial Surah Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "${uiState.chapterNo} · $revTypeLabel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.primary,
                        )
                        Text(
                            text = surahName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                        )
                        if (surahMeaning != null) {
                            Text(
                                text = surahMeaning,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    ChapterIcon(
                        chapterNo = uiState.chapterNo,
                        withPrefix = false,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Compact Metadata Strip
                val chipBg = if (isDark) colorScheme.surfaceContainerLow else Color.White
                val chipBorder = colorScheme.outlineVariant.alpha(if (isDark) 0.45f else 0.55f)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    statItems.forEach { (label, value) ->
                        Column(
                            modifier = Modifier
                                .background(chipBg, RoundedCornerShape(10.dp))
                                .border(1.dp, chipBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = colorScheme.outlineVariant.alpha(0.45f),
                    modifier = Modifier.padding(vertical = 20.dp),
                )

                // Formatted Article Body
                val bodyStyle = TextStyle(
                    fontFamily = appFontFamily,
                    fontSize = 16.sp,
                    lineHeight = 26.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Proportional,
                        trim = LineHeightStyle.Trim.None,
                        mode = LineHeightStyle.Mode.Minimum,
                    ),
                    color = colorScheme.onSurface.alpha(0.92f),
                )

                blocks.forEachIndexed { index, block ->
                    when (block) {
                        is ChapterInfoBlock.Heading -> {
                            val topSpace = if (index == 0) 0.dp else if (block.level <= 2) 20.dp else 14.dp
                            Spacer(modifier = Modifier.height(topSpace))
                            Text(
                                text = block.text,
                                style = if (block.level <= 2) {
                                    MaterialTheme.typography.titleMedium
                                } else {
                                    MaterialTheme.typography.titleSmall
                                },
                                fontWeight = FontWeight.Bold,
                                color = if (block.level <= 2) colorScheme.primary else colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        is ChapterInfoBlock.Paragraph -> {
                            ClickableText(
                                text = block.text,
                                style = bodyStyle,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { offset -> handleLinkClick(block.text, offset) },
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        is ChapterInfoBlock.ListItem -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 4.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = block.bullet,
                                    style = bodyStyle.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary,
                                    ),
                                    modifier = Modifier.width(20.dp),
                                )
                                ClickableText(
                                    text = block.text,
                                    style = bodyStyle,
                                    modifier = Modifier.weight(1f),
                                    onClick = { offset -> handleLinkClick(block.text, offset) },
                                )
                            }
                        }
                    }
                }

                if (contentState.source.isNotBlank()) {
                    HorizontalDivider(
                        color = colorScheme.outlineVariant.alpha(0.35f),
                        modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
                    )
                    Text(
                        text = stringResource(Res.string.chapter_info_source, contentState.source),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant.alpha(0.85f),
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = colorScheme.primary,
            modifier = Modifier.size(36.dp),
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
        modifier = Modifier.fillMaxSize(),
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
private fun InvalidParamsContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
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
                text = "Invalid params",
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}
