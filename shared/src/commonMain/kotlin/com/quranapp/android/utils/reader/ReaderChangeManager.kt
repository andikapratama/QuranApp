@file:Suppress("UNCHECKED_CAST")

package com.quranapp.android.utils.reader

import com.quranapp.android.preferences.DataStoreManager
import com.quranapp.android.preferences.ReaderPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

data class VerseModeConfig(
    val script: QuranScript,
    val translations: Set<String>,
    val arabicSize: Float,
    val translationSize: Float,
    val arabicEnabled: Boolean,
    val wbwId: String,
    val ligatureConfig: ArabicLigatureConfig,
)

data class MushafModeConfig(
    val script: QuranScript,
)

sealed interface ReaderObserveAction {
    data class BuildVerse(
        val cfg: VerseModeConfig
    ) : ReaderObserveAction

    data class SwitchMushaf(
        val cfg: MushafModeConfig
    ) : ReaderObserveAction
}

object ReaderChangeManager {

    fun verseModeFlow(): Flow<ReaderObserveAction> {
        return combine(
            scriptFlow(),
            translationSlugsFlow(),
            arabicSizeFlow(),
            translationSizeFlow(),
            arabicEnabledFlow(),
            wbwIdFlow(),
            ligatureConfigFlow(),
        ) { values ->
            ReaderObserveAction.BuildVerse(
                VerseModeConfig(
                    script = values[0] as QuranScript,
                    translations = values[1] as Set<String>,
                    arabicSize = values[2] as Float,
                    translationSize = values[3] as Float,
                    arabicEnabled = values[4] as Boolean,
                    wbwId = values[5] as String,
                    ligatureConfig = values[6] as ArabicLigatureConfig,
                )
            )
        }.distinctUntilChanged()
    }

    fun mushafModeFlow(): Flow<ReaderObserveAction> {
        return scriptFlow()
            .map {
                ReaderObserveAction.SwitchMushaf(
                    MushafModeConfig(it)
                )
            }
            .distinctUntilChanged()
    }

    private fun scriptFlow(): Flow<QuranScript> {
        return DataStoreManager.flowMultiple(
            ReaderPreferences.KEY_SCRIPT,
            ReaderPreferences.KEY_SCRIPT_VARIANT,
        ).map { prefs ->
            val script = QuranScriptUtils.validatePreferredScript(
                prefs.get(ReaderPreferences.KEY_SCRIPT)
            )

            val variant = prefs.get(ReaderPreferences.KEY_SCRIPT_VARIANT)

            QuranScript.fromRawValues(script, variant)
        }.distinctUntilChanged()
    }

    private fun translationSlugsFlow(): Flow<Set<String>> {
        return ReaderPreferences.translationsFlow()
            .distinctUntilChanged()
    }

    private fun arabicSizeFlow(): Flow<Float> {
        return DataStoreManager.flow(
            ReaderPreferences.KEY_TEXT_SIZE_MULT_ARABIC
        ).distinctUntilChanged()
    }

    private fun translationSizeFlow(): Flow<Float> {
        return DataStoreManager.flow(
            ReaderPreferences.KEY_TEXT_SIZE_MULT_TRANSL
        ).distinctUntilChanged()
    }

    private fun arabicEnabledFlow(): Flow<Boolean> {
        return DataStoreManager.flow(
            ReaderPreferences.KEY_ARABIC_TEXT_ENABLED
        ).distinctUntilChanged()
    }

    private fun wbwIdFlow(): Flow<String> {
        return DataStoreManager.flowMultiple(
            ReaderPreferences.KEY_WBW,
            ReaderPreferences.KEY_WBW_CONTENT_EPOCH,
        ).map {
            it.get(ReaderPreferences.KEY_WBW)
        }.distinctUntilChanged()
    }

    private fun ligatureConfigFlow(): Flow<ArabicLigatureConfig> {
        return ReaderPreferences.arabicLigatureConfigFlow()
            .distinctUntilChanged()
    }
}