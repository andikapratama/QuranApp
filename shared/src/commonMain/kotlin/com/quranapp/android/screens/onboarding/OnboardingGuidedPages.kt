package com.quranapp.android.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.reader.guided.GuidedWordCell
import com.quranapp.android.components.reader.guided.LiveGuidedWordsPreview
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_check_circle
import com.quranapp.android.generated.resources.dr_icon_quran_script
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
import com.quranapp.android.generated.resources.icon_playback_speed
import com.quranapp.android.generated.resources.lpmq_isep_misbah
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
import com.quranapp.android.generated.resources.onboard_cues_toggle_guided
import com.quranapp.android.generated.resources.onboard_cues_toggle_plain
import com.quranapp.android.generated.resources.onboard_setup_footer_note
import com.quranapp.android.generated.resources.onboard_setup_preset_title
import com.quranapp.android.generated.resources.onboard_setup_recommended
import com.quranapp.android.generated.resources.onboard_tools_bookmarks_desc
import com.quranapp.android.generated.resources.onboard_tools_bookmarks_title
import com.quranapp.android.generated.resources.onboard_tools_modes_desc
import com.quranapp.android.generated.resources.onboard_tools_modes_title
import com.quranapp.android.generated.resources.onboard_tools_pacer_desc
import com.quranapp.android.generated.resources.onboard_tools_pacer_title
import com.quranapp.android.generated.resources.onboard_welcome_hafs_body
import com.quranapp.android.generated.resources.onboard_welcome_hafs_title
import com.quranapp.android.generated.resources.onboard_welcome_lang_title
import com.quranapp.android.generated.resources.onboard_welcome_theme_title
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
import com.quranapp.android.platform.AppThemeMode
import com.quranapp.android.reader.guided.GuidedAssistPreset
import com.quranapp.android.reader.guided.GuidedReadingConfig
import com.quranapp.android.reader.guided.GuidedReadingEngine
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.reader.guided.GuidedTransliterationStyle
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.observeThemeMode
import com.quranapp.android.utils.reader.buildTranslationAnnotatedString
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

