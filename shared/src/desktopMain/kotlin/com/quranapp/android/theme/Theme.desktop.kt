package com.quranapp.android.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.PlatformTextStyle

internal actual fun platformDynamicColorScheme(isDark: Boolean): ColorScheme? = null

@Composable
internal actual fun dynamicColorScheme(isDarkTheme: Boolean): ColorScheme? = null

@Composable
internal actual fun SyncSystemBars(isDarkTheme: Boolean) {
    // Desktop window title bar appearance is managed by the host window.
}

@Composable
internal actual fun OverrideSystemBars(isDark: Boolean) {
    // No-op on desktop.
}

internal actual fun platformTextStyle(includeFontPadding: Boolean): PlatformTextStyle? = null
