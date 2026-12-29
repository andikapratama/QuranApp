package com.quranapp.android.reader.guided

import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.quranapp.android.preferences.DataStoreManager
import com.quranapp.android.preferences.PrefKey
import com.quranapp.android.sync.CloudSyncPreferences
import com.quranapp.android.utils.miscellenous.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class CustomGuidedPresetSnapshot(
    val waqafLevel: Int = WaqafLevel.EASY.level,
    val silentDimAlpha: Float = 0.18f,
    val dimLafdzulJalalahAlif: Boolean = true,
    val stopHarakahDimEnabled: Boolean = true,
    val dimTaMarbutahDots: Boolean = true,
    val dimTanwinIdgham: Boolean = true,
    val dimTanwinMadIwad: Boolean = true,
    val dimTanwinNunWiqayah: Boolean = true,
    val dimIqlabSilentNun: Boolean = true,
    val dimIdghamKamilNun: Boolean = true,
    val highlightSadSinCue: Boolean = true,
    val highlightGharibMarks: Boolean = true,
    val ghostVowelsEnabled: Boolean = true,
    val showGharibCues: Boolean = true,
    val boldMadd6WaveEnabled: Boolean = true,
    val chunkGapDp: Float = 16f,
    val chunkBoxesEnabled: Boolean = true,
    val useLatinVerseNumbers: Boolean = false,
    val ghunnahAccentEnabled: Boolean = true,
    val qalqalahDotEnabled: Boolean = true,
    val pointerFocusEnabled: Boolean = false,
)

object GuidedReadingPreferences {
    private val snapshotJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val KEY_PRESET = PrefKey(intPreferencesKey("guided.preset"), GuidedAssistPreset.EASY.level)
    val KEY_CUSTOM_PRESET_JSON = PrefKey(stringPreferencesKey("guided.custom_preset_snapshot"), "")
    val KEY_WAQAF_LEVEL = PrefKey(intPreferencesKey("guided.waqaf_level"), WaqafLevel.EASY.level)
    val KEY_SILENT_DIM_ALPHA = PrefKey(floatPreferencesKey("guided.silent_dim_alpha"), 0.18f)
    val KEY_DIM_LAFDZUL_JALALAH_ALIF = PrefKey(booleanPreferencesKey("guided.dim_lafdzul_jalalah_alif"), true)
    val KEY_STOP_HARAKAH_DIM = PrefKey(booleanPreferencesKey("guided.stop_harakah_dim"), true)
    val KEY_DIM_TA_MARBUTAH_DOTS = PrefKey(booleanPreferencesKey("guided.dim_ta_marbutah_dots"), true)
    val KEY_DIM_TANWIN_IDGHAM = PrefKey(booleanPreferencesKey("guided.dim_tanwin_idgham"), true)
    val KEY_DIM_TANWIN_MAD_IWAD = PrefKey(booleanPreferencesKey("guided.dim_tanwin_mad_iwad"), true)
    val KEY_DIM_TANWIN_NUN_WIQAYAH = PrefKey(booleanPreferencesKey("guided.dim_tanwin_nun_wiqayah"), true)
    val KEY_DIM_IQLAB_SILENT_NUN = PrefKey(booleanPreferencesKey("guided.dim_iqlab_silent_nun"), true)
    val KEY_DIM_IDGHAM_KAMIL_NUN = PrefKey(booleanPreferencesKey("guided.dim_idgham_kamil_nun"), true)
    val KEY_HIGHLIGHT_SAD_SIN_CUE = PrefKey(booleanPreferencesKey("guided.highlight_sad_sin_cue"), true)
    val KEY_HIGHLIGHT_GHARIB_MARKS = PrefKey(booleanPreferencesKey("guided.highlight_gharib_marks"), true)
    val KEY_GHOST_VOWELS = PrefKey(booleanPreferencesKey("guided.ghost_vowels_v3"), true)
    val KEY_GHARIB_CUES = PrefKey(booleanPreferencesKey("guided.gharib_cues"), true)
    val KEY_BOLD_MADD6_WAVE = PrefKey(booleanPreferencesKey("guided.bold_madd6_wave"), true)
    val KEY_CHUNK_GAP_DP = PrefKey(floatPreferencesKey("guided.chunk_gap_dp"), 16f)
    val KEY_CHUNK_BOXES = PrefKey(booleanPreferencesKey("guided.chunk_boxes"), true)
    val KEY_LATIN_VERSE_NUMBERS = PrefKey(booleanPreferencesKey("guided.latin_verse_numbers"), false)
    val KEY_GHUNNAH_ACCENT = PrefKey(booleanPreferencesKey("guided.ghunnah_accent"), true)
    val KEY_QALQALAH_DOT = PrefKey(booleanPreferencesKey("guided.qalqalah_dot"), true)
    val KEY_COLOR_VISION_MODE = PrefKey(
        stringPreferencesKey("guided.color_vision_mode"),
        GuidedColorVisionMode.DEFAULT.key,
    )
    val KEY_POINTER_FOCUS = PrefKey(booleanPreferencesKey("guided.pointer_focus"), false)
    val KEY_TRANSLITERATION_MODE = PrefKey(
        stringPreferencesKey("guided.transliteration_mode"),
        GuidedTransliterationMode.ON_FOCUS.key,
    )
    val KEY_TRANSLITERATION_STYLE = PrefKey(
        stringPreferencesKey("guided.transliteration_style"),
        "",
    )
    val KEY_TRANSLATION_MODE = PrefKey(
        stringPreferencesKey("guided.translation_mode"),
        GuidedTranslationMode.ON_FOCUS.key,
    )
    val KEY_PACER_BEAT_MS = PrefKey(
        intPreferencesKey("guided.pacer_beat_ms"),
        PacerTempoPreset.TADWIR.beatMs,
    )
    val KEY_PACER_TICK_SOUND = PrefKey(
        booleanPreferencesKey("guided.pacer_tick_sound"),
        false,
    )
    val KEY_PACER_HAPTIC = PrefKey(
        booleanPreferencesKey("guided.pacer_haptic"),
        false,
    )
    val KEY_PACER_SHOW_TRANSLIT = PrefKey(
        booleanPreferencesKey("guided.pacer_show_translit"),
        false,
    )
    val KEY_PACER_SHOW_TRANSLATION = PrefKey(
        booleanPreferencesKey("guided.pacer_show_translation"),
        false,
    )
    val KEY_PACER_SYNC_AUDIO = PrefKey(
        booleanPreferencesKey("guided.pacer_sync_audio"),
        false,
    )

