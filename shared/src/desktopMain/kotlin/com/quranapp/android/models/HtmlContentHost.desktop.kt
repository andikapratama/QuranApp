package com.quranapp.android.models

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

actual fun htmlContentHandle(): HtmlContentHandle = DesktopHtmlContentHandle()

class DesktopHtmlContentHandle : HtmlContentHandle {
    internal var onScrollToTop: (() -> Unit)? = null
    internal var onFontScaleChanged: ((Float) -> Unit)? = null

    override fun scrollToTop() {
        onScrollToTop?.invoke()
    }

    override fun evaluate(script: String) {
        val match = FONT_SIZE_PERCENT_REGEX.find(script)
        val pct = match?.groupValues?.getOrNull(1)?.toFloatOrNull()
        if (pct != null && pct in 40f..300f) {
            onFontScaleChanged?.invoke(pct / 100f)
        }
    }

    private companion object {
        val FONT_SIZE_PERCENT_REGEX = Regex("""fontSize\s*=\s*['"](\d+(?:\.\d+)?)%['"]""")
    }
}

internal sealed class DesktopHtmlBindings : HtmlContentBindings {
    data class ChapterInfo(
        val onPageFinished: () -> Unit,
        val onOpenReference: (chapterNo: Int, fromVerse: Int, toVerse: Int) -> Unit,
    ) : DesktopHtmlBindings()

    data class Tafsir(
        val onPageReady: () -> Unit,
        val onOpenReference: (chapterNo: Int, verses: String) -> Unit,
        val onScrollChanged: (scrollY: Int) -> Unit,
    ) : DesktopHtmlBindings()
}

@Composable
actual fun rememberChapterInfoHtmlBindings(
    data: ChapterInfoContentData,
    onPageFinished: () -> Unit,
    onOpenReference: (chapterNo: Int, fromVerse: Int, toVerse: Int) -> Unit,
): HtmlContentBindings = remember(data, onPageFinished, onOpenReference) {
    DesktopHtmlBindings.ChapterInfo(
        onPageFinished = onPageFinished,
        onOpenReference = onOpenReference,
    )
}

@Composable
actual fun rememberTafsirHtmlBindings(
    tafsirKey: String,
    scriptCode: String,
    atlasPngImages: Map<String, ByteArray>?,
    onPageReady: () -> Unit,
    onOpenReference: (chapterNo: Int, verses: String) -> Unit,
    onScrollChanged: (scrollY: Int) -> Unit,
): HtmlContentBindings = remember(tafsirKey, scriptCode, onPageReady, onOpenReference, onScrollChanged) {
    DesktopHtmlBindings.Tafsir(
        onPageReady = onPageReady,
        onOpenReference = onOpenReference,
        onScrollChanged = onScrollChanged,
    )
}

@Suppress("DEPRECATION")
@Composable
actual fun HtmlContentHost(
    page: HtmlPage?,
    bindings: HtmlContentBindings,
    handle: HtmlContentHandle,
    modifier: Modifier,
    onBeforeLoad: () -> Unit,
) {
    val desktopHandle = handle as DesktopHtmlContentHandle
    val desktopBindings = bindings as? DesktopHtmlBindings
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var fontScale by remember { mutableFloatStateOf(1f) }

    desktopHandle.onScrollToTop = {
        scope.launch { scrollState.animateScrollTo(0) }
    }
    desktopHandle.onFontScaleChanged = { scale ->
        fontScale = scale
    }

    LaunchedEffect(scrollState, desktopBindings) {
        if (desktopBindings is DesktopHtmlBindings.Tafsir) {
            snapshotFlow { scrollState.value }
                .distinctUntilChanged()
                .collect { y -> desktopBindings.onScrollChanged(y) }
        }
    }

    val linkColor = MaterialTheme.colorScheme.primary
    val parsedText = remember(page?.reloadKey, page?.html, linkColor) {
        if (page == null) AnnotatedString("") else htmlToAnnotatedString(page.html, linkColor)
    }

    LaunchedEffect(page?.reloadKey) {
        if (page != null) {
            onBeforeLoad()
            scrollState.scrollTo(0)
            when (desktopBindings) {
                is DesktopHtmlBindings.ChapterInfo -> desktopBindings.onPageFinished()
                is DesktopHtmlBindings.Tafsir -> desktopBindings.onPageReady()
                null -> Unit
            }
        }
    }

    SelectionContainer(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 18.dp),
        ) {
            ClickableText(
                text = parsedText,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = (16f * fontScale).sp,
                    lineHeight = (26f * fontScale).sp,
                ),
                onClick = { offset ->
                    val ref = parsedText.getStringAnnotations(tag = VERSE_REF_TAG, start = offset, end = offset)
                        .firstOrNull()?.item ?: return@ClickableText
                    val parts = ref.split("/")
                    val chapter = parts.getOrNull(0)?.toIntOrNull() ?: return@ClickableText
                    val versesStr = parts.getOrNull(1) ?: return@ClickableText
                    when (desktopBindings) {
                        is DesktopHtmlBindings.Tafsir -> desktopBindings.onOpenReference(chapter, versesStr)
                        is DesktopHtmlBindings.ChapterInfo -> {
                            val bounds = versesStr.split("-")
                            val from = bounds.getOrNull(0)?.toIntOrNull() ?: return@ClickableText
                            val to = bounds.getOrNull(1)?.toIntOrNull() ?: from
                            desktopBindings.onOpenReference(chapter, from, to)
                        }

                        null -> Unit
                    }
                },
            )
        }
    }
}

