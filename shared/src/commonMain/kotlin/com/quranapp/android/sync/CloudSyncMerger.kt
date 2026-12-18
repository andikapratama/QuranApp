package com.quranapp.android.sync

/**
 * Pure deterministic 2-way merger for cross-device Google Drive sync.
 *
 * Rules:
 * - Main Last Read: newest timestamp wins.
 * - Recent Read History: merged by dedup key, keeping latest timestamp per entry (capped at 20).
 * - Tajweed Progress: union of completed lessons + max quiz count (never loses learning progress).
 * - Favourite Surahs: order-preserving union.
 * - Bookmarks & Collections: union keyed by UUID/verse range, keeping newest `updatedAtMillis`.
 * - Guided & Reader Settings: newest `updatedAtMillis` wins.
 */
object CloudSyncMerger {
    private const val MAX_RECENT_HISTORIES = 20

    fun merge(
        local: CloudSyncPayload,
        remote: CloudSyncPayload,
        nowMillis: Long,
    ): CloudSyncPayload {
        val mergedMain = pickNewerHistory(local.mainHistory, remote.mainHistory)

        val historyByKey = LinkedHashMap<String, SyncedReadHistoryItem>()
        for (item in (local.recentHistories + remote.recentHistories)) {
            val key = item.dedupKey()
            val existing = historyByKey[key]
            if (existing == null || item.datetime > existing.datetime) {
                historyByKey[key] = item.copy(isMain = false)
            }
        }
        val mergedRecent = historyByKey.values
            .sortedByDescending { it.datetime }
            .take(MAX_RECENT_HISTORIES)

        val mergedBookmarks = mergeBookmarks(local.bookmarks, remote.bookmarks)
        val mergedCollections = mergeCollections(local.collections, remote.collections)

        val mergedFavourites = LinkedHashSet<Int>().apply {
            addAll(local.favouriteChapters)
            addAll(remote.favouriteChapters)
        }.toList()

        val mergedTajweed = SyncedTajweedProgress(
            completedLessonIds = local.tajweed.completedLessonIds + remote.tajweed.completedLessonIds,
            quizzesCompleted = maxOf(local.tajweed.quizzesCompleted, remote.tajweed.quizzesCompleted),
        )

        val mergedSettings = pickNewerSettings(local.settings, remote.settings)

        return CloudSyncPayload(
            version = CloudSyncPayload.CURRENT_VERSION,
            updatedAtMillis = maxOf(nowMillis, local.updatedAtMillis, remote.updatedAtMillis),
            mainHistory = mergedMain,
            recentHistories = mergedRecent,
            bookmarks = mergedBookmarks,
            collections = mergedCollections,
            favouriteChapters = mergedFavourites,
            tajweed = mergedTajweed,
            settings = mergedSettings,
        )
    }

    private fun pickNewerHistory(
        a: SyncedReadHistoryItem?,
        b: SyncedReadHistoryItem?,
    ): SyncedReadHistoryItem? = when {
        a == null -> b
        b == null -> a
        b.datetime > a.datetime -> b
        else -> a
    }

    private fun pickNewerSettings(
        local: SyncedReaderSettings?,
        remote: SyncedReaderSettings?,
    ): SyncedReaderSettings? = when {
        local == null -> remote
        remote == null -> local
        remote.updatedAtMillis > local.updatedAtMillis -> remote
        else -> local
    }

    private fun mergeBookmarks(
        local: List<SyncedBookmark>,
        remote: List<SyncedBookmark>,
    ): List<SyncedBookmark> {
        val byKey = LinkedHashMap<String, SyncedBookmark>()
        for (item in (local + remote)) {
            val key = item.key()
            val existing = byKey[key]
            if (existing == null) {
                byKey[key] = item
            } else {
                val existingTime = existing.updatedAtMillis ?: existing.createdAtMillis ?: 0L
                val incomingTime = item.updatedAtMillis ?: item.createdAtMillis ?: 0L
                if (incomingTime > existingTime) {
                    byKey[key] = item
                }
            }
        }
        return byKey.values.toList()
    }

    private fun mergeCollections(
        local: List<SyncedCollection>,
        remote: List<SyncedCollection>,
    ): List<SyncedCollection> {
        val byKey = LinkedHashMap<String, SyncedCollection>()
        for (col in (local + remote)) {
            val key = col.key()
            val existing = byKey[key]
            if (existing == null) {
                byKey[key] = col
            } else {
                val existingTime = existing.updatedAtMillis ?: existing.createdAtMillis ?: 0L
                val incomingTime = col.updatedAtMillis ?: col.createdAtMillis ?: 0L
                val newer = if (incomingTime > existingTime) col else existing
                val mergedItems = LinkedHashMap<Pair<Int, Int>, SyncedCollectionItem>()
                for (it in (existing.items + col.items)) {
                    val itemKey = it.chapterNumber to it.verseNumber
                    val cur = mergedItems[itemKey]
                    if (cur == null || (it.addedAtMillis ?: 0L) > (cur.addedAtMillis ?: 0L)) {
                        mergedItems[itemKey] = it
                    }
                }
                byKey[key] = newer.copy(items = mergedItems.values.toList())
            }
        }
        return byKey.values.toList()
    }
}
