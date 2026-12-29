package com.quranapp.android.reader.guided

import com.quranapp.android.api.models.mediaplayer.VerseSegment
import com.quranapp.android.api.models.mediaplayer.VerseTiming
import kotlin.math.roundToInt

/**
 * Deterministic Tajweed beat timeline builder for the Guided Reading Pacer ("bouncing dot").
 *
 * Converts [GuidedChunk]s / [GuidedAyah]s into proportional harakat beat timelines without
 * requiring audio alignment:
 * - Normal vowelized syllable: 1 beat (smooth glide)
 * - Silent letter (`SILENT_LETTER`): 0 beats (dot arcs right over it)
 * - Ghunnah (`GHUNNAH_ACCENT`): 2 beats (2 blue pulses/bounces)
 * - Madd (`2`, `4`, `6` beats): 2, 4, or 6 rhythmic bounces
 * - Qalqalah (`QALQALAH`): crisp 0.65-beat teal bounce
 * - Huruf Muqatta'ah: exact traditional 2/6-beat + Ghunnah durations
 * - Stops / Saktah: automatic breath pause before advancing
 */
enum class PacerBeatKind {
    SYLLABLE,
    GHUNNAH,
    MADD_2,
    MADD_4,
    MADD_6,
    QALQALAH,
    STOP_PAUSE,
    SAKTAH_PAUSE,
}

data class PacerStep(
    val chunkId: String,
    val surahNo: Int,
    val ayahNo: Int,
    val wordIndexInChunk: Int,
    val wordKey: String,
    val startCharIndex: Int,
    val anchorCharIndex: Int,
    val beats: Float,
    val kind: PacerBeatKind,
    val bounceCount: Int,
    val startBeat: Float = 0f,
    val endBeat: Float = 0f,
)

data class PacerTimeline(
    val steps: List<PacerStep>,
    val totalBeats: Float,
    val chunkStartBeats: Map<String, Float>,
    val chunkOrder: List<String>,
) {
    val isEmpty: Boolean get() = steps.isEmpty()

    fun stepAtBeat(beat: Float): PacerStep? {
        if (steps.isEmpty()) return null
        val clamped = beat.coerceIn(0f, (totalBeats - 0.0001f).coerceAtLeast(0f))
        var lo = 0
        var hi = steps.lastIndex
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            val s = steps[mid]
            if (clamped < s.startBeat) {
                hi = mid - 1
            } else if (clamped >= s.endBeat && mid < steps.lastIndex) {
                lo = mid + 1
            } else {
                return s
            }
        }
        return steps.last()
    }

    fun stepIndexAtBeat(beat: Float): Int {
        if (steps.isEmpty()) return -1
        val clamped = beat.coerceIn(0f, (totalBeats - 0.0001f).coerceAtLeast(0f))
        var lo = 0
        var hi = steps.lastIndex
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            val s = steps[mid]
            if (clamped < s.startBeat) {
                hi = mid - 1
            } else if (clamped >= s.endBeat && mid < steps.lastIndex) {
                lo = mid + 1
            } else {
                return mid
            }
        }
        return steps.lastIndex
    }

    fun nextChunkStartBeat(currentChunkId: String): Float? {
        val idx = chunkOrder.indexOf(currentChunkId)
        if (idx < 0 || idx + 1 >= chunkOrder.size) return null
        return chunkStartBeats[chunkOrder[idx + 1]]
    }

    fun prevChunkStartBeat(currentChunkId: String, currentBeat: Float): Float? {
        val idx = chunkOrder.indexOf(currentChunkId)
        if (idx < 0) return null
        val currentStart = chunkStartBeats[currentChunkId] ?: 0f
        // If we are already well into the current chunk, restart it; otherwise jump to previous chunk
        if (currentBeat - currentStart > 1.5f || idx == 0) {
            return currentStart
        }
        return chunkStartBeats[chunkOrder[idx - 1]]
    }

    /**
     * Builds a lookup from `(surahNo, ayahNo, wordIndexInAyah)` to `(startBeat, endBeat)` covering
     * all non-pause steps on that MSI word so Audio-Synced Beat Pacer can interpolate smoothly
     * through every syllable, Madd, and Ghunnah right in lockstep with the Qari's voice.
     */
    fun buildWordBeatRanges(
        chunksById: Map<String, GuidedChunk>,
    ): Map<Triple<Int, Int, Int>, Pair<Float, Float>> {
        val out = HashMap<Triple<Int, Int, Int>, Pair<Float, Float>>()
        for (step in steps) {
            if (step.kind == PacerBeatKind.STOP_PAUSE || step.kind == PacerBeatKind.SAKTAH_PAUSE) continue
            val chunk = chunksById[step.chunkId] ?: continue
            val word = chunk.words.getOrNull(step.wordIndexInChunk) ?: continue
            val key = Triple(word.surahNo, word.ayahNo, word.wordIndexInAyah)
            val existing = out[key]
            if (existing == null) {
                out[key] = step.startBeat to step.endBeat
            } else {
                out[key] = minOf(existing.first, step.startBeat) to maxOf(existing.second, step.endBeat)
            }
        }
        return out
    }
}

