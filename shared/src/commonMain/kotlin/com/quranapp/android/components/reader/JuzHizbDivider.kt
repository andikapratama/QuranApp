package com.quranapp.android.components.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.labelHizbNo
import com.quranapp.android.generated.resources.strLabelJuzNo
import com.quranapp.android.theme.alpha
import org.jetbrains.compose.resources.stringResource

/**
 * Centered inline divider marking the start of a Juz (1..30) and/or Hizb (1..60)
 * inside both Guided Mode and Study Mode readers.
 */
@Composable
fun JuzHizbDivider(
    juzNo: Int?,
    hizbNo: Int?,
    modifier: Modifier = Modifier,
) {
    val juzLabel = juzNo?.takeIf { it > 0 }?.let { stringResource(Res.string.strLabelJuzNo, it) }
    val hizbLabel = hizbNo?.takeIf { it > 0 }?.let { stringResource(Res.string.labelHizbNo, it) }

    val label = when {
        juzLabel != null && hizbLabel != null -> "$juzLabel · $hizbLabel"
        juzLabel != null -> juzLabel
        hizbLabel != null -> hizbLabel
        else -> return
    }

    val isJuzBoundary = juzLabel != null
    val lineColor = colorScheme.outlineVariant.alpha(if (isJuzBoundary) 0.75f else 0.55f)
    val badgeBg = if (isJuzBoundary) {
        colorScheme.primaryContainer.alpha(0.55f)
    } else {
        colorScheme.surfaceContainerLow
    }
    val badgeBorder = if (isJuzBoundary) {
        colorScheme.primary.alpha(0.28f)
    } else {
        colorScheme.outlineVariant.alpha(0.65f)
    }
    val textColor = if (isJuzBoundary) colorScheme.primary else colorScheme.onSurfaceVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = lineColor,
        )

        Surface(
            shape = CircleShape,
            color = badgeBg,
            border = BorderStroke(1.dp, badgeBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = "۞",
                    style = typography.labelMedium,
                    color = colorScheme.primary,
                )
                Text(
                    text = label,
                    style = typography.labelMedium,
                    fontWeight = if (isJuzBoundary) FontWeight.SemiBold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1,
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = lineColor,
        )
    }
}
