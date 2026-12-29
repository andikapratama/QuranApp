package com.quranapp.android.reader.guided

import kotlin.math.abs

/**
 * Aligns verse-level Indonesian transliteration text (from `transliterasiIndonesia.txt`,
 * including `<b>...</b>` long-vowel tags) to each [GuidedChunk] in an ayah using
 * monotone dynamic programming over Arabic-to-Latin consonant skeletons.
 */
object ChunkTransliterationAligner {

    fun align(
        chunks: List<GuidedChunk>,
        transliterationRaw: String?,
    ): List<String> {
        if (chunks.isEmpty()) return emptyList()
        val raw = transliterationRaw?.trim().orEmpty()
        if (raw.isEmpty()) return List(chunks.size) { "" }
        if (chunks.size == 1) return listOf(raw)

        var tokens = raw.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return List(chunks.size) { "" }

        // If transliteration has fewer space-separated tokens than chunks (e.g., hyphenated across a stop),
        // split hyphenated tokens so every chunk can match its own segment.
        if (tokens.size < chunks.size) {
            val expanded = ArrayList<String>(tokens.size * 2)
            for (t in tokens) {
                if ('-' in t) {
                    expanded.addAll(t.split('-').filter { it.isNotEmpty() })
                } else {
                    expanded.add(t)
                }
            }
            if (expanded.size >= tokens.size) {
                tokens = expanded
            }
        }

        val cCount = chunks.size
        val tCount = tokens.size

        // If still fewer tokens than chunks, greedily assign by relative word count
        if (tCount <= cCount) {
            return assignSparse(chunks, tokens)
        }

        val chunkSkeletons = chunks.map { chunk ->
            arabicSkeleton(chunk.words.joinToString(" ") { it.displayText })
        }
        val chunkWordCounts = chunks.map { it.words.size }
        val tokenSkeletons = tokens.map { latinSkeleton(it) }

        val inf = 1_000_000_000
        val dp = Array(cCount + 1) { IntArray(tCount + 1) { inf } }
        val prevSplit = Array(cCount + 1) { IntArray(tCount + 1) { -1 } }
        dp[0][0] = 0

        for (i in 1..cCount) {
            val minJ = i
            val maxJ = tCount - (cCount - i)
            val arSkel = chunkSkeletons[i - 1]
            val expectedWords = chunkWordCounts[i - 1]

            for (j in minJ..maxJ) {
                val minStart = i - 1
                // Bound max tokens per single chunk for speed (a chunk rarely needs > words + 4 tokens)
                val maxSpan = (expectedWords + 5).coerceAtLeast(6)
                val startLo = maxOf(minStart, j - maxSpan)

                var bestCost = inf
                var bestStart = -1
                for (start in startLo until j) {
                    val prevCost = dp[i - 1][start]
                    if (prevCost >= inf) continue

                    val spanLen = j - start
                    val combinedLat = buildString {
                        for (k in start until j) {
                            append(tokenSkeletons[k])
                        }
                    }

                    val dist = editDistance(arSkel, combinedLat)
                    // Small tie-breaker preferring token count close to word count (accounting for wa/hyphen merges)
                    val lenPenalty = abs(spanLen - expectedWords)
                    val total = prevCost + dist * 4 + lenPenalty
                    if (total < bestCost) {
                        bestCost = total
                        bestStart = start
                    }
                }
                dp[i][j] = bestCost
                prevSplit[i][j] = bestStart
            }
        }

        // Backtrack optimal token ranges per chunk
        val result = Array(cCount) { "" }
        var curEnd = tCount
        for (i in cCount downTo 1) {
            val start = prevSplit[i][curEnd]
            if (start < 0 || start >= curEnd) {
                return assignSparse(chunks, tokens)
            }
            result[i - 1] = tokens.subList(start, curEnd)
                .joinToString(" ")
                .trimEnd(',', ';')
            curEnd = start
        }
        return result.toList()
    }

    private fun assignSparse(chunks: List<GuidedChunk>, tokens: List<String>): List<String> {
        val result = Array(chunks.size) { "" }
        val count = minOf(chunks.size, tokens.size)
        for (i in 0 until count) {
            result[i] = tokens[i].trimEnd(',', ';')
        }
        if (tokens.size > chunks.size && chunks.isNotEmpty()) {
            result[chunks.lastIndex] = tokens.subList(chunks.lastIndex, tokens.size)
                .joinToString(" ")
                .trimEnd(',', ';')
        }
        return result.toList()
    }