/**
 * Normalizes a player's `currentPositionMs` into absolute chapter-relative milliseconds matching
 * [VerseTiming.startMs]..[VerseTiming.endMs], handling both verse-clipped playback (Android
 * ExoPlayer `ClippingConfiguration`) and full-chapter playback (Desktop audio engine).
 */
internal fun normalizeChapterPositionMs(
    rawPositionMs: Long,
    playerDurationMs: Long,
    verseTiming: VerseTiming,
): Long {
    val verseDur = (verseTiming.endMs - verseTiming.startMs).coerceAtLeast(0L)
    val isVerseClipped = playerDurationMs > 0L && verseDur > 0L && playerDurationMs <= verseDur + 1_500L
    return if (isVerseClipped) {
        verseTiming.startMs + rawPositionMs.coerceAtLeast(0L)
    } else {
        rawPositionMs.coerceAtLeast(0L)
    }
}

/**
 * Maps a live reciter audio timestamp ([chapterPositionMs]) inside [verseTiming] to the exact
 * fractional beat position in a [PacerTimeline] using proportional intra-word interpolation.
 *
 * When a reciter holds a 4-beat Madd or 2-beat Ghunnah, the bouncing dot rides proportionally
 * through that word's beat steps in real time — staying locked to the Qari's actual cadence.
 */
