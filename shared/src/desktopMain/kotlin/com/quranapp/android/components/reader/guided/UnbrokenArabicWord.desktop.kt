package com.quranapp.android.components.reader.guided

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle

internal actual class UnbrokenArabicShapedWord {
    actual val advanceWidthPx: Float = 0f
}

internal actual fun supportsUnbrokenArabicShaping(): Boolean = false

@Composable
internal actual fun rememberUnbrokenArabicShapedWord(
    annotated: AnnotatedString,
    arabicTextStyle: TextStyle,
    defaultColor: Color,
    singleColorOverride: Color?,
): UnbrokenArabicShapedWord? = null

internal actual fun DrawScope.drawUnbrokenArabicShapedWord(
    shaped: UnbrokenArabicShapedWord,
    leftX: Float,
    baselineY: Float,
    dstOut: Boolean,
    strokeWidthPx: Float,
) {
    // Desktop (Skia/SkParagraph) already shapes multi-color AnnotatedStrings in a single unbroken HarfBuzz run.
}
