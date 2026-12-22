package com.quranapp.android.reader.guided

import androidx.compose.runtime.Composable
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

object GuidedReadingPreferences {
    val KEY_PRESET = PrefKey(intPreferencesKey("guided.preset"), GuidedAssistPreset.EASY.level)
    val KEY_WAQAF_LEVEL = PrefKey(intPreferencesKey("guided.waqaf_level"), WaqafLevel.EASY.level)
    val KEY_SILENT_DIM_ALPHA = PrefKey(floatPreferencesKey("guided.silent_dim_alpha"), 0.18f)
    val KEY_DIM_LAFDZUL_JALALAH_ALIF = PrefKey(booleanPreferencesKey("guided.dim_lafdzul_jalalah_alif"), true)
    val KEY_STOP_HARAKAH_DIM = PrefKey(booleanPreferencesKey("guided.stop_harakah_dim"), true)
    val KEY_DIM_TANWIN_IDGHAM = PrefKey(booleanPreferencesKey("guided.dim_tanwin_idgham"), true)
    val KEY_DIM_TANWIN_MAD_IWAD = PrefKey(booleanPreferencesKey("guided.dim_tanwin_mad_iwad"), true)
    val KEY_DIM_TANWIN_NUN_WIQAYAH = PrefKey(booleanPreferencesKey("guided.dim_tanwin_nun_wiqayah"), true)
    val KEY_GHOST_VOWELS = PrefKey(booleanPreferencesKey("guided.ghost_vowels_v3"), true)
    val KEY_CUE_PHONETIC_LABELS = PrefKey(booleanPreferencesKey("guided.cue_phonetic_labels"), true)
    val KEY_BOLD_MADD6_WAVE = PrefKey(booleanPreferencesKey("guided.bold_madd6_wave"), true)
    val KEY_MADD_456 = PrefKey(booleanPreferencesKey("guided.madd_456_v2"), false)
    val KEY_MADD4_ONLY_NO_WAVE = PrefKey(booleanPreferencesKey("guided.madd4_only_no_wave"), false)
    val KEY_MADD_2 = PrefKey(booleanPreferencesKey("guided.madd_2_v2"), false)
    val KEY_CHUNK_GAP_DP = PrefKey(floatPreferencesKey("guided.chunk_gap_dp"), 16f)
    val KEY_CHUNK_BOXES = PrefKey(booleanPreferencesKey("guided.chunk_boxes"), true)
    val KEY_CONTINUOUS_FLOW = PrefKey(booleanPreferencesKey("guided.continuous_flow"), false)
    val KEY_LATIN_VERSE_NUMBERS = PrefKey(booleanPreferencesKey("guided.latin_verse_numbers"), false)
    val KEY_GHUNNAH_ACCENT = PrefKey(booleanPreferencesKey("guided.ghunnah_accent"), true)
    val KEY_QALQALAH_DOT = PrefKey(booleanPreferencesKey("guided.qalqalah_dot"), true)
    val KEY_POINTER_FOCUS = PrefKey(booleanPreferencesKey("guided.pointer_focus"), false)
    val KEY_TRANSLITERATION_MODE = PrefKey(
        stringPreferencesKey("guided.transliteration_mode"),
        GuidedTransliterationMode.ON_FOCUS.key,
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
    val KEY_PACER_SHOW_TRANSLIT = PrefKey(
        booleanPreferencesKey("guided.pacer_show_translit"),
        false,
    )
    val KEY_PACER_SHOW_TRANSLATION = PrefKey(
        booleanPreferencesKey("guided.pacer_show_translation"),
        false,
    )

    suspend fun applyPreset(preset: GuidedAssistPreset) {
        val cfg = GuidedReadingConfig.forPreset(preset)
        DataStoreManager.edit {
            this[KEY_PRESET.key] = cfg.preset.level
            this[KEY_WAQAF_LEVEL.key] = cfg.waqafLevel.level
            this[KEY_SILENT_DIM_ALPHA.key] = cfg.silentDimAlpha
            this[KEY_DIM_LAFDZUL_JALALAH_ALIF.key] = cfg.dimLafdzulJalalahAlif
            this[KEY_STOP_HARAKAH_DIM.key] = cfg.stopHarakahDimEnabled
            this[KEY_DIM_TANWIN_IDGHAM.key] = cfg.dimTanwinIdgham
            this[KEY_DIM_TANWIN_MAD_IWAD.key] = cfg.dimTanwinMadIwad
            this[KEY_DIM_TANWIN_NUN_WIQAYAH.key] = cfg.dimTanwinNunWiqayah
            this[KEY_GHOST_VOWELS.key] = cfg.ghostVowelsEnabled
            this[KEY_CUE_PHONETIC_LABELS.key] = cfg.showCuePhoneticLabels
            this[KEY_BOLD_MADD6_WAVE.key] = cfg.boldMadd6WaveEnabled
            this[KEY_MADD_456.key] = cfg.showMadd456
            this[KEY_MADD4_ONLY_NO_WAVE.key] = cfg.showMadd4OnlyWhenNoWave
            this[KEY_MADD_2.key] = cfg.showMadd2
            this[KEY_CHUNK_GAP_DP.key] = cfg.chunkGapDp
            this[KEY_CHUNK_BOXES.key] = cfg.chunkBoxesEnabled
            this[KEY_CONTINUOUS_FLOW.key] = cfg.continuousFlowEnabled
            this[KEY_GHUNNAH_ACCENT.key] = cfg.ghunnahAccentEnabled
            this[KEY_QALQALAH_DOT.key] = cfg.qalqalahDotEnabled
            this[KEY_POINTER_FOCUS.key] = cfg.pointerFocusEnabled
        }
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun getConfigSnapshot(): GuidedReadingConfig = configFlow().first()

    suspend fun applySyncedConfig(cfg: GuidedReadingConfig) {
        DataStoreManager.edit {
            this[KEY_PRESET.key] = cfg.preset.level
            this[KEY_WAQAF_LEVEL.key] = cfg.waqafLevel.level
            this[KEY_SILENT_DIM_ALPHA.key] = cfg.silentDimAlpha
            this[KEY_DIM_LAFDZUL_JALALAH_ALIF.key] = cfg.dimLafdzulJalalahAlif
            this[KEY_STOP_HARAKAH_DIM.key] = cfg.stopHarakahDimEnabled
            this[KEY_DIM_TANWIN_IDGHAM.key] = cfg.dimTanwinIdgham
            this[KEY_DIM_TANWIN_MAD_IWAD.key] = cfg.dimTanwinMadIwad
            this[KEY_DIM_TANWIN_NUN_WIQAYAH.key] = cfg.dimTanwinNunWiqayah
            this[KEY_GHOST_VOWELS.key] = cfg.ghostVowelsEnabled
            this[KEY_CUE_PHONETIC_LABELS.key] = cfg.showCuePhoneticLabels
            this[KEY_BOLD_MADD6_WAVE.key] = cfg.boldMadd6WaveEnabled
            this[KEY_MADD_456.key] = cfg.showMadd456
            this[KEY_MADD4_ONLY_NO_WAVE.key] = cfg.showMadd4OnlyWhenNoWave
            this[KEY_MADD_2.key] = cfg.showMadd2
            this[KEY_CHUNK_GAP_DP.key] = cfg.chunkGapDp
            this[KEY_CHUNK_BOXES.key] = cfg.chunkBoxesEnabled
            this[KEY_CONTINUOUS_FLOW.key] = cfg.continuousFlowEnabled
            this[KEY_LATIN_VERSE_NUMBERS.key] = cfg.useLatinVerseNumbers
            this[KEY_GHUNNAH_ACCENT.key] = cfg.ghunnahAccentEnabled
            this[KEY_QALQALAH_DOT.key] = cfg.qalqalahDotEnabled
            this[KEY_POINTER_FOCUS.key] = cfg.pointerFocusEnabled
            this[KEY_TRANSLITERATION_MODE.key] = cfg.transliterationMode.key
            this[KEY_TRANSLATION_MODE.key] = cfg.translationMode.key
        }
    }

    suspend fun setWaqafLevel(level: WaqafLevel) {
        DataStoreManager.write(KEY_WAQAF_LEVEL, level.level)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setSilentDimAlpha(alpha: Float) {
        DataStoreManager.write(KEY_SILENT_DIM_ALPHA, alpha.coerceIn(0.12f, 1.0f))
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setDimLafdzulJalalahAlif(enabled: Boolean) {
        DataStoreManager.write(KEY_DIM_LAFDZUL_JALALAH_ALIF, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setStopHarakahDim(enabled: Boolean) {
        DataStoreManager.write(KEY_STOP_HARAKAH_DIM, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setDimTanwinIdgham(enabled: Boolean) {
        DataStoreManager.write(KEY_DIM_TANWIN_IDGHAM, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setDimTanwinMadIwad(enabled: Boolean) {
        DataStoreManager.write(KEY_DIM_TANWIN_MAD_IWAD, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setDimTanwinNunWiqayah(enabled: Boolean) {
        DataStoreManager.write(KEY_DIM_TANWIN_NUN_WIQAYAH, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setShowCuePhoneticLabels(enabled: Boolean) {
        DataStoreManager.write(KEY_CUE_PHONETIC_LABELS, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setBoldMadd6WaveEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_BOLD_MADD6_WAVE, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setGhostVowels(enabled: Boolean) {
        DataStoreManager.write(KEY_GHOST_VOWELS, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setShowMadd456(enabled: Boolean) {
        DataStoreManager.write(KEY_MADD_456, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setShowMadd4OnlyWhenNoWave(enabled: Boolean) {
        DataStoreManager.write(KEY_MADD4_ONLY_NO_WAVE, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setShowMadd2(enabled: Boolean) {
        DataStoreManager.write(KEY_MADD_2, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setChunkBoxesEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_CHUNK_BOXES, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setContinuousFlowEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_CONTINUOUS_FLOW, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setUseLatinVerseNumbers(enabled: Boolean) {
        DataStoreManager.write(KEY_LATIN_VERSE_NUMBERS, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setGhunnahAccent(enabled: Boolean) {
        DataStoreManager.write(KEY_GHUNNAH_ACCENT, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setQalqalahDot(enabled: Boolean) {
        DataStoreManager.write(KEY_QALQALAH_DOT, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setPointerFocus(enabled: Boolean) {
        DataStoreManager.write(KEY_POINTER_FOCUS, enabled)
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setTransliterationMode(mode: GuidedTransliterationMode) {
        DataStoreManager.write(KEY_TRANSLITERATION_MODE, mode.key)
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
            DataStoreManager.flow(KEY_MADD_456),
            DataStoreManager.flow(KEY_MADD_2),
            DataStoreManager.flow(KEY_CHUNK_GAP_DP),
            DataStoreManager.flow(KEY_CHUNK_BOXES),
            DataStoreManager.flow(KEY_GHUNNAH_ACCENT),
        ) { madd456, madd2, chunkGap, chunkBoxes, ghunnah ->
            Triple(madd456 to madd2, chunkGap to chunkBoxes, ghunnah)
        }

        val partC = combine(
            DataStoreManager.flow(KEY_QALQALAH_DOT),
            DataStoreManager.flow(KEY_POINTER_FOCUS),
            DataStoreManager.flow(KEY_TRANSLITERATION_MODE),
            DataStoreManager.flow(KEY_TRANSLATION_MODE),
            DataStoreManager.flow(KEY_MADD4_ONLY_NO_WAVE),
        ) { qalqalah, pointerFocus, translitKey, translKey, madd4OnlyNoWave ->
            listOf(qalqalah, pointerFocus, translitKey, translKey, madd4OnlyNoWave)
        }

        val partD = combine(
            DataStoreManager.flow(KEY_CONTINUOUS_FLOW),
            DataStoreManager.flow(KEY_DIM_TANWIN_IDGHAM),
            DataStoreManager.flow(KEY_DIM_TANWIN_MAD_IWAD),
            DataStoreManager.flow(KEY_DIM_TANWIN_NUN_WIQAYAH),
            DataStoreManager.flow(KEY_BOLD_MADD6_WAVE),
        ) { continuousFlow, tanwinIdgham, tanwinIwad, tanwinWiqayah, boldMadd6 ->
            listOf(continuousFlow, tanwinIdgham, tanwinIwad, tanwinWiqayah, boldMadd6)
        }

        val partE = combine(
            DataStoreManager.flow(KEY_DIM_LAFDZUL_JALALAH_ALIF),
            DataStoreManager.flow(KEY_LATIN_VERSE_NUMBERS),
            DataStoreManager.flow(KEY_CUE_PHONETIC_LABELS),
        ) { dimAllahAlif, latinVerseNumbers, cuePhoneticLabels ->
            Triple(dimAllahAlif, latinVerseNumbers, cuePhoneticLabels)
        }

        return combine(
            partA,
            partB,
            partC,
            partD,
            partE,
        ) { a, (maddPair, chunkPair, ghunnah), c, d, (dimAllahAlif, latinVerseNumbers, cuePhoneticLabels) ->
            a.copy(
                dimLafdzulJalalahAlif = dimAllahAlif,
                useLatinVerseNumbers = latinVerseNumbers,
                showCuePhoneticLabels = cuePhoneticLabels,
                showMadd456 = maddPair.first,
                showMadd4OnlyWhenNoWave = c[4] as Boolean,
                showMadd2 = maddPair.second,
                chunkGapDp = chunkPair.first,
                chunkBoxesEnabled = chunkPair.second,
                continuousFlowEnabled = d[0] as Boolean,
                dimTanwinIdgham = d[1] as Boolean,
                dimTanwinMadIwad = d[2] as Boolean,
                dimTanwinNunWiqayah = d[3] as Boolean,
                boldMadd6WaveEnabled = d[4] as Boolean,
                ghunnahAccentEnabled = ghunnah,
                qalqalahDotEnabled = c[0] as Boolean,
                pointerFocusEnabled = c[1] as Boolean,
                transliterationMode = GuidedTransliterationMode.fromKey(c[2] as String),
                translationMode = GuidedTranslationMode.fromKey(c[3] as String),
            )
        }
    }

    @Composable
    fun observeUseLatinVerseNumbers(): Boolean {
        return DataStoreManager.observe(KEY_LATIN_VERSE_NUMBERS)
    }

    @Composable
    fun observeConfig(): GuidedReadingConfig {
        return GuidedReadingConfig(
            preset = GuidedAssistPreset.fromLevel(DataStoreManager.observe(KEY_PRESET)),
            waqafLevel = WaqafLevel.fromLevel(DataStoreManager.observe(KEY_WAQAF_LEVEL)),
            silentDimAlpha = DataStoreManager.observe(KEY_SILENT_DIM_ALPHA),
            dimLafdzulJalalahAlif = DataStoreManager.observe(KEY_DIM_LAFDZUL_JALALAH_ALIF),
            stopHarakahDimEnabled = DataStoreManager.observe(KEY_STOP_HARAKAH_DIM),
            dimTanwinIdgham = DataStoreManager.observe(KEY_DIM_TANWIN_IDGHAM),
            dimTanwinMadIwad = DataStoreManager.observe(KEY_DIM_TANWIN_MAD_IWAD),
            dimTanwinNunWiqayah = DataStoreManager.observe(KEY_DIM_TANWIN_NUN_WIQAYAH),
            ghostVowelsEnabled = DataStoreManager.observe(KEY_GHOST_VOWELS),
            showCuePhoneticLabels = DataStoreManager.observe(KEY_CUE_PHONETIC_LABELS),
            boldMadd6WaveEnabled = DataStoreManager.observe(KEY_BOLD_MADD6_WAVE),
            showMadd456 = DataStoreManager.observe(KEY_MADD_456),
            showMadd4OnlyWhenNoWave = DataStoreManager.observe(KEY_MADD4_ONLY_NO_WAVE),
            showMadd2 = DataStoreManager.observe(KEY_MADD_2),
            chunkGapDp = DataStoreManager.observe(KEY_CHUNK_GAP_DP),
            chunkBoxesEnabled = DataStoreManager.observe(KEY_CHUNK_BOXES),
            continuousFlowEnabled = DataStoreManager.observe(KEY_CONTINUOUS_FLOW),
            useLatinVerseNumbers = DataStoreManager.observe(KEY_LATIN_VERSE_NUMBERS),
            ghunnahAccentEnabled = DataStoreManager.observe(KEY_GHUNNAH_ACCENT),
            qalqalahDotEnabled = DataStoreManager.observe(KEY_QALQALAH_DOT),
            pointerFocusEnabled = DataStoreManager.observe(KEY_POINTER_FOCUS),
            transliterationMode = GuidedTransliterationMode.fromKey(
                DataStoreManager.observe(KEY_TRANSLITERATION_MODE)
            ),
            translationMode = GuidedTranslationMode.fromKey(
                DataStoreManager.observe(KEY_TRANSLATION_MODE)
            ),
        )
    }
}
