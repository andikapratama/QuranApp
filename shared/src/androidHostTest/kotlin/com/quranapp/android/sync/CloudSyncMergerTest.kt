package com.quranapp.android.sync

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudSyncMergerTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun mergePicksNewerMainHistoryAndUnionsRecentHistories() {
        val local = CloudSyncPayload(
            updatedAtMillis = 1_000L,
            mainHistory = SyncedReadHistoryItem(
                readType = "chapter",
                readerMode = "guided",
                chapterNo = 2,
                fromVerseNo = 10,
                toVerseNo = 10,
                datetime = 1_000L,
                isMain = true,
            ),
            recentHistories = listOf(
                SyncedReadHistoryItem(
                    readType = "chapter",
                    readerMode = "guided",
                    chapterNo = 1,
                    fromVerseNo = 7,
                    toVerseNo = 7,
                    datetime = 900L,
                )
            ),
        )
        val remote = CloudSyncPayload(
            updatedAtMillis = 2_000L,
            mainHistory = SyncedReadHistoryItem(
                readType = "chapter",
                readerMode = "guided",
                chapterNo = 2,
                fromVerseNo = 45,
                toVerseNo = 45,
                datetime = 2_000L,
                isMain = true,
            ),
            recentHistories = listOf(
                SyncedReadHistoryItem(
                    readType = "chapter",
                    readerMode = "guided",
                    chapterNo = 18,
                    fromVerseNo = 10,
                    toVerseNo = 10,
                    datetime = 1_800L,
                ),
                SyncedReadHistoryItem(
                    readType = "chapter",
                    readerMode = "guided",
                    chapterNo = 1,
                    fromVerseNo = 7,
                    toVerseNo = 7,
                    datetime = 1_500L, // newer duplicate of 1:7
                ),
            ),
        )

        val merged = CloudSyncMerger.merge(local, remote, nowMillis = 2_500L)

        assertEquals(45, merged.mainHistory?.fromVerseNo)
        assertEquals(2, merged.recentHistories.size)
        assertEquals(18, merged.recentHistories[0].chapterNo)
        assertEquals(1_500L, merged.recentHistories[1].datetime)
    }

    @Test
    fun mergeUnionsTajweedProgressAndBookmarks() {
        val local = CloudSyncPayload(
            tajweed = SyncedTajweedProgress(
                completedLessonIds = setOf("iqlab", "qalqalah_sughra"),
                quizzesCompleted = 3,
            ),
            bookmarks = listOf(
                SyncedBookmark(
                    id = "b1",
                    chapterNumber = 2,
                    startVerseNumber = 255,
                    endVerseNumber = 255,
                    note = "Old note",
                    updatedAtMillis = 100L,
                )
            ),
            settings = SyncedReaderSettings(
                updatedAtMillis = 500L,
                scriptCode = "uthmani",
            ),
        )
        val remote = CloudSyncPayload(
            tajweed = SyncedTajweedProgress(
                completedLessonIds = setOf("qalqalah_sughra", "mad_lazim"),
                quizzesCompleted = 5,
            ),
            bookmarks = listOf(
                SyncedBookmark(
                    id = "b1",
                    chapterNumber = 2,
                    startVerseNumber = 255,
                    endVerseNumber = 255,
                    note = "Updated note",
                    updatedAtMillis = 200L,
                ),
                SyncedBookmark(
                    id = "b2",
                    chapterNumber = 18,
                    startVerseNumber = 1,
                    endVerseNumber = 10,
                    updatedAtMillis = 150L,
                ),
            ),
            settings = SyncedReaderSettings(
                updatedAtMillis = 900L,
                scriptCode = "lpmq_msi",
            ),
        )

        val merged = CloudSyncMerger.merge(local, remote, nowMillis = 1_000L)

        assertEquals(setOf("iqlab", "qalqalah_sughra", "mad_lazim"), merged.tajweed.completedLessonIds)
        assertEquals(5, merged.tajweed.quizzesCompleted)
        assertEquals(2, merged.bookmarks.size)
        assertEquals("Updated note", merged.bookmarks.first { it.id == "b1" }.note)
        assertEquals("lpmq_msi", merged.settings?.scriptCode)

        // Round-trip serialization
        val raw = json.encodeToString(CloudSyncPayload.serializer(), merged)
        val decoded = json.decodeFromString(CloudSyncPayload.serializer(), raw)
        assertEquals(merged, decoded)
        assertTrue(raw.contains("lpmq_msi"))

        // Backward compatibility: older Drive payloads containing favouriteChapters still decode cleanly
        val legacyRaw = """{"version":1,"updatedAtMillis":1000,"favouriteChapters":[1,36]}"""
        val legacyDecoded = json.decodeFromString(CloudSyncPayload.serializer(), legacyRaw)
        assertEquals(1_000L, legacyDecoded.updatedAtMillis)
    }
}
