package com.quranapp.android.api

import com.quranapp.android.utils.app.UrlsManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLinksTest {

    @Test
    fun allUserFacingAppUrlsPointToOurRepoOrGitHubPages() {
        val urls = listOf(
            ApiConfig.GITHUB_REPOSITORY_URL,
            ApiConfig.GITHUB_PAGES_BASE_URL,
            ApiConfig.GITHUB_RELEASES_URL,
            ApiConfig.GITHUB_ISSUES_URL,
            ApiConfig.GITHUB_LICENSE_URL,
            ApiConfig.GITHUB_ISSUES_BUG_REPORT_URL,
            ApiConfig.GITHUB_ISSUES_VERSE_REPORT_URL,
            ApiConfig.ABOUT_URL,
            ApiConfig.HELP_SUPPORT_URL,
            ApiConfig.PRIVACY_POLICY_URL,
            ApiConfig.FEEDBACK_URL,
            DocPage.CUSTOM_TRANSLATION.url(),
            DocPage.CUSTOM_TAFSIR.url(),
        )

        for (url in urls) {
            assertTrue(
                "Expected URL to point to andikapratama repo/pages: $url",
                url.startsWith("https://github.com/andikapratama/QuranApp") ||
                    url.startsWith("https://andikapratama.github.io/QuranApp"),
            )
            assertFalse("URL must not point to upstream AlfaazPlus: $url", url.contains("alfaazplus", ignoreCase = true))
        }
    }

    @Test
    fun urlsManagerResolvesCanonicalLinksWithoutUpstreamFallback() {
        assertTrue(UrlsManager.resolveUrl(UrlsManager.URL_KEY_ABOUT)!!.startsWith("https://andikapratama.github.io/QuranApp/#about"))
        assertTrue(UrlsManager.resolveUrl(UrlsManager.URL_KEY_HELP)!!.startsWith("https://andikapratama.github.io/QuranApp/#support"))
        assertTrue(UrlsManager.resolveUrl(UrlsManager.URL_KEY_PRIVACY_POLICY)!!.startsWith("https://andikapratama.github.io/QuranApp/#privacy"))
        assertTrue(UrlsManager.resolveUrl(UrlsManager.URL_KEY_FEEDBACK)!!.startsWith("https://github.com/andikapratama/QuranApp/issues/new"))
        assertNull(UrlsManager.resolveUrl(UrlsManager.URL_KEY_DISCORD))
        assertNull(UrlsManager.resolveUrl(UrlsManager.URL_KEY_DONATION))
    }

    @Test
    fun upstreamAttributionPointsToAlfaazPlusRepo() {
        assertTrue(ApiConfig.UPSTREAM_REPOSITORY_URL == "https://github.com/AlfaazPlus/QuranApp")
    }
}
