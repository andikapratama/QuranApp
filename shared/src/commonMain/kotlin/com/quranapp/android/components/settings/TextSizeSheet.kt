package com.quranapp.android.components.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.common.AlertCard
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.components.reader.QuranWordText
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.db.entities.quran.AyahWordEntity
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.icon_font_size
import com.quranapp.android.generated.resources.strPreviewTextTransl
import com.quranapp.android.generated.resources.strTitleReaderTextSizeArabic
import com.quranapp.android.generated.resources.strTitleReaderTextSizeTransl
import com.quranapp.android.generated.resources.strTitleReaderTextSizeWbw
import com.quranapp.android.generated.resources.textSizes
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.reader.FontResolver
import com.quranapp.android.utils.reader.ReaderTextSizeUtils
import com.quranapp.android.utils.reader.ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS
import com.quranapp.android.utils.reader.ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS_ARABIC
import com.quranapp.android.utils.reader.ReaderTextSizeUtils.TEXT_SIZE_MIN_PROGRESS
import kotlin.math.roundToInt
import com.quranapp.android.utils.reader.atlas.AtlasGlyphPlacement
import com.quranapp.android.utils.reader.atlas.LocalQuranAtlasBundle
import com.quranapp.android.utils.reader.atlas.getForWord
import com.quranapp.android.utils.reader.atlas.rememberQuranAtlasBundle
import com.quranapp.android.utils.reader.getQuranTextStyle
import com.quranapp.android.utils.reader.isQuranAtlasScript
import com.quranapp.android.utils.reader.quranTextStyleParams
import com.quranapp.android.utils.reader.toQuranMushafId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

private const val PREVIEW_SURAH = 1
private const val PREVIEW_AYAH = 1

private data class ArabicPreviewLoaded(
    val words: List<AyahWordEntity>,
    val atlasPlacements: Map<Int, List<AtlasGlyphPlacement>>,
    val pageNo: Int,
)

@Composable
fun TextSizeSheet(isOpen: Boolean, onDismiss: () -> Unit) {
    BottomSheet(
        isOpen = isOpen,
        onDismiss = onDismiss,
        icon = Res.drawable.icon_font_size,
        title = stringResource(Res.string.textSizes),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ArabicTextSizeSlider()
            TranslationTextSizeSlider()
            WbwTextSizeSlider()
        }
    }
}

@Composable
private fun ArabicTextSizeSlider() {
    val coroutineScope = rememberCoroutineScope()
    val appLocale = LocalAppLocale.current
    val textSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()

    val min = TEXT_SIZE_MIN_PROGRESS.toFloat()
    val max = TEXT_SIZE_MAX_PROGRESS_ARABIC.toFloat()
    val progress = (textSizeMult * 100f).coerceIn(min, max)

    ListItemCategoryLabel(stringResource(Res.string.strTitleReaderTextSizeArabic))

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Slider(
            modifier = Modifier.weight(1f),
            value = progress,
            onValueChange = { raw ->
                val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(
                    TEXT_SIZE_MIN_PROGRESS,
                    TEXT_SIZE_MAX_PROGRESS_ARABIC,
                )
                coroutineScope.launch {
                    ReaderPreferences.setArabicTextSizeMultiplier(
                        ReaderTextSizeUtils.calculateMultiplier(
                            progress = snapped,
                            min = TEXT_SIZE_MIN_PROGRESS,
                            max = TEXT_SIZE_MAX_PROGRESS_ARABIC,
                        )
                    )
                }
            },
            valueRange = min..max,
        )
        Text(
            text = appLocale.format("%d%%", ReaderTextSizeUtils.calculateProgressText(textSizeMult)),
            modifier = Modifier.padding(start = 10.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }
    ArabicSizePresetRow(
        currentMultiplier = textSizeMult,
        onSelectMultiplier = { mult ->
            coroutineScope.launch {
                ReaderPreferences.setArabicTextSizeMultiplier(mult)
            }
        },
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background, MaterialTheme.shapes.small)
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        ArabicTextPreview(textSizeMult)
    }
}

internal val ARABIC_SIZE_PRESET_PERCENTS = listOf(100, 150, 200, 250, 300)

/**
 * 1-tap Arabic text size preset pills (100%..300%) for effortless resizing and quick reset,
 * especially helpful for older readers who prefer tapping over dragging a slider thumb.
 */