@Composable
private fun rememberOnboardingArabicStyle(fontSizeSp: Float = 28f): TextStyle {
    val lpmqFont = com.quranapp.android.theme.rememberLpmqFontFamily()
    return remember(lpmqFont, fontSizeSp) {
        TextStyle(
            fontFamily = lpmqFont,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.9f).sp,
            textAlign = TextAlign.Center,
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
                    whyEn = "Grouped together because Hamzatul Wasl (ا) connects both words into one continuous phrase — never pause between them.",
                    whyId = "Digabung karena Hamzah Washal (ا) menyambung kedua kata jadi satu tarikan — jangan berhenti di tengahnya.",
                )
                joined.contains("هُدًى") -> ChunkDemoExplanation(
                    translitId = "hudal lil-muttaqīn",
                    translitEn = "hudal lil-muttaqīn",
                    whyEn = "Grouped together because Idgham merges the tanwin directly into لّ — read as one connected sound (“hudal lil-muttaqīn”).",
                    whyId = "Digabung karena Idgham melebur tanwin langsung ke لّ — dibaca satu kesatuan (“hudal lil-muttaqīn”).",
                )
                joined.contains("فِيْهِ") -> ChunkDemoExplanation(
                    translitId = "fīh",
                    translitEn = "fīh",
                    whyEn = "Separated at the Mu‘anaqah stop (ۛ) — you may pause at one of the two pairs of dots, not both.",
                    whyId = "Dipisah pada tanda Waqaf Mu‘anaqah (ۛ) — boleh berhenti di salah satu pasangan titik tiga, tidak keduanya.",
                )
                joined.contains("رَيْبَ") -> ChunkDemoExplanation(
                    translitId = "raiba",
                    translitEn = "rayba",
                    whyEn = "A clean pause point (ۛ) separates this phrase so you can take a breath without breaking Tajweed.",
                    whyId = "Titik jeda alami (ۛ) agar Anda bisa mengatur napas tanpa memutus hukum tajwid.",
                )
                else -> ChunkDemoExplanation(
                    translitId = "lā",
                    translitEn = "lā",
                    whyEn = "Standalone word between connected phrases — flows smoothly into the next word.",
                    whyId = "Kata mandiri di antara frasa sambung — mengalir halus ke kata berikutnya.",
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
            color = if (isDark) colorScheme.surfaceContainerLow else Color(0xFFFAF9F6),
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
                                .clip(RoundedCornerShape(12.dp))
                                .background(onboardingCardColor(isDark))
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
                                val pillBorder = if (isSelected) {
                                    BorderStroke(1.5.dp, colorScheme.primary)
                                } else {
                                    BorderStroke(1.dp, colorScheme.outlineVariant.alpha(0.55f))
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = pillBg,
                                    border = pillBorder,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedChunkIdx = idx },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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
// Page 2: Visual Cues & 1-Color = 1-Meaning
// ─────────────────────────────────────────────────────────────────────────────

@Composable
internal fun OnboardingVisualCuesPage() {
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(colorScheme.surfaceContainerLow)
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(colorScheme.surfaceContainerLow)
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

        // Strict 1-Color = 1-Meaning card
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
                    text = stringResource(Res.string.onboard_cues_colors_title),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )

                // Ghunnah (Blue)
                OnboardingColorRuleRow(
                    accentColor = Color(palette.ghunnahArgb),
                    title = stringResource(Res.string.onboard_cues_ghunnah_label),
                    description = stringResource(Res.string.onboard_cues_ghunnah_desc),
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

                // Waqaf Pause vs Flow
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OnboardingStopChip(
                        symbol = "⏸",
                        label = stringResource(Res.string.onboard_cues_pause_label),
                        desc = stringResource(Res.string.onboard_cues_pause_desc),
                        color = Color(palette.pauseArgb),
                        modifier = Modifier.weight(1f),
                    )
                    OnboardingStopChip(
                        symbol = "⏪",
                        label = stringResource(Res.string.onboard_cues_flow_label),
                        desc = stringResource(Res.string.onboard_cues_flow_desc),
                        color = Color(palette.flowArgb),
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
// Page 3: Beat Pacer, Study Mode & Last Recitation
// ─────────────────────────────────────────────────────────────────────────────

@Composable
internal fun OnboardingToolsPage() {
    val isDark = ThemeUtils.observeDarkTheme()
    val guidedConfig = GuidedReadingPreferences.observeConfig()
    val palette = guidedConfig.colorVisionMode.palette(isDark)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Beat Pacer card with mini live bouncing dot animation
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
                MiniBouncingPacerDemo(
                    dotColor = Color(palette.ghunnahArgb),
                    trackColor = colorScheme.outlineVariant.alpha(0.45f),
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

@Composable
private fun MiniBouncingPacerDemo(
    dotColor: Color,
    trackColor: Color,
) {
    val transition = rememberInfiniteTransition(label = "onboardingPacer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pacerBeat",
    )

    val beatIdx = progress.toInt().coerceIn(0, 3)
    val frac = progress - beatIdx
    // Parabolic gravity arc (y peaks at frac = 0.5)
    val arcHeight = 4f * frac * (1f - frac)
    // RTL progression across 4 stops (index 0 = rightmost, 3 = leftmost)
    val fromStop = 3 - beatIdx
    val toStop = if (beatIdx < 3) fromStop - 1 else 3
    val xNorm = if (beatIdx < 3) {
        (fromStop + (toStop - fromStop) * frac) / 3f
    } else {
        (fromStop + (3 - fromStop) * frac) / 3f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colorScheme.surfaceContainerLow)
            .padding(horizontal = 24.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val leftX = 16.dp.toPx()
            val rightX = size.width - 16.dp.toPx()
            val baseY = size.height - 10.dp.toPx()
            val maxHop = 18.dp.toPx()

            // Draw 4 beat anchor ticks
            for (s in 0..3) {
                val tx = leftX + (rightX - leftX) * (s / 3f)
                drawCircle(
                    color = trackColor,
                    radius = 3.dp.toPx(),
                    center = Offset(tx, baseY),
                )
            }

            // Draw bouncing pacer dot with subtle squash near landing
            val dotX = leftX + (rightX - leftX) * xNorm
            val dotY = baseY - arcHeight * maxHop
            val nearImpact = abs(frac - 0.5f) > 0.42f
            val r = if (nearImpact) 6.5.dp.toPx() else 5.5.dp.toPx()
            drawCircle(
                color = dotColor,
                radius = r,
                center = Offset(dotX, dotY - 4.dp.toPx()),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Page 4: Choose Starting Assist Level & Transliteration Style
// ─────────────────────────────────────────────────────────────────────────────

@Composable
internal fun OnboardingSetupPage() {
    val scope = rememberCoroutineScope()
    val isDark = ThemeUtils.observeDarkTheme()
    val config = GuidedReadingPreferences.observeConfig()
    val arabicStyle = rememberOnboardingArabicStyle(fontSizeSp = 24f)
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(onboardingCardColor(isDark))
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
                        .background(colorScheme.surfaceContainerLow)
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
    Surface(
        shape = shapes.medium,
        color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainerLow,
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
    subCaption: (@Composable () -> Unit)? = null,
    sample: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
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
            modifier = Modifier.width(108.dp),
            contentAlignment = Alignment.Center,
        ) {
            sample()
        }
    }
}

@Composable
private fun OnboardingStopChip(
    symbol: String,
    label: String,
    desc: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.alpha(0.1f),
        border = BorderStroke(1.dp, color.alpha(0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = symbol,
                    style = typography.labelMedium,
                    color = color,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = label,
                    style = typography.labelMedium,
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = desc,
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
        }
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
