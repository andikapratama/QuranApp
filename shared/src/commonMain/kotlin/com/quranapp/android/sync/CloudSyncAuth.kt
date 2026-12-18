package com.quranapp.android.sync

import androidx.compose.runtime.Composable

sealed class CloudAuthTokenResult {
    data class Success(val accessToken: String) : CloudAuthTokenResult()
    data object NeedsUserConsent : CloudAuthTokenResult()
    data object Cancelled : CloudAuthTokenResult()
    data class Error(
        val message: String,
        val isDeveloperConfigError: Boolean = false,
    ) : CloudAuthTokenResult()
}

/**
 * Attempts to obtain a Google Drive `appDataFolder` OAuth access token silently
 * (without launching any UI). Returns [CloudAuthTokenResult.NeedsUserConsent]
 * if the user has not yet authorized or needs to re-consent.
 */
expect suspend fun requestGoogleDriveTokenSilently(): CloudAuthTokenResult

/**
 * Revokes / clears cached Google authorization on this device.
 */
expect suspend fun signOutGoogleDrive()

/**
 * Returns the app's package/application ID for diagnostic setup help if OAuth is not yet configured.
 */
expect fun currentAppPackageId(): String

/**
 * Composable launcher that initiates interactive Google Drive OAuth consent / sign-in
 * and delivers the resulting [CloudAuthTokenResult].
 */
@Composable
expect fun rememberGoogleDriveConnectLauncher(
    onResult: (CloudAuthTokenResult) -> Unit,
): () -> Unit
