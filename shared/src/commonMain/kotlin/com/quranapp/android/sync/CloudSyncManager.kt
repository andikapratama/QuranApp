package com.quranapp.android.sync

import androidx.datastore.preferences.core.stringPreferencesKey
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.DataStoreManager
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.tajweed.TajweedPreferences
import com.quranapp.android.utils.app.Logger
import com.quranapp.android.utils.miscellenous.DateUtils
import com.quranapp.android.utils.miscellenous.Keys
import com.quranapp.android.utils.reader.QuranScriptVariant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

sealed class CloudSyncUiState {
    data object Idle : CloudSyncUiState()
    data object Syncing : CloudSyncUiState()
    data class Success(val syncedAtMillis: Long) : CloudSyncUiState()
    data class Error(
        val message: String,
        val isDeveloperConfigError: Boolean = false,
        val needsReconnect: Boolean = false,
    ) : CloudSyncUiState()
}

object CloudSyncManager {
    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()
    private var debouncedSyncJob: Job? = null

    private val favChaptersKey = stringPreferencesKey(Keys.FAVOURITE_CHAPTERS)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _uiState = MutableStateFlow<CloudSyncUiState>(CloudSyncUiState.Idle)
    val uiState: StateFlow<CloudSyncUiState> = _uiState.asStateFlow()

    /**
     * Triggers a debounced background sync if connected and Auto-Sync is enabled.
     * Safe to call after reading sessions or on app resume.
     */
    fun scheduleAutoSync(debounceMs: Long = 2_500L) {
        debouncedSyncJob?.cancel()
        debouncedSyncJob = syncScope.launch {
            delay(debounceMs)
            if (!CloudSyncPreferences.isConnected()) return@launch
            if (!CloudSyncPreferences.isAutoSyncEnabled()) return@launch
            if (!Platform.networkMonitor.isConnected) return@launch
            syncNow(explicitAccessToken = null, silent = true)
        }
    }

    /**
     * Performs a full 2-way merge sync against Google Drive's hidden `appDataFolder`.
     */
    suspend fun syncNow(
        explicitAccessToken: String? = null,
        silent: Boolean = false,
    ): CloudSyncUiState = syncMutex.withLock {
        if (!Platform.networkMonitor.isConnected) {
            val err = CloudSyncUiState.Error("Tidak ada koneksi internet.")
            if (!silent) {
                _uiState.value = err
                CloudSyncPreferences.recordSyncError(err.message)
            }
            return@withLock err
        }

        _uiState.value = CloudSyncUiState.Syncing

        val accessToken = if (!explicitAccessToken.isNullOrBlank()) {
            explicitAccessToken
        } else {
            when (val auth = requestGoogleDriveTokenSilently()) {
                is CloudAuthTokenResult.Success -> auth.accessToken
                is CloudAuthTokenResult.NeedsUserConsent -> {
                    val err = CloudSyncUiState.Error(
                        message = "Sesi Google Drive perlu izin ulang. Ketuk Hubungkan Ulang.",
                        needsReconnect = true,
                    )
                    _uiState.value = err
                    CloudSyncPreferences.recordSyncError(err.message)
                    return@withLock err
                }
                is CloudAuthTokenResult.Cancelled -> {
                    _uiState.value = CloudSyncUiState.Idle
                    return@withLock CloudSyncUiState.Idle
                }
                is CloudAuthTokenResult.Error -> {
                    val err = CloudSyncUiState.Error(
                        message = auth.message,
                        isDeveloperConfigError = auth.isDeveloperConfigError,
                    )
                    _uiState.value = err
                    CloudSyncPreferences.recordSyncError(err.message)
                    return@withLock err
                }
            }
        }

        return@withLock try {
            val now = DateUtils.now().toEpochMilliseconds()
            val localPayload = captureLocalPayload(now)

            var accountEmail = CloudSyncPreferences.getAccountEmail()
            if (accountEmail.isBlank()) {
                accountEmail = GoogleDriveAppDataClient.fetchAccountEmail(accessToken).orEmpty()
            }

            var remoteFileId = CloudSyncPreferences.getRemoteFileId()
            var remoteText: String? = null

            if (remoteFileId.isNotBlank()) {
                remoteText = runCatching {
                    GoogleDriveAppDataClient.downloadFileText(accessToken, remoteFileId)
                }.getOrNull()
                if (remoteText == null) {
                    remoteFileId = ""
                }
            }

            if (remoteFileId.isBlank()) {
                val found = GoogleDriveAppDataClient.findSyncFile(accessToken)
                if (found != null) {
                    remoteFileId = found.id
                    remoteText = GoogleDriveAppDataClient.downloadFileText(accessToken, found.id)
                }
            }

            val remotePayload = remoteText?.let { raw ->
                runCatching { json.decodeFromString<CloudSyncPayload>(raw) }.getOrNull()
            }

            val finalPayload = if (remotePayload != null) {
                val merged = CloudSyncMerger.merge(localPayload, remotePayload, now)
                applyMergedPayloadLocally(merged, localPayload)
                merged
            } else {
                localPayload
            }

            val encoded = json.encodeToString(CloudSyncPayload.serializer(), finalPayload)

            if (remoteFileId.isBlank()) {
                remoteFileId = GoogleDriveAppDataClient.createSyncFile(accessToken, encoded)
            } else {
                GoogleDriveAppDataClient.updateSyncFile(accessToken, remoteFileId, encoded)
            }

            CloudSyncPreferences.recordSyncSuccess(
                syncedAtMillis = now,
                remoteFileId = remoteFileId,
                accountEmail = accountEmail.ifBlank { null },
            )
            val success = CloudSyncUiState.Success(now)
            _uiState.value = success
            success
        } catch (e: DriveApiException) {
            Logger.saveError(e, "CloudSyncManager.syncNow")
            val msg = if (e.statusCode == 401 || e.statusCode == 403) {
                "Izin Google Drive kedaluwarsa atau Google Drive API belum diaktifkan di Google Cloud Console."
            } else {
                "Gagal sinkronisasi Google Drive (HTTP ${e.statusCode})."
            }
            val err = CloudSyncUiState.Error(
                message = msg,
                needsReconnect = e.statusCode == 401,
            )
            _uiState.value = err
            CloudSyncPreferences.recordSyncError(msg)
            err
        } catch (t: Throwable) {
            Logger.saveError(t, "CloudSyncManager.syncNow")
            val msg = t.message?.takeIf { it.isNotBlank() } ?: "Gagal sinkronisasi ke Google Drive."
            val err = CloudSyncUiState.Error(msg)
            _uiState.value = err
            CloudSyncPreferences.recordSyncError(msg)
            err
        }
    }

