package com.quranapp.android.utils.reader.atlas

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorFilter
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode
import java.util.WeakHashMap
import javax.swing.SwingUtilities

private val ATLAS_DRAW_SAMPLING: SamplingMode = FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR)

private object DesktopAtlasPaintCache {
    private var cachedArgb: Int = 0
    private var cachedPaint: Paint? = null

    fun paintFor(argbColor: Int): Paint {
        val existing = cachedPaint
        if (existing != null && cachedArgb == argbColor && !existing.isClosed) {
            return existing
        }
        existing?.close()
        val created = Paint().apply {
            isAntiAlias = true
            colorFilter = ColorFilter.makeBlend(argbColor, BlendMode.SRC_IN)
        }
        cachedArgb = argbColor
        cachedPaint = created
        return created
    }
}

actual class AtlasBitmap(
    val bitmap: Bitmap,
) {
    @Volatile
    private var cachedImage: Image? = null

    actual fun getWidth(): Int = if (bitmap.isClosed) 0 else bitmap.width

    actual fun getHeight(): Int = if (bitmap.isClosed) 0 else bitmap.height

    actual fun isRecycled(): Boolean = bitmap.isClosed

    internal fun skiaImageOrNull(): Image? {
        if (bitmap.isClosed) return null
        cachedImage?.let { img ->
            if (!img.isClosed) return img
        }
        synchronized(this) {
            if (bitmap.isClosed) return null
            cachedImage?.let { img ->
                if (!img.isClosed) return img
            }
            if (!bitmap.isImmutable) {
                bitmap.setImmutable()
            }
            return Image.makeFromBitmap(bitmap).also { cachedImage = it }
        }
    }

    internal fun closeResources() {
        synchronized(this) {
            cachedImage?.let { img ->
                if (!img.isClosed) img.close()
            }
            cachedImage = null
            if (!bitmap.isClosed) {
                bitmap.close()
            }
        }
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is AtlasBitmap && bitmap === other.bitmap)

    override fun hashCode(): Int = System.identityHashCode(bitmap)
}

internal actual fun AtlasPixels.platformBitmap(): AtlasBitmap = atlasBitmap

internal actual fun AtlasBitmap.toComposeImage(): ImageBitmap {
    if (!bitmap.isClosed && !bitmap.isImmutable) {
        bitmap.setImmutable()
    }
    return bitmap.asComposeImageBitmap()
}

internal actual fun DrawScope.drawAtlasGlyphBatch(
    bundle: QuranAtlasBundle,
    glyphs: List<AtlasDrawGlyph>,
    shiftX: Int,
    shiftY: Int,
    argbColor: Int,
) {
    val onlyPage = bundle.onlyTextureIndex
    val sharedPage = if (onlyPage != null) bundle.cachedBitmap(onlyPage)?.takeUnless { it.isRecycled() } else null
    val sharedImage = sharedPage?.skiaImageOrNull()
    val skiaCanvas = drawContext.canvas.nativeCanvas
    val paint = DesktopAtlasPaintCache.paintFor(argbColor)

    for (i in glyphs.indices) {
        val glyph = glyphs[i]
        val page = if (sharedPage != null && glyph.pageIndex == onlyPage) {
            sharedPage
        } else {
            bundle.cachedBitmap(glyph.pageIndex)?.takeUnless { it.isRecycled() }
        } ?: continue

        val srcW = glyph.srcR - glyph.srcL
        val srcH = glyph.srcB - glyph.srcT
        if (
            glyph.srcL < 0 ||
            glyph.srcT < 0 ||
            glyph.srcR > page.getWidth() ||
            glyph.srcB > page.getHeight() ||
            srcW <= 0 ||
            srcH <= 0
        ) {
            continue
        }

        val img = if (page === sharedPage && sharedImage != null) {
            sharedImage
        } else {
            page.skiaImageOrNull()
        } ?: continue

        skiaCanvas.drawImageRect(
            img,
            Rect.makeLTRB(
                glyph.srcL.toFloat(),
                glyph.srcT.toFloat(),
                glyph.srcR.toFloat(),
                glyph.srcB.toFloat(),
            ),
            Rect.makeLTRB(
                (glyph.dstL + shiftX).toFloat(),
                (glyph.dstT + shiftY).toFloat(),
                (glyph.dstR + shiftX).toFloat(),
                (glyph.dstB + shiftY).toFloat(),
            ),
            ATLAS_DRAW_SAMPLING,
            paint,
            strict = true,
        )
    }
}

internal actual fun createAtlasBitmap(width: Int, height: Int): AtlasBitmap {
    val bmp = Bitmap()
    bmp.allocPixels(
        ImageInfo(
            width = width.coerceAtLeast(1),
            height = height.coerceAtLeast(1),
            colorType = ColorType.N32,
            alphaType = ColorAlphaType.PREMUL,
        ),
    )
    return AtlasBitmap(bmp)
}

internal actual fun AtlasBitmap.atlasSurface(argbColor: Int): AtlasSurface {
    val paint = Paint().apply {
        isAntiAlias = true
        colorFilter = ColorFilter.makeBlend(argbColor, BlendMode.SRC_IN)
    }
    val canvas = Canvas(bitmap)

    return AtlasSurface { source, srcLeft, srcTop, srcRight, srcBottom, dstLeft, dstTop, dstRight, dstBottom ->
        val img = source.skiaImageOrNull() ?: return@AtlasSurface
        canvas.drawImageRect(
            img,
            Rect.makeLTRB(srcLeft.toFloat(), srcTop.toFloat(), srcRight.toFloat(), srcBottom.toFloat()),
            Rect.makeLTRB(dstLeft.toFloat(), dstTop.toFloat(), dstRight.toFloat(), dstBottom.toFloat()),
            SamplingMode.LINEAR,
            paint,
            strict = true,
        )
    }
}

internal actual fun AtlasBitmap.encodePng(): ByteArray? {
    if (isRecycled()) return null
    val img = Image.makeFromBitmap(bitmap)
    return try {
        img.encodeToData(EncodedImageFormat.PNG)?.bytes
    } finally {
        img.close()
    }
}

internal actual fun AtlasBitmap.recycleAtlas() {
    closeResources()
}

internal actual class PlacementCache actual constructor() {
    private val cache = object : LinkedHashMap<String, List<AtlasGlyphPlacement>>(128, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<AtlasGlyphPlacement>>?): Boolean {
            return size > MAX_ENTRIES
        }
    }

    actual fun get(key: String): List<AtlasGlyphPlacement>? = synchronized(cache) { cache[key] }

    actual fun contains(key: String): Boolean = synchronized(cache) { cache.containsKey(key) }

    actual fun getOrInsert(
        key: String,
        value: List<AtlasGlyphPlacement>,
    ): List<AtlasGlyphPlacement> = synchronized(cache) {
        cache[key]?.let { return it }
        cache[key] = value
        value
    }

    private companion object {
        const val MAX_ENTRIES = 4096
    }
}

internal actual class AtlasSignalMap actual constructor() {
    private val map = WeakHashMap<QuranAtlasBundle, AtlasDrawSignal>()

    actual fun getOrPut(
        bundle: QuranAtlasBundle,
        create: () -> AtlasDrawSignal,
    ): AtlasDrawSignal {
        synchronized(map) {
            map[bundle]?.let { return it }
            val created = create()
            map[bundle] = created
            return created
        }
    }
}

internal actual class MainPoster actual constructor() {
    actual fun post(block: () -> Unit) {
        SwingUtilities.invokeLater(block)
    }
}