internal fun computeAudioSyncedBeat(
    chapterPositionMs: Long,
    verseTiming: VerseTiming,
    surahNo: Int,
    ayahNo: Int,
    totalMsiWords: Int,
    wordBeatRanges: Map<Triple<Int, Int, Int>, Pair<Float, Float>>,
): Float? {
    val segments = verseTiming.getWordSegments()
    if (segments.isEmpty() || totalMsiWords <= 0 || wordBeatRanges.isEmpty()) return null

    val minSegIndex = segments.minOf { it.index }
    val maxSegIndex = segments.maxOf { it.index }
    val uthmaniWordCount = (maxSegIndex - minSegIndex + 1).coerceAtLeast(1)

    fun mapSegIndexToMsiWord(segIdx: Int): Int {
        val zeroBased = (segIdx - minSegIndex).coerceIn(0, uthmaniWordCount - 1)
        if (uthmaniWordCount == totalMsiWords) return zeroBased
        if (uthmaniWordCount == 1 || totalMsiWords == 1) return 0
        // Find the MSI word whose Uthmani mapping contains zeroBased
        for (msiIdx in 0 until totalMsiWords) {
            val mapped = MsiQuranRepository.mapMsiRangeToUthmaniRange(
                surahNo = surahNo,
                ayahNo = ayahNo,
                msiStart = msiIdx,
                msiEnd = msiIdx,
                msiWordCount = totalMsiWords,
                uthmaniWordCount = uthmaniWordCount,
            )
            if (zeroBased in mapped) return msiIdx
        }
        val frac = zeroBased.toFloat() / (uthmaniWordCount - 1).toFloat()
        return (frac * (totalMsiWords - 1)).roundToInt().coerceIn(0, totalMsiWords - 1)
    }

    // 1. Exact active segment match
    val activeSeg: VerseSegment? = segments.firstOrNull {
        chapterPositionMs in it.startMs..it.endMs
    }
    if (activeSeg != null) {
        val msiWordIdx = mapSegIndexToMsiWord(activeSeg.index)
        val range = wordBeatRanges[Triple(surahNo, ayahNo, msiWordIdx)] ?: return null
        val dur = (activeSeg.endMs - activeSeg.startMs).coerceAtLeast(1L).toFloat()
        val frac = ((chapterPositionMs - activeSeg.startMs).toFloat() / dur).coerceIn(0f, 0.999f)
        return range.first + (range.second - range.first) * frac
    }

    // 2. Before first segment -> park at first available word beat in this verse
    val firstSeg = segments.first()
    if (chapterPositionMs < firstSeg.startMs) {
        val msiWordIdx = mapSegIndexToMsiWord(firstSeg.index)
        return wordBeatRanges[Triple(surahNo, ayahNo, msiWordIdx)]?.first
    }

    // 3. Inter-word silence gap or post-last-segment trailing pause -> hold smoothly at the
    //    end of the most recently completed word (so the dot rests naturally during Qari breaths)
    val prevSeg = segments.lastOrNull { it.endMs <= chapterPositionMs } ?: segments.last()
    val msiWordIdx = mapSegIndexToMsiWord(prevSeg.index)
    val range = wordBeatRanges[Triple(surahNo, ayahNo, msiWordIdx)] ?: return null
    return (range.second - 0.001f).coerceAtLeast(range.first)
}

/**
 * Classical Quran recitation tempo levels (*Maratib al-Qira'ah*):
 * - [TAHQIQ]: Slow & deliberate for careful learning (0.7×)
 * - [TADWIR]: Balanced everyday steady pace (1.0×)
 * - [HADR]: Brisk fluent flow (1.3×)
 */
enum class PacerTempoPreset(val speed: Float) {
    TAHQIQ(0.7f),
    TADWIR(1.0f),
    HADR(1.3f);

    val beatMs: Int get() = beatMsFromSpeed(speed)

    companion object {
        const val BASE_BEAT_MS = 420f
        const val MIN_SPEED = 0.5f
        const val MAX_SPEED = 1.6f
        const val SPEED_STEP = 0.05f
        const val MIN_BEAT_MS = 262
        const val MAX_BEAT_MS = 840

        fun beatMsFromSpeed(speed: Float): Int {
            val clamped = speed.coerceIn(MIN_SPEED, MAX_SPEED)
            return kotlin.math.round(BASE_BEAT_MS / clamped).toInt().coerceIn(MIN_BEAT_MS, MAX_BEAT_MS)
        }

        fun speedFromBeatMs(beatMs: Int): Float {
            val clampedMs = beatMs.coerceIn(MIN_BEAT_MS, MAX_BEAT_MS)
            val raw = BASE_BEAT_MS / clampedMs.toFloat()
            val snapped = kotlin.math.round(raw / SPEED_STEP) * SPEED_STEP
            return snapped.coerceIn(MIN_SPEED, MAX_SPEED)
        }

        fun nearest(speed: Float): PacerTempoPreset =
            entries.minByOrNull { kotlin.math.abs(it.speed - speed) } ?: TADWIR
    }
}

object GuidedBeatPacer {
    private const val ALIF = '\u0627'
    private const val ALIF_WASLA = '\u0671'
    private const val ALIF_MAKSURA = '\u0649'
    private const val WAW = '\u0648'
    private const val YEH = '\u064A'
    private const val HEH = '\u0647'
    private const val NUN = '\u0646'
    private const val MIM = '\u0645'
    private const val AIN = '\u0639'
    private const val SIN = '\u0633'
    private const val SAD = '\u0635'
    private const val QAF = '\u0642'

