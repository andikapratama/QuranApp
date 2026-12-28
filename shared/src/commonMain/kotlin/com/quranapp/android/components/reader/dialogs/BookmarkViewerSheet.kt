package com.quranapp.android.components.reader.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.common.dialogs.AlertDialog
import com.quranapp.android.components.common.dialogs.AlertDialogAction
import com.quranapp.android.components.common.dialogs.AlertDialogActionStyle
import com.quranapp.android.components.reader.ReaderLayoutItem
import com.quranapp.android.components.reader.ReaderPreparedData
import com.quranapp.android.components.reader.ReaderProvider
import com.quranapp.android.components.reader.TextStyleProvider
import com.quranapp.android.components.reader.VerseActionBarMode
import com.quranapp.android.components.reader.VerseView
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.bookmark_add_custom_tag
import com.quranapp.android.generated.resources.bookmark_custom_tag_add
import com.quranapp.android.generated.resources.bookmark_custom_tag_placeholder
import com.quranapp.android.generated.resources.bookmark_note_optional_label
import com.quranapp.android.generated.resources.bookmark_note_placeholder
import com.quranapp.android.generated.resources.bookmark_section_emojis
import com.quranapp.android.generated.resources.bookmark_section_reasons
import com.quranapp.android.generated.resources.bookmark_section_topics
import com.quranapp.android.generated.resources.bookmark_section_your_tags
import com.quranapp.android.generated.resources.bookmark_sheet_saved_label
import com.quranapp.android.generated.resources.dr_icon_check
import com.quranapp.android.generated.resources.dr_icon_delete
import com.quranapp.android.generated.resources.strLabelCancel
import com.quranapp.android.generated.resources.strLabelDone
import com.quranapp.android.generated.resources.strLabelOpenInReader
import com.quranapp.android.generated.resources.strLabelRemove
import com.quranapp.android.generated.resources.strLabelSurah
import com.quranapp.android.generated.resources.strLabelVerseNoWithColon
import com.quranapp.android.generated.resources.strLabelVersesWithColon
import com.quranapp.android.generated.resources.strTitleBookmarkDeleteThis
import com.quranapp.android.generated.resources.strTitleNote
import com.quranapp.android.generated.resources.verses
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.models.BookmarkTagCatalog
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.repository.VerseTopicsRepository
import com.quranapp.android.theme.alpha
import com.quranapp.android.utils.reader.ComposeUiConfig
import com.quranapp.android.utils.reader.LocalVerseActions
import com.quranapp.android.utils.reader.ReaderItemsBuilder
import com.quranapp.android.utils.reader.TextBuilderParams
import com.quranapp.android.utils.reader.factory.ReaderFactory
import com.quranapp.android.viewmodel.ReaderProviderViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

data class BookmarkViewerData(
    val chapterNo: Int,
    val fromVerse: Int,
    val toVerse: Int,
    val showOpenInReaderButton: Boolean = true,
    val startInEditMode: Boolean = false,
)

/**
 * Compact, lazy-friendly Bookmark sheet with 1-tap Quranic topic suggestions,
 * curated respectful emoji tags, custom tags, optional note, and verse preview.
 */
@Composable
fun BookmarkViewerSheet(
    data: BookmarkViewerData?,
    onClose: () -> Unit,
) {
    if (data == null) return

    ReaderProvider {
        BookmarkViewerSheetContent(data, onClose)
    }
}

