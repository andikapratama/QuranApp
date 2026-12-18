package com.quranapp.android.platform

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.text.platform.Typeface as ComposeDesktopTypeface
import com.quranapp.android.resources.DesktopComposeResourceFiles
import com.quranapp.android.utils.reader.FontResolver
import okio.Path
import okio.Source
import org.jetbrains.compose.resources.FontResource
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.Typeface

actual typealias PlatformTypeface = Typeface

@PublishedApi
internal actual inline fun <R> platformSynchronized(lock: Any, block: () -> R): R =
    synchronized(lock, block)

class DesktopFontLoader : FontLoader {
    override fun openQuranArabicFont(
        script: String,
        pageNo: Int,
        isDark: Boolean,
    ): Source? = FontResolver.openQuranArabicFont(script, pageNo, isDark)

    override fun loadTypefaceFromPath(path: Path): PlatformTypeface? {
        return try {
            FontMgr.default.makeFromFile(path.toFile().absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    override fun loadTypefaceFromResource(resource: FontResource): PlatformTypeface {
        return DesktopComposeResourceFiles.typeface(resource)
    }

    override fun openResourceSource(resource: FontResource): Source {
        return DesktopComposeResourceFiles.fontSource(resource)
    }

    override fun toFontFamily(typeface: PlatformTypeface): FontFamily {
        return FontFamily(ComposeDesktopTypeface(typeface))
    }

    override fun createFontFamily(resource: FontResource): FontFamily {
        return FontFamily(
            Font(
                file = DesktopComposeResourceFiles.fontFile(resource),
                weight = FontWeight.Normal,
            ),
        )
    }
}