    private const val FATHATAN = '\u064B'
    private const val DAMMATAN = '\u064C'
    private const val KASRATAN = '\u064D'
    private const val FATHA = '\u064E'
    private const val DAMMA = '\u064F'
    private const val KASRA = '\u0650'
    private const val SHADDA = '\u0651'
    private const val SUKUN = '\u0652'
    private const val MADDAH_ABOVE = '\u0653'
    private const val SUBSCRIPT_ALIF = '\u0656'
    private const val INVERTED_DAMMA = '\u0657'
    private const val DAGGER_ALIF = '\u0670'
    private const val SMALL_HIGH_MADDA = '\u06E4'

    private val MUQATTAAH_VERSES = setOf(
        2 to 1, 3 to 1, 7 to 1, 10 to 1, 11 to 1, 12 to 1, 13 to 1, 14 to 1, 15 to 1,
        19 to 1, 20 to 1, 26 to 1, 27 to 1, 28 to 1, 29 to 1, 30 to 1, 31 to 1, 32 to 1,
        36 to 1, 38 to 1, 40 to 1, 41 to 1, 42 to 1, 42 to 2, 43 to 1, 44 to 1, 45 to 1,
        46 to 1, 50 to 1, 68 to 1,
    )

    private data class BeatCluster(
        val baseChar: Char,
        val baseIndex: Int,
        val endExclusive: Int,
        val marks: String,
    ) {
        val hasSukun: Boolean get() = SUKUN in marks
        val hasShadda: Boolean get() = SHADDA in marks
        val hasFatha: Boolean get() = FATHA in marks
        val hasKasra: Boolean get() = KASRA in marks
        val hasDamma: Boolean get() = DAMMA in marks
        val hasFathatan: Boolean get() = FATHATAN in marks
        val hasTanwin: Boolean get() = FATHATAN in marks || DAMMATAN in marks || KASRATAN in marks
        val hasShortVowel: Boolean get() = hasFatha || hasKasra || hasDamma || hasTanwin
        val hasDaggerAlif: Boolean get() = DAGGER_ALIF in marks
        val hasInvertedDamma: Boolean get() = INVERTED_DAMMA in marks
        val hasSubscriptAlif: Boolean get() = SUBSCRIPT_ALIF in marks
        val hasMaddahJaiz: Boolean get() = MADDAH_ABOVE in marks
        val hasMaddahWajibOrLazim: Boolean get() = SMALL_HIGH_MADDA in marks
        val isBare: Boolean get() = marks.isEmpty()
    }

    fun wordKey(chunkId: String, wordIndexInChunk: Int): String = "${chunkId}_w$wordIndexInChunk"

    fun buildTimelineForAyahs(ayahs: List<GuidedAyah>): PacerTimeline {
        val chunks = ayahs.flatMap { it.chunks }
        return buildTimelineForChunks(chunks, isSingleChunkLoop = false)
    }

    fun buildTimelineForChunk(chunk: GuidedChunk, isSingleChunkLoop: Boolean = true): PacerTimeline {
        return buildTimelineForChunks(listOf(chunk), isSingleChunkLoop = isSingleChunkLoop)
    }

    fun buildTimelineForChunks(
        chunks: List<GuidedChunk>,
        isSingleChunkLoop: Boolean = false,
    ): PacerTimeline {
        val rawSteps = ArrayList<PacerStep>()
        val chunkOrder = ArrayList<String>(chunks.size)
        val chunkStartBeats = LinkedHashMap<String, Float>(chunks.size)
        var cursor = 0f

        for (chunk in chunks) {
            chunkOrder.add(chunk.id)
            chunkStartBeats[chunk.id] = cursor

            val chunkSteps = buildStepsForChunk(chunk, isSingleChunkLoop)
            for (step in chunkSteps) {
                val timed = step.copy(
                    startBeat = cursor,
                    endBeat = cursor + step.beats,
                )
                rawSteps.add(timed)
                cursor += step.beats
            }
        }

        return PacerTimeline(
            steps = rawSteps,
            totalBeats = cursor,
            chunkStartBeats = chunkStartBeats,
            chunkOrder = chunkOrder,
        )
    }

