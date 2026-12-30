package com.quranapp.android.preferences

import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.quranapp.android.platform.Platform
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.sync.CloudSyncPreferences
import com.quranapp.android.utils.miscellenous.DateUtils
import com.quranapp.android.utils.miscellenous.Keys
import com.quranapp.android.utils.reader.ArabicLigatureConfig
import com.quranapp.android.utils.reader.ArabicLigatureGroup
import com.quranapp.android.utils.reader.QuranScriptVariant
import com.quranapp.android.utils.reader.QuranScripts
import com.quranapp.android.utils.reader.ReaderTextSizeUtils
import com.quranapp.android.utils.reader.TranslUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

object ReaderPreferences {
    const val DEFAULT_TRANSLATION_SLUG = TranslUtils.TRANSL_SLUG_EN_SAHIH_INTERNATIONAL
    const val INDONESIAN_DEFAULT_TRANSLATION_SLUG = TranslUtils.TRANSL_SLUG_ID_KEMENAG
    private const val TRANSLITERATION_SLUG_PART = "transliteration"

    fun defaultTranslationSlug(): String {
        return if (runCatching { Platform.environment.isIndonesianRegion }.getOrDefault(false)) {
            INDONESIAN_DEFAULT_TRANSLATION_SLUG
        } else {
            DEFAULT_TRANSLATION_SLUG
        }
    }

    fun defaultTranslationSlugs(): Set<String> = hashSetOf(defaultTranslationSlug())

    val KEY_ARABIC_TEXT_ENABLED =
        PrefKey(booleanPreferencesKey(Keys.READER_KEY_ARABIC_TEXT_ENABLED), true)

    val KEY_KEEP_SCREEN_ON =
        PrefKey(booleanPreferencesKey(Keys.READER_KEY_KEEP_SCREEN_ON), true)

    val KEY_SHOW_JUZ_HIZB_DIVIDERS =
        PrefKey(booleanPreferencesKey("reader.show_juz_hizb_dividers"), true)

    val KEY_AUTO_SCROLL_SPEED =
        PrefKey(floatPreferencesKey(Keys.READER_KEY_AUTO_SCROLL_SPEED), 7f)

    val KEY_TEXT_SIZE_MULT_ARABIC =
        PrefKey(
            floatPreferencesKey(ReaderTextSizeUtils.KEY_TEXT_SIZE_MULT_ARABIC),
            ReaderTextSizeUtils.TEXT_SIZE_MULT_AR_DEFAULT,
        )

    val KEY_TEXT_SIZE_MULT_TRANSL =
        PrefKey(
            floatPreferencesKey(ReaderTextSizeUtils.KEY_TEXT_SIZE_MULT_TRANSL),
            ReaderTextSizeUtils.TEXT_SIZE_MULT_TRANSL_DEFAULT,
        )

    val KEY_TEXT_SIZE_MULT_TAFSIR =
        PrefKey(
            floatPreferencesKey(ReaderTextSizeUtils.KEY_TEXT_SIZE_MULT_TAFSIR),
            ReaderTextSizeUtils.TEXT_SIZE_MULT_TAFSIR_DEFAULT,
        )

    private val KEY_TRANSLATIONS_RAW = stringSetPreferencesKey("key.translations")

    val KEY_TRANSLATIONS: PrefKey<Set<String>>
        get() = PrefKey(
            KEY_TRANSLATIONS_RAW,
            defaultTranslationSlugs(),
        )

    val KEY_SCRIPT =
        PrefKey(stringPreferencesKey("key.script"), QuranScripts.DEFAULT)

    val KEY_SCRIPT_VARIANT = PrefKey(stringPreferencesKey("script_variant"), "")

    val KEY_READER_MODE =
        PrefKey(stringPreferencesKey(Keys.READER_KEY_READER_MODE), ReaderMode.Guided.value)

    val KEY_SHOW_MUSHAF_PAGE_MODE =
        PrefKey(booleanPreferencesKey("reader.show_mushaf_page_mode"), false)

    val KEY_READER_WIDE_SIDEBAR_OPEN =
        PrefKey(booleanPreferencesKey("reader.wide_sidebar_open"), true)

    val KEY_DISABLE_ARABIC_LIGATURES =
        PrefKey(booleanPreferencesKey("reader.disable_arabic_ligatures"), false)

    val KEY_ARABIC_LIGATURES_MASK =
        PrefKey(intPreferencesKey("reader.arabic_ligatures_mask"), ArabicLigatureConfig.MASK_UNSET)

    val KEY_TAFSIR =
        PrefKey(stringPreferencesKey("key.tafsir"), "")

