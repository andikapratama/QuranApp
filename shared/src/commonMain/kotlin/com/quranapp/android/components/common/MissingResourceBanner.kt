package com.quranapp.android.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_close
import com.quranapp.android.generated.resources.dr_icon_info
import com.quranapp.android.generated.resources.strLabelClose
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Actionable inline notice shown whenever a feature fails because a required resource
 * (recitation audio, word timings, WBW audio, offline tafsir, etc.) is missing or unreachable.
 *
 * Always pairs the explanation with one or two direct 1-tap remediation CTAs instead of
 * leaving the user at a dead-end toast or snackbar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MissingResourceBanner(
    message: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier,
    primaryActionIcon: DrawableResource? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    tertiaryActionLabel: String? = null,
    onTertiaryAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val isDark = ThemeUtils.observeDarkTheme()
    val shape = RoundedCornerShape(12.dp)
    val bgColor = if (isDark) {
        colorScheme.errorContainer.alpha(0.32f)
    } else {
        Color(0xFFFFF8F6)
    }
    val borderColor = colorScheme.error.alpha(if (isDark) 0.42f else 0.28f)
    val titleColor = if (isDark) colorScheme.onSurface else colorScheme.onSurface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor, shape)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.dr_icon_info),
                contentDescription = null,
                tint = colorScheme.error,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(16.dp),
            )
            Text(
                text = message,
                style = typography.bodySmall,
                color = titleColor,
                modifier = Modifier.weight(1f),
            )
            if (onDismiss != null) {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_close),
                    contentDescription = stringResource(Res.string.strLabelClose),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(2.dp),
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Primary CTA (solid pill)
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colorScheme.primary)
                    .clickable(onClick = onPrimaryAction)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (primaryActionIcon != null) {
                    Icon(
                        painter = painterResource(primaryActionIcon),
                        contentDescription = null,
                        tint = colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = primaryActionLabel,
                    style = typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onPrimary,
                )
            }

            // Secondary CTA (outlined pill)
            if (secondaryActionLabel != null && onSecondaryAction != null) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isDark) colorScheme.surfaceContainer else Color.White)
                        .border(1.dp, colorScheme.outlineVariant.alpha(0.8f), CircleShape)
                        .clickable(onClick = onSecondaryAction)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = secondaryActionLabel,
                        style = typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                    )
                }
            }

            // Optional tertiary CTA (subtle outlined pill)
            if (tertiaryActionLabel != null && onTertiaryAction != null) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isDark) colorScheme.surfaceContainer else Color.White)
                        .border(1.dp, colorScheme.outlineVariant.alpha(0.8f), CircleShape)
                        .clickable(onClick = onTertiaryAction)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tertiaryActionLabel,
                        style = typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
