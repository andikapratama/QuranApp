package com.quranapp.android.viewmodel

import androidx.lifecycle.viewModelScope
import com.quranapp.android.api.ApiClient
import com.quranapp.android.api.models.tafsir.TafsirInfoModel
import com.quranapp.android.api.models.tafsir.TafsirModel
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.db.relations.SurahWithLocalizations
import com.quranapp.android.db.tafsir.QuranTafsirDBHelper
import com.quranapp.android.models.Translation
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.utils.quran.QuranMeta
import com.quranapp.android.utils.reader.QuranScripts
import com.quranapp.android.utils.reader.TranslUtils
import com.quranapp.android.utils.tafsir.TafsirManager
import com.quranapp.android.utils.tafsir.TafsirUtils
import com.quranapp.android.utils.translation.isCustomImportSlug
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TafsirVerseTranslationItem(
    val translation: Translation,
    val displayName: String,
    val isTransliteration: Boolean,
    val isUrdu: Boolean,
)

data class TafsirVerseData(
    val chapterNo: Int,
    val verseNo: Int,
    val pageNo: Int,
    val arabicText: String,
    val translations: List<TafsirVerseTranslationItem>,
)

sealed interface TafsirContentState {
    data object Loading : TafsirContentState
    data class Success(val tafsir: TafsirModel) : TafsirContentState
    data class Error(val message: String, val canRetry: Boolean) : TafsirContentState
    data object NoInternet : TafsirContentState
}

data class TafsirReaderUiState(
    val tafsirKey: String = "",
    val tafsirInfo: TafsirInfoModel? = null,
    val chapterNo: Int = 0,
    val verseNo: Int = 0,
    val totalVerses: Int = 0,
    val chapterMeta: SurahWithLocalizations? = null,
    val textSizeMultiplier: Float = 1.0f,
    val pagesByVerse: Map<Int, TafsirContentState> = emptyMap(),
    val verseDataByVerse: Map<Int, TafsirVerseData> = emptyMap(),
) {
    val activeContentState: TafsirContentState
        get() = pagesByVerse[verseNo] ?: TafsirContentState.Loading
}

sealed interface TafsirReaderEvent {
    data class Init(val tafsirKey: String?, val chapterNo: Int, val verseNo: Int) :
        TafsirReaderEvent

    data class SelectVerse(val verseNo: Int) : TafsirReaderEvent
    data class ChangeTafsir(val tafsirKey: String) : TafsirReaderEvent
    data class Retry(val verseNo: Int) : TafsirReaderEvent
    data class UpdateTextSize(val multiplier: Float) : TafsirReaderEvent
}

class TafsirReaderViewModel() : AppViewModel() {

    private val _uiState = MutableStateFlow(TafsirReaderUiState())
    val uiState: StateFlow<TafsirReaderUiState> = _uiState.asStateFlow()

    val repository get() = DatabaseProvider.getQuranRepository()

    private val pageJobs = HashMap<Int, Job>()

    init {
        viewModelScope.launch {
            ReaderPreferences.tafsirIdFlow()
                .distinctUntilChanged()
                .collectLatest { onEvent(TafsirReaderEvent.ChangeTafsir(it)) }
        }
        viewModelScope.launch {
            ReaderPreferences.quranScriptFlow()
                .distinctUntilChanged()
                .collectLatest { refreshLoadedVerseData() }
        }
        viewModelScope.launch {
            ReaderPreferences.translationsFlow()
                .distinctUntilChanged()
                .collectLatest { refreshLoadedVerseData() }
        }
    }

    fun onEvent(event: TafsirReaderEvent) {
        when (event) {
            is TafsirReaderEvent.Init -> {
                viewModelScope.launch {
                    initialize(event.tafsirKey, event.chapterNo, event.verseNo)
                }
            }

            is TafsirReaderEvent.SelectVerse -> selectVerse(event.verseNo)
            is TafsirReaderEvent.ChangeTafsir -> changeTafsir(event.tafsirKey)
            is TafsirReaderEvent.Retry -> loadVersePage(event.verseNo, forceReload = true)
            is TafsirReaderEvent.UpdateTextSize -> updateTextSize(event.multiplier)
        }
    }

    private fun cancelAllPageJobs() {
        pageJobs.values.forEach { it.cancel() }
        pageJobs.clear()
    }