    private fun buildStepsForChunk(
        chunk: GuidedChunk,
        isSingleChunkLoop: Boolean,
    ): List<PacerStep> {
        val steps = ArrayList<PacerStep>()

        chunk.words.forEachIndexed { wordIdx, word ->
            val wKey = wordKey(chunk.id, wordIdx)
            if (word.hasLeadingSaktah && steps.isNotEmpty()) {
                val prev = steps.last()
                steps.add(
                    PacerStep(
                        chunkId = chunk.id,
                        surahNo = chunk.surahNo,
                        ayahNo = chunk.ayahNo,
                        wordIndexInChunk = prev.wordIndexInChunk,
                        wordKey = prev.wordKey,
                        startCharIndex = prev.anchorCharIndex,
                        anchorCharIndex = prev.anchorCharIndex,
                        beats = 1.5f,
                        kind = PacerBeatKind.SAKTAH_PAUSE,
                        bounceCount = 0,
                    )
                )
            }
            steps.addAll(buildStepsForWord(chunk, wordIdx, wKey, word))
        }

        // Trailing breath pause at stops / verse ends / loop boundary
        val pauseBeats = when {
            isSingleChunkLoop -> 1.5f
            chunk.endsVerse && chunk.trailingWaqafDisplay == WaqafDisplayStyle.NO_STOP_FLOW -> 0f
            chunk.endsVerse || chunk.trailingWaqafDisplay == WaqafDisplayStyle.SOLID_STOP -> 2.0f
            chunk.trailingWaqafDisplay == WaqafDisplayStyle.OPTIONAL_PREFER_STOP -> 1.5f
            chunk.trailingWaqafDisplay == WaqafDisplayStyle.DASHED_OPTIONAL -> 1.0f
            chunk.trailingWaqafDisplay == WaqafDisplayStyle.OPTIONAL_PREFER_CONTINUE -> 0.5f
            else -> 0f
        }
        if (pauseBeats > 0f && steps.isNotEmpty()) {
            val last = steps.last()
            steps.add(
                PacerStep(
                    chunkId = chunk.id,
                    surahNo = chunk.surahNo,
                    ayahNo = chunk.ayahNo,
                    wordIndexInChunk = last.wordIndexInChunk,
                    wordKey = last.wordKey,
                    startCharIndex = last.anchorCharIndex,
                    anchorCharIndex = last.anchorCharIndex,
                    beats = pauseBeats,
                    kind = PacerBeatKind.STOP_PAUSE,
                    bounceCount = 0,
                )
            )
        }

        return steps
    }

