package com.quranapp.android.screens.chapterInfo

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import com.quranapp.android.screens.tafsir.normalizeTafsirInlineText

internal const val CHAPTER_INFO_REF_TAG = "chapter_info_verse_ref"

internal sealed interface ChapterInfoBlock {
    data class Heading(val level: Int, val text: String) : ChapterInfoBlock
    data class Paragraph(val text: AnnotatedString) : ChapterInfoBlock
    data class ListItem(val bullet: String, val text: AnnotatedString) : ChapterInfoBlock
}

private val styleOrScriptRegex = Regex(
    """<(style|script)\b[^>]*>.*?</\1>""",
    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
)
private val doubleBrRegex = Regex(
    """(?:<br\s*/?>\s*){2,}""",
    RegexOption.IGNORE_CASE,
)
private val adjacentTagGlueRegex = Regex(
    """([A-Za-z0-9.,;:!?'"’”\)])((?:</(?:span|em|i|strong|b)>\s*)+(?:<(?:span|em|i|strong|b)\b[^>]*>\s*)+)([A-Za-z])""",
    RegexOption.IGNORE_CASE,
)
private val blockSplitRegex = Regex(
    """<h([1-4])\b[^>]*>(.*?)</h\1>|<(ul|ol)\b[^>]*>(.*?)</\3>|<(p|div)\b[^>]*>(.*?)</\5>""",
    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
)
private val listItemRegex = Regex(
    """<li\b[^>]*>(.*?)</li>""",
    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
)
private val inlineTagRegex = Regex("""<(/?)([a-zA-Z0-9]+)\b([^>]*)>""")
private val hrefAttrRegex = Regex("""\bhref\s*=\s*(?:"([^"]*)"|'([^']*)')""", RegexOption.IGNORE_CASE)
private val verseRefHrefRegex = Regex("""(?:^|/)(\d{1,3})[:/](\d{1,3})(?:-(\d{1,3}))?$""")
private val bracketAyahRefRegex = Regex("""\[(\d{1,3})(?:\s*[-–—]\s*(\d{1,3}))?]""")
private val arabicRunRegex = Regex("""[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\uFDFA-\uFDFD][\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\uFDFA-\uFDFD\s\u0640\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED]*""")
private val multiWhitespaceRegex = Regex("""[ \t]{2,}""")
private val trailingColonHeadingRegex = Regex("""^\s*<(?:strong|b)\b[^>]*>(.*?)</(?:strong|b)>\s*$""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))

internal fun parseChapterInfoHtml(
    rawHtml: String,
    linkColor: Color,
    arabicFontFamily: FontFamily? = null,
    chapterNo: Int = 0,
    maxVerseNo: Int = 0,
): List<ChapterInfoBlock> {
    if (rawHtml.isBlank()) return emptyList()

    // 1. Strip any script/style, fix missing space across adjacent inline tags, and promote <br><br>
    //    inside paragraphs into distinct paragraph boundaries.
    val cleaned = styleOrScriptRegex.replace(rawHtml, "")
        .let { text ->
            adjacentTagGlueRegex.replace(text) { m ->
                val left = m.groupValues[1]
                val right = m.groupValues[3]
                val middle = m.value.substring(left.length, m.value.length - right.length)
                "$left$middle $right"
            }
        }
        .let { text ->
            // Split double <br><br> inside <p>...</p> so embedded section headings separate cleanly
            doubleBrRegex.replace(text, "</p><p>")
        }
        .trim()

    if (cleaned.isEmpty()) return emptyList()

    val blocks = ArrayList<ChapterInfoBlock>()

    fun addParagraphFragment(fragment: String) {
        val trimmed = fragment.trim()
        if (trimmed.isEmpty()) return

        // Detect standalone bold headings such as `<p><strong>Themes and Purpose:</strong></p>`
        // including after `<br><br>` splits that leave stray leading `</span></em>` tags
        val strippedOuterSpans = trimmed
            .replace(Regex("""^(?:\s*</?(?:span|em|i)\b[^>]*>)+""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""(?:\s*</?(?:span|em|i)\b[^>]*>)+$""", RegexOption.IGNORE_CASE), "")
            .trim()
        val boldMatch = trailingColonHeadingRegex.matchEntire(strippedOuterSpans)
        if (boldMatch != null) {
            val plainHeading = stripTagsAndDecode(boldMatch.groupValues[1]).trim()
            if (plainHeading.isNotEmpty() && plainHeading.length <= 90) {
                val displayHeading = plainHeading.removeSuffix(":").trim()
                if (displayHeading.isNotEmpty()) {
                    blocks.add(ChapterInfoBlock.Heading(level = 2, text = displayHeading))
                    return
                }
            }
        }

        val annotated = parseInlineChapterInfo(
            fragment = trimmed,
            linkColor = linkColor,
            arabicFontFamily = arabicFontFamily,
            chapterNo = chapterNo,
            maxVerseNo = maxVerseNo,
        )
        if (annotated.text.isNotBlank()) {
            blocks.add(ChapterInfoBlock.Paragraph(annotated))
        }
    }

    var cursor = 0
    for (match in blockSplitRegex.findAll(cleaned)) {
        if (match.range.first > cursor) {
            val loose = cleaned.substring(cursor, match.range.first)
                .replace(Regex("""</?p\b[^>]*>""", RegexOption.IGNORE_CASE), "")
                .trim()
            if (loose.isNotEmpty()) {
                addParagraphFragment(loose)
            }
        }

        val headingLevel = match.groupValues[1]
        val headingBody = match.groupValues[2]
        val listTag = match.groupValues[3].lowercase()
        val listBody = match.groupValues[4]
        val paraTag = match.groupValues[5].lowercase()
        val paraBody = match.groupValues[6]

        when {
            headingLevel.isNotEmpty() -> {
                val text = stripTagsAndDecode(headingBody).trim().removeSuffix(":").trim()
                if (text.isNotEmpty()) {
                    blocks.add(ChapterInfoBlock.Heading(headingLevel.toIntOrNull() ?: 2, text))
                }
            }

            listTag.isNotEmpty() -> {
                var itemNum = 1
                for (li in listItemRegex.findAll(listBody)) {
                    val annotated = parseInlineChapterInfo(
                        fragment = li.groupValues[1].trim(),
                        linkColor = linkColor,
                        arabicFontFamily = arabicFontFamily,
                        chapterNo = chapterNo,
                        maxVerseNo = maxVerseNo,
                    )
                    if (annotated.text.isNotBlank()) {
                        val bullet = if (listTag == "ol") "${itemNum++}." else "•"
                        blocks.add(ChapterInfoBlock.ListItem(bullet = bullet, text = annotated))
                    }
                }
            }

            paraTag.isNotEmpty() -> {
                addParagraphFragment(paraBody)
            }
        }

        cursor = match.range.last + 1
    }

    if (cursor < cleaned.length) {
        val tail = cleaned.substring(cursor)
            .replace(Regex("""</?p\b[^>]*>""", RegexOption.IGNORE_CASE), "")
            .trim()
        if (tail.isNotEmpty()) {
            addParagraphFragment(tail)
        }
    }

    return blocks
}

private fun parseInlineChapterInfo(
    fragment: String,
    linkColor: Color,
    arabicFontFamily: FontFamily?,
    chapterNo: Int,
    maxVerseNo: Int,
): AnnotatedString {
    val cleaned = fragment.trim()
    return buildAnnotatedString {
        var boldDepth = 0
        var italicDepth = 0
        var supDepth = 0
        var activeRef: String? = null
        var activeRefStart = -1

        fun appendPlainStyled(text: String) {
            if (text.isEmpty()) return
            val start = length
            append(text)
            val end = length

            if (boldDepth > 0) {
                addStyle(SpanStyle(fontWeight = FontWeight.SemiBold), start, end)
            }
            if (italicDepth > 0) {
                addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, end)
            }
            if (supDepth > 0) {
                addStyle(
                    SpanStyle(
                        fontSize = 11.sp,
                        baselineShift = BaselineShift.Superscript,
                    ),
                    start,
                    end,
                )
            }
            if (arabicFontFamily != null) {
                for (ar in arabicRunRegex.findAll(text)) {
                    val runStart = start + ar.range.first
                    val runEnd = start + ar.range.last + 1
                    addStyle(SpanStyle(fontFamily = arabicFontFamily), runStart, runEnd)
                }
            }
        }

        fun appendStyled(raw: String) {
            val decoded = multiWhitespaceRegex.replace(
                normalizeTafsirInlineText(decodeEntities(raw), normalizeLatinBackticks = false),
                " ",
            )
            if (decoded.isEmpty()) return
            // Avoid leading spaces right at the start of a paragraph or right after a newline
            val normalized = if (length == 0 || this.toAnnotatedString().text.endsWith("\n")) {
                decoded.trimStart()
            } else {
                decoded
            }
            if (normalized.isEmpty()) return

            if (chapterNo <= 0 || maxVerseNo <= 0 || activeRef != null) {
                appendPlainStyled(normalized)
                return
            }

            var pos = 0
            for (m in bracketAyahRefRegex.findAll(normalized)) {
                val from = m.groupValues[1].toIntOrNull()
                val to = m.groupValues[2].toIntOrNull() ?: from
                if (from == null || to == null || from < 1 || to < from || to > maxVerseNo) {
                    continue
                }
                if (m.range.first > pos) {
                    appendPlainStyled(normalized.substring(pos, m.range.first))
                }
                // Ensure a clean space before the verse chip when glued to preceding text (e.g. `you”[3]`)
                val prevText = this.toAnnotatedString().text
                if (prevText.isNotEmpty() && !prevText.last().isWhitespace() && prevText.last() != '(') {
                    append(" ")
                }
                val label = if (from == to) "($chapterNo:$from)" else "($chapterNo:$from–$to)"
                val linkStart = length
                append(label)
                val linkEnd = length
                addStyle(
                    SpanStyle(
                        color = linkColor,
                        fontWeight = FontWeight.Medium,
                    ),
                    linkStart,
                    linkEnd,
                )
                addStringAnnotation(CHAPTER_INFO_REF_TAG, "$chapterNo:$from:$to", linkStart, linkEnd)
                pos = m.range.last + 1
            }
            if (pos < normalized.length) {
                appendPlainStyled(normalized.substring(pos))
            }
        }

        var cursor = 0
        for (match in inlineTagRegex.findAll(cleaned)) {
            if (match.range.first > cursor) {
                appendStyled(cleaned.substring(cursor, match.range.first))
            }
            val isClosing = match.groupValues[1] == "/"
            val tag = match.groupValues[2].lowercase()
            val attrs = match.groupValues[3]

            when (tag) {
                "br" -> {
                    val currentText = toAnnotatedString().text
                    if (currentText.isNotEmpty() && !currentText.endsWith("\n")) {
                        append("\n")
                    }
                }

                "b", "strong" -> boldDepth = if (isClosing) (boldDepth - 1).coerceAtLeast(0) else boldDepth + 1
                "i", "em" -> italicDepth = if (isClosing) (italicDepth - 1).coerceAtLeast(0) else italicDepth + 1
                "sup" -> supDepth = if (isClosing) (supDepth - 1).coerceAtLeast(0) else supDepth + 1
                "a" -> {
                    if (!isClosing) {
                        val href = hrefAttrRegex.find(attrs)?.let { m ->
                            m.groupValues[1].ifEmpty { m.groupValues[2] }
                        }
                        val refMatch = href?.let { verseRefHrefRegex.find(it.trim()) }
                        if (refMatch != null) {
                            val ch = refMatch.groupValues[1]
                            val from = refMatch.groupValues[2]
                            val to = refMatch.groupValues[3].ifEmpty { from }
                            activeRef = "$ch:$from:$to"
                            activeRefStart = length
                        }
                    } else if (activeRef != null && activeRefStart >= 0 && length > activeRefStart) {
                        addStyle(
                            SpanStyle(
                                color = linkColor,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline,
                            ),
                            activeRefStart,
                            length,
                        )
                        addStringAnnotation(CHAPTER_INFO_REF_TAG, activeRef!!, activeRefStart, length)
                        activeRef = null
                        activeRefStart = -1
                    }
                }
            }
            cursor = match.range.last + 1
        }

        if (cursor < cleaned.length) {
            appendStyled(cleaned.substring(cursor))
        }
    }.let { raw ->
        // Trim trailing whitespace/newlines cleanly
        val trimmedText = raw.text.trimEnd()
        if (trimmedText.length == raw.text.length) raw else raw.subSequence(0, trimmedText.length)
    }
}

private fun stripTagsAndDecode(input: String): String {
    val noTags = inlineTagRegex.replace(input, "")
    return multiWhitespaceRegex.replace(decodeEntities(noTags), " ")
}

private fun decodeEntities(input: String): String =
    input
        .replace("&nbsp;", " ")
        .replace("\u00A0", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
