package com.quranapp.android

import com.quranapp.android.backup.BackupBookmark
import com.quranapp.android.backup.BackupCodec
import com.quranapp.android.components.reader.guided.estimateClusterTopEm
import com.quranapp.android.components.reader.guided.gravityBounceArc
import com.quranapp.android.components.reader.guided.impactSquashScale
import com.quranapp.android.models.BookmarkTagCatalog
import com.quranapp.android.reader.guided.PacerTickWaveform
import com.quranapp.android.reader.guided.computePacerAudioBeat
import com.quranapp.android.repository.VerseTopicsRepository
import com.quranapp.android.utils.quran.QuranMeta
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Instant

class RecitationAndBookmarksTest {

    @Test
    fun quranMetaCumulativeCountsEqual6236() {
        assertEquals(114, QuranMeta.chapterVerseCounts.size)
        assertEquals(QuranMeta.TOTAL_AYAHS, QuranMeta.chapterVerseCounts.sum())
        assertEquals(1, QuranMeta.getGlobalAyahIndex(1, 1))
        assertEquals(7, QuranMeta.getGlobalAyahIndex(1, 7))
        assertEquals(8, QuranMeta.getGlobalAyahIndex(2, 1))
        assertEquals(6236, QuranMeta.getGlobalAyahIndex(114, 6))
        assertEquals(1f, QuranMeta.getQuranProgressFraction(114, 6), 0.0001f)
        assertTrue(QuranMeta.getQuranProgressFraction(2, 142) in 0.02f..0.03f)
    }

    @Test
    fun bookmarkTagCatalogSanitizesAndRoundTrips() {
        val raw = listOf("🤲 Dua", "dua", "Patience", "💩 Test", "❤️ Favorite|extra", "   ")
        val encoded = BookmarkTagCatalog.encodeTags(raw)
        val decoded = BookmarkTagCatalog.decodeTags(encoded)

        assertEquals(listOf("🤲 Dua", "dua", "Patience", "Test", "❤️ Favorite extra"), decoded)
        assertFalse(decoded.any { it.contains("💩") })

        // Verify no disallowed emojis exist in presets or respectful emoji palette
        for (emoji in BookmarkTagCatalog.respectfulEmojis) {
            assertEquals(emoji, BookmarkTagCatalog.sanitizeTag(emoji))
        }

        val toggled = BookmarkTagCatalog.toggleTag(listOf("Patience", "🤲 Dua"), "patience")
        assertEquals(listOf("🤲 Dua"), toggled)
    }

    @Test
    fun verseTopicsAssetParsesWithHighCoverageAndLocalization() {
        val tsvFile = File("src/commonMain/composeResources/files/topics/verse_topics.tsv")
        assertTrue("Expected bundled verse_topics.tsv at ${tsvFile.absolutePath}", tsvFile.exists())

        val index = VerseTopicsRepository.parse(tsvFile.readText())
        assertTrue("Expected >= 500 cleaned topics, got ${index.topics.size}", index.topics.size >= 500)
        assertTrue("Expected >= 5500 covered ayahs, got ${index.topicsByAyahId.size}", index.topicsByAyahId.size >= 5500)

        // Check Ayatul Kursi (2:255 -> 2255) has meaningful topics in both EN and ID
        val kursiIds = requireNotNull(index.topicsByAyahId[2255])
        assertTrue(kursiIds.isNotEmpty())
        val kursiEn = kursiIds.map { index.topics[it].labelForLanguage("en") }
        val kursiId = kursiIds.map { index.topics[it].labelForLanguage("id") }
        assertTrue(kursiEn.contains("Allah"))
        assertTrue(kursiId.any { it == "Tauhid" || it == "Asmaul Husna" || it == "Arsy Allah" })
    }