    private fun MutablePreferences.captureCustomSnapshot(): CustomGuidedPresetSnapshot =
        CustomGuidedPresetSnapshot(
            waqafLevel = this[KEY_WAQAF_LEVEL.key] ?: KEY_WAQAF_LEVEL.default,
            silentDimAlpha = this[KEY_SILENT_DIM_ALPHA.key] ?: KEY_SILENT_DIM_ALPHA.default,
            dimLafdzulJalalahAlif = this[KEY_DIM_LAFDZUL_JALALAH_ALIF.key] ?: KEY_DIM_LAFDZUL_JALALAH_ALIF.default,
            stopHarakahDimEnabled = this[KEY_STOP_HARAKAH_DIM.key] ?: KEY_STOP_HARAKAH_DIM.default,
            dimTaMarbutahDots = this[KEY_DIM_TA_MARBUTAH_DOTS.key] ?: KEY_DIM_TA_MARBUTAH_DOTS.default,
            dimTanwinIdgham = this[KEY_DIM_TANWIN_IDGHAM.key] ?: KEY_DIM_TANWIN_IDGHAM.default,
            dimTanwinMadIwad = this[KEY_DIM_TANWIN_MAD_IWAD.key] ?: KEY_DIM_TANWIN_MAD_IWAD.default,
            dimTanwinNunWiqayah = this[KEY_DIM_TANWIN_NUN_WIQAYAH.key] ?: KEY_DIM_TANWIN_NUN_WIQAYAH.default,
            dimIqlabSilentNun = this[KEY_DIM_IQLAB_SILENT_NUN.key] ?: KEY_DIM_IQLAB_SILENT_NUN.default,
            dimIdghamKamilNun = this[KEY_DIM_IDGHAM_KAMIL_NUN.key] ?: KEY_DIM_IDGHAM_KAMIL_NUN.default,
            highlightSadSinCue = this[KEY_HIGHLIGHT_SAD_SIN_CUE.key] ?: KEY_HIGHLIGHT_SAD_SIN_CUE.default,
            highlightGharibMarks = this[KEY_HIGHLIGHT_GHARIB_MARKS.key] ?: KEY_HIGHLIGHT_GHARIB_MARKS.default,
            ghostVowelsEnabled = this[KEY_GHOST_VOWELS.key] ?: KEY_GHOST_VOWELS.default,
            showGharibCues = this[KEY_GHARIB_CUES.key] ?: KEY_GHARIB_CUES.default,
            boldMadd6WaveEnabled = this[KEY_BOLD_MADD6_WAVE.key] ?: KEY_BOLD_MADD6_WAVE.default,
            chunkGapDp = this[KEY_CHUNK_GAP_DP.key] ?: KEY_CHUNK_GAP_DP.default,
            chunkBoxesEnabled = this[KEY_CHUNK_BOXES.key] ?: KEY_CHUNK_BOXES.default,
            useLatinVerseNumbers = this[KEY_LATIN_VERSE_NUMBERS.key] ?: KEY_LATIN_VERSE_NUMBERS.default,
            ghunnahAccentEnabled = this[KEY_GHUNNAH_ACCENT.key] ?: KEY_GHUNNAH_ACCENT.default,
            qalqalahDotEnabled = this[KEY_QALQALAH_DOT.key] ?: KEY_QALQALAH_DOT.default,
            pointerFocusEnabled = this[KEY_POINTER_FOCUS.key] ?: KEY_POINTER_FOCUS.default,
        )