@Composable
fun ArabicSizePresetRow(
    currentMultiplier: Float,
    onSelectMultiplier: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentPct = ReaderTextSizeUtils.calculateProgressText(currentMultiplier)
    val colorScheme = MaterialTheme.colorScheme
    val shapes = MaterialTheme.shapes
    val typography = MaterialTheme.typography

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ARABIC_SIZE_PRESET_PERCENTS.forEach { pct ->
            val selected = currentPct == pct
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(shapes.small)
                    .clickable {
                        onSelectMultiplier(
                            ReaderTextSizeUtils.calculateMultiplier(
                                progress = pct,
                                min = TEXT_SIZE_MIN_PROGRESS,
                                max = TEXT_SIZE_MAX_PROGRESS_ARABIC,
                            )
                        )
                    },
                shape = shapes.small,
                color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.48f),
                border = if (selected) BorderStroke(1.25.dp, colorScheme.primary) else null,
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$pct%",
                        style = typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun ArabicTextPreview(textSizeMult: Float) {
    val density = LocalDensity.current
    val script = ReaderPreferences.observeQuranScript()
    val isDark = ThemeUtils.observeDarkTheme()
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val externalDb = remember { DatabaseProvider.getExternalQuranDatabase() }
    val atlasBundle = rememberQuranAtlasBundle(externalDb)

    val loaded by produceState<ArabicPreviewLoaded?>(
        initialValue = null,
        script,
        atlasBundle,
    ) {
        value = withContext(Dispatchers.IO) {
            val repo = DatabaseProvider.getQuranRepository()
            val variant = ReaderPreferences.getQuranScriptVariant()
            val mushafId = script.toQuranMushafId(variant)

            val words = repo.getWordsForAyah(PREVIEW_SURAH, PREVIEW_AYAH, script)

            if (words.isEmpty()) return@withContext null

            val pageNo = repo.getPageForVerse(PREVIEW_SURAH, PREVIEW_AYAH, mushafId) ?: 1

            val placements = if (script.isQuranAtlasScript()) {
                val b =
                    atlasBundle ?: return@withContext ArabicPreviewLoaded(words, emptyMap(), pageNo)
                b.getPlacementsForWords(words, pageNo)
            } else {
                emptyMap()
            }

            ArabicPreviewLoaded(words, placements, pageNo)
        }
    }

    val pageNo = loaded?.pageNo ?: 1
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()

    val style = remember(script, textSizeMult, isDark, colors, typography, pageNo, ligatureConfig) {
        getQuranTextStyle(
            quranTextStyleParams(
                density = density,
                colors = colors,
                type = typography,
                pageNo = pageNo,
                script = script,
                sizeMultiplier = textSizeMult,
                isDark = isDark,
                ligatureConfig = ligatureConfig,
            ),
        )
    }

    val previewData = loaded

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalQuranAtlasBundle provides atlasBundle,
    ) {
        when {
            previewData == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            previewData.words.isEmpty() -> {
                Text(
                    text = "…",
                    style = style,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }

            else -> {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (word in previewData.words) {
                        val placements = if (script.isQuranAtlasScript()) {
                            previewData.atlasPlacements.getForWord(word)
                                ?.takeIf { it.isNotEmpty() }
                        } else {
                            null
                        }
                        QuranWordText(
                            word = word,
                            atlasPlacements = placements,
                            style = style,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TranslationTextSizeSlider() {
    val coroutineScope = rememberCoroutineScope()
    val appLocale = LocalAppLocale.current
    val textSizeMult = ReaderPreferences.observeTranlationTextSizeMultiplier()

    val min = TEXT_SIZE_MIN_PROGRESS.toFloat()
    val max = TEXT_SIZE_MAX_PROGRESS.toFloat()
    val progress = (textSizeMult * 100f).coerceIn(min, max)

    ListItemCategoryLabel(stringResource(Res.string.strTitleReaderTextSizeTransl))

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Slider(
            modifier = Modifier.weight(1f),
            value = progress,
            onValueChange = { raw ->
                val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(
                    TEXT_SIZE_MIN_PROGRESS,
                    TEXT_SIZE_MAX_PROGRESS,
                )
                coroutineScope.launch {
                    ReaderPreferences.setTranslationTextSizeMultiplier(
                        ReaderTextSizeUtils.calculateMultiplier(snapped)
                    )
                }
            },
            valueRange = min..max,
        )
        Text(
            text = appLocale.format("%d%%", ReaderTextSizeUtils.calculateProgressText(textSizeMult)),
            modifier = Modifier.padding(start = 10.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        TranslationTextPreview(textSizeMult)
    }
}

@Composable
private fun TranslationTextPreview(textSizeMult: Float) {
    val fontSize = 16.sp * textSizeMult

    Text(
        stringResource(Res.string.strPreviewTextTransl),
        fontSize = fontSize,
        lineHeight = fontSize * 1.5,
    )
}

@Composable
private fun WbwTextSizeSlider() {
    val coroutineScope = rememberCoroutineScope()
    val appLocale = LocalAppLocale.current
    val wbwTextMult = ReaderPreferences.observeWbwTextSizeMultiplier()

    val min = 100
    val max = 160
    val progress = (wbwTextMult * 100f).coerceIn(min.toFloat(), max.toFloat())

    ListItemCategoryLabel(stringResource(Res.string.strTitleReaderTextSizeWbw))

    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Slider(
            modifier = Modifier.weight(1f),
            value = progress,
            onValueChange = { raw ->
                val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(min, max)
                coroutineScope.launch {
                    ReaderPreferences.setWbwTextSizeMultiplier(
                        ReaderTextSizeUtils.calculateMultiplier(snapped, min, max),
                    )
                }
            },
            valueRange = min.toFloat()..max.toFloat(),
        )
        Text(
            text = appLocale.format("%d%%", ReaderTextSizeUtils.calculateProgressText(wbwTextMult)),
            modifier = Modifier.padding(start = 10.dp),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