    @Test
    fun backupCodecPreservesBookmarkTagsAndPassesSchemaValidation() {
        val schemaFile = File("src/commonMain/composeResources/files/schemas/backup-v2.schema.json")
        val schema = schemaFile.readText()
        val now = Instant.fromEpochSeconds(1_760_000_000L)

        val original = BackupBookmark(
            id = "11111111-2222-4333-8444-555555555555",
            chapterNumber = 2,
            startVerseNumber = 286,
            endVerseNumber = 286,
            note = "Read before sleep",
            createdAt = now,
            updatedAt = now,
            legacyCreatedAtText = null,
            tags = listOf("🤲 Dua", "Patience", "🌙"),
        )

        val json = BackupCodec.write(
            exportedAt = now,
            bookmarks = listOf(original),
            settings = null,
            collections = null,
            schema = schema,
        )
        val parsed = BackupCodec.read(json, schema)
        val restored = parsed.bookmarks?.single()
        assertEquals(original.tags, restored?.tags)
        assertEquals(original.note, restored?.note)
    }

    @Test
    fun pacerGravityArcAndSquashFollowPhysicalTrajectory() {
        assertEquals(0f, gravityBounceArc(0f), 0.0001f)
        assertEquals(1f, gravityBounceArc(0.5f), 0.0001f)
        assertEquals(0f, gravityBounceArc(1f), 0.0001f)
        // Symmetry around apex
        assertEquals(gravityBounceArc(0.25f), gravityBounceArc(0.75f), 0.0001f)
        assertEquals(0.75f, gravityBounceArc(0.25f), 0.0001f)

        val (sx0, sy0) = impactSquashScale(0f)
        assertTrue("Expected horizontal squash at contact", sx0 > 1f && sy0 < 1f)
        val (sxMid, syMid) = impactSquashScale(0.5f)
        assertEquals(1f, sxMid, 0.0001f)
        assertEquals(1f, syMid, 0.0001f)
    }

    @Test
    fun pacerClusterTopFollowsRealGlyphHeights() {
        val shortKasrah = estimateClusterTopEm("بِسْمِ", 4) // مِ (low baseline letter + below-mark)
        val toothedBa = estimateClusterTopEm("بِسْمِ", 0)   // بِ (tall hooked ba before toothed س)
        val shortSukun = estimateClusterTopEm("بِسْمِ", 2)  // سْ
        val tallFathah = estimateClusterTopEm("لَ", 0)      // لَ
        val allahLam = estimateClusterTopEm("اللّٰهِ", 2)    // second لّٰ

        assertTrue("Short kasrah should sit low (<0.45em), got $shortKasrah", shortKasrah < 0.45f)
        assertTrue("Toothed ba before sin ($toothedBa) should clear tall LPMQ hook (>=0.53em)", toothedBa >= 0.53f)
        assertTrue("Short sukun ($shortSukun) should sit above short kasrah ($shortKasrah)", shortSukun > shortKasrah)
        assertTrue("Tall lam+fathah ($tallFathah) should sit above short sukun ($shortSukun)", tallFathah > shortSukun + 0.35f)
        assertTrue("Allah lam+shaddah+dagger ($allahLam) should be highest", allahLam >= 1.30f)
    }

    @Test
    fun pacerAudioLookAheadCompensatesLatencyAndWrapsWhenLooping() {
        // 160ms Bluetooth latency on a 400ms beat = 0.4 beats lead
        val lead = computePacerAudioBeat(
            visualBeat = 1.0f,
            totalBeats = 4.0f,
            beatMs = 400,
            latencyMs = 160,
            isLooping = false,
        )
        assertEquals(1.4f, requireNotNull(lead), 0.0001f)

        // Looping chunk wraps cleanly around totalBeats so beat 0 fires early before wrap
        val wrapped = computePacerAudioBeat(
            visualBeat = 3.8f,
            totalBeats = 4.0f,
            beatMs = 400,
            latencyMs = 160,
            isLooping = true,
        )
        assertEquals(0.2f, requireNotNull(wrapped), 0.001f)

        // Non-looping surah pacer stops firing past totalBeats
        val pastEnd = computePacerAudioBeat(
            visualBeat = 3.8f,
            totalBeats = 4.0f,
            beatMs = 400,
            latencyMs = 160,
            isLooping = false,
        )
        assertEquals(null, pastEnd)

        // Native 48kHz waveform generates non-empty PCM
        val pcm48k = PacerTickWaveform.generateMonoPcm16(accent = true, sampleRate = 48_000)
        assertEquals((48_000 * 24) / 1000, pcm48k.size)
    }
}
