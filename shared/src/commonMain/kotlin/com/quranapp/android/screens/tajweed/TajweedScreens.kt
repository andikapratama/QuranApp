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
import com.quranapp.android.components.reader.guided.GuidedWordCell
import com.quranapp.android.components.reader.guided.WaqafDividerCue
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.col_graduation
import com.quranapp.android.generated.resources.dr_icon_check
import com.quranapp.android.generated.resources.dr_icon_chevron_left
import com.quranapp.android.generated.resources.dr_icon_chevron_right
import com.quranapp.android.generated.resources.dr_icon_read_quran
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.platform.rememberBackInvoker
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedAyah
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedWord
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.tajweed.TajweedCategory
import com.quranapp.android.tajweed.TajweedCurriculum
import com.quranapp.android.tajweed.TajweedExampleRef
import com.quranapp.android.tajweed.TajweedLesson
import com.quranapp.android.tajweed.TajweedPreferences
import com.quranapp.android.tajweed.TajweedVisualCueType
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.factory.ReaderFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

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
            Scaffold(
                containerColor = colorScheme.background,
                topBar = {
                    TajweedSimpleTopBar(
                        title = "Belajar Tajwid",
                        subtitle = "Mushaf Standar Indonesia",
                        onBack = ::popOrExit,
                    )
                },
            ) { innerPadding ->
                TajweedHubContent(
                    listState = rememberLazyListState(),
                    contentTopPadding = 16.dp,
                    bottomBarInset = 24.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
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
            val lesson = TajweedCurriculum.lessonById(current.lessonId) ?: TajweedCurriculum.lessons.first()
            TajweedLessonDetailScreen(
                lesson = lesson,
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
    TopAppBar(
        modifier = Modifier.shadow(3.dp),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorScheme.surfaceContainer,
            scrolledContainerColor = colorScheme.surfaceContainer,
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
    val lpmqFontFamily = FontFamily(Font(Res.font.lpmq_isep_misbah))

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
                                    text = "Belajar Tajwid Praktis",
                                    style = typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                )
                                Text(
                                    text = "Materi singkat + contoh nyata Mushaf Standar Indonesia",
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
                                    text = "$completedCount dari $totalLessons materi dipahami",
                                    style = typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.primary,
                                )
                                if (quizzesDone > 0) {
                                    Text(
                                        text = "$quizzesDone× latihan kuis",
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
                                        "Latihan Kuis Acak"
                                    } else {
                                        "Kuis ${selectedCategory.shortTitle}"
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
                                    text = if (completedCount == 0) "Mulai Belajar" else "Lanjut Materi",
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
                        label = { Text("Semua (${TajweedCurriculum.lessons.size})") },
                    )
                    TajweedCategory.entries.forEach { category ->
                        Chip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategoryId =
                                    if (selectedCategory == category) null else category.id
                            },
                            label = { Text(category.shortTitle) },
                        )
                    }
                }
            }

            // --- Category Sections + Lesson Cards ---
            visibleCategories.forEach { category ->
                val catLessons = TajweedCurriculum.lessonsForCategory(category)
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
                                text = category.title,
                                style = typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = category.subtitle,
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
                                text = "$catCompleted/${catLessons.size} · Kuis",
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
                                contentDescription = "Dipahami",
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

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = lesson.arabicTitle,
                        style = TextStyle(
                            fontFamily = lpmqFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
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
    onBack: () -> Unit,
    onNavigateLesson: (String) -> Unit,
    onStartCategoryQuiz: (TajweedCategory) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val completedIds = TajweedPreferences.observeCompletedLessonIds()
    val isCompleted = lesson.id in completedIds
    val isDark = ThemeUtils.observeDarkTheme()
    val lpmqFontFamily = FontFamily(Font(Res.font.lpmq_isep_misbah))
    val cueColor = visualCueColor(lesson.visualCue, isDark)

    var showGuidedHints by rememberSaveable(lesson.id) { mutableStateOf(true) }

    val allLessons = TajweedCurriculum.lessons
    val currentIndex = remember(lesson.id) { allLessons.indexOfFirst { it.id == lesson.id } }
    val prevLesson = remember(currentIndex) { allLessons.getOrNull(currentIndex - 1) }
    val nextLesson = remember(currentIndex) { allLessons.getOrNull(currentIndex + 1) }

    val scrollState = rememberScrollState()
    LaunchedEffect(lesson.id) {
        scrollState.scrollTo(0)
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            TajweedSimpleTopBar(
                title = lesson.title,
                subtitle = lesson.category.title,
                onBack = onBack,
                actions = {
                    TextButton(onClick = { onStartCategoryQuiz(lesson.category) }) {
                        Text(
                            text = "Kuis Bab",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                color = colorScheme.surfaceContainer,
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
                                contentDescription = "Sebelumnya",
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
                            text = if (isCompleted) "Sudah Paham" else "Tandai Paham",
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
                                text = "Berikutnya",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // --- Hero Summary Card ---
            Surface(
                shape = shapes.large,
                color = colorScheme.surfaceContainer,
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
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = lesson.arabicTitle,
                                style = TextStyle(
                                    fontFamily = lpmqFontFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 40.sp,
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
                            text = "Huruf / Tanda Pemicu",
                            style = typography.labelMedium,
                            color = colorScheme.onSurfaceVariant,
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                lesson.letters.forEach { letter ->
                                    Surface(
                                        shape = shapes.small,
                                        color = colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(1.dp, cueColor.alpha(0.28f)),
                                    ) {
                                        Text(
                                            text = letter,
                                            style = TextStyle(
                                                fontFamily = lpmqFontFamily,
                                                fontSize = 20.sp,
                                                lineHeight = 32.sp,
                                            ),
                                            color = colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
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
                color = colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Cara Membaca",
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
                            text = "Catatan Pemula",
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
                            text = "Di Mode Guided: ${lesson.visualCue.legendLabel}",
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
                        text = "Contoh Nyata di Al-Qur'an",
                        style = typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = if (showGuidedHints) "Tanda bantu Guided aktif" else "Tampilan mushaf polos (uji baca)",
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Bantu",
                        style = typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Switch(
                        checked = showGuidedHints,
                        onCheckedChange = { showGuidedHints = it },
                    )
                }
            }

            lesson.examples.forEach { example ->
                TajweedLiveExampleCard(
                    example = example,
                    showGuidedHints = showGuidedHints,
                    isDark = isDark,
                    lpmqFontFamily = lpmqFontFamily,
                    onOpenInQuran = {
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

@Composable
private fun TajweedLiveExampleCard(
    example: TajweedExampleRef,
    showGuidedHints: Boolean,
    isDark: Boolean,
    lpmqFontFamily: FontFamily,
    onOpenInQuran: () -> Unit,
) {
    val config = remember(showGuidedHints) {
        if (showGuidedHints) {
            GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
        } else {
            GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD)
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

    val arabicTextStyle = remember(lpmqFontFamily) {
        TextStyle(
            fontFamily = lpmqFontFamily,
            fontSize = 28.sp,
            lineHeight = 60.sp,
        )
    }

    Surface(
        shape = shapes.medium,
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.45f)),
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
                        text = "Buka Ayat",
                        style = typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                    )
                }
            }

            // Live Guided MSI Arabic Snippet
            Surface(
                shape = shapes.medium,
                color = colorScheme.background,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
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
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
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
    val lpmqFontFamily = FontFamily(Font(Res.font.lpmq_isep_misbah))

    var quizSeed by rememberSaveable { mutableIntStateOf(0) }
    val questions = remember(category, quizSeed) {
        TajweedCurriculum.buildQuizQuestions(category = category, count = 8)
    }

    var currentIndex by remember(quizSeed, category) { mutableIntStateOf(0) }
    var selectedLessonId by remember(quizSeed, category, currentIndex) { mutableStateOf<String?>(null) }
    var showHintColor by remember(quizSeed, category, currentIndex) { mutableStateOf(false) }
    var correctCount by remember(quizSeed, category) { mutableIntStateOf(0) }
    var finished by remember(quizSeed, category) { mutableStateOf(false) }

    val title = if (category == null) "Kuis Tajwid Acak" else "Kuis ${category.shortTitle}"

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            TajweedSimpleTopBar(
                title = title,
                subtitle = if (!finished && questions.isNotEmpty()) {
                    "Soal ${currentIndex + 1} dari ${questions.size} · Benar $correctCount"
                } else {
                    "Ringkasan Latihan"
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
                Text("Belum ada soal tersedia.", color = colorScheme.onSurfaceVariant)
            }
            return@Scaffold
        }

        if (finished) {
            val percent = (correctCount * 100) / questions.size
            val feedback = when {
                percent >= 90 -> "Masya Allah! Pemahaman tajwid Anda sangat mantap."
                percent >= 70 -> "Bagus sekali! Terus praktikkan saat membaca di Mode Guided."
                else -> "Langkah awal yang baik! Coba buka kembali materi yang terlewat lalu ulangi kuis."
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
                    text = "Skor Anda $percent%",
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
                        Text("Selesai")
                    }
                    Button(
                        onClick = { quizSeed += 1 },
                        modifier = Modifier.weight(1f),
                        shape = shapes.medium,
                    ) {
                        Text("Ulangi Kuis")
                    }
                }
            }
            return@Scaffold
        }

        val question = questions[currentIndex]
        val isAnswered = selectedLessonId != null
        val isCorrect = selectedLessonId == question.correctLesson.id
        val showGuidedOnSnippet = isAnswered || showHintColor

        val config = remember(showGuidedOnSnippet) {
            if (showGuidedOnSnippet) {
                GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY)
            } else {
                GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD)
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

        val arabicTextStyle = remember(lpmqFontFamily) {
            TextStyle(
                fontFamily = lpmqFontFamily,
                fontSize = 32.sp,
                lineHeight = 68.sp,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
            )

            // --- Question Prompt Card ---
            Surface(
                shape = shapes.large,
                color = colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.45f)),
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
                                    text = if (showHintColor) "Sembunyikan Petunjuk" else "Lihat Petunjuk Warna",
                                    style = typography.labelSmall,
                                    color = if (showHintColor) colorScheme.primary else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = "Hukum tajwid apa yang terdapat pada bacaan ini?",
                        style = typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    Surface(
                        shape = shapes.medium,
                        color = colorScheme.background,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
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
                    }

                    if (isAnswered) {
                        Text(
                            text = question.example.transliteration,
                            style = typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                        )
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
                                    text = option.category.shortTitle,
                                    style = typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = option.arabicTitle,
                                    style = TextStyle(
                                        fontFamily = lpmqFontFamily,
                                        fontSize = 15.sp,
                                        lineHeight = 24.sp,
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
                                "Benar! ${question.correctLesson.title}"
                            } else {
                                "Jawaban tepat: ${question.correctLesson.title}"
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
                                Text("Pelajari Materi")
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
                                    text = if (currentIndex + 1 < questions.size) "Soal Berikutnya" else "Lihat Skor",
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

@Composable
private fun visualCueColor(
    cue: TajweedVisualCueType,
    isDark: Boolean,
): Color = when (cue) {
    TajweedVisualCueType.GHUNNAH_BLUE -> if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
    TajweedVisualCueType.QALQALAH_TEAL -> if (isDark) Color(0xFF34D399) else Color(0xFF0D9488)
    TajweedVisualCueType.MADD_BADGE -> if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)
    TajweedVisualCueType.SILENT_DIM -> colorScheme.onSurfaceVariant
    TajweedVisualCueType.STOP_DIVIDER -> colorScheme.primary
    TajweedVisualCueType.GHOST_VOWEL -> colorScheme.secondary
    TajweedVisualCueType.CHUNK_LINK -> colorScheme.tertiary
    TajweedVisualCueType.CLEAR_NONE -> colorScheme.onSurfaceVariant
}
