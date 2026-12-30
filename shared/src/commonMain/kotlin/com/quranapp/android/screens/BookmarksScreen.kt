package com.quranapp.android.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.common.MessageCard
import com.quranapp.android.components.common.SearchTextField
import com.quranapp.android.components.common.dialogs.AlertDialog
import com.quranapp.android.components.common.dialogs.AlertDialogAction
import com.quranapp.android.components.common.dialogs.AlertDialogActionStyle
import com.quranapp.android.components.common.dialogs.SimpleTooltip
import com.quranapp.android.components.reader.dialogs.BookmarkViewerData
import com.quranapp.android.components.reader.dialogs.BookmarkViewerSheet
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.db.entities.user.BookmarkEntity
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.bookmark_filter_all
import com.quranapp.android.generated.resources.bookmark_filter_untagged
import com.quranapp.android.generated.resources.bookmark_no_filter_matches
import com.quranapp.android.generated.resources.bookmark_search_hint
import com.quranapp.android.generated.resources.dr_icon_check
import com.quranapp.android.generated.resources.dr_icon_delete
import com.quranapp.android.generated.resources.dr_icon_edit
import com.quranapp.android.generated.resources.ic_bookmark
import com.quranapp.android.generated.resources.strLabelCancel
import com.quranapp.android.generated.resources.strLabelRemove
import com.quranapp.android.generated.resources.strLabelRemoveAll
import com.quranapp.android.generated.resources.strLabelSelectedCount
import com.quranapp.android.generated.resources.strLabelVerseNo
import com.quranapp.android.generated.resources.strLabelVerses
import com.quranapp.android.generated.resources.strMsgBookmarkDate
import com.quranapp.android.generated.resources.strMsgBookmarkDateToday
import com.quranapp.android.generated.resources.strMsgBookmarkDeleteAll
import com.quranapp.android.generated.resources.strMsgBookmarkDeleteSelected
import com.quranapp.android.generated.resources.strMsgBookmarkNoItems
import com.quranapp.android.generated.resources.strTitleBookmarkDeleteAll
import com.quranapp.android.generated.resources.strTitleBookmarkDeleteCount
import com.quranapp.android.generated.resources.strTitleBookmarkDeleteThis
import com.quranapp.android.generated.resources.strTitleBookmarks
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.platform.Platform
import com.quranapp.android.theme.alpha
import com.quranapp.android.utils.miscellenous.DateUtils
import com.quranapp.android.viewmodel.BookmarksViewModel
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

private sealed interface BookmarkDeleteTarget {
    data object All : BookmarkDeleteTarget
    data class Single(val id: Long) : BookmarkDeleteTarget
    data class Selected(val ids: Set<Long>) : BookmarkDeleteTarget
}

private const val FILTER_ALL = "__ALL__"
private const val FILTER_UNTAGGED = "__UNTAGGED__"

