package com.quranapp.android.components.reader.guided

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.player.dialogs.ReciterSelectorSheet
import com.quranapp.android.components.player.rememberCurrentReciterNameForAudioOption
import com.quranapp.android.components.player.rememberTimestamp
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.components.common.MissingResourceBanner
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_download
import com.quranapp.android.generated.resources.dr_icon_mic
import com.quranapp.android.generated.resources.guided_echo_audio_unavailable
import com.quranapp.android.generated.resources.guided_echo_no_word_timings
import com.quranapp.android.generated.resources.remedy_download_audio
import com.quranapp.android.generated.resources.remedy_switch_reciter
import com.quranapp.android.generated.resources.strLabelRetry
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.generated.resources.copiedToClipboard
import com.quranapp.android.generated.resources.dr_icon_chevron_left
import com.quranapp.android.generated.resources.dr_icon_chevron_right
import com.quranapp.android.generated.resources.dr_icon_close
import com.quranapp.android.generated.resources.expandedPlayerModeSpotlight
import com.quranapp.android.generated.resources.guided_copy_chunk
import com.quranapp.android.generated.resources.guided_dismiss_hint
import com.quranapp.android.generated.resources.guided_echo_short
import com.quranapp.android.generated.resources.guided_echo_start
import com.quranapp.android.generated.resources.guided_echo_stop
import com.quranapp.android.generated.resources.guided_ibtida_close
import com.quranapp.android.generated.resources.guided_ibtida_jump
import com.quranapp.android.generated.resources.guided_ibtida_label
import com.quranapp.android.generated.resources.guided_ibtida_safe_here
import com.quranapp.android.generated.resources.guided_ibtida_toggle
import com.quranapp.android.generated.resources.guided_learn_rule
import com.quranapp.android.generated.resources.guided_legend_std_jim_desc
import com.quranapp.android.generated.resources.guided_legend_std_jim_title
import com.quranapp.android.generated.resources.guided_legend_std_la_desc
import com.quranapp.android.generated.resources.guided_legend_std_la_title
import com.quranapp.android.generated.resources.guided_legend_std_mim_desc
import com.quranapp.android.generated.resources.guided_legend_std_mim_title
import com.quranapp.android.generated.resources.guided_legend_std_muanaqah_desc
import com.quranapp.android.generated.resources.guided_legend_std_muanaqah_title
import com.quranapp.android.generated.resources.guided_legend_std_qila_desc
import com.quranapp.android.generated.resources.guided_legend_std_qila_title
import com.quranapp.android.generated.resources.guided_legend_std_saktah_desc
import com.quranapp.android.generated.resources.guided_legend_std_saktah_title
import com.quranapp.android.generated.resources.guided_legend_std_shila_desc
import com.quranapp.android.generated.resources.guided_legend_std_shila_title
import com.quranapp.android.generated.resources.guided_pacer_next_chunk
import com.quranapp.android.generated.resources.guided_pacer_practice_chunk
import com.quranapp.android.generated.resources.guided_pacer_prev_chunk
import com.quranapp.android.generated.resources.guided_pacer_stop_practice
import com.quranapp.android.generated.resources.guided_pause_verse
import com.quranapp.android.generated.resources.guided_play_chunk
import com.quranapp.android.generated.resources.guided_play_chunk_short
import com.quranapp.android.generated.resources.guided_play_verse
import com.quranapp.android.generated.resources.guided_play_verse_short
import com.quranapp.android.generated.resources.guided_spotlight_open
import com.quranapp.android.generated.resources.guided_stop_chunk
import com.quranapp.android.generated.resources.guided_stop_preview_close
import com.quranapp.android.generated.resources.guided_stop_preview_prompt
import com.quranapp.android.generated.resources.guided_stop_preview_toggle
import com.quranapp.android.generated.resources.guided_surah_header_tafsir
import com.quranapp.android.generated.resources.ic_book_open_text
import com.quranapp.android.generated.resources.ic_bookmark
import com.quranapp.android.generated.resources.ic_bookmark_added
import com.quranapp.android.generated.resources.ic_expand
import com.quranapp.android.generated.resources.ic_lock_keyhole_closed
import com.quranapp.android.generated.resources.ic_lock_open
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.generated.resources.ic_recitation_flag
import com.quranapp.android.generated.resources.ic_recitation_flag_filled
import com.quranapp.android.generated.resources.ic_repeat
import com.quranapp.android.generated.resources.icon_copy
import com.quranapp.android.generated.resources.last_recitation_current_badge
import com.quranapp.android.generated.resources.last_recitation_set_action
import com.quranapp.android.generated.resources.strLabelBookmark
import com.quranapp.android.generated.resources.strLabelPause
import com.quranapp.android.generated.resources.strLabelPlay
import com.quranapp.android.generated.resources.verseSyncOff
import com.quranapp.android.generated.resources.verseSyncOn
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.models.ChapterVersePair
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.RecitationPreferences
import com.quranapp.android.reader.guided.BreathRecoveryGuidance
import com.quranapp.android.reader.guided.EchoPracticePhase
import com.quranapp.android.reader.guided.GuidedColorVisionMode
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedWord
import com.quranapp.android.reader.guided.PacerStep
import com.quranapp.android.reader.guided.StopEndingTreatment
import com.quranapp.android.reader.guided.WaqafMark
import com.quranapp.android.screens.tajweed.TajweedRouteExtras
import com.quranapp.android.theme.alpha
import com.quranapp.android.utils.mediaplayer.AudioOption
import com.quranapp.android.utils.mediaplayer.RecitationController
import com.quranapp.android.utils.mediaplayer.RecitationModelManager
import com.quranapp.android.utils.reader.TranslUtils
import com.quranapp.android.utils.reader.buildTranslationAnnotatedString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

/**
 * Single consolidated bottom dock for Guided Mode that unifies the chunk Focus Info Box
 * and the Verse Audio Player into one calm, adaptive card — preventing two bottom bars
 * from ever stacking or duplicating controls.
 */
