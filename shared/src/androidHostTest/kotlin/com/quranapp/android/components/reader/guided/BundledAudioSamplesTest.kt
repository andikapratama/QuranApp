package com.quranapp.android.components.reader.guided

import com.quranapp.android.screens.onboarding.OnboardingCueSamples
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BundledAudioSamplesTest {

    private fun composeResourcesFilesDir(): File {
        val candidates = listOf(
            File("src/commonMain/composeResources/files"),
            File("shared/src/commonMain/composeResources/files"),
        )
        return candidates.first { it.isDirectory }
    }

    private fun loadMsiAyahMap(filesDir: File): Map<Pair<Int, Int>, String> {
        val tsv = File(filesDir, "msi/quran_msi.tsv")
        assertTrue("Missing MSI corpus at ${tsv.absolutePath}", tsv.isFile)
        val map = HashMap<Pair<Int, Int>, String>(6236)
        tsv.useLines { lines ->
            for (line in lines) {
                val parts = line.split('\t')
                if (parts.size >= 3) {
                    val s = parts[0].toIntOrNull() ?: continue
                    val a = parts[1].toIntOrNull() ?: continue
                    map[s to a] = parts[2]
                }
            }
        }
        return map
    }

    private fun assertAllSamplesBundled(samples: List<LegendAudioSample>) {
        val filesDir = composeResourcesFilesDir()
        val audioDir = File(filesDir, "audio_samples")
        val msiAyahs = loadMsiAyahMap(filesDir)

        val missing = mutableListOf<String>()
        for (sample in samples) {
            val range = sample.startTokenMatch?.let { startMatch ->
                val msiText = msiAyahs[sample.surahNo to sample.ayahNo]
                assertNotNull("Missing MSI text for ${sample.surahNo}:${sample.ayahNo}", msiText)
                val resolved = resolveWordIndicesForSample(
                    surahNo = sample.surahNo,
                    ayahNo = sample.ayahNo,
                    msiAyahText = msiText!!,
                    startTokenMatch = startMatch,
                    endTokenMatch = sample.endTokenMatch,
                )
                assertNotNull(
                    "Could not resolve word indices for ${sample.id} (${sample.surahNo}:${sample.ayahNo} '$startMatch')",
                    resolved,
                )
                resolved
            }
            val key = GuidedChunkAudioPlayer.bundledSampleKey(
                surahNo = sample.surahNo,
                ayahNo = sample.ayahNo,
                startWordIdx = range?.first,
                endWordIdx = range?.second,
            )
            val mp3 = File(audioDir, "$key.mp3")
            if (!mp3.isFile || mp3.length() <= 0L) {
                missing.add("${sample.id} -> $key.mp3")
            }
        }
        assertTrue("Missing bundled audio samples: $missing", missing.isEmpty())
    }

    @Test
    fun allOnboardingAudioSamplesAreBundledOffline() {
        assertAllSamplesBundled(OnboardingCueSamples.all)
    }

    @Test
    fun allLegendAudioSamplesAreBundledOffline() {
        val legendSamples = listOf(
            LegendAudioSamples.GHUNNAH,
            LegendAudioSamples.QALQALAH,
            LegendAudioSamples.MADD6,
            LegendAudioSamples.RARE_GHARIB,
            LegendAudioSamples.STOP_PAUSE,
            LegendAudioSamples.STOP_FLOW,
            LegendAudioSamples.STOP_OPTIONAL,
            LegendAudioSamples.STOP_JIM,
            LegendAudioSamples.STOP_SHILA,
            LegendAudioSamples.STOP_SAKTAH,
            LegendAudioSamples.STOP_MUANAQAH,
            LegendAudioSamples.STOP_SAJDAH,
            LegendAudioSamples.FADED_LETTER,
            LegendAudioSamples.FADED_STOP,
            LegendAudioSamples.FADED_TANWIN,
            LegendAudioSamples.HELPER_VOWEL,
            LegendAudioSamples.NUN_WIQAYAH,
        )
        assertAllSamplesBundled(legendSamples)
    }
}
