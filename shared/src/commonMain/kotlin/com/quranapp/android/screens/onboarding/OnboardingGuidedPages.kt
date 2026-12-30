package com.quranapp.android.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.common.MissingResourceBanner
import com.quranapp.android.components.reader.guided.GuidedBeatPacerOverlayCanvas
import com.quranapp.android.components.reader.guided.GuidedChunkAudioPlayer
import com.quranapp.android.components.reader.guided.GuidedWordCell
import com.quranapp.android.components.reader.guided.LegendAudioSample
import com.quranapp.android.components.reader.guided.LegendAudioSamples
import com.quranapp.android.components.reader.guided.LiveGuidedWordsPreview
import com.quranapp.android.components.reader.guided.LocalPacerAnchorRegistry
import com.quranapp.android.components.reader.guided.PacerAnchorRegistry
import com.quranapp.android.components.reader.guided.WaqafDividerCue
import com.quranapp.android.components.reader.guided.pacerBeatColor
import com.quranapp.android.components.reader.guided.pacerStepLabel
import com.quranapp.android.components.reader.guided.resolveWordIndicesForSample
import com.quranapp.android.components.settings.SimpleLettersSheet
import com.quranapp.android.components.settings.ligatureConfigStatusLabel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_check_circle
import com.quranapp.android.generated.resources.dr_icon_download
import com.quranapp.android.generated.resources.guided_audio_unavailable_short
import com.quranapp.android.generated.resources.guided_pacer_pause
import com.quranapp.android.generated.resources.guided_pacer_play
import com.quranapp.android.generated.resources.guided_preset_easy_label
import com.quranapp.android.generated.resources.guided_preset_easy_summary
import com.quranapp.android.generated.resources.guided_preset_intermediate_label
import com.quranapp.android.generated.resources.guided_preset_intermediate_summary
import com.quranapp.android.generated.resources.guided_preset_standard_label
import com.quranapp.android.generated.resources.guided_preset_standard_summary
import com.quranapp.android.generated.resources.guided_translit_style_indonesian
import com.quranapp.android.generated.resources.guided_translit_style_international
import com.quranapp.android.generated.resources.guided_translit_style_label
import com.quranapp.android.generated.resources.ic_book_open_text
import com.quranapp.android.generated.resources.ic_bookmark
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.generated.resources.icon_playback_speed
import com.quranapp.android.generated.resources.onboard_chunks_demo_caption
import com.quranapp.android.generated.resources.onboard_chunks_how_boxes
import com.quranapp.android.generated.resources.onboard_chunks_how_longpress
import com.quranapp.android.generated.resources.onboard_chunks_how_tap
import com.quranapp.android.generated.resources.onboard_chunks_how_title
import com.quranapp.android.generated.resources.onboard_chunks_mode_guided
import com.quranapp.android.generated.resources.onboard_chunks_mode_standard
import com.quranapp.android.generated.resources.onboard_chunks_tap_prompt
import com.quranapp.android.generated.resources.onboard_chunks_why_body
import com.quranapp.android.generated.resources.onboard_chunks_why_title
import com.quranapp.android.generated.resources.onboard_cues_colorblind_note
import com.quranapp.android.generated.resources.onboard_cues_colors_title
import com.quranapp.android.generated.resources.onboard_cues_dim_allah_desc
import com.quranapp.android.generated.resources.onboard_cues_dim_ta_desc
import com.quranapp.android.generated.resources.onboard_cues_dim_title
import com.quranapp.android.generated.resources.onboard_cues_flow_desc
import com.quranapp.android.generated.resources.onboard_cues_flow_label
import com.quranapp.android.generated.resources.onboard_cues_ghunnah_desc
import com.quranapp.android.generated.resources.onboard_cues_ghunnah_label
import com.quranapp.android.generated.resources.onboard_cues_madd6_desc
import com.quranapp.android.generated.resources.onboard_cues_madd6_label
import com.quranapp.android.generated.resources.onboard_cues_pause_desc
import com.quranapp.android.generated.resources.onboard_cues_pause_label
import com.quranapp.android.generated.resources.onboard_cues_qalqalah_desc
import com.quranapp.android.generated.resources.onboard_cues_qalqalah_label
import com.quranapp.android.generated.resources.onboard_cues_tap_listen
import com.quranapp.android.generated.resources.onboard_cues_toggle_guided
import com.quranapp.android.generated.resources.onboard_cues_toggle_plain
import com.quranapp.android.generated.resources.onboard_setup_footer_note
import com.quranapp.android.generated.resources.onboard_setup_preset_title
import com.quranapp.android.generated.resources.onboard_setup_recommended
import com.quranapp.android.generated.resources.onboard_setup_simple_letters_customize
import com.quranapp.android.generated.resources.onboard_setup_simple_letters_desc
import com.quranapp.android.generated.resources.onboard_setup_simple_letters_simple
import com.quranapp.android.generated.resources.onboard_setup_simple_letters_title
import com.quranapp.android.generated.resources.onboard_setup_simple_letters_traditional
import com.quranapp.android.generated.resources.onboard_tools_bookmarks_desc
import com.quranapp.android.generated.resources.onboard_tools_bookmarks_title
import com.quranapp.android.generated.resources.onboard_tools_modes_desc
import com.quranapp.android.generated.resources.onboard_tools_modes_title
import com.quranapp.android.generated.resources.onboard_tools_pacer_desc
import com.quranapp.android.generated.resources.onboard_tools_pacer_title
import com.quranapp.android.generated.resources.onboard_tools_pacer_verse_ref
import com.quranapp.android.generated.resources.onboard_welcome_hafs_body
import com.quranapp.android.generated.resources.onboard_welcome_hafs_title
import com.quranapp.android.generated.resources.onboard_welcome_lang_title
import com.quranapp.android.generated.resources.onboard_welcome_theme_title
import com.quranapp.android.generated.resources.remedy_download_audio
import com.quranapp.android.generated.resources.strLabelRetry
import com.quranapp.android.generated.resources.strLabelSystemDefault
import com.quranapp.android.generated.resources.strLabelThemeDark
import com.quranapp.android.generated.resources.strLabelThemeLight
import com.quranapp.android.locale.LOCALE_DEFAULT
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.locale.appLanguageOptions
import com.quranapp.android.locale.appLocaleForLanguageChange
import com.quranapp.android.locale.languageCodeOf
import com.quranapp.android.locale.numeralSystemsForLanguage
import com.quranapp.android.locale.setAppLocale
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.platform.AppThemeMode
import com.quranapp.android.platform.Platform
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedBeatPacer
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.reader.guided.GuidedTransliterationStyle
import com.quranapp.android.reader.guided.MsiQuranRepository
import com.quranapp.android.reader.guided.PacerBeatKind
import com.quranapp.android.reader.guided.PacerTempoPreset
import com.quranapp.android.reader.guided.WaqafDisplayStyle
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.observeThemeMode
import com.quranapp.android.utils.reader.ArabicLigatureConfig
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import com.quranapp.android.utils.reader.buildTranslationAnnotatedString
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
private fun rememberOnboardingArabicStyle(
    fontSizeSp: Float = 28f,
    fontFeatureSettingsOverride: String? = null,
): TextStyle {
    val lpmqFont = com.quranapp.android.theme.rememberLpmqFontFamily()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val features = fontFeatureSettingsOverride ?: remember(ligatureConfig) {
        arabicFontFeatureSettings(ligatureConfig)
    }
    return remember(lpmqFont, fontSizeSp, features) {
        TextStyle(
            fontFamily = lpmqFont,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.92f).sp,
            textAlign = TextAlign.Center,
            fontFeatureSettings = features,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
        )
    }
}