    private fun buildStepsForWord(
        chunk: GuidedChunk,
        wordIdxInChunk: Int,
        wKey: String,
        word: GuidedWord,
    ): List<PacerStep> {
        val clusters = parseClusters(word.displayText)
        if (clusters.isEmpty()) return emptyList()

        // Special exact timing for Huruf Muqatta'ah (opening disconnected letters)
        val isMuqattaah = word.wordIndexInAyah == 0 &&
                (word.surahNo to word.ayahNo) in MUQATTAAH_VERSES &&
                clusters.none { it.hasShortVowel || it.hasSukun }
        if (isMuqattaah) {
            return buildMuqattaahSteps(chunk, wordIdxInChunk, wKey, clusters)
        }

        val silentClusters = HashSet<Int>()
        val ghunnahClusters = HashSet<Int>()
        val qalqalahClusters = HashSet<Int>()
        var stopHarakahClusterIdx = -1

        for (span in word.spans) {
            for (ci in clusters.indices) {
                val c = clusters[ci]
                val overlapsBase = c.baseIndex in span.startIndex until span.endIndexExclusive
                val overlapsCluster = span.startIndex < c.endExclusive && span.endIndexExclusive > c.baseIndex
                when (span.role) {
                    CharVisualRole.SILENT_LETTER -> if (overlapsBase) silentClusters.add(ci)
                    CharVisualRole.GHUNNAH_ACCENT -> if (overlapsBase) ghunnahClusters.add(ci)
                    CharVisualRole.QALQALAH -> if (overlapsBase) qalqalahClusters.add(ci)
                    CharVisualRole.STOP_HARAKAH -> if (overlapsCluster) stopHarakahClusterIdx = ci
                    else -> Unit
                }
            }
        }
        if (stopHarakahClusterIdx < 0 &&
            (word.stopEnding == StopEndingTreatment.DROP_VOWEL_SUKUN ||
                    word.stopEnding == StopEndingTreatment.TA_MARBUTAH_TO_HA)
        ) {
            stopHarakahClusterIdx = clusters.lastIndex
        }

        val maddBeatsByCluster = HashMap<Int, Int>()
        if (word.maddBadges.isNotEmpty()) {
            for (badge in word.maddBadges) {
                val beats = badge.label.toIntOrNull() ?: continue
                val ci = clusters.indexOfFirst { badge.anchorCharIndex in it.baseIndex until it.endExclusive }
                if (ci >= 0) {
                    val existing = maddBeatsByCluster[ci] ?: 0
                    if (beats > existing) maddBeatsByCluster[ci] = beats
                }
            }
        } else {
            // Fallback for Standard mode (where GuidedReadingEngine emits empty metadata)
            inferFallbackMaddBeats(clusters, maddBeatsByCluster)
        }

        val steps = ArrayList<PacerStep>()
        val consumed = BooleanArray(clusters.size)

        fun emit(startChar: Int, anchorChar: Int, beats: Float, kind: PacerBeatKind, bounces: Int) {
            steps.add(
                PacerStep(
                    chunkId = chunk.id,
                    surahNo = chunk.surahNo,
                    ayahNo = chunk.ayahNo,
                    wordIndexInChunk = wordIdxInChunk,
                    wordKey = wKey,
                    startCharIndex = startChar,
                    anchorCharIndex = anchorChar,
                    beats = beats,
                    kind = kind,
                    bounceCount = bounces,
                )
            )
        }

        for (ci in clusters.indices) {
            if (consumed[ci] || ci in silentClusters) continue
            val c = clusters[ci]
            val next = clusters.getOrNull(ci + 1)
            val nextIdx = ci + 1
            val nextIsSilent = nextIdx in silentClusters

            val isGhunnah = ci in ghunnahClusters
            val isQalqalah = ci in qalqalahClusters
            val selfMadd = maddBeatsByCluster[ci]

            // Check if the next cluster is a pure prolongation carrier (ا, ى, يْ, وْ) that elongates THIS syllable
            val nextMadd = if (next != null && !nextIsSilent && !consumed[nextIdx]) {
                maddBeatsByCluster[nextIdx]
            } else null
            val nextIsMaddCarrier = next != null && nextMadd != null &&
                    !next.hasShortVowel &&
                    next.baseChar in setOf(ALIF, ALIF_MAKSURA, WAW, YEH) &&
                    (c.hasShortVowel || c.hasDaggerAlif || (ci == 0 && word.ghostStartVowel != null))

            // 1. Ghunnah + following Madd carrier (e.g. اِنَّآ -> Ghunnah 2 on نَّ, then Madd 4 on آ)
            if (isGhunnah && nextIsMaddCarrier && next != null && nextMadd != null) {
                emit(c.baseIndex, c.baseIndex, 2f, PacerBeatKind.GHUNNAH, 2)
                consumed[nextIdx] = true
                emit(c.baseIndex, next.baseIndex, nextMadd.toFloat(), maddKindFor(nextMadd), nextMadd)
                continue
            }

            // 2. Ghunnah on a cluster that ALSO carries a Madd mark (e.g. نّٰ)
            if (isGhunnah && selfMadd != null) {
                emit(c.baseIndex, c.baseIndex, 2f, PacerBeatKind.GHUNNAH, 2)
                emit(c.baseIndex, c.baseIndex, selfMadd.toFloat(), maddKindFor(selfMadd), selfMadd)
                continue
            }

            // 3. Regular syllable merged with its immediately following Madd carrier (e.g. ضَّاۤ = 6, حِيْ = 4, قَا = 2, عَلِيْمًا = 2)
            if (nextIsMaddCarrier && next != null && nextMadd != null) {
                consumed[nextIdx] = true
                emit(c.baseIndex, next.baseIndex, nextMadd.toFloat(), maddKindFor(nextMadd), nextMadd)
                continue
            }

            // 4. Standalone Madd on this cluster itself (e.g. مٰ dagger alif, هٗ shilah, اٰ badal, وْۤ)
            if (selfMadd != null) {
                emit(c.baseIndex, c.baseIndex, selfMadd.toFloat(), maddKindFor(selfMadd), selfMadd)
                continue
            }

            // 5. Ghunnah cluster (نّ / مّ / Ikhfa / Iqlab / Idgham Bighunnah / Idgham Mimi)
            if (isGhunnah) {
                emit(c.baseIndex, c.baseIndex, 2f, PacerBeatKind.GHUNNAH, 2)
                continue
            }

            // 6. Qalqalah bounce (both mid-word sukun and stopped final Qalqalah Kubra)
            if (isQalqalah) {
                emit(c.baseIndex, c.baseIndex, 0.65f, PacerBeatKind.QALQALAH, 1)
                continue
            }

            // 7. Stopped final consonant (vowel dropped to sukun — closes previous syllable cleanly)
            if (ci == stopHarakahClusterIdx) {
                continue
            }

            // 8. Pronounced short syllable (vowelized consonant, or opening Hamzatul Wasl with Ghost Vowel)
            val isGhostOpening = ci == 0 && word.ghostStartVowel != null
            val hasPronouncedVowel = c.hasShortVowel || c.hasInvertedDamma || c.hasSubscriptAlif || isGhostOpening
            if (hasPronouncedVowel) {
                emit(c.baseIndex, c.baseIndex, 1f, PacerBeatKind.SYLLABLE, 1)
            }
            // Otherwise (regular sukun closing preceding syllable, bare carrier without vowel): 0 extra beats
        }

        if (steps.isEmpty()) {
            val anchor = clusters.first().baseIndex
            emit(anchor, anchor, 1f, PacerBeatKind.SYLLABLE, 1)
        }

        return steps
    }

