package com.quranapp.android.components.reader.guided

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.player.dialogs.ReciterSelectorSheet
import com.quranapp.android.components.player.rememberCurrentReciterNameForAudioOption
import com.quranapp.android.components.player.rememberTimestamp
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.copiedToClipboard
import com.quranapp.android.generated.resources.dr_icon_close
import com.quranapp.android.generated.resources.expandedPlayerModeSpotlight
import com.quranapp.android.generated.resources.guided_copy_chunk
import com.quranapp.android.generated.resources.guided_dismiss_hint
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
import com.quranapp.android.generated.resources.guided_pacer_practice_chunk
import com.quranapp.android.generated.resources.guided_pacer_stop_practice
import com.quranapp.android.generated.resources.guided_pause_verse
import com.quranapp.android.generated.resources.guided_play_chunk
import com.quranapp.android.generated.resources.guided_play_chunk_short
import com.quranapp.android.generated.resources.guided_play_verse
import com.quranapp.android.generated.resources.guided_play_verse_short
import com.quranapp.android.generated.resources.guided_spotlight_open
import com.quranapp.android.generated.resources.guided_stop_chunk
import com.quranapp.android.generated.resources.ic_bookmark
import com.quranapp.android.generated.resources.ic_bookmark_added
import com.quranapp.android.generated.resources.ic_expand
import com.quranapp.android.generated.resources.ic_lock_keyhole_closed
import com.quranapp.android.generated.resources.ic_lock_open
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.generated.resources.ic_recitation_flag
import com.quranapp.android.generated.resources.ic_recitation_flag_filled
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
import com.quranapp.android.reader.guided.GuidedColorVisionMode
import com.quranapp.android.reader.guided.PacerStep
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
    effectivePacerSpeed: Float,
    pacerTickSoundEnabled: Boolean,
    currentPacerStep: PacerStep?,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode,
    useLatinDigits: Boolean,
    isHintVerseBookmarked: Boolean = false,
    isHintVerseLastRecitation: Boolean = false,
    onTopMeasured: (Float) -> Unit,
    onBookmarkHintVerse: (ChapterVersePair) -> Unit = {},
    onSetLastRecitationVerse: (ChapterVersePair) -> Unit = {},
    onTogglePracticeChunk: (String) -> Unit,
    onSetPacerSpeed: (Float) -> Unit,
    onTogglePacerTick: () -> Unit,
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
    val cardBorder = if (isDark) {
        colorScheme.primary.alpha(0.32f)
    } else {
        colorScheme.outlineVariant.alpha(0.75f)
    }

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
                GuidedDockFocusInfoSection(
                    hint = hint,
                    isPracticingThisHint = practicingChunkId == hint.chunkId,
                    effectivePacerSpeed = effectivePacerSpeed,
                    pacerTickSoundEnabled = pacerTickSoundEnabled,
                    currentPacerStep = currentPacerStep,
                    isDark = isDark,
                    colorVisionMode = colorVisionMode,
                    useLatinDigits = useLatinDigits,
                    isVerseBookmarked = isHintVerseBookmarked,
                    isVerseLastRecitation = isHintVerseLastRecitation,
                    onBookmarkVerse = { onBookmarkHintVerse(hint.verse) },
                    onSetLastRecitation = { onSetLastRecitationVerse(hint.verse) },
                    onTogglePractice = { onTogglePracticeChunk(hint.chunkId) },
                    onSetPacerSpeed = onSetPacerSpeed,
                    onTogglePacerTick = onTogglePacerTick,
                    onDismissHint = onDismissHint,
                )
            }

            // 2. Unified Audio Action / Playback section
            // When a chunk is focused and verse audio is NOT actively playing, always show the
            // explicit chunk action row (`▶ Phrase` primary + `▶ Verse` secondary) so a stale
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
                HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))
                GuidedDockIdleActionRow(
                    hint = hint,
                    isPlayingThisChunk = chunkAudioPlayer.activeChunkId == hint.chunkId &&
                        (chunkAudioPlayer.isPlaying || chunkAudioPlayer.isLoading),
                    isLoadingThisChunk = chunkAudioPlayer.activeChunkId == hint.chunkId &&
                        chunkAudioPlayer.isLoading,
                    isPlayingThisHintVerse = isVersePlaying &&
                        playingVerse.chapterNo == hint.verse.chapterNo &&
                        playingVerse.verseNo == hint.verse.verseNo,
                    isDark = isDark,
                    onPlayPhrase = { onPlayPhrase(hint) },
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

@Composable
private fun GuidedDockFocusInfoSection(
    hint: ChunkHintBanner,
    isPracticingThisHint: Boolean,
    effectivePacerSpeed: Float,
    pacerTickSoundEnabled: Boolean,
    currentPacerStep: PacerStep?,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode,
    useLatinDigits: Boolean,
    isVerseBookmarked: Boolean,
    isVerseLastRecitation: Boolean,
    onBookmarkVerse: () -> Unit,
    onSetLastRecitation: () -> Unit,
    onTogglePractice: () -> Unit,
    onSetPacerSpeed: (Float) -> Unit,
    onTogglePacerTick: () -> Unit,
    onDismissHint: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Top utility bar: verse reference on the left + compact action icons on the right so
        // the transliteration, translation, and tajweed notes below get the full card width.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = CircleShape,
                color = colorScheme.surfaceVariant.alpha(if (isDark) 0.55f else 0.70f),
            ) {
                Text(
                    text = "${hint.verse.chapterNo}:${hint.verse.verseNo}",
                    style = typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }

            // Compact utility actions (Last Recitation · Bookmark · Copy · Beat Pacer · Close Focus)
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
                        .size(32.dp)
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
                        .size(32.dp)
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

                val copyChunkDesc = stringResource(Res.string.guided_copy_chunk)
                val copiedMsg = stringResource(Res.string.copiedToClipboard)
                IconButton(
                    onClick = {
                        val textToCopy = "${hint.verse.chapterNo}:${hint.verse.verseNo} ${hint.chunkArabic}"
                        Platform.system.clipboardManager.copy(textToCopy, label = copyChunkDesc)
                        Platform.messages.showClipboard(copiedMsg)
                    },
                    modifier = Modifier
                        .size(32.dp)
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
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPracticingThisHint) colorScheme.primary.alpha(if (isDark) 0.22f else 0.12f)
                            else Color.Transparent
                        )
                        .semantics { contentDescription = practicePacerDesc },
                ) {
                    BeatPacerIcon(
                        tint = if (isPracticingThisHint) colorScheme.primary else colorScheme.onSurfaceVariant,
                        size = 17.dp,
                    )
                }

                IconButton(
                    onClick = onDismissHint,
                    modifier = Modifier.size(32.dp),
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

            val lessonId = hint.relatedLessonId
            val lessonTitle = hint.relatedLessonTitle
            if (lessonId != null && lessonTitle != null) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.primary.alpha(if (isDark) 0.20f else 0.10f),
                    border = BorderStroke(
                        0.8.dp,
                        colorScheme.primary.alpha(if (isDark) 0.40f else 0.26f),
                    ),
                    modifier = Modifier
                        .padding(top = 4.dp)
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

            if (isPracticingThisHint) {
                ChunkPracticePacerStrip(
                    speed = effectivePacerSpeed,
                    tickSoundEnabled = pacerTickSoundEnabled,
                    currentStep = currentPacerStep,
                    isDark = isDark,
                    colorVisionMode = colorVisionMode,
                    useLatinDigits = useLatinDigits,
                    onSetSpeed = onSetPacerSpeed,
                    onToggleTickSound = onTogglePacerTick,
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
        modifier = modifier.fillMaxWidth(),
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
private fun GuidedDockIdleActionRow(
    hint: ChunkHintBanner,
    isPlayingThisChunk: Boolean,
    isLoadingThisChunk: Boolean,
    isPlayingThisHintVerse: Boolean,
    isDark: Boolean,
    onPlayPhrase: () -> Unit,
    onPlayVerse: () -> Unit,
    onOpenSpotlight: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Primary: Play Phrase (filled primary button so tapping Play in chunk info always plays the chunk)
        DockActionPill(
            isPrimaryHighlighted = true,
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
