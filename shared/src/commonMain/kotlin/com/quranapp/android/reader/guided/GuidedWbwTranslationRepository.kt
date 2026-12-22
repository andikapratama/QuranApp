package com.quranapp.android.reader.guided

import com.quranapp.android.platform.Platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Loads and caches bundled Indonesian word-by-word translations (`files/msi/wbw_id.tsv`)
 * and maps them cleanly onto atomic [GuidedChunk] slices.
 */
object GuidedWbwTranslationRepository {
    private const val ASSET_PATH = "msi/wbw_id.tsv"

    private val loadMutex = Mutex()
    private var wordsByAyah: Map<Long, List<String>>? = null

    private fun key(surahNo: Int, ayahNo: Int): Long = (surahNo.toLong() shl 16) or ayahNo.toLong()

    suspend fun getWordTranslations(surahNo: Int, ayahNo: Int): List<String> {
        return ensureLoaded()[key(surahNo, ayahNo)].orEmpty()
    }

    /**
     * Maps word-level translations onto [chunks].
     * Uses exact 1-to-1 `wordIndexInAyah` slicing when word counts match (98.5%+ of ayahs),
     * and proportional range slicing as a safe fallback for rare compound-word differences.
     */
    fun mapToChunks(
        chunks: List<GuidedChunk>,
        wordTranslations: List<String>,
    ): List<String> {
        if (chunks.isEmpty()) return emptyList()
        if (wordTranslations.isEmpty()) return List(chunks.size) { "" }

        val totalArabicWords = chunks.sumOf { it.words.size }
        if (totalArabicWords <= 0) return List(chunks.size) { "" }

        // Exact 1-to-1 alignment (6,230 / 6,236 ayahs)
        if (totalArabicWords == wordTranslations.size) {
            return chunks.map { chunk ->
                chunk.words
                    .mapNotNull { w -> wordTranslations.getOrNull(w.wordIndexInAyah) }
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
            }
        }

        // Exact Maqtu'/Mawsul alignment for the 6 authentic Rasm split/join ayahs
        val firstChunk = chunks.first()
        val rule = MsiQuranRepository.MAQTU_MAWSUL_RULES[firstChunk.surahNo to firstChunk.ayahNo]
        if (rule != null && totalArabicWords + rule.delta == wordTranslations.size) {
            val consumedIndices = HashSet<Int>(wordTranslations.size)
            return chunks.map { chunk ->
                if (chunk.words.isEmpty()) return@map ""
                val startMsi = chunk.words.first().wordIndexInAyah
                val endMsi = chunk.words.last().wordIndexInAyah
                val uthRange = MsiQuranRepository.mapMsiRangeToUthmaniRange(
                    surahNo = chunk.surahNo,
                    ayahNo = chunk.ayahNo,
                    msiStart = startMsi,
                    msiEnd = endMsi,
                    msiWordCount = totalArabicWords,
                    uthmaniWordCount = wordTranslations.size,
                )
                uthRange
                    .filter { idx -> consumedIndices.add(idx) }
                    .mapNotNull { idx -> wordTranslations.getOrNull(idx) }
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
            }
        }

        // Defensive proportional fallback if an external dataset has an unexpected word count
        val wCount = wordTranslations.size
        val result = ArrayList<String>(chunks.size)
        var arabicCursor = 0
        var prevEnd = 0
        for ((idx, chunk) in chunks.withIndex()) {
            arabicCursor += chunk.words.size
            val end = if (idx == chunks.lastIndex) {
                wCount
            } else {
                ((arabicCursor.toDouble() / totalArabicWords) * wCount)
                    .roundToInt()
                    .coerceIn(prevEnd, wCount)
            }
            val slice = if (end > prevEnd) {
                wordTranslations.subList(prevEnd, end)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
            } else ""
            result.add(slice)
            prevEnd = end
        }
        return result
    }

    internal fun parseTsv(raw: String): Map<Long, List<String>> {
        val map = HashMap<Long, List<String>>(6236)
        for (line in raw.lineSequence()) {
            if (line.isBlank()) continue
            val firstTab = line.indexOf('\t')
            if (firstTab <= 0) continue
            val secondTab = line.indexOf('\t', firstTab + 1)
            if (secondTab <= firstTab + 1) continue

            val surahNo = line.substring(0, firstTab).toIntOrNull() ?: continue
            val ayahNo = line.substring(firstTab + 1, secondTab).toIntOrNull() ?: continue
            val payload = line.substring(secondTab + 1)
            if (payload.isEmpty()) continue

            map[key(surahNo, ayahNo)] = payload.split('|')
        }
        return map
    }

    private suspend fun ensureLoaded(): Map<Long, List<String>> {
        wordsByAyah?.let { return it }
        return loadMutex.withLock {
            wordsByAyah?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = Platform.assets.readAssetText(ASSET_PATH)
                parseTsv(raw)
            }
            wordsByAyah = loaded
            loaded
        }
    }
}