    private suspend fun initialize(tafsirKey: String?, chapterNo: Int, verseNo: Int) {
        val key = withContext(Dispatchers.IO) {
            tafsirKey ?: ReaderPreferences.getTafsirId() ?: TafsirUtils.getDefaultTafsirKey()
        }

        if (key == null) {
            _uiState.update {
                it.copy(
                    chapterNo = chapterNo,
                    verseNo = verseNo,
                    pagesByVerse = mapOf(verseNo to TafsirContentState.Error("No tafsir available", false)),
                )
            }
            return
        }

        val tafsirInfo = TafsirManager.getModel(key)
        val (chapterMeta, textSizeMultiplier) = withContext(Dispatchers.IO) {
            repository.getSurahWithLocalizations(chapterNo) to
                    ReaderPreferences.getTafsirTextSizeMultiplier()
        }
        val totalVerses = chapterMeta?.surah?.ayahCount ?: QuranMeta.getChapterVerseCount(chapterNo)
        val clampedVerse = verseNo.coerceIn(1, totalVerses.coerceAtLeast(1))

        val prev = _uiState.value
        val sameContext = prev.tafsirKey == key && prev.chapterNo == chapterNo
        if (!sameContext) {
            cancelAllPageJobs()
        }

        _uiState.update {
            it.copy(
                tafsirKey = key,
                tafsirInfo = tafsirInfo,
                chapterNo = chapterNo,
                verseNo = clampedVerse,
                totalVerses = totalVerses,
                chapterMeta = chapterMeta,
                textSizeMultiplier = textSizeMultiplier,
                pagesByVerse = if (sameContext) it.pagesByVerse else emptyMap(),
                verseDataByVerse = if (sameContext) it.verseDataByVerse else emptyMap(),
            )
        }

        loadVersePage(clampedVerse, forceReload = false)
        prefetchNeighbors(clampedVerse)
    }

    private fun selectVerse(verseNo: Int) {
        val state = _uiState.value
        if (state.chapterNo < 1 || state.totalVerses < 1) return
        val clamped = verseNo.coerceIn(1, state.totalVerses)
        if (state.verseNo != clamped) {
            _uiState.update { it.copy(verseNo = clamped) }
        }
        loadVersePage(clamped, forceReload = false)
        prefetchNeighbors(clamped)
    }

    private fun changeTafsir(tafsirKey: String) {
        if (tafsirKey.isBlank()) return
        val snapshot = _uiState.value

        if (snapshot.chapterNo >= 1 &&
            snapshot.verseNo >= 1 &&
            snapshot.tafsirKey == tafsirKey
        ) {
            return
        }

        val tafsirInfo = TafsirManager.getModel(tafsirKey)
        if (snapshot.chapterNo < 1 || snapshot.verseNo < 1) {
            _uiState.update {
                it.copy(
                    tafsirKey = tafsirKey,
                    tafsirInfo = tafsirInfo,
                )
            }
            return
        }

        cancelAllPageJobs()
        _uiState.update {
            it.copy(
                tafsirKey = tafsirKey,
                tafsirInfo = tafsirInfo,
                pagesByVerse = emptyMap(),
            )
        }

        loadVersePage(snapshot.verseNo, forceReload = true)
        prefetchNeighbors(snapshot.verseNo)
    }

    private fun refreshLoadedVerseData() {
        val state = _uiState.value
        if (state.chapterNo < 1 || state.verseNo < 1) return
        val chapterNo = state.chapterNo
        val versesToRefresh = (state.verseDataByVerse.keys + state.verseNo).distinct()

        viewModelScope.launch {
            val refreshed = withContext(Dispatchers.IO) {
                versesToRefresh.associateWith { v -> loadVerseData(chapterNo, v) }
                    .mapNotNull { (v, data) -> data?.let { v to it } }
                    .toMap()
            }
            _uiState.update { current ->
                if (current.chapterNo != chapterNo) current
                else current.copy(verseDataByVerse = current.verseDataByVerse + refreshed)
            }
        }
    }

    private fun updateTextSize(multiplier: Float) {
        viewModelScope.launch { ReaderPreferences.setTafsirTextSizeMultiplier(multiplier) }
        _uiState.update { it.copy(textSizeMultiplier = multiplier) }
    }

    fun ensurePageLoaded(verseNo: Int) {
        loadVersePage(verseNo, forceReload = false)
    }

    private fun prefetchNeighbors(centerVerseNo: Int) {
        val total = _uiState.value.totalVerses
        if (total < 1) return
        val neighbors = listOf(centerVerseNo - 1, centerVerseNo + 1)
            .filter { it in 1..total }
        neighbors.forEach { v -> loadVersePage(v, forceReload = false) }
    }