    suspend fun disconnect() = syncMutex.withLock {
        debouncedSyncJob?.cancel()
        signOutGoogleDrive()
        CloudSyncPreferences.clearConnection()
        _uiState.value = CloudSyncUiState.Idle
    }

    private suspend fun captureLocalPayload(nowMillis: Long): CloudSyncPayload {
        val userRepo = DatabaseProvider.getUserRepository()
        val mainHistory = userRepo.getMainHistorySnapshot()?.let { SyncedReadHistoryItem.fromEntity(it) }
        val allHistories = userRepo.getHistoriesSnapshot(20)
            .filter { !it.isMain }
            .map { SyncedReadHistoryItem.fromEntity(it) }

        val bookmarks = userRepo.getBookmarks().map { SyncedBookmark.fromEntity(it) }
        val collections = userRepo.getCollectionsForBackup().map { SyncedCollection.fromBackup(it) }

        val favRaw = DataStoreManager.readFirst(favChaptersKey, "[]")
        val favChapters = runCatching { json.decodeFromString<List<Int>>(favRaw) }.getOrDefault(emptyList())

        val tajweed = SyncedTajweedProgress(
            completedLessonIds = TajweedPreferences.getCompletedLessonIds(),
            quizzesCompleted = TajweedPreferences.getQuizzesCompleted(),
        )

        val guided = GuidedReadingPreferences.getConfigSnapshot()
        val customPresetJson = GuidedReadingPreferences.getCustomPresetJson().takeIf { it.isNotBlank() }
        val ligatureConfig = ReaderPreferences.getArabicLigatureConfig()
        val settingsUpdatedAt = CloudSyncPreferences.getSettingsUpdatedAt()
        val settings = SyncedReaderSettings(
            updatedAtMillis = settingsUpdatedAt,
            readerMode = ReaderPreferences.getReaderMode().value,
            scriptCode = ReaderPreferences.getQuranScript(),
            scriptVariant = ReaderPreferences.getQuranScriptVariant()?.value,
            arabicTextSizeMult = ReaderPreferences.getArabicTextSizeMultiplier(),
            translationTextSizeMult = ReaderPreferences.getTranslationTextSizeMultiplier(),
            translationSlugs = ReaderPreferences.getTranslations(),
            disableArabicLigatures = ligatureConfig.allUnstacked,
            arabicLigaturesMask = ligatureConfig.toMask(),
            guidedPreset = guided.preset.level,
            guidedWaqafLevel = guided.waqafLevel.level,
            guidedSilentDimAlpha = guided.silentDimAlpha,
            guidedDimLafdzulJalalahAlif = guided.dimLafdzulJalalahAlif,
            guidedStopHarakahDim = guided.stopHarakahDimEnabled,
            guidedDimTaMarbutahDots = guided.dimTaMarbutahDots,
            guidedDimTanwinIdgham = guided.dimTanwinIdgham,
            guidedDimTanwinMadIwad = guided.dimTanwinMadIwad,
            guidedDimTanwinNunWiqayah = guided.dimTanwinNunWiqayah,
            guidedDimIqlabSilentNun = guided.dimIqlabSilentNun,
            guidedDimIdghamKamilNun = guided.dimIdghamKamilNun,
            guidedHighlightSadSinCue = guided.highlightSadSinCue,
            guidedHighlightGharibMarks = guided.highlightGharibMarks,
            guidedGhostVowels = guided.ghostVowelsEnabled,
            guidedShowGharibCues = guided.showGharibCues,
            guidedBoldMadd6Wave = guided.boldMadd6WaveEnabled,
            guidedChunkGapDp = guided.chunkGapDp,
            guidedChunkBoxes = guided.chunkBoxesEnabled,
            guidedContinuousFlow = true,
            guidedLatinVerseNumbers = guided.useLatinVerseNumbers,
            guidedGhunnahAccent = guided.ghunnahAccentEnabled,
            guidedQalqalahDot = guided.qalqalahDotEnabled,
            guidedColorVisionMode = guided.colorVisionMode.key,
            guidedPointerFocus = guided.pointerFocusEnabled,
            guidedTransliterationMode = guided.transliterationMode.key,
            guidedTransliterationStyle = guided.transliterationStyle.key,
            guidedTranslationMode = guided.translationMode.key,
            guidedCustomPresetJson = customPresetJson,
        )

        return CloudSyncPayload(
            version = CloudSyncPayload.CURRENT_VERSION,
            updatedAtMillis = nowMillis,
            mainHistory = mainHistory,
            recentHistories = allHistories,
            bookmarks = bookmarks,
            collections = collections,
            favouriteChapters = favChapters,
            tajweed = tajweed,
            settings = settings,
        )
    }

