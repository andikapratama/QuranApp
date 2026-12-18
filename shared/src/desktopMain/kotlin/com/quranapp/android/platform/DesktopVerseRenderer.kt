package com.quranapp.android.platform

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import coil3.BitmapImage
import coil3.Image
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.logo_dark
import com.quranapp.android.generated.resources.logo_light
import com.quranapp.android.generated.resources.noto_nastaliq_urdu_regular
import com.quranapp.android.resources.DesktopComposeResourceFiles
import com.quranapp.android.utils.reader.FontResolver
import com.quranapp.android.utils.reader.atlas.AtlasBitmap
import com.quranapp.android.utils.share.LogoVariant
import com.quranapp.android.utils.share.TemplateHorizontalAlignment
import okio.buffer
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorFilter
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Data
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.Image as SkiaImage
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode
import org.jetbrains.skia.Typeface
import org.jetbrains.skia.paragraph.Alignment
import org.jetbrains.skia.paragraph.Direction
import org.jetbrains.skia.paragraph.FontCollection
import org.jetbrains.skia.paragraph.Paragraph
import org.jetbrains.skia.paragraph.ParagraphBuilder
import org.jetbrains.skia.paragraph.ParagraphStyle
import org.jetbrains.skia.paragraph.TextStyle
import org.jetbrains.skia.paragraph.TypefaceFontProvider
import java.text.Bidi
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil
import kotlin.math.max

class DesktopVerseBitmap(val bitmap: Bitmap) : VerseBitmap

private class DesktopVerseTextPaint(
    val typeface: Typeface?,
    val familyName: String,
    val color: Int,
) : VerseTextPaint

private class DesktopVerseTextLayout(
    val paragraph: Paragraph,
    override val pixelHeight: Int,
) : VerseTextLayout

private class DesktopVerseLogo(val image: SkiaImage) : VerseLogo {
    override val pixelWidth: Int get() = image.width
    override val pixelHeight: Int get() = image.height
}

private class DesktopVerseCanvas : VerseCanvas {
    private var target: Canvas? = null
    private val paint = Paint().apply { isAntiAlias = true }
    private val atlasPaint = Paint().apply { isAntiAlias = true }

    inline fun withTarget(canvas: Canvas, block: (VerseCanvas) -> Unit) {
        target = canvas
        try {
            block(this)
        } finally {
            target = null
        }
    }

    override fun save() {
        target?.save()
    }

    override fun restore() {
        target?.restore()
    }

    override fun translate(dx: Float, dy: Float) {
        target?.translate(dx, dy)
    }

    override fun clipRect(left: Float, top: Float, right: Float, bottom: Float) {
        target?.clipRect(Rect.makeLTRB(left, top, right, bottom))
    }

    override fun drawRect(left: Float, top: Float, right: Float, bottom: Float, color: Int) {
        val canvas = target ?: return
        paint.color = color
        paint.colorFilter = null
        paint.alpha = (color ushr 24) and 0xFF
        canvas.drawRect(Rect.makeLTRB(left, top, right, bottom), paint)
    }

    override fun drawBackground(image: Image, dstWidth: Int, dstHeight: Int): Boolean {
        val canvas = target ?: return false
        val bmp = (image as? BitmapImage)?.bitmap ?: return false
        if (bmp.isClosed || bmp.width <= 0 || bmp.height <= 0) return false

        val srcW = bmp.width.toFloat()
        val srcH = bmp.height.toFloat()
        val scale = max(dstWidth / srcW, dstHeight / srcH)
        val cropW = dstWidth / scale
        val cropH = dstHeight / scale
        val left = (srcW - cropW) / 2f
        val top = (srcH - cropH) / 2f

        val skImg = SkiaImage.makeFromBitmap(bmp)
        return try {
            canvas.drawImageRect(
                skImg,
                Rect.makeLTRB(left, top, left + cropW, top + cropH),
                Rect.makeLTRB(0f, 0f, dstWidth.toFloat(), dstHeight.toFloat()),
                SamplingMode.LINEAR,
                null,
                strict = true,
            )
            true
        } finally {
            skImg.close()
        }
    }

