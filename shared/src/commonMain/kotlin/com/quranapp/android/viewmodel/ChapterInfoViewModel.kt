package com.quranapp.android.viewmodel

import androidx.lifecycle.viewModelScope
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.db.relations.SurahWithLocalizations
import com.quranapp.android.utils.chapterInfo.ChapterInfoRepository
import com.quranapp.android.utils.quran.QuranMeta
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ChapterInfoContentState {
    object Loading : ChapterInfoContentState
    data class Success(
        val contentHtml: String,
        val source: String,
        val langCode: String,
    ) : ChapterInfoContentState

    data class Error(val message: String, val canRetry: Boolean) : ChapterInfoContentState
    object InvalidParams : ChapterInfoContentState
}

data class ChapterInfoUiState(
    val chapterNo: Int = 0,
    val swl: SurahWithLocalizations? = null,
    val juzNos: List<Int> = emptyList(),
    val contentState: ChapterInfoContentState = ChapterInfoContentState.Loading,
)

sealed interface ChapterInfoEvent {
    data class Init(val chapterNo: Int, val language: String?) : ChapterInfoEvent
    object Retry : ChapterInfoEvent
}

class ChapterInfoViewModel() : AppViewModel() {

    private val _uiState = MutableStateFlow(ChapterInfoUiState())
    val uiState: StateFlow<ChapterInfoUiState> = _uiState.asStateFlow()

    private val repository = DatabaseProvider.getQuranRepository()

    private var loadJob: Job? = null
    private var lastChapterNo: Int = 0
    private var lastLanguage: String? = null

    fun onEvent(event: ChapterInfoEvent) {
        when (event) {
            is ChapterInfoEvent.Init -> {
                lastChapterNo = event.chapterNo
                lastLanguage = event.language
                loadChapter(event.chapterNo, event.language)
            }

            is ChapterInfoEvent.Retry -> {
                if (lastChapterNo >= 1) {
                    loadChapter(lastChapterNo, lastLanguage)
                }
            }
        }
    }

    private fun loadChapter(chapterNo: Int, language: String?) {
        if (!QuranMeta.isChapterValid(chapterNo)) {
            _uiState.update {
                it.copy(
                    chapterNo = chapterNo,
                    contentState = ChapterInfoContentState.InvalidParams,
                )
            }
            return
        }

        val effectiveLang = ChapterInfoRepository.normalizeBundledLanguage(language)
        val cachedEntry = ChapterInfoRepository.getCached(chapterNo, effectiveLang)

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            try {
                // Keep existing state smooth when cached; avoid flashing a spinner for <5ms offline loads
                if (cachedEntry != null && _uiState.value.chapterNo == chapterNo && _uiState.value.swl != null) {
                    val content = cachedEntry.primaryContent()
                    if (content.isNotEmpty()) {
                        _uiState.update {
                            it.copy(
                                contentState = ChapterInfoContentState.Success(
                                    contentHtml = content,
                                    source = cachedEntry.source,
                                    langCode = effectiveLang,
                                )
                            )
                        }
                        return@launch
                    }
                }

                val (chapterMeta, juzNos, entry) = withContext(Dispatchers.IO) {
                    val meta = repository.getSurahWithLocalizations(chapterNo)
                    val juzs = if (meta != null) repository.getJuzNosForChapter(chapterNo) else emptyList()
                    val info = cachedEntry ?: ChapterInfoRepository.getChapterInfo(chapterNo, effectiveLang)
                    Triple(meta, juzs, info)
                }

                if (chapterMeta == null) {
                    _uiState.update {
                        it.copy(
                            chapterNo = chapterNo,
                            contentState = ChapterInfoContentState.InvalidParams,
                        )
                    }
                    return@launch
                }

                val primary = entry?.primaryContent().orEmpty()
                val nextContent = if (primary.isNotEmpty()) {
                    ChapterInfoContentState.Success(
                        contentHtml = primary,
                        source = entry?.source.orEmpty(),
                        langCode = effectiveLang,
                    )
                } else {
                    ChapterInfoContentState.Error("Surah info unavailable", true)
                }

                _uiState.update {
                    it.copy(
                        chapterNo = chapterNo,
                        swl = chapterMeta,
                        juzNos = juzNos,
                        contentState = nextContent,
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                e.printStackTrace()
                _uiState.update {
                    it.copy(
                        chapterNo = chapterNo,
                        contentState = ChapterInfoContentState.Error(
                            e.message ?: "Failed to load surah info",
                            true,
                        ),
                    )
                }
            }
        }
    }
}