    val KEY_TAFSIR_COLLAPSED_SECTIONS =
        PrefKey(stringSetPreferencesKey("reader.tafsir.collapsed_sections"), emptySet())

    val KEY_WBW =
        PrefKey(stringPreferencesKey("key.wbw"), "")

    val KEY_WBW_CONTENT_EPOCH =
        PrefKey(longPreferencesKey("reader.wbw.content_epoch"), 0L)

    val KEY_WBW_SHOW_TRANSLATION =
        PrefKey(booleanPreferencesKey("reader.wbw.show_translation"), false)

    val KEY_WBW_SHOW_TRANSLITERATION =
        PrefKey(booleanPreferencesKey("reader.wbw.show_transliteration"), false)

    val KEY_WBW_TOOLTIP_SHOW_TRANSLATION =
        PrefKey(booleanPreferencesKey("reader.wbw_tooltip.show_translation"), true)

    val KEY_WBW_TOOLTIP_SHOW_TRANSLITERATION =
        PrefKey(booleanPreferencesKey("reader.wbw_tooltip.show_transliteration"), true)

    val KEY_WBW_RECITATION =
        PrefKey(booleanPreferencesKey("reader.wbw.recitation"), true)

    val KEY_TEXT_SIZE_MULT_WBW =
        PrefKey(
            floatPreferencesKey(ReaderTextSizeUtils.KEY_TEXT_SIZE_MULT_WBW),
            ReaderTextSizeUtils.TEXT_SIZE_MULT_WBW_DEFAULT,
        )

    val KEY_LEGACY_MIGRATED =
        PrefKey(booleanPreferencesKey("reader.prefs.legacy_migrated_v1"), false)

    var onTafsirSelected: ((String) -> Unit)? = null

    suspend fun getArabicTextEnabled(): Boolean = true

