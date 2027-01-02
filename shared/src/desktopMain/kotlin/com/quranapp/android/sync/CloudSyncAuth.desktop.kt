package com.quranapp.android.sync

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.quranapp.android.api.ApiClient
import com.quranapp.android.platform.Platform
import com.quranapp.android.utils.app.Logger
import io.ktor.client.request.forms.submitForm
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okio.FileSystem
import okio.buffer
import java.awt.Desktop
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermissions
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private const val SCOPE_DRIVE_APPDATA = "https://www.googleapis.com/auth/drive.appdata"
private const val SCOPE_USERINFO_EMAIL = "https://www.googleapis.com/auth/userinfo.email"
private const val GOOGLE_AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth"
private const val GOOGLE_TOKEN_URL = "https://oauth2.googleapis.com/token"
private const val GOOGLE_REVOKE_URL = "https://oauth2.googleapis.com/revoke"
private const val TOKEN_FILE_NAME = "google_drive_oauth.json"
private const val OAUTH_CONFIG_FILE_NAME = "google_desktop_oauth.json"

@Serializable
private data class StoredOAuthToken(
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresAtMs: Long = 0L,
)

@Serializable
private data class DesktopOAuthConfig(
    val clientId: String,
    val clientSecret: String = "",
)

private val authJson = Json { ignoreUnknownKeys = true }

private fun tokenFile() = Platform.files.filesDirectory / TOKEN_FILE_NAME
private fun configFile() = Platform.files.filesDirectory / OAUTH_CONFIG_FILE_NAME

private fun loadOAuthConfig(): DesktopOAuthConfig? {
    val envId = System.getenv("QURAN_GUIDED_GOOGLE_CLIENT_ID")?.trim().orEmpty()
    if (envId.isNotEmpty()) {
        return DesktopOAuthConfig(
            clientId = envId,
            clientSecret = System.getenv("QURAN_GUIDED_GOOGLE_CLIENT_SECRET")?.trim().orEmpty(),
        )
    }
    val file = configFile()
    if (!FileSystem.SYSTEM.exists(file)) return null
    return runCatching {
        val text = FileSystem.SYSTEM.source(file).buffer().use { it.readUtf8() }
        authJson.decodeFromString<DesktopOAuthConfig>(text).takeIf { it.clientId.isNotBlank() }
    }.getOrNull()
}

private fun readStoredToken(): StoredOAuthToken? {
    val file = tokenFile()
    if (!FileSystem.SYSTEM.exists(file)) return null
    return runCatching {
        val text = FileSystem.SYSTEM.source(file).buffer().use { it.readUtf8() }
        authJson.decodeFromString<StoredOAuthToken>(text)
    }.getOrNull()
}

private fun writeStoredToken(token: StoredOAuthToken) {
    val file = tokenFile()
    file.parent?.let { FileSystem.SYSTEM.createDirectories(it) }
    FileSystem.SYSTEM.sink(file).buffer().use { it.writeUtf8(authJson.encodeToString(token)) }
    runCatching {
        Files.setPosixFilePermissions(
            file.toNioPath(),
            PosixFilePermissions.fromString("rw-------"),
        )
    }
}

private fun deleteStoredToken() {
    val file = tokenFile()
    if (FileSystem.SYSTEM.exists(file)) {
        runCatching { FileSystem.SYSTEM.delete(file) }
    }
}

actual suspend fun requestGoogleDriveTokenSilently(): CloudAuthTokenResult = withContext(Dispatchers.IO) {
    val stored = readStoredToken() ?: return@withContext CloudAuthTokenResult.NeedsUserConsent
    val now = System.currentTimeMillis()
    if (stored.accessToken.isNotBlank() && stored.expiresAtMs > now + 60_000L) {
        return@withContext CloudAuthTokenResult.Success(stored.accessToken)
    }
    val refresh = stored.refreshToken ?: return@withContext CloudAuthTokenResult.NeedsUserConsent
    val config = loadOAuthConfig() ?: return@withContext CloudAuthTokenResult.NeedsUserConsent

    runCatching {
        val response = ApiClient.client.submitForm(
            url = GOOGLE_TOKEN_URL,
            formParameters = Parameters.build {
                append("client_id", config.clientId)
                if (config.clientSecret.isNotBlank()) append("client_secret", config.clientSecret)
                append("refresh_token", refresh)
                append("grant_type", "refresh_token")
            },
        )
        if (!response.status.isSuccess()) {
            return@withContext CloudAuthTokenResult.NeedsUserConsent
        }
        val body = authJson.parseToJsonElement(response.bodyAsText()).jsonObject
        val newAccess = body["access_token"]?.jsonPrimitive?.content
            ?: return@withContext CloudAuthTokenResult.NeedsUserConsent
        val expiresInSec = body["expires_in"]?.jsonPrimitive?.content?.toLongOrNull() ?: 3500L
        writeStoredToken(
            StoredOAuthToken(
                accessToken = newAccess,
                refreshToken = refresh,
                expiresAtMs = now + expiresInSec * 1000L,
            ),
        )
        CloudAuthTokenResult.Success(newAccess)
    }.getOrElse {
        CloudAuthTokenResult.Error(it.message ?: "Failed to refresh Google Drive token.")
    }
}

actual suspend fun signOutGoogleDrive() {
    withContext(Dispatchers.IO) {
        val tokenToRevoke = readStoredToken()?.let { it.refreshToken ?: it.accessToken }
        if (!tokenToRevoke.isNullOrBlank()) {
            runCatching {
                ApiClient.client.submitForm(
                    url = GOOGLE_REVOKE_URL,
                    formParameters = Parameters.build {
                        append("token", tokenToRevoke)
                    },
                )
            }
        }
        deleteStoredToken()
    }
}

