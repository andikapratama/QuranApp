package com.quranapp.android.platform

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.quranapp.android.navigation.AppNavigator
import com.quranapp.android.platform.files.ExternalFiles
import com.quranapp.android.platform.files.FileUnavailableException
import com.quranapp.android.platform.files.PublicDirectory
import com.quranapp.android.platform.mediaplayer.DesktopMediaPlayer
import com.quranapp.android.platform.notification.AppNotification
import com.quranapp.android.platform.notification.NotificationManager
import com.quranapp.android.platform.shortcut.AppShortcut
import com.quranapp.android.platform.shortcut.BaseShortcutManager
import com.quranapp.android.resources.DesktopComposeResourceFiles
import com.quranapp.android.task.DesktopTaskManager
import com.quranapp.android.task.TaskManager
import com.quranapp.platform.AppImageLoader
import com.quranapp.platform.AppImageRequest
import com.quranapp.platform.AppImageRequestBuilder
import com.quranapp.platform.CoilAppImageLoader
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toOkioPath
import okio.Sink
import okio.Source
import okio.buffer
import okio.sink
import okio.source
import java.awt.Desktop
import java.awt.GraphicsEnvironment
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URI
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.ZipFile

private val desktopPlatformInstalled = AtomicBoolean(false)

data class DesktopAppMessage(
    val text: String,
    val long: Boolean = false,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
)

/**
 * Emits user-facing toast/snackbar messages on Desktop.
 */
object DesktopMessageBus {
    private val _messages = MutableSharedFlow<DesktopAppMessage>(
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val messages: SharedFlow<DesktopAppMessage> = _messages.asSharedFlow()

    fun emit(
        text: String,
        long: Boolean = false,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
    ) {
        _messages.tryEmit(DesktopAppMessage(text, long, actionLabel, onAction))
    }
}

data class DesktopAppDirectories(
    val filesDir: File,
    val cacheDir: File,
    val databaseDir: File,
) {
    companion object {
        fun resolve(): DesktopAppDirectories {
            val os = System.getProperty("os.name").lowercase(Locale.ROOT)
            val home = System.getProperty("user.home")
            val baseDir = when {
                os.contains("mac") -> File(home, "Library/Application Support/QuranGuided")
                os.contains("win") -> {
                    val appData = System.getenv("APPDATA") ?: File(home, "AppData/Roaming").absolutePath
                    File(appData, "QuranGuided")
                }

                else -> {
                    val xdgData = System.getenv("XDG_DATA_HOME") ?: File(home, ".local/share").absolutePath
                    File(xdgData, "quran-guided")
                }
            }
            val cacheBase = when {
                os.contains("mac") -> File(home, "Library/Caches/QuranGuided")
                os.contains("win") -> {
                    val localAppData = System.getenv("LOCALAPPDATA") ?: baseDir.absolutePath
                    File(localAppData, "QuranGuided/Cache")
                }

                else -> {
                    val xdgCache = System.getenv("XDG_CACHE_HOME") ?: File(home, ".cache").absolutePath
                    File(xdgCache, "quran-guided")
                }
            }
            val filesDir = File(baseDir, "files").apply { mkdirs() }
            val cacheDir = cacheBase.apply { mkdirs() }
            val dbDir = File(baseDir, "databases").apply { mkdirs() }
            return DesktopAppDirectories(filesDir = filesDir, cacheDir = cacheDir, databaseDir = dbDir)
        }
    }
}

fun installDesktopPlatform(
    navigator: AppNavigator,
    directories: DesktopAppDirectories = DesktopAppDirectories.resolve(),
): DesktopAppDirectories {
    DesktopComposeResourceFiles.install(directories.cacheDir)

    if (!desktopPlatformInstalled.compareAndSet(false, true)) return directories

    val fileSystem = DesktopAppFileSystem(directories)
    val clipboard = DesktopClipboardManager()
    val systemServices = DesktopSystemServices(clipboard)
    val mediaPlayer = DesktopMediaPlayer(directories.cacheDir)

    Platform.install(
        assets = DefaultAppAssets(),
        files = fileSystem,
        externalFiles = DesktopExternalFiles(),
        fonts = DesktopFontLoader(),
        audio = mediaPlayer,
        links = DesktopAppLinks(clipboard),
        messages = DesktopAppMessages(),
        networkMonitor = DesktopNetworkMonitor(),
        system = systemServices,
        environment = DesktopSystemEnvironment(),
        navigator = navigator,
    )

    return directories
}

class DesktopZipReader : AppZipReader {
    override fun open(path: Path): AppZipArchive = DesktopZipArchive(path)
}

private class DesktopZipArchive(path: Path) : AppZipArchive {
    private val zipFile = ZipFile(path.toFile())
    private val entries = zipFile.entries().asSequence()
        .filterNot { it.isDirectory }
        .associateBy { normalizeZipPath(it.name) }

