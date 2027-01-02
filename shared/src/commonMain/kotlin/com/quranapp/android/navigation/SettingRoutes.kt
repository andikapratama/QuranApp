package com.quranapp.android.navigation

import com.quranapp.android.utils.miscellenous.Keys

object SettingRoutes {
    const val MAIN = "settings.main"
    const val GUIDED_ASSIST = "settings.guided_assist"
    const val SCRIPTS = "settings.scripts"
    const val LANGUAGE = "settings.language"
    const val APPEARANCE = "settings.appearance"
    const val TRANSLATIONS = "settings.translations"
    const val TRANSLATIONS_DOWNLOAD = "settings.translations.download"
    const val TAFSIR = "settings.tafsir"
    const val WWB = "settings.wbw"
    const val RECITATION_DOWNLOAD = "settings.recitation_download"
    const val CLOUD_SYNC = "settings.cloud_sync"
    const val ONBOARDING = "settings.onboarding"

    fun screen(destination: String?, extras: Map<String, Any?> = emptyMap()): AppRoute.Screen =
        AppRoute.Screen(
            AppRoutes.SETTINGS,
            buildMap {
                if (destination != null) {
                    put(Keys.NAV_DESTINATION, destination)
                }

                putAll(extras)
            }
        )
}
