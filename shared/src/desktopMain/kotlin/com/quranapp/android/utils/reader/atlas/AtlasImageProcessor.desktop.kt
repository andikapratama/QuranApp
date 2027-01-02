package com.quranapp.android.utils.reader.atlas

import okio.Path
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

actual class AtlasPixels(
    val bitmap: Bitmap,
) {
    actual val width: Int = bitmap.width
    actual val height: Int = bitmap.height
    internal val atlasBitmap: AtlasBitmap = AtlasBitmap(bitmap)
}

internal actual fun AtlasPixels.release() {
    atlasBitmap.recycleAtlas()
}

internal actual fun decodeAtlasPage(
    file: Path,
    width: Int,
    height: Int,
    colorType: Int,
): AtlasPixels? {
    if (width <= 0 || height <= 0) return null

    return try {
        val bytes = file.toFile().readBytes()
        val image = Image.makeFromEncoded(bytes)
        try {
            val w = image.width
            val h = image.height

            if (colorType == 4 || colorType == 6) {
                val info = ImageInfo(
                    width = w,
                    height = h,
                    colorType = ColorType.N32,
                    alphaType = ColorAlphaType.PREMUL,
                )
                val rgbaBitmap = Bitmap()
                if (!rgbaBitmap.allocPixels(info)) {
                    rgbaBitmap.close()
                    return null
                }
                Canvas(rgbaBitmap).use { canvas ->
                    canvas.drawImage(image, 0f, 0f)
                }
                rgbaBitmap.setImmutable()
                return AtlasPixels(rgbaBitmap)
            }

            // Grayscale PNG (colorType 0 or 2): decode directly into a single 8-bit luminance buffer
            // (14 MB instead of ~196 MB of temporary RGBA copies) and store as an immutable ALPHA_8
            // bitmap so Skia/Metal uploads the atlas texture ONCE and reuses it across all frames.
            val grayInfo = ImageInfo(
                width = w,
                height = h,
                colorType = ColorType.GRAY_8,
                alphaType = ColorAlphaType.OPAQUE,
            )
            val grayBitmap = Bitmap()
            val alphaBytes: ByteArray? = if (grayBitmap.allocPixels(grayInfo)) {
                try {
                    val readOk = image.readPixels(grayBitmap, 0, 0)
                    if (readOk) grayBitmap.readPixels(grayInfo, w, 0, 0) else null
                } finally {
                    grayBitmap.close()
                }
            } else {
                grayBitmap.close()
                null
            }

            val finalAlphaBytes = alphaBytes ?: run {
                val info = ImageInfo(
                    width = w,
                    height = h,
                    colorType = ColorType.N32,
                    alphaType = ColorAlphaType.PREMUL,
                )
                val rgbaBitmap = Bitmap()
                if (!rgbaBitmap.allocPixels(info)) {
                    rgbaBitmap.close()
                    return null
                }
                try {
                    Canvas(rgbaBitmap).use { canvas ->
                        canvas.drawImage(image, 0f, 0f)
                    }
                    val raw = rgbaBitmap.readPixels(info, info.minRowBytes, 0, 0) ?: return null
                    val pixelCount = w * h
                    ByteArray(pixelCount) { i -> raw[i * 4] }
                } finally {
                    rgbaBitmap.close()
                }
            }

            val alphaInfo = ImageInfo(
                width = w,
                height = h,
                colorType = ColorType.ALPHA_8,
                alphaType = ColorAlphaType.PREMUL,
            )
            val alphaBitmap = Bitmap()
            if (!alphaBitmap.allocPixels(alphaInfo)) {
                alphaBitmap.close()
                return null
            }
            alphaBitmap.installPixels(alphaInfo, finalAlphaBytes, w)
            alphaBitmap.setImmutable()
            AtlasPixels(alphaBitmap)
        } finally {
            image.close()
        }
    } catch (_: Throwable) {
        null
    }
}
