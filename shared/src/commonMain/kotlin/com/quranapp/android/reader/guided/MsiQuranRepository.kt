package com.quranapp.android.reader.guided

import com.quranapp.android.db.entities.quran.AyahWordEntity
import com.quranapp.android.platform.Platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class MsiAyah(
    val surahNo: Int,
    val ayahNo: Int,
    val text: String,
)

/**
 * Loads and caches the bundled official Kemenag Mushaf Standar Indonesia (MSI)
 * Unicode Quran text (`files/msi/quran_msi.tsv`) for Guided Reading mode.
 */
object MsiQuranRepository {
    private const val ASSET_PATH = "msi/quran_msi.tsv"

    private val loadMutex = Mutex()
    private var ayahsBySurah: Map<Int, List<MsiAyah>>? = null

    suspend fun getSurahAyahs(surahNo: Int): List<MsiAyah> {
        return ensureLoaded()[surahNo].orEmpty()
    }

    suspend fun getAyahRange(surahNo: Int, fromAyah: Int, toAyah: Int): List<MsiAyah> {
        return ensureLoaded()[surahNo]
            .orEmpty()
            .filter { it.ayahNo in fromAyah..toAyah }
    }

    suspend fun getAyah(surahNo: Int, ayahNo: Int): MsiAyah? {
        return ensureLoaded()[surahNo]?.firstOrNull { it.ayahNo == ayahNo }
    }

    suspend fun getAyahWordEntities(
        ayahId: Int,
        surahNo: Int,
        ayahNo: Int,
        targetWordCountExcludingEnd: Int? = null,
    ): List<AyahWordEntity> {
        val text = getAyah(surahNo, ayahNo)?.text ?: return emptyList()
        return buildAlignedWordEntities(
            ayahId = ayahId,
            ayahNo = ayahNo,
            msiText = text,
            targetWordCountExcludingEnd = targetWordCountExcludingEnd,
        )
    }

    private val STANDALONE_MARKS = setOf(
        '\u0653', '\u06D4', '\u06D5', '\u06D6', '\u06D7', '\u06D8', '\u06D9',
        '\u06DA', '\u06DB', '\u06DC', '\u06DD', '\u06DE', '\u06E2', '\u06E7',
        '\u06E8', '\u06E9', '\u08D6',
    )

    private const val LPMQ_VIRTUAL_SCRIPT_ID = -101

    /**
     * Tokenizes authentic Kemenag MSI text into [AyahWordEntity] entries aligned to the
     * 0-based word indices expected by `mushaf_map` (with the final end-of-ayah rosette marker).
     */
    internal fun buildAlignedWordEntities(
        ayahId: Int,
        ayahNo: Int,
        msiText: String,
        targetWordCountExcludingEnd: Int? = null,
    ): List<AyahWordEntity> {
        val rawParts = msiText.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (rawParts.isEmpty()) return emptyList()

        // Attach standalone waqaf / structural marks cleanly onto neighboring words so no mark is dropped
        val words = ArrayList<String>(rawParts.size)
        var pendingPrefix = ""
        for (part in rawParts) {
            val isMarkOnly = part.all { it in STANDALONE_MARKS } ||
                    (part.startsWith('\u06E7') && part.all { it == '\u06E7' || it in '\u064B'..'\u065F' })
            if (isMarkOnly) {
                if (part.any { it == '\u06DE' || it == '\u06E8' || it == '\u06DC' }) {
                    pendingPrefix = if (pendingPrefix.isEmpty()) part else "$pendingPrefix $part"
                } else if (words.isNotEmpty()) {
                    words[words.lastIndex] = "${words.last()} $part"
                } else {
                    pendingPrefix = if (pendingPrefix.isEmpty()) part else "$pendingPrefix $part"
                }
            } else {
                val combined = if (pendingPrefix.isNotEmpty()) {
                    val merged = "$pendingPrefix $part"
                    pendingPrefix = ""
                    merged
                } else {
                    part
                }
                words.add(combined)
            }
        }
        if (pendingPrefix.isNotEmpty() && words.isNotEmpty()) {
            words[words.lastIndex] = "${words.last()} $pendingPrefix"
        }

        val target = targetWordCountExcludingEnd?.takeIf { it > 0 } ?: words.size
        val result = ArrayList<AyahWordEntity>(target + 1)

        when {
            words.size == target -> {
                words.forEachIndexed { idx, w ->
                    result.add(
                        AyahWordEntity(
                            ayahId = ayahId,
                            scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                            wordIndex = idx,
                            text = w,
                        )
                    )
                }
            }

            words.size > target -> {
                // Proportionally pack extra words into `target` slots so zero text is dropped
                for (slot in 0 until target) {
                    val start = (slot * words.size) / target
                    val end = ((slot + 1) * words.size) / target
                    val merged = words.subList(start, end.coerceAtLeast(start + 1)).joinToString(" ")
                    result.add(
                        AyahWordEntity(
                            ayahId = ayahId,
                            scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                            wordIndex = slot,
                            text = merged,
                        )
                    )
                }
            }

            else -> {
                // Fewer MSI words than Uthmani (e.g. compound word): place proportionally so mushaf line ranges match cleanly
                val usedIndices = HashSet<Int>(words.size)
                words.forEachIndexed { idx, w ->
                    var slot = (idx * target) / words.size
                    while (slot in usedIndices && slot + 1 < target) {
                        slot++
                    }
                    usedIndices.add(slot)
                    result.add(
                        AyahWordEntity(
                            ayahId = ayahId,
                            scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                            wordIndex = slot,
                            text = w,
                        )
                    )
                }
            }
        }

        val endBadge = "\u06DD${toArabicIndic(ayahNo)}"
        result.add(
            AyahWordEntity(
                ayahId = ayahId,
                scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                wordIndex = target,
                text = endBadge,
            ).apply {
                isLastWordOfAyah = true
            }
        )
        return result
    }

    private fun toArabicIndic(number: Int): String {
        val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') digits[ch - '0'] else ch
        }.joinToString("")
    }

    internal fun parseTsv(raw: String): Map<Int, List<MsiAyah>> {
        val grouped = LinkedHashMap<Int, MutableList<MsiAyah>>(114)
        for (line in raw.lineSequence()) {
            if (line.isBlank()) continue
            val firstTab = line.indexOf('\t')
            if (firstTab <= 0) continue
            val secondTab = line.indexOf('\t', firstTab + 1)
            if (secondTab <= firstTab + 1) continue

            val surahNo = line.substring(0, firstTab).toIntOrNull() ?: continue
            val ayahNo = line.substring(firstTab + 1, secondTab).toIntOrNull() ?: continue
            val text = line.substring(secondTab + 1).trim()
            if (text.isEmpty()) continue

            grouped.getOrPut(surahNo) { ArrayList() }
                .add(MsiAyah(surahNo = surahNo, ayahNo = ayahNo, text = text))
        }
        return grouped
    }

    private suspend fun ensureLoaded(): Map<Int, List<MsiAyah>> {
        ayahsBySurah?.let { return it }
        return loadMutex.withLock {
            ayahsBySurah?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = Platform.assets.readAssetText(ASSET_PATH)
                parseTsv(raw)
            }
            ayahsBySurah = loaded
            loaded
        }
    }
}