    private fun MutablePreferences.applyCustomSnapshot(snap: CustomGuidedPresetSnapshot) {
        this[KEY_WAQAF_LEVEL.key] = snap.waqafLevel
        this[KEY_SILENT_DIM_ALPHA.key] = snap.silentDimAlpha
        this[KEY_DIM_LAFDZUL_JALALAH_ALIF.key] = snap.dimLafdzulJalalahAlif
        this[KEY_STOP_HARAKAH_DIM.key] = snap.stopHarakahDimEnabled
        this[KEY_DIM_TA_MARBUTAH_DOTS.key] = snap.dimTaMarbutahDots
        this[KEY_DIM_TANWIN_IDGHAM.key] = snap.dimTanwinIdgham
        this[KEY_DIM_TANWIN_MAD_IWAD.key] = snap.dimTanwinMadIwad
        this[KEY_DIM_TANWIN_NUN_WIQAYAH.key] = snap.dimTanwinNunWiqayah
        this[KEY_DIM_IQLAB_SILENT_NUN.key] = snap.dimIqlabSilentNun
        this[KEY_DIM_IDGHAM_KAMIL_NUN.key] = snap.dimIdghamKamilNun
        this[KEY_HIGHLIGHT_SAD_SIN_CUE.key] = snap.highlightSadSinCue
        this[KEY_HIGHLIGHT_GHARIB_MARKS.key] = snap.highlightGharibMarks
        this[KEY_GHOST_VOWELS.key] = snap.ghostVowelsEnabled
        this[KEY_GHARIB_CUES.key] = snap.showGharibCues
        this[KEY_BOLD_MADD6_WAVE.key] = snap.boldMadd6WaveEnabled
        this[KEY_CHUNK_GAP_DP.key] = snap.chunkGapDp
        this[KEY_CHUNK_BOXES.key] = snap.chunkBoxesEnabled
        this[KEY_LATIN_VERSE_NUMBERS.key] = snap.useLatinVerseNumbers
        this[KEY_GHUNNAH_ACCENT.key] = snap.ghunnahAccentEnabled
        this[KEY_QALQALAH_DOT.key] = snap.qalqalahDotEnabled
        this[KEY_POINTER_FOCUS.key] = snap.pointerFocusEnabled
    }

