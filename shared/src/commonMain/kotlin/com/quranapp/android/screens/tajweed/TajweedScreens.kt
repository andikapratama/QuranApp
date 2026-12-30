package com.quranapp.android.screens.tajweed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.quranapp.android.components.common.BackButton
import com.quranapp.android.components.common.Chip
import com.quranapp.android.components.common.MissingResourceBanner
import com.quranapp.android.generated.resources.dr_icon_download
import com.quranapp.android.generated.resources.remedy_download_audio
import com.quranapp.android.generated.resources.strLabelRetry
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.components.reader.guided.GuidedChunkAudioPlayer
import com.quranapp.android.components.reader.guided.GuidedWordCell
import com.quranapp.android.components.reader.guided.WaqafDividerCue
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.col_graduation
import com.quranapp.android.generated.resources.dr_icon_check
import com.quranapp.android.generated.resources.dr_icon_chevron_left
import com.quranapp.android.generated.resources.dr_icon_chevron_right
import com.quranapp.android.generated.resources.dr_icon_read_quran
import com.quranapp.android.generated.resources.guided_legend_audio_unavailable
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.generated.resources.tajweed_assist_toggle
import com.quranapp.android.generated.resources.tajweed_beginner_tip
import com.quranapp.android.generated.resources.tajweed_cat_quiz_badge
import com.quranapp.android.generated.resources.tajweed_chapter_quiz
import com.quranapp.android.generated.resources.tajweed_continue_learning
import com.quranapp.android.generated.resources.tajweed_filter_all
import com.quranapp.android.generated.resources.tajweed_guided_cues_on
import com.quranapp.android.generated.resources.tajweed_how_to_read
import com.quranapp.android.generated.resources.tajweed_hub_subtitle
import com.quranapp.android.generated.resources.tajweed_hub_title
import com.quranapp.android.generated.resources.tajweed_in_guided_mode
import com.quranapp.android.generated.resources.tajweed_listen_audio
import com.quranapp.android.generated.resources.tajweed_mark_understood
import com.quranapp.android.generated.resources.tajweed_marked_understood
import com.quranapp.android.generated.resources.tajweed_next
import com.quranapp.android.generated.resources.tajweed_open_verse
import com.quranapp.android.generated.resources.tajweed_plain_mushaf_mode
import com.quranapp.android.generated.resources.tajweed_previous
import com.quranapp.android.generated.resources.tajweed_progress_completed
import com.quranapp.android.generated.resources.tajweed_quiz_category
import com.quranapp.android.generated.resources.tajweed_quiz_correct
import com.quranapp.android.generated.resources.tajweed_quiz_empty
import com.quranapp.android.generated.resources.tajweed_quiz_feedback_good
import com.quranapp.android.generated.resources.tajweed_quiz_feedback_great
import com.quranapp.android.generated.resources.tajweed_quiz_feedback_try
import com.quranapp.android.generated.resources.tajweed_quiz_finish
import com.quranapp.android.generated.resources.tajweed_quiz_hide_hint
import com.quranapp.android.generated.resources.tajweed_quiz_next_question
import com.quranapp.android.generated.resources.tajweed_quiz_progress
import com.quranapp.android.generated.resources.tajweed_quiz_question
import com.quranapp.android.generated.resources.tajweed_quiz_random
import com.quranapp.android.generated.resources.tajweed_quiz_random_title
import com.quranapp.android.generated.resources.tajweed_quiz_retry
import com.quranapp.android.generated.resources.tajweed_quiz_score
import com.quranapp.android.generated.resources.tajweed_quiz_show_hint
import com.quranapp.android.generated.resources.tajweed_quiz_study_lesson
import com.quranapp.android.generated.resources.tajweed_quiz_summary_title
import com.quranapp.android.generated.resources.tajweed_quiz_view_score
import com.quranapp.android.generated.resources.tajweed_quiz_wrong
import com.quranapp.android.generated.resources.tajweed_quizzes_done
import com.quranapp.android.generated.resources.tajweed_real_examples
import com.quranapp.android.generated.resources.tajweed_start_learning
import com.quranapp.android.generated.resources.tajweed_stop_audio
import com.quranapp.android.generated.resources.tajweed_subtitle_msi
import com.quranapp.android.generated.resources.tajweed_title
import com.quranapp.android.generated.resources.tajweed_trigger_letters
import com.quranapp.android.generated.resources.tajweed_understood
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.platform.rememberBackInvoker
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedAyah
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.reader.guided.GuidedWord
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.tajweed.TajweedCategory
import com.quranapp.android.tajweed.TajweedCurriculum
import com.quranapp.android.tajweed.TajweedExampleRef
import com.quranapp.android.tajweed.TajweedLesson
import com.quranapp.android.tajweed.TajweedPreferences
import com.quranapp.android.tajweed.TajweedVisualCueType
import com.quranapp.android.tajweed.localized
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import com.quranapp.android.utils.reader.factory.ReaderFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

object TajweedRouteExtras {
    const val LESSON_ID = "lesson_id"
    const val QUIZ_CATEGORY_ID = "quiz_category_id"
    const val START_QUIZ = "start_quiz"
}

private sealed class TajweedDestination {
    data object Hub : TajweedDestination()
    data class LessonDetail(val lessonId: String) : TajweedDestination()
    data class Quiz(val category: TajweedCategory?) : TajweedDestination()
}