    override fun drawTextLayout(layout: VerseTextLayout) {
        val canvas = target ?: return
        (layout as DesktopVerseTextLayout).paragraph.paint(canvas, 0f, 0f)
    }

    override fun beginAtlasBlock(color: Int) {
        atlasPaint.colorFilter = ColorFilter.makeBlend(color, BlendMode.SRC_IN)
    }

    override fun drawAtlasGlyph(
        texture: AtlasBitmap,
        srcX: Int,
        srcY: Int,
        srcW: Int,
        srcH: Int,
        dstLeft: Float,
        dstTop: Float,
        dstRight: Float,
        dstBottom: Float,
    ) {
        val canvas = target ?: return
        if (texture.isRecycled()) return
        val skImg = SkiaImage.makeFromBitmap(texture.bitmap)
        try {
            canvas.drawImageRect(
                skImg,
                Rect.makeLTRB(srcX.toFloat(), srcY.toFloat(), (srcX + srcW).toFloat(), (srcY + srcH).toFloat()),
                Rect.makeLTRB(dstLeft, dstTop, dstRight, dstBottom),
                SamplingMode.LINEAR,
                atlasPaint,
                strict = true,
            )
        } finally {
            skImg.close()
        }
    }

    override fun drawLogo(
        logo: VerseLogo,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        alpha: Int,
    ) {
        val canvas = target ?: return
        val skImg = (logo as DesktopVerseLogo).image
        val logoPaint = Paint().apply {
            isAntiAlias = true
            this.alpha = alpha.coerceIn(0, 255)
        }
        canvas.drawImageRect(
            skImg,
            Rect.makeLTRB(0f, 0f, skImg.width.toFloat(), skImg.height.toFloat()),
            Rect.makeLTRB(left, top, right, bottom),
            SamplingMode.LINEAR,
            logoPaint,
            strict = true,
        )
    }
}

class DesktopVerseRenderer : VerseRenderer {
    private val logoCache = ConcurrentHashMap<LogoVariant, DesktopVerseLogo>()
    private val fontProvider = TypefaceFontProvider()
    private val registeredFamilies = ConcurrentHashMap<String, Typeface>()
    private val fontCollection: FontCollection by lazy {
        FontCollection().apply {
            setDefaultFontManager(FontMgr.default)
            setAssetFontManager(fontProvider)
        }
    }

    override fun createCanvas(): VerseCanvas = DesktopVerseCanvas()

    override fun isRtlText(text: String): Boolean {
        return Bidi.requiresBidi(text.toCharArray(), 0, text.length) &&
            Bidi(text, Bidi.DIRECTION_DEFAULT_LEFT_TO_RIGHT).baseIsLeftToRight().not()
    }

    override fun createArabicTextPaint(
        script: String,
        pageNo: Int,
        isLightText: Boolean,
        color: Int,
    ): VerseTextPaint {
        val familyKey = "arabic_${script}_${pageNo}_$isLightText"
        val tf = registeredFamilies.getOrPut(familyKey) {
            val loaded = runCatching {
                FontResolver.openQuranArabicFont(script, pageNo, isLightText)?.buffer()?.use { src ->
                    val bytes = src.readByteArray()
                    FontMgr.default.makeFromData(Data.makeFromBytes(bytes))
                }
            }.getOrNull()
            if (loaded != null) {
                fontProvider.registerTypeface(loaded, familyKey)
                loaded
            } else {
                Typeface.makeEmpty()
            }
        }
        return DesktopVerseTextPaint(
            typeface = tf.takeIf { it.unitsPerEm > 0 },
            familyName = familyKey,
            color = color,
        )
    }

    override fun createUrduTextPaint(color: Int): VerseTextPaint {
        val familyKey = "urdu_noto_nastaliq"
        val tf = registeredFamilies.getOrPut(familyKey) {
            val loaded = DesktopComposeResourceFiles.typeface(Res.font.noto_nastaliq_urdu_regular)
            fontProvider.registerTypeface(loaded, familyKey)
            loaded
        }
        return DesktopVerseTextPaint(tf, familyKey, color)
    }

