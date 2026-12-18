package com.quranapp.android.platform.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private object DesktopNotificationPermissionState : NotificationPermissionState {
    override val isGranted: Boolean = true
    override val shouldOpenSettings: Boolean = false
    override fun requestPermission() = Unit
}

@Composable
actual fun rememberNotificationPermissionState(): NotificationPermissionState =
    remember { DesktopNotificationPermissionState }