    private fun buildMuqattaahSteps(
        chunk: GuidedChunk,
        wordIdxInChunk: Int,
        wKey: String,
        clusters: List<BeatCluster>,
    ): List<PacerStep> {
        val steps = ArrayList<PacerStep>()
        for (i in clusters.indices) {
            val c = clusters[i]
            val next = clusters.getOrNull(i + 1)
            when {
                c.baseChar == ALIF || c.baseChar == ALIF_WASLA -> {
                    steps.add(
                        PacerStep(
                            chunkId = chunk.id,
                            surahNo = chunk.surahNo,
                            ayahNo = chunk.ayahNo,
                            wordIndexInChunk = wordIdxInChunk,
                            wordKey = wKey,
                            startCharIndex = c.baseIndex,
                            anchorCharIndex = c.baseIndex,
                            beats = 1.5f,
                            kind = PacerBeatKind.SYLLABLE,
                            bounceCount = 1,
                        )
                    )
                }

                c.hasMaddahWajibOrLazim -> {
                    steps.add(
                        PacerStep(
                            chunkId = chunk.id,
                            surahNo = chunk.surahNo,
                            ayahNo = chunk.ayahNo,
                            wordIndexInChunk = wordIdxInChunk,
                            wordKey = wKey,
                            startCharIndex = c.baseIndex,
                            anchorCharIndex = c.baseIndex,
                            beats = 6f,
                            kind = PacerBeatKind.MADD_6,
                            bounceCount = 6,
                        )
                    )
                    // Inter-letter Ghunnah in Muqatta'ah:
                    // - Idgham Mimi: لۤمّۤ (Lam -> Mim) or طٰسۤمّۤ (Sin -> Mim)
                    // - Ikhfa: عۤسۤقۤ (Ain -> Sin, Sin -> Qaf) or كۤهٰيٰعۤصۤ (Ain -> Sad)
                    val hasFollowingGhunnah = next != null && (
                        next.hasShadda ||
                            (c.baseChar == AIN && (next.baseChar == SAD || next.baseChar == SIN)) ||
                            (c.baseChar == SIN && (next.baseChar == QAF || next.baseChar == MIM))
                    )
                    if (hasFollowingGhunnah && next != null) {
                        steps.add(
                            PacerStep(
                                chunkId = chunk.id,
                                surahNo = chunk.surahNo,
                                ayahNo = chunk.ayahNo,
                                wordIndexInChunk = wordIdxInChunk,
                                wordKey = wKey,
                                startCharIndex = c.baseIndex,
                                anchorCharIndex = next.baseIndex,
                                beats = 2f,
                                kind = PacerBeatKind.GHUNNAH,
                                bounceCount = 2,
                            )
                        )
                    }
                }

                c.hasDaggerAlif -> {
                    steps.add(
                        PacerStep(
                            chunkId = chunk.id,
                            surahNo = chunk.surahNo,
                            ayahNo = chunk.ayahNo,
                            wordIndexInChunk = wordIdxInChunk,
                            wordKey = wKey,
                            startCharIndex = c.baseIndex,
                            anchorCharIndex = c.baseIndex,
                            beats = 2f,
                            kind = PacerBeatKind.MADD_2,
                            bounceCount = 2,
                        )
                    )
                }

                else -> {
                    steps.add(
                        PacerStep(
                            chunkId = chunk.id,
                            surahNo = chunk.surahNo,
                            ayahNo = chunk.ayahNo,
                            wordIndexInChunk = wordIdxInChunk,
                            wordKey = wKey,
                            startCharIndex = c.baseIndex,
                            anchorCharIndex = c.baseIndex,
                            beats = 1f,
                            kind = PacerBeatKind.SYLLABLE,
                            bounceCount = 1,
                        )
                    )
                }
            }
        }
        return steps
    }