    private suspend fun editAndSaveCustom(block: MutablePreferences.() -> Unit) {
        DataStoreManager.edit {
            block()
            this[KEY_PRESET.key] = GuidedAssistPreset.CUSTOM.level
            val snap = captureCustomSnapshot()
            this[KEY_CUSTOM_PRESET_JSON.key] = snapshotJson.encodeToString(snap)
        }
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun applyPreset(preset: GuidedAssistPreset) {
        DataStoreManager.edit {
            if (preset == GuidedAssistPreset.CUSTOM) {
                val raw = this[KEY_CUSTOM_PRESET_JSON.key].orEmpty()
                val restored = raw.takeIf { it.isNotBlank() }?.let {
                    runCatching { snapshotJson.decodeFromString<CustomGuidedPresetSnapshot>(it) }.getOrNull()
                }
                if (restored != null) {
                    applyCustomSnapshot(restored)
                } else {
                    val snap = captureCustomSnapshot()
                    this[KEY_CUSTOM_PRESET_JSON.key] = snapshotJson.encodeToString(snap)
                }
                this[KEY_PRESET.key] = GuidedAssistPreset.CUSTOM.level
            } else {
                val cfg = GuidedReadingConfig.forPreset(preset)
                this[KEY_PRESET.key] = cfg.preset.level
                this[KEY_WAQAF_LEVEL.key] = cfg.waqafLevel.level
                this[KEY_SILENT_DIM_ALPHA.key] = cfg.silentDimAlpha
                this[KEY_DIM_LAFDZUL_JALALAH_ALIF.key] = cfg.dimLafdzulJalalahAlif
                this[KEY_STOP_HARAKAH_DIM.key] = cfg.stopHarakahDimEnabled
                this[KEY_DIM_TA_MARBUTAH_DOTS.key] = cfg.dimTaMarbutahDots
                this[KEY_DIM_TANWIN_IDGHAM.key] = cfg.dimTanwinIdgham
                this[KEY_DIM_TANWIN_MAD_IWAD.key] = cfg.dimTanwinMadIwad
                this[KEY_DIM_TANWIN_NUN_WIQAYAH.key] = cfg.dimTanwinNunWiqayah
                this[KEY_DIM_IQLAB_SILENT_NUN.key] = cfg.dimIqlabSilentNun
                this[KEY_DIM_IDGHAM_KAMIL_NUN.key] = cfg.dimIdghamKamilNun
                this[KEY_HIGHLIGHT_SAD_SIN_CUE.key] = cfg.highlightSadSinCue
                this[KEY_HIGHLIGHT_GHARIB_MARKS.key] = cfg.highlightGharibMarks
                this[KEY_GHOST_VOWELS.key] = cfg.ghostVowelsEnabled
                this[KEY_GHARIB_CUES.key] = cfg.showGharibCues
                this[KEY_BOLD_MADD6_WAVE.key] = cfg.boldMadd6WaveEnabled
                this[KEY_CHUNK_GAP_DP.key] = cfg.chunkGapDp
                this[KEY_CHUNK_BOXES.key] = cfg.chunkBoxesEnabled
                this[KEY_GHUNNAH_ACCENT.key] = cfg.ghunnahAccentEnabled
                this[KEY_QALQALAH_DOT.key] = cfg.qalqalahDotEnabled
                this[KEY_POINTER_FOCUS.key] = cfg.pointerFocusEnabled
            }
        }
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun getConfigSnapshot(): GuidedReadingConfig = configFlow().first()

    suspend fun getCustomPresetJson(): String = DataStoreManager.readFirst(KEY_CUSTOM_PRESET_JSON)

    suspend fun applySyncedConfig(
        cfg: GuidedReadingConfig,
        customPresetJson: String? = null,
    ) {
        DataStoreManager.edit {
            this[KEY_PRESET.key] = cfg.preset.level
            this[KEY_WAQAF_LEVEL.key] = cfg.waqafLevel.level
            this[KEY_SILENT_DIM_ALPHA.key] = cfg.silentDimAlpha
            this[KEY_DIM_LAFDZUL_JALALAH_ALIF.key] = cfg.dimLafdzulJalalahAlif
            this[KEY_STOP_HARAKAH_DIM.key] = cfg.stopHarakahDimEnabled
            this[KEY_DIM_TA_MARBUTAH_DOTS.key] = cfg.dimTaMarbutahDots
            this[KEY_DIM_TANWIN_IDGHAM.key] = cfg.dimTanwinIdgham
            this[KEY_DIM_TANWIN_MAD_IWAD.key] = cfg.dimTanwinMadIwad
            this[KEY_DIM_TANWIN_NUN_WIQAYAH.key] = cfg.dimTanwinNunWiqayah
            this[KEY_DIM_IQLAB_SILENT_NUN.key] = cfg.dimIqlabSilentNun
            this[KEY_DIM_IDGHAM_KAMIL_NUN.key] = cfg.dimIdghamKamilNun
            this[KEY_HIGHLIGHT_SAD_SIN_CUE.key] = cfg.highlightSadSinCue
            this[KEY_HIGHLIGHT_GHARIB_MARKS.key] = cfg.highlightGharibMarks
            this[KEY_GHOST_VOWELS.key] = cfg.ghostVowelsEnabled
            this[KEY_GHARIB_CUES.key] = cfg.showGharibCues
            this[KEY_BOLD_MADD6_WAVE.key] = cfg.boldMadd6WaveEnabled
            this[KEY_CHUNK_GAP_DP.key] = cfg.chunkGapDp
            this[KEY_CHUNK_BOXES.key] = cfg.chunkBoxesEnabled
            this[KEY_LATIN_VERSE_NUMBERS.key] = cfg.useLatinVerseNumbers
            this[KEY_GHUNNAH_ACCENT.key] = cfg.ghunnahAccentEnabled
            this[KEY_QALQALAH_DOT.key] = cfg.qalqalahDotEnabled
            this[KEY_COLOR_VISION_MODE.key] = cfg.colorVisionMode.key
            this[KEY_POINTER_FOCUS.key] = cfg.pointerFocusEnabled
            this[KEY_TRANSLITERATION_MODE.key] = cfg.transliterationMode.key
            this[KEY_TRANSLITERATION_STYLE.key] = cfg.transliterationStyle.key
            this[KEY_TRANSLATION_MODE.key] = cfg.translationMode.key
            if (!customPresetJson.isNullOrBlank()) {
                this[KEY_CUSTOM_PRESET_JSON.key] = customPresetJson
            }
        }
    }

    suspend fun setWaqafLevel(level: WaqafLevel) = editAndSaveCustom {
        this[KEY_WAQAF_LEVEL.key] = level.level
    }

    suspend fun setSilentDimAlpha(alpha: Float) = editAndSaveCustom {
        this[KEY_SILENT_DIM_ALPHA.key] = alpha.coerceIn(0.12f, 1.0f)
    }

    suspend fun setDimLafdzulJalalahAlif(enabled: Boolean) = editAndSaveCustom {
        this[KEY_DIM_LAFDZUL_JALALAH_ALIF.key] = enabled
    }

    suspend fun setStopHarakahDim(enabled: Boolean) = editAndSaveCustom {
        this[KEY_STOP_HARAKAH_DIM.key] = enabled
    }

    suspend fun setDimTaMarbutahDots(enabled: Boolean) = editAndSaveCustom {
        this[KEY_DIM_TA_MARBUTAH_DOTS.key] = enabled
    }

    suspend fun setDimTanwinIdgham(enabled: Boolean) = editAndSaveCustom {
        this[KEY_DIM_TANWIN_IDGHAM.key] = enabled
    }

    suspend fun setDimTanwinMadIwad(enabled: Boolean) = editAndSaveCustom {
        this[KEY_DIM_TANWIN_MAD_IWAD.key] = enabled
    }

    suspend fun setDimTanwinNunWiqayah(enabled: Boolean) = editAndSaveCustom {
        this[KEY_DIM_TANWIN_NUN_WIQAYAH.key] = enabled
    }

    suspend fun setDimIqlabSilentNun(enabled: Boolean) = editAndSaveCustom {
        this[KEY_DIM_IQLAB_SILENT_NUN.key] = enabled
    }

    suspend fun setDimIdghamKamilNun(enabled: Boolean) = editAndSaveCustom {
        this[KEY_DIM_IDGHAM_KAMIL_NUN.key] = enabled
    }

    suspend fun setHighlightSadSinCue(enabled: Boolean) = editAndSaveCustom {
        this[KEY_HIGHLIGHT_SAD_SIN_CUE.key] = enabled
    }

    suspend fun setHighlightGharibMarks(enabled: Boolean) = editAndSaveCustom {
        this[KEY_HIGHLIGHT_GHARIB_MARKS.key] = enabled
    }

    suspend fun setShowGharibCues(enabled: Boolean) = editAndSaveCustom {
        this[KEY_GHARIB_CUES.key] = enabled
    }

    suspend fun setBoldMadd6WaveEnabled(enabled: Boolean) = editAndSaveCustom {
        this[KEY_BOLD_MADD6_WAVE.key] = enabled
    }

    suspend fun setGhostVowels(enabled: Boolean) = editAndSaveCustom {
        this[KEY_GHOST_VOWELS.key] = enabled
    }

    suspend fun setChunkBoxesEnabled(enabled: Boolean) = editAndSaveCustom {
        this[KEY_CHUNK_BOXES.key] = enabled
    }

    suspend fun setUseLatinVerseNumbers(enabled: Boolean) = editAndSaveCustom {
        this[KEY_LATIN_VERSE_NUMBERS.key] = enabled
    }

    suspend fun setGhunnahAccent(enabled: Boolean) = editAndSaveCustom {
        this[KEY_GHUNNAH_ACCENT.key] = enabled
    }

    suspend fun setQalqalahDot(enabled: Boolean) = editAndSaveCustom {
        this[KEY_QALQALAH_DOT.key] = enabled
    }

    suspend fun setColorVisionMode(mode: GuidedColorVisionMode) {
        DataStoreManager.write(KEY_COLOR_VISION_MODE, mode.key)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    @Composable
    fun observeColorVisionMode(): GuidedColorVisionMode =
        GuidedColorVisionMode.fromKey(DataStoreManager.observe(KEY_COLOR_VISION_MODE))

    suspend fun setPointerFocus(enabled: Boolean) = editAndSaveCustom {
        this[KEY_POINTER_FOCUS.key] = enabled
    }

    suspend fun setTransliterationMode(mode: GuidedTransliterationMode) {
        DataStoreManager.write(KEY_TRANSLITERATION_MODE, mode.key)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setTransliterationStyle(style: GuidedTransliterationStyle) {
        DataStoreManager.write(KEY_TRANSLITERATION_STYLE, style.key)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setTranslationMode(mode: GuidedTranslationMode) {
        DataStoreManager.write(KEY_TRANSLATION_MODE, mode.key)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setPacerBeatMs(beatMs: Int) {
        val clamped = beatMs.coerceIn(PacerTempoPreset.MIN_BEAT_MS, PacerTempoPreset.MAX_BEAT_MS)
        DataStoreManager.write(KEY_PACER_BEAT_MS, clamped)
    }

    @Composable
    fun observePacerBeatMs(): Int = DataStoreManager.observe(KEY_PACER_BEAT_MS)

    suspend fun setPacerTickSoundEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_PACER_TICK_SOUND, enabled)
    }

    @Composable
    fun observePacerTickSoundEnabled(): Boolean = DataStoreManager.observe(KEY_PACER_TICK_SOUND)

    suspend fun setPacerHapticEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_PACER_HAPTIC, enabled)
    }

    @Composable
    fun observePacerHapticEnabled(): Boolean = DataStoreManager.observe(KEY_PACER_HAPTIC)

    suspend fun setPacerShowTranslit(enabled: Boolean) {
        DataStoreManager.write(KEY_PACER_SHOW_TRANSLIT, enabled)
    }

    @Composable
    fun observePacerShowTranslit(): Boolean = DataStoreManager.observe(KEY_PACER_SHOW_TRANSLIT)

    suspend fun setPacerShowTranslation(enabled: Boolean) {
        DataStoreManager.write(KEY_PACER_SHOW_TRANSLATION, enabled)
    }

    @Composable
    fun observePacerShowTranslation(): Boolean = DataStoreManager.observe(KEY_PACER_SHOW_TRANSLATION)

    suspend fun setPacerSyncAudio(enabled: Boolean) {
        DataStoreManager.write(KEY_PACER_SYNC_AUDIO, enabled)
    }

    @Composable
    fun observePacerSyncAudio(): Boolean = DataStoreManager.observe(KEY_PACER_SYNC_AUDIO)

    fun configFlow(): Flow<GuidedReadingConfig> {
        val partA = combine(
            DataStoreManager.flow(KEY_PRESET),
            DataStoreManager.flow(KEY_WAQAF_LEVEL),
            DataStoreManager.flow(KEY_SILENT_DIM_ALPHA),
            DataStoreManager.flow(KEY_STOP_HARAKAH_DIM),
            DataStoreManager.flow(KEY_GHOST_VOWELS),
        ) { preset, waqaf, dimAlpha, stopDim, ghostVowels ->
            GuidedReadingConfig(
                preset = GuidedAssistPreset.fromLevel(preset),
                waqafLevel = WaqafLevel.fromLevel(waqaf),
                silentDimAlpha = dimAlpha,
                stopHarakahDimEnabled = stopDim,
                ghostVowelsEnabled = ghostVowels,
            )
        }

        val partB = combine(
            DataStoreManager.flow(KEY_CHUNK_GAP_DP),
            DataStoreManager.flow(KEY_CHUNK_BOXES),
            DataStoreManager.flow(KEY_GHUNNAH_ACCENT),
            DataStoreManager.flow(KEY_COLOR_VISION_MODE),
        ) { chunkGap, chunkBoxes, ghunnah, colorVisionKey ->
            listOf(chunkGap, chunkBoxes, ghunnah, colorVisionKey)
        }

        val partC = combine(
            DataStoreManager.flow(KEY_QALQALAH_DOT),
            DataStoreManager.flow(KEY_POINTER_FOCUS),
            DataStoreManager.flow(KEY_TRANSLITERATION_MODE),
            DataStoreManager.flow(KEY_TRANSLITERATION_STYLE),
            DataStoreManager.flow(KEY_TRANSLATION_MODE),
        ) { qalqalah, pointerFocus, translitKey, translitStyleKey, translKey ->
            listOf(qalqalah, pointerFocus, translitKey, translitStyleKey, translKey)
        }

        val partD = combine(
            DataStoreManager.flow(KEY_DIM_TANWIN_IDGHAM),
            DataStoreManager.flow(KEY_DIM_TANWIN_MAD_IWAD),
            DataStoreManager.flow(KEY_DIM_TANWIN_NUN_WIQAYAH),
            DataStoreManager.flow(KEY_BOLD_MADD6_WAVE),
            DataStoreManager.flow(KEY_DIM_IQLAB_SILENT_NUN),
        ) { tanwinIdgham, tanwinIwad, tanwinWiqayah, boldMadd6, dimIqlab ->
            listOf(tanwinIdgham, tanwinIwad, tanwinWiqayah, boldMadd6, dimIqlab)
        }

        val partE = combine(
            DataStoreManager.flow(KEY_DIM_LAFDZUL_JALALAH_ALIF),
            DataStoreManager.flow(KEY_LATIN_VERSE_NUMBERS),
            DataStoreManager.flow(KEY_DIM_TA_MARBUTAH_DOTS),
            DataStoreManager.flow(KEY_GHARIB_CUES),
            combine(
                DataStoreManager.flow(KEY_DIM_IDGHAM_KAMIL_NUN),
                DataStoreManager.flow(KEY_HIGHLIGHT_SAD_SIN_CUE),
                DataStoreManager.flow(KEY_HIGHLIGHT_GHARIB_MARKS),
            ) { idghamKamil, sadSin, gharibMarks ->
                Triple(idghamKamil, sadSin, gharibMarks)
            },
        ) { dimAllahAlif, latinVerseNumbers, dimTaMarbutahDots, showGharibCues, extra ->
            listOf(dimAllahAlif, latinVerseNumbers, dimTaMarbutahDots, showGharibCues, extra.first, extra.second, extra.third)
        }

        return combine(
            partA,
            partB,
            partC,
            partD,
            partE,
        ) { a, b, c, d, e ->
            a.copy(
                dimLafdzulJalalahAlif = e[0],
                useLatinVerseNumbers = e[1],
                dimTaMarbutahDots = e[2],
                showGharibCues = e[3],
                dimIdghamKamilNun = e[4],
                highlightSadSinCue = e[5],
                highlightGharibMarks = e[6],
                chunkGapDp = b[0] as Float,
                chunkBoxesEnabled = b[1] as Boolean,
                ghunnahAccentEnabled = b[2] as Boolean,
                colorVisionMode = GuidedColorVisionMode.fromKey(b[3] as String),
                dimTanwinIdgham = d[0],
                dimTanwinMadIwad = d[1],
                dimTanwinNunWiqayah = d[2],
                boldMadd6WaveEnabled = d[3],
                dimIqlabSilentNun = d[4],
                qalqalahDotEnabled = c[0] as Boolean,
                pointerFocusEnabled = c[1] as Boolean,
                transliterationMode = GuidedTransliterationMode.fromKey(c[2] as String),
                transliterationStyle = GuidedTransliterationStyle.fromKey(c[3] as String),
                translationMode = GuidedTranslationMode.fromKey(c[4] as String),
            )
        }
    }

    @Composable
    fun observeUseLatinVerseNumbers(): Boolean {
        return DataStoreManager.observe(KEY_LATIN_VERSE_NUMBERS)
    }

    @Composable
    fun observeChunkBoxesEnabled(): Boolean {
        return DataStoreManager.observe(KEY_CHUNK_BOXES)
    }

    @Composable
    fun observeConfig(): GuidedReadingConfig {
        return GuidedReadingConfig(
            preset = GuidedAssistPreset.fromLevel(DataStoreManager.observe(KEY_PRESET)),
            waqafLevel = WaqafLevel.fromLevel(DataStoreManager.observe(KEY_WAQAF_LEVEL)),
            silentDimAlpha = DataStoreManager.observe(KEY_SILENT_DIM_ALPHA),
            dimLafdzulJalalahAlif = DataStoreManager.observe(KEY_DIM_LAFDZUL_JALALAH_ALIF),
            stopHarakahDimEnabled = DataStoreManager.observe(KEY_STOP_HARAKAH_DIM),
            dimTaMarbutahDots = DataStoreManager.observe(KEY_DIM_TA_MARBUTAH_DOTS),
            dimTanwinIdgham = DataStoreManager.observe(KEY_DIM_TANWIN_IDGHAM),
            dimTanwinMadIwad = DataStoreManager.observe(KEY_DIM_TANWIN_MAD_IWAD),
            dimTanwinNunWiqayah = DataStoreManager.observe(KEY_DIM_TANWIN_NUN_WIQAYAH),
            dimIqlabSilentNun = DataStoreManager.observe(KEY_DIM_IQLAB_SILENT_NUN),
            dimIdghamKamilNun = DataStoreManager.observe(KEY_DIM_IDGHAM_KAMIL_NUN),
            highlightSadSinCue = DataStoreManager.observe(KEY_HIGHLIGHT_SAD_SIN_CUE),
            highlightGharibMarks = DataStoreManager.observe(KEY_HIGHLIGHT_GHARIB_MARKS),
            ghostVowelsEnabled = DataStoreManager.observe(KEY_GHOST_VOWELS),
            showGharibCues = DataStoreManager.observe(KEY_GHARIB_CUES),
            boldMadd6WaveEnabled = DataStoreManager.observe(KEY_BOLD_MADD6_WAVE),
            chunkGapDp = DataStoreManager.observe(KEY_CHUNK_GAP_DP),
            chunkBoxesEnabled = DataStoreManager.observe(KEY_CHUNK_BOXES),
            useLatinVerseNumbers = DataStoreManager.observe(KEY_LATIN_VERSE_NUMBERS),
            ghunnahAccentEnabled = DataStoreManager.observe(KEY_GHUNNAH_ACCENT),
            qalqalahDotEnabled = DataStoreManager.observe(KEY_QALQALAH_DOT),
            colorVisionMode = GuidedColorVisionMode.fromKey(
                DataStoreManager.observe(KEY_COLOR_VISION_MODE)
            ),
            pointerFocusEnabled = DataStoreManager.observe(KEY_POINTER_FOCUS),
            transliterationMode = GuidedTransliterationMode.fromKey(
                DataStoreManager.observe(KEY_TRANSLITERATION_MODE)
            ),
            transliterationStyle = GuidedTransliterationStyle.fromKey(
                DataStoreManager.observe(KEY_TRANSLITERATION_STYLE)
            ),
            translationMode = GuidedTranslationMode.fromKey(
                DataStoreManager.observe(KEY_TRANSLATION_MODE)
            ),
        )
    }
}