    /**
     * Maps Arabic letters to a simplified Latin consonant skeleton comparable with
     * Indonesian Kemenag transliteration.
     */
    internal fun arabicSkeleton(arabic: String): String {
        val sb = StringBuilder(arabic.length)
        for (ch in arabic) {
            when (ch) {
                '\u0628' -> sb.append('b')
                '\u062A', '\u0629', '\u0637' -> sb.append('t')
                '\u062B', '\u0633', '\u0635' -> sb.append('s')
                '\u062C' -> sb.append('j')
                '\u062D', '\u0647' -> sb.append('h')
                '\u062E' -> sb.append("kh")
                '\u062F', '\u0636' -> sb.append('d')
                '\u0630', '\u0632', '\u0638' -> sb.append('z')
                '\u0631' -> sb.append('r')
                '\u0634' -> sb.append("sy")
                '\u0639' -> sb.append('\'')
                '\u063A' -> sb.append('g')
                '\u0641' -> sb.append('f')
                '\u0642' -> sb.append('q')
                '\u0643' -> sb.append('k')
                '\u0644' -> sb.append('l')
                '\u0645' -> sb.append('m')
                '\u0646' -> sb.append('n')
                '\u0648' -> sb.append('w')
                '\u064A' -> sb.append('y')
            }
        }
        return sb.toString()
    }

    /**
     * Maps Indonesian or International transliteration (stripping `<b>`, vowels, punctuation)
     * to the same simplified consonant skeleton as [arabicSkeleton].
     */
    internal fun latinSkeleton(translit: String): String {
        val cleaned = translit
            .replace("<b>", "")
            .replace("</b>", "")
            .replace("<q>", "")
            .replace("</q>", "")
            .lowercase()

        val sb = StringBuilder(cleaned.length)
        var i = 0
        while (i < cleaned.length) {
            val ch = cleaned[i]
            val next = if (i + 1 < cleaned.length) cleaned[i + 1] else '\u0000'
            when (ch) {
                'b' -> sb.append('b')
                't', 'ṭ' -> {
                    // International "th" corresponds to Arabic tha (mapped to 's' in arabicSkeleton)
                    if (ch == 't' && next == 'h') {
                        sb.append('s')
                        i++
                    } else {
                        sb.append('t')
                    }
                }
                's', 'ṣ', 'ṡ' -> {
                    // Indonesian "sy" and International "sh" correspond to Arabic shin
                    if (ch == 's' && (next == 'y' || next == 'h')) {
                        sb.append("sy")
                        i++
                    } else {
                        sb.append('s')
                    }
                }
                'j' -> sb.append('j')
                'h', 'ḥ' -> sb.append('h')
                'k' -> {
                    if (next == 'h') {
                        sb.append("kh")
                        i++
                    } else {
                        sb.append('k')
                    }
                }
                'd', 'ḍ' -> {
                    // International "dh" corresponds to Arabic dhal (mapped to 'z' in arabicSkeleton)
                    if (ch == 'd' && next == 'h') {
                        sb.append('z')
                        i++
                    } else {
                        sb.append('d')
                    }
                }
                'z', 'ż', 'ẓ' -> sb.append('z')
                'r' -> sb.append('r')
                'g' -> {
                    // Indonesian "g" and International "gh" correspond to Arabic ghain
                    sb.append('g')
                    if (next == 'h') {
                        i++
                    }
                }
                'f' -> sb.append('f')
                'q' -> sb.append('q')
                'l' -> sb.append('l')
                'm' -> sb.append('m')
                'n' -> {
                    // Indonesian ikhfa "ng" corresponds to Arabic nun
                    if (next == 'g') {
                        sb.append('n')
                        i++
                    } else {
                        sb.append('n')
                    }
                }
                'w' -> sb.append('w')
                'y' -> sb.append('y')
                '\'', '\u2018' -> sb.append('\'')
            }
            i++
        }
        return sb.toString()
    }

    private fun editDistance(a: String, b: String): Int {
        val n = a.length
        val m = b.length
        if (n == 0) return m
        if (m == 0) return n

        var prev = IntArray(m + 1) { it }
        var curr = IntArray(m + 1)
        for (i in 1..n) {
            curr[0] = i
            val ca = a[i - 1]
            for (j in 1..m) {
                val cost = if (ca == b[j - 1]) 0 else 1
                curr[j] = minOf(
                    prev[j] + 1,
                    curr[j - 1] + 1,
                    prev[j - 1] + cost,
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[m]
    }
}
