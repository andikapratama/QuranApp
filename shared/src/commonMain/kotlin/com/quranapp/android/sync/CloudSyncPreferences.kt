package com.quranapp.android.sync

import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.quranapp.android.preferences.DataStoreManager
import com.quranapp.android.preferences.PrefKey

object CloudSyncPreferences {
    val KEY_CONNECTED = PrefKey(booleanPreferencesKey("cloud_sync.connected"), false)
    val KEY_AUTO_SYNC = PrefKey(booleanPreferencesKey("cloud_sync.auto_sync"), true)
    val KEY_ACCOUNT_EMAIL = PrefKey(stringPreferencesKey("cloud_sync.account_email"), "")
    val KEY_REMOTE_FILE_ID = PrefKey(stringPreferencesKey("cloud_sync.remote_file_id"), "")
    val KEY_LAST_SYNCED_AT = PrefKey(longPreferencesKey("cloud_sync.last_synced_at"), 0L)
    val KEY_LAST_ERROR = PrefKey(stringPreferencesKey("cloud_sync.last_error"), "")
    val KEY_SETTINGS_UPDATED_AT = PrefKey(longPreferencesKey("cloud_sync.settings_updated_at"), 0L)

    @Composable
    fun observeConnected(): Boolean = DataStoreManager.observe(KEY_CONNECTED)

    @Composable
    fun observeAutoSync(): Boolean = DataStoreManager.observe(KEY_AUTO_SYNC)

    @Composable
    fun observeAccountEmail(): String = DataStoreManager.observe(KEY_ACCOUNT_EMAIL)

    @Composable
    fun observeLastSyncedAt(): Long = DataStoreManager.observe(KEY_LAST_SYNCED_AT)

    @Composable
    fun observeLastError(): String = DataStoreManager.observe(KEY_LAST_ERROR)

    suspend fun isConnected(): Boolean = DataStoreManager.readFirst(KEY_CONNECTED)

    suspend fun isAutoSyncEnabled(): Boolean = DataStoreManager.readFirst(KEY_AUTO_SYNC)

    suspend fun getAccountEmail(): String = DataStoreManager.readFirst(KEY_ACCOUNT_EMAIL)

    suspend fun getRemoteFileId(): String = DataStoreManager.readFirst(KEY_REMOTE_FILE_ID)

    suspend fun getSettingsUpdatedAt(): Long = DataStoreManager.readFirst(KEY_SETTINGS_UPDATED_AT)

    suspend fun setConnected(email: String = "") {
        DataStoreManager.edit {
            this[KEY_CONNECTED.key] = true
            if (email.isNotBlank()) {
                this[KEY_ACCOUNT_EMAIL.key] = email
            }
            this[KEY_LAST_ERROR.key] = ""
        }
    }

    suspend fun setAutoSync(enabled: Boolean) {
        DataStoreManager.write(KEY_AUTO_SYNC, enabled)
    }

    suspend fun recordSyncSuccess(
        syncedAtMillis: Long,
        remoteFileId: String,
        accountEmail: String? = null,
    ) {
        DataStoreManager.edit {
            this[KEY_CONNECTED.key] = true
            this[KEY_LAST_SYNCED_AT.key] = syncedAtMillis
            if (remoteFileId.isNotBlank()) {
                this[KEY_REMOTE_FILE_ID.key] = remoteFileId
            }
            if (!accountEmail.isNullOrBlank()) {
                this[KEY_ACCOUNT_EMAIL.key] = accountEmail
            }
            this[KEY_LAST_ERROR.key] = ""
        }
    }

    suspend fun recordSyncError(message: String) {
        DataStoreManager.write(KEY_LAST_ERROR, message)
    }

    suspend fun clearLastError() {
        DataStoreManager.write(KEY_LAST_ERROR, "")
    }

    suspend fun touchSettingsUpdatedAt(millis: Long) {
        DataStoreManager.write(KEY_SETTINGS_UPDATED_AT, millis)
    }

    suspend fun clearConnection() {
        DataStoreManager.edit {
            this[KEY_CONNECTED.key] = false
            this[KEY_ACCOUNT_EMAIL.key] = ""
            this[KEY_REMOTE_FILE_ID.key] = ""
            this[KEY_LAST_SYNCED_AT.key] = 0L
            this[KEY_LAST_ERROR.key] = ""
        }
    }
}
