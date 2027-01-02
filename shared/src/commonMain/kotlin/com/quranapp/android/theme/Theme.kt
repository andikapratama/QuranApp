package com.quranapp.android.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.unit.LayoutDirection
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.locale.appLocaleFlow
import com.quranapp.android.locale.isRtlLanguage
import com.quranapp.android.platform.AppThemeMode
import com.quranapp.android.preferences.DataStoreManager

private val LocalQuranIsDarkTheme = compositionLocalOf<Boolean?> { null }

@Composable
fun QuranAppTheme(
    content: @Composable () -> Unit,
) {
    val isDarkTheme = ThemeUtils.observeDarkThemeRoot()
    val themeColor = ThemeUtils.observeThemeColor()
    val dynamic = ThemeUtils.observeIsDynamicColor()
    val colorScheme = if (dynamic) {
        dynamicColorScheme(isDarkTheme) ?: ThemeUtils.palette(isDarkTheme, themeColor)
    } else {
        ThemeUtils.palette(isDarkTheme, themeColor)
    }
    val appLocale by appLocaleFlow.collectAsState()
    val layoutDirection = if (isRtlLanguage(appLocale.language)) LayoutDirection.Rtl else LayoutDirection.Ltr

    SyncSystemBars(isDarkTheme)

    CompositionLocalProvider(
        LocalAppLocale provides appLocale,
        LocalLayoutDirection provides layoutDirection,
        LocalQuranIsDarkTheme provides isDarkTheme,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography,
            content = content,
        )
    }
}

@Composable
fun ThemeUtils.observeThemeMode(): AppThemeMode =
    AppThemeMode.fromStorage(DataStoreManager.observe(ThemeUtils.KEY_THEME_MODE))

@Composable
fun ThemeUtils.observeThemeColor(): String =
    normalizeThemeColor(DataStoreManager.observe(ThemeUtils.KEY_THEME_COLOR))

@Composable
fun ThemeUtils.observeIsDynamicColor(): Boolean =
    DataStoreManager.observe(ThemeUtils.KEY_THEME_DYNAMIC_COLOR)

@Composable
private fun ThemeUtils.observeDarkThemeRoot(): Boolean {
    return when (observeThemeMode()) {
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
        AppThemeMode.System -> isSystemInDarkTheme()
    }
}

@Composable
fun ThemeUtils.observeDarkTheme(): Boolean {
    return LocalQuranIsDarkTheme.current ?: observeDarkThemeRoot()
}

@Composable
fun ThemeUtils.observeColorScheme(
    isDarkTheme: Boolean = observeDarkTheme(),
): ColorScheme {
    return resolveColorScheme(
        isDark = isDarkTheme,
        themeColor = observeThemeColor(),
        isDynamicColor = observeIsDynamicColor(),
    )
}

@Composable
internal expect fun dynamicColorScheme(isDarkTheme: Boolean): ColorScheme?

@Composable
internal expect fun SyncSystemBars(isDarkTheme: Boolean)

@Composable
internal expect fun OverrideSystemBars(isDark: Boolean)

internal expect fun platformTextStyle(includeFontPadding: Boolean): PlatformTextStyle?

internal expect fun platformDynamicColorScheme(isDark: Boolean): ColorScheme?
