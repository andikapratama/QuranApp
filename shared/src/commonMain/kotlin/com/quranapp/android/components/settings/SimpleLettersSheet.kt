package com.quranapp.android.components.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_quran_script
import com.quranapp.android.generated.resources.ligature_all_desc
import com.quranapp.android.generated.resources.ligature_all_title
import com.quranapp.android.generated.resources.ligature_group_double_mim_desc
import com.quranapp.android.generated.resources.ligature_group_double_mim_title
import com.quranapp.android.generated.resources.ligature_group_jim_before_mim_desc
import com.quranapp.android.generated.resources.ligature_group_jim_before_mim_title
import com.quranapp.android.generated.resources.ligature_group_lam_alif_desc
import com.quranapp.android.generated.resources.ligature_group_lam_alif_title
import com.quranapp.android.generated.resources.ligature_group_letter_over_jim_desc
import com.quranapp.android.generated.resources.ligature_group_letter_over_jim_title
import com.quranapp.android.generated.resources.ligature_group_special_words_desc
import com.quranapp.android.generated.resources.ligature_group_special_words_title
import com.quranapp.android.generated.resources.ligature_group_tucked_ya_desc
import com.quranapp.android.generated.resources.ligature_group_tucked_ya_title
import com.quranapp.android.generated.resources.ligature_preview_default
import com.quranapp.android.generated.resources.ligature_preview_simple
import com.quranapp.android.generated.resources.ligature_sheet_intro
import com.quranapp.android.generated.resources.ligature_status_all
import com.quranapp.android.generated.resources.ligature_status_count
import com.quranapp.android.generated.resources.ligature_status_off
import com.quranapp.android.generated.resources.lpmq_isep_misbah
import com.quranapp.android.generated.resources.settings_disable_ligatures_title
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.utils.reader.ArabicLigatureConfig
import com.quranapp.android.utils.reader.ArabicLigatureGroup
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.stringResource

@Composable
fun ligatureConfigStatusLabel(config: ArabicLigatureConfig): String = when {
    !config.anyUnstacked -> stringResource(Res.string.ligature_status_off)
    config.allUnstacked -> stringResource(Res.string.ligature_status_all)
    else -> stringResource(
        Res.string.ligature_status_count,
        config.unstackedCount,
        ArabicLigatureGroup.entries.size,
    )
}

@Composable
fun SimpleLettersSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
) {
    if (!isOpen) return

    val sharedTextMeasurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 64)
    BottomSheet(
        isOpen = true,
        onDismiss = onDismiss,
        icon = Res.drawable.dr_icon_quran_script,
        title = stringResource(Res.string.settings_disable_ligatures_title),
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            com.quranapp.android.components.reader.guided.LocalGuidedTextMeasurer provides sharedTextMeasurer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SimpleLettersControls()
            }
        }
    }
}

@Composable
fun SimpleLettersControls(
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val arabicSizeMult = ReaderPreferences.observeArabicTextSizeMultiplier()
    val targetFontSizeSp = (28f * arabicSizeMult).coerceIn(16f, 58f)
    val lpmqFont = com.quranapp.android.theme.rememberLpmqFontFamily()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.ligature_sheet_intro),
            style = typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
        )

        // Master toggle: unstack all 6 groups or restore traditional LPMQ ligatures
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colorScheme.surfaceContainer)
                .clickable {
                    val target = if (ligatureConfig.allUnstacked) {
                        ArabicLigatureConfig.TRADITIONAL
                    } else {
                        ArabicLigatureConfig.ALL_UNSTACKED
                    }
                    scope.launch { ReaderPreferences.setArabicLigatureConfig(target) }
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(Res.string.ligature_all_title),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = stringResource(Res.string.ligature_all_desc),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = ligatureConfig.allUnstacked,
                onCheckedChange = { checked ->
                    val target = if (checked) {
                        ArabicLigatureConfig.ALL_UNSTACKED
                    } else {
                        ArabicLigatureConfig.TRADITIONAL
                    }
                    scope.launch { ReaderPreferences.setArabicLigatureConfig(target) }
                },
            )
        }

        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

        ArabicLigatureGroup.entries.forEachIndexed { idx, group ->
            val isUnstacked = ligatureConfig.isUnstacked(group)
            LigatureGroupPreviewCard(
                group = group,
                lpmqFont = lpmqFont,
                targetFontSizeSp = targetFontSizeSp,
                isUnstacked = isUnstacked,
                onToggle = { next ->
                    scope.launch {
                        ReaderPreferences.setArabicLigatureGroup(group, next)
                    }
                },
            )
            if (idx < ArabicLigatureGroup.entries.lastIndex) {
                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.35f))
            }
        }
    }
}

