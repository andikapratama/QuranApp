package com.quranapp.android.utils.chapterInfo

import com.quranapp.android.api.JsonHelper
import com.quranapp.android.platform.Platform
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BundledChapterInfoEntry(
    val source: String = "",
    @SerialName("short_text")
    val shortText: String = "",
    val text: String = "",
) {
    fun primaryContent(): String =
        text.trim().ifEmpty { shortText.trim() }
}

/**
 * Loads and caches bundled offline Surah Info (`files/chapter_info/chapter_info_{en|id}.json`)
 * so Surah Info opens instantaneously without network or WebView overhead.
 */
object ChapterInfoRepository {
    private val loadMutex = Mutex()
    private val cache = HashMap<String, Map<Int, BundledChapterInfoEntry>>()

    fun normalizeBundledLanguage(language: String?): String {
        val code = language?.trim()?.lowercase()?.substringBefore('-')?.substringBefore('_')
        return if (code == "id" || code == "in") "id" else "en"
    }

    fun getCached(chapterNo: Int, language: String?): BundledChapterInfoEntry? {
        val lang = normalizeBundledLanguage(language)
        return cache[lang]?.get(chapterNo)
    }

    suspend fun getChapterInfo(chapterNo: Int, language: String?): BundledChapterInfoEntry? {
        val lang = normalizeBundledLanguage(language)
        cache[lang]?.let { map -> return map[chapterNo] }

        val loaded = loadMutex.withLock {
            cache[lang]?.let { return@withLock it }

            val raw = runCatching {
                Platform.assets.readAssetText("chapter_info/chapter_info_$lang.json")
            }.getOrNull().orEmpty()

            val parsed = if (raw.isNotBlank()) {
                runCatching {
                    JsonHelper.json.decodeFromString<Map<String, BundledChapterInfoEntry>>(raw)
                        .mapNotNull { (k, v) -> k.toIntOrNull()?.let { it to v } }
                        .toMap()
                }.getOrDefault(emptyMap())
            } else {
                emptyMap()
            }

            if (parsed.isNotEmpty()) {
                cache[lang] = parsed
            }
            parsed
        }

        if (loaded[chapterNo] != null) return loaded[chapterNo]
        if (lang != "en") return getChapterInfo(chapterNo, "en")
        return null
    }
}
