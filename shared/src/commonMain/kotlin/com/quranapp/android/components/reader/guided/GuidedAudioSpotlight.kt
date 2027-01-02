package com.quranapp.android.components.reader.guided

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.quranapp.android.components.common.Loader
import com.quranapp.android.components.player.dialogs.AudioEndBehaviourSheet
import com.quranapp.android.components.player.dialogs.PlaybackSpeedSheet
import com.quranapp.android.components.player.dialogs.ReciterSelectorSheet
import com.quranapp.android.components.player.dialogs.RepeatOptionsSheet
import com.quranapp.android.components.player.rememberCurrentReciterNameForAudioOption
import com.quranapp.android.components.player.rememberTimestamp
import com.quranapp.android.components.reader.AyahEndMarker
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.models.Translation
import com.quranapp.android.extensions.verticalFadingEdge
import com.quranapp.android.components.common.MissingResourceBanner
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_download
import com.quranapp.android.generated.resources.guided_audio_unavailable_short
import com.quranapp.android.generated.resources.remedy_download_audio
import com.quranapp.android.generated.resources.strLabelRetry
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.generated.resources.dr_icon_chevron_down
import com.quranapp.android.generated.resources.dr_icon_close
import com.quranapp.android.generated.resources.dr_icon_open
import com.quranapp.android.generated.resources.dr_icon_settings
import com.quranapp.android.generated.resources.expandedPlayerModeSpotlight
import com.quranapp.android.generated.resources.guided_dismiss_hint
import com.quranapp.android.generated.resources.guided_spotlight_tap_phrase_hint
import com.quranapp.android.generated.resources.ic_forward_5
import com.quranapp.android.generated.resources.ic_mic
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.generated.resources.ic_repeat
import com.quranapp.android.generated.resources.ic_replay_5
import com.quranapp.android.generated.resources.ic_skip_back
import com.quranapp.android.generated.resources.ic_skip_forward
import com.quranapp.android.generated.resources.icon_playback_speed
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.generated.resources.nTimes
import com.quranapp.android.generated.resources.once
import com.quranapp.android.generated.resources.playbackCount
import com.quranapp.android.generated.resources.playbackSpeed
import com.quranapp.android.generated.resources.strLabelNextVerse
import com.quranapp.android.generated.resources.strLabelOpenInReader
import com.quranapp.android.generated.resources.strLabelPause
import com.quranapp.android.generated.resources.strLabelPlay
import com.quranapp.android.generated.resources.strLabelPreviousVerse
import com.quranapp.android.generated.resources.strTitleSelectReciter
import com.quranapp.android.generated.resources.twice
import com.quranapp.android.generated.resources.whenChapterEnds
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.models.ChapterVersePair
import com.quranapp.android.preferences.DataStoreManager
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.preferences.RecitationPreferences
import com.quranapp.android.reader.guided.ChunkTransliterationAligner
import com.quranapp.android.reader.guided.GuidedAyah
import com.quranapp.android.reader.guided.GuidedChunk
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.reader.guided.GuidedScriptLoader
import com.quranapp.android.reader.guided.GuidedTransliterationMode
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.reader.guided.WaqafLevel
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.platformTextStyle
import com.quranapp.android.utils.mediaplayer.AudioOption
import com.quranapp.android.utils.mediaplayer.RecitationController
import com.quranapp.android.utils.mediaplayer.RecitationModelManager
import com.quranapp.android.utils.miscellenous.DateUtils
import com.quranapp.android.utils.quran.QuranMeta
import com.quranapp.android.utils.reader.QuranScripts
import com.quranapp.android.utils.reader.TranslUtils
import com.quranapp.android.utils.reader.TranslationTextStyleParams
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import com.quranapp.android.utils.reader.buildTranslationAnnotatedString
import com.quranapp.android.utils.reader.getQuranScriptVerseTextSizeMediumSp
import com.quranapp.android.utils.reader.getTranslationTextStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

/**
 * Maps a 0-based reciter word timing index (`0..N-1`, matching `VerseSegment.index` in timing JSON
 * and `AyahWordEntity.wordIndex`) into a 0-based MSI word index (`0..totalMsiWords-1`).
 * Returns `-1` when playback word tracking is inactive (`reciterWordIndex < 0`) or ayah has no words.
 */
internal fun mapReciterWordIndexToMsiWord(
    reciterWordIndex: Int,
    totalMsiWords: Int,
    totalReciterWords: Int? = null,
): Int {
    if (reciterWordIndex < 0 || totalMsiWords <= 0) return -1
    if (totalReciterWords != null && totalReciterWords > 0 && totalReciterWords != totalMsiWords) {
        if (totalReciterWords == 1 || totalMsiWords == 1) return 0
        val clampedReciter = reciterWordIndex.coerceIn(0, totalReciterWords - 1)
        val fraction = clampedReciter.toFloat() / (totalReciterWords - 1).toFloat()
        return (fraction * (totalMsiWords - 1)).roundToInt().coerceIn(0, totalMsiWords - 1)
    }
    return reciterWordIndex.coerceIn(0, totalMsiWords - 1)
}