    private fun inferFallbackMaddBeats(
        clusters: List<BeatCluster>,
        out: MutableMap<Int, Int>,
    ) {
        for (i in clusters.indices) {
            val c = clusters[i]
            val prev = clusters.getOrNull(i - 1)
            val next = clusters.getOrNull(i + 1)
            when {
                c.hasMaddahWajibOrLazim -> {
                    val isLazim = (next != null && (next.hasShadda || next.hasSukun)) || c.hasShadda
                    out[i] = if (isLazim) 6 else 4
                }
                c.hasMaddahJaiz -> out[i] = 4
                c.hasDaggerAlif -> out[i] = 2
                c.baseChar == ALIF && c.isBare && prev?.hasFatha == true -> out[i] = 2
                c.baseChar == YEH && (c.hasSukun || c.isBare) && prev?.hasKasra == true -> out[i] = 2
                c.baseChar == WAW && (c.hasSukun || c.isBare) && prev?.hasDamma == true -> out[i] = 2
                c.baseChar == HEH && (c.hasInvertedDamma || c.hasSubscriptAlif) -> out[i] = 2
            }
        }
    }

    private fun maddKindFor(beats: Int): PacerBeatKind = when {
        beats >= 6 -> PacerBeatKind.MADD_6
        beats >= 4 -> PacerBeatKind.MADD_4
        else -> PacerBeatKind.MADD_2
    }

    private fun parseClusters(word: String): List<BeatCluster> {
        val result = ArrayList<BeatCluster>()
        var i = 0
        while (i < word.length) {
            val ch = word[i]
            if (isArabicCombiningMark(ch)) {
                i++
                continue
            }
            val start = i
            i++
            val marks = StringBuilder()
            while (i < word.length && isArabicCombiningMark(word[i])) {
                marks.append(word[i])
                i++
            }
            result.add(BeatCluster(ch, start, i, marks.toString()))
        }
        return result
    }

    private fun isArabicCombiningMark(ch: Char): Boolean {
        val cp = ch.code
        return (cp in 0x064B..0x065F) ||
                cp == 0x0670 ||
                (cp in 0x06D6..0x06ED && cp != 0x06DE && cp != 0x06E9) ||
                (cp in 0x08D4..0x08FF)
    }
}