    override fun entries(): List<String> = entries.keys.toList()

    override fun readEntry(path: String): ByteArray {
        val entry = findEntry(path)
        return zipFile.getInputStream(entry).use { it.readBytes() }
    }

    override fun openEntry(path: String): Source {
        val entry = findEntry(path)
        return zipFile.getInputStream(entry).source()
    }

    override fun copyEntry(path: String, destination: Path) {
        openEntry(path).use { source ->
            FileSystem.SYSTEM.sink(destination).buffer().use { sink ->
                sink.writeAll(source)
            }
        }
    }

    override fun close() {
        zipFile.close()
    }

    private fun findEntry(path: String) =
        entries[normalizeZipPath(path)] ?: error("ZIP entry not found: $path")

    private fun normalizeZipPath(path: String): String =
        path.trimStart('/').replace('\\', '/')
}

private class DesktopAppFileSystem(
    private val directories: DesktopAppDirectories,
) : AppFileSystem {
    override val zipReader: AppZipReader = DesktopZipReader()

    override val imageLoader: AppImageLoader by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        createDesktopAppImageLoader()
    }

    override val filesDirectory: Path = directories.filesDir.toOkioPath()
    override val cacheDirectory: Path = directories.cacheDir.toOkioPath()
    override val databaseDirectory: Path = directories.databaseDir.toOkioPath()

    override fun resourceDirectory(relativePath: String, create: Boolean): Path {
        val directory = File(directories.filesDir, relativePath)
        if (create && !directory.exists()) {
            directory.mkdirs()
        }
        return directory.toOkioPath()
    }
}

private fun createDesktopAppImageLoader(): AppImageLoader {
    return CoilAppImageLoader(
        loaderFactory = {
            ImageLoader.Builder(PlatformContext.INSTANCE).build()
        },
        requestBuilder = AppImageRequestBuilder { request: AppImageRequest ->
            val policy = if (request.cache) CachePolicy.ENABLED else CachePolicy.DISABLED
            val data = when (val source = request.data) {
                is Path -> source.toFile()
                else -> source
            }
            ImageRequest.Builder(PlatformContext.INSTANCE)
                .data(data)
                .apply {
                    if (request.width != null && request.height != null) {
                        size(request.width, request.height)
                    }
                    memoryCachePolicy(policy)
                    diskCachePolicy(policy)
                }
                .build()
        },
    )
}

private class DesktopExternalFiles : ExternalFiles {
    override fun displayName(location: String): String? = File(location).name

    override fun source(location: String): Source {
        val file = File(location)
        if (!file.exists() || !file.canRead()) throw FileUnavailableException()
        return file.source()
    }

    override fun sink(location: String): Sink {
        val file = File(location)
        file.parentFile?.mkdirs()
        return file.sink()
    }

    override fun readText(location: String): String {
        val file = File(location)
        if (!file.exists() || !file.canRead()) throw FileUnavailableException()
        return file.readText()
    }

    override fun retain(location: String): Boolean = File(location).exists()

    override fun release(location: String) = Unit

    override fun view(location: String, mimeType: String): Boolean {
        val file = File(location)
        if (!file.exists()) return false
        return runCatching {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    override fun insert(
        directory: PublicDirectory,
        album: String,
        displayName: String,
        mimeType: String,
    ): Sink {
        val home = System.getProperty("user.home")
        val picturesRoot = File(home, "Pictures")
        val targetDir = File(picturesRoot, album).apply { mkdirs() }
        val file = File(targetDir, displayName)
        return file.sink()
    }
}

private class DesktopAppLinks(
    private val clipboard: ClipboardManager,
) : AppLinks {
    override fun browse(url: String) {
        runCatching {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI(url))
            }
        }.onFailure {
            DesktopMessageBus.emit("Cannot open link: $url")
        }
    }

    override fun openStore(packageName: String?) {
        browse(storeWebLink(packageName))
    }

    override fun storeWebLink(packageName: String?): String {
        return if (packageName.isNullOrBlank()) {
            com.quranapp.android.api.ApiConfig.GITHUB_RELEASES_URL
        } else {
            "https://play.google.com/store/apps/details?id=$packageName"
        }
    }

    override fun shareText(text: String, chooserTitle: String?) {
        clipboard.copy(text, chooserTitle)
        DesktopMessageBus.emit("Copied to clipboard")
    }

    override fun shareImage(uri: String, chooserTitle: String?) {
        val file = File(uri)
        if (file.exists() && Desktop.isDesktopSupported()) {
            runCatching { Desktop.getDesktop().open(file) }
        }
    }

    override fun openAppSettings() {
        DesktopMessageBus.emit("Manage app data in ${Platform.files.filesDirectory}")
    }
}

