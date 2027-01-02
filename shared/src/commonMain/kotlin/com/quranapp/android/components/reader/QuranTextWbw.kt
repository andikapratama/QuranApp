package com.quranapp.android.components.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.common.Loader
import com.quranapp.android.components.reader.dialogs.WbwSheetData
import com.quranapp.android.db.entities.quran.AyahWordEntity
import com.quranapp.android.db.entities.wbw.WbwWordEntity
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.atlas.getForWord

@Composable
fun QuranTextWbw(
    modifier: Modifier = Modifier,
    verseUi: ReaderLayoutItem.VerseUI,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    onWordClick: ((AyahWordEntity) -> Unit)? = null,
    isDark: Boolean? = null,
    useLatinVerseNumbers: Boolean? = null,
) {
    val wbwMap = verseUi.wbwByWordIndex ?: emptyMap()
    val textStyles = LocalQuranTextStyle.current
    val wbwState = LocalWbwState.current
    val recitationState = LocalRecitation.current
    val resolvedIsDark = isDark ?: ThemeUtils.observeDarkTheme()

    val withinWbwSheet = onWordClick != null
    val shouldShowTooltip = !withinWbwSheet && !wbwState.isWbwSheetOpen
    val isThisVersePlaying by remember(verseUi.verse, recitationState) {
        derivedStateOf {
            recitationState.isAnyPlayingState.value && recitationState.playingVerseState.value.doesEqual(
                verseUi.verse
            )
        }
    }
    val playingWordIndex = if (isThisVersePlaying) {
        recitationState.playingWordIndexState.value
    } else {
        -1
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            modifier = modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = horizontalArrangement,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (word in verseUi.verse.words) {
                // Study Mode already shows the surah:ayah badge in VerseActionBar; omit the
                // redundant inline end-of-ayah marker so it never wraps onto an orphan line.
                if (word.isLastWordOfAyah) continue
                val wbwForWord = wbwMap[word.wordIndex]
                val playing = isThisVersePlaying && playingWordIndex == word.wordIndex

                if (wbwState.activeTooltipWord == word && shouldShowTooltip) {
                    WbwTooltip(
                        word = word,
                        onDismiss = { wbwState.onDismissTooltip() },
                        onOpenSheet = {
                            wbwState.toggleWbwSheet(
                                WbwSheetData(
                                    chapterNo = verseUi.verse.chapterNo,
                                    verseNo = verseUi.verse.verseNo,
                                    wordIndex = word.wordIndex
                                )
                            )
                        },
                        textStyles = textStyles,
                    ) {
                        QuranTextWbwWordCell(
                            active = true,
                            word = word,
                            verseUi = verseUi,
                            wbw = wbwForWord,
                            textStyles = textStyles,
                            wbwState = wbwState,
                            isDark = resolvedIsDark,
                            onWordClick = onWordClick,
                        )
                    }
                } else {
                    QuranTextWbwWordCell(
                        active = wbwState.activeTooltipWord == word || playing,
                        word = word,
                        verseUi = verseUi,
                        wbw = wbwForWord,
                        textStyles = textStyles,
                        wbwState = wbwState,
                        isDark = resolvedIsDark,
                        onWordClick = onWordClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuranTextWbwWordCell(
    active: Boolean,
    word: AyahWordEntity,
    verseUi: ReaderLayoutItem.VerseUI,
    wbw: WbwWordEntity?,
    textStyles: QuranTextStyle,
    wbwState: LocalWbwStateData,
    isDark: Boolean,
    onWordClick: ((AyahWordEntity) -> Unit)?,
) {
    val arabicStyle = textStyles.quran(verseUi.verse.pageNo) ?: TextStyle.Default
    val baseContentColor = LocalContentColor.current
    val resolvedArabicStyle = LocalTextStyle.current.merge(arabicStyle).let { style ->
        if (style.color == Color.Unspecified) style.copy(color = baseContentColor) else style
    }
    val atlasPlacements = verseUi.atlasPlacements.getForWord(word)
    val atlasBundle = com.quranapp.android.utils.reader.atlas.LocalQuranAtlasBundle.current

    val dividerColor = colorScheme.outlineVariant
    val density = LocalDensity.current
    val fontSizePx = with(density) { resolvedArabicStyle.fontSize.toPx() }
    val flightController = LocalReaderWordFlight.current
    val trackFlight = flightController != null && !word.isLastWordOfAyah
    val flightKey = remember(verseUi.verse.chapterNo, verseUi.verse.verseNo, word.wordIndex) {
        WordFlightKey(verseUi.verse.chapterNo, verseUi.verse.verseNo, word.wordIndex)
    }
    val isFocusedWord = wbwState.activeTooltipWord == word

    if (trackFlight && flightController != null) {
        DisposableEffect(flightController, flightKey) {
            onDispose { flightController.unregisterWord(ReaderMode.VerseByVerse, flightKey) }
        }
    }

    val anchorRef = remember(flightKey, word.text) { WbwWordAnchorRef() }

    fun syncFlightAnchor() {
        if (!trackFlight || flightController == null) return
        val pos = anchorRef.rootPos ?: return
        val layout = anchorRef.layout
        val atlasLayout = anchorRef.atlasLayout
        if (layout != null) {
            flightController.registerWord(
                mode = ReaderMode.VerseByVerse,
                entry = WordFlightEntry(
                    key = flightKey,
                    text = word.text,
                    annotatedText = null,
                    anchorX = pos.x + layout.size.width * 0.5f,
                    baselineY = pos.y + layout.firstBaseline,
                    widthPx = layout.size.width.toFloat(),
                    heightPx = layout.size.height.toFloat(),
                    baselineOffsetPx = layout.firstBaseline,
                    fontSizePx = fontSizePx,
                    textStyle = resolvedArabicStyle,
                    isFocused = isFocusedWord,
                    cachedLayout = layout,
                ),
            )
        } else if (atlasLayout != null && atlasBundle != null) {
            flightController.registerWord(
                mode = ReaderMode.VerseByVerse,
                entry = WordFlightEntry(
                    key = flightKey,
                    text = word.text,
                    annotatedText = null,
                    anchorX = pos.x + atlasLayout.boxWidthPx * 0.5f,
                    baselineY = pos.y + atlasLayout.firstBaselinePx,
                    widthPx = atlasLayout.boxWidthPx,
                    heightPx = atlasLayout.boxHeightPx,
                    baselineOffsetPx = atlasLayout.firstBaselinePx.toFloat(),
                    fontSizePx = fontSizePx,
                    textStyle = resolvedArabicStyle,
                    isFocused = isFocusedWord,
                    atlasBundle = atlasBundle,
                    atlasLayout = atlasLayout,
                    atlasColor = resolvedArabicStyle.color,
                ),
            )
        }
    }

    if (trackFlight) {
        SideEffect {
            syncFlightAnchor()
        }
    }

    fun handleWordClick(word: AyahWordEntity) {
        if (onWordClick != null) {
            onWordClick(word)
        } else if (!word.isLastWordOfAyah) {
            wbwState.onWordClick(word)
        }
    }

    val isThisWordLoading = wbwState.isWbwAudioLoading(
        verseUi.verse.chapterNo,
        verseUi.verse.verseNo,
        word.wordIndex
    )

    // Scale horizontal word padding proportionally with Arabic font size (~0.34em / 680u total gap
    // between adjacent word cells) so worst-case LPMQ left/right overhangs (up to 649u, e.g.
    // 6:121 اَوْلِيَاۤىِٕهِمْ + لِيُجَادِلُوْكُمْ and Iqlab ۢ + بَ) never collide at any zoom level.
    val wordHorizontalPadding = (resolvedArabicStyle.fontSize.value * 0.17f).dp.coerceAtLeast(5.dp)

    Box(
        Modifier
            .wrapContentWidth(Alignment.CenterHorizontally)
            .background(
                if (active) colorScheme.primary.alpha(VERSE_WORD_HIGHLIGHT_ALPHA) else Color.Transparent,
                shape = shapes.small
            )
            .drawBehind {
                if (trackFlight && flightController != null && flightController.isWordLandedHighlight(flightKey)) {
                    val glowAlpha = flightController.landedHighlightAlpha.value.coerceIn(0f, 1f)
                    val radius = 8.dp.toPx()
                    val fill = if (isDark) Color(0xFF33302C).alpha(0.85f * glowAlpha) else Color(0xFFEAE4D7).alpha(glowAlpha)
                    val border = if (isDark) Color(0xFFA8A29E).alpha(0.65f * glowAlpha) else Color(0xFF78716C).alpha(0.55f * glowAlpha)
                    drawRoundRect(
                        color = fill,
                        cornerRadius = CornerRadius(radius, radius),
                    )
                    drawRoundRect(
                        color = border,
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }
            .clickable { handleWordClick(word) }
            .padding(horizontal = wordHorizontalPadding, vertical = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .wrapContentWidth(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            val hasTransliteration = !wbw?.transliteration.isNullOrBlank()
            val hasTranslation = !wbw?.translation.isNullOrBlank()
            val showDividerUnderArabic = hasTransliteration || hasTranslation

            QuranWordText(
                modifier = Modifier
                    .then(
                        if (showDividerUnderArabic) {
                            Modifier.drawBehind {
                                val stroke = 1.dp.toPx()
                                val y = size.height + stroke * 0.5f
                                drawLine(
                                    color = dividerColor,
                                    strokeWidth = stroke,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
                    .then(
                        if (trackFlight && flightController != null) {
                            Modifier
                                .drawWithContent {
                                    if (!flightController.isTargetWordHidden(ReaderMode.VerseByVerse, flightKey)) {
                                        drawContent()
                                    }
                                }
                                .onGloballyPositioned { coords ->
                                    anchorRef.rootPos = coords.positionInRoot()
                                    syncFlightAnchor()
                                }
                        } else {
                            Modifier
                        }
                    ),
                word = word,
                atlasPlacements = atlasPlacements,
                style = arabicStyle,
                onTextLayout = if (trackFlight) { layout ->
                    anchorRef.layout = layout
                    anchorRef.atlasLayout = null
                    syncFlightAnchor()
                } else null,
                onAtlasLayout = if (trackFlight) { atlasLayout ->
                    anchorRef.atlasLayout = atlasLayout
                    anchorRef.layout = null
                    syncFlightAnchor()
                } else null,
            )

            if (hasTranslation || hasTransliteration) {
                Spacer(Modifier.height(3.dp))

                CompositionLocalProvider(LocalLayoutDirection provides if (wbwState.isWbwRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    if (hasTransliteration) {
                        Text(
                            text = wbw.transliteration.orEmpty(),
                            style = textStyles.wbwTrltStyle ?: TextStyle.Default,
                            textAlign = TextAlign.Center,
                        )
                    }

                    if (hasTranslation) {
                        Text(
                            text = wbw.translation.orEmpty(),
                            style = textStyles.wbwTrStyle ?: TextStyle.Default,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = textStyles.wbwMaxWith),
                        )
                    }
                }
            }
        }

        if (isThisWordLoading) {
            Box(
                Modifier
                    .align(Alignment.Center)
            ) {
                Loader(size = 20.dp)
            }
        }
    }
}

private class WbwWordAnchorRef {
    var rootPos: Offset? = null
    var layout: TextLayoutResult? = null
    var atlasLayout: QuranAtlasLayout? = null
}
