package com.quranapp.android.utils.tafsir

import com.quranapp.android.api.ApiClient
import com.quranapp.android.api.JsonHelper
import com.quranapp.android.api.models.tafsir.AvailableTafsirsModel
import com.quranapp.android.api.models.tafsir.TafsirInfoModel
import com.quranapp.android.api.models.tafsir.TafsirResponseModel
import com.quranapp.android.db.tafsir.QuranTafsirDBHelper
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.AppActionsPreferences
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.utils.app.AppFiles
import com.quranapp.android.utils.app.Logger
import com.quranapp.android.utils.miscellenous.isGzip
import com.quranapp.android.utils.translation.isCustomImportSlug
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.Path.Companion.toOkioPath
import java.io.IOException

object TafsirManager {
    private const val HOSTED_RELEASE_BASE =
        "https://github.com/andikapratama/QuranApp/releases/download/tafsirs-v1"

    /**
     * Additional ID & EN tafsirs sourced from Tarteel QUL (Quranic Universal Library) with
     * verified redistributable licenses (QuranEnc terms / Copyright free) and self-hosted as
     * compact gzipped JSON archives on GitHub Releases for instant offline use.
     */
    internal val HOSTED_TAFSIRS: List<TafsirInfoModel> = listOf(
        TafsirInfoModel(
            key = "id_al-mukhtasar",
            name = "Tafsir Al-Mukhtasar",
            author = "Tafsir Center for Quranic Studies (QuranEnc)",
            langCode = "id",
            langName = "Indonesia",
            downloadUrl = "$HOSTED_RELEASE_BASE/id_al-mukhtasar.json.gz",
        ),
        TafsirInfoModel(
            key = "en_al-mukhtasar",
            name = "Al-Mukhtasar in Interpreting the Noble Quran",
            author = "Tafsir Center for Quranic Studies (QuranEnc)",
            langCode = "en",
            langName = "English",
            downloadUrl = "$HOSTED_RELEASE_BASE/en_al-mukhtasar.json.gz",
        ),
        TafsirInfoModel(
            key = "en_tazkirul-quran",
            name = "Tazkirul Quran",
            author = "Maulana Wahiduddin Khan",
            langCode = "en",
            langName = "English",
            downloadUrl = "$HOSTED_RELEASE_BASE/en_tazkirul-quran.json.gz",
        ),
    )

    private val hostedDownloadMutexes = mutableMapOf<String, Mutex>()
    private val hostedMutexLock = Any()
    private var cachedTafsirsModel: AvailableTafsirsModel? = null

    fun getHostedTafsir(key: String): TafsirInfoModel? =
        HOSTED_TAFSIRS.firstOrNull { it.key == key }

    fun hostedDownloadUrl(key: String): String? = getHostedTafsir(key)?.downloadUrl

    internal fun mergeHostedTafsirs(
        model: AvailableTafsirsModel,
        savedTafsirKey: String?,
    ): AvailableTafsirsModel {
        val grouped =
            model.tafsirs.mapValues { (_, tafsirs) -> tafsirs.toMutableList() }.toMutableMap()

        for (hosted in HOSTED_TAFSIRS) {
            val list = grouped.getOrPut(hosted.langCode) { mutableListOf() }
            if (list.none { it.key == hosted.key }) {
                list.add(
                    hosted.copy().apply {
                        isChecked = key == savedTafsirKey
                    }
                )
            }
        }

        return model.copy(tafsirs = grouped)
    }

    suspend fun downloadAndStoreHostedTafsir(
        bookInfo: TafsirInfoModel,
        downloadUrl: String,
        isCancelled: () -> Boolean = { false },
        onProgress: (suspend (downloaded: Long, totalBytes: Long?) -> Unit)? = null,
    ) = withContext(Dispatchers.IO) {
        val keyMutex = synchronized(hostedMutexLock) {
            hostedDownloadMutexes.getOrPut(bookInfo.key) { Mutex() }
        }
        keyMutex.withLock {
            val dbCheck = QuranTafsirDBHelper()
            try {
                if (bookInfo.key in dbCheck.getDownloadedTafsirKeys()) {
                    return@withLock
                }
            } finally {
                dbCheck.close()
            }

            val tmpFile =
                Platform.files.cacheDirectory / "${bookInfo.key}.${System.currentTimeMillis()}.tmp"

            try {
                ApiClient.downloadTo(
                    url = downloadUrl,
                    path = tmpFile,
                    onFailed = {
                        throw IllegalStateException("HTTP ${it.code}")
                    },
                    onProgress = { downloaded, totalBytes ->
                        if (isCancelled()) return@downloadTo
                        onProgress?.invoke(downloaded, totalBytes)
                    },
                )

                if (isCancelled()) throw CancellationException("Tafsir download cancelled")

                val content = if (tmpFile.isGzip()) {
                    AppFiles.readTextGzipped(tmpFile)
                } else {
                    AppFiles.readText(tmpFile)
                }

                val response = JsonHelper.json.decodeFromString<TafsirResponseModel>(content)
                if (isCancelled()) throw CancellationException("Tafsir download cancelled")

                val dbHelper = QuranTafsirDBHelper()
                try {
                    dbHelper.storeTafsirs(response.tafsirs, response.version, response.timestamp1)
                    dbHelper.storeTafsirInfo(
                        bookInfo.copy().apply {
                            isDownloaded = true
                        }
                    )
                } finally {
                    dbHelper.close()
                }
            } finally {
                AppFiles.delete(tmpFile)
            }
        }
    }

