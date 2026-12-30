package com.quranapp.android.resources

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class StringResourcesSanityTest {
    @Test
    fun noStrayBackslashEscapesInComposeStringResources() {
        val composeResDir = listOf(
            File("src/commonMain/composeResources"),
            File("shared/src/commonMain/composeResources"),
        ).firstOrNull { it.isDirectory }
            ?: error("Could not locate composeResources directory")

        val xmlFiles = composeResDir.listFiles { f -> f.isDirectory && f.name.startsWith("values") }
            .orEmpty()
            .map { File(it, "strings.xml") }
            .filter { it.isFile }

        assertTrue("Expected localized strings.xml files", xmlFiles.isNotEmpty())

        // Compose Multiplatform Resources does NOT unescape Android-style \', \", \?, \\, or %%
        val invalidEscape = Regex("""\\[^ntu]|%%""")
        val violations = mutableListOf<String>()
        for (file in xmlFiles) {
            file.readLines().forEachIndexed { idx, line ->
                if (invalidEscape.containsMatchIn(line)) {
                    violations.add("${file.parentFile.name}/${file.name}:${idx + 1}: ${line.trim()}")
                }
            }
        }

        assertTrue(
            "Found stray Android escapes (\\ or %%) that render literally in Compose Multiplatform:\n${violations.joinToString("\n")}",
            violations.isEmpty(),
        )
    }
}
