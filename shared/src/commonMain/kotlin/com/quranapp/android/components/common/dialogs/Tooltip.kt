package com.quranapp.android.components.common.dialogs

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quranapp.android.platform.Platform

enum class SimpleTooltipPosition {
    Above,
    Below,
    Start,
    End,
    Left,
    Right,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleTooltip(
    text: String,
    position: SimpleTooltipPosition = SimpleTooltipPosition.Below,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    // Touch-first devices have no hover tooltips; skip Material3 TooltipBox allocation
    // to keep LazyColumn scrolling (e.g. 5 action buttons per verse) within an 8.3ms 120Hz budget.
    if (text.isEmpty() || !enabled || !Platform.environment.isDesktop) {
        content()
        return
    }

    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            positioning = when (position) {
                SimpleTooltipPosition.Above -> TooltipAnchorPosition.Above
                SimpleTooltipPosition.Below -> TooltipAnchorPosition.Below
                SimpleTooltipPosition.Start -> TooltipAnchorPosition.Start
                SimpleTooltipPosition.End -> TooltipAnchorPosition.End
                SimpleTooltipPosition.Left -> TooltipAnchorPosition.Left
                SimpleTooltipPosition.Right -> TooltipAnchorPosition.Right
            },
            12.dp
        ),
        tooltip = {
            PlainTooltip {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
        },
        state = rememberTooltipState(),
        content = content,
    )
}
