package com.quranapp.android.utils.app

import com.quranapp.android.api.ApiConfig
import com.quranapp.android.api.models.AppUrls

class UrlsManager {
    companion object {
        const val URL_KEY_FEEDBACK = "feedback"
        const val URL_KEY_PRIVACY_POLICY = "privacy-policy"
        const val URL_KEY_ABOUT = "about"
        const val URL_KEY_HELP = "help"
        const val URL_KEY_DISCORD = "discord"
        const val URL_KEY_DONATION = "donation"

        fun defaultAppUrls(): AppUrls = AppUrls(
            privacyPolicy = ApiConfig.PRIVACY_POLICY_URL,
            about = ApiConfig.ABOUT_URL,
            help = ApiConfig.HELP_SUPPORT_URL,
            feedback = ApiConfig.FEEDBACK_URL,
            discord = "",
            donation = null,
        )

        fun resolveUrl(urlKey: String): String? = defaultAppUrls().let {
            when (urlKey) {
                URL_KEY_FEEDBACK -> it.feedback
                URL_KEY_PRIVACY_POLICY -> it.privacyPolicy
                URL_KEY_ABOUT -> it.about
                URL_KEY_HELP -> it.help
                URL_KEY_DISCORD -> it.discord.takeIf { url -> url.isNotBlank() }
                URL_KEY_DONATION -> it.donation?.takeIf { url -> url.isNotBlank() }
                else -> null
            }
        }
    }

    suspend fun refresh(): AppUrls = defaultAppUrls()

    suspend fun load(): AppUrls = defaultAppUrls()

    fun getUrlsJson(
        readyCallback: (AppUrls) -> Unit,
        failedCallback: ((Exception) -> Unit)? = null,
    ) {
        readyCallback(defaultAppUrls())
    }

    fun cancel() = Unit
}
