package com.quranapp.android.platform

enum class AppThemeMode(val storageKey: String) {
    System("app.theme.default"),
    Light("app.theme.light"),
    Dark("app.theme.dark");

    companion object {
        fun fromStorage(key: String?): AppThemeMode {
            if (key.isNullOrEmpty()) return System
            return entries.firstOrNull { it.storageKey == key } ?: System
        }
    }
}

interface SystemEnvironment {
    val density: Float
    val screenWidthPx: Int
    val screenHeightPx: Int
    val systemLanguageTag: String
    val isDarkTheme: Boolean
    val isDynamicColorSupported: Boolean
    val isLowRamDevice: Boolean
    val isDesktop: Boolean get() = false
    /** True when the device is configured for Indonesia (language id/in, region ID, +62 SIM/network, or Indonesian timezone). */
    val isIndonesianRegion: Boolean get() = false

    fun applyThemeMode(mode: AppThemeMode)

    /** Null follows the system locale. */
    fun applyLanguage(languageTag: String?)
}

val SystemEnvironment.screenWidthDp: Float
    get() = screenWidthPx / density

val SystemEnvironment.screenHeightDp: Float
    get() = screenHeightPx / density

fun Float.dpToPx(): Float = this * Platform.environment.density

fun Float.pxToDp(): Float = this / Platform.environment.density

private val INDONESIAN_TIME_ZONE_IDS = setOf(
    "Asia/Jakarta",
    "Asia/Makassar",
    "Asia/Jayapura",
    "Asia/Pontianak",
    "Asia/Ujung_Pandang",
)

internal fun isIndonesianDeviceLocaleOrRegion(
    languageTag: String? = null,
    countryIso: String? = null,
    simCountryIso: String? = null,
    networkCountryIso: String? = null,
    timeZoneId: String? = null,
): Boolean {
    if (simCountryIso.equals("id", ignoreCase = true)) return true
    if (networkCountryIso.equals("id", ignoreCase = true)) return true
    if (countryIso.equals("id", ignoreCase = true)) return true

    val normalizedTag = languageTag?.trim().orEmpty()
    if (normalizedTag.isNotEmpty()) {
        val parts = normalizedTag.replace('_', '-').split('-')
        val lang = parts.firstOrNull()?.lowercase()
        if (lang == "id" || lang == "in") return true
        // Check region subtag (2-letter ISO 3166-1 alpha-2, e.g. en-ID or en-Latn-ID)
        if (parts.drop(1).any { it.length == 2 && it.equals("ID", ignoreCase = true) }) {
            return true
        }
    }

    if (timeZoneId != null && timeZoneId in INDONESIAN_TIME_ZONE_IDS) return true
    return false
}
