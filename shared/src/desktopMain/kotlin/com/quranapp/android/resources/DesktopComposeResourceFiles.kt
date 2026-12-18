package com.quranapp.android.resources

import kotlinx.coroutines.runBlocking
import okio.Source
import okio.source
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.FontResource
import org.jetbrains.compose.resources.getDrawableResourceBytes
import org.jetbrains.compose.resources.getFontResourceBytes
import org.jetbrains.compose.resources.getSystemResourceEnvironment
import org.jetbrains.skia.Data
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.Typeface
import java.io.ByteArrayInputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Reads Compose Multiplatform resources for Desktop APIs that need files, streams, or Skia typefaces.
 */
object DesktopComposeResourceFiles {
    @Volatile
    private var cacheDir: File = File(System.getProperty("java.io.tmpdir"), "quran-guided-cache")

    private val fontFiles = ConcurrentHashMap<FontResource, File>()
    private val typefaces = ConcurrentHashMap<FontResource, Typeface>()
    private val fontWriteLock = Any()

    fun install(cacheDirectory: File) {
        cacheDir = cacheDirectory
    }

    @OptIn(ExperimentalResourceApi::class)
    fun fontBytes(resource: FontResource): ByteArray = runBlocking {
        getFontResourceBytes(getSystemResourceEnvironment(), resource)
    }

    fun fontFile(resource: FontResource): File {
        fontFiles[resource]?.let { cached ->
            if (cached.exists() && cached.length() > 0L) return cached
        }

        synchronized(fontWriteLock) {
            fontFiles[resource]?.let { cached ->
                if (cached.exists() && cached.length() > 0L) return cached
            }

            val dir = File(cacheDir, "compose-fonts")
            val cacheName = "${resource.hashCode().toUInt().toString(16)}.ttf"
            val file = File(dir, cacheName)
            if (!file.exists() || file.length() == 0L) {
                val bytes = fontBytes(resource)
                dir.mkdirs()
                val tmp = File(dir, "$cacheName.tmp")
                tmp.writeBytes(bytes)
                if (!tmp.renameTo(file)) {
                    file.writeBytes(bytes)
                    tmp.delete()
                }
            }
            fontFiles[resource] = file
            return file
        }
    }

    fun fontSource(resource: FontResource): Source =
        ByteArrayInputStream(fontBytes(resource)).source()

    fun typeface(resource: FontResource): Typeface {
        return typefaces.getOrPut(resource) {
            val bytes = fontBytes(resource)
            FontMgr.default.makeFromData(Data.makeFromBytes(bytes))
                ?: Typeface.makeEmpty()
        }
    }

    @OptIn(ExperimentalResourceApi::class)
    fun drawableBytes(resource: DrawableResource): ByteArray = runBlocking {
        getDrawableResourceBytes(getSystemResourceEnvironment(), resource)
    }
}