private class DesktopAppMessages : AppMessages {
    override fun show(
        text: String,
        long: Boolean,
        actionLabel: String?,
        onAction: (() -> Unit)?,
    ) {
        DesktopMessageBus.emit(text, long, actionLabel, onAction)
    }

    override fun showClipboard(text: String) {
        DesktopMessageBus.emit(text)
    }
}

private class DesktopNetworkMonitor : NetworkMonitor {
    private val _connected = MutableStateFlow(true)
    override val isConnectedFlow: StateFlow<Boolean> = _connected
    override val isConnected: Boolean
        get() = checkOnline().also { _connected.value = it }

    private fun checkOnline(): Boolean {
        return runCatching {
            Socket().use { socket ->
                socket.connect(InetSocketAddress("1.1.1.1", 53), 1200)
                true
            }
        }.getOrElse { true } // Optimistic fallback behind proxies/firewalls
    }
}

private class DesktopClipboardManager : ClipboardManager {
    override fun copy(text: String, label: String?): Boolean {
        return runCatching {
            val clipboard = Toolkit.getDefaultToolkit().systemClipboard
            clipboard.setContents(StringSelection(text), null)
            true
        }.getOrDefault(false)
    }
}

private class DesktopNotificationManager : NotificationManager {
    override fun notify(id: Int, notification: AppNotification, tag: String?) = Unit
    override fun cancel(id: Int, tag: String?) = Unit
    override fun cancelAll() = Unit
    override fun areNotificationsEnabled(): Boolean = true
}

private class DesktopShortcutManager : BaseShortcutManager() {
    override fun pushShortcut(shortcut: AppShortcut) = Unit
    override fun removeShortcuts(ids: List<String>) = Unit
    override fun removeAllShortcuts() = Unit
    override fun isDynamicShortcutsSupported(): Boolean = false
}

private class DesktopSystemServices(
    override val clipboardManager: ClipboardManager,
) : SystemServices {
    override val taskManager: TaskManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        DesktopTaskManager()
    }
    override val notificationManager: NotificationManager = DesktopNotificationManager()
    override val shortcutManager: com.quranapp.android.platform.shortcut.ShortcutManager =
        DesktopShortcutManager()
}

private class DesktopSystemEnvironment : SystemEnvironment {
    @Volatile
    private var currentThemeMode: AppThemeMode = AppThemeMode.System

    override val density: Float
        get() = runCatching {
            val ge = GraphicsEnvironment.getLocalGraphicsEnvironment()
            ge.defaultScreenDevice.defaultConfiguration.defaultTransform.scaleX.toFloat().coerceAtLeast(1f)
        }.getOrDefault(1f)

    override val screenWidthPx: Int
        get() = runCatching {
            Toolkit.getDefaultToolkit().screenSize.width
        }.getOrDefault(1440)

    override val screenHeightPx: Int
        get() = runCatching {
            Toolkit.getDefaultToolkit().screenSize.height
        }.getOrDefault(900)

    override val systemLanguageTag: String
        get() = Locale.getDefault().toLanguageTag().ifBlank { "en" }

    override val isDarkTheme: Boolean
        get() = when (currentThemeMode) {
            AppThemeMode.Dark -> true
            AppThemeMode.Light -> false
            AppThemeMode.System -> detectOsDarkMode()
        }

    override val isDynamicColorSupported: Boolean = false
    override val isLowRamDevice: Boolean = false
    override val isDesktop: Boolean = true
    override val isIndonesianRegion: Boolean
        get() {
            val locale = Locale.getDefault()
            val tzId = runCatching { TimeZone.getDefault().id }.getOrNull()
            return isIndonesianDeviceLocaleOrRegion(
                languageTag = systemLanguageTag,
                countryIso = locale.country,
                timeZoneId = tzId,
            )
        }

    private val initialJvmLocale: Locale = Locale.getDefault()

    override fun applyThemeMode(mode: AppThemeMode) {
        currentThemeMode = mode
    }

    override fun applyLanguage(languageTag: String?) {
        if (languageTag.isNullOrBlank()) {
            runCatching { Locale.setDefault(initialJvmLocale) }
        } else {
            runCatching { Locale.setDefault(Locale.forLanguageTag(languageTag)) }
        }
    }

    private fun detectOsDarkMode(): Boolean {
        val os = System.getProperty("os.name").lowercase(Locale.ROOT)
        if (os.contains("mac")) {
            return runCatching {
                val proc = ProcessBuilder("defaults", "read", "-g", "AppleInterfaceStyle").start()
                val out = proc.inputStream.bufferedReader().readText().trim()
                proc.waitFor()
                out.equals("Dark", ignoreCase = true)
            }.getOrDefault(false)
        }
        return false
    }
}