private enum class BookmarkTab { Details, Verses }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookmarkViewerSheetContent(
    data: BookmarkViewerData,
    onClose: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val viewModel = appViewModel<ReaderProviderViewModel>()

    val textMeasurer = rememberTextMeasurer()
    val colors by rememberUpdatedState(MaterialTheme.colorScheme)
    val type by rememberUpdatedState(MaterialTheme.typography)
    val density = LocalDensity.current
    val verseActions = LocalVerseActions.current
    val appLocale = LocalAppLocale.current
    val langCode = appLocale.language

    val repo = viewModel.userRepository
    val bookmark = repo.getBookmarkFlow(data.chapterNo, data.fromVerse, data.toVerse)
        .collectAsStateWithLifecycle(null).value ?: return

    val allBookmarks by repo.getBookmarksFlow().collectAsStateWithLifecycle(emptyList())

    val chapterNo = bookmark.chapterNo
    val fromVerseNo = bookmark.fromVerseNo
    val toVerseNo = bookmark.toVerseNo

    var selectedTags by remember(bookmark.id) { mutableStateOf(bookmark.tagList()) }
    var note by remember(bookmark.id) { mutableStateOf(bookmark.note.orEmpty()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var chapterName by remember { mutableStateOf("") }
    var suggestedTopics by remember(chapterNo, fromVerseNo, toVerseNo, langCode) {
        mutableStateOf<List<String>>(emptyList())
    }
    var prepared by remember(bookmark.id) { mutableStateOf<ReaderPreparedData?>(null) }
    var selectedTab by remember(data) { mutableStateOf(BookmarkTab.Details) }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(chapterNo) {
        chapterName = withContext(Dispatchers.IO) {
            DatabaseProvider.getQuranRepository().getChapterName(chapterNo)
        }
    }

    LaunchedEffect(chapterNo, fromVerseNo, toVerseNo, langCode) {
        suggestedTopics = VerseTopicsRepository.getSuggestedTopicsForRange(
            chapterNo = chapterNo,
            fromVerse = fromVerseNo,
            toVerse = toVerseNo,
            langCode = langCode,
            limit = 6,
        )
    }

    LaunchedEffect(chapterNo, fromVerseNo, toVerseNo, verseActions, colors, type, density) {
        prepared = withContext(Dispatchers.IO) {
            val params = TextBuilderParams(
                uiConfig = ComposeUiConfig(
                    textMeasurer = textMeasurer,
                    density = density,
                    colors = colors,
                    type = type,
                ),
                verseActions = verseActions,
                arabicEnabled = ReaderPreferences.getArabicTextEnabled(),
                script = ReaderPreferences.getQuranScript(),
                arabicSizeMultiplier = ReaderPreferences.getArabicTextSizeMultiplier(),
                translationSizeMultiplier = ReaderPreferences.getTranslationTextSizeMultiplier(),
                slugs = setOf(ReaderPreferences.primaryTranslationSlug()),
                ligatureConfig = ReaderPreferences.getArabicLigatureConfig(),
            )

            ReaderItemsBuilder.buildQuickReferenceItems(
                params, chapterNo, (fromVerseNo..toVerseNo).toList(),
            )
        }
    }

    val quickReasonTags = remember(langCode) {
        BookmarkTagCatalog.quickReasons.map { it.formattedTag(langCode) }
    }

    // Collect the user's previously used custom tags (excluding presets & current verse's suggestions).
    val existingUserTags = remember(allBookmarks, quickReasonTags, suggestedTopics) {
        val presetLower = (quickReasonTags + suggestedTopics + BookmarkTagCatalog.respectfulEmojis)
            .map { it.lowercase() }
            .toHashSet()
        val freq = LinkedHashMap<String, Int>()
        for (b in allBookmarks) {
            for (tag in b.tagList()) {
                if (tag.lowercase() !in presetLower) {
                    freq[tag] = (freq[tag] ?: 0) + 1
                }
            }
        }
        freq.entries.sortedByDescending { it.value }.map { it.key }.take(12)
    }

    fun persist(tagsToSave: List<String> = selectedTags, noteToSave: String = note) {
        coroutineScope.launch {
            repo.updateBookmark(
                chapterNo = chapterNo,
                fromVerse = fromVerseNo,
                toVerse = toVerseNo,
                note = noteToSave.trim().takeIf { it.isNotEmpty() },
                tags = tagsToSave,
            )
        }
    }

    fun toggleTag(tag: String) {
        val updated = BookmarkTagCatalog.toggleTag(selectedTags, tag)
        selectedTags = updated
        persist(tagsToSave = updated)
    }

    fun dismissAfterPersist() {
        keyboard?.hide()
        persist()
        onClose()
    }

    val verses = prepared?.items.orEmpty().filterIsInstance<ReaderLayoutItem.VerseUI>()

    ModalBottomSheet(
        onDismissRequest = ::dismissAfterPersist,
        sheetState = sheetState,
        sheetGesturesEnabled = true,
        scrimColor = colorScheme.scrim.alpha(0.5f),
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        dragHandle = null,
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom) },
    ) {
        AlertDialog(
            isOpen = showDeleteConfirm,
            onClose = { showDeleteConfirm = false },
            title = stringResource(Res.string.strTitleBookmarkDeleteThis),
            actions = listOf(
                AlertDialogAction(stringResource(Res.string.strLabelCancel)) {
                    showDeleteConfirm = false
                },
                AlertDialogAction(
                    text = stringResource(Res.string.strLabelRemove),
                    style = AlertDialogActionStyle.Danger,
                    onClick = {
                        coroutineScope.launch {
                            val message = repo.removeFromBookmark(chapterNo, fromVerseNo, toVerseNo)
                            Platform.messages.show(getString(message.messageRes))
                            onClose()
                        }
                    },
                ),
            ),
        )

        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
        ) {
            BookmarkHeader(
                chapterName = chapterName,
                fromVerseNo = fromVerseNo,
                toVerseNo = toVerseNo,
                onDelete = { showDeleteConfirm = true },
            )

            SecondaryTabRow(selectedTabIndex = selectedTab.ordinal) {
                Tab(
                    selected = selectedTab == BookmarkTab.Details,
                    onClick = { selectedTab = BookmarkTab.Details },
                    text = { Text(stringResource(Res.string.strTitleNote)) },
                )
                Tab(
                    selected = selectedTab == BookmarkTab.Verses,
                    onClick = { selectedTab = BookmarkTab.Verses },
                    text = { Text(stringResource(Res.string.verses)) },
                )
            }

            HorizontalDivider()

            when (selectedTab) {
                BookmarkTab.Details -> Box(Modifier.weight(1f)) {
                    BookmarkTagsAndNoteTab(
                        selectedTags = selectedTags,
                        suggestedTopics = suggestedTopics,
                        quickReasonTags = quickReasonTags,
                        existingUserTags = existingUserTags,
                        note = note,
                        onToggleTag = ::toggleTag,
                        onAddCustomTag = { customTag ->
                            val clean = BookmarkTagCatalog.sanitizeTag(customTag)
                            if (clean.isNotEmpty() && !BookmarkTagCatalog.containsTag(selectedTags, clean)) {
                                val updated = selectedTags + clean
                                selectedTags = updated
                                persist(tagsToSave = updated)
                            }
                        },
                        onNoteChange = { note = it },
                        onNoteDone = {
                            keyboard?.hide()
                            persist()
                        },
                    )
                }

                BookmarkTab.Verses -> Box(Modifier.weight(1f)) {
                    BookmarkVersesTab(
                        prepared = prepared,
                        verses = verses,
                    )
                }
            }

            HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.5f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (data.showOpenInReaderButton) {
                    Button(
                        onClick = {
                            persist()
                            Platform.navigator.navigate(
                                AppRoute.Reader(
                                    ReaderFactory.verseRange(
                                        chapterNo,
                                        fromVerseNo,
                                        toVerseNo,
                                    )
                                )
                            )
                            onClose()
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(Res.string.strLabelOpenInReader))
                    }
                } else {
                    Button(
                        onClick = ::dismissAfterPersist,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(Res.string.strLabelDone))
                    }
                }
            }
        }
    }
}