@Composable
internal fun GuidedUnifiedBottomDock(
    hint: ChunkHintBanner?,
    showAudioBar: Boolean,
    playingVerse: ChapterVersePair,
    isVersePlaying: Boolean,
    isVerseLoading: Boolean,
    isSyncing: Boolean,
    controller: RecitationController,
    chunkAudioPlayer: GuidedChunkAudioPlayer,
    practicingChunkId: String?,
    echoPracticeChunkId: String? = null,
    echoPracticePhase: EchoPracticePhase = EchoPracticePhase.LISTEN,
    echoAudioErrorReason: ChunkAudioFailureReason? = null,
    onDismissEchoAudioError: () -> Unit = {},
    stopPreviewWordIndex: Int? = null,
    arabicTextStyle: TextStyle,
    config: GuidedReadingConfig,
    isIndonesian: Boolean = false,
    effectivePacerSpeed: Float,
    pacerTickSoundEnabled: Boolean,
    pacerHapticEnabled: Boolean = false,
    supportsPacerHaptics: Boolean = false,
    currentPacerStep: PacerStep?,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode,
    useLatinDigits: Boolean,
    isHintVerseBookmarked: Boolean = false,
    isHintVerseLastRecitation: Boolean = false,
    canStepPrevChunk: Boolean = false,
    canStepNextChunk: Boolean = false,
    onTopMeasured: (Float) -> Unit,
    onStepPrevChunk: () -> Unit = {},
    onStepNextChunk: () -> Unit = {},
    onBookmarkHintVerse: (ChapterVersePair) -> Unit = {},
    onOpenTafsir: (ChapterVersePair) -> Unit = {},
    onSetLastRecitationVerse: (ChapterVersePair) -> Unit = {},
    onTogglePracticeChunk: (String) -> Unit,
    onToggleEchoPractice: (ChunkHintBanner) -> Unit = {},
    onSelectStopPreviewWord: (Int?) -> Unit = {},
    onJumpToBreathRecovery: (String) -> Unit = {},
    onSetPacerSpeed: (Float) -> Unit,
    onTogglePacerTick: () -> Unit,
    onTogglePacerHaptic: () -> Unit = {},
    onPlayPhrase: (ChunkHintBanner) -> Unit,
    onPlayVerseFromHint: (ChunkHintBanner) -> Unit,
    onDismissHint: () -> Unit,
    onDismissAudioDock: () -> Unit,
    onSyncRequest: (Boolean) -> Unit,
    onOpenSpotlight: (ChapterVersePair) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showReciterSheet by rememberSaveable { mutableStateOf(false) }

    val cardShape = RoundedCornerShape(18.dp)
    val cardBg = if (isDark) colorScheme.surfaceContainerHigh else Color.White
    val cardBorder = colorScheme.outlineVariant.alpha(if (isDark) 0.55f else 0.75f)

    val activeAudioVerse = playingVerse.takeIf { it.isValid } ?: hint?.verse ?: ChapterVersePair(1, 1)

    Surface(
        shape = cardShape,
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                onTopMeasured(coords.boundsInRoot().top)
            },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Focus Info section (shown whenever a chunk is focused)
            if (hint != null) {
                val isEchoHere = echoPracticeChunkId == hint.chunkId
                GuidedDockFocusInfoSection(
                    hint = hint,
                    isPracticingThisHint = practicingChunkId == hint.chunkId || isEchoHere,
                    echoPhase = if (isEchoHere) echoPracticePhase else null,
                    stopPreviewWordIndex = stopPreviewWordIndex,
                    arabicTextStyle = arabicTextStyle,
                    config = config,
                    isIndonesian = isIndonesian,
                    effectivePacerSpeed = effectivePacerSpeed,
                    pacerTickSoundEnabled = pacerTickSoundEnabled,
                    pacerHapticEnabled = pacerHapticEnabled,
                    supportsPacerHaptics = supportsPacerHaptics,
                    currentPacerStep = currentPacerStep,
                    isDark = isDark,
                    colorVisionMode = colorVisionMode,
                    useLatinDigits = useLatinDigits,
                    isVerseBookmarked = isHintVerseBookmarked,
                    isVerseLastRecitation = isHintVerseLastRecitation,
                    canStepPrevChunk = canStepPrevChunk,
                    canStepNextChunk = canStepNextChunk,
                    onStepPrevChunk = onStepPrevChunk,
                    onStepNextChunk = onStepNextChunk,
                    onBookmarkVerse = { onBookmarkHintVerse(hint.verse) },
                    onOpenTafsir = { onOpenTafsir(hint.verse) },
                    onSetLastRecitation = { onSetLastRecitationVerse(hint.verse) },
                    onTogglePractice = { onTogglePracticeChunk(hint.chunkId) },
                    onSelectStopPreviewWord = onSelectStopPreviewWord,
                    onJumpToBreathRecovery = onJumpToBreathRecovery,
                    onSetPacerSpeed = onSetPacerSpeed,
                    onTogglePacerTick = onTogglePacerTick,
                    onTogglePacerHaptic = onTogglePacerHaptic,
                    onDismissHint = onDismissHint,
                )
            }

            // 1b. Inline actionable remedy banner when Echo audio is missing / unavailable
            if (hint != null && echoAudioErrorReason != null) {
                val isTimingIssue = echoAudioErrorReason == ChunkAudioFailureReason.NO_WORD_TIMINGS
                MissingResourceBanner(
                    message = stringResource(
                        if (isTimingIssue) Res.string.guided_echo_no_word_timings
                        else Res.string.guided_echo_audio_unavailable,
                    ),
                    primaryActionLabel = stringResource(
                        if (isTimingIssue) Res.string.remedy_switch_reciter
                        else Res.string.remedy_download_audio,
                    ),
                    primaryActionIcon = if (isTimingIssue) {
                        Res.drawable.dr_icon_mic
                    } else {
                        Res.drawable.dr_icon_download
                    },
                    onPrimaryAction = {
                        onDismissEchoAudioError()
                        if (isTimingIssue) {
                            showReciterSheet = true
                        } else {
                            Platform.navigator.navigate(
                                SettingRoutes.screen(SettingRoutes.RECITATION_DOWNLOAD)
                            )
                        }
                    },
                    secondaryActionLabel = stringResource(
                        if (isTimingIssue) Res.string.remedy_download_audio
                        else Res.string.strLabelRetry,
                    ),
                    onSecondaryAction = {
                        onDismissEchoAudioError()
                        if (isTimingIssue) {
                            Platform.navigator.navigate(
                                SettingRoutes.screen(SettingRoutes.RECITATION_DOWNLOAD)
                            )
                        } else {
                            onToggleEchoPractice(hint)
                        }
                    },
                    tertiaryActionLabel = if (isTimingIssue) null else stringResource(Res.string.remedy_switch_reciter),
                    onTertiaryAction = if (isTimingIssue) null else {
                        {
                            onDismissEchoAudioError()
                            showReciterSheet = true
                        }
                    },
                    onDismiss = onDismissEchoAudioError,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }

            // 2. Unified Audio Action / Playback section
            // When a chunk is focused and verse audio is NOT actively playing, always show the
            // explicit chunk action row (`▶ Phrase` primary + `Echo` + `▶ Verse`) so a stale
            // paused verse bar never hijacks Play into starting from the verse start.
            val showActiveVerseBar = showAudioBar && (hint == null || isVersePlaying || isVerseLoading)
            if (showActiveVerseBar) {
                GuidedDockActiveAudioSection(
                    hint = hint,
                    verse = activeAudioVerse,
                    isVersePlaying = isVersePlaying,
                    isVerseLoading = isVerseLoading,
                    isSyncing = isSyncing,
                    controller = controller,
                    chunkAudioPlayer = chunkAudioPlayer,
                    isDark = isDark,
                    onPlayPhrase = onPlayPhrase,
                    onOpenReciter = { showReciterSheet = true },
                    onSyncRequest = onSyncRequest,
                    onOpenSpotlight = { onOpenSpotlight(activeAudioVerse) },
                    onDismissAudio = onDismissAudioDock,
                )
            } else if (hint != null) {
                val isEchoHere = echoPracticeChunkId == hint.chunkId
                HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
                GuidedDockIdleActionRow(
                    hint = hint,
                    isPlayingThisChunk = !isEchoHere && chunkAudioPlayer.activeChunkId == hint.chunkId &&
                        (chunkAudioPlayer.isPlaying || chunkAudioPlayer.isLoading),
                    isLoadingThisChunk = !isEchoHere && chunkAudioPlayer.activeChunkId == hint.chunkId &&
                        chunkAudioPlayer.isLoading,
                    isEchoPracticingThisChunk = isEchoHere,
                    isEchoLoading = isEchoHere && echoPracticePhase == EchoPracticePhase.LISTEN &&
                        chunkAudioPlayer.isLoading,
                    isPlayingThisHintVerse = isVersePlaying &&
                        playingVerse.chapterNo == hint.verse.chapterNo &&
                        playingVerse.verseNo == hint.verse.verseNo,
                    isDark = isDark,
                    onPlayPhrase = { onPlayPhrase(hint) },
                    onToggleEchoPractice = { onToggleEchoPractice(hint) },
                    onPlayVerse = { onPlayVerseFromHint(hint) },
                    onOpenSpotlight = { onOpenSpotlight(hint.verse) },
                )
            }
        }
    }

    ReciterSelectorSheet(
        controller = controller,
        isOpen = showReciterSheet,
        onClose = { showReciterSheet = false },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuidedDockFocusInfoSection(
    hint: ChunkHintBanner,
    isPracticingThisHint: Boolean,
    echoPhase: EchoPracticePhase?,
    stopPreviewWordIndex: Int?,
    arabicTextStyle: TextStyle,
    config: GuidedReadingConfig,
    isIndonesian: Boolean,
    effectivePacerSpeed: Float,
    pacerTickSoundEnabled: Boolean,
    pacerHapticEnabled: Boolean = false,
    supportsPacerHaptics: Boolean = false,
    currentPacerStep: PacerStep?,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode,
    useLatinDigits: Boolean,
    isVerseBookmarked: Boolean,
    isVerseLastRecitation: Boolean,
    canStepPrevChunk: Boolean,
    canStepNextChunk: Boolean,
    onStepPrevChunk: () -> Unit,
    onStepNextChunk: () -> Unit,
    onBookmarkVerse: () -> Unit,
    onOpenTafsir: () -> Unit,
    onSetLastRecitation: () -> Unit,
    onTogglePractice: () -> Unit,
    onSelectStopPreviewWord: (Int?) -> Unit,
    onJumpToBreathRecovery: (String) -> Unit,
    onSetPacerSpeed: (Float) -> Unit,
    onTogglePacerTick: () -> Unit,
    onTogglePacerHaptic: () -> Unit = {},
    onDismissHint: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Top utility bar: RTL chunk stepper + verse reference on the left + compact action icons
        // on the right so transliteration, translation, and tajweed notes below get the full card width.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = onStepNextChunk,
                    enabled = canStepNextChunk,
                    modifier = Modifier.size(26.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_chevron_left),
                        contentDescription = stringResource(Res.string.guided_pacer_next_chunk),
                        tint = colorScheme.onSurfaceVariant.alpha(if (canStepNextChunk) 0.9f else 0.30f),
                        modifier = Modifier.size(16.dp),
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceVariant.alpha(if (isDark) 0.55f else 0.70f),
                ) {
                    val verseColor = colorScheme.onSurface
                    val metaColor = colorScheme.onSurfaceVariant
                    val pillLabel = remember(
                        hint.verse,
                        hint.chunkIndexInAyah,
                        hint.totalChunksInAyah,
                        verseColor,
                        metaColor,
                    ) {
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = verseColor)) {
                                append("${hint.verse.chapterNo}:${hint.verse.verseNo}")
                            }
                            if (hint.totalChunksInAyah > 1) {
                                withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = metaColor.alpha(0.65f))) {
                                    append(" · ")
                                }
                                withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = metaColor)) {
                                    append("${hint.chunkIndexInAyah}/${hint.totalChunksInAyah}")
                                }
                            }
                        }
                    }
                    Text(
                        text = pillLabel,
                        style = typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }

                IconButton(
                    onClick = onStepPrevChunk,
                    enabled = canStepPrevChunk,
                    modifier = Modifier.size(26.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_chevron_right),
                        contentDescription = stringResource(Res.string.guided_pacer_prev_chunk),
                        tint = colorScheme.onSurfaceVariant.alpha(if (canStepPrevChunk) 0.9f else 0.30f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Compact utility actions (Last Recitation · Bookmark · Tafsir · Copy · Beat Pacer · Close Focus)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val flagDesc = stringResource(
                    if (isVerseLastRecitation) Res.string.last_recitation_current_badge
                    else Res.string.last_recitation_set_action,
                )
                IconButton(
                    onClick = onSetLastRecitation,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (isVerseLastRecitation) colorScheme.primary.alpha(if (isDark) 0.22f else 0.12f)
                            else Color.Transparent
                        )
                        .semantics { contentDescription = flagDesc },
                ) {
                    Icon(
                        painter = painterResource(
                            if (isVerseLastRecitation) Res.drawable.ic_recitation_flag_filled
                            else Res.drawable.ic_recitation_flag,
                        ),
                        contentDescription = flagDesc,
                        tint = if (isVerseLastRecitation) colorScheme.primary else colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }

                val bookmarkDesc = stringResource(Res.string.strLabelBookmark)
                IconButton(
                    onClick = onBookmarkVerse,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (isVerseBookmarked) colorScheme.primary.alpha(if (isDark) 0.22f else 0.12f)
                            else Color.Transparent
                        )
                        .semantics { contentDescription = bookmarkDesc },
                ) {
                    Icon(
                        painter = painterResource(
                            if (isVerseBookmarked) Res.drawable.ic_bookmark_added
                            else Res.drawable.ic_bookmark,
                        ),
                        contentDescription = bookmarkDesc,
                        tint = if (isVerseBookmarked) colorScheme.primary else colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }

                val tafsirDesc = stringResource(Res.string.guided_surah_header_tafsir)
                IconButton(
                    onClick = onOpenTafsir,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = tafsirDesc },
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_book_open_text),
                        contentDescription = tafsirDesc,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }

                val copyChunkDesc = stringResource(Res.string.guided_copy_chunk)
                val copiedMsg = stringResource(Res.string.copiedToClipboard)
                IconButton(
                    onClick = {
                        val textToCopy = "${hint.verse.chapterNo}:${hint.verse.verseNo} ${hint.chunkArabic}"
                        Platform.system.clipboardManager.copy(textToCopy, label = copyChunkDesc)
                        Platform.messages.showClipboard(copiedMsg)
                    },
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = copyChunkDesc },
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.icon_copy),
                        contentDescription = copyChunkDesc,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }

                val practicePacerDesc = stringResource(
                    if (isPracticingThisHint) Res.string.guided_pacer_stop_practice
                    else Res.string.guided_pacer_practice_chunk,
                )
                IconButton(
                    onClick = onTogglePractice,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPracticingThisHint) colorScheme.primary.alpha(if (isDark) 0.22f else 0.12f)
                            else Color.Transparent
                        )
                        .semantics { contentDescription = practicePacerDesc },
                ) {
                    BeatPacerIcon(
                        tint = if (isPracticingThisHint) colorScheme.primary else colorScheme.onSurfaceVariant,
                        size = 16.dp,
                    )
                }

                IconButton(
                    onClick = onDismissHint,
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            val hintTranslit = hint.transliterationRaw?.takeIf { it.isNotBlank() }
            if (hintTranslit != null) {
                val colors = colorScheme
                val qalqalahTint = Color(colorVisionMode.palette(isDark).qalqalahArgb)
                val formattedHintTranslit = remember(hintTranslit, qalqalahTint, colors) {
                    buildTranslationAnnotatedString(
                        text = hintTranslit,
                        slug = TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION,
                        colorScheme = colors,
                        actions = null,
                        qalqalahColor = qalqalahTint,
                    )
                }
                Text(
                    text = formattedHintTranslit,
                    style = typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                )
            }

            val hintTransl = hint.translationText?.takeIf { it.isNotBlank() }
            if (hintTransl != null) {
                Text(
                    text = "\"$hintTransl\"",
                    style = typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.secondary,
                )
            }

            hint.waqafMark?.let { mark ->
                ChunkWaqafInfoRow(
                    waqafMark = mark,
                    isDark = isDark,
                    colorVisionMode = colorVisionMode,
                    modifier = Modifier.padding(top = 3.dp, bottom = 1.dp),
                )
            }

            Text(
                text = hint.hintText,
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )

            // Secondary utility chips row: Learn Tajweed Rule · Out of breath? (Ibtida') · If I stop here?
            val lessonId = hint.relatedLessonId
            val lessonTitle = hint.relatedLessonTitle
            val breathRecovery = hint.breathRecovery
            var isBreathRecoveryOpen by remember(hint.chunkId) { mutableStateOf(false) }
            val previewableWords = remember(hint.chunk.id, hint.chunk.words) {
                hint.chunk.words.filter { it.stopEnding == StopEndingTreatment.NONE && !it.isVerseEnd }
            }
            val isStopPreviewOpen = stopPreviewWordIndex != null
            if ((lessonId != null && lessonTitle != null) || breathRecovery != null || previewableWords.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (lessonId != null && lessonTitle != null) {
                        Surface(
                            shape = CircleShape,
                            color = colorScheme.primary.alpha(if (isDark) 0.20f else 0.10f),
                            border = BorderStroke(
                                0.8.dp,
                                colorScheme.primary.alpha(if (isDark) 0.40f else 0.26f),
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    Platform.navigator.navigate(
                                        AppRoute.Screen(
                                            AppRoutes.TAJWEED,
                                            mapOf(TajweedRouteExtras.LESSON_ID to lessonId),
                                        )
                                    )
                                },
                        ) {
                            Text(
                                text = stringResource(Res.string.guided_learn_rule, lessonTitle),
                                style = typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    if (breathRecovery != null) {
                        val ibtidaToggleLabel = stringResource(
                            if (isBreathRecoveryOpen) Res.string.guided_ibtida_close
                            else Res.string.guided_ibtida_toggle,
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (isBreathRecoveryOpen) {
                                colorScheme.surfaceVariant.alpha(if (isDark) 0.85f else 0.95f)
                            } else {
                                if (isDark) colorScheme.surfaceContainerHighest else Color(0xFFF5F3EE)
                            },
                            border = BorderStroke(
                                0.8.dp,
                                if (isBreathRecoveryOpen) colorScheme.onSurfaceVariant.alpha(0.45f)
                                else colorScheme.outlineVariant.alpha(0.75f),
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { isBreathRecoveryOpen = !isBreathRecoveryOpen },
                        ) {
                            Text(
                                text = ibtidaToggleLabel,
                                style = typography.labelSmall,
                                fontWeight = if (isBreathRecoveryOpen) FontWeight.SemiBold else FontWeight.Medium,
                                color = colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    if (previewableWords.isNotEmpty()) {
                        val toggleLabel = stringResource(
                            if (isStopPreviewOpen) Res.string.guided_stop_preview_close
                            else Res.string.guided_stop_preview_toggle,
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (isStopPreviewOpen) {
                                colorScheme.surfaceVariant.alpha(if (isDark) 0.85f else 0.95f)
                            } else {
                                if (isDark) colorScheme.surfaceContainerHighest else Color(0xFFF5F3EE)
                            },
                            border = BorderStroke(
                                0.8.dp,
                                if (isStopPreviewOpen) colorScheme.onSurfaceVariant.alpha(0.45f)
                                else colorScheme.outlineVariant.alpha(0.75f),
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    if (isStopPreviewOpen) {
                                        onSelectStopPreviewWord(null)
                                    } else {
                                        onSelectStopPreviewWord(previewableWords.first().wordIndexInAyah)
                                    }
                                },
                        ) {
                            Text(
                                text = toggleLabel,
                                style = typography.labelSmall,
                                fontWeight = if (isStopPreviewOpen) FontWeight.SemiBold else FontWeight.Medium,
                                color = colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            if (isBreathRecoveryOpen && breathRecovery != null) {
                ChunkBreathRecoveryRow(
                    guidance = breathRecovery,
                    arabicFontFamily = arabicTextStyle.fontFamily,
                    isDark = isDark,
                    onJumpToRestart = { onJumpToBreathRecovery(breathRecovery.restartChunkId) },
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            if (isStopPreviewOpen && previewableWords.isNotEmpty()) {
                val selectedWord = previewableWords.firstOrNull { it.wordIndexInAyah == stopPreviewWordIndex }
                    ?: previewableWords.first()
                ChunkEmergencyStopPreviewBox(
                    words = previewableWords,
                    selectedWord = selectedWord,
                    arabicTextStyle = arabicTextStyle,
                    config = config,
                    isDark = isDark,
                    isIndonesian = isIndonesian,
                    onSelectWord = { w -> onSelectStopPreviewWord(w.wordIndexInAyah) },
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            if (isPracticingThisHint) {
                ChunkPracticePacerStrip(
                    speed = effectivePacerSpeed,
                    tickSoundEnabled = pacerTickSoundEnabled,
                    hapticEnabled = pacerHapticEnabled,
                    supportsHaptics = supportsPacerHaptics,
                    currentStep = currentPacerStep,
                    echoPhase = echoPhase,
                    isDark = isDark,
                    colorVisionMode = colorVisionMode,
                    useLatinDigits = useLatinDigits,
                    onSetSpeed = onSetPacerSpeed,
                    onToggleTickSound = onTogglePacerTick,
                    onToggleHaptic = onTogglePacerHaptic,
                )
            }
        }
    }
}

@Composable
private fun ChunkWaqafInfoRow(
    waqafMark: WaqafMark,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode,
    modifier: Modifier = Modifier,
) {
    val palette = colorVisionMode.palette(isDark)
    val pauseColor = Color(palette.pauseArgb)
    val flowColor = Color(palette.flowArgb)

    val titleRes = when (waqafMark) {
        WaqafMark.MANDATORY_MIM -> Res.string.guided_legend_std_mim_title
        WaqafMark.PREFERRED_QILA -> Res.string.guided_legend_std_qila_title
        WaqafMark.JAIZ_JIM -> Res.string.guided_legend_std_jim_title
        WaqafMark.CONTINUE_SILA -> Res.string.guided_legend_std_shila_title
        WaqafMark.NO_STOP_LA -> Res.string.guided_legend_std_la_title
        WaqafMark.MUANAQAH -> Res.string.guided_legend_std_muanaqah_title
        WaqafMark.SAKTAH -> Res.string.guided_legend_std_saktah_title
    }
    val descRes = when (waqafMark) {
        WaqafMark.MANDATORY_MIM -> Res.string.guided_legend_std_mim_desc
        WaqafMark.PREFERRED_QILA -> Res.string.guided_legend_std_qila_desc
        WaqafMark.JAIZ_JIM -> Res.string.guided_legend_std_jim_desc
        WaqafMark.CONTINUE_SILA -> Res.string.guided_legend_std_shila_desc
        WaqafMark.NO_STOP_LA -> Res.string.guided_legend_std_la_desc
        WaqafMark.MUANAQAH -> Res.string.guided_legend_std_muanaqah_desc
        WaqafMark.SAKTAH -> Res.string.guided_legend_std_saktah_desc
    }
    val title = stringResource(titleRes)
    val desc = stringResource(descRes)

    val accentColor = when (waqafMark) {
        WaqafMark.MANDATORY_MIM,
        WaqafMark.PREFERRED_QILA,
        WaqafMark.SAKTAH,
        WaqafMark.MUANAQAH -> pauseColor
        WaqafMark.CONTINUE_SILA,
        WaqafMark.NO_STOP_LA -> flowColor
        WaqafMark.JAIZ_JIM -> colorScheme.onSurface
    }
    val useNeutralSurface = waqafMark == WaqafMark.JAIZ_JIM || waqafMark == WaqafMark.MUANAQAH
    val bgColor = if (useNeutralSurface) {
        colorScheme.surfaceVariant.alpha(if (isDark) 0.50f else 0.55f)
    } else {
        accentColor.alpha(if (isDark) 0.16f else 0.09f)
    }
    val borderColor = if (useNeutralSurface) {
        colorScheme.outlineVariant.alpha(if (isDark) 0.50f else 0.55f)
    } else {
        accentColor.alpha(if (isDark) 0.34f else 0.24f)
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(0.75.dp, borderColor),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            when (waqafMark) {
                WaqafMark.MANDATORY_MIM,
                WaqafMark.PREFERRED_QILA,
                WaqafMark.SAKTAH -> {
                    Canvas(modifier = Modifier.size(width = 9.dp, height = 11.dp)) {
                        val barW = size.width * 0.34f
                        val r = CornerRadius(barW * 0.45f, barW * 0.45f)
                        drawRoundRect(color = pauseColor, topLeft = Offset.Zero, size = Size(barW, size.height), cornerRadius = r)
                        drawRoundRect(color = pauseColor, topLeft = Offset(size.width - barW, 0f), size = Size(barW, size.height), cornerRadius = r)
                    }
                }

                WaqafMark.CONTINUE_SILA,
                WaqafMark.NO_STOP_LA -> {
                    Canvas(modifier = Modifier.size(width = 12.dp, height = 10.dp)) {
                        val stroke = Stroke(width = size.height * 0.19f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val cy = size.height * 0.5f
                        val halfH = size.height * 0.38f
                        val tipW = size.width * 0.36f
                        val p1 = Path().apply {
                            moveTo(size.width * 0.50f, cy - halfH)
                            lineTo(size.width * 0.50f - tipW, cy)
                            lineTo(size.width * 0.50f, cy + halfH)
                        }
                        val p2 = Path().apply {
                            moveTo(size.width * 0.90f, cy - halfH)
                            lineTo(size.width * 0.90f - tipW, cy)
                            lineTo(size.width * 0.90f, cy + halfH)
                        }
                        drawPath(p1, color = flowColor, style = stroke)
                        drawPath(p2, color = flowColor, style = stroke)
                    }
                }

                WaqafMark.JAIZ_JIM -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Canvas(modifier = Modifier.size(width = 7.dp, height = 9.dp)) {
                            val barW = size.width * 0.34f
                            val r = CornerRadius(barW * 0.45f, barW * 0.45f)
                            drawRoundRect(color = pauseColor, topLeft = Offset.Zero, size = Size(barW, size.height), cornerRadius = r)
                            drawRoundRect(color = pauseColor, topLeft = Offset(size.width - barW, 0f), size = Size(barW, size.height), cornerRadius = r)
                        }
                        Text(
                            text = "/",
                            style = typography.labelSmall,
                            color = colorScheme.onSurfaceVariant.alpha(0.65f),
                        )
                        Canvas(modifier = Modifier.size(width = 10.dp, height = 8.dp)) {
                            val stroke = Stroke(width = size.height * 0.20f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            val cy = size.height * 0.5f
                            val halfH = size.height * 0.38f
                            val tipW = size.width * 0.36f
                            val p1 = Path().apply {
                                moveTo(size.width * 0.50f, cy - halfH)
                                lineTo(size.width * 0.50f - tipW, cy)
                                lineTo(size.width * 0.50f, cy + halfH)
                            }
                            val p2 = Path().apply {
                                moveTo(size.width * 0.90f, cy - halfH)
                                lineTo(size.width * 0.90f - tipW, cy)
                                lineTo(size.width * 0.90f, cy + halfH)
                            }
                            drawPath(p1, color = flowColor, style = stroke)
                            drawPath(p2, color = flowColor, style = stroke)
                        }
                    }
                }

                WaqafMark.MUANAQAH -> {
                    Canvas(modifier = Modifier.size(width = 10.dp, height = 9.dp)) {
                        val r = size.height * 0.19f
                        drawCircle(color = pauseColor, radius = r, center = Offset(size.width * 0.50f, size.height * 0.22f))
                        drawCircle(color = pauseColor, radius = r, center = Offset(size.width * 0.22f, size.height * 0.78f))
                        drawCircle(color = pauseColor, radius = r, center = Offset(size.width * 0.78f, size.height * 0.78f))
                    }
                }
            }

            val descColor = colorScheme.onSurfaceVariant
            val waqafSummary = remember(title, desc, accentColor, descColor) {
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = accentColor)) {
                        append(title)
                    }
                    withStyle(SpanStyle(color = descColor)) {
                        append(" — ")
                        append(desc)
                    }
                }
            }
            Text(
                text = waqafSummary,
                style = typography.labelSmall,
            )
        }
    }
}

@Composable
private fun ChunkBreathRecoveryRow(
    guidance: BreathRecoveryGuidance,
    arabicFontFamily: androidx.compose.ui.text.font.FontFamily?,
    isDark: Boolean,
    onJumpToRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (isDark) colorScheme.surfaceVariant.alpha(0.45f) else Color(0xFFF6F4EE)
    val borderColor = colorScheme.outlineVariant.alpha(if (isDark) 0.50f else 0.65f)

    val arabicTopClearance = remember(guidance.restartArabicPreview) {
        adaptiveArabicTopClearance(guidance.restartArabicPreview, 17f)
    }
    val arabicBottomClearance = remember(guidance.restartArabicPreview) {
        adaptiveArabicBottomClearance(guidance.restartArabicPreview, 17f)
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(0.75.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = !guidance.isCurrentChunkSafeStart, onClick = onJumpToRestart),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (guidance.isCurrentChunkSafeStart) {
                        stringResource(Res.string.guided_ibtida_safe_here)
                    } else {
                        stringResource(Res.string.guided_ibtida_label)
                    },
                    style = typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "«${guidance.restartArabicPreview}»",
                    fontFamily = arabicFontFamily,
                    fontSize = 17.sp,
                    lineHeight = 26.sp,
                    overflow = TextOverflow.Visible,
                    color = colorScheme.onSurface,
                    modifier = Modifier.padding(top = arabicTopClearance, bottom = arabicBottomClearance),
                )
            }
            if (!guidance.isCurrentChunkSafeStart) {
                Surface(
                    shape = CircleShape,
                    color = if (isDark) colorScheme.surfaceContainerHighest else Color.White,
                    border = BorderStroke(0.75.dp, borderColor),
                ) {
                    Text(
                        text = stringResource(Res.string.guided_ibtida_jump),
                        style = typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChunkEmergencyStopPreviewBox(
    words: List<GuidedWord>,
    selectedWord: GuidedWord,
    arabicTextStyle: TextStyle,
    config: GuidedReadingConfig,
    isDark: Boolean,
    isIndonesian: Boolean,
    onSelectWord: (GuidedWord) -> Unit,
    modifier: Modifier = Modifier,
) {
    val preview = remember(selectedWord, config) {
        GuidedReadingEngine.analyzeWordAsEmergencyStop(selectedWord, config)
    }
    val previewFontSp = remember(arabicTextStyle) {
        (arabicTextStyle.fontSize.value * 0.82f).coerceIn(20f, 30f)
    }
    val previewStyle = remember(arabicTextStyle, previewFontSp) {
        arabicTextStyle.copy(fontSize = previewFontSp.sp, lineHeight = (previewFontSp * 1.55f).sp)
    }
    val previewTopClearance = remember(preview.stoppedWord.displayText, previewFontSp) {
        adaptiveArabicTopClearance(preview.stoppedWord.displayText, previewFontSp)
    }
    val previewBottomClearance = remember(preview.stoppedWord.displayText, previewFontSp) {
        adaptiveArabicBottomClearance(preview.stoppedWord.displayText, previewFontSp)
    }
    val previewConfig = remember(config) {
        config.copy(
            silentDimAlpha = if (config.silentDimAlpha >= 0.99f) 0.18f else config.silentDimAlpha,
            stopHarakahDimEnabled = true,
            dimTaMarbutahDots = true,
            dimTanwinMadIwad = true,
        )
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isDark) colorScheme.surfaceVariant.alpha(0.45f) else Color(0xFFF6F4EE),
        border = BorderStroke(0.75.dp, colorScheme.outlineVariant.alpha(if (isDark) 0.50f else 0.70f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (words.size > 1) {
                Text(
                    text = stringResource(Res.string.guided_stop_preview_prompt),
                    style = typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.Start),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        words.forEach { w ->
                            val isSelected = w.wordIndexInAyah == selectedWord.wordIndexInAyah
                            val pillShape = RoundedCornerShape(8.dp)
                            val pillBg = if (isSelected) {
                                if (isDark) Color(0xFF2B2926) else Color.White
                            } else {
                                Color.Transparent
                            }
                            val pillBorderColor = if (isSelected) {
                                colorScheme.onSurfaceVariant.alpha(0.55f)
                            } else {
                                colorScheme.outlineVariant.alpha(0.55f)
                            }
                            val wordTopClearance = remember(w.displayText) {
                                adaptiveArabicTopClearance(w.displayText, 18f)
                            }
                            val wordBottomClearance = remember(w.displayText) {
                                adaptiveArabicBottomClearance(w.displayText, 18f)
                            }
                            Box(
                                modifier = Modifier
                                    .background(pillBg, pillShape)
                                    .border(if (isSelected) 1.dp else 0.75.dp, pillBorderColor, pillShape)
                                    .clickable { onSelectWord(w) }
                                    .padding(
                                        start = 10.dp,
                                        end = 10.dp,
                                        top = wordTopClearance,
                                        bottom = wordBottomClearance,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = w.displayText,
                                    fontFamily = arabicTextStyle.fontFamily,
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp,
                                    overflow = TextOverflow.Visible,
                                    color = colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            // Live stopped-word LPMQ preview rendered with exact GuidedWordCell shaping
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val previewCardShape = RoundedCornerShape(8.dp)
                Box(
                    modifier = Modifier
                        .background(
                            if (isDark) colorScheme.surfaceContainerLowest else Color.White,
                            previewCardShape,
                        )
                        .border(
                            0.75.dp,
                            colorScheme.outlineVariant.alpha(0.65f),
                            previewCardShape,
                        )
                        .padding(
                            start = 12.dp,
                            end = 12.dp,
                            top = previewTopClearance,
                            bottom = previewBottomClearance,
                        ),
                ) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides LayoutDirection.Rtl,
                        LocalPacerAnchorRegistry provides null,
                    ) {
                        GuidedWordCell(
                            word = preview.stoppedWord,
                            config = previewConfig,
                            arabicTextStyle = previewStyle,
                            isDark = isDark,
                            wordKey = null,
                        )
                    }
                }
                Text(
                    text = preview.localizedSummary(isIndonesian),
                    style = typography.labelSmall,
                    color = colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun GuidedDockIdleActionRow(
    hint: ChunkHintBanner,
    isPlayingThisChunk: Boolean,
    isLoadingThisChunk: Boolean,
    isEchoPracticingThisChunk: Boolean,
    isEchoLoading: Boolean,
    isPlayingThisHintVerse: Boolean,
    isDark: Boolean,
    onPlayPhrase: () -> Unit,
    onToggleEchoPractice: () -> Unit,
    onPlayVerse: () -> Unit,
    onOpenSpotlight: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Primary: Play Phrase (filled primary button so tapping Play in chunk info always plays the chunk)
        DockActionPill(
            isPrimaryHighlighted = !isEchoPracticingThisChunk,
            isActiveTint = true,
            isLoading = isLoadingThisChunk,
            icon = if (isPlayingThisChunk) Res.drawable.ic_pause else Res.drawable.ic_play,
            label = stringResource(Res.string.guided_play_chunk_short),
            contentDescription = stringResource(
                if (isPlayingThisChunk) Res.string.guided_stop_chunk else Res.string.guided_play_chunk,
            ),
            isDark = isDark,
            onClick = onPlayPhrase,
        )

        // Echo Practice ("Listen -> Your turn" loop)
        DockActionPill(
            isPrimaryHighlighted = isEchoPracticingThisChunk,
            isActiveTint = isEchoPracticingThisChunk,
            isLoading = isEchoLoading,
            icon = if (isEchoPracticingThisChunk) Res.drawable.ic_pause else Res.drawable.ic_repeat,
            label = stringResource(Res.string.guided_echo_short),
            contentDescription = stringResource(
                if (isEchoPracticingThisChunk) Res.string.guided_echo_stop else Res.string.guided_echo_start,
            ),
            isDark = isDark,
            onClick = onToggleEchoPractice,
        )

        // Secondary: Play Verse
        DockActionPill(
            isPrimaryHighlighted = false,
            isActiveTint = isPlayingThisHintVerse,
            isLoading = false,
            icon = if (isPlayingThisHintVerse) Res.drawable.ic_pause else Res.drawable.ic_play,
            label = stringResource(Res.string.guided_play_verse_short),
            contentDescription = stringResource(
                if (isPlayingThisHintVerse) Res.string.guided_pause_verse else Res.string.guided_play_verse,
            ),
            isDark = isDark,
            onClick = onPlayVerse,
        )

        Spacer(modifier = Modifier.weight(1f))

        // Spotlight shortcut
        DockActionPill(
            isPrimaryHighlighted = false,
            isActiveTint = false,
            isLoading = false,
            icon = Res.drawable.ic_expand,
            label = stringResource(Res.string.expandedPlayerModeSpotlight),
            contentDescription = stringResource(Res.string.guided_spotlight_open),
            isDark = isDark,
            onClick = onOpenSpotlight,
        )
    }
}

@Composable
private fun GuidedDockActiveAudioSection(
    hint: ChunkHintBanner?,
    verse: ChapterVersePair,
    isVersePlaying: Boolean,
    isVerseLoading: Boolean,
    isSyncing: Boolean,
    controller: RecitationController,
    chunkAudioPlayer: GuidedChunkAudioPlayer,
    isDark: Boolean,
    onPlayPhrase: (ChunkHintBanner) -> Unit,
    onOpenReciter: () -> Unit,
    onSyncRequest: (Boolean) -> Unit,
    onOpenSpotlight: () -> Unit,
    onDismissAudio: () -> Unit,
) {
    val appLocale = LocalAppLocale.current
    val reciterName = RecitationModelManager.rememberCurrentReciterNameForAudioOption()
    val speed = RecitationPreferences.observeSpeed()
    val repeatCount = RecitationPreferences.observeRepeatCount()
    val audioOption = RecitationPreferences.observeAudioOption()
    val (positionMs, durationMs) = rememberTimestamp(isVersePlaying, controller)
    val progress = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val chapterName by produceState(initialValue = "", verse.chapterNo) {
        value = withContext(Dispatchers.IO) {
            DatabaseProvider.getQuranRepository().getChapterName(verse.chapterNo)
        }
    }

    val metaSuffix = buildString {
        if (abs(speed - 1f) > 0.05f) {
            append(" · ")
            append(appLocale.format("%.1fx", speed))
        }
        if (audioOption == AudioOption.ONLY_QURAN && repeatCount > 0) {
            append(" · ")
            append("${repeatCount + 1}×")
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp),
            color = colorScheme.primary,
            trackColor = colorScheme.primary.alpha(if (isDark) 0.18f else 0.12f),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Left: Verse + Reciter info (tapping switches reciter)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenReciter)
                    .padding(vertical = 2.dp),
            ) {
                Text(
                    text = if (chapterName.isNotBlank()) {
                        "$chapterName · ${verse.chapterNo}:${verse.verseNo}"
                    } else {
                        "${verse.chapterNo}:${verse.verseNo}"
                    },
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (reciterName.isNotBlank() || metaSuffix.isNotEmpty()) {
                    Text(
                        text = "$reciterName$metaSuffix",
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // If a chunk is focused, keep 1-tap Phrase replay right beside verse playback
            if (hint != null) {
                val isPlayingThisChunk = chunkAudioPlayer.activeChunkId == hint.chunkId &&
                    (chunkAudioPlayer.isPlaying || chunkAudioPlayer.isLoading)
                val isLoadingThisChunk = chunkAudioPlayer.activeChunkId == hint.chunkId &&
                    chunkAudioPlayer.isLoading
                DockActionPill(
                    isPrimaryHighlighted = isPlayingThisChunk,
                    isActiveTint = true,
                    isLoading = isLoadingThisChunk,
                    icon = if (isPlayingThisChunk) Res.drawable.ic_pause else Res.drawable.ic_play,
                    label = stringResource(Res.string.guided_play_chunk_short),
                    contentDescription = stringResource(
                        if (isPlayingThisChunk) Res.string.guided_stop_chunk else Res.string.guided_play_chunk,
                    ),
                    isDark = isDark,
                    onClick = { onPlayPhrase(hint) },
                )
            }

            // Spotlight button (1-tap into Guided Audio Spotlight)
            Surface(
                shape = CircleShape,
                color = if (isDark) colorScheme.surfaceContainerHighest else Color(0xFFF5F3EE),
                border = BorderStroke(0.8.dp, colorScheme.outlineVariant.alpha(0.7f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onOpenSpotlight),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_expand),
                        contentDescription = stringResource(Res.string.guided_spotlight_open),
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    if (hint == null) {
                        Text(
                            text = stringResource(Res.string.expandedPlayerModeSpotlight),
                            style = typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurface,
                        )
                    }
                }
            }

            // Auto-follow sync toggle
            IconButton(
                onClick = { onSyncRequest(false) },
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    painter = painterResource(
                        if (isSyncing) Res.drawable.ic_lock_keyhole_closed else Res.drawable.ic_lock_open,
                    ),
                    contentDescription = stringResource(
                        if (isSyncing) Res.string.verseSyncOn else Res.string.verseSyncOff,
                    ),
                    tint = if (isSyncing) colorScheme.primary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(17.dp),
                )
            }

            // Primary Play / Pause button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        ambientColor = colorScheme.primary.copy(alpha = 0.22f),
                        spotColor = colorScheme.primary.copy(alpha = 0.30f),
                    )
                    .clip(CircleShape)
                    .background(colorScheme.primary)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (!isVersePlaying && chunkAudioPlayer.isPlaying) {
                                chunkAudioPlayer.stop()
                            }
                            controller.playPause()
                        },
                    ),
            ) {
                if (isVerseLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.4.dp,
                        color = colorScheme.onPrimary,
                    )
                } else {
                    Icon(
                        painter = painterResource(if (isVersePlaying) Res.drawable.ic_pause else Res.drawable.ic_play),
                        contentDescription = stringResource(
                            if (isVersePlaying) Res.string.strLabelPause else Res.string.strLabelPlay,
                        ),
                        tint = colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Dismiss audio dock cleanly when no chunk hint header has a close button
            if (hint == null) {
                IconButton(
                    onClick = onDismissAudio,
                    modifier = Modifier.size(30.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_close),
                        contentDescription = stringResource(Res.string.guided_dismiss_hint),
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DockActionPill(
    isPrimaryHighlighted: Boolean,
    isActiveTint: Boolean,
    isLoading: Boolean,
    icon: org.jetbrains.compose.resources.DrawableResource,
    label: String,
    contentDescription: String,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val bg = when {
        isPrimaryHighlighted -> colorScheme.primary
        isActiveTint -> colorScheme.primary.alpha(if (isDark) 0.22f else 0.12f)
        isDark -> colorScheme.surfaceContainerHighest
        else -> Color(0xFFF5F3EE)
    }
    val border = when {
        isPrimaryHighlighted -> null
        isActiveTint -> BorderStroke(0.8.dp, colorScheme.primary.alpha(if (isDark) 0.42f else 0.28f))
        else -> BorderStroke(0.8.dp, colorScheme.outlineVariant.alpha(0.72f))
    }
    val fg = when {
        isPrimaryHighlighted -> colorScheme.onPrimary
        isActiveTint -> colorScheme.primary
        else -> colorScheme.onSurfaceVariant
    }

    Surface(
        shape = CircleShape,
        color = bg,
        border = border,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(13.dp),
                    strokeWidth = 1.8.dp,
                    color = fg,
                )
            } else {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = contentDescription,
                    tint = fg,
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = label,
                style = typography.labelSmall,
                fontWeight = if (isPrimaryHighlighted || isActiveTint) FontWeight.SemiBold else FontWeight.Medium,
                color = fg,
            )
        }
    }
}