    fun prepare(
        force: Boolean,
        readyCallback: () -> Unit
    ) {
        if (!force && cachedTafsirsModel != null) {
            readyCallback()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            TafsirManager.cachedTafsirsModel = loadTafsirs(force)

            withContext(Dispatchers.Main) {
                readyCallback()
            }
        }
    }

    private suspend fun loadTafsirs(
        force: Boolean,
    ): AvailableTafsirsModel? = withContext(Dispatchers.IO) {
        val tafsirsFile = TafsirUtils.manifestFile().toFile()

        if (force) {
            try {
                val stringData = ApiClient.getAvailableTafsirs()

                AppFiles.createFile(tafsirsFile.toOkioPath())
                tafsirsFile.writeText(stringData)

                return@withContext postTafsirsLoad(stringData)
            } catch (e: Exception) {
                Logger.saveError(e, "loadTafsirs")
                return@withContext null
            }
        } else {
            if (!tafsirsFile.exists()) {
                return@withContext loadTafsirs(true)
            }

            try {
                val stringData = tafsirsFile.readText()
                if (stringData.isEmpty()) {
                    return@withContext loadTafsirs(true)
                }

                return@withContext postTafsirsLoad(stringData)
            } catch (e: IOException) {
                Logger.saveError(e, "loadTafsirs")
                return@withContext loadTafsirs(true)
            }
        }
    }

    private suspend fun postTafsirsLoad(
        stringData: String,
    ): AvailableTafsirsModel? {
        AppActionsPreferences.setFetchTafsirsForce(false)
        val savedTafsirKey = ReaderPreferences.getTafsirId()

        try {
            val loaded = JsonHelper.json.decodeFromString<AvailableTafsirsModel>(stringData)
            loaded.tafsirs.values.forEach { tafsirModels ->
                tafsirModels.forEach { tafsirModel ->
                    tafsirModel.isChecked = tafsirModel.key == savedTafsirKey
                }
            }

            return withCustom(mergeHostedTafsirs(loaded, savedTafsirKey))
        } catch (e: Exception) {
            Logger.saveError(e, "postTafsirsLoad")
            e.printStackTrace()
            return null
        }
    }

    fun add(info: TafsirInfoModel) {
        val current = cachedTafsirsModel ?: return
        cachedTafsirsModel = withInfos(current, listOf(info))
    }

    fun remove(key: String) {
        val current = cachedTafsirsModel ?: return
        cachedTafsirsModel = current.copy(
            tafsirs = current.tafsirs
                .mapValues { (_, tafsirs) -> tafsirs.filter { it.key != key } }
                .filterValues { it.isNotEmpty() }
        )
    }

    private fun withCustom(model: AvailableTafsirsModel): AvailableTafsirsModel {
        val dbHelper = QuranTafsirDBHelper()

        try {
            val custom = dbHelper.getStoredTafsirInfos().filter { isCustomImportSlug(it.key) }
            return withInfos(model, custom)
        } finally {
            dbHelper.close()
        }
    }

    private fun withInfos(
        model: AvailableTafsirsModel,
        infos: List<TafsirInfoModel>,
    ): AvailableTafsirsModel {
        if (infos.isEmpty()) return model
        val grouped =
            model.tafsirs.mapValues { (_, tafsirs) -> tafsirs.toMutableList() }.toMutableMap()

        for (info in infos) {
            val list = grouped.getOrPut(info.langCode) { mutableListOf() }
            list.removeAll { it.key == info.key }
            list.add(info)
        }

        return model.copy(tafsirs = grouped)
    }

    fun getModel(key: String): TafsirInfoModel? {
        val tafsirListForLangCodes = cachedTafsirsModel?.tafsirs?.values ?: return null

        for (tafsirList in tafsirListForLangCodes) {
            val tafsir = tafsirList.firstOrNull { it.key == key }
            if (tafsir != null) return tafsir
        }

        return null
    }

    fun getModels(): Map<String, List<TafsirInfoModel>>? {
        return cachedTafsirsModel?.tafsirs
    }

    fun getModels(lang: String?): List<TafsirInfoModel>? {
        return cachedTafsirsModel?.tafsirs?.get(lang!!)
    }

    fun setSavedTafsirKey(key: String) {
        cachedTafsirsModel?.tafsirs?.values?.forEach { tafsirModels ->
            tafsirModels.forEach { tafsirModel ->
                tafsirModel.isChecked = tafsirModel.key == key
            }
        }
    }

    fun emptyModel(
        key: String = "",
        name: String = "",
        author: String = "",
        langCode: String = "",
        langName: String = "",
        slug: String = "",
    ): TafsirInfoModel {
        return TafsirInfoModel(
            key = key,
            name = name,
            author = author,
            langCode = langCode,
            langName = langName,
        )
    }
}