@Composable
fun TajweedScreen(
    initialLessonId: String? = null,
    initialQuizCategoryId: String? = null,
    startQuiz: Boolean = false,
) {
    val invokeBack = rememberBackInvoker()

    val rootDestination = remember(initialLessonId, initialQuizCategoryId, startQuiz) {
        when {
            startQuiz -> TajweedDestination.Quiz(TajweedCategory.fromId(initialQuizCategoryId))
            initialLessonId != null && TajweedCurriculum.lessonById(initialLessonId) != null ->
                TajweedDestination.LessonDetail(initialLessonId)
            else -> TajweedDestination.Hub
        }
    }

    var backStack by remember(rootDestination) {
        mutableStateOf(listOf(rootDestination))
    }

    val current = backStack.last()

    fun navigateTo(dest: TajweedDestination) {
        backStack = backStack + dest
    }

    fun replaceTop(dest: TajweedDestination) {
        backStack = backStack.dropLast(1) + dest
    }

    fun popOrExit() {
        if (backStack.size > 1) {
            backStack = backStack.dropLast(1)
        } else {
            invokeBack()
        }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = backStack.size > 1,
    ) {
        popOrExit()
    }

    when (current) {
        is TajweedDestination.Hub -> {
            val isDark = ThemeUtils.observeDarkTheme()
            Scaffold(
                containerColor = if (isDark) colorScheme.background else Color.White,
                topBar = {
                    TajweedSimpleTopBar(
                        title = stringResource(Res.string.tajweed_title),
                        subtitle = stringResource(Res.string.tajweed_subtitle_msi),
                        onBack = ::popOrExit,
                    )
                },
            ) { innerPadding ->
                TajweedHubContent(
                    listState = rememberLazyListState(),
                    contentTopPadding = 16.dp,
                    bottomBarInset = 24.dp + innerPadding.calculateBottomPadding(),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding.withoutBottom()),
                    onOpenLesson = { lessonId ->
                        navigateTo(TajweedDestination.LessonDetail(lessonId))
                    },
                    onStartQuiz = { category ->
                        navigateTo(TajweedDestination.Quiz(category))
                    },
                )
            }
        }

        is TajweedDestination.LessonDetail -> {
            val isIndonesian = LocalAppLocale.current.language.let { it == "id" || it == "in" }
            val rawLesson = TajweedCurriculum.lessonById(current.lessonId) ?: TajweedCurriculum.lessons.first()
            val lesson = remember(rawLesson.id, isIndonesian) { rawLesson.localized(isIndonesian) }
            TajweedLessonDetailScreen(
                lesson = lesson,
                isIndonesian = isIndonesian,
                onBack = ::popOrExit,
                onNavigateLesson = { nextId -> replaceTop(TajweedDestination.LessonDetail(nextId)) },
                onStartCategoryQuiz = { cat -> navigateTo(TajweedDestination.Quiz(cat)) },
            )
        }

        is TajweedDestination.Quiz -> {
            TajweedQuizScreen(
                category = current.category,
                onBack = ::popOrExit,
                onOpenLesson = { lessonId ->
                    navigateTo(TajweedDestination.LessonDetail(lessonId))
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TajweedSimpleTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    val isDark = ThemeUtils.observeDarkTheme()
    val barColor = if (isDark) colorScheme.surfaceContainer else Color.White
    TopAppBar(
        modifier = Modifier.shadow(if (isDark) 3.dp else 1.dp),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = barColor,
            scrolledContainerColor = barColor,
            navigationIconContentColor = colorScheme.onSurface,
            titleContentColor = colorScheme.onSurface,
        ),
        navigationIcon = {
            BackButton(onClick = onBack)
        },
        title = {
            Column {
                Text(
                    text = title,
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        actions = { actions() },
    )
}

/**
 * Reusable Tajweed learning hub rendered directly inside the homepage's Tajwid tab
 * as well as standalone in ActivityTajweed.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TajweedHubContent(
    listState: LazyListState,
    contentTopPadding: Dp,
    bottomBarInset: Dp,
    nestedScrollConnection: NestedScrollConnection? = null,
    modifier: Modifier = Modifier,
    onOpenLesson: (String) -> Unit = { lessonId ->
        Platform.navigator.navigate(
            AppRoute.Screen(
                AppRoutes.TAJWEED,
                mapOf(TajweedRouteExtras.LESSON_ID to lessonId),
            )
        )
    },
    onStartQuiz: (TajweedCategory?) -> Unit = { category ->
        Platform.navigator.navigate(
            AppRoute.Screen(
                AppRoutes.TAJWEED,
                buildMap {
                    put(TajweedRouteExtras.START_QUIZ, true)
                    category?.let { put(TajweedRouteExtras.QUIZ_CATEGORY_ID, it.id) }
                },
            )
        )
    },
) {
    val completedIds = TajweedPreferences.observeCompletedLessonIds()
    val quizzesDone = TajweedPreferences.observeQuizzesCompleted()
    val isDark = ThemeUtils.observeDarkTheme()
    val isIndonesian = LocalAppLocale.current.language.let { it == "id" || it == "in" }
    val lpmqFontFamily = com.quranapp.android.theme.rememberLpmqFontFamily()

    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCategory = remember(selectedCategoryId) {
        TajweedCategory.fromId(selectedCategoryId)
    }

    val totalLessons = TajweedCurriculum.lessons.size
    val completedCount = remember(completedIds) {
        TajweedCurriculum.lessons.count { it.id in completedIds }
    }
    val progress = if (totalLessons > 0) completedCount.toFloat() / totalLessons else 0f

    val visibleCategories = remember(selectedCategory) {
        if (selectedCategory != null) listOf(selectedCategory) else TajweedCategory.entries
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (nestedScrollConnection != null) {
                        Modifier.nestedScroll(nestedScrollConnection)
                    } else Modifier
                ),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentTopPadding,
                bottom = bottomBarInset + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // --- Progress & Quick Quiz Hero Card ---
            item(key = "tajweed_hero") {
                Surface(
                    shape = shapes.large,
                    color = colorScheme.primaryContainer.alpha(0.55f),
                    border = BorderStroke(1.dp, colorScheme.primary.alpha(0.22f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = shapes.medium,
                                color = colorScheme.primary,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(Res.drawable.col_graduation),
                                        contentDescription = null,
                                        tint = colorScheme.onPrimary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(Res.string.tajweed_hub_title),
                                    style = typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(Res.string.tajweed_hub_subtitle),
                                    style = typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(
                                        Res.string.tajweed_progress_completed,
                                        completedCount,
                                        totalLessons,
                                    ),
                                    style = typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.primary,
                                )
                                if (quizzesDone > 0) {
                                    Text(
                                        text = stringResource(Res.string.tajweed_quizzes_done, quizzesDone),
                                        style = typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = colorScheme.primary,
                                trackColor = colorScheme.surface.alpha(0.75f),
                                gapSize = 0.dp,
                                drawStopIndicator = {},
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onStartQuiz(selectedCategory) },
                                modifier = Modifier.weight(1f),
                                shape = shapes.medium,
                            ) {
                                Text(
                                    text = if (selectedCategory == null) {
                                        stringResource(Res.string.tajweed_quiz_random)
                                    } else {
                                        stringResource(
                                            Res.string.tajweed_quiz_category,
                                            selectedCategory.localizedShortTitle(isIndonesian),
                                        )
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            val nextUnlearned = remember(completedIds) {
                                TajweedCurriculum.lessons.firstOrNull { it.id !in completedIds }
                                    ?: TajweedCurriculum.lessons.first()
                            }
                            OutlinedButton(
                                onClick = { onOpenLesson(nextUnlearned.id) },
                                shape = shapes.medium,
                            ) {
                                Text(
                                    text = stringResource(
                                        if (completedCount == 0) Res.string.tajweed_start_learning
                                        else Res.string.tajweed_continue_learning,
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // --- Category Filter Chips ---
            item(key = "tajweed_filters") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Chip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategoryId = null },
                        label = {
                            Text(stringResource(Res.string.tajweed_filter_all, TajweedCurriculum.lessons.size))
                        },
                    )
                    TajweedCategory.entries.forEach { category ->
                        Chip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategoryId =
                                    if (selectedCategory == category) null else category.id
                            },
                            label = { Text(category.localizedShortTitle(isIndonesian)) },
                        )
                    }
                }
            }

            // --- Category Sections + Lesson Cards ---
            visibleCategories.forEach { category ->
                val catLessons = TajweedCurriculum.lessonsForCategory(category).map { it.localized(isIndonesian) }
                val catCompleted = catLessons.count { it.id in completedIds }

                item(key = "cat_header_${category.id}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.localizedTitle(isIndonesian),
                                style = typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = category.localizedSubtitle(isIndonesian),
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onStartQuiz(category) },
                        ) {
                            Text(
                                text = stringResource(
                                    Res.string.tajweed_cat_quiz_badge,
                                    catCompleted,
                                    catLessons.size,
                                ),
                                style = typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                if (isWide) {
                    val rows = catLessons.chunked(2)
                    items(rows, key = { row -> "row_${row.first().id}" }) { rowLessons ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowLessons.forEach { lesson ->
                                TajweedLessonCard(
                                    lesson = lesson,
                                    isCompleted = lesson.id in completedIds,
                                    isDark = isDark,
                                    lpmqFontFamily = lpmqFontFamily,
                                    onClick = { onOpenLesson(lesson.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowLessons.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(catLessons, key = { it.id }) { lesson ->
                        TajweedLessonCard(
                            lesson = lesson,
                            isCompleted = lesson.id in completedIds,
                            isDark = isDark,
                            lpmqFontFamily = lpmqFontFamily,
                            onClick = { onOpenLesson(lesson.id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedLessonCard(
    lesson: TajweedLesson,
    isCompleted: Boolean,
    isDark: Boolean,
    lpmqFontFamily: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cueColor = visualCueColor(lesson.visualCue, isDark)

    Surface(
        modifier = modifier,
        shape = shapes.medium,
        color = colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) colorScheme.primary.alpha(0.35f) else colorScheme.outlineVariant.alpha(0.45f),
        ),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    if (isCompleted) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.dr_icon_check),
                                contentDescription = stringResource(Res.string.tajweed_understood),
                                tint = colorScheme.onPrimary,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                    Text(
                        text = lesson.title,
                        style = typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val titleLigatures = arabicFontFeatureSettings(ReaderPreferences.observeArabicLigatureConfig())
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = lesson.arabicTitle,
                        style = TextStyle(
                            fontFamily = lpmqFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                            fontFeatureSettings = titleLigatures,
                        ),
                        color = cueColor,
                        maxLines = 1,
                    )
                }
            }

            Text(
                text = lesson.shortSummary,
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(cueColor),
                    )
                    Text(
                        text = lesson.beatCount ?: lesson.visualCue.legendLabel,
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Icon(
                    painter = painterResource(Res.drawable.dr_icon_chevron_right),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant.alpha(0.65f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TajweedLessonDetailScreen(
    lesson: TajweedLesson,
    isIndonesian: Boolean,
    onBack: () -> Unit,
    onNavigateLesson: (String) -> Unit,
    onStartCategoryQuiz: (TajweedCategory) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val completedIds = TajweedPreferences.observeCompletedLessonIds()
    val isCompleted = lesson.id in completedIds
    val isDark = ThemeUtils.observeDarkTheme()
    val lpmqFontFamily = com.quranapp.android.theme.rememberLpmqFontFamily()
    val cueColor = visualCueColor(lesson.visualCue, isDark)

    var showGuidedHints by rememberSaveable(lesson.id) { mutableStateOf(true) }

    val allLessons = TajweedCurriculum.lessons
    val currentIndex = remember(lesson.id) { allLessons.indexOfFirst { it.id == lesson.id } }
    val prevLesson = remember(currentIndex) { allLessons.getOrNull(currentIndex - 1) }
    val nextLesson = remember(currentIndex) { allLessons.getOrNull(currentIndex + 1) }

    val scrollState = rememberScrollState()
    val sampleAudioPlayer = remember { GuidedChunkAudioPlayer() }
    var audioErrorVisible by remember(lesson.id) { mutableStateOf(false) }
    var lastFailedExample by remember(lesson.id) { mutableStateOf<Triple<String, TajweedExampleRef, Int>?>(null) }

    DisposableEffect(sampleAudioPlayer) {
        onDispose { sampleAudioPlayer.release() }
    }

    LaunchedEffect(lesson.id) {
        sampleAudioPlayer.stop()
        scrollState.scrollTo(0)
    }

    val playExampleAudio: (String, TajweedExampleRef, Int) -> Unit = { sampleId, example, totalWords ->
        audioErrorVisible = false
        lastFailedExample = null
        val isSameActive = sampleAudioPlayer.activeChunkId == sampleId &&
            (sampleAudioPlayer.isPlaying || sampleAudioPlayer.isLoading)
        if (isSameActive) {
            sampleAudioPlayer.stop()
        } else {
            val mainController = Platform.audio.controller
            if (mainController.isPlaying) {
                mainController.pause()
            }
            scope.launch {
                val clampedRange = example.wordRange?.takeIf { totalWords > 0 }?.let { r ->
                    val s = r.first.coerceIn(0, totalWords - 1)
                    val e = r.last.coerceIn(s, totalWords - 1)
                    s..e
                }
                val started = sampleAudioPlayer.playSample(
                    sampleId = sampleId,
                    surahNo = example.surahNo,
                    ayahNo = example.ayahNo,
                    startWordIdx = clampedRange?.first,
                    endWordIdx = clampedRange?.last,
                    totalWordsInAyah = totalWords,
                    settings = mainController.state.value.settings,
                )
                if (!started) {
                    lastFailedExample = Triple(sampleId, example, totalWords)
                    audioErrorVisible = true
                }
            }
        }
    }

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            TajweedSimpleTopBar(
                title = lesson.title,
                subtitle = lesson.category.localizedTitle(isIndonesian),
                onBack = onBack,
                actions = {
                    TextButton(onClick = { onStartCategoryQuiz(lesson.category) }) {
                        Text(
                            text = stringResource(Res.string.tajweed_chapter_quiz),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                color = if (isDark) colorScheme.surfaceContainer else Color.White,
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (prevLesson != null) {
                        OutlinedButton(
                            onClick = { onNavigateLesson(prevLesson.id) },
                            shape = shapes.medium,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.dr_icon_chevron_left),
                                contentDescription = stringResource(Res.string.tajweed_previous),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                TajweedPreferences.toggleLessonCompleted(lesson.id)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = shapes.medium,
                        colors = if (isCompleted) {
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = colorScheme.primaryContainer.alpha(0.65f),
                                contentColor = colorScheme.primary,
                            )
                        } else {
                            ButtonDefaults.outlinedButtonColors()
                        },
                    ) {
                        if (isCompleted) {
                            Icon(
                                painter = painterResource(Res.drawable.dr_icon_check),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = stringResource(
                                if (isCompleted) Res.string.tajweed_marked_understood
                                else Res.string.tajweed_mark_understood,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }

                    if (nextLesson != null) {
                        Button(
                            onClick = { onNavigateLesson(nextLesson.id) },
                            modifier = Modifier.weight(1f),
                            shape = shapes.medium,
                        ) {
                            Text(
                                text = stringResource(Res.string.tajweed_next),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                painter = painterResource(Res.drawable.dr_icon_chevron_right),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        val cardSurface = if (isDark) colorScheme.surfaceContainer else Color.White
        val cardBorder = colorScheme.outlineVariant.alpha(if (isDark) 0.45f else 0.55f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState),
            contentAlignment = Alignment.TopCenter,
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // --- Hero Summary Card ---
            Surface(
                shape = shapes.large,
                color = cardSurface,
                border = BorderStroke(1.dp, cueColor.alpha(0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (lesson.beatCount != null) {
                            Surface(
                                shape = CircleShape,
                                color = cueColor.alpha(0.14f),
                            ) {
                                Text(
                                    text = lesson.beatCount,
                                    style = typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cueColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                        }
                        val detailLigatures = arabicFontFeatureSettings(ReaderPreferences.observeArabicLigatureConfig())
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = lesson.arabicTitle,
                                style = TextStyle(
                                    fontFamily = lpmqFontFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 44.sp,
                                    lineHeightStyle = LineHeightStyle(
                                        alignment = LineHeightStyle.Alignment.Center,
                                        trim = LineHeightStyle.Trim.None,
                                    ),
                                    fontFeatureSettings = detailLigatures,
                                ),
                                color = cueColor,
                            )
                        }
                    }

                    Text(
                        text = lesson.shortSummary,
                        style = typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                    )

                    if (lesson.letters.isNotEmpty()) {
                        HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.4f))
                        Text(
                            text = stringResource(Res.string.tajweed_trigger_letters),
                            style = typography.labelMedium,
                            color = colorScheme.onSurfaceVariant,
                        )
                        val letterBoxBg = if (isDark) colorScheme.surfaceContainerHigh else Color(0xFFF6F7F9)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                lesson.letters.forEach { letter ->
                                    Box(
                                        modifier = Modifier
                                            .background(letterBoxBg, shapes.small)
                                            .border(1.dp, cueColor.alpha(0.28f), shapes.small)
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = letter,
                                            style = TextStyle(
                                                fontFamily = lpmqFontFamily,
                                                fontSize = 20.sp,
                                                lineHeight = 42.sp,
                                                lineHeightStyle = LineHeightStyle(
                                                    alignment = LineHeightStyle.Alignment.Center,
                                                    trim = LineHeightStyle.Trim.None,
                                                ),
                                            ),
                                            color = colorScheme.onSurface,
                                            overflow = TextOverflow.Visible,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- How to Read ---
            Surface(
                shape = shapes.medium,
                color = cardSurface,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.tajweed_how_to_read),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = lesson.howToRead,
                        style = typography.bodyMedium,
                        color = colorScheme.onSurface.alpha(0.88f),
                        lineHeight = 22.sp,
                    )
                }
            }

            // --- Beginner Tip / Common Mistake ---
            if (!lesson.commonMistake.isNullOrBlank()) {
                Surface(
                    shape = shapes.medium,
                    color = colorScheme.secondaryContainer.alpha(0.45f),
                    border = BorderStroke(1.dp, colorScheme.secondary.alpha(0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.tajweed_beginner_tip),
                            style = typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.secondary,
                        )
                        Text(
                            text = lesson.commonMistake,
                            style = typography.bodySmall,
                            color = colorScheme.onSurface,
                            lineHeight = 19.sp,
                        )
                    }
                }
            }

            // --- Guided Mode Visual Legend ---
            Surface(
                shape = shapes.medium,
                color = colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(cueColor),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = stringResource(
                                Res.string.tajweed_in_guided_mode,
                                lesson.visualCue.localizedLegendLabel(isIndonesian),
                            ),
                            style = typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = lesson.guidedCueNote,
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }

            // --- Live Quran Examples Header + Guided Toggle ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.tajweed_real_examples),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(
                            if (showGuidedHints) Res.string.tajweed_guided_cues_on
                            else Res.string.tajweed_plain_mushaf_mode,
                        ),
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.tajweed_assist_toggle),
                        style = typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Switch(
                        checked = showGuidedHints,
                        onCheckedChange = { showGuidedHints = it },
                    )
                }
            }

            if (audioErrorVisible) {
                MissingResourceBanner(
                    message = stringResource(Res.string.guided_legend_audio_unavailable),
                    primaryActionLabel = stringResource(Res.string.remedy_download_audio),
                    primaryActionIcon = Res.drawable.dr_icon_download,
                    onPrimaryAction = {
                        sampleAudioPlayer.stop()
                        audioErrorVisible = false
                        Platform.navigator.navigate(
                            SettingRoutes.screen(SettingRoutes.RECITATION_DOWNLOAD)
                        )
                    },
                    secondaryActionLabel = lastFailedExample?.let { stringResource(Res.string.strLabelRetry) },
                    onSecondaryAction = lastFailedExample?.let { (sid, ex, count) ->
                        { playExampleAudio(sid, ex, count) }
                    },
                    onDismiss = { audioErrorVisible = false },
                )
            }

            lesson.examples.forEachIndexed { idx, example ->
                val sampleId = "${lesson.id}_ex_${idx}_${example.surahNo}_${example.ayahNo}"
                TajweedLiveExampleCard(
                    sampleId = sampleId,
                    example = example,
                    showGuidedHints = showGuidedHints,
                    isDark = isDark,
                    lpmqFontFamily = lpmqFontFamily,
                    audioPlayer = sampleAudioPlayer,
                    onPlayAudio = { totalWords ->
                        playExampleAudio(sampleId, example, totalWords)
                    },
                    onOpenInQuran = {
                        sampleAudioPlayer.stop()
                        Platform.navigator.navigate(
                            AppRoute.Reader(
                                ReaderFactory.verse(example.surahNo, example.ayahNo) {
                                    readerMode = ReaderMode.Guided
                                }
                            )
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
        }
    }
}

@Composable
private fun TajweedLiveExampleCard(
    sampleId: String,
    example: TajweedExampleRef,
    showGuidedHints: Boolean,
    isDark: Boolean,
    lpmqFontFamily: FontFamily,
    audioPlayer: GuidedChunkAudioPlayer,
    onPlayAudio: (totalWordsInAyah: Int) -> Unit,
    onOpenInQuran: () -> Unit,
) {
    val colorVisionMode = GuidedReadingPreferences.observeColorVisionMode()
    val config = remember(showGuidedHints, colorVisionMode) {
        if (showGuidedHints) {
            GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY).copy(colorVisionMode = colorVisionMode)
        } else {
            GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD).copy(colorVisionMode = colorVisionMode)
        }
    }

    val analyzedAyah by produceState<GuidedAyah?>(
        initialValue = null,
        example.surahNo,
        example.ayahNo,
        showGuidedHints,
    ) {
        value = withContext(Dispatchers.Default) {
            val msiAyah = MsiQuranRepository.getAyah(example.surahNo, example.ayahNo)
                ?: return@withContext null
            GuidedReadingEngine.analyzeAyah(
                surahNo = msiAyah.surahNo,
                ayahNo = msiAyah.ayahNo,
                msiText = msiAyah.text,
                config = config,
            )
        }
    }

    val totalWordsInAyah = remember(analyzedAyah) {
        analyzedAyah?.chunks?.sumOf { it.words.size } ?: 0
    }
    val isThisActive = audioPlayer.activeChunkId == sampleId
    val isThisLoading = isThisActive && audioPlayer.isLoading
    val isThisPlaying = isThisActive && audioPlayer.isPlaying

    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val arabicTextStyle = remember(lpmqFontFamily, ligatureConfig) {
        TextStyle(
            fontFamily = lpmqFontFamily,
            fontSize = 28.sp,
            lineHeight = 62.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
            fontFeatureSettings = arabicFontFeatureSettings(ligatureConfig),
        )
    }

    val cardBg = if (isDark) colorScheme.surfaceContainer else Color.White
    val snippetBg = if (isDark) colorScheme.background else Color(0xFFF6F7F9)

    Surface(
        shape = shapes.medium,
        color = cardBg,
        border = BorderStroke(
            width = if (isThisActive) 1.25.dp else 1.dp,
            color = if (isThisActive) colorScheme.primary.alpha(0.65f) else colorScheme.outlineVariant.alpha(0.55f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.primaryContainer.alpha(0.6f),
                ) {
                    Text(
                        text = "${example.surahName} ${example.surahNo}:${example.ayahNo}",
                        style = typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TajweedAudioSamplePill(
                        isLoading = isThisLoading,
                        isPlaying = isThisPlaying,
                        onClick = { onPlayAudio(totalWordsInAyah) },
                    )

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenInQuran)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.dr_icon_read_quran),
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(Res.string.tajweed_open_verse),
                            style = typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                        )
                    }
                }
            }

            // Live Guided MSI Arabic Snippet (tap to listen) — non-clipping background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(snippetBg, shapes.medium)
                    .clickable { onPlayAudio(totalWordsInAyah) }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                GuidedArabicSnippet(
                    ayah = analyzedAyah,
                    wordRange = example.wordRange,
                    config = config,
                    arabicTextStyle = arabicTextStyle,
                    isDark = isDark,
                )
            }

            Text(
                text = example.transliteration,
                style = typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = example.explanation,
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                lineHeight = 18.sp,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuidedArabicSnippet(
    ayah: GuidedAyah?,
    wordRange: IntRange?,
    config: GuidedReadingConfig,
    arabicTextStyle: TextStyle,
    isDark: Boolean,
) {
    if (ayah == null) {
        Text(
            text = "...",
            style = typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
        )
        return
    }

    val wordsToRender: List<GuidedWord> = remember(ayah, wordRange) {
        val allWords = ayah.chunks.flatMap { it.words }
        if (wordRange == null) {
            allWords
        } else {
            val filtered = allWords.filter { it.wordIndexInAyah in wordRange }
            filtered.ifEmpty { allWords }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            wordsToRender.forEach { word ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GuidedWordCell(
                        word = word,
                        config = config,
                        arabicTextStyle = arabicTextStyle,
                        isDark = isDark,
                    )
                    if (word.waqafDisplay != WaqafDisplayStyle.NONE) {
                        WaqafDividerCue(
                            displayStyle = word.waqafDisplay,
                            nativeWaqaf = word.nativeTrailingWaqaf,
                            muanaqahIndex = word.muanaqahIndex,
                            arabicTextStyle = arabicTextStyle,
                            isDark = isDark,
                            colorVisionMode = config.colorVisionMode,
                            onClick = {},
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedQuizScreen(
    category: TajweedCategory?,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val isDark = ThemeUtils.observeDarkTheme()
    val isIndonesian = LocalAppLocale.current.language.let { it == "id" || it == "in" }
    val lpmqFontFamily = com.quranapp.android.theme.rememberLpmqFontFamily()

    var quizSeed by rememberSaveable { mutableIntStateOf(0) }
    val questions = remember(category, quizSeed, isIndonesian) {
        TajweedCurriculum.buildQuizQuestions(category = category, count = 8).map { q ->
            val locCorrect = q.correctLesson.localized(isIndonesian)
            val exIdx = q.correctLesson.examples.indexOfFirst {
                it.surahNo == q.example.surahNo && it.ayahNo == q.example.ayahNo && it.wordRange == q.example.wordRange
            }
            q.copy(
                correctLesson = locCorrect,
                example = locCorrect.examples.getOrNull(exIdx) ?: q.example,
                options = q.options.map { it.localized(isIndonesian) },
            )
        }
    }

    var currentIndex by remember(quizSeed, category) { mutableIntStateOf(0) }
    var selectedLessonId by remember(quizSeed, category, currentIndex) { mutableStateOf<String?>(null) }
    var showHintColor by remember(quizSeed, category, currentIndex) { mutableStateOf(false) }
    var correctCount by remember(quizSeed, category) { mutableIntStateOf(0) }
    var finished by remember(quizSeed, category) { mutableStateOf(false) }

    val quizAudioPlayer = remember { GuidedChunkAudioPlayer() }
    var quizAudioError by remember(quizSeed, category, currentIndex) { mutableStateOf(false) }

    DisposableEffect(quizAudioPlayer) {
        onDispose { quizAudioPlayer.release() }
    }
    LaunchedEffect(currentIndex, finished, quizSeed) {
        quizAudioPlayer.stop()
    }

    val title = if (category == null) {
        stringResource(Res.string.tajweed_quiz_random_title)
    } else {
        stringResource(Res.string.tajweed_quiz_category, category.localizedShortTitle(isIndonesian))
    }

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            TajweedSimpleTopBar(
                title = title,
                subtitle = if (!finished && questions.isNotEmpty()) {
                    stringResource(
                        Res.string.tajweed_quiz_progress,
                        currentIndex + 1,
                        questions.size,
                        correctCount,
                    )
                } else {
                    stringResource(Res.string.tajweed_quiz_summary_title)
                },
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        if (questions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(Res.string.tajweed_quiz_empty), color = colorScheme.onSurfaceVariant)
            }
            return@Scaffold
        }

        if (finished) {
            val percent = (correctCount * 100) / questions.size
            val feedback = when {
                percent >= 90 -> stringResource(Res.string.tajweed_quiz_feedback_great)
                percent >= 70 -> stringResource(Res.string.tajweed_quiz_feedback_good)
                else -> stringResource(Res.string.tajweed_quiz_feedback_try)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.primaryContainer,
                    modifier = Modifier.size(104.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$correctCount/${questions.size}",
                            style = typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(Res.string.tajweed_quiz_score, percent),
                    style = typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = feedback,
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(28.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                        shape = shapes.medium,
                    ) {
                        Text(stringResource(Res.string.tajweed_quiz_finish))
                    }
                    Button(
                        onClick = { quizSeed += 1 },
                        modifier = Modifier.weight(1f),
                        shape = shapes.medium,
                    ) {
                        Text(stringResource(Res.string.tajweed_quiz_retry))
                    }
                }
            }
            return@Scaffold
        }

        val question = questions[currentIndex]
        val isAnswered = selectedLessonId != null
        val isCorrect = selectedLessonId == question.correctLesson.id
        val showGuidedOnSnippet = isAnswered || showHintColor

        val colorVisionMode = GuidedReadingPreferences.observeColorVisionMode()
        val config = remember(showGuidedOnSnippet, colorVisionMode) {
            if (showGuidedOnSnippet) {
                GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY).copy(colorVisionMode = colorVisionMode)
            } else {
                GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD).copy(colorVisionMode = colorVisionMode)
            }
        }

        val analyzedAyah by produceState<GuidedAyah?>(
            initialValue = null,
            question.id,
            showGuidedOnSnippet,
        ) {
            value = withContext(Dispatchers.Default) {
                val msiAyah = MsiQuranRepository.getAyah(
                    question.example.surahNo,
                    question.example.ayahNo,
                ) ?: return@withContext null
                GuidedReadingEngine.analyzeAyah(
                    surahNo = msiAyah.surahNo,
                    ayahNo = msiAyah.ayahNo,
                    msiText = msiAyah.text,
                    config = config,
                )
            }
        }

        val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
        val arabicTextStyle = remember(lpmqFontFamily, ligatureConfig) {
            TextStyle(
                fontFamily = lpmqFontFamily,
                fontSize = 32.sp,
                lineHeight = 70.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.None,
                ),
                fontFeatureSettings = arabicFontFeatureSettings(ligatureConfig),
            )
        }

        val quizCardBg = if (isDark) colorScheme.surfaceContainer else Color.White
        val quizSnippetBg = if (isDark) colorScheme.background else Color(0xFFF6F7F9)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding.withoutBottom())
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 24.dp + innerPadding.calculateBottomPadding(),
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = colorScheme.primary,
                trackColor = colorScheme.surfaceContainerHigh,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )

            // --- Question Prompt Card ---
            Surface(
                shape = shapes.large,
                color = quizCardBg,
                border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${question.example.surahName} ${question.example.surahNo}:${question.example.ayahNo}",
                            style = typography.labelMedium,
                            color = colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )

                        if (!isAnswered) {
                            Surface(
                                shape = CircleShape,
                                color = if (showHintColor) colorScheme.primaryContainer else colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showHintColor = !showHintColor },
                            ) {
                                Text(
                                    text = stringResource(
                                        if (showHintColor) Res.string.tajweed_quiz_hide_hint
                                        else Res.string.tajweed_quiz_show_hint,
                                    ),
                                    style = typography.labelSmall,
                                    color = if (showHintColor) colorScheme.primary else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(Res.string.tajweed_quiz_question),
                        style = typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(quizSnippetBg, shapes.medium)
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        GuidedArabicSnippet(
                            ayah = analyzedAyah,
                            wordRange = question.example.wordRange,
                            config = config,
                            arabicTextStyle = arabicTextStyle,
                            isDark = isDark,
                        )
                    }

                    if (isAnswered) {
                        val quizSampleId = "quiz_${quizSeed}_${currentIndex}"
                        val totalWordsInQuizAyah = analyzedAyah?.chunks?.sumOf { it.words.size } ?: 0
                        val isQuizPlaying = quizAudioPlayer.activeChunkId == quizSampleId && quizAudioPlayer.isPlaying
                        val isQuizLoading = quizAudioPlayer.activeChunkId == quizSampleId && quizAudioPlayer.isLoading

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = question.example.transliteration,
                                style = typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.primary,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            TajweedAudioSamplePill(
                                isLoading = isQuizLoading,
                                isPlaying = isQuizPlaying,
                                onClick = {
                                    quizAudioError = false
                                    if (isQuizPlaying || isQuizLoading) {
                                        quizAudioPlayer.stop()
                                    } else {
                                        val mainController = Platform.audio.controller
                                        if (mainController.isPlaying) {
                                            mainController.pause()
                                        }
                                        scope.launch {
                                            val clampedRange = question.example.wordRange?.takeIf { totalWordsInQuizAyah > 0 }?.let { r ->
                                                val s = r.first.coerceIn(0, totalWordsInQuizAyah - 1)
                                                val e = r.last.coerceIn(s, totalWordsInQuizAyah - 1)
                                                s..e
                                            }
                                            val started = quizAudioPlayer.playSample(
                                                sampleId = quizSampleId,
                                                surahNo = question.example.surahNo,
                                                ayahNo = question.example.ayahNo,
                                                startWordIdx = clampedRange?.first,
                                                endWordIdx = clampedRange?.last,
                                                totalWordsInAyah = totalWordsInQuizAyah,
                                                settings = mainController.state.value.settings,
                                            )
                                            if (!started) {
                                                quizAudioError = true
                                            }
                                        }
                                    }
                                },
                            )
                        }

                        if (quizAudioError) {
                            MissingResourceBanner(
                                message = stringResource(Res.string.guided_legend_audio_unavailable),
                                primaryActionLabel = stringResource(Res.string.remedy_download_audio),
                                primaryActionIcon = Res.drawable.dr_icon_download,
                                onPrimaryAction = {
                                    quizAudioPlayer.stop()
                                    quizAudioError = false
                                    Platform.navigator.navigate(
                                        SettingRoutes.screen(SettingRoutes.RECITATION_DOWNLOAD)
                                    )
                                },
                                secondaryActionLabel = stringResource(Res.string.strLabelRetry),
                                onSecondaryAction = {
                                    quizAudioError = false
                                    val mainController = Platform.audio.controller
                                    if (mainController.isPlaying) {
                                        mainController.pause()
                                    }
                                    scope.launch {
                                        val clampedRange = question.example.wordRange?.takeIf { totalWordsInQuizAyah > 0 }?.let { r ->
                                            val s = r.first.coerceIn(0, totalWordsInQuizAyah - 1)
                                            val e = r.last.coerceIn(s, totalWordsInQuizAyah - 1)
                                            s..e
                                        }
                                        val started = quizAudioPlayer.playSample(
                                            sampleId = quizSampleId,
                                            surahNo = question.example.surahNo,
                                            ayahNo = question.example.ayahNo,
                                            startWordIdx = clampedRange?.first,
                                            endWordIdx = clampedRange?.last,
                                            totalWordsInAyah = totalWordsInQuizAyah,
                                            settings = mainController.state.value.settings,
                                        )
                                        if (!started) {
                                            quizAudioError = true
                                        }
                                    }
                                },
                                onDismiss = { quizAudioError = false },
                            )
                        }
                    }
                }
            }

            // --- Options ---
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEach { option ->
                    val isPicked = selectedLessonId == option.id
                    val isRightOption = option.id == question.correctLesson.id

                    val borderColor = when {
                        !isAnswered -> colorScheme.outlineVariant.alpha(0.6f)
                        isRightOption -> colorScheme.primary
                        isPicked -> colorScheme.error
                        else -> colorScheme.outlineVariant.alpha(0.35f)
                    }
                    val bgColor = when {
                        !isAnswered -> colorScheme.surfaceContainer
                        isRightOption -> colorScheme.primaryContainer.alpha(0.65f)
                        isPicked -> colorScheme.errorContainer.alpha(0.55f)
                        else -> colorScheme.surfaceContainer.alpha(0.55f)
                    }

                    Surface(
                        shape = shapes.medium,
                        color = bgColor,
                        border = BorderStroke(if (isAnswered && (isRightOption || isPicked)) 1.5.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.medium)
                            .clickable(enabled = !isAnswered) {
                                selectedLessonId = option.id
                                if (option.id == question.correctLesson.id) {
                                    correctCount += 1
                                    scope.launch {
                                        TajweedPreferences.markLessonCompleted(option.id)
                                    }
                                }
                            },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.title,
                                    style = typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface,
                                )
                                Text(
                                    text = option.category.localizedShortTitle(isIndonesian),
                                    style = typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                            val optionLigatures = arabicFontFeatureSettings(ReaderPreferences.observeArabicLigatureConfig())
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = option.arabicTitle,
                                    style = TextStyle(
                                        fontFamily = lpmqFontFamily,
                                        fontSize = 15.sp,
                                        lineHeight = 24.sp,
                                        fontFeatureSettings = optionLigatures,
                                    ),
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // --- Feedback & Next Button ---
            AnimatedVisibility(visible = isAnswered) {
                Surface(
                    shape = shapes.medium,
                    color = if (isCorrect) {
                        colorScheme.primaryContainer.alpha(0.45f)
                    } else {
                        colorScheme.errorContainer.alpha(0.35f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isCorrect) colorScheme.primary.alpha(0.4f) else colorScheme.error.alpha(0.4f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (isCorrect) {
                                stringResource(Res.string.tajweed_quiz_correct, question.correctLesson.title)
                            } else {
                                stringResource(Res.string.tajweed_quiz_wrong, question.correctLesson.title)
                            },
                            style = typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) colorScheme.primary else colorScheme.error,
                        )
                        Text(
                            text = question.example.explanation,
                            style = typography.bodySmall,
                            color = colorScheme.onSurface,
                            lineHeight = 19.sp,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onOpenLesson(question.correctLesson.id) },
                                shape = shapes.medium,
                            ) {
                                Text(stringResource(Res.string.tajweed_quiz_study_lesson))
                            }
                            Button(
                                onClick = {
                                    if (currentIndex + 1 < questions.size) {
                                        currentIndex += 1
                                    } else {
                                        finished = true
                                        scope.launch {
                                            TajweedPreferences.recordQuizCompleted()
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = shapes.medium,
                            ) {
                                Text(
                                    text = stringResource(
                                        if (currentIndex + 1 < questions.size) {
                                            Res.string.tajweed_quiz_next_question
                                        } else {
                                            Res.string.tajweed_quiz_view_score
                                        },
                                    ),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
        }
    }
}

@Composable
private fun TajweedAudioSamplePill(
    isLoading: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    val active = isLoading || isPlaying
    Surface(
        shape = CircleShape,
        color = if (active) colorScheme.primary else colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) colorScheme.primary else colorScheme.primary.alpha(0.35f),
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 1.8.dp,
                    color = colorScheme.onPrimary,
                )
            } else {
                Icon(
                    painter = painterResource(
                        if (isPlaying) Res.drawable.ic_pause else Res.drawable.ic_play
                    ),
                    contentDescription = null,
                    tint = if (active) colorScheme.onPrimary else colorScheme.primary,
                    modifier = Modifier.size(12.dp),
                )
            }
            Text(
                text = stringResource(
                    if (isPlaying) Res.string.tajweed_stop_audio else Res.string.tajweed_listen_audio
                ),
                style = typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (active) colorScheme.onPrimary else colorScheme.primary,
            )
        }
    }
}

@Composable
private fun visualCueColor(
    cue: TajweedVisualCueType,
    isDark: Boolean,
): Color {
    val palette = GuidedReadingPreferences.observeColorVisionMode().palette(isDark)
    return when (cue) {
        TajweedVisualCueType.GHUNNAH_BLUE -> Color(palette.ghunnahArgb)
        TajweedVisualCueType.QALQALAH_TEAL -> Color(palette.qalqalahArgb)
        TajweedVisualCueType.MADD_BADGE -> Color(palette.madd6Argb)
        TajweedVisualCueType.STOP_DIVIDER -> Color(palette.pauseArgb)
        TajweedVisualCueType.SILENT_DIM,
        TajweedVisualCueType.GHOST_VOWEL,
        TajweedVisualCueType.CHUNK_LINK,
        TajweedVisualCueType.CLEAR_NONE -> colorScheme.onSurfaceVariant
    }
}