private const val VERSE_REF_TAG = "verse_ref"

private val STYLE_OR_SCRIPT_REGEX = Regex("""<(style|script)\b[^>]*>.*?</\1>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
private val BODY_REGEX = Regex("""<body\b[^>]*>(.*)</body>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
private val ANCHOR_REF_REGEX = Regex("""<a\b[^>]*href\s*=\s*["']https?://quranapp\.verse\.ref/([^"']+)["'][^>]*>(.*?)</a>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
private val HEADING_REGEX = Regex("""<h([1-4])\b[^>]*>(.*?)</h\1>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
private val BLOCK_TAG_REGEX = Regex("""</?(p|div|br|li|blockquote|hr|tr)\b[^>]*>""", RegexOption.IGNORE_CASE)
private val ANY_TAG_REGEX = Regex("""<[^>]+>""")
private val MULTI_NEWLINE_REGEX = Regex("""\n{3,}""")

private fun htmlToAnnotatedString(
    rawHtml: String,
    linkColor: androidx.compose.ui.graphics.Color,
): AnnotatedString {
    val body = BODY_REGEX.find(rawHtml)?.groupValues?.getOrNull(1) ?: rawHtml
    val cleaned = STYLE_OR_SCRIPT_REGEX.replace(body, "")

    // Replace verse reference links and headings with lightweight markers before stripping tags.
    val withHeadings = HEADING_REGEX.replace(cleaned) { m ->
        "\n\n[[H]]${stripTags(m.groupValues[2])}[[/H]]\n\n"
    }
    val withRefs = ANCHOR_REF_REGEX.replace(withHeadings) { m ->
        "[[REF:${m.groupValues[1]}]]${stripTags(m.groupValues[2])}[[/REF]]"
    }
    val plain = decodeEntities(
        MULTI_NEWLINE_REGEX.replace(
            ANY_TAG_REGEX.replace(
                BLOCK_TAG_REGEX.replace(withRefs, "\n"),
                "",
            ),
            "\n\n",
        ).trim(),
    )

    return buildAnnotatedString {
        var idx = 0
        while (idx < plain.length) {
            when {
                plain.startsWith("[[H]]", idx) -> {
                    val end = plain.indexOf("[[/H]]", idx + 5)
                    if (end > idx) {
                        val content = plain.substring(idx + 5, end).trim()
                        val start = length
                        append(content)
                        addStyle(
                            SpanStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp),
                            start,
                            length,
                        )
                        idx = end + 6
                    } else {
                        append(plain[idx++])
                    }
                }

                plain.startsWith("[[REF:", idx) -> {
                    val closeMarker = plain.indexOf("]]", idx + 6)
                    val end = if (closeMarker > 0) plain.indexOf("[[/REF]]", closeMarker + 2) else -1
                    if (closeMarker > idx && end > closeMarker) {
                        val target = plain.substring(idx + 6, closeMarker)
                        val label = plain.substring(closeMarker + 2, end)
                        val start = length
                        append(label)
                        addStyle(
                            SpanStyle(
                                color = linkColor,
                                fontWeight = FontWeight.Medium,
                                textDecoration = TextDecoration.Underline,
                            ),
                            start,
                            length,
                        )
                        addStringAnnotation(VERSE_REF_TAG, target, start, length)
                        idx = end + 8
                    } else {
                        append(plain[idx++])
                    }
                }

                else -> {
                    append(plain[idx++])
                }
            }
        }
    }
}

private fun stripTags(input: String): String =
    decodeEntities(ANY_TAG_REGEX.replace(input, ""))

private fun decodeEntities(input: String): String =
    input
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