@Composable
private fun BookmarkHeader(
    chapterName: String,
    fromVerseNo: Int,
    toVerseNo: Int,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.bookmark_sheet_saved_label),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
            )
            Text(
                text = stringResource(Res.string.strLabelSurah, chapterName),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            Text(
                text = if (fromVerseNo == toVerseNo) {
                    stringResource(Res.string.strLabelVerseNoWithColon, fromVerseNo)
                } else {
                    stringResource(
                        Res.string.strLabelVersesWithColon,
                        fromVerseNo,
                        toVerseNo,
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }

        IconButton(onClick = onDelete) {
            Icon(
                painterResource(Res.drawable.dr_icon_delete),
                stringResource(Res.string.strLabelRemove),
                tint = colorScheme.error,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookmarkTagsAndNoteTab(
    selectedTags: List<String>,
    suggestedTopics: List<String>,
    quickReasonTags: List<String>,
    existingUserTags: List<String>,
    note: String,
    onToggleTag: (String) -> Unit,
    onAddCustomTag: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onNoteDone: () -> Unit,
) {
    var showCustomInput by remember { mutableStateOf(false) }
    var customDraft by remember { mutableStateOf("") }
    var customEmoji by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Suggested Quranic topics for THIS verse (auto-loaded from verse_topics.tsv)
        if (suggestedTopics.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(Res.string.bookmark_section_topics),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggestedTopics.forEach { topic ->
                        val isSelected = BookmarkTagCatalog.containsTag(selectedTags, topic)
                        BookmarkSelectableChip(
                            label = topic,
                            selected = isSelected,
                            onClick = { onToggleTag(topic) },
                        )
                    }
                }
            }
        }

        // 2. Quick respectful emoji reasons (1-tap categorization)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.bookmark_section_reasons),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickReasonTags.forEach { reason ->
                    val isSelected = BookmarkTagCatalog.containsTag(selectedTags, reason)
                    BookmarkSelectableChip(
                        label = reason,
                        selected = isSelected,
                        onClick = { onToggleTag(reason) },
                    )
                }
            }
        }

        // 3. Curated respectful emojis (pure emoji tags — zero disrespectful emojis)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.bookmark_section_emojis),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BookmarkTagCatalog.respectfulEmojis.forEach { emoji ->
                    val isSelected = BookmarkTagCatalog.containsTag(selectedTags, emoji)
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) colorScheme.primary else colorScheme.outlineVariant.alpha(0.6f),
                        ),
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { onToggleTag(emoji) },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = emoji,
                                fontSize = 18.sp,
                            )
                        }
                    }
                }
            }
        }

        // 4. User's own previously created tags + "+ Custom" creator
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.bookmark_section_your_tags),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )

            // Include any custom tags currently active on this bookmark too
            val combinedUserTags = remember(existingUserTags, selectedTags, suggestedTopics, quickReasonTags) {
                val knownLower = (suggestedTopics + quickReasonTags + BookmarkTagCatalog.respectfulEmojis)
                    .map { it.lowercase() }
                    .toHashSet()
                val merged = LinkedHashMap<String, String>()
                for (t in selectedTags + existingUserTags) {
                    val low = t.lowercase()
                    if (low !in knownLower && low !in merged) {
                        merged[low] = t
                    }
                }
                merged.values.toList()
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                combinedUserTags.forEach { tag ->
                    val isSelected = BookmarkTagCatalog.containsTag(selectedTags, tag)
                    BookmarkSelectableChip(
                        label = tag,
                        selected = isSelected,
                        onClick = { onToggleTag(tag) },
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = if (showCustomInput) colorScheme.secondaryContainer else colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, colorScheme.primary.alpha(0.45f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showCustomInput = !showCustomInput },
                ) {
                    Text(
                        text = stringResource(Res.string.bookmark_add_custom_tag),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }

            if (showCustomInput) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.surfaceContainerLow)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Optional respectful emoji prefix picker for the custom tag
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        BookmarkTagCatalog.respectfulEmojis.take(14).forEach { emoji ->
                            val picked = customEmoji == emoji
                            Surface(
                                shape = CircleShape,
                                color = if (picked) colorScheme.primaryContainer else colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (picked) colorScheme.primary else colorScheme.outlineVariant.alpha(0.45f),
                                ),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable { customEmoji = if (picked) null else emoji },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = emoji, fontSize = 15.sp)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = customDraft,
                            onValueChange = { customDraft = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            placeholder = {
                                Text(
                                    text = stringResource(Res.string.bookmark_custom_tag_placeholder),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            },
                            leadingIcon = customEmoji?.let { picked ->
                                { Text(text = picked, fontSize = 16.sp) }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    val candidate = listOfNotNull(customEmoji, customDraft.trim().takeIf { it.isNotEmpty() })
                                        .joinToString(" ")
                                    if (candidate.isNotBlank()) {
                                        onAddCustomTag(candidate)
                                        customDraft = ""
                                        customEmoji = null
                                        showCustomInput = false
                                    }
                                }
                            ),
                        )

                        TextButton(
                            onClick = {
                                val candidate = listOfNotNull(customEmoji, customDraft.trim().takeIf { it.isNotEmpty() })
                                    .joinToString(" ")
                                if (candidate.isNotBlank()) {
                                    onAddCustomTag(candidate)
                                    customDraft = ""
                                    customEmoji = null
                                    showCustomInput = false
                                }
                            },
                            enabled = customDraft.isNotBlank() || customEmoji != null,
                        ) {
                            Text(stringResource(Res.string.bookmark_custom_tag_add))
                        }
                    }
                }
            }
        }

        // 5. Optional Note (never auto-focused — purely optional for when the user feels like writing)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.bookmark_note_optional_label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 84.dp),
                placeholder = {
                    Text(
                        text = stringResource(Res.string.bookmark_note_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onNoteDone() }),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun BookmarkSelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            color = if (selected) colorScheme.primary else colorScheme.outlineVariant.alpha(0.65f),
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (selected) {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_check),
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun BookmarkVersesTab(
    prepared: ReaderPreparedData?,
    verses: List<ReaderLayoutItem.VerseUI>,
) {
    if (prepared == null) {
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    TextStyleProvider(prepared.textStyles) {
        LazyColumn(modifier = Modifier.fillMaxHeight()) {
            itemsIndexed(verses, key = { _, verseUi -> verseUi.key }) { index, verseUi ->
                VerseView(
                    verseUi = verseUi,
                    isBookmarked = false,
                    showDivider = index < verses.lastIndex,
                    actionBarMode = VerseActionBarMode.Minimal,
                )
            }
        }
    }
}
