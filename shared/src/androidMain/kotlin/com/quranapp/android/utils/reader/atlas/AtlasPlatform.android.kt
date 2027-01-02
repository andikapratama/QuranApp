package com.quranapp.android.utils.reader.atlas

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.core.graphics.createBitmap
import java.io.ByteArrayOutputStream
import java.util.WeakHashMap
import android.graphics.Bitmap as AndroidBitmap

private object AndroidAtlasDrawCache {
    private var cachedArgb: Int = 0
    private var cachedPaint: Paint? = null
    val srcRect = Rect()
    val dstRect = Rect()

    fun paintFor(argbColor: Int): Paint {
        val existing = cachedPaint
        if (existing != null && cachedArgb == argbColor) {
            return existing
        }
        val created = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(argbColor, PorterDuff.Mode.SRC_IN)
        }
        cachedArgb = argbColor
        cachedPaint = created
        return created
    }
}

actual typealias AtlasBitmap = AndroidBitmap

internal actual fun AtlasPixels.platformBitmap(): AtlasBitmap = bitmap

internal actual fun AtlasBitmap.toComposeImage(): ImageBitmap = asImageBitmap()

internal actual fun DrawScope.drawAtlasGlyphBatch(
    bundle: QuranAtlasBundle,
    glyphs: List<AtlasDrawGlyph>,
    shiftX: Int,
    shiftY: Int,
    argbColor: Int,
) {
    val onlyPage = bundle.onlyTextureIndex
    val sharedPage = if (onlyPage != null) bundle.cachedBitmap(onlyPage)?.takeUnless { it.isRecycled } else null
    val nativeCanvas = drawContext.canvas.nativeCanvas
    val paint = AndroidAtlasDrawCache.paintFor(argbColor)
    val srcRect = AndroidAtlasDrawCache.srcRect
    val dstRect = AndroidAtlasDrawCache.dstRect

    for (i in glyphs.indices) {
        val glyph = glyphs[i]
        val page = if (sharedPage != null && glyph.pageIndex == onlyPage) {
            sharedPage
        } else {
            bundle.cachedBitmap(glyph.pageIndex)?.takeUnless { it.isRecycled }
        } ?: continue

        val srcW = glyph.srcR - glyph.srcL
        val srcH = glyph.srcB - glyph.srcT
        if (
            glyph.srcL < 0 ||
            glyph.srcT < 0 ||
            glyph.srcR > page.width ||
            glyph.srcB > page.height ||
            srcW <= 0 ||
            srcH <= 0
        ) {
            continue
        }

        srcRect.set(glyph.srcL, glyph.srcT, glyph.srcR, glyph.srcB)
        dstRect.set(
            glyph.dstL + shiftX,
            glyph.dstT + shiftY,
            glyph.dstR + shiftX,
            glyph.dstB + shiftY,
        )
        nativeCanvas.drawBitmap(page, srcRect, dstRect, paint)
    }
}

internal actual fun createAtlasBitmap(width: Int, height: Int): AtlasBitmap =
    createBitmap(width, height)

internal actual fun AtlasBitmap.atlasSurface(argbColor: Int): AtlasSurface {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = PorterDuffColorFilter(argbColor, PorterDuff.Mode.SRC_IN)
    }
    val canvas = Canvas(this)

    return AtlasSurface { source, srcLeft, srcTop, srcRight, srcBottom, dstLeft, dstTop, dstRight, dstBottom ->
        canvas.drawBitmap(
            source,
            Rect(srcLeft, srcTop, srcRight, srcBottom),
            Rect(dstLeft, dstTop, dstRight, dstBottom),
            paint,
        )
    }
}

internal actual fun AtlasBitmap.encodePng(): ByteArray? {
    val out = ByteArrayOutputStream(getWidth() * getHeight() / 4)

    if (!compress(AndroidBitmap.CompressFormat.PNG, 100, out)) {
        return null
    }

    return out.toByteArray()
}

internal actual fun AtlasBitmap.recycleAtlas() {
    if (!isRecycled) {
        recycle()
    }
}

internal actual class PlacementCache actual constructor() {
    private val cache = LruCache<String, List<AtlasGlyphPlacement>>(MAX_ENTRIES)

    actual fun get(key: String): List<AtlasGlyphPlacement>? = cache.get(key)

    actual fun contains(key: String): Boolean = cache.get(key) != null

    actual fun getOrInsert(
        key: String,
        value: List<AtlasGlyphPlacement>,
    ): List<AtlasGlyphPlacement> {
        synchronized(cache) {
            cache.get(key)?.let { return it }
            cache.put(key, value)
            return value
        }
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
    private val handler = Handler(Looper.getMainLooper())

    actual fun post(block: () -> Unit) {
        handler.post(block)
    }
}
