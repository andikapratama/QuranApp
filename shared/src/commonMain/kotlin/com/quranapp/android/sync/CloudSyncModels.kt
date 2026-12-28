package com.quranapp.android.sync

import com.quranapp.android.backup.BackupBookmark
import com.quranapp.android.backup.BackupCollection
import com.quranapp.android.backup.BackupCollectionItem
import com.quranapp.android.db.entities.user.BookmarkEntity
import com.quranapp.android.db.entities.user.ReadHistoryEntity
import com.quranapp.android.reader.guided.GuidedColorVisionMode
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedTranslationMode
import com.quranapp.android.reader.guided.GuidedTransliterationMode
import com.quranapp.android.reader.guided.GuidedTransliterationStyle
import com.quranapp.android.reader.guided.WaqafLevel
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class CloudSyncPayload(
    val version: Int = CURRENT_VERSION,
    val updatedAtMillis: Long = 0L,
    val mainHistory: SyncedReadHistoryItem? = null,
    val recentHistories: List<SyncedReadHistoryItem> = emptyList(),
    val bookmarks: List<SyncedBookmark> = emptyList(),
    val collections: List<SyncedCollection> = emptyList(),
    val favouriteChapters: List<Int> = emptyList(),
    val tajweed: SyncedTajweedProgress = SyncedTajweedProgress(),
    val settings: SyncedReaderSettings? = null,
) {
    companion object {
        const val CURRENT_VERSION = 1
    }
}

@Serializable
data class SyncedBookmark(
    val id: String? = null,
    val chapterNumber: Int,
    val startVerseNumber: Int,
    val endVerseNumber: Int,
    val note: String? = null,
    val createdAtMillis: Long? = null,
    val updatedAtMillis: Long? = null,
    val tags: List<String> = emptyList(),
) {
    fun key(): String = id?.takeIf { it.isNotBlank() } ?: "$chapterNumber:$startVerseNumber-$endVerseNumber"

    fun toBackupBookmark(): BackupBookmark = BackupBookmark(
        id = id,
        chapterNumber = chapterNumber,
        startVerseNumber = startVerseNumber,
        endVerseNumber = endVerseNumber,
        note = note,
        createdAt = createdAtMillis?.let { Instant.fromEpochMilliseconds(it) },
        updatedAt = updatedAtMillis?.let { Instant.fromEpochMilliseconds(it) },
        legacyCreatedAtText = null,
        tags = tags,
    )

    companion object {
        fun fromEntity(entity: BookmarkEntity): SyncedBookmark = SyncedBookmark(
            id = entity.stableId.takeIf { it.isNotBlank() },
            chapterNumber = entity.chapterNo,
            startVerseNumber = entity.fromVerseNo,
            endVerseNumber = entity.toVerseNo,
            note = entity.note,
            createdAtMillis = entity.dateTime,
            updatedAtMillis = entity.updatedAt,
            tags = entity.tagList(),
        )
    }
}

@Serializable
data class SyncedCollectionItem(
    val chapterNumber: Int,
    val verseNumber: Int,
    val note: String? = null,
    val position: Int = 0,
    val addedAtMillis: Long? = null,
) {
    fun toBackupItem(): BackupCollectionItem = BackupCollectionItem(
        chapterNumber = chapterNumber,
        verseNumber = verseNumber,
        note = note,
        position = position,
        addedAt = addedAtMillis?.let { Instant.fromEpochMilliseconds(it) },
    )

    companion object {
        fun fromBackup(item: BackupCollectionItem): SyncedCollectionItem = SyncedCollectionItem(
            chapterNumber = item.chapterNumber,
            verseNumber = item.verseNumber,
            note = item.note,
            position = item.position,
            addedAtMillis = item.addedAt?.toEpochMilliseconds(),
        )
    }
}

@Serializable
data class SyncedCollection(
    val id: String? = null,
    val name: String,
    val description: String? = null,
    val iconKey: String? = null,
    val color: String? = null,
    val sortIndex: Int? = null,
    val createdAtMillis: Long? = null,
    val updatedAtMillis: Long? = null,
    val items: List<SyncedCollectionItem> = emptyList(),
) {
    fun key(): String = id?.takeIf { it.isNotBlank() } ?: name.trim().lowercase()

    fun toBackupCollection(): BackupCollection = BackupCollection(
        id = id,
        name = name,
        description = description,
        iconKey = iconKey,
        color = color,
        sortIndex = sortIndex,
        createdAt = createdAtMillis?.let { Instant.fromEpochMilliseconds(it) },
        updatedAt = updatedAtMillis?.let { Instant.fromEpochMilliseconds(it) },
        timestampsTrusted = true,
        items = items.map { it.toBackupItem() },
    )

    companion object {
        fun fromBackup(col: BackupCollection): SyncedCollection = SyncedCollection(
            id = col.id,
            name = col.name,
            description = col.description,
            iconKey = col.iconKey,
            color = col.color,
            sortIndex = col.sortIndex,
            createdAtMillis = col.createdAt?.toEpochMilliseconds(),
            updatedAtMillis = col.updatedAt?.toEpochMilliseconds(),
            items = col.items.map { SyncedCollectionItem.fromBackup(it) },
        )
    }
}