@Composable
private fun onboardingCardColor(isDark: Boolean): Color =
    if (isDark) colorScheme.surfaceContainerLow else Color.White

@Composable
private fun onboardingNestedSurfaceColor(isDark: Boolean): Color =
    if (isDark) colorScheme.surfaceVariant.alpha(0.42f) else Color(0xFFF6F6F4)

// ─────────────────────────────────────────────────────────────────────────────
// Page 0: Welcome, Language & Theme
// ─────────────────────────────────────────────────────────────────────────────

@Composable
internal fun OnboardingWelcomePage() {
    val scope = rememberCoroutineScope()
    val appLocale = LocalAppLocale.current
    val isDark = ThemeUtils.observeDarkTheme()
    val themeMode = ThemeUtils.observeThemeMode()
    val systemDefaultLabel = stringResource(Res.string.strLabelSystemDefault)

    val quickLangOptions = remember {
        listOf(
            appLanguageOptions.firstOrNull { it.systemDefault },
            appLanguageOptions.firstOrNull { it.tag == "en" },
            appLanguageOptions.firstOrNull { it.tag == "in" || it.tag == "id" },
        ).filterNotNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hafs & MSI identity card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.onboard_welcome_hafs_title),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.primary,
                )
                Text(
                    text = stringResource(Res.string.onboard_welcome_hafs_body),
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }

        // Quick Language Picker
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.onboard_welcome_lang_title),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    quickLangOptions.forEach { option ->
                        val selected = option.tag == appLocale.storedTag
                        val label = if (option.systemDefault) systemDefaultLabel else option.nativeName
                        OnboardingChoicePill(
                            label = label,
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    val langCode = if (option.tag == LOCALE_DEFAULT) "" else languageCodeOf(option.tag)
                                    val defaultNumeral = numeralSystemsForLanguage(langCode).firstOrNull()?.first
                                    val applied = appLocaleForLanguageChange(option.tag, defaultNumeral)
                                    scope.launch { setAppLocale(applied) }
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Quick Theme Picker
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.onboard_welcome_theme_title),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        AppThemeMode.System to stringResource(Res.string.strLabelSystemDefault),
                        AppThemeMode.Light to stringResource(Res.string.strLabelThemeLight),
                        AppThemeMode.Dark to stringResource(Res.string.strLabelThemeDark),
                    ).forEach { (mode, label) ->
                        OnboardingChoicePill(
                            label = label,
                            selected = themeMode == mode,
                            onClick = {
                                scope.launch {
                                    ThemeUtils.setThemeMode(mode)
                                    ThemeUtils.applyNightMode(mode)
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Page 1: Phonetic Chunks — WHY & HOW (Interactive Live Demo)
// ─────────────────────────────────────────────────────────────────────────────

private data class ChunkDemoExplanation(
    val translitId: String,
    val translitEn: String,
    val whyEn: String,
    val whyId: String,
)

private val BAQARAH_2_2_MSI = "ذٰلِكَ الْكِتٰبُ لَا رَيْبَ ۛ فِيْهِ ۛ هُدًى لِّلْمُتَّقِيْنَ"

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun OnboardingChunksPage() {
    val isDark = ThemeUtils.observeDarkTheme()
    val appLocale = LocalAppLocale.current
    val isIndonesian = remember(appLocale) {
        appLocale.language.equals("id", ignoreCase = true) ||
            appLocale.language.equals("in", ignoreCase = true)
    }
    val guidedConfig = GuidedReadingPreferences.observeConfig()
    val useIdTranslit = guidedConfig.transliterationStyle == GuidedTransliterationStyle.INDONESIAN

    var showChunksMode by rememberSaveable { mutableStateOf(true) }
    val easyConfig = remember(guidedConfig.colorVisionMode) {
        GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY).copy(
            colorVisionMode = guidedConfig.colorVisionMode,
        )
    }
    val standardConfig = remember {
        GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD)
    }
    val analyzedEasy = remember(easyConfig) {
        GuidedReadingEngine.analyzeAyah(2, 2, BAQARAH_2_2_MSI, easyConfig)
    }
    val analyzedStd = remember(standardConfig) {
        GuidedReadingEngine.analyzeAyah(2, 2, BAQARAH_2_2_MSI, standardConfig)
    }
    var selectedChunkIdx by rememberSaveable {
        mutableIntStateOf((analyzedEasy.chunks.lastIndex).coerceAtLeast(0))
    }

    val arabicStyle = rememberOnboardingArabicStyle(fontSizeSp = 27f)

    // Pre-written crystal-clear explanations matched to Al-Baqarah 2:2's actual chunks
    val chunkNotes = remember(analyzedEasy.chunks.size) {
        analyzedEasy.chunks.map { chunk ->
            val joined = chunk.words.joinToString(" ") { it.displayText }
            when {
                joined.contains("ذٰلِكَ") -> ChunkDemoExplanation(
                    translitId = "żālikal-kitābu",
                    translitEn = "dhālikal-kitābu",
                    whyEn = "Read these two words together as one sound (“dhālikal-kitābu”) — the faded letter connects them, so don’t stop in the middle.",
                    whyId = "Baca dua kata ini menyambung jadi satu bunyi (“żālikal-kitābu”) — huruf yang redup menyambungkannya, jadi jangan berhenti di tengahnya.",
                )
                joined.contains("هُدًى") -> ChunkDemoExplanation(
                    translitId = "hudal lil-muttaqīn",
                    translitEn = "hudal lil-muttaqīn",
                    whyEn = "The ending of the first word blends smoothly into the “l” of the next — read them together as “hudal lil-muttaqīn”.",
                    whyId = "Akhiran kata pertama langsung melebur ke bunyi “l” di kata berikutnya — baca menyatu sebagai “hudal lil-muttaqīn”.",
                )
                joined.contains("فِيْهِ") -> ChunkDemoExplanation(
                    translitId = "fīh",
                    translitEn = "fīh",
                    whyEn = "A natural breathing spot — the paired dots mean you may pause at either this spot or the earlier one, not both.",
                    whyId = "Titik jeda alami — tanda titik tiga berpasangan berarti Anda boleh berhenti di sini atau di tanda sebelumnya, pilih salah satu.",
                )
                joined.contains("رَيْبَ") -> ChunkDemoExplanation(
                    translitId = "raiba",
                    translitEn = "rayba",
                    whyEn = "A safe spot to pause and take a breath without breaking the flow of the verse.",
                    whyId = "Titik aman untuk berhenti dan mengambil napas tanpa memutus alur ayat.",
                )
                else -> ChunkDemoExplanation(
                    translitId = "lā",
                    translitEn = "lā",
                    whyEn = "A single short word that flows cleanly into the word after it.",
                    whyId = "Satu kata singkat yang mengalir halus ke kata berikutnya.",
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // WHY box
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(Res.string.onboard_chunks_why_title),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.primary,
                )
                Text(
                    text = stringResource(Res.string.onboard_chunks_why_body),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }

        // Interactive LIVE Sandbox
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isDark) colorScheme.surfaceContainerLow else Color.White,
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.75f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Mode toggle: Standard Mushaf vs Phonetic Chunks
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OnboardingChoicePill(
                        label = stringResource(Res.string.onboard_chunks_mode_standard),
                        selected = !showChunksMode,
                        onClick = { showChunksMode = false },
                        modifier = Modifier.weight(1f),
                    )
                    OnboardingChoicePill(
                        label = stringResource(Res.string.onboard_chunks_mode_guided),
                        selected = showChunksMode,
                        onClick = { showChunksMode = true },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Live Arabic Verse Preview (Al-Baqarah 2:2)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    if (!showChunksMode) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(onboardingCardColor(isDark), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            analyzedStd.chunks.flatMap { it.words }.forEach { word ->
                                GuidedWordCell(
                                    word = word,
                                    config = standardConfig,
                                    arabicTextStyle = arabicStyle,
                                    isDark = isDark,
                                )
                            }
                        }
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            analyzedEasy.chunks.forEachIndexed { idx, chunk ->
                                val isSelected = idx == selectedChunkIdx
                                val pillBg = when {
                                    isSelected -> if (isDark) Color(0xFF2B2926) else Color(0xFFF3EFE6)
                                    else -> onboardingCardColor(isDark)
                                }
                                val pillBorderColor = if (isSelected) {
                                    colorScheme.primary
                                } else {
                                    colorScheme.outlineVariant.alpha(0.55f)
                                }
                                val pillShape = RoundedCornerShape(12.dp)
                                Row(
                                    modifier = Modifier
                                        .background(pillBg, pillShape)
                                        .border(if (isSelected) 1.5.dp else 1.dp, pillBorderColor, pillShape)
                                        .clickable { selectedChunkIdx = idx }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    chunk.words.forEach { word ->
                                        GuidedWordCell(
                                            word = word,
                                            config = easyConfig,
                                            arabicTextStyle = arabicStyle,
                                            isDark = isDark,
                                            isInFocusedChunk = isSelected,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Live explanation card for tapped chunk
                AnimatedContent(
                    targetState = if (showChunksMode) selectedChunkIdx else -1,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "chunkDemoExplain",
                ) { idx ->
                    if (idx < 0) {
                        Text(
                            text = stringResource(Res.string.onboard_chunks_demo_caption),
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        val note = chunkNotes.getOrNull(idx)
                        if (note != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = onboardingCardColor(isDark),
                                border = BorderStroke(1.dp, colorScheme.primary.alpha(0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (useIdTranslit) note.translitId else note.translitEn,
                                            style = typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colorScheme.onSurface,
                                        )
                                        Text(
                                            text = stringResource(Res.string.onboard_chunks_tap_prompt),
                                            style = typography.labelSmall,
                                            color = colorScheme.primary,
                                        )
                                    }
                                    Text(
                                        text = if (isIndonesian) note.whyId else note.whyEn,
                                        style = typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // HOW to use chunks (3 concise bullets)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.onboard_chunks_how_title),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                OnboardingBulletRow("1", stringResource(Res.string.onboard_chunks_how_tap))
                OnboardingBulletRow("2", stringResource(Res.string.onboard_chunks_how_longpress))
                OnboardingBulletRow("3", stringResource(Res.string.onboard_chunks_how_boxes))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Page 2: Visual Cues & 1-Color = 1-Meaning (with Playable Qari Audio)
// ─────────────────────────────────────────────────────────────────────────────

private object OnboardingCueSamples {
    val GHUNNAH = LegendAudioSample("onboard_ghunnah", 2, 3, "وَمِمَّا")
    val QALQALAH = LegendAudioSample("onboard_qalqalah", 2, 3, "رَزَقْنٰهُمْ")
    val MADD6 = LegendAudioSample("onboard_madd6", 1, 7, "الضَّاۤلِّيْنَ")
    val STOP_PAUSE = LegendAudioSamples.STOP_PAUSE
    val STOP_FLOW = LegendAudioSamples.STOP_FLOW
}

@Composable
internal fun OnboardingVisualCuesPage(
    isCurrentPage: Boolean,
) {
    val scope = rememberCoroutineScope()
    val isDark = ThemeUtils.observeDarkTheme()
    val guidedConfig = GuidedReadingPreferences.observeConfig()
    val palette = guidedConfig.colorVisionMode.palette(isDark)
    val qalqalahColor = Color(palette.qalqalahArgb)
    val colors = colorScheme

    var guidedOn by rememberSaveable { mutableStateOf(true) }
    val previewConfig = remember(guidedOn, guidedConfig.colorVisionMode) {
        if (guidedOn) {
            GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY).copy(
                colorVisionMode = guidedConfig.colorVisionMode,
            )
        } else {
            GuidedReadingConfig.forPreset(GuidedAssistPreset.STANDARD)
        }
    }
    val arabicStyle = rememberOnboardingArabicStyle(fontSizeSp = 26f)

    val sampleAudioPlayer = remember { GuidedChunkAudioPlayer() }
    var audioErrorVisible by remember { mutableStateOf(false) }
    var lastFailedSample by remember { mutableStateOf<LegendAudioSample?>(null) }

    DisposableEffect(sampleAudioPlayer) {
        onDispose { sampleAudioPlayer.release() }
    }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) {
            sampleAudioPlayer.stop()
        }
    }

    val playSample: (LegendAudioSample) -> Unit = { sample ->
        audioErrorVisible = false
        lastFailedSample = null
        val isSameActive = sampleAudioPlayer.activeChunkId == sample.id &&
            (sampleAudioPlayer.isPlaying || sampleAudioPlayer.isLoading)
        if (isSameActive) {
            sampleAudioPlayer.stop()
        } else {
            val mainController = Platform.audio.controller
            if (mainController.isPlaying) {
                mainController.pause()
            }
            scope.launch {
                val range = sample.startTokenMatch?.let { startMatch ->
                    MsiQuranRepository.getAyah(sample.surahNo, sample.ayahNo)?.let { ayah ->
                        resolveWordIndicesForSample(
                            surahNo = sample.surahNo,
                            ayahNo = sample.ayahNo,
                            msiAyahText = ayah.text,
                            startTokenMatch = startMatch,
                            endTokenMatch = sample.endTokenMatch,
                        )
                    }
                }
                val started = sampleAudioPlayer.playSample(
                    sampleId = sample.id,
                    surahNo = sample.surahNo,
                    ayahNo = sample.ayahNo,
                    startWordIdx = range?.first,
                    endWordIdx = range?.second,
                    totalWordsInAyah = range?.third ?: 0,
                    settings = mainController.state.value.settings,
                )
                if (!started) {
                    lastFailedSample = sample
                    audioErrorVisible = true
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Interactive Plain vs Guided toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OnboardingChoicePill(
                label = stringResource(Res.string.onboard_cues_toggle_plain),
                selected = !guidedOn,
                onClick = { guidedOn = false },
                modifier = Modifier.weight(1f),
            )
            OnboardingChoicePill(
                label = stringResource(Res.string.onboard_cues_toggle_guided),
                selected = guidedOn,
                onClick = { guidedOn = true },
                modifier = Modifier.weight(1f),
            )
        }

        // Dimmed silent marks card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.onboard_cues_dim_title),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(onboardingNestedSurfaceColor(isDark), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LiveGuidedWordsPreview(
                            surahNo = 1,
                            ayahNo = 1,
                            sampleMsiText = "بِسْمِ اللّٰهِ",
                            previewConfig = previewConfig,
                            arabicTextStyle = arabicStyle,
                            isDark = isDark,
                        )
                        Text(
                            text = stringResource(Res.string.onboard_cues_dim_allah_desc),
                            style = typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(onboardingNestedSurfaceColor(isDark), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LiveGuidedWordsPreview(
                            surahNo = 104,
                            ayahNo = 8,
                            sampleMsiText = "مُؤْصَدَةٌ",
                            previewConfig = previewConfig,
                            arabicTextStyle = arabicStyle,
                            isDark = isDark,
                        )
                        Text(
                            text = stringResource(Res.string.onboard_cues_dim_ta_desc),
                            style = typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // Strict 1-Color = 1-Meaning card (with playable Qari audio samples & real Waqaf signs)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(Res.string.onboard_cues_colors_title),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(Res.string.onboard_cues_tap_listen),
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                if (audioErrorVisible) {
                    MissingResourceBanner(
                        message = stringResource(Res.string.guided_audio_unavailable_short),
                        primaryActionLabel = stringResource(Res.string.remedy_download_audio),
                        primaryActionIcon = Res.drawable.dr_icon_download,
                        onPrimaryAction = {
                            sampleAudioPlayer.stop()
                            audioErrorVisible = false
                            Platform.navigator.navigate(
                                SettingRoutes.screen(SettingRoutes.RECITATION_DOWNLOAD)
                            )
                        },
                        secondaryActionLabel = lastFailedSample?.let { stringResource(Res.string.strLabelRetry) },
                        onSecondaryAction = lastFailedSample?.let { failed ->
                            { playSample(failed) }
                        },
                        onDismiss = { audioErrorVisible = false },
                    )
                }

                // Ghunnah (Blue)
                OnboardingColorRuleRow(
                    accentColor = Color(palette.ghunnahArgb),
                    title = stringResource(Res.string.onboard_cues_ghunnah_label),
                    description = stringResource(Res.string.onboard_cues_ghunnah_desc),
                    audioSample = OnboardingCueSamples.GHUNNAH,
                    audioPlayer = sampleAudioPlayer,
                    onPlaySample = playSample,
                ) {
                    LiveGuidedWordsPreview(
                        surahNo = 2,
                        ayahNo = 3,
                        sampleMsiText = "وَمِمَّا",
                        previewConfig = previewConfig,
                        arabicTextStyle = arabicStyle,
                        isDark = isDark,
                    )
                }

                HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.35f))

                // Qalqalah (Orange)
                val qalqalahSampleTranslit = remember(guidedOn, qalqalahColor, colors) {
                    buildTranslationAnnotatedString(
                        text = "raza<q>q</q>nāhum",
                        slug = guidedConfig.transliterationStyle.translationSlug,
                        colorScheme = colors,
                        actions = null,
                        qalqalahColor = if (guidedOn) qalqalahColor else null,
                    )
                }
                OnboardingColorRuleRow(
                    accentColor = qalqalahColor,
                    title = stringResource(Res.string.onboard_cues_qalqalah_label),
                    description = stringResource(Res.string.onboard_cues_qalqalah_desc),
                    audioSample = OnboardingCueSamples.QALQALAH,
                    audioPlayer = sampleAudioPlayer,
                    onPlaySample = playSample,
                    subCaption = {
                        Text(
                            text = qalqalahSampleTranslit,
                            style = typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    },
                ) {
                    LiveGuidedWordsPreview(
                        surahNo = 2,
                        ayahNo = 3,
                        sampleMsiText = "رَزَقْنٰهُمْ",
                        previewConfig = previewConfig,
                        arabicTextStyle = arabicStyle,
                        isDark = isDark,
                    )
                }

                HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.35f))

                // 6-Beat Madd (Violet)
                OnboardingColorRuleRow(
                    accentColor = Color(palette.madd6Argb),
                    title = stringResource(Res.string.onboard_cues_madd6_label),
                    description = stringResource(Res.string.onboard_cues_madd6_desc),
                    audioSample = OnboardingCueSamples.MADD6,
                    audioPlayer = sampleAudioPlayer,
                    onPlaySample = playSample,
                ) {
                    LiveGuidedWordsPreview(
                        surahNo = 1,
                        ayahNo = 7,
                        sampleMsiText = "الضَّاۤلِّيْنَ",
                        previewConfig = previewConfig,
                        arabicTextStyle = arabicStyle,
                        isDark = isDark,
                    )
                }

                HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.35f))

                // Real Waqaf Pause vs Flow signs (playable on tap)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OnboardingStopChip(
                        displayStyle = WaqafDisplayStyle.SOLID_STOP,
                        label = stringResource(Res.string.onboard_cues_pause_label),
                        desc = stringResource(Res.string.onboard_cues_pause_desc),
                        color = Color(palette.pauseArgb),
                        arabicStyle = arabicStyle,
                        isDark = isDark,
                        colorVisionMode = guidedConfig.colorVisionMode,
                        audioSample = OnboardingCueSamples.STOP_PAUSE,
                        audioPlayer = sampleAudioPlayer,
                        onPlaySample = playSample,
                        modifier = Modifier.weight(1f),
                    )
                    OnboardingStopChip(
                        displayStyle = WaqafDisplayStyle.NO_STOP_FLOW,
                        label = stringResource(Res.string.onboard_cues_flow_label),
                        desc = stringResource(Res.string.onboard_cues_flow_desc),
                        color = Color(palette.flowArgb),
                        arabicStyle = arabicStyle,
                        isDark = isDark,
                        colorVisionMode = guidedConfig.colorVisionMode,
                        audioSample = OnboardingCueSamples.STOP_FLOW,
                        audioPlayer = sampleAudioPlayer,
                        onPlaySample = playSample,
                        modifier = Modifier.weight(1f),
                    )
                }

                Text(
                    text = stringResource(Res.string.onboard_cues_colorblind_note),
                    style = typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Page 3: Beat Pacer (Real Showcase: An-Nazi'at 79:34), Study Mode & Bookmarks
// ─────────────────────────────────────────────────────────────────────────────

private const val NAZIAT_79_34_MSI = "فَاِذَا جَاۤءَتِ الطَّاۤمَّةُ الْكُبْرٰىۖ"

private class OnboardingRootOffsetRef(var offset: Offset = Offset.Zero)

@Composable
internal fun OnboardingToolsPage(
    isCurrentPage: Boolean,
) {
    val isDark = ThemeUtils.observeDarkTheme()
    val guidedConfig = GuidedReadingPreferences.observeConfig()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Beat Pacer card with REAL live verse showcase (An-Nazi'at 79:34)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OnboardingToolHeader(
                    icon = Res.drawable.icon_playback_speed,
                    title = stringResource(Res.string.onboard_tools_pacer_title),
                )
                LiveOnboardingPacerDemo(
                    isCurrentPage = isCurrentPage,
                    isDark = isDark,
                    guidedConfig = guidedConfig,
                )
                Text(
                    text = stringResource(Res.string.onboard_tools_pacer_desc),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }

        // 2. Guided <-> Study Mode card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OnboardingToolHeader(
                    icon = Res.drawable.ic_book_open_text,
                    title = stringResource(Res.string.onboard_tools_modes_title),
                )
                Text(
                    text = stringResource(Res.string.onboard_tools_modes_desc),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }

        // 3. Last Recitation & Smart Bookmarks card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OnboardingToolHeader(
                    icon = Res.drawable.ic_bookmark,
                    title = stringResource(Res.string.onboard_tools_bookmarks_title),
                )
                Text(
                    text = stringResource(Res.string.onboard_tools_bookmarks_desc),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveOnboardingPacerDemo(
    isCurrentPage: Boolean,
    isDark: Boolean,
    guidedConfig: GuidedReadingConfig,
) {
    val demoConfig = remember(guidedConfig.colorVisionMode) {
        GuidedReadingConfig.forPreset(GuidedAssistPreset.EASY).copy(
            colorVisionMode = guidedConfig.colorVisionMode,
        )
    }
    val analyzed = remember(demoConfig) {
        GuidedReadingEngine.analyzeAyah(79, 34, NAZIAT_79_34_MSI, demoConfig)
    }
    val timeline = remember(analyzed) {
        GuidedBeatPacer.buildTimelineForChunks(analyzed.chunks, isSingleChunkLoop = false)
    }
    val arabicStyle = rememberOnboardingArabicStyle(fontSizeSp = 27f)
    val demoRegistry = remember { PacerAnchorRegistry() }
    val containerOffsetRef = remember { OnboardingRootOffsetRef() }

    var isPlaying by rememberSaveable { mutableStateOf(true) }
    var currentBeat by remember { mutableFloatStateOf(0f) }

    // Smooth 120Hz frame loop — only active while the Tools onboarding page is visible and playing
    LaunchedEffect(isCurrentPage, isPlaying, timeline) {
        if (!isCurrentPage || !isPlaying || timeline.isEmpty || timeline.totalBeats <= 0f) return@LaunchedEffect
        val beatDurationSec = PacerTempoPreset.beatMsFromSpeed(0.85f) / 1000f
        var lastFrameNs = 0L
        while (true) {
            withFrameNanos { frameNs ->
                if (lastFrameNs != 0L) {
                    val deltaSec = ((frameNs - lastFrameNs) / 1_000_000_000f).coerceIn(0f, 0.1f)
                    val next = currentBeat + deltaSec / beatDurationSec
                    currentBeat = if (next >= timeline.totalBeats) {
                        next % timeline.totalBeats
                    } else {
                        next
                    }
                }
                lastFrameNs = frameNs
            }
        }
    }

    // Recompose the rule pill ONLY when the active step index changes (not per animation frame)
    val activeStepIdx by remember(timeline) {
        derivedStateOf { timeline.stepIndexAtBeat(currentBeat) }
    }
    val activeStep = timeline.steps.getOrNull(activeStepIdx)
    val activeColor = activeStep?.let {
        pacerBeatColor(it.kind, isDark, guidedConfig.colorVisionMode)
    } ?: colorScheme.primary
    val activeBadgeLabel = if (activeStep == null || activeStep.kind == PacerBeatKind.SYLLABLE) {
        stringResource(Res.string.onboard_tools_pacer_verse_ref)
    } else {
        pacerStepLabel(activeStep, guidedConfig.useLatinVerseNumbers)
    }

    val stageShape = RoundedCornerShape(12.dp)
    val stageBg = onboardingNestedSurfaceColor(isDark)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(stageBg, stageShape)
            .border(1.dp, colorScheme.outlineVariant.alpha(0.5f), stageShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Header: live Tajweed beat pill + Play/Pause toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .background(activeColor.alpha(if (isDark) 0.2f else 0.12f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(activeColor),
                )
                Text(
                    text = activeBadgeLabel,
                    style = typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = activeColor,
                    maxLines = 1,
                )
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary.alpha(0.12f))
                    .clickable { isPlaying = !isPlaying },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(if (isPlaying) Res.drawable.ic_pause else Res.drawable.ic_play),
                    contentDescription = stringResource(
                        if (isPlaying) Res.string.guided_pacer_pause else Res.string.guided_pacer_play
                    ),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        // Real GuidedWordCell verse + real GuidedBeatPacerOverlayCanvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    containerOffsetRef.offset = coords.positionInRoot()
                },
        ) {
            CompositionLocalProvider(
                LocalPacerAnchorRegistry provides demoRegistry,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 26.dp, bottom = 6.dp, start = 6.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    analyzed.chunks.forEach { chunk ->
                        chunk.words.forEachIndexed { wordIdx, word ->
                            GuidedWordCell(
                                word = word,
                                config = demoConfig,
                                arabicTextStyle = arabicStyle,
                                isDark = isDark,
                                wordKey = GuidedBeatPacer.wordKey(chunk.id, wordIdx),
                            )
                        }
                    }
                }
            }

            GuidedBeatPacerOverlayCanvas(
                timeline = timeline,
                currentBeatProvider = { currentBeat },
                isPlaying = isCurrentPage && isPlaying,
                isLooping = true,
                registry = demoRegistry,
                containerRootOffsetProvider = { containerOffsetRef.offset },
                isDark = isDark,
                colorVisionMode = guidedConfig.colorVisionMode,
                useLatinDigits = guidedConfig.useLatinVerseNumbers,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Page 4: Choose Starting Assist Level, Simple Letters & Transliteration Style
// ─────────────────────────────────────────────────────────────────────────────

@Composable
internal fun OnboardingSetupPage() {
    val scope = rememberCoroutineScope()
    val isDark = ThemeUtils.observeDarkTheme()
    val config = GuidedReadingPreferences.observeConfig()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    var showSimpleLettersSheet by rememberSaveable { mutableStateOf(false) }

    val arabicStyle = rememberOnboardingArabicStyle(fontSizeSp = 24f)
    val traditionalSampleStyle = rememberOnboardingArabicStyle(
        fontSizeSp = 25f,
        fontFeatureSettingsOverride = remember { ArabicLigatureConfig.TRADITIONAL.toFontFeatureSettings() },
    )
    val simpleSampleStyle = rememberOnboardingArabicStyle(
        fontSizeSp = 25f,
        fontFeatureSettingsOverride = remember { ArabicLigatureConfig.ALL_UNSTACKED.toFontFeatureSettings() },
    )
    val qalqalahColor = Color(config.colorVisionMode.palette(isDark).qalqalahArgb)
    val colors = colorScheme

    val presets = listOf(
        Triple(
            GuidedAssistPreset.EASY,
            stringResource(Res.string.guided_preset_easy_label),
            stringResource(Res.string.guided_preset_easy_summary),
        ),
        Triple(
            GuidedAssistPreset.INTERMEDIATE,
            stringResource(Res.string.guided_preset_intermediate_label),
            stringResource(Res.string.guided_preset_intermediate_summary),
        ),
        Triple(
            GuidedAssistPreset.STANDARD,
            stringResource(Res.string.guided_preset_standard_label),
            stringResource(Res.string.guided_preset_standard_summary),
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.onboard_setup_preset_title),
            style = typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurface,
        )

        presets.forEach { (preset, label, summary) ->
            val selected = config.preset == preset
            val presetPreviewConfig = remember(preset, config.colorVisionMode) {
                GuidedReadingConfig.forPreset(preset).copy(colorVisionMode = config.colorVisionMode)
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (selected) colorScheme.primaryContainer.alpha(0.32f) else onboardingCardColor(isDark),
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) colorScheme.primary else colorScheme.outlineVariant.alpha(0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        scope.launch { GuidedReadingPreferences.applyPreset(preset) }
                    },
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                            )
                            if (preset == GuidedAssistPreset.EASY) {
                                Text(
                                    text = stringResource(Res.string.onboard_setup_recommended),
                                    style = typography.labelSmall,
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(colorScheme.primaryContainer)
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (selected) {
                            Icon(
                                painter = painterResource(Res.drawable.dr_icon_check_circle),
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        text = summary,
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(onboardingCardColor(isDark), RoundedCornerShape(10.dp))
                            .padding(vertical = 4.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        LiveGuidedWordsPreview(
                            surahNo = 1,
                            ayahNo = 1,
                            sampleMsiText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                            previewConfig = presetPreviewConfig,
                            arabicTextStyle = arabicStyle,
                            isDark = isDark,
                        )
                    }
                }
            }
        }

        // Simple Letters (Ligature Simplifier) interactive showcase & preference card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.onboard_setup_simple_letters_title),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = ligatureConfigStatusLabel(ligatureConfig),
                        style = typography.labelSmall,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Text(
                    text = stringResource(Res.string.onboard_setup_simple_letters_desc),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )

                val sampleLigatureText = "وَمِمَّا   الْحَمْدُ\nفِيْ   عَلٰى"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OnboardingLigatureTile(
                        label = stringResource(Res.string.onboard_setup_simple_letters_traditional),
                        arabicText = sampleLigatureText,
                        arabicStyle = traditionalSampleStyle,
                        selected = !ligatureConfig.anyUnstacked,
                        isDark = isDark,
                        onClick = {
                            scope.launch {
                                ReaderPreferences.setArabicLigatureConfig(ArabicLigatureConfig.TRADITIONAL)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    OnboardingLigatureTile(
                        label = stringResource(Res.string.onboard_setup_simple_letters_simple),
                        arabicText = sampleLigatureText,
                        arabicStyle = simpleSampleStyle,
                        selected = ligatureConfig.anyUnstacked,
                        isDark = isDark,
                        onClick = {
                            scope.launch {
                                ReaderPreferences.setArabicLigatureConfig(ArabicLigatureConfig.ALL_UNSTACKED)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    TextButton(onClick = { showSimpleLettersSheet = true }) {
                        Text(
                            text = stringResource(Res.string.onboard_setup_simple_letters_customize),
                            style = typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                        )
                    }
                }
            }
        }

        // Transliteration style selector
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = onboardingCardColor(isDark),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.guided_translit_style_label),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        GuidedTransliterationStyle.INDONESIAN to stringResource(Res.string.guided_translit_style_indonesian),
                        GuidedTransliterationStyle.INTERNATIONAL to stringResource(Res.string.guided_translit_style_international),
                    ).forEach { (style, label) ->
                        OnboardingChoicePill(
                            label = label,
                            selected = config.transliterationStyle == style,
                            onClick = {
                                scope.launch { GuidedReadingPreferences.setTransliterationStyle(style) }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                val sampleRaw = when (config.transliterationStyle) {
                    GuidedTransliterationStyle.INDONESIAN -> "gairil-magḍūbi ‘alaihim · raza<q>q</q>nāhum"
                    GuidedTransliterationStyle.INTERNATIONAL -> "ghayril-maghḍūbi ‘alayhim · raza<q>q</q>nāhum"
                }
                val formattedSample = remember(sampleRaw, qalqalahColor, colors) {
                    buildTranslationAnnotatedString(
                        text = sampleRaw,
                        slug = config.transliterationStyle.translationSlug,
                        colorScheme = colors,
                        actions = null,
                        qalqalahColor = qalqalahColor,
                    )
                }
                Text(
                    text = formattedSample,
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(onboardingNestedSurfaceColor(isDark))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        Text(
            text = stringResource(Res.string.onboard_setup_footer_note),
            style = typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }

    SimpleLettersSheet(
        isOpen = showSimpleLettersSheet,
        onDismiss = { showSimpleLettersSheet = false },
    )
}

@Composable
private fun OnboardingLigatureTile(
    label: String,
    arabicText: String,
    arabicStyle: TextStyle,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tileShape = RoundedCornerShape(12.dp)
    val bgColor = if (selected) {
        colorScheme.primaryContainer.alpha(if (isDark) 0.45f else 0.35f)
    } else {
        onboardingNestedSurfaceColor(isDark)
    }
    val borderColor = if (selected) colorScheme.primary else colorScheme.outlineVariant.alpha(0.6f)

    Column(
        modifier = modifier
            .background(bgColor, tileShape)
            .border(if (selected) 1.5.dp else 1.dp, borderColor, tileShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = arabicText,
                style = arabicStyle,
                color = colorScheme.onSurface,
                overflow = TextOverflow.Visible,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared Small Helpers
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun OnboardingChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = ThemeUtils.observeDarkTheme()
    Surface(
        shape = shapes.medium,
        color = if (selected) colorScheme.primaryContainer else onboardingNestedSurfaceColor(isDark),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) colorScheme.primary else colorScheme.outlineVariant.alpha(0.75f),
        ),
        modifier = modifier
            .clip(shapes.medium)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun OnboardingBulletRow(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onPrimaryContainer,
            )
        }
        Text(
            text = text,
            style = typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun OnboardingColorRuleRow(
    accentColor: Color,
    title: String,
    description: String,
    audioSample: LegendAudioSample,
    audioPlayer: GuidedChunkAudioPlayer,
    onPlaySample: (LegendAudioSample) -> Unit,
    subCaption: (@Composable () -> Unit)? = null,
    sample: @Composable () -> Unit,
) {
    val isThisActive = audioPlayer.activeChunkId == audioSample.id
    val isThisPlaying = isThisActive && audioPlayer.isPlaying
    val isThisLoading = isThisActive && audioPlayer.isLoading

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isThisActive) accentColor.alpha(0.08f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
            )
            .clickable { onPlaySample(audioSample) }
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(accentColor),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            Text(
                text = description,
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
            if (subCaption != null) {
                subCaption()
            }
        }
        Box(
            modifier = Modifier.width(104.dp),
            contentAlignment = Alignment.Center,
        ) {
            sample()
        }
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                    if (isThisActive) accentColor.alpha(0.22f)
                    else colorScheme.surfaceContainerHigh
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isThisLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = accentColor,
                )
            } else {
                Icon(
                    painter = painterResource(if (isThisPlaying) Res.drawable.ic_pause else Res.drawable.ic_play),
                    contentDescription = null,
                    tint = if (isThisActive) accentColor else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}

@Composable
private fun OnboardingStopChip(
    displayStyle: WaqafDisplayStyle,
    label: String,
    desc: String,
    color: Color,
    arabicStyle: TextStyle,
    isDark: Boolean,
    colorVisionMode: com.quranapp.android.reader.guided.GuidedColorVisionMode,
    audioSample: LegendAudioSample,
    audioPlayer: GuidedChunkAudioPlayer,
    onPlaySample: (LegendAudioSample) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isThisActive = audioPlayer.activeChunkId == audioSample.id
    val isThisPlaying = isThisActive && audioPlayer.isPlaying
    val isThisLoading = isThisActive && audioPlayer.isLoading
    val chipShape = RoundedCornerShape(10.dp)

    Column(
        modifier = modifier
            .background(color.alpha(if (isThisActive) 0.18f else 0.10f), chipShape)
            .border(
                width = if (isThisActive) 1.5.dp else 1.dp,
                color = color.alpha(if (isThisActive) 0.7f else 0.35f),
                shape = chipShape,
            )
            .clickable { onPlaySample(audioSample) }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    WaqafDividerCue(
                        displayStyle = displayStyle,
                        nativeWaqaf = "",
                        muanaqahIndex = null,
                        arabicTextStyle = arabicStyle,
                        isDark = isDark,
                        colorVisionMode = colorVisionMode,
                        onClick = { onPlaySample(audioSample) },
                    )
                }
                Text(
                    text = label,
                    style = typography.labelMedium,
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (isThisLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 1.8.dp,
                    color = color,
                )
            } else {
                Icon(
                    painter = painterResource(if (isThisPlaying) Res.drawable.ic_pause else Res.drawable.ic_play),
                    contentDescription = null,
                    tint = if (isThisActive) color else color.alpha(0.75f),
                    modifier = Modifier.size(12.dp),
                )
            }
        }
        Text(
            text = desc,
            style = typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OnboardingToolHeader(
    icon: DrawableResource,
    title: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.primary.alpha(0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = title,
            style = typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurface,
        )
    }
}
