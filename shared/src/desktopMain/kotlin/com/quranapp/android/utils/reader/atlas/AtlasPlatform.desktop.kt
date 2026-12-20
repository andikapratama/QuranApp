package com.quranapp.android.utils.reader.atlas

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorFilter
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode
import java.util.WeakHashMap
import javax.swing.SwingUtilities

actual class AtlasBitmap(
    val bitmap: Bitmap,
) {
    actual fun getWidth(): Int = if (bitmap.isClosed) 0 else bitmap.width

    actual fun getHeight(): Int = if (bitmap.isClosed) 0 else bitmap.height

    actual fun isRecycled(): Boolean = bitmap.isClosed

    override fun equals(other: Any?): Boolean =
        this === other || (other is AtlasBitmap && bitmap === other.bitmap)

    override fun hashCode(): Int = System.identityHashCode(bitmap)
}

internal actual fun AtlasPixels.platformBitmap(): AtlasBitmap = atlasBitmap

internal actual fun AtlasBitmap.toComposeImage(): ImageBitmap = bitmap.asComposeImageBitmap()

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
        if (source.isRecycled()) return@AtlasSurface
        val img = Image.makeFromBitmap(source.bitmap)
        try {
            canvas.drawImageRect(
                img,
                Rect.makeLTRB(srcLeft.toFloat(), srcTop.toFloat(), srcRight.toFloat(), srcBottom.toFloat()),
                Rect.makeLTRB(dstLeft.toFloat(), dstTop.toFloat(), dstRight.toFloat(), dstBottom.toFloat()),
                SamplingMode.LINEAR,
                paint,
                strict = true,
            )
        } finally {
            img.close()
        }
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
    if (!bitmap.isClosed) {
        bitmap.close()
    }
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