    private suspend fun applyMergedPayloadLocally(
        merged: CloudSyncPayload,
        localBefore: CloudSyncPayload,
    ) {
        val userRepo = DatabaseProvider.getUserRepository()

        // 1. Read History (Last Read + recent)
        userRepo.applySyncedHistories(
            main = merged.mainHistory?.toEntity(),
            recent = merged.recentHistories.map { it.toEntity() },
        )

        // 2. Bookmarks & Collections (reuses lossless UserRepository.applyBackup)
        val backupBookmarks = merged.bookmarks.map { it.toBackupBookmark() }.takeIf { it.isNotEmpty() }
        val backupCollections = merged.collections.map { it.toBackupCollection() }.takeIf { it.isNotEmpty() }
        if (backupBookmarks != null || backupCollections != null) {
            userRepo.applyBackup(backupBookmarks, backupCollections)
        }

        // 3. Favourite Surahs
        if (merged.favouriteChapters != localBefore.favouriteChapters) {
            DataStoreManager.write(
                favChaptersKey,
                json.encodeToString(merged.favouriteChapters),
            )
        }

        // 4. Tajweed Progress (union)
        TajweedPreferences.applySyncedProgress(
            completedLessonIds = merged.tajweed.completedLessonIds,
            quizzesCompleted = merged.tajweed.quizzesCompleted,
        )

        // 5. Guided & Reader Settings (only if merged settings came from newer remote timestamp)
        val mergedSettings = merged.settings
        val localSettingsTs = localBefore.settings?.updatedAtMillis ?: 0L
        if (mergedSettings != null && mergedSettings.updatedAtMillis > localSettingsTs) {
            GuidedReadingPreferences.applySyncedConfig(
                cfg = mergedSettings.toGuidedConfig(),
                customPresetJson = mergedSettings.guidedCustomPresetJson,
            )
            ReaderPreferences.setReaderMode(ReaderMode.fromValue(mergedSettings.readerMode))
            ReaderPreferences.setQuranScriptWithVariant(
                mergedSettings.scriptCode,
                QuranScriptVariant.fromValue(mergedSettings.scriptVariant),
            )
            ReaderPreferences.setArabicTextSizeMultiplier(mergedSettings.arabicTextSizeMult)
            ReaderPreferences.setTranslationTextSizeMultiplier(mergedSettings.translationTextSizeMult)
            ReaderPreferences.setArabicLigatureConfig(
                com.quranapp.android.utils.reader.ArabicLigatureConfig.resolve(
                    mask = mergedSettings.arabicLigaturesMask
                        ?: com.quranapp.android.utils.reader.ArabicLigatureConfig.MASK_UNSET,
                    legacyDisableAll = mergedSettings.disableArabicLigatures,
                ),
            )
            if (mergedSettings.translationSlugs.isNotEmpty()) {
                ReaderPreferences.setTranslations(mergedSettings.translationSlugs)
            }
            CloudSyncPreferences.touchSettingsUpdatedAt(mergedSettings.updatedAtMillis)
        }
    }
}