    suspend fun setArabicTextEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_ARABIC_TEXT_ENABLED, true)
    }

    suspend fun getKeepScreenOn(): Boolean {
        return DataStoreManager.readFirst(KEY_KEEP_SCREEN_ON)
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        DataStoreManager.write(KEY_KEEP_SCREEN_ON, enabled)
    }

    suspend fun getShowJuzHizbDividers(): Boolean {
        return DataStoreManager.readFirst(KEY_SHOW_JUZ_HIZB_DIVIDERS)
    }

    suspend fun setShowJuzHizbDividers(enabled: Boolean) {
        DataStoreManager.write(KEY_SHOW_JUZ_HIZB_DIVIDERS, enabled)
    }

    suspend fun getAutoScrollSpeed(): Float {
        return DataStoreManager.readFirst(KEY_AUTO_SCROLL_SPEED)
    }

    suspend fun setAutoScrollSpeed(speed: Float) {
        DataStoreManager.write(KEY_AUTO_SCROLL_SPEED, speed)
    }

    suspend fun getArabicTextSizeMultiplier(): Float {
        return DataStoreManager.readFirst(KEY_TEXT_SIZE_MULT_ARABIC)
    }

    suspend fun setArabicTextSizeMultiplier(sizeMult: Float) {
        DataStoreManager.write(KEY_TEXT_SIZE_MULT_ARABIC, sizeMult)
    }

    suspend fun getTranslationTextSizeMultiplier(): Float {
        return DataStoreManager.readFirst(KEY_TEXT_SIZE_MULT_TRANSL)
    }

    suspend fun setTranslationTextSizeMultiplier(sizeMult: Float) {
        DataStoreManager.write(KEY_TEXT_SIZE_MULT_TRANSL, sizeMult)
    }

    suspend fun getTafsirTextSizeMultiplier(): Float {
        return DataStoreManager.readFirst(KEY_TEXT_SIZE_MULT_TAFSIR)
    }

    suspend fun setTafsirTextSizeMultiplier(sizeMult: Float) {
        DataStoreManager.write(KEY_TEXT_SIZE_MULT_TAFSIR, sizeMult)
    }

    suspend fun getTranslations(): Set<String> {
        return DataStoreManager.readFirst(KEY_TRANSLATIONS)
    }

    suspend fun primaryTranslationSlug(): String {
        val saved = getTranslations()
        return saved.firstOrNull { !it.contains(TRANSLITERATION_SLUG_PART) }
            ?: defaultTranslationSlug()
    }

    suspend fun setTranslations(translSlugsSet: Set<String>) {
        DataStoreManager.write(KEY_TRANSLATIONS, HashSet(translSlugsSet))
    }

    fun translationsFlow(): Flow<Set<String>> {
        return DataStoreManager.flow(KEY_TRANSLATIONS)
    }

    suspend fun getQuranScript(): String {
        return QuranScripts.coerce(DataStoreManager.readFirst(KEY_SCRIPT))
    }

    suspend fun setQuranScript(font: String?) {
        DataStoreManager.write(KEY_SCRIPT, font ?: QuranScripts.DEFAULT)
    }

    suspend fun setQuranScriptWithVariant(
        font: String?,
        variant: QuranScriptVariant?,
    ) {
        DataStoreManager.edit {
            this[KEY_SCRIPT.key] = font ?: QuranScripts.DEFAULT
            this[KEY_SCRIPT_VARIANT.key] = variant?.value ?: ""
        }
    }

    fun quranScriptFlow(): Flow<String> {
        return DataStoreManager.flow(KEY_SCRIPT).map { QuranScripts.coerce(it) }
    }

    suspend fun getQuranScriptVariant(): QuranScriptVariant? {
        return QuranScriptVariant.fromValue(DataStoreManager.readFirst(KEY_SCRIPT_VARIANT))
    }

    suspend fun setQuranScriptVariant(variant: QuranScriptVariant?) {
        DataStoreManager.write(KEY_SCRIPT_VARIANT, variant?.value ?: "")
    }

    fun quranScriptVariantFlow(): Flow<QuranScriptVariant?> {
        return DataStoreManager.flow(KEY_SCRIPT_VARIANT).map { QuranScriptVariant.fromValue(it) }
    }

    private fun coerceActiveReaderMode(mode: ReaderMode): ReaderMode =
        if (mode == ReaderMode.Reading) ReaderMode.Guided else mode

    suspend fun getReaderMode(): ReaderMode {
        return coerceActiveReaderMode(ReaderMode.fromValue(DataStoreManager.readFirst(KEY_READER_MODE)))
    }

    suspend fun setReaderMode(mode: ReaderMode) {
        DataStoreManager.write(KEY_READER_MODE, coerceActiveReaderMode(mode).value)
    }

    fun readerModeFlow(): Flow<ReaderMode> {
        return DataStoreManager.flow(KEY_READER_MODE).map { coerceActiveReaderMode(ReaderMode.fromValue(it)) }
    }

    suspend fun getShowMushafPageMode(): Boolean {
        return DataStoreManager.readFirst(KEY_SHOW_MUSHAF_PAGE_MODE)
    }

    suspend fun setShowMushafPageMode(enabled: Boolean) {
        DataStoreManager.write(KEY_SHOW_MUSHAF_PAGE_MODE, enabled)
        if (!enabled && getReaderMode() == ReaderMode.Reading) {
            setReaderMode(ReaderMode.Guided)
        }
    }

    suspend fun getArabicLigatureConfig(): ArabicLigatureConfig {
        val mask = DataStoreManager.readFirst(KEY_ARABIC_LIGATURES_MASK)
        val legacy = DataStoreManager.readFirst(KEY_DISABLE_ARABIC_LIGATURES)
        return ArabicLigatureConfig.resolve(mask, legacy)
    }

    suspend fun setArabicLigatureConfig(config: ArabicLigatureConfig) {
        DataStoreManager.edit {
            this[KEY_ARABIC_LIGATURES_MASK.key] = config.toMask()
            this[KEY_DISABLE_ARABIC_LIGATURES.key] = config.allUnstacked
        }
        CloudSyncPreferences.touchSettingsUpdatedAt(DateUtils.now().toEpochMilliseconds())
    }

    suspend fun setArabicLigatureGroup(group: ArabicLigatureGroup, unstacked: Boolean) {
        val updated = getArabicLigatureConfig().withGroup(group, unstacked)
        setArabicLigatureConfig(updated)
    }

    fun arabicLigatureConfigFlow(): Flow<ArabicLigatureConfig> {
        return combine(
            DataStoreManager.flow(KEY_ARABIC_LIGATURES_MASK),
            DataStoreManager.flow(KEY_DISABLE_ARABIC_LIGATURES),
        ) { mask, legacy ->
            ArabicLigatureConfig.resolve(mask, legacy)
        }
    }

    suspend fun getDisableArabicLigatures(): Boolean {
        return getArabicLigatureConfig().allUnstacked
    }

    suspend fun setDisableArabicLigatures(disabled: Boolean) {
        setArabicLigatureConfig(
            if (disabled) ArabicLigatureConfig.ALL_UNSTACKED else ArabicLigatureConfig.TRADITIONAL,
        )
    }

    fun disableArabicLigaturesFlow(): Flow<Boolean> {
        return DataStoreManager.flow(KEY_DISABLE_ARABIC_LIGATURES)
    }

    suspend fun getTafsirId(): String? {
        val s = DataStoreManager.readFirst(KEY_TAFSIR)
        return s.ifEmpty { null }
    }

    suspend fun setTafsirId(tafsirKey: String) {
        DataStoreManager.write(KEY_TAFSIR, tafsirKey)
        onTafsirSelected?.invoke(tafsirKey)
    }

    fun tafsirIdFlow(): Flow<String> {
        return DataStoreManager.flow(KEY_TAFSIR)
    }

    suspend fun getWbwId(): String? {
        return DataStoreManager.readFirst(KEY_WBW).takeIf { it.isNotEmpty() }
    }

    suspend fun setWbwId(id: String) {
        DataStoreManager.write(KEY_WBW, id)
    }

    fun wbwIdFlow(): Flow<String> {
        return DataStoreManager.flow(KEY_WBW)
    }

    suspend fun getWbwContentEpoch(): Long {
        return DataStoreManager.readFirst(KEY_WBW_CONTENT_EPOCH)
    }

    suspend fun bumpWbwContentEpoch() {
        val next = DataStoreManager.readFirst(KEY_WBW_CONTENT_EPOCH) + 1L
        DataStoreManager.write(KEY_WBW_CONTENT_EPOCH, next)
    }

    suspend fun getWbwShowTranslation(): Boolean {
        return DataStoreManager.readFirst(KEY_WBW_SHOW_TRANSLATION)
    }

    suspend fun setWbwShowTranslation(show: Boolean) {
        DataStoreManager.write(KEY_WBW_SHOW_TRANSLATION, show)
    }

    fun wbwShowTranslationFlow(): Flow<Boolean> {
        return DataStoreManager.flow(KEY_WBW_SHOW_TRANSLATION)
    }

    suspend fun getWbwShowTransliteration(): Boolean {
        return DataStoreManager.readFirst(KEY_WBW_SHOW_TRANSLITERATION)
    }

    suspend fun setWbwShowTransliteration(show: Boolean) {
        DataStoreManager.write(KEY_WBW_SHOW_TRANSLITERATION, show)
    }

    fun wbwShowTransliterationFlow(): Flow<Boolean> {
        return DataStoreManager.flow(KEY_WBW_SHOW_TRANSLITERATION)
    }

    suspend fun getWbwTooltipShowTranslation(): Boolean {
        return DataStoreManager.readFirst(KEY_WBW_TOOLTIP_SHOW_TRANSLATION)
    }

    suspend fun setWbwTooltipShowTranslation(show: Boolean) {
        DataStoreManager.write(KEY_WBW_TOOLTIP_SHOW_TRANSLATION, show)
    }

    suspend fun getWbwTooltipShowTransliteration(): Boolean {
        return DataStoreManager.readFirst(KEY_WBW_TOOLTIP_SHOW_TRANSLITERATION)
    }

    suspend fun setWbwTooltipShowTransliteration(show: Boolean) {
        DataStoreManager.write(KEY_WBW_TOOLTIP_SHOW_TRANSLITERATION, show)
    }

    suspend fun getWbwRecitationEnabled(): Boolean {
        return DataStoreManager.readFirst(KEY_WBW_RECITATION)
    }

    suspend fun setWbwRecitationEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_WBW_RECITATION, enabled)
    }

    fun wbwRecitationEnabledFlow(): Flow<Boolean> {
        return DataStoreManager.flow(KEY_WBW_RECITATION)
    }

    suspend fun getWbwTextSizeMultiplier(): Float {
        return DataStoreManager.readFirst(KEY_TEXT_SIZE_MULT_WBW)
    }

    suspend fun setWbwTextSizeMultiplier(sizeMult: Float) {
        DataStoreManager.write(KEY_TEXT_SIZE_MULT_WBW, sizeMult)
    }

    fun wbwTextSizeMultiplierFlow(): Flow<Float> {
        return DataStoreManager.flow(KEY_TEXT_SIZE_MULT_WBW)
    }

    @Composable
    fun observeArabicTextEnabled(): Boolean = true

    @Composable
    fun observeKeepScreenOn(): Boolean {
        return DataStoreManager.observe(KEY_KEEP_SCREEN_ON)
    }

    @Composable
    fun observeShowJuzHizbDividers(): Boolean {
        return DataStoreManager.observe(KEY_SHOW_JUZ_HIZB_DIVIDERS)
    }

    @Composable
    fun observeAutoScrollSpeed(): Float {
        return DataStoreManager.observe(KEY_AUTO_SCROLL_SPEED)
    }

    @Composable
    fun observeArabicTextSizeMultiplier(): Float {
        return DataStoreManager.observe(KEY_TEXT_SIZE_MULT_ARABIC)
    }

    @Composable
    fun observeTranlationTextSizeMultiplier(): Float {
        return DataStoreManager.observe(KEY_TEXT_SIZE_MULT_TRANSL)
    }

    @Composable
    fun observeTafsirTextSizeMultiplier(): Float {
        return DataStoreManager.observe(KEY_TEXT_SIZE_MULT_TAFSIR)
    }

    @Composable
    fun observePrimaryTranslationSlug(): String {
        val saved = observeTranslations()
        return saved.firstOrNull { !it.contains(TRANSLITERATION_SLUG_PART) }
            ?: defaultTranslationSlug()
    }

    @Composable
    fun observeTranslations(): Set<String> {
        return DataStoreManager.observe(KEY_TRANSLATIONS)
    }

    @Composable
    fun observeQuranScript(): String {
        return QuranScripts.coerce(DataStoreManager.observe(KEY_SCRIPT))
    }

    @Composable
    fun observeQuranScriptVariant(): QuranScriptVariant? {
        val value = DataStoreManager.observe(KEY_SCRIPT_VARIANT)
        return QuranScriptVariant.fromValue(value)
    }

    @Composable
    fun observeReaderMode(): ReaderMode {
        return coerceActiveReaderMode(DataStoreManager.observe(KEY_READER_MODE).let { ReaderMode.fromValue(it) })
    }

    @Composable
    fun observeShowMushafPageMode(): Boolean {
        return DataStoreManager.observe(KEY_SHOW_MUSHAF_PAGE_MODE)
    }

    @Composable
    fun observeArabicLigatureConfig(): ArabicLigatureConfig {
        val mask = DataStoreManager.observe(KEY_ARABIC_LIGATURES_MASK)
        val legacy = DataStoreManager.observe(KEY_DISABLE_ARABIC_LIGATURES)
        return ArabicLigatureConfig.resolve(mask, legacy)
    }

    @Composable
    fun observeDisableArabicLigatures(): Boolean {
        return observeArabicLigatureConfig().allUnstacked
    }

    @Composable
    fun observeTafsirId(): String? {
        val raw = DataStoreManager.observe(KEY_TAFSIR)
        return raw.ifEmpty { null }
    }

    @Composable
    fun observeTafsirCollapsedSections(): Set<String> {
        return DataStoreManager.observe(KEY_TAFSIR_COLLAPSED_SECTIONS)
    }

    suspend fun toggleTafsirSectionCollapsed(sectionKey: String) {
        val current = DataStoreManager.readFirst(KEY_TAFSIR_COLLAPSED_SECTIONS)
        val updated = if (sectionKey in current) current - sectionKey else current + sectionKey
        DataStoreManager.write(KEY_TAFSIR_COLLAPSED_SECTIONS, updated)
    }

    @Composable
    fun observeWbwId(): String {
        return DataStoreManager.observe(KEY_WBW)
    }

    @Composable
    fun observeWbwShowTranslation(): Boolean {
        return DataStoreManager.observe(KEY_WBW_SHOW_TRANSLATION)
    }

    @Composable
    fun observeWbwShowTransliteration(): Boolean {
        return DataStoreManager.observe(KEY_WBW_SHOW_TRANSLITERATION)
    }

    @Composable
    fun observeWbwTooltipShowTranslation(): Boolean {
        return DataStoreManager.observe(KEY_WBW_TOOLTIP_SHOW_TRANSLATION)
    }

    @Composable
    fun observeWbwTooltipShowTransliteration(): Boolean {
        return DataStoreManager.observe(KEY_WBW_TOOLTIP_SHOW_TRANSLITERATION)
    }

    @Composable
    fun observeWbwRecitationEnabled(): Boolean {
        return DataStoreManager.observe(KEY_WBW_RECITATION)
    }

    @Composable
    fun observeWbwTextSizeMultiplier(): Float {
        return DataStoreManager.observe(KEY_TEXT_SIZE_MULT_WBW)
    }

    @Composable
    fun observeWideSidebarOpen(): Boolean {
        return DataStoreManager.observe(KEY_READER_WIDE_SIDEBAR_OPEN)
    }

    suspend fun setWideSidebarOpen(open: Boolean) {
        DataStoreManager.write(KEY_READER_WIDE_SIDEBAR_OPEN, open)
    }
}
