package com.quranapp.android.screens.chapterInfo

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChapterInfoHtmlParserTest {

    @Test
    fun parsesEnglishChapterInfoWithHeadingsBulletsAndBrSplits() {
        val sample = """
            <p><strong>Themes and Purpose:</strong></p>
            <p><em><span style="font-weight: 400;">Sūrat al-Fātiḥah serves as a preface to the Quran.</span></em><em><span style="font-weight: 400;">which stands in contrast.<br><br></span></em><strong>Context of Revelation:</strong></p>
            <p><strong>Era:</strong><span style="font-weight: 400;"> This surah is Makkan&nbsp;by majority.</span></p>
            <ul>
                <li><strong>Opening praise:</strong> Establishing Allah&amp;apos;s mercy.</li>
                <li>Seeking guidance to the Straight Path.</li>
            </ul>
        """.trimIndent()

        val blocks = parseChapterInfoHtml(sample, linkColor = Color.Blue)

        val headings = blocks.filterIsInstance<ChapterInfoBlock.Heading>()
        val paragraphs = blocks.filterIsInstance<ChapterInfoBlock.Paragraph>()
        val listItems = blocks.filterIsInstance<ChapterInfoBlock.ListItem>()

        assertTrue("Expected Themes and Purpose heading", headings.any { it.text == "Themes and Purpose" })
        assertTrue("Expected Context of Revelation heading", headings.any { it.text == "Context of Revelation" })
        assertTrue("Expected 2 list items", listItems.size == 2)
        assertTrue("Expected Era paragraph", paragraphs.any { it.text.text.startsWith("Era:") })

        // Verify adjacent tag glue inserted a space between "Quran." and "which"
        assertTrue(
            "Expected space between adjacent tags",
            paragraphs.any { it.text.text.contains("Quran. which stands") },
        )

        // Verify zero raw HTML tags or &nbsp; leaked
        val allText = blocks.joinToString("\n") {
            when (it) {
                is ChapterInfoBlock.Heading -> it.text
                is ChapterInfoBlock.Paragraph -> it.text.text
                is ChapterInfoBlock.ListItem -> it.text.text
            }
        }
        assertFalse("Should not contain raw HTML tags", allText.contains("<p>") || allText.contains("<strong>") || allText.contains("<span"))
        assertFalse("Should not contain raw &nbsp;", allText.contains("&nbsp;"))
    }

    @Test
    fun parsesIndonesianChapterInfoWithHeadingsAndParagraphs() {
        val sample = """
            <p>Surat Al-Ma-idah terdiri dari 120 ayat dan termasuk surat Madaniyyah.</p>
            <h3>Pokok-Pokok Isi:</h3>
            <h2>1. Keimanan:</h2>
            <p>Bantahan terhadap orang-orang yang mempertuhankan Nabi 'Isa a.s.</p>
        """.trimIndent()

        val blocks = parseChapterInfoHtml(sample, linkColor = Color.Blue)

        val headings = blocks.filterIsInstance<ChapterInfoBlock.Heading>()
        val paragraphs = blocks.filterIsInstance<ChapterInfoBlock.Paragraph>()

        assertTrue("Expected Pokok-Pokok Isi heading", headings.any { it.text == "Pokok-Pokok Isi" && it.level == 3 })
        assertTrue("Expected 1. Keimanan heading", headings.any { it.text == "1. Keimanan" && it.level == 2 })
        assertTrue("Expected 2 paragraphs", paragraphs.size == 2)
    }

    @Test
    fun parsesVerseReferenceLinks() {
        val sample = """<p>See <a href="/5:2">Al-Ma'idah 5:2</a> and <a href="/2:1-5">2:1-5</a>.</p>"""
        val blocks = parseChapterInfoHtml(sample, linkColor = Color.Blue)
        val para = blocks.filterIsInstance<ChapterInfoBlock.Paragraph>().single()
        val annotations = para.text.getStringAnnotations(CHAPTER_INFO_REF_TAG, 0, para.text.length)

        assertTrue("Expected 2 reference annotations", annotations.size == 2)
        assertTrue(annotations.any { it.item == "5:2:2" })
        assertTrue(annotations.any { it.item == "2:1:5" })
    }

    @Test
    fun convertsBracketedAyahNumbersIntoClickableReferences() {
        val sample = """<p>Proclamation “Today I have perfected your religion”[3] and opening summary [1-4].</p>"""
        val blocks = parseChapterInfoHtml(
            rawHtml = sample,
            linkColor = Color.Blue,
            chapterNo = 5,
            maxVerseNo = 120,
        )
        val para = blocks.filterIsInstance<ChapterInfoBlock.Paragraph>().single()
        assertTrue("Expected formatted (5:3)", para.text.text.contains("religion” (5:3)"))
        assertTrue("Expected formatted (5:1–4)", para.text.text.contains("summary (5:1–4)"))
        assertFalse("Should not contain raw [3] brackets", para.text.text.contains("[3]"))

        val annotations = para.text.getStringAnnotations(CHAPTER_INFO_REF_TAG, 0, para.text.length)
        assertTrue(annotations.any { it.item == "5:3:3" })
        assertTrue(annotations.any { it.item == "5:1:4" })
    }
}