    override fun createDefaultTextPaint(color: Int): VerseTextPaint {
        return DesktopVerseTextPaint(typeface = null, familyName = "Sans-Serif", color = color)
    }

    override fun createTextLayout(
        text: String,
        paint: VerseTextPaint,
        fontSizePx: Float,
        lineHeightMultiplier: Float,
        widthPx: Int,
        alignment: TemplateHorizontalAlignment,
        isRtl: Boolean,
        isUrdu: Boolean,
    ): VerseTextLayout {
        val p = paint as DesktopVerseTextPaint
        val skiaAlign = when (alignment) {
            TemplateHorizontalAlignment.START -> Alignment.START
            TemplateHorizontalAlignment.CENTER -> Alignment.CENTER
            TemplateHorizontalAlignment.END -> Alignment.END
        }
        val paraStyle = ParagraphStyle().apply {
            this.alignment = skiaAlign
            this.direction = if (isRtl) Direction.RTL else Direction.LTR
        }
        val textStyle = TextStyle().apply {
            this.color = p.color
            this.fontSize = fontSizePx
            this.height = lineHeightMultiplier
            if (p.typeface != null) {
                this.fontFamilies = arrayOf(p.familyName)
            }
        }
        val paragraph = ParagraphBuilder(paraStyle, fontCollection).use { builder ->
            builder.pushStyle(textStyle)
            builder.addText(text)
            builder.popStyle()
            builder.build()
        }
        paragraph.layout(widthPx.coerceAtLeast(1).toFloat())
        return DesktopVerseTextLayout(
            paragraph = paragraph,
            pixelHeight = ceil(paragraph.height).toInt().coerceAtLeast(1),
        )
    }

    override fun loadLogo(variant: LogoVariant): VerseLogo? {
        return logoCache[variant] ?: runCatching {
            val res = when (variant) {
                LogoVariant.LIGHT -> Res.drawable.logo_light
                LogoVariant.DARK -> Res.drawable.logo_dark
            }
            val bytes = DesktopComposeResourceFiles.drawableBytes(res)
            val img = SkiaImage.makeFromEncoded(bytes)
            DesktopVerseLogo(img).also { logoCache[variant] = it }
        }.getOrNull()
    }

    override fun clearLogoCache() {
        logoCache.values.forEach { runCatching { it.image.close() } }
        logoCache.clear()
    }

    override fun isImageRenderable(image: Image?): Boolean {
        val bmp = (image as? BitmapImage)?.bitmap ?: return false
        return !bmp.isClosed && bmp.width > 0 && bmp.height > 0
    }

    override fun drawPreview(
        drawScope: DrawScope,
        canvasWidth: Int,
        canvasHeight: Int,
        renderCanvas: VerseCanvas,
        block: (VerseCanvas) -> Unit,
    ) {
        if (canvasWidth <= 0 || canvasHeight <= 0) return
        val desktopCanvas = renderCanvas as DesktopVerseCanvas
        val scaleX = drawScope.size.width / canvasWidth.toFloat()
        val scaleY = drawScope.size.height / canvasHeight.toFloat()
        drawScope.drawIntoCanvas { composeCanvas ->
            val native = composeCanvas.nativeCanvas
            native.save()
            native.scale(scaleX, scaleY)
            desktopCanvas.withTarget(native, block)
            native.restore()
        }
    }

    override fun renderToBitmap(
        width: Int,
        height: Int,
        renderCanvas: VerseCanvas,
        block: (VerseCanvas) -> Unit,
    ): VerseBitmap? {
        if (width <= 0 || height <= 0) return null
        val desktopCanvas = renderCanvas as DesktopVerseCanvas
        val bitmap = Bitmap()
        if (!bitmap.allocPixels(
                ImageInfo(width, height, ColorType.N32, ColorAlphaType.PREMUL),
            )
        ) {
            bitmap.close()
            return null
        }
        Canvas(bitmap).use { skiaCanvas ->
            desktopCanvas.withTarget(skiaCanvas, block)
        }
        return DesktopVerseBitmap(bitmap)
    }
}
