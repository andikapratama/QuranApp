package com.quranapp.android.sync

import com.quranapp.android.api.ApiClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class DriveApiException(
    val statusCode: Int,
    message: String,
) : Exception(message)

@Serializable
private data class DriveFileListResponse(
    val files: List<DriveFileMeta> = emptyList(),
)

@Serializable
data class DriveFileMeta(
    val id: String,
    val name: String = "",
    val modifiedTime: String? = null,
)

@Serializable
private data class GoogleUserInfoResponse(
    val email: String? = null,
)

/**
 * Lightweight Ktor client for Google Drive REST v3 `appDataFolder`.
 * Uses zero servers and stores a single private JSON file inside the user's hidden Drive app folder.
 */
object GoogleDriveAppDataClient {
    const val SYNC_FILE_NAME = "quran_guided_sync_v1.json"

    private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
    private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
    private const val USERINFO_URL = "https://www.googleapis.com/oauth2/v2/userinfo"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun findSyncFile(accessToken: String): DriveFileMeta? {
        val response = ApiClient.client.get(DRIVE_FILES_URL) {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
            parameter("spaces", "appDataFolder")
            parameter("q", "name = '$SYNC_FILE_NAME' and trashed = false")
            parameter("fields", "files(id,name,modifiedTime)")
            parameter("orderBy", "modifiedTime desc")
            parameter("pageSize", 1)
        }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw DriveApiException(response.status.value, "Drive list failed (${response.status.value}): $body")
        }
        return json.decodeFromString<DriveFileListResponse>(body).files.firstOrNull()
    }

    suspend fun downloadFileText(accessToken: String, fileId: String): String? {
        val response = ApiClient.client.get("$DRIVE_FILES_URL/$fileId") {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
            parameter("alt", "media")
        }
        if (response.status.value == 404) return null
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw DriveApiException(response.status.value, "Drive download failed (${response.status.value}): $body")
        }
        return body
    }

    suspend fun createSyncFile(accessToken: String, jsonContent: String): String {
        val boundary = "quran_guided_sync_boundary_7f3a"
        val metadata = """{"name":"$SYNC_FILE_NAME","parents":["appDataFolder"],"mimeType":"application/json"}"""
        val multipartBody = buildString {
            append("--$boundary\r\n")
            append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            append(metadata)
            append("\r\n--$boundary\r\n")
            append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            append(jsonContent)
            append("\r\n--$boundary--")
        }

        val response = ApiClient.client.post(DRIVE_UPLOAD_URL) {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
            parameter("uploadType", "multipart")
            parameter("fields", "id")
            setBody(
                TextContent(
                    text = multipartBody,
                    contentType = ContentType.parse("multipart/related; boundary=$boundary"),
                )
            )
        }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw DriveApiException(response.status.value, "Drive create failed (${response.status.value}): $body")
        }
        return json.decodeFromString<DriveFileMeta>(body).id
    }

    suspend fun updateSyncFile(accessToken: String, fileId: String, jsonContent: String) {
        val response = ApiClient.client.patch("$DRIVE_UPLOAD_URL/$fileId") {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
            parameter("uploadType", "media")
            setBody(TextContent(text = jsonContent, contentType = ContentType.Application.Json))
        }
        if (!response.status.isSuccess()) {
            val body = response.bodyAsText()
            throw DriveApiException(response.status.value, "Drive update failed (${response.status.value}): $body")
        }
    }

    suspend fun fetchAccountEmail(accessToken: String): String? {
        return runCatching {
            val response = ApiClient.client.get(USERINFO_URL) {
                header(HttpHeaders.Authorization, "Bearer $accessToken")
            }
            if (!response.status.isSuccess()) return null
            json.decodeFromString<GoogleUserInfoResponse>(response.bodyAsText()).email
        }.getOrNull()
    }
}