@Composable
private fun LigatureGroupPreviewCard(
    group: ArabicLigatureGroup,
    lpmqFont: FontFamily,
    targetFontSizeSp: Float,
    isUnstacked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val defaultFeatures = remember {
        ArabicLigatureConfig.TRADITIONAL.toFontFeatureSettings()
    }
    val simpleFeatures = remember(group) {
        ArabicLigatureConfig.TRADITIONAL.withGroup(group, true).toFontFeatureSettings()
    }

    val defaultStyle = remember(lpmqFont, defaultFeatures, targetFontSizeSp) {
        TextStyle(
            fontFamily = lpmqFont,
            fontSize = targetFontSizeSp.sp,
            lineHeight = (targetFontSizeSp * 1.92f).sp,
            textAlign = TextAlign.Center,
            fontFeatureSettings = defaultFeatures,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
        )
    }
    val simpleStyle = remember(lpmqFont, simpleFeatures, targetFontSizeSp) {
        TextStyle(
            fontFamily = lpmqFont,
            fontSize = targetFontSizeSp.sp,
            lineHeight = (targetFontSizeSp * 1.92f).sp,
            textAlign = TextAlign.Center,
            fontFeatureSettings = simpleFeatures,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle(!isUnstacked) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = groupTitle(group),
                    style = typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = groupDescription(group),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = isUnstacked,
                onCheckedChange = onToggle,
            )
        }

        // Side-by-side interactive preview tiles: Default (stacked) -> Simple (unstacked)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LigaturePreviewTile(
                label = stringResource(Res.string.ligature_preview_default),
                arabicSample = group.previewArabic,
                arabicStyle = defaultStyle,
                selected = !isUnstacked,
                onClick = { onToggle(false) },
                modifier = Modifier.weight(1f),
            )

            Text(
                text = "→",
                style = typography.titleSmall,
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            )

            LigaturePreviewTile(
                label = stringResource(Res.string.ligature_preview_simple),
                arabicSample = group.previewArabic,
                arabicStyle = simpleStyle,
                selected = isUnstacked,
                onClick = { onToggle(true) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun LigaturePreviewTile(
    label: String,
    arabicSample: String,
    arabicStyle: TextStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tileShape = shapes.medium
    Column(
        modifier = modifier
            .clip(tileShape)
            .background(
                color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = tileShape,
            )
            .then(
                if (selected) Modifier.border(1.5.dp, colorScheme.primary, tileShape)
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = label,
            style = typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
        )
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val textMeasurer = com.quranapp.android.components.reader.guided.LocalGuidedTextMeasurer.current
                ?: rememberTextMeasurer()
            val fittedStyle = remember(arabicSample, arabicStyle, constraints.maxWidth) {
                val maxW = constraints.maxWidth
                if (maxW <= 0) arabicStyle
                else {
                    val measuredW = textMeasurer.measure(
                        text = arabicSample,
                        style = arabicStyle,
                        maxLines = 1,
                        softWrap = false,
                    ).size.width
                    val budget = (maxW * 0.90f).coerceAtLeast(1f)
                    if (measuredW <= budget) arabicStyle
                    else {
                        val sp = (arabicStyle.fontSize.value * (budget / measuredW)).coerceIn(13f, arabicStyle.fontSize.value)
                        arabicStyle.copy(fontSize = sp.sp, lineHeight = (sp * 1.98f).sp)
                    }
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = arabicSample,
                    style = fittedStyle,
                    color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface.copy(alpha = 0.8f),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                )
            }
        }
    }
}

@Composable
private fun groupTitle(group: ArabicLigatureGroup): String = when (group) {
    ArabicLigatureGroup.DOUBLE_MIM -> stringResource(Res.string.ligature_group_double_mim_title)
    ArabicLigatureGroup.LETTER_OVER_JIM -> stringResource(Res.string.ligature_group_letter_over_jim_title)
    ArabicLigatureGroup.JIM_BEFORE_MIM -> stringResource(Res.string.ligature_group_jim_before_mim_title)
    ArabicLigatureGroup.TUCKED_FINAL_YA -> stringResource(Res.string.ligature_group_tucked_ya_title)
    ArabicLigatureGroup.SPECIAL_WORDS -> stringResource(Res.string.ligature_group_special_words_title)
    ArabicLigatureGroup.LAM_ALIF -> stringResource(Res.string.ligature_group_lam_alif_title)
}

@Composable
private fun groupDescription(group: ArabicLigatureGroup): String = when (group) {
    ArabicLigatureGroup.DOUBLE_MIM -> stringResource(Res.string.ligature_group_double_mim_desc)
    ArabicLigatureGroup.LETTER_OVER_JIM -> stringResource(Res.string.ligature_group_letter_over_jim_desc)
    ArabicLigatureGroup.JIM_BEFORE_MIM -> stringResource(Res.string.ligature_group_jim_before_mim_desc)
    ArabicLigatureGroup.TUCKED_FINAL_YA -> stringResource(Res.string.ligature_group_tucked_ya_desc)
    ArabicLigatureGroup.SPECIAL_WORDS -> stringResource(Res.string.ligature_group_special_words_desc)
    ArabicLigatureGroup.LAM_ALIF -> stringResource(Res.string.ligature_group_lam_alif_desc)
}