    private fun loadVersePage(verseNo: Int, forceReload: Boolean) {
        val state = _uiState.value
        val tafsirKey = state.tafsirKey
        val chapterNo = state.chapterNo
        if (tafsirKey.isBlank() || chapterNo < 1 || verseNo < 1) return
        if (state.totalVerses > 0 && verseNo > state.totalVerses) return

        val existingPage = state.pagesByVerse[verseNo]
        val existingVerseData = state.verseDataByVerse[verseNo]
        if (!forceReload && existingPage is TafsirContentState.Success && existingVerseData != null) {
            return
        }
        if (!forceReload && pageJobs[verseNo]?.isActive == true) {
            return
        }

        pageJobs[verseNo]?.cancel()
        pageJobs[verseNo] = viewModelScope.launch {
            if (forceReload || existingPage == null || existingPage !is TafsirContentState.Success) {
                _uiState.update { current ->
                    if (current.chapterNo != chapterNo || current.tafsirKey != tafsirKey) current
                    else current.copy(
                        pagesByVerse = current.pagesByVerse + (verseNo to TafsirContentState.Loading)
                    )
                }
            }

            // Load verse Arabic + translations immediately so the verse card appears right away
            if (existingVerseData == null || forceReload) {
                val verseData = runCatching {
                    withContext(Dispatchers.IO) { loadVerseData(chapterNo, verseNo) }
                }.getOrNull()
                if (verseData != null) {
                    _uiState.update { current ->
                        if (current.chapterNo != chapterNo) current
                        else current.copy(
                            verseDataByVerse = current.verseDataByVerse + (verseNo to verseData)
                        )
                    }
                }
            }

            val verseKey = "$chapterNo:$verseNo"
            val pageOutcome: TafsirContentState = try {
                withContext(Dispatchers.IO) {
                    val dbHelper = QuranTafsirDBHelper()
                    try {
                        dbHelper.getTafsirByVerse(tafsirKey, chapterNo, verseNo)?.let { model ->
                            return@withContext TafsirContentState.Success(model)
                        }

                        if (isCustomImportSlug(tafsirKey)) {
                            return@withContext TafsirContentState.Error("Tafsir not found", true)
                        }

                        if (!Platform.networkMonitor.isConnected) {
                            return@withContext TafsirContentState.NoInternet
                        }

                        val hostedInfo = TafsirManager.getHostedTafsir(tafsirKey)
                        val hostedUrl = hostedInfo?.downloadUrl
                        if (hostedInfo != null && hostedUrl != null) {
                            TafsirManager.downloadAndStoreHostedTafsir(
                                bookInfo = hostedInfo,
                                downloadUrl = hostedUrl,
                            )
                            val stored = dbHelper.getTafsirByVerse(tafsirKey, chapterNo, verseNo)
                            return@withContext if (stored != null) {
                                TafsirContentState.Success(stored)
                            } else {
                                TafsirContentState.Error("Tafsir not found", true)
                            }
                        }

                        val response = ApiClient.getTafsirsByVerse(tafsirKey, verseKey)
                        dbHelper.storeTafsirs(
                            response.tafsirs,
                            response.version,
                            response.timestamp1,
                        )

                        val match = response.tafsirs.firstOrNull { t ->
                            t.verseKey == verseKey || t.verses.contains(verseKey)
                        }
                        if (match != null) {
                            TafsirContentState.Success(match)
                        } else {
                            TafsirContentState.Error("Tafsir not found", true)
                        }
                    } finally {
                        dbHelper.close()
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                e.printStackTrace()
                TafsirContentState.Error(e.message ?: "Failed to load tafsir", true)
            }

            _uiState.update { current ->
                if (current.chapterNo != chapterNo || current.tafsirKey != tafsirKey) {
                    current
                } else {
                    current.copy(
                        pagesByVerse = current.pagesByVerse + (verseNo to pageOutcome)
                    )
                }
            }
        }
    }

    private suspend fun loadVerseData(chapterNo: Int, verseNo: Int): TafsirVerseData? {
        val scriptCode = ReaderPreferences.getQuranScript()
        val details = repository.getVerseWithDetails(
            chapterNo = chapterNo,
            verseNo = verseNo,
            scriptCode = scriptCode,
            arabicEnabled = true,
        )

        val arabicText = if (scriptCode == QuranScripts.LPMQ_MSI) {
            MsiQuranRepository.getAyah(chapterNo, verseNo)?.text
                ?: details?.words?.joinToString(" ") { it.text }.orEmpty()
        } else {
            details?.words?.joinToString(" ") { it.text }.orEmpty()
        }

        val selectedSlugs = ReaderPreferences.getTranslations()
        val effectiveSlugs = LinkedHashSet<String>(selectedSlugs)
        // Always include at least one non-transliteration translation so the verse meaning is shown
        if (effectiveSlugs.none { !TranslUtils.isTransliteration(it) }) {
            effectiveSlugs.add(TranslUtils.defaultTranslationSlug())
        }

        val translationRepo = DatabaseProvider.getTranslationRepository()
        val translations = translationRepo.getTranslations(effectiveSlugs, chapterNo, verseNo)
        val booksBySlug = translationRepo.getBooks(translations.map { it.bookSlug }.toSet())

        val translationItems = translations.mapNotNull { transl ->
            if (transl.text.isBlank()) return@mapNotNull null
            val book = booksBySlug[transl.bookSlug]
            TafsirVerseTranslationItem(
                translation = transl,
                displayName = book?.getDisplayName(false)?.trim().orEmpty(),
                isTransliteration = TranslUtils.isTransliteration(transl.bookSlug),
                isUrdu = book?.isUrdu ?: TranslUtils.isUrdu(transl.bookSlug),
            )
        }

        return TafsirVerseData(
            chapterNo = chapterNo,
            verseNo = verseNo,
            pageNo = details?.pageNo ?: 1,
            arabicText = arabicText,
            translations = translationItems,
        )
    }
}
