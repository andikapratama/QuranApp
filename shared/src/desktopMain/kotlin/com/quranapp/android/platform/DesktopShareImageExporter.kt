package com.quranapp.android.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import java.awt.Desktop
import java.io.File

class DesktopShareImageExporter : ShareImageExporter {
    override suspend fun share(
        bitmap: VerseBitmap,
        chooserTitle: String,
    ): Boolean {
        val file = savePngFile(bitmap) ?: return false
        DesktopMessageBus.emit("Saved image: ${file.absolutePath}")
        runCatching {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file)
            }
        }
        return true
    }

    override suspend fun saveToGallery(
        bitmap: VerseBitmap,
    ): Boolean {
        val file = savePngFile(bitmap) ?: return false
        DesktopMessageBus.emit("Saved to ${file.absolutePath}")
        return true
    }

    private suspend fun savePngFile(bitmap: VerseBitmap): File? = withContext(Dispatchers.IO) {
        val desktopBmp = bitmap as? DesktopVerseBitmap ?: return@withContext null
        if (desktopBmp.bitmap.isClosed) return@withContext null
        val image = Image.makeFromBitmap(desktopBmp.bitmap)
        val bytes = try {
            image.encodeToData(EncodedImageFormat.PNG)?.bytes
        } finally {
            image.close()
        } ?: return@withContext null

        val picturesDir = File(System.getProperty("user.home"), "Pictures/QuranGuided").apply { mkdirs() }
        val file = File(picturesDir, "quran_verse_${System.currentTimeMillis()}.png")
        file.writeBytes(bytes)
        file
    }
}