actual fun currentAppPackageId(): String = "com.pratamalabs.smoothquran.desktop"

@Composable
actual fun rememberGoogleDriveConnectLauncher(
    onResult: (CloudAuthTokenResult) -> Unit,
): () -> Unit {
    val scope = rememberCoroutineScope()
    return remember(onResult) {
        {
            scope.launch {
                val result = performDesktopOAuthFlow()
                onResult(result)
            }
        }
    }
}

private suspend fun performDesktopOAuthFlow(): CloudAuthTokenResult = withContext(Dispatchers.IO) {
    val config = loadOAuthConfig()
    if (config == null) {
        Logger.d(
            "CloudSyncAuthDesktop: missing OAuth config (set QURAN_GUIDED_GOOGLE_CLIENT_ID or ${configFile()})",
        )
        return@withContext CloudAuthTokenResult.Error(
            message = "",
            isDeveloperConfigError = true,
        )
    }

    val codeVerifier = generateCodeVerifier()
    val codeChallenge = generateCodeChallenge(codeVerifier)
    val state = generateCodeVerifier().take(24)

    val server = try {
        ServerSocket(0, 1, InetAddress.getLoopbackAddress()).apply {
            soTimeout = 180_000
        }
    } catch (e: Throwable) {
        return@withContext CloudAuthTokenResult.Error("Gagal membuka loopback OAuth server: ${e.message}")
    }

    try {
        val redirectUri = "http://127.0.0.1:${server.localPort}/callback"
        val authUrl = buildString {
            append(GOOGLE_AUTH_URL)
            append("?client_id=").append(urlEncode(config.clientId))
            append("&redirect_uri=").append(urlEncode(redirectUri))
            append("&response_type=code")
            append("&scope=").append(urlEncode("$SCOPE_DRIVE_APPDATA $SCOPE_USERINFO_EMAIL"))
            append("&access_type=offline")
            append("&prompt=consent")
            append("&state=").append(urlEncode(state))
            append("&code_challenge=").append(urlEncode(codeChallenge))
            append("&code_challenge_method=S256")
        }

        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(URI(authUrl))
        } else {
            return@withContext CloudAuthTokenResult.Error("Browser sistem tidak tersedia untuk login Google.")
        }

        val socket = server.accept()
        val requestLine = socket.use { client ->
            val reader = BufferedReader(InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8))
            val firstLine = reader.readLine().orEmpty()
            val html = "<html><body style='font-family:sans-serif;text-align:center;padding:40px'>" +
                "<h2>Smooth Quran</h2><p>Otentikasi selesai. Anda dapat menutup tab ini.</p></body></html>"
            val httpResp = "HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\n" +
                "Content-Length: ${html.toByteArray().size}\r\nConnection: close\r\n\r\n$html"
            client.getOutputStream().write(httpResp.toByteArray(StandardCharsets.UTF_8))
            client.getOutputStream().flush()
            firstLine
        }

        val pathPart = requestLine.split(" ").getOrNull(1).orEmpty()
        val query = pathPart.substringAfter("?", "")
        val params = query.split("&").mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) null
            else URLDecoder.decode(pair.substring(0, idx), "UTF-8") to
                URLDecoder.decode(pair.substring(idx + 1), "UTF-8")
        }.toMap()

        if (params["error"] != null) {
            return@withContext CloudAuthTokenResult.Cancelled
        }
        if (params["state"] != state) {
            return@withContext CloudAuthTokenResult.Error("OAuth state mismatch.")
        }
        val code = params["code"]
            ?: return@withContext CloudAuthTokenResult.Cancelled

        val response = ApiClient.client.submitForm(
            url = GOOGLE_TOKEN_URL,
            formParameters = Parameters.build {
                append("client_id", config.clientId)
                if (config.clientSecret.isNotBlank()) append("client_secret", config.clientSecret)
                append("code", code)
                append("code_verifier", codeVerifier)
                append("grant_type", "authorization_code")
                append("redirect_uri", redirectUri)
            },
        )
        if (!response.status.isSuccess()) {
            return@withContext CloudAuthTokenResult.Error("Gagal menukar kode OAuth (${response.status.value}).")
        }
        val body = authJson.parseToJsonElement(response.bodyAsText()).jsonObject
        val accessToken = body["access_token"]?.jsonPrimitive?.content
            ?: return@withContext CloudAuthTokenResult.Error("Token akses kosong.")
        val refreshToken = body["refresh_token"]?.jsonPrimitive?.content
        val expiresInSec = body["expires_in"]?.jsonPrimitive?.content?.toLongOrNull() ?: 3500L

        writeStoredToken(
            StoredOAuthToken(
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiresAtMs = System.currentTimeMillis() + expiresInSec * 1000L,
            ),
        )
        CloudAuthTokenResult.Success(accessToken)
    } catch (t: Throwable) {
        CloudAuthTokenResult.Error(t.message ?: "Gagal menghubungkan ke Google Drive.")
    } finally {
        runCatching { server.close() }
    }
}

private fun urlEncode(value: String): String = URLEncoder.encode(value, StandardCharsets.UTF_8)

private fun generateCodeVerifier(): String {
    val bytes = ByteArray(32)
    SecureRandom().nextBytes(bytes)
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
}

private fun generateCodeChallenge(verifier: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
        .digest(verifier.toByteArray(StandardCharsets.US_ASCII))
    return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
}