/**
 * Finds the index in [chunks] containing the word with [activeMsiWordIndex], or `-1` if none matches.
 */
internal fun findActiveSpotlightChunkIndex(
    chunks: List<GuidedChunk>,
    activeMsiWordIndex: Int,
): Int {
    if (activeMsiWordIndex < 0 || chunks.isEmpty()) return -1
    return chunks.indexOfFirst { chunk ->
        chunk.words.any { it.wordIndexInAyah == activeMsiWordIndex }
    }
}

private data class GuidedSpotlightVerseData(
    val ayah: GuidedAyah,
    val totalWords: Int,
    val transliterationRaw: String?,
    val chunkTransliterations: List<String>,
    val translations: List<Translation>,
)

/**
 * Full-screen Guided Mode Audio Spotlight.
 *
 * Matches the app's active Light/Dark theme (warm paper + crisp white chunk cards in Light mode;
 * dark surface in Dark mode) so every Guided Mode Reading Assist cue — dimmed silent letters,
 * active Color Vision semantic palette, ligatures, Waqaf cues, and white-filled medallion — stays
 * 100% consistent with the main Guided canvas while spotlighting the recited word & chunk live.
 */
@Composable
fun GuidedAudioSpotlightOverlay(
    verse: ChapterVersePair,
    isPlaying: Boolean,
    isLoading: Boolean,
    controller: RecitationController,
    onClose: () -> Unit,
    onOpenInReader: (ChapterVersePair) -> Unit,
) {
    val isDark = ThemeUtils.observeDarkTheme()
    val config = GuidedReadingPreferences.observeConfig()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val translationMult = ReaderPreferences.observeTranlationTextSizeMultiplier()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val appLocale = LocalAppLocale.current
    val isIndonesian = appLocale.language == "id" || appLocale.language == "in"
    val scope = rememberCoroutineScope()

    val playingWordIndex by controller.wordIndexState.collectAsStateWithLifecycle()
    val currentPlayingVerse by controller.currentVerseState.collectAsStateWithLifecycle()
    val currentReciterName = RecitationModelManager.rememberCurrentReciterNameForAudioOption()
    val speed = RecitationPreferences.observeSpeed()
    val repeatCount = RecitationPreferences.observeRepeatCount()
    val audioOption = RecitationPreferences.observeAudioOption()

    val chunkAudioPlayer = remember { GuidedChunkAudioPlayer() }
    DisposableEffect(chunkAudioPlayer) {
        onDispose { chunkAudioPlayer.release() }
    }

    var tappedChunk by remember(verse) { mutableStateOf<GuidedChunk?>(null) }
    var tappedChunkTranslit by remember(verse) { mutableStateOf<String?>(null) }
    var spotlightAudioError by remember(verse) { mutableStateOf(false) }

    var showReciterSheet by rememberSaveable { mutableStateOf(false) }
    var showSpeedSheet by rememberSaveable { mutableStateOf(false) }
    var showRepeatSheet by rememberSaveable { mutableStateOf(false) }
    var showEndBehaviourSheet by rememberSaveable { mutableStateOf(false) }
    val anySheetOpen = showReciterSheet || showSpeedSheet || showRepeatSheet || showEndBehaviourSheet

    var chromeVisible by remember { mutableStateOf(true) }
    var hideEpoch by remember { mutableIntStateOf(0) }

    fun bumpChrome() {
        chromeVisible = true
        hideEpoch++
    }

    // Auto-hide chrome cleanly while playing without open sheets/hints; keep visible when paused
    LaunchedEffect(hideEpoch, isPlaying, anySheetOpen, tappedChunk) {
        if (!isPlaying || anySheetOpen || tappedChunk != null) {
            chromeVisible = true
            return@LaunchedEffect
        }
        delay(4_500.milliseconds)
        chromeVisible = false
    }

    // Clear tapped chunk hint when full-verse playback resumes or verse changes
    LaunchedEffect(verse, isPlaying) {
        if (isPlaying && chunkAudioPlayer.isPlaying) {
            chunkAudioPlayer.stop()
        }
        if (isPlaying) {
            tappedChunk = null
            tappedChunkTranslit = null
        }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = true,
    ) {
        chunkAudioPlayer.stop()
        onClose()
    }

    val safeVerse = verse.takeIf { it.isValid } ?: ChapterVersePair(1, 1)

    val chapterName by produceState(initialValue = "", safeVerse.chapterNo) {
        value = withContext(Dispatchers.IO) {
            DatabaseProvider.getQuranRepository().getChapterName(safeVerse.chapterNo)
        }
    }

    val pageBackgroundColor = when {
        isDark -> colorScheme.background
        config.chunkBoxesEnabled -> Color(0xFFFAF9F6)
        else -> Color.White
    }
    val selectedScript = ReaderPreferences.observeQuranScript()
    val effectiveScript = GuidedScriptLoader.resolveEffectiveScript(selectedScript)
    val isLpmqScript = effectiveScript == QuranScripts.LPMQ_MSI
    val lpmqFontFamily = com.quranapp.android.theme.rememberLpmqFontFamily()
    val uthmaniFontFamily = com.quranapp.android.theme.rememberUthmaniFontFamily()
    val activeVectorFontFamily = if (isLpmqScript) lpmqFontFamily else uthmaniFontFamily
    val scriptScale = effectiveScript.getQuranScriptVerseTextSizeMediumSp() / 28f
    val spotlightFontSp = (34f * scriptScale * arabicSizeMult).coerceIn(
        18f,
        com.quranapp.android.utils.reader.ReaderTextSizeUtils.ARABIC_FONT_MAX_SP,
    )
    val effectiveFontFeatures = if (isLpmqScript) arabicFontFeatureSettings(ligatureConfig) else null
    val arabicTextStyle = remember(activeVectorFontFamily, spotlightFontSp, effectiveFontFeatures) {
        TextStyle(
            fontFamily = activeVectorFontFamily,
            fontSize = spotlightFontSp.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = effectiveFontFeatures,
            lineHeight = (spotlightFontSp * 1.96f).sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Bottom,
                trim = LineHeightStyle.Trim.None,
            ),
        )
    }

    val translSlugs by DataStoreManager.flow(ReaderPreferences.KEY_TRANSLATIONS)
        .collectAsStateWithLifecycle(emptySet())

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = pageBackgroundColor,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(chromeVisible) {
                    detectTapGestures {
                        if (chromeVisible) {
                            chromeVisible = false
                        } else {
                            bumpChrome()
                        }
                    }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                // Top Header Bar
                val headerAlpha by animateFloatAsState(
                    targetValue = if (chromeVisible) 1f else 0f,
                    animationSpec = tween(220),
                    label = "guided_spotlight_header_alpha",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(headerAlpha)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = {
                            chunkAudioPlayer.stop()
                            onClose()
                        },
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.dr_icon_chevron_down),
                            contentDescription = stringResource(Res.string.guided_dismiss_hint),
                            modifier = Modifier.size(24.dp),
                            tint = colorScheme.onBackground,
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = if (chapterName.isNotBlank()) {
                                "$chapterName · ${safeVerse.chapterNo}:${safeVerse.verseNo}"
                            } else {
                                "${safeVerse.chapterNo}:${safeVerse.verseNo}"
                            },
                            style = typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(Res.string.expandedPlayerModeSpotlight),
                            style = typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }

                    IconButton(
                        onClick = {
                            chunkAudioPlayer.stop()
                            onOpenInReader(safeVerse)
                        },
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.dr_icon_open),
                            contentDescription = stringResource(Res.string.strLabelOpenInReader),
                            modifier = Modifier.size(20.dp),
                            tint = colorScheme.onBackground,
                        )
                    }
                }

                // Center Guided Verse Stage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = safeVerse,
                        transitionSpec = {
                            fadeIn(
                                animationSpec = tween(
                                    durationMillis = 360,
                                    delayMillis = 120,
                                    easing = FastOutSlowInEasing,
                                ),
                            ) togetherWith fadeOut(
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                            )
                        },
                        contentAlignment = Alignment.Center,
                        label = "guided_spotlight_verse",
                    ) { pair ->
                        val verseData by produceState<GuidedSpotlightVerseData?>(
                            initialValue = null,
                            pair,
                            effectiveScript,
                            isDark,
                            config,
                            translSlugs,
                        ) {
                            value = withContext(Dispatchers.IO) {
                                val analyzed = GuidedScriptLoader.loadAyahRange(
                                    surahNo = pair.chapterNo,
                                    fromAyah = pair.verseNo,
                                    toAyah = pair.verseNo,
                                    effectiveScript = effectiveScript,
                                    config = config,
                                    isDark = isDark,
                                ).firstOrNull() ?: return@withContext null
                                val totalWords = analyzed.chunks.sumOf { it.words.size }
                                val translRepo = DatabaseProvider.getTranslationRepository()
                                val ayahId = QuranMeta.getAyahId(pair.chapterNo, pair.verseNo)
                                val rawTranslit = translRepo
                                    .getTranslationsByAyahId(
                                        slugs = listOf(config.transliterationStyle.translationSlug),
                                        ayahIds = listOf(ayahId),
                                    )[ayahId]
                                    ?.firstOrNull()
                                    ?.text
                                    ?.takeIf { it.isNotBlank() }
                                val chunkTranslits = ChunkTransliterationAligner.align(
                                    analyzed.chunks,
                                    rawTranslit,
                                )
                                val slug = translSlugs.firstOrNull() ?: TranslUtils.defaultTranslationSlug()
                                val translations = translRepo.getTranslations(
                                    setOf(slug),
                                    pair.chapterNo,
                                    pair.verseNo,
                                )
                                GuidedSpotlightVerseData(
                                    ayah = analyzed,
                                    totalWords = totalWords,
                                    transliterationRaw = rawTranslit,
                                    chunkTransliterations = chunkTranslits,
                                    translations = translations,
                                )
                            }
                        }

                        val scrollState = rememberScrollState()
                        LaunchedEffect(pair) {
                            scrollState.scrollTo(0)
                        }

                        when (val data = verseData) {
                            null -> Loader(true)
                            else -> {
                                val isThisVersePlaying = isPlaying && currentPlayingVerse == pair
                                var heldWordIndex by remember(pair, isThisVersePlaying) { mutableIntStateOf(-1) }
                                LaunchedEffect(playingWordIndex, isThisVersePlaying, pair) {
                                    if (!isThisVersePlaying) {
                                        heldWordIndex = -1
                                    } else if (playingWordIndex >= 0) {
                                        heldWordIndex = playingWordIndex
                                    }
                                }
                                val effectiveWordIndex = if (playingWordIndex >= 0) playingWordIndex else heldWordIndex
                                val activeMsiWordIdx = if (isThisVersePlaying) {
                                    mapReciterWordIndexToMsiWord(
                                        reciterWordIndex = effectiveWordIndex,
                                        totalMsiWords = data.totalWords,
                                    )
                                } else {
                                    -1
                                }
                                val activeChunkIdx = findActiveSpotlightChunkIndex(
                                    chunks = data.ayah.chunks,
                                    activeMsiWordIndex = activeMsiWordIdx,
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalFadingEdge(scrollState, length = 36.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .widthIn(max = 820.dp)
                                            .fillMaxWidth()
                                            .verticalScroll(scrollState)
                                            .padding(horizontal = 24.dp, vertical = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(18.dp),
                                    ) {
                                        GuidedSpotlightArabicStage(
                                            ayah = data.ayah,
                                            config = config,
                                            arabicTextStyle = arabicTextStyle,
                                            isDark = isDark,
                                            activeWordIndexInAyah = activeMsiWordIdx,
                                            activeChunkIndex = activeChunkIdx,
                                            tappedChunkId = tappedChunk?.id,
                                            playingPhraseChunkId = if (chunkAudioPlayer.isPlaying || chunkAudioPlayer.isLoading) {
                                                chunkAudioPlayer.activeChunkId
                                            } else {
                                                null
                                            },
                                            onChunkTap = { chunkIdx, chunk ->
                                                bumpChrome()
                                                tappedChunk = chunk
                                                spotlightAudioError = false
                                                tappedChunkTranslit = data.chunkTransliterations
                                                    .getOrNull(chunkIdx)
                                                    ?.takeIf { it.isNotBlank() }
                                                if (isPlaying) {
                                                    controller.pause()
                                                }
                                                scope.launch {
                                                    val startWord = chunk.words.firstOrNull()?.wordIndexInAyah ?: 0
                                                    val endWord = chunk.words.lastOrNull()?.wordIndexInAyah ?: startWord
                                                    val started = chunkAudioPlayer.playChunk(
                                                        chunkId = chunk.id,
                                                        surahNo = chunk.surahNo,
                                                        ayahNo = chunk.ayahNo,
                                                        startWordIdx = startWord,
                                                        endWordIdx = endWord,
                                                        totalWordsInAyah = data.totalWords,
                                                        settings = controller.state.value.settings,
                                                    )
                                                    if (!started) {
                                                        spotlightAudioError = true
                                                    }
                                                }
                                            },
                                        )

                                        // Inline Tajweed hint pill when user taps a phrase inside Spotlight
                                        val spotlightRuleHint = remember(tappedChunk, isIndonesian) {
                                            tappedChunk?.primaryRuleHint(isIndonesian = isIndonesian)?.takeIf { it.isNotBlank() }
                                        }
                                        val spotlightTranslit = tappedChunkTranslit?.takeIf { it.isNotBlank() }
                                        AnimatedVisibility(
                                            visible = tappedChunk != null && (spotlightTranslit != null || spotlightRuleHint != null),
                                            enter = fadeIn(tween(180)),
                                            exit = fadeOut(tween(140)),
                                        ) {
                                            if (tappedChunk != null && (spotlightTranslit != null || spotlightRuleHint != null)) {
                                                Surface(
                                                    shape = shapes.medium,
                                                    color = if (isDark) colorScheme.surfaceContainerHigh else Color(0xFFF6F6F4),
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.weight(1f),
                                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                                        ) {
                                                            spotlightTranslit?.let { tr ->
                                                                val colors = colorScheme
                                                                val qalqalahTint = if (config.qalqalahDotEnabled) {
                                                                    Color(config.colorVisionMode.palette(isDark).qalqalahArgb)
                                                                } else {
                                                                    null
                                                                }
                                                                val formatted = remember(tr, config.transliterationStyle, qalqalahTint, colors) {
                                                                    buildTranslationAnnotatedString(
                                                                        text = tr,
                                                                        slug = config.transliterationStyle.translationSlug,
                                                                        colorScheme = colors,
                                                                        actions = null,
                                                                        qalqalahColor = qalqalahTint,
                                                                    )
                                                                }
                                                                Text(
                                                                    text = formatted,
                                                                    style = typography.bodyMedium,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    color = colorScheme.onSurface,
                                                                )
                                                            }
                                                            spotlightRuleHint?.let { ruleHint ->
                                                                Text(
                                                                    text = ruleHint,
                                                                    style = typography.bodySmall,
                                                                    color = colorScheme.onSurfaceVariant,
                                                                )
                                                            }
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                chunkAudioPlayer.stop()
                                                                tappedChunk = null
                                                                tappedChunkTranslit = null
                                                                spotlightAudioError = false
                                                            },
                                                            modifier = Modifier.size(30.dp),
                                                        ) {
                                                            Icon(
                                                                painter = painterResource(Res.drawable.dr_icon_close),
                                                                contentDescription = stringResource(Res.string.guided_dismiss_hint),
                                                                tint = colorScheme.onSurfaceVariant,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (spotlightAudioError) {
                                            MissingResourceBanner(
                                                message = stringResource(Res.string.guided_audio_unavailable_short),
                                                primaryActionLabel = stringResource(Res.string.remedy_download_audio),
                                                primaryActionIcon = Res.drawable.dr_icon_download,
                                                onPrimaryAction = {
                                                    chunkAudioPlayer.stop()
                                                    spotlightAudioError = false
                                                    onClose()
                                                    Platform.navigator.navigate(
                                                        SettingRoutes.screen(SettingRoutes.RECITATION_DOWNLOAD)
                                                    )
                                                },
                                                secondaryActionLabel = tappedChunk?.let { stringResource(Res.string.strLabelRetry) },
                                                onSecondaryAction = tappedChunk?.let { chunk ->
                                                    {
                                                        spotlightAudioError = false
                                                        scope.launch {
                                                            val startWord = chunk.words.firstOrNull()?.wordIndexInAyah ?: 0
                                                            val endWord = chunk.words.lastOrNull()?.wordIndexInAyah ?: startWord
                                                            val started = chunkAudioPlayer.playChunk(
                                                                chunkId = chunk.id,
                                                                surahNo = chunk.surahNo,
                                                                ayahNo = chunk.ayahNo,
                                                                startWordIdx = startWord,
                                                                endWordIdx = endWord,
                                                                totalWordsInAyah = data.totalWords,
                                                                settings = controller.state.value.settings,
                                                                toggleIfSame = false,
                                                            )
                                                            if (!started) spotlightAudioError = true
                                                        }
                                                    }
                                                },
                                                onDismiss = { spotlightAudioError = false },
                                            )
                                        }

                                        // Transliteration
                                        if (config.transliterationMode != GuidedTransliterationMode.OFF &&
                                            !data.transliterationRaw.isNullOrBlank()
                                        ) {
                                            val colors = colorScheme
                                            val qalqalahTint = if (config.qalqalahDotEnabled) {
                                                Color(config.colorVisionMode.palette(isDark).qalqalahArgb)
                                            } else {
                                                null
                                            }
                                            val formattedTranslit = remember(data.transliterationRaw, config.transliterationStyle, qalqalahTint, colors) {
                                                buildTranslationAnnotatedString(
                                                    text = data.transliterationRaw,
                                                    slug = config.transliterationStyle.translationSlug,
                                                    colorScheme = colors,
                                                    actions = null,
                                                    qalqalahColor = qalqalahTint,
                                                )
                                            }
                                            Text(
                                                text = formattedTranslit,
                                                style = typography.bodyLarge,
                                                color = colorScheme.onBackground.alpha(0.84f),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }

                                        // Translation
                                        if (data.translations.isNotEmpty()) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                data.translations.forEach { translation ->
                                                    val type = typography
                                                    val translColor = colorScheme.onSurfaceVariant
                                                    val tStyle = remember(translation.bookSlug, translationMult, type, translColor) {
                                                        getTranslationTextStyle(
                                                            TranslationTextStyleParams(
                                                                translation.bookSlug,
                                                                type,
                                                                translationMult,
                                                            ),
                                                        ).copy(color = translColor)
                                                    }
                                                    Text(
                                                        text = buildTranslationAnnotatedString(
                                                            translation,
                                                            colorScheme,
                                                            actions = null,
                                                        ),
                                                        style = tStyle,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth(),
                                                    )
                                                }
                                            }
                                        }

                                        if (tappedChunk == null && !isPlaying) {
                                            Text(
                                                text = stringResource(Res.string.guided_spotlight_tap_phrase_hint),
                                                style = typography.labelSmall,
                                                color = colorScheme.onSurfaceVariant.alpha(0.65f),
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Controls Dock (Auto-hides while playing)
                AnimatedVisibility(
                    visible = chromeVisible,
                    enter = fadeIn(tween(220)) + slideInVertically(
                        animationSpec = tween(260),
                        initialOffsetY = { it / 2 },
                    ),
                    exit = fadeOut(tween(180)) + slideOutVertically(
                        animationSpec = tween(220),
                        targetOffsetY = { it / 2 },
                    ),
                ) {
                    GuidedSpotlightBottomControls(
                        isPlaying = isPlaying,
                        isLoading = isLoading,
                        isDark = isDark,
                        controller = controller,
                        reciterName = currentReciterName,
                        speedLabel = appLocale.format("%.1fx", speed),
                        repeatLabel = when {
                            audioOption != AudioOption.ONLY_QURAN -> "1×"
                            repeatCount <= 0 -> stringResource(Res.string.once)
                            repeatCount == 1 -> stringResource(Res.string.twice)
                            else -> stringResource(Res.string.nTimes, repeatCount + 1)
                        },
                        onUserInteraction = { bumpChrome() },
                        onOpenReciter = {
                            bumpChrome()
                            showReciterSheet = true
                        },
                        onOpenSpeed = {
                            bumpChrome()
                            showSpeedSheet = true
                        },
                        onOpenRepeat = {
                            bumpChrome()
                            showRepeatSheet = true
                        },
                        onOpenEndBehaviour = {
                            bumpChrome()
                            showEndBehaviourSheet = true
                        },
                    )
                }
            }
        }
    }

    ReciterSelectorSheet(
        controller = controller,
        isOpen = showReciterSheet,
        onClose = { showReciterSheet = false },
    )

    PlaybackSpeedSheet(
        controller = controller,
        isOpen = showSpeedSheet,
        onClose = { showSpeedSheet = false },
    )

    RepeatOptionsSheet(
        controller = controller,
        isOpen = showRepeatSheet,
        onClose = { showRepeatSheet = false },
    )

    AudioEndBehaviourSheet(
        controller = controller,
        isOpen = showEndBehaviourSheet,
        onClose = { showEndBehaviourSheet = false },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuidedSpotlightArabicStage(
    ayah: GuidedAyah,
    config: GuidedReadingConfig,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
    activeWordIndexInAyah: Int,
    activeChunkIndex: Int,
    tappedChunkId: String?,
    playingPhraseChunkId: String?,
    onChunkTap: (chunkIdx: Int, chunk: GuidedChunk) -> Unit,
) {
    val hasSpotlightFocus = activeChunkIndex >= 0 || tappedChunkId != null

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ayah.chunks.forEachIndexed { chunkIdx, chunk ->
                val isSpotlighted = when {
                    playingPhraseChunkId != null -> chunk.id == playingPhraseChunkId
                    tappedChunkId != null -> chunk.id == tappedChunkId
                    activeChunkIndex >= 0 -> chunkIdx == activeChunkIndex
                    else -> false
                }
                val chunkAlpha by animateFloatAsState(
                    targetValue = if (hasSpotlightFocus && !isSpotlighted) 0.72f else 1f,
                    animationSpec = tween(200),
                    label = "spotlight_chunk_alpha",
                )
                // Keep the active chunk background clean white (light) / subtle dark card (dark)
                // so the crisp per-word sandstone spotlight inside GuidedWordCell pops unmistakably.
                val pillBg = when {
                    tappedChunkId == chunk.id || playingPhraseChunkId == chunk.id ->
                        if (isDark) Color(0xFF2B2926) else Color(0xFFF3EFE6)
                    config.chunkBoxesEnabled ->
                        if (isDark) colorScheme.surfaceContainerHigh.alpha(0.32f) else Color.White
                    else -> Color.Transparent
                }
                val pillBorder = if (isSpotlighted) {
                    BorderStroke(
                        1.1.dp,
                        if (isDark) Color(0xFF78716C).alpha(0.62f) else Color(0xFFA8A29E).alpha(0.68f),
                    )
                } else {
                    null
                }

                Row(
                    modifier = Modifier.alpha(chunkAlpha),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val arabicFontSp = arabicTextStyle.fontSize.value
                    val descentTier = remember(chunk.id, chunk.words) { computeChunkDescentTier(chunk) }
                    val bottomClearance = when (descentTier) {
                        ChunkDescentTier.SHALLOW -> 6.dp
                        ChunkDescentTier.NORMAL -> (6f + arabicFontSp * 0.14f).dp
                        ChunkDescentTier.DEEP -> (6f + arabicFontSp * 0.34f).dp
                    }
                    val pillShape = RoundedCornerShape(14.dp)
                    Box(
                        modifier = Modifier
                            .background(pillBg, pillShape)
                            .then(
                                if (pillBorder != null) Modifier.border(pillBorder, pillShape)
                                else Modifier
                            )
                            .clickable { onChunkTap(chunkIdx, chunk) }
                            .padding(
                                start = if (config.chunkBoxesEnabled || isSpotlighted) 14.dp else 6.dp,
                                end = if (config.chunkBoxesEnabled || isSpotlighted) 14.dp else 6.dp,
                                top = 6.dp,
                                bottom = bottomClearance,
                            ),
                    ) {
                        val arabicFontSizePx = with(LocalDensity.current) { arabicTextStyle.fontSize.toPx() }
                        val isVerseEndFlowCue = chunk.endsVerse && chunk.trailingWaqafDisplay == WaqafDisplayStyle.NO_STOP_FLOW
                        val innerRowVerticalGap = (4f + (arabicFontSp - 28f).coerceAtLeast(0f) * 0.28f).dp
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(innerRowVerticalGap),
                        ) {
                            val waqafInlineModifier = if (chunk.trailingWaqafDisplay == WaqafDisplayStyle.NATIVE_GLYPH) {
                                Modifier.alignByBaseline()
                            } else {
                                Modifier.alignBy { measured ->
                                    measured.measuredHeight / 2 + (arabicFontSizePx * 0.24f).roundToInt()
                                }
                            }
                            chunk.words.forEach { word ->
                                val isWordActive = playingPhraseChunkId == null &&
                                    activeWordIndexInAyah >= 0 &&
                                    word.wordIndexInAyah == activeWordIndexInAyah
                                GuidedWordCell(
                                    word = word,
                                    config = config,
                                    arabicTextStyle = arabicTextStyle,
                                    isDark = isDark,
                                    isInFocusedChunk = isSpotlighted,
                                    isAudioWordActive = isWordActive,
                                    modifier = Modifier.alignByBaseline(),
                                )
                            }
                            if (chunk.trailingWaqafDisplay != WaqafDisplayStyle.NONE && !isVerseEndFlowCue) {
                                WaqafDividerCue(
                                    displayStyle = chunk.trailingWaqafDisplay,
                                    nativeWaqaf = chunk.trailingWaqafNative,
                                    muanaqahIndex = chunk.trailingMuanaqahIndex,
                                    arabicTextStyle = arabicTextStyle,
                                    isDark = isDark,
                                    colorVisionMode = config.colorVisionMode,
                                    modifier = waqafInlineModifier,
                                    onClick = { onChunkTap(chunkIdx, chunk) },
                                )
                            }
                            if (chunk.endsVerse) {
                                val inkColor = colorScheme.onBackground
                                val badgeStyle = remember(arabicTextStyle, inkColor) {
                                    arabicTextStyle.copy(
                                        color = inkColor,
                                        lineHeight = arabicTextStyle.fontSize * 1.55f,
                                        lineHeightStyle = LineHeightStyle(
                                            alignment = LineHeightStyle.Alignment.Center,
                                            trim = LineHeightStyle.Trim.Both,
                                        ),
                                        platformStyle = platformTextStyle(includeFontPadding = false),
                                    )
                                }
                                AyahEndMarker(
                                    ayahNo = chunk.ayahNo,
                                    arabicTextStyle = badgeStyle,
                                    useLatinDigits = config.useLatinVerseNumbers,
                                    modifier = Modifier
                                        .alignByBaseline()
                                        .padding(start = 6.dp),
                                )
                            }
                            if (chunk.hasSajdah && config.waqafLevel != WaqafLevel.STANDARD) {
                                SajdahProstrationBadge(
                                    isDark = isDark,
                                    colorVisionMode = config.colorVisionMode,
                                    arabicFontSp = arabicFontSp,
                                    modifier = Modifier
                                        .alignBy { measured ->
                                            measured.measuredHeight / 2 + (arabicFontSizePx * 0.24f).roundToInt()
                                        }
                                        .padding(start = 6.dp),
                                    onClick = { onChunkTap(chunkIdx, chunk) },
                                )
                            }
                            if (isVerseEndFlowCue) {
                                WaqafDividerCue(
                                    displayStyle = chunk.trailingWaqafDisplay,
                                    nativeWaqaf = chunk.trailingWaqafNative,
                                    muanaqahIndex = chunk.trailingMuanaqahIndex,
                                    arabicTextStyle = arabicTextStyle,
                                    isDark = isDark,
                                    colorVisionMode = config.colorVisionMode,
                                    modifier = waqafInlineModifier,
                                    onClick = { onChunkTap(chunkIdx, chunk) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidedSpotlightBottomControls(
    isPlaying: Boolean,
    isLoading: Boolean,
    isDark: Boolean,
    controller: RecitationController,
    reciterName: String,
    speedLabel: String,
    repeatLabel: String,
    onUserInteraction: () -> Unit,
    onOpenReciter: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenRepeat: () -> Unit,
    onOpenEndBehaviour: () -> Unit,
) {
    val (positionMs, durationMs) = rememberTimestamp(isPlaying, controller)
    var draggingValue by remember { mutableStateOf<Float?>(null) }
    val sliderFraction = draggingValue ?: if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val displayPosMs = draggingValue?.let { (it * durationMs).roundToInt().toLong() } ?: positionMs

    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = if (isDark) colorScheme.surfaceContainerHigh else Color.White,
        border = BorderStroke(
            1.dp,
            if (isDark) colorScheme.outlineVariant.alpha(0.35f) else colorScheme.outlineVariant.alpha(0.6f),
        ),
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(24.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Seek bar + timestamps
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = sliderFraction,
                    onValueChange = { frac ->
                        onUserInteraction()
                        draggingValue = frac
                    },
                    onValueChangeFinished = {
                        draggingValue?.let { frac ->
                            if (durationMs > 0L) {
                                controller.seekTo((frac * durationMs).toLong())
                            }
                        }
                        draggingValue = null
                    },
                    enabled = durationMs > 0L && !isLoading,
                    colors = SliderDefaults.colors(
                        thumbColor = colorScheme.primary,
                        activeTrackColor = colorScheme.primary,
                        inactiveTrackColor = colorScheme.primary.alpha(0.18f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = DateUtils.durationFormatted(displayPosMs),
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = DateUtils.durationFormatted(durationMs),
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Transport controls
            Row(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        onUserInteraction()
                        controller.previousVerse()
                    },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_skip_back),
                        contentDescription = stringResource(Res.string.strLabelPreviousVerse),
                        modifier = Modifier.size(26.dp),
                        tint = colorScheme.onSurface.alpha(0.78f),
                    )
                }

                IconButton(
                    onClick = {
                        onUserInteraction()
                        controller.seekLeft()
                    },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_replay_5),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = colorScheme.onSurface.alpha(0.78f),
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(58.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = CircleShape,
                            ambientColor = colorScheme.primary.copy(alpha = 0.25f),
                            spotColor = colorScheme.primary.copy(alpha = 0.35f),
                        )
                        .clip(CircleShape)
                        .background(colorScheme.primary)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                onUserInteraction()
                                controller.playPause()
                            },
                        ),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(30.dp),
                            strokeWidth = 2.8.dp,
                            color = colorScheme.onPrimary,
                        )
                    } else {
                        Icon(
                            painter = painterResource(if (isPlaying) Res.drawable.ic_pause else Res.drawable.ic_play),
                            contentDescription = stringResource(
                                if (isPlaying) Res.string.strLabelPause else Res.string.strLabelPlay,
                            ),
                            modifier = Modifier.size(28.dp),
                            tint = colorScheme.onPrimary,
                        )
                    }
                }

                IconButton(
                    onClick = {
                        onUserInteraction()
                        controller.seekRight()
                    },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_forward_5),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = colorScheme.onSurface.alpha(0.78f),
                    )
                }

                IconButton(
                    onClick = {
                        onUserInteraction()
                        controller.nextVerse()
                    },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_skip_forward),
                        contentDescription = stringResource(Res.string.strLabelNextVerse),
                        modifier = Modifier.size(26.dp),
                        tint = colorScheme.onSurface.alpha(0.78f),
                    )
                }
            }

            // Quick settings pills (Reciter · Speed · Repeat · End Behavior)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpotlightQuickChip(
                    icon = Res.drawable.ic_mic,
                    label = reciterName.ifBlank { stringResource(Res.string.strTitleSelectReciter) },
                    isDark = isDark,
                    onClick = onOpenReciter,
                    maxWidthDp = 180,
                )
                SpotlightQuickChip(
                    icon = Res.drawable.icon_playback_speed,
                    label = speedLabel,
                    contentDesc = stringResource(Res.string.playbackSpeed),
                    isDark = isDark,
                    onClick = onOpenSpeed,
                )
                SpotlightQuickChip(
                    icon = Res.drawable.ic_repeat,
                    label = repeatLabel,
                    contentDesc = stringResource(Res.string.playbackCount),
                    isDark = isDark,
                    onClick = onOpenRepeat,
                )
                SpotlightQuickChip(
                    icon = Res.drawable.dr_icon_settings,
                    label = null,
                    contentDesc = stringResource(Res.string.whenChapterEnds),
                    isDark = isDark,
                    onClick = onOpenEndBehaviour,
                )
            }
        }
    }
}

@Composable
private fun SpotlightQuickChip(
    icon: DrawableResource,
    label: String?,
    isDark: Boolean,
    onClick: () -> Unit,
    contentDesc: String? = label,
    maxWidthDp: Int = 140,
) {
    Surface(
        shape = CircleShape,
        color = if (isDark) colorScheme.surfaceContainerHighest else Color(0xFFF3F2EE),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (label != null) 11.dp else 9.dp,
                vertical = 7.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = contentDesc,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
            )
            if (label != null) {
                Text(
                    text = label,
                    style = typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = maxWidthDp.dp),
                )
            }
        }
    }
}
