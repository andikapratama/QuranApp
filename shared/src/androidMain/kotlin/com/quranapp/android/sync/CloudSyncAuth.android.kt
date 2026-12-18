package com.quranapp.android.sync

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import com.quranapp.android.AndroidAppContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val SCOPE_DRIVE_APPDATA = "https://www.googleapis.com/auth/drive.appdata"
private const val SCOPE_USERINFO_EMAIL = "https://www.googleapis.com/auth/userinfo.email"

private fun buildDriveAuthorizationRequest(): AuthorizationRequest =
    AuthorizationRequest.builder()
        .setRequestedScopes(
            listOf(
                Scope(SCOPE_DRIVE_APPDATA),
                Scope(SCOPE_USERINFO_EMAIL),
            )
        )
        .build()

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { error ->
        if (cont.isActive) cont.resumeWithException(error)
    }
    addOnCanceledListener {
        cont.cancel()
    }
}

private fun Throwable.toCloudAuthError(): CloudAuthTokenResult.Error {
    if (this is ApiException) {
        val code = statusCode
        val isDevConfig = code == CommonStatusCodes.DEVELOPER_ERROR || code == 10 || code == 16
        val detail = when (code) {
            CommonStatusCodes.DEVELOPER_ERROR ->
                "Google OAuth belum dikonfigurasi untuk aplikasi ini (DEVELOPER_ERROR / kode 10). Pastikan Android OAuth Client ID di Google Cloud Console cocok dengan package & SHA-1."
            CommonStatusCodes.NETWORK_ERROR ->
                "Tidak dapat terhubung ke Google. Periksa koneksi internet Anda."
            CommonStatusCodes.SIGN_IN_REQUIRED ->
                "Silakan hubungkan ulang akun Google Anda."
            else ->
                "Gagal autentikasi Google (kode $code): ${message ?: "kesalahan tidak diketahui"}"
        }
        return CloudAuthTokenResult.Error(detail, isDeveloperConfigError = isDevConfig)
    }
    return CloudAuthTokenResult.Error(
        message = message ?: "Gagal menghubungkan ke Google Drive.",
        isDeveloperConfigError = false,
    )
}

actual suspend fun requestGoogleDriveTokenSilently(): CloudAuthTokenResult {
    return try {
        val context = AndroidAppContext.get()
        val client = Identity.getAuthorizationClient(context)
        val result: AuthorizationResult = client.authorize(buildDriveAuthorizationRequest()).awaitResult()
        if (result.hasResolution()) {
            CloudAuthTokenResult.NeedsUserConsent
        } else {
            val token = result.accessToken
            if (!token.isNullOrBlank()) {
                CloudAuthTokenResult.Success(token)
            } else {
                CloudAuthTokenResult.NeedsUserConsent
            }
        }
    } catch (t: Throwable) {
        t.toCloudAuthError()
    }
}

actual suspend fun signOutGoogleDrive() {
    runCatching {
        val context = AndroidAppContext.get()
        Identity.getSignInClient(context).signOut().awaitResult()
    }
}

actual fun currentAppPackageId(): String = AndroidAppContext.get().packageName

@Composable
actual fun rememberGoogleDriveConnectLauncher(
    onResult: (CloudAuthTokenResult) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authClient = remember(context) { Identity.getAuthorizationClient(context) }

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { activityResult ->
        if (activityResult.resultCode != Activity.RESULT_OK || activityResult.data == null) {
            onResult(CloudAuthTokenResult.Cancelled)
            return@rememberLauncherForActivityResult
        }
        try {
            val result = authClient.getAuthorizationResultFromIntent(activityResult.data)
            val token = result.accessToken
            if (!token.isNullOrBlank()) {
                onResult(CloudAuthTokenResult.Success(token))
            } else {
                onResult(CloudAuthTokenResult.Error("Token akses Google Drive tidak diterima."))
            }
        } catch (t: Throwable) {
            onResult(t.toCloudAuthError())
        }
    }

    return remember(authClient, consentLauncher, onResult) {
        {
            scope.launch {
                try {
                    val result = authClient.authorize(buildDriveAuthorizationRequest()).awaitResult()
                    val pendingIntent = result.pendingIntent
                    if (result.hasResolution() && pendingIntent != null) {
                        consentLauncher.launch(
                            IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                        )
                    } else {
                        val token = result.accessToken
                        if (!token.isNullOrBlank()) {
                            onResult(CloudAuthTokenResult.Success(token))
                        } else {
                            onResult(CloudAuthTokenResult.Error("Token akses Google Drive kosong."))
                        }
                    }
                } catch (t: Throwable) {
                    onResult(t.toCloudAuthError())
                }
            }
        }
    }
}
