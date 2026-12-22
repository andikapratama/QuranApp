package com.quranapp.android.reader.guided

import com.quranapp.android.db.entities.quran.AyahWordEntity
import com.quranapp.android.db.entities.wbw.WbwWordEntity
import com.quranapp.android.platform.Platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.floor

data class MsiAyah(
    val surahNo: Int,
    val ayahNo: Int,
    val text: String,
)

/**
 * Exact Rasm Maqtu'/Mawsul word-boundary mapping between Mushaf Standar Indonesia (MSI)
 * and the canonical 77,429-word Madani/Uthmani index used by WBW translations and audio timings.
 *
 * Across all 6,236 ayahs, 6,230 match 1:1 by 0-based word index; only these 6 ayahs have
 * an authentic Maqtu'/Mawsul split or join difference.
 */
data class MsiUthmaniAlignmentRule(
    val msiRange: IntRange,
    val uthmaniRange: IntRange,
) {
    val delta: Int get() = (uthmaniRange.last - uthmaniRange.first) - (msiRange.last - msiRange.first)
}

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
            surahNo = surahNo,
        )
    }

    internal val MAQTU_MAWSUL_RULES: Map<Pair<Int, Int>, MsiUthmaniAlignmentRule> = mapOf(
        // 4:78  MSI: اَيْنَ + مَا (2)       <-> Uthmani: أَيۡنَمَا (1)
        (4 to 78) to MsiUthmaniAlignmentRule(msiRange = 0..1, uthmaniRange = 0..0),
        // 15:7  MSI: لَوْمَا (1)             <-> Uthmani: لَّوۡ + مَا (2)
        (15 to 7) to MsiUthmaniAlignmentRule(msiRange = 0..0, uthmaniRange = 0..1),
        // 23:44 MSI: كُلَّمَا (1)            <-> Uthmani: كُلَّ + مَا (2)
        (23 to 44) to MsiUthmaniAlignmentRule(msiRange = 4..4, uthmaniRange = 4..5),
        // 31:27 MSI: اَنَّ + مَا (2)         <-> Uthmani: أَنَّمَا (1)
        (31 to 27) to MsiUthmaniAlignmentRule(msiRange = 1..2, uthmaniRange = 1..1),
        // 37:130 MSI: اِلْ + يَاسِيْنَ (2)   <-> Uthmani: إِلۡ يَاسِينَ (1)
        (37 to 130) to MsiUthmaniAlignmentRule(msiRange = 2..3, uthmaniRange = 2..2),
        // 72:16 MSI: وَّاَنْ + لَّوِ (2)     <-> Uthmani: وَأَلَّوِ (1)
        (72 to 16) to MsiUthmaniAlignmentRule(msiRange = 0..1, uthmaniRange = 0..0),
    )

    /**
     * Maps a 0-based inclusive MSI word range [msiStart]..[msiEnd] (out of [msiWordCount])
     * to the exact 0-based inclusive Uthmani/QUL word range (out of [uthmaniWordCount]).
     */
    fun mapMsiRangeToUthmaniRange(
        surahNo: Int,
        ayahNo: Int,
        msiStart: Int,
        msiEnd: Int,
        msiWordCount: Int,
        uthmaniWordCount: Int,
    ): IntRange {
        if (msiWordCount <= 0 || uthmaniWordCount <= 0) return IntRange.EMPTY
        val s = msiStart.coerceIn(0, msiWordCount - 1)
        val e = msiEnd.coerceIn(s, msiWordCount - 1)

        if (msiWordCount == uthmaniWordCount) {
            return s..e
        }

        val rule = MAQTU_MAWSUL_RULES[surahNo to ayahNo]
        if (rule != null && msiWordCount + rule.delta == uthmaniWordCount) {
            val uStart = when {
                s < rule.msiRange.first -> s
                s in rule.msiRange -> rule.uthmaniRange.first
                else -> s + rule.delta
            }.coerceIn(0, uthmaniWordCount - 1)

            val uEnd = when {
                e < rule.msiRange.first -> e
                e in rule.msiRange -> rule.uthmaniRange.last
                else -> e + rule.delta
            }.coerceIn(uStart, uthmaniWordCount - 1)

            return uStart..uEnd
        }

        val fallbackStart = floor(s.toDouble() * uthmaniWordCount / msiWordCount).toInt()
            .coerceIn(0, uthmaniWordCount - 1)
        val fallbackEnd = (ceil((e + 1).toDouble() * uthmaniWordCount / msiWordCount).toInt() - 1)
            .coerceIn(fallbackStart, uthmaniWordCount - 1)
        return fallbackStart..fallbackEnd
    }

    /**
     * For the 2 ayahs where MSI joins two Uthmani words into one (15:7 لَوْمَا, 23:44 كُلَّمَا),
     * merges the two adjacent Uthmani WBW entries onto the single MSI word index so Study Mode
     * displays the complete word-by-word translation & transliteration.
     */
    fun mergeWbwForMergedMsiWords(
        surahNo: Int,
        ayahNo: Int,
        wbwByWordIndex: Map<Int, WbwWordEntity>,
    ): Map<Int, WbwWordEntity> {
        val rule = MAQTU_MAWSUL_RULES[surahNo to ayahNo] ?: return wbwByWordIndex
        if (rule.delta <= 0 || wbwByWordIndex.isEmpty()) return wbwByWordIndex

        val primarySlot = rule.uthmaniRange.first
        val mergedEntries = rule.uthmaniRange.mapNotNull { wbwByWordIndex[it] }
        if (mergedEntries.size <= 1) return wbwByWordIndex

        val joinedTransl = mergedEntries
            .mapNotNull { it.translation?.takeIf(String::isNotBlank) }
            .joinToString(" ")
            .ifBlank { null }
        val joinedTranslit = mergedEntries
            .mapNotNull { it.transliteration?.takeIf(String::isNotBlank) }
            .joinToString(" ")
            .ifBlank { null }

        val updated = LinkedHashMap(wbwByWordIndex)
        updated[primarySlot] = mergedEntries.first().copy(
            wordIndex = primarySlot,
            translation = joinedTransl,
            transliteration = joinedTranslit,
        )
        return updated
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
        surahNo: Int = 0,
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
        val exactRule = MAQTU_MAWSUL_RULES[surahNo to ayahNo]?.takeIf {
            words.size + it.delta == target
        }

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

            exactRule != null && exactRule.delta < 0 -> {
                // Exact Maqtu' merge (2 MSI words -> 1 Uthmani slot; every other word stays 1:1)
                for (i in 0 until exactRule.msiRange.first) {
                    result.add(
                        AyahWordEntity(
                            ayahId = ayahId,
                            scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                            wordIndex = i,
                            text = words[i],
                        )
                    )
                }
                val mergedText = words
                    .subList(exactRule.msiRange.first, exactRule.msiRange.last + 1)
                    .joinToString(" ")
                result.add(
                    AyahWordEntity(
                        ayahId = ayahId,
                        scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                        wordIndex = exactRule.uthmaniRange.first,
                        text = mergedText,
                    )
                )
                for (i in (exactRule.msiRange.last + 1) until words.size) {
                    result.add(
                        AyahWordEntity(
                            ayahId = ayahId,
                            scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                            wordIndex = i + exactRule.delta,
                            text = words[i],
                        )
                    )
                }
            }

            exactRule != null && exactRule.delta > 0 -> {
                // Exact Mawsul mapping (1 MSI word -> 2 Uthmani slots; every other word stays 1:1)
                for (i in 0 until exactRule.msiRange.first) {
                    result.add(
                        AyahWordEntity(
                            ayahId = ayahId,
                            scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                            wordIndex = i,
                            text = words[i],
                        )
                    )
                }
                result.add(
                    AyahWordEntity(
                        ayahId = ayahId,
                        scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                        wordIndex = exactRule.uthmaniRange.first,
                        text = words[exactRule.msiRange.first],
                    )
                )
                for (i in (exactRule.msiRange.last + 1) until words.size) {
                    result.add(
                        AyahWordEntity(
                            ayahId = ayahId,
                            scriptId = LPMQ_VIRTUAL_SCRIPT_ID,
                            wordIndex = i + exactRule.delta,
                            text = words[i],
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
