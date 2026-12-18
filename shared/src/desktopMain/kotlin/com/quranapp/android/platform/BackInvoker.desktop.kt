package com.quranapp.android.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Provides the active back-navigation callback for the Desktop single-window router.
 */
val LocalDesktopBackInvoker = staticCompositionLocalOf<() -> Unit> { {} }

@Composable
actual fun rememberBackInvoker(): () -> Unit = LocalDesktopBackInvoker.current
