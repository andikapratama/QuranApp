package com.quranapp.android.components.reader

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import com.quranapp.android.db.entities.quran.AyahWordEntity
import com.quranapp.android.utils.reader.atlas.AtlasGlyphPlacement
import com.quranapp.android.utils.reader.atlas.LocalQuranAtlasBundle
import kotlin.math.roundToInt

/**
 * Renders a single Quranic word without mid-word wrapping or clipping.
 *
 * Uses a single-pass custom [Layout] that measures the word at its natural single-line width:
 * - When the word fits within `constraints.maxWidth` (99.9% of words), places it directly
 *   with zero scaling and zero graphics-layer overhead.
 * - When an extra-long word at large zoom (e.g. 300% on a compact phone) exceeds the available
 *   container width, smoothly scales that word down to fit `constraints.maxWidth` while
 *   preserving HarfBuzz cursive shaping and proportionally scaled [FirstBaseline].
 */
@Composable
fun QuranWordText(
    modifier: Modifier = Modifier,
    word: AyahWordEntity,
    atlasPlacements: List<AtlasGlyphPlacement>?,
    style: TextStyle = TextStyle.Default,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    onAtlasLayout: ((QuranAtlasLayout) -> Unit)? = null,
) {
    val bundle = LocalQuranAtlasBundle.current

    Layout(
        modifier = modifier,
        content = {
            if (bundle != null && !atlasPlacements.isNullOrEmpty()) {
                QuranAtlasText(
                    placements = atlasPlacements,
                    bundle = bundle,
                    fontSize = style.fontSize,
                    lineHeight = style.lineHeight,
                    color = style.color,
                    onAtlasLayout = onAtlasLayout,
                )
            } else {
                Text(
                    text = word.text,
                    style = style,
                    maxLines = 1,
                    softWrap = false,
                    onTextLayout = onTextLayout ?: {},
                )
            }
        },
    ) { measurables, constraints ->
        val measurable = measurables.first()
        val unbounded = constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity)
        val placeable = measurable.measure(unbounded)
        val rawBaseline = placeable[FirstBaseline]
        val maxW = if (constraints.hasBoundedWidth && constraints.maxWidth > 0) {
            constraints.maxWidth
        } else {
            Int.MAX_VALUE
        }

        if (placeable.width <= maxW) {
            val width = placeable.width.coerceAtLeast(constraints.minWidth)
            val height = placeable.height.coerceIn(constraints.minHeight, constraints.maxHeight)
            val lines: Map<AlignmentLine, Int> = if (rawBaseline != AlignmentLine.Unspecified) {
                mapOf(FirstBaseline to rawBaseline)
            } else {
                emptyMap()
            }
            layout(width, height, lines) {
                placeable.place(0, 0)
            }
        } else {
            val scale = maxW.toFloat() / placeable.width.toFloat()
            val scaledH = (placeable.height * scale).roundToInt()
                .coerceAtLeast(1)
                .coerceIn(constraints.minHeight, constraints.maxHeight)
            val lines: Map<AlignmentLine, Int> = if (rawBaseline != AlignmentLine.Unspecified) {
                mapOf(FirstBaseline to (rawBaseline * scale).roundToInt())
            } else {
                emptyMap()
            }
            layout(maxW, scaledH, lines) {
                placeable.placeWithLayer(0, 0) {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
            }
        }
    }
}