@Serializable
data class SyncedReadHistoryItem(
    val readType: String,
    val readerMode: String,
    val divisionNo: Int = 0,
    val chapterNo: Int = 0,
    val fromVerseNo: Int = 0,
    val toVerseNo: Int = 0,
    val mushafCode: String? = null,
    val mushafVariant: String? = null,
    val pageNo: Int? = null,
    val datetime: Long = 0L,
    val isMain: Boolean = false,
) {
    fun dedupKey(): String =
        "$readType|$readerMode|$divisionNo|$chapterNo|$fromVerseNo|$toVerseNo|${pageNo ?: -1}"

    fun toEntity(): ReadHistoryEntity = ReadHistoryEntity(
        readType = readType,
        readerMode = readerMode,
        divisionNo = divisionNo,
        chapterNo = chapterNo,
        fromVerseNo = fromVerseNo,
        toVerseNo = toVerseNo,
        mushafCode = mushafCode,
        mushafVariant = mushafVariant,
        pageNo = pageNo,
        datetime = datetime,
        isMain = isMain,
    )

    companion object {
        fun fromEntity(entity: ReadHistoryEntity): SyncedReadHistoryItem = SyncedReadHistoryItem(
            readType = entity.readType,
            readerMode = entity.readerMode,
            divisionNo = entity.divisionNo,
            chapterNo = entity.chapterNo,
            fromVerseNo = entity.fromVerseNo,
            toVerseNo = entity.toVerseNo,
            mushafCode = entity.mushafCode,
            mushafVariant = entity.mushafVariant,
            pageNo = entity.pageNo,
            datetime = entity.datetime,
            isMain = entity.isMain,
        )
    }
}

@Serializable
data class SyncedTajweedProgress(
    val completedLessonIds: Set<String> = emptySet(),
    val quizzesCompleted: Int = 0,
)

@Serializable
data class SyncedReaderSettings(
    val updatedAtMillis: Long = 0L,
    val readerMode: String = "guided",
    val scriptCode: String = "uthmani",
    val scriptVariant: String? = null,
    val arabicTextSizeMult: Float = 1.0f,
    val translationTextSizeMult: Float = 1.0f,
    val translationSlugs: Set<String> = emptySet(),
    val disableArabicLigatures: Boolean = false,
    val arabicLigaturesMask: Int? = null,
    val guidedPreset: Int = GuidedAssistPreset.EASY.level,
    val guidedWaqafLevel: Int = WaqafLevel.EASY.level,
    val guidedSilentDimAlpha: Float = 0.18f,
    val guidedDimLafdzulJalalahAlif: Boolean = true,
    val guidedStopHarakahDim: Boolean = true,
    val guidedDimTaMarbutahDots: Boolean = true,
    val guidedDimTanwinIdgham: Boolean = true,
    val guidedDimTanwinMadIwad: Boolean = true,
    val guidedDimTanwinNunWiqayah: Boolean = true,
    val guidedDimIqlabSilentNun: Boolean = true,
    val guidedDimIdghamKamilNun: Boolean = true,
    val guidedHighlightSadSinCue: Boolean = true,
    val guidedHighlightGharibMarks: Boolean = true,
    val guidedGhostVowels: Boolean = true,
    val guidedShowCuePhoneticLabels: Boolean = false,
    val guidedShowGharibCues: Boolean = true,
    val guidedBoldMadd6Wave: Boolean = true,
    val guidedShowMadd456: Boolean = false,
    val guidedShowMadd4OnlyWhenNoWave: Boolean = false,
    val guidedShowMadd2: Boolean = false,
    val guidedChunkGapDp: Float = 16f,
    val guidedChunkBoxes: Boolean = true,
    val guidedContinuousFlow: Boolean = false,
    val guidedLatinVerseNumbers: Boolean = false,
    val guidedGhunnahAccent: Boolean = true,
    val guidedQalqalahDot: Boolean = true,
    val guidedColorVisionMode: String = GuidedColorVisionMode.DEFAULT.key,
    val guidedPointerFocus: Boolean = false,
    val guidedTransliterationMode: String = GuidedTransliterationMode.ON_FOCUS.key,
    val guidedTransliterationStyle: String? = null,
    val guidedTranslationMode: String = GuidedTranslationMode.ON_FOCUS.key,
    val guidedCustomPresetJson: String? = null,
) {
    fun toGuidedConfig(): GuidedReadingConfig = GuidedReadingConfig(
        preset = GuidedAssistPreset.fromLevel(guidedPreset),
        waqafLevel = WaqafLevel.fromLevel(guidedWaqafLevel),
        silentDimAlpha = guidedSilentDimAlpha,
        dimLafdzulJalalahAlif = guidedDimLafdzulJalalahAlif,
        stopHarakahDimEnabled = guidedStopHarakahDim,
        dimTaMarbutahDots = guidedDimTaMarbutahDots,
        dimTanwinIdgham = guidedDimTanwinIdgham,
        dimTanwinMadIwad = guidedDimTanwinMadIwad,
        dimTanwinNunWiqayah = guidedDimTanwinNunWiqayah,
        dimIqlabSilentNun = guidedDimIqlabSilentNun,
        dimIdghamKamilNun = guidedDimIdghamKamilNun,
        highlightSadSinCue = guidedHighlightSadSinCue,
        highlightGharibMarks = guidedHighlightGharibMarks,
        ghostVowelsEnabled = guidedGhostVowels,
        showGharibCues = guidedShowGharibCues,
        boldMadd6WaveEnabled = guidedBoldMadd6Wave,
        chunkGapDp = guidedChunkGapDp,
        chunkBoxesEnabled = guidedChunkBoxes,
        useLatinVerseNumbers = guidedLatinVerseNumbers,
        ghunnahAccentEnabled = guidedGhunnahAccent,
        qalqalahDotEnabled = guidedQalqalahDot,
        colorVisionMode = GuidedColorVisionMode.fromKey(guidedColorVisionMode),
        pointerFocusEnabled = guidedPointerFocus,
        transliterationMode = GuidedTransliterationMode.fromKey(guidedTransliterationMode),
        transliterationStyle = GuidedTransliterationStyle.fromKey(guidedTransliterationStyle),
        translationMode = GuidedTranslationMode.fromKey(guidedTranslationMode),
    )
}
