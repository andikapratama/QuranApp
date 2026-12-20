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
    if (!bitmap.isClosed) {
        bitmap.close()
    }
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
            val info = ImageInfo(
                width = image.width,
                height = image.height,
                colorType = ColorType.N32,
                alphaType = ColorAlphaType.PREMUL,
            )
            val bitmap = Bitmap()
            if (!bitmap.allocPixels(info)) {
                bitmap.close()
                return null
            }

            // If grayscale PNG (colorType 0 or 2 without alpha), convert luminance into alpha
            // so SRC_IN tinting works identically to Android's ALPHA_8 atlas pages.
            val rgbaBitmap = Bitmap()
            if (!rgbaBitmap.allocPixels(info)) {
                bitmap.close()
                rgbaBitmap.close()
                return null
            }
            try {
                Canvas(rgbaBitmap).use { canvas ->
                    canvas.drawImage(image, 0f, 0f)
                }

                if (colorType == 4 || colorType == 6) {
                    bitmap.close()
                    return AtlasPixels(rgbaBitmap)
                }

                val raw = rgbaBitmap.readPixels(info, info.minRowBytes, 0, 0)
                if (raw == null) {
                    bitmap.close()
                    return AtlasPixels(rgbaBitmap)
                }
                val alphaInfo = ImageInfo(
                    width = image.width,
                    height = image.height,
                    colorType = ColorType.ALPHA_8,
                    alphaType = ColorAlphaType.PREMUL,
                )
                val alphaBitmap = Bitmap()
                if (!alphaBitmap.allocPixels(alphaInfo)) {
                    bitmap.close()
                    alphaBitmap.close()
                    return AtlasPixels(rgbaBitmap)
                }
                val pixelCount = image.width * image.height
                val alphaBytes = ByteArray(pixelCount)
                for (i in 0 until pixelCount) {
                    // Use red channel (or luminance) as alpha mask.
                    alphaBytes[i] = raw[i * 4]
                }
                alphaBitmap.installPixels(alphaInfo, alphaBytes, image.width)
                bitmap.close()
                rgbaBitmap.close()
                AtlasPixels(alphaBitmap)
            } catch (_: Throwable) {
                bitmap.close()
                rgbaBitmap.close()
                null
            }
        } finally {
            image.close()
        }
    } catch (_: Throwable) {
        null
    }
}
