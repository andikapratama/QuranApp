package com.quranapp.android.components.tafsir.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.common.dialogs.BottomSheet
import com.quranapp.android.components.settings.ArabicSizePresetRow
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.icon_font_size
import com.quranapp.android.generated.resources.strTitleReaderTextSizeArabic
import com.quranapp.android.generated.resources.textSizes
import com.quranapp.android.generated.resources.titleReaderTextSizeTafsir
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.utils.reader.ReaderTextSizeUtils
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun TafsirTextSizeSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    textSizeMultiplier: Float,
    onUpdateTextSize: (Float) -> Unit,
    arabicSizeMultiplier: Float = 1.0f,
    onUpdateArabicSize: ((Float) -> Unit)? = null,
) {
    val appLocale = LocalAppLocale.current
    val min = ReaderTextSizeUtils.TEXT_SIZE_MIN_PROGRESS.toFloat()
    val tafsirMax = ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS.toFloat()
    val arabicMax = ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS_ARABIC.toFloat()

    var tafsirProgress by remember(textSizeMultiplier) {
        mutableFloatStateOf((textSizeMultiplier * 100f).coerceIn(min, tafsirMax))
    }
    var arabicProgress by remember(arabicSizeMultiplier) {
        mutableFloatStateOf((arabicSizeMultiplier * 100f).coerceIn(min, arabicMax))
    }

    BottomSheet(
        isOpen = isOpen,
        onDismiss = onDismiss,
        icon = Res.drawable.icon_font_size,
        title = stringResource(if (onUpdateArabicSize != null) Res.string.textSizes else Res.string.titleReaderTextSizeTafsir),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (onUpdateArabicSize != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.strTitleReaderTextSizeArabic),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = appLocale.format("%d%%", arabicProgress.roundToInt()),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Slider(
                        value = arabicProgress,
                        onValueChange = { raw ->
                            val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(
                                ReaderTextSizeUtils.TEXT_SIZE_MIN_PROGRESS,
                                ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS_ARABIC,
                            )
                            arabicProgress = snapped.toFloat()
                            val newMult = ReaderTextSizeUtils.calculateMultiplier(
                                progress = snapped,
                                min = ReaderTextSizeUtils.TEXT_SIZE_MIN_PROGRESS,
                                max = ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS_ARABIC,
                            )
                            if (newMult != arabicSizeMultiplier) {
                                onUpdateArabicSize(newMult)
                            }
                        },
                        valueRange = min..arabicMax,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    ArabicSizePresetRow(
                        currentMultiplier = arabicProgress / 100f,
                        onSelectMultiplier = { mult ->
                            arabicProgress = (mult * 100f).coerceIn(min, arabicMax)
                            onUpdateArabicSize(mult)
                        },
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.titleReaderTextSizeTafsir),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = appLocale.format("%d%%", tafsirProgress.roundToInt()),
                        modifier = Modifier.width(50.dp),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Slider(
                    value = tafsirProgress,
                    onValueChange = { raw ->
                        val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(
                            ReaderTextSizeUtils.TEXT_SIZE_MIN_PROGRESS,
                            ReaderTextSizeUtils.TEXT_SIZE_MAX_PROGRESS,
                        )
                        tafsirProgress = snapped.toFloat()
                        val newMultiplier = ReaderTextSizeUtils.calculateMultiplier(snapped)
                        if (newMultiplier != textSizeMultiplier) {
                            onUpdateTextSize(newMultiplier)
                        }
                    },
                    valueRange = min..tafsirMax,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
