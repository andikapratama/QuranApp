package com.quranapp.android.repository

import com.quranapp.android.platform.Platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Lightweight offline lookup of Quranic themes & topics per verse, extracted and cleaned
 * from the bundled `topics/verse_topics.tsv` asset (~104 KB, covering 92%+ of ayahs).
 *
 * Strictly powers 1-tap bookmark categorization (no standalone Topics Explorer).
 */
object VerseTopicsRepository {
    private const val ASSET_PATH = "topics/verse_topics.tsv"

    internal data class TopicEntry(
        val en: String,
        val id: String?,
    ) {
        fun labelForLanguage(langCode: String): String {
            return if (langCode.startsWith("id", ignoreCase = true) || langCode.startsWith("in", ignoreCase = true)) {
                id?.takeIf { it.isNotBlank() } ?: en
            } else {
                en
            }
        }
    }

    internal data class ParsedIndex(
        val topics: List<TopicEntry>,
        val topicsByAyahId: Map<Int, IntArray>,
        val fallbackByChapter: Map<Int, IntArray>,
    )

    private val loadMutex = Mutex()
    private var cachedIndex: ParsedIndex? = null

    /**
     * Returns up to [limit] clean, localized topic labels suggested for the given verse.
     * Falls back to the surah's top themes when a specific ayah has no direct topic mapping.
     */
    suspend fun getSuggestedTopics(
        chapterNo: Int,
        verseNo: Int,
        langCode: String,
        limit: Int = 5,
    ): List<String> {
        val index = ensureLoaded() ?: return emptyList()
        val ayahId = chapterNo * 1000 + verseNo
        val ids = index.topicsByAyahId[ayahId]
            ?: index.fallbackByChapter[chapterNo]
            ?: return emptyList()

        val result = ArrayList<String>(minOf(limit, ids.size))
        for (topicIdx in ids) {
            if (result.size >= limit) break
            val entry = index.topics.getOrNull(topicIdx) ?: continue
            val label = entry.labelForLanguage(langCode)
            if (label.isNotBlank() && result.none { it.equals(label, ignoreCase = true) }) {
                result += label
            }
        }
        return result
    }

    /**
     * Returns up to [limit] suggested topics for a verse range (deduped across verses in range).
     */
    suspend fun getSuggestedTopicsForRange(
        chapterNo: Int,
        fromVerse: Int,
        toVerse: Int,
        langCode: String,
        limit: Int = 6,
    ): List<String> {
        if (fromVerse == toVerse) {
            return getSuggestedTopics(chapterNo, fromVerse, langCode, limit)
        }
        val index = ensureLoaded() ?: return emptyList()
        val counts = LinkedHashMap<Int, Int>()
        for (v in fromVerse..minOf(toVerse, fromVerse + 10)) {
            val ids = index.topicsByAyahId[chapterNo * 1000 + v] ?: continue
            for (topicIdx in ids) {
                counts[topicIdx] = (counts[topicIdx] ?: 0) + 1
            }
        }
        val sortedIds = if (counts.isNotEmpty()) {
            counts.entries.sortedByDescending { it.value }.map { it.key }
        } else {
            index.fallbackByChapter[chapterNo]?.toList().orEmpty()
        }
        val result = ArrayList<String>(minOf(limit, sortedIds.size))
        for (topicIdx in sortedIds) {
            if (result.size >= limit) break
            val entry = index.topics.getOrNull(topicIdx) ?: continue
            val label = entry.labelForLanguage(langCode)
            if (label.isNotBlank() && result.none { it.equals(label, ignoreCase = true) }) {
                result += label
            }
        }
        return result
    }

    private suspend fun ensureLoaded(): ParsedIndex? {
        cachedIndex?.let { return it }
        return loadMutex.withLock {
            cachedIndex?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = Platform.assets.readAssetText(ASSET_PATH)
                    parse(raw)
                }.getOrNull()
            }
            if (loaded != null) {
                cachedIndex = loaded
            }
            loaded
        }
    }

    internal fun parse(raw: String): ParsedIndex {
        val topics = ArrayList<TopicEntry>(900)
        val byAyah = HashMap<Int, IntArray>(6000)
        val chapterFreq = HashMap<Int, HashMap<Int, Int>>(114)

        var section = 0 // 1 = TOPICS, 2 = VERSES
        for (line in raw.lineSequence()) {
            if (line.isEmpty()) continue
            when (line) {
                "#TOPICS" -> {
                    section = 1
                    continue
                }
                "#VERSES" -> {
                    section = 2
                    continue
                }
            }
            when (section) {
                1 -> {
                    val parts = line.split('\t')
                    if (parts.size >= 2) {
                        val en = parts[1].trim()
                        val id = parts.getOrNull(2)?.trim()?.takeIf { it.isNotEmpty() }
                        topics += TopicEntry(en = en, id = id)
                    }
                }
                2 -> {
                    val tab = line.indexOf('\t')
                    if (tab <= 0) continue
                    val ayahId = line.substring(0, tab).toIntOrNull() ?: continue
                    val idStr = line.substring(tab + 1)
                    if (idStr.isEmpty()) continue
                    val split = idStr.split(',')
                    val arr = IntArray(split.size)
                    var count = 0
                    val chapterNo = ayahId / 1000
                    val freqMap = chapterFreq.getOrPut(chapterNo) { HashMap() }
                    for (s in split) {
                        val idx = s.toIntOrNull() ?: continue
                        arr[count++] = idx
                        freqMap[idx] = (freqMap[idx] ?: 0) + 1
                    }
                    if (count > 0) {
                        byAyah[ayahId] = if (count == arr.size) arr else arr.copyOf(count)
                    }
                }
            }
        }

        val fallback = HashMap<Int, IntArray>(chapterFreq.size)
        for ((chapterNo, freqs) in chapterFreq) {
            val top = freqs.entries
                .sortedByDescending { it.value }
                .take(4)
                .map { it.key }
                .toIntArray()
            if (top.isNotEmpty()) {
                fallback[chapterNo] = top
            }
        }

        return ParsedIndex(
            topics = topics,
            topicsByAyahId = byAyah,
            fallbackByChapter = fallback,
        )
    }
}
