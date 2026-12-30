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

    private val WAQAF_MARKS = setOf(
        '\u06D6', // ۖ (صلى) — 1226u wide in LPMQ
        '\u06D7', // ۗ (قلى) — 1060u wide in LPMQ
        '\u06D8', // ۘ (م)   — 897u wide in LPMQ
        '\u06D9', // ۙ (لا)  — 630u wide in LPMQ
        '\u06DA', // ۚ (ج)   — 542u wide in LPMQ
        '\u06DB', // ۛ (∴)   — 543u wide in LPMQ
        '\u06DC', // ۜ (س)   — 1058u wide in LPMQ
    )

    private val WIDE_WAQAF_MARKS = setOf('\u06D6', '\u06D7', '\u06D8', '\u06DC')

    // Page-margin / carrier artifacts in raw Kemenag MSI text (already rendered by app dividers/UI):
    // U+06D4 (۔ Juz marker), U+06D5 (ە dummy waqaf carrier), U+08D6 (ࣖ Ruku ع marker).
    private val STRIPPED_MARGIN_MARKS = setOf('\u06D4', '\u06D5', '\u08D6')

    private val STANDALONE_MARKS = WAQAF_MARKS + STRIPPED_MARGIN_MARKS + setOf(
        '\u0653', '\u06DD', '\u06DE', '\u06E2', '\u06E7', '\u06E8', '\u06E9',
    )

    /**
     * Returns native LPMQ non-breaking-space clearance before a zero-width trailing waqaf/sajdah
     * mark so its rightward ink in RTL never collides with preceding maddah (`ۤ`/`ٓ`), tanwin,
     * shaddah, or final harakat (e.g. 7:3 `اَوْلِيَاۤءَۗ`, 3:26 `تَشَاۤءُۖ`, 20:38 `يُوْحٰىٓ ۙ`).
     * Uses `U+00A0` (508u each in LPMQ's native `cmap`) for single-run HarfBuzz shaping with zero fallback.
     */
    internal fun lpmqSpacerBeforeMark(mark: Char): String = when (mark) {
        '\u06E9' -> "\u00A0"             // Sajdah ۩ already has 1243u advance width
        in WIDE_WAQAF_MARKS -> "\u00A0\u00A0\u00A0" // 1524u clears 897..1226u ink cleanly
        in WAQAF_MARKS -> "\u00A0\u00A0"            // 1016u clears 542..630u ink cleanly
        else -> ""
    }

    private const val LPMQ_VIRTUAL_SCRIPT_ID = -101

    /**
     * Tokenizes authentic Kemenag MSI text into [AyahWordEntity] entries aligned to the
     * 0-based word indices expected by `mushaf_map` (with the final end-of-ayah rosette marker).
     *
     * Normalizes Kemenag MSI encoding quirks so Study Mode renders cleanly with zero LPMQ collisions:
     * - Relocates leading waqaf/saktah marks glued to the start of the next word (1,285+ spots)
     *   and mid-word waqaf marks placed before the final harakah (28 spots, e.g. 2:266 `ضُعَفَاۤءُۚ`)
     *   to the end of the word they belong to.
     * - Relocates leading cross-word Iqlab meem (`ۢ`) and Mad Shilah (`ٓ`) onto the preceding word.
     * - Separates trailing zero-width waqaf marks and standalone Small High Yeh (`َۧ`) with native
     *   LPMQ non-breaking spaces matching each mark's ink width.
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

        data class NormalizedWord(
            var base: String,
            val trailingMarks: MutableList<Char> = ArrayList(1),
        )

        val normalized = ArrayList<NormalizedWord>(rawParts.size)
        var pendingPrefix = ""

        for (part in rawParts) {
            val isMarkOnly = part.all { it in STANDALONE_MARKS || it in '\u064B'..'\u065F' }
            if (isMarkOnly) {
                if ('\u06E7' in part && normalized.isNotEmpty()) {
                    // َۧ (1120u wide, 0 advance) needs 2×NBSP (1016u) so it clears final نِ/يِّ (7:196, 27:36)
                    normalized.last().base = "${normalized.last().base}\u00A0\u00A0$part"
                    continue
                }
                if ('\u0653' in part && normalized.isNotEmpty()) {
                    normalized.last().base += '\u0653'
                }
                if ('\u06E2' in part && normalized.isNotEmpty()) {
                    normalized.last().base += '\u06E2'
                }
                for (ch in part) {
                    when (ch) {
                        in WAQAF_MARKS, '\u06E9' -> {
                            if (normalized.isNotEmpty()) {
                                normalized.last().trailingMarks.add(ch)
                            }
                        }
                        '\u06DE', '\u06E8' -> {
                            pendingPrefix = if (pendingPrefix.isEmpty()) "$ch" else "$pendingPrefix\u00A0$ch"
                        }
                    }
                }
                continue
            }

            var word = part

            // Extract leading marks glued to the start of the word
            while (word.isNotEmpty()) {
                val first = word.first()
                when {
                    first in WAQAF_MARKS -> {
                        if (normalized.isNotEmpty()) {
                            normalized.last().trailingMarks.add(first)
                        }
                        word = word.substring(1)
                    }
                    first == '\u06E2' -> {
                        if (normalized.isNotEmpty()) {
                            normalized.last().base += '\u06E2'
                        }
                        word = word.substring(1)
                    }
                    first == '\u0653' -> {
                        if (normalized.isNotEmpty()) {
                            normalized.last().base += '\u0653'
                        }
                        word = word.substring(1)
                    }
                    first == '\u06DE' -> {
                        pendingPrefix = if (pendingPrefix.isEmpty()) "$first" else "$pendingPrefix\u00A0$first"
                        word = word.substring(1)
                    }
                    first in STRIPPED_MARGIN_MARKS -> {
                        word = word.substring(1)
                    }
                    else -> break
                }
            }

            val trailing = ArrayList<Char>(1)
            // Extract trailing waqaf / sajdah / margin marks
            while (word.isNotEmpty()) {
                val last = word.last()
                when {
                    last in WAQAF_MARKS || last == '\u06E9' -> {
                        trailing.add(0, last)
                        word = word.substring(0, word.length - 1)
                    }
                    last in STRIPPED_MARGIN_MARKS || last == '\u06DE' -> {
                        word = word.substring(0, word.length - 1)
                    }
                    else -> break
                }
            }

            // Relocate waqaf marks encoded right before the final harakah (28 MSI words, e.g. 2:266 ضُعَفَاۤءُۚ)
            // and strip any embedded carrier/margin marks (e.g. 5:15 كَثِيْرٍەۗ)
            if (word.any { it in WAQAF_MARKS || it in STRIPPED_MARGIN_MARKS }) {
                val cleaned = StringBuilder(word.length)
                for (ch in word) {
                    when {
                        ch in WAQAF_MARKS -> trailing.add(ch)
                        ch in STRIPPED_MARGIN_MARKS -> Unit
                        else -> cleaned.append(ch)
                    }
                }
                word = cleaned.toString()
            }

            if (word.isNotEmpty()) {
                val baseWord = if (pendingPrefix.isNotEmpty()) {
                    val merged = "$pendingPrefix\u00A0$word"
                    pendingPrefix = ""
                    merged
                } else {
                    word
                }
                normalized.add(NormalizedWord(base = baseWord, trailingMarks = trailing))
            }
        }

        if (pendingPrefix.isNotEmpty() && normalized.isNotEmpty()) {
            normalized.last().base = "${normalized.last().base}\u00A0$pendingPrefix"
        }

        val words = normalized.map { nw ->
            if (nw.trailingMarks.isEmpty()) {
                nw.base
            } else {
                buildString(nw.base.length + nw.trailingMarks.size * 4) {
                    append(nw.base)
                    for (mark in nw.trailingMarks) {
                        append(lpmqSpacerBeforeMark(mark))
                        append(mark)
                    }
                }
            }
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