@Composable
fun BookmarksScreen(vm: BookmarksViewModel = appViewModel()) {
    val scope = rememberCoroutineScope()
    val bookmarks by vm.allBookmarksList.collectAsStateWithLifecycle()
    val chapterNames by vm.chapterNames.collectAsStateWithLifecycle()

    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var viewerData by remember { mutableStateOf<BookmarkViewerData?>(null) }
    var deleteTarget by remember { mutableStateOf<BookmarkDeleteTarget?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf(FILTER_ALL) }

    val selecting = selectedIds.isNotEmpty()

    // Tag frequencies across all saved bookmarks
    val tagCounts = remember(bookmarks) {
        val counts = LinkedHashMap<String, Pair<String, Int>>()
        for (b in bookmarks) {
            for (tag in b.tagList()) {
                val key = tag.lowercase()
                val prev = counts[key]
                counts[key] = (prev?.first ?: tag) to ((prev?.second ?: 0) + 1)
            }
        }
        counts.values.sortedByDescending { it.second }
    }

    val untaggedCount = remember(bookmarks) {
        bookmarks.count { it.tagList().isEmpty() }
    }

    // Reset stale tag filter if that tag was removed from all bookmarks
    val effectiveFilter = remember(activeFilter, tagCounts, untaggedCount) {
        when (activeFilter) {
            FILTER_ALL -> FILTER_ALL
            FILTER_UNTAGGED -> if (untaggedCount > 0) FILTER_UNTAGGED else FILTER_ALL
            else -> if (tagCounts.any { it.first.equals(activeFilter, ignoreCase = true) }) activeFilter else FILTER_ALL
        }
    }

    val filteredBookmarks = remember(bookmarks, effectiveFilter, searchQuery, chapterNames) {
        val q = searchQuery.trim().lowercase()
        bookmarks.filter { b ->
            val tags = b.tagList()
            val matchesTag = when (effectiveFilter) {
                FILTER_ALL -> true
                FILTER_UNTAGGED -> tags.isEmpty()
                else -> tags.any { it.equals(effectiveFilter, ignoreCase = true) }
            }
            if (!matchesTag) return@filter false
            if (q.isEmpty()) return@filter true

            val chapter = chapterNames[b.chapterNo].orEmpty().lowercase()
            val ref = "${b.chapterNo}:${b.fromVerseNo}"
            chapter.contains(q) ||
                ref.contains(q) ||
                b.note.orEmpty().lowercase().contains(q) ||
                tags.any { it.lowercase().contains(q) }
        }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = selecting,
    ) {
        selectedIds = emptySet()
    }

    BookmarkDeleteDialog(
        target = deleteTarget,
        onDismiss = { deleteTarget = null },
        onConfirm = { target ->
            scope.launch {
                val message = when (target) {
                    BookmarkDeleteTarget.All -> {
                        vm.removeAllBookmarks()
                        null
                    }

                    is BookmarkDeleteTarget.Single -> vm.removeBookmark(target.id)
                    is BookmarkDeleteTarget.Selected -> {
                        val result = vm.removeBookmarks(target.ids)
                        selectedIds = emptySet()
                        result
                    }
                }
                if (message != null) {
                    Platform.messages.show(getString(message.messageRes))
                }
            }
        },
    )

    BookmarkViewerSheet(
        data = viewerData,
        onClose = { viewerData = null },
    )

    val isDark = ThemeUtils.observeDarkTheme()

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            AppBar(
                title = if (selecting) {
                    stringResource(Res.string.strLabelSelectedCount, selectedIds.size)
                } else {
                    stringResource(Res.string.strTitleBookmarks)
                },
                bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
                shadowElevation = if (isDark) 4.dp else 1.dp,
                actions = {
                    if (bookmarks.isNotEmpty()) {
                        val tooltip = if (selecting) {
                            stringResource(Res.string.strLabelRemove)
                        } else {
                            stringResource(Res.string.strLabelRemoveAll)
                        }

                        SimpleTooltip(text = tooltip) {
                            IconButton(
                                onClick = {
                                    deleteTarget = if (selecting) {
                                        BookmarkDeleteTarget.Selected(selectedIds)
                                    } else {
                                        BookmarkDeleteTarget.All
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.dr_icon_delete),
                                    contentDescription = tooltip,
                                )
                            }
                        }
                    }
                },
            )
        }
    ) { paddingValues ->
        if (bookmarks.isEmpty()) {
            MessageCard(
                icon = Res.drawable.ic_bookmark,
                message = stringResource(Res.string.strMsgBookmarkNoItems),
                modifier = Modifier.padding(paddingValues),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues.withoutBottom()),
                contentAlignment = Alignment.TopCenter,
            ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxSize(),
            ) {
                // Search field
                SearchTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    singleLine = true,
                    placeholder = stringResource(Res.string.bookmark_search_hint),
                )

                // Horizontal category / emoji filter chips
                if (tagCounts.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BookmarkFilterChip(
                            label = "${stringResource(Res.string.bookmark_filter_all)} (${bookmarks.size})",
                            selected = effectiveFilter == FILTER_ALL,
                            onClick = { activeFilter = FILTER_ALL },
                        )

                        tagCounts.forEach { (tag, count) ->
                            BookmarkFilterChip(
                                label = "$tag ($count)",
                                selected = effectiveFilter.equals(tag, ignoreCase = true),
                                onClick = { activeFilter = tag },
                            )
                        }

                        if (untaggedCount > 0) {
                            BookmarkFilterChip(
                                label = "${stringResource(Res.string.bookmark_filter_untagged)} ($untaggedCount)",
                                selected = effectiveFilter == FILTER_UNTAGGED,
                                onClick = { activeFilter = FILTER_UNTAGGED },
                            )
                        }
                    }
                }

                if (filteredBookmarks.isEmpty()) {
                    MessageCard(
                        icon = Res.drawable.ic_bookmark,
                        message = stringResource(Res.string.bookmark_no_filter_matches),
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = 12.dp,
                            top = 8.dp,
                            bottom = 64.dp + paddingValues.calculateBottomPadding(),
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = filteredBookmarks,
                            key = { it.id },
                        ) { bookmark ->
                            BookmarkItemCard(
                                bookmark = bookmark,
                                chapterName = chapterNames[bookmark.chapterNo].orEmpty(),
                                selected = selectedIds.contains(bookmark.id),
                                selecting = selecting,
                                onClick = {
                                    if (selecting) {
                                        selectedIds = selectedIds.toggle(bookmark.id)
                                    } else {
                                        viewerData = bookmark.toViewerData()
                                    }
                                },
                                onLongClick = {
                                    selectedIds = selectedIds.toggle(bookmark.id)
                                },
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
private fun BookmarkFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            color = if (selected) colorScheme.primary else colorScheme.outlineVariant.alpha(0.6f),
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun BookmarkDeleteDialog(
    target: BookmarkDeleteTarget?,
    onDismiss: () -> Unit,
    onConfirm: (BookmarkDeleteTarget) -> Unit,
) {
    AlertDialog(
        isOpen = target != null,
        onClose = onDismiss,
        title = when (target) {
            BookmarkDeleteTarget.All -> stringResource(Res.string.strTitleBookmarkDeleteAll)
            is BookmarkDeleteTarget.Selected -> stringResource(
                Res.string.strTitleBookmarkDeleteCount,
                target.ids.size,
            )

            is BookmarkDeleteTarget.Single -> stringResource(Res.string.strTitleBookmarkDeleteThis)
            null -> ""
        },
        actions = listOf(
            AlertDialogAction(
                text = stringResource(Res.string.strLabelCancel),
                onClick = onDismiss,
            ),
            AlertDialogAction(
                text = when (target) {
                    BookmarkDeleteTarget.All -> stringResource(Res.string.strLabelRemoveAll)
                    is BookmarkDeleteTarget.Selected, is BookmarkDeleteTarget.Single -> stringResource(
                        Res.string.strLabelRemove
                    )

                    null -> ""
                },
                style = AlertDialogActionStyle.Danger,
                onClick = {
                    target?.let { onConfirm(it) }
                },
            ),
        ),
    ) {
        val message = when (target) {
            BookmarkDeleteTarget.All -> stringResource(Res.string.strMsgBookmarkDeleteAll)
            is BookmarkDeleteTarget.Selected -> stringResource(Res.string.strMsgBookmarkDeleteSelected)
            else -> null
        }

        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookmarkItemCard(
    bookmark: BookmarkEntity,
    onClick: () -> Unit,
    chapterName: String,
    selected: Boolean,
    selecting: Boolean,
    onLongClick: () -> Unit,
) {
    val tags = remember(bookmark.tags) { bookmark.tagList() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colorScheme.primary else colorScheme.outline.alpha(0.3f),
        ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) colorScheme.primary
                            else colorScheme.surfaceVariant.alpha(0.55f)
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            painter = painterResource(Res.drawable.dr_icon_check),
                            contentDescription = null,
                            tint = colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Text(
                            bookmark.chapterNo.toString(),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium
                            ),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        if (bookmark.fromVerseNo == bookmark.toVerseNo) chapterName + ": " + stringResource(
                            Res.string.strLabelVerseNo, bookmark.fromVerseNo
                        )
                        else chapterName + ": " + stringResource(
                            Res.string.strLabelVerses, bookmark.fromVerseNo, bookmark.toVerseNo
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Text(
                        formatBookmarkDate(bookmark.dateTime),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (tags.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tags.forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = colorScheme.primaryContainer.alpha(0.55f),
                            border = BorderStroke(0.8.dp, colorScheme.primary.alpha(0.25f)),
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            if (!bookmark.note.isNullOrBlank()) {
                HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.45f))

                val annotatedNote = remember(bookmark.note) {
                    buildAnnotatedString {
                        appendInlineContent("user_note", "[icon]")
                        append(" ")
                        append(bookmark.note)
                    }
                }
                val noteInlineContent = remember {
                    mapOf(
                        "user_note" to InlineTextContent(
                            Placeholder(
                                width = 16.sp,
                                height = 16.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
                            )
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.dr_icon_edit),
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.fillMaxSize(),
                            )
                        },
                    )
                }

                Text(
                    text = annotatedNote,
                    inlineContent = noteInlineContent,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun formatBookmarkDate(epochMillis: Long): String {
    val locale = LocalAppLocale.current
    val zone = TimeZone.currentSystemDefault()
    val now = DateUtils.now().toLocalDateTime(zone)
    val target = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone)

    val sameYear = now.year == target.year
    val sameDay = sameYear && now.dayOfYear == target.dayOfYear

    val timeText = remember(epochMillis, locale) {
        DateUtils.formatLocalizedTime(epochMillis, locale)
    }

    if (sameDay) {
        return stringResource(Res.string.strMsgBookmarkDateToday, timeText)
    }

    val dateText = remember(epochMillis, sameYear, locale) {
        DateUtils.formatLocalizedDate(epochMillis, includeYear = !sameYear, locale = locale)
    }

    return stringResource(Res.string.strMsgBookmarkDate, dateText, timeText)
}

private fun BookmarkEntity.toViewerData(startInEditMode: Boolean = false): BookmarkViewerData {
    return BookmarkViewerData(
        chapterNo = chapterNo,
        fromVerse = fromVerseNo,
        toVerse = toVerseNo,
        startInEditMode = startInEditMode,
    )
}

private fun Set<Long>.toggle(id: Long): Set<Long> {
    return toMutableSet().apply {
        if (!add(id)) {
            remove(id)
        }
    }
}
