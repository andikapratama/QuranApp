package com.quranapp.desktop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.quranapp.android.db.DatabaseProvider
import com.quranapp.android.db.createDesktopDatabaseBuilders
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.locale.appPlatformLocale
import com.quranapp.android.locale.refreshAppLocale
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.DesktopMessageBus
import com.quranapp.android.platform.LocalDesktopBackInvoker
import com.quranapp.android.platform.installDesktopPlatform
import com.quranapp.android.preferences.AppActionsPreferences
import com.quranapp.android.preferences.DataStoreManager
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.screens.AboutScreen
import com.quranapp.android.screens.BookmarksScreen
import com.quranapp.android.screens.ReadHistoryScreen
import com.quranapp.android.screens.chapterInfo.ChapterInfoScreen
import com.quranapp.android.screens.collections.CollectionsScreen
import com.quranapp.android.screens.export.ExportImportScreen
import com.quranapp.android.screens.main.MainScreen
import com.quranapp.android.screens.reader.ReaderScreen
import com.quranapp.android.screens.search.SearchScreen
import com.quranapp.android.screens.settings.AppLogsScreen
import com.quranapp.android.screens.settings.SettingsScreen
import com.quranapp.android.screens.shareimage.ShareAsImageScreen
import com.quranapp.android.screens.storageCleanup.StorageCleanupScreen
import com.quranapp.android.screens.tafsir.TafsirReaderScreen
import com.quranapp.android.screens.tajweed.TajweedRouteExtras
import com.quranapp.android.screens.tajweed.TajweedScreen
import com.quranapp.android.search.SearchIndexScheduler
import com.quranapp.android.sync.CloudSyncManager
import com.quranapp.android.theme.QuranAppTheme
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.utils.app.AppActions
import com.quranapp.android.utils.app.DownloadSourceUtils
import com.quranapp.android.utils.app.FeatureBadgeManager
import com.quranapp.android.utils.miscellenous.Keys
import com.quranapp.android.utils.tafsir.TafsirManager
import com.quranapp.android.viewmodel.ReaderViewModel
import com.quranapp.android.viewmodel.TafsirReaderEvent
import com.quranapp.android.viewmodel.TafsirReaderViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import okio.Path.Companion.toOkioPath
import java.awt.Taskbar
import java.awt.image.BufferedImage
import javax.imageio.ImageIO

private fun loadAppIcon(): BufferedImage? = runCatching {
    object {}.javaClass.getResourceAsStream("/app_icon.png")?.use { ImageIO.read(it) }
}.getOrNull()

fun main() {
    System.setProperty("apple.awt.application.name", "Quran Guided")
    System.setProperty("apple.laf.useScreenMenuBar", "true")
    System.setProperty("apple.awt.application.appearance", "system")

    val appIconImage = loadAppIcon()
    if (appIconImage != null && Taskbar.isTaskbarSupported()) {
        runCatching {
            val taskbar = Taskbar.getTaskbar()
            if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                taskbar.iconImage = appIconImage
            }
        }
    }

    val navigator = DesktopAppNavigator()
    val dirs = installDesktopPlatform(navigator)

    runBlocking {
        DatabaseProvider.initialize(createDesktopDatabaseBuilders(dirs.databaseDir.toOkioPath()))
    }

    DataStoreManager.init(dirs.filesDir.toOkioPath())
    runBlocking {
        AppActionsPreferences.setRequireOnboarding(false)
    }
    FeatureBadgeManager.init(isUpgradeInstall = false)
    ReaderPreferences.onTafsirSelected = { TafsirManager.setSavedTafsirKey(it) }
    refreshAppLocale()
    DownloadSourceUtils.resetDownloadSourceBaseUrl()
    ThemeUtils.applyNightMode()
    AppActions.scheduleActions()
    SearchIndexScheduler.scheduleTranslationSearchIndexIfNeeded()
    CloudSyncManager.scheduleAutoSync(debounceMs = 1_500L)

    application {
        val windowState = rememberWindowState(width = 1180.dp, height = 840.dp)
        val windowIcon = remember(appIconImage) {
            appIconImage?.toComposeImageBitmap()?.let { BitmapPainter(it) }
        }

        Window(
            onCloseRequest = {
                navigator.clearAll()
                exitApplication()
            },
            state = windowState,
            title = "Quran Guided",
            icon = windowIcon,
            onPreviewKeyEvent = { event ->
                if (event.type == KeyEventType.KeyDown) {
                    val isBackShortcut =
                        (event.key == Key.LeftBracket && event.isMetaPressed) ||
                            (event.key == Key.DirectionLeft && event.isAltPressed)
                    if (isBackShortcut && navigator.canPop) {
                        navigator.popBack()
                        return@Window true
                    }
                }
                false
            },
        ) {
            MenuBar {
                Menu("Navigate") {
                    Item(
                        text = "Home",
                        shortcut = KeyShortcut(Key.H, meta = true, shift = true),
                        onClick = { navigator.restartMain() },
                    )
                    Item(
                        text = "Back",
                        enabled = navigator.canPop,
                        shortcut = KeyShortcut(Key.LeftBracket, meta = true),
                        onClick = { navigator.popBack() },
                    )
                    Separator()
                    Item(
                        text = "Search Quran",
                        shortcut = KeyShortcut(Key.F, meta = true),
                        onClick = { navigator.navigate(AppRoute.Screen(AppRoutes.SEARCH)) },
                    )
                    Item(
                        text = "Bookmarks",
                        shortcut = KeyShortcut(Key.B, meta = true),
                        onClick = { navigator.navigate(AppRoute.Screen(AppRoutes.BOOKMARK)) },
                    )
                    Item(
                        text = "Collections",
                        onClick = { navigator.navigate(AppRoute.Screen(AppRoutes.COLLECTIONS)) },
                    )
                    Item(
                        text = "Read History",
                        onClick = { navigator.navigate(AppRoute.Screen(AppRoutes.READ_HISTORY)) },
                    )
                    Item(
                        text = "Learn Tajweed",
                        onClick = { navigator.navigate(AppRoute.Screen(AppRoutes.TAJWEED)) },
                    )
                }
                Menu("App") {
                    Item(
                        text = "Settings",
                        shortcut = KeyShortcut(Key.Comma, meta = true),
                        onClick = { navigator.navigate(AppRoute.Screen(AppRoutes.SETTINGS)) },
                    )
                    Item(
                        text = "Export / Import Data",
                        onClick = { navigator.navigate(AppRoute.Screen(AppRoutes.EXPORT_IMPORT)) },
                    )
                    Separator()
                    Item(
                        text = "About Quran Guided",
                        onClick = { navigator.navigate(AppRoute.Screen(AppRoutes.ABOUT)) },
                    )
                }
            }
            DesktopRootContent(navigator = navigator)
        }
    }
}

@Composable
private fun DesktopRootContent(navigator: DesktopAppNavigator) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        DesktopMessageBus.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    QuranAppTheme {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            val activeEntry = navigator.currentEntry
            val activeLocaleTag = LocalAppLocale.current.languageTag

            CompositionLocalProvider(
                LocalDesktopBackInvoker provides { navigator.popBack() },
                LocalViewModelStoreOwner provides activeEntry,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    key(activeEntry.id, activeLocaleTag) {
                        DesktopScreenRouter(entry = activeEntry)
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopScreenRouter(entry: DesktopNavEntry) {
    when (val route = entry.route) {
        is AppRoute.Reader -> {
            val readerVm = appViewModel<ReaderViewModel>()
            DisposableEffect(entry.id) {
                onDispose {
                    readerVm.saveReadHistory()
                }
            }
            ReaderScreen(
                params = route.params,
                launchRequestKey = entry.id,
            )
        }

        is AppRoute.Screen -> {
            when (route.screen) {
                AppRoutes.MAIN -> MainScreen()

                AppRoutes.SETTINGS -> {
                    val initialDestination = route.extras[Keys.NAV_DESTINATION] as? String
                    SettingsScreen(
                        initialDestination = initialDestination,
                        navigationRequestKey = entry.id.toInt(),
                    )
                }

                AppRoutes.SEARCH -> {
                    val emptyVoiceFlow = remember { MutableSharedFlow<String>().asSharedFlow() }
                    SearchScreen(
                        supportsVoiceSearch = false,
                        voiceSearchFlow = emptyVoiceFlow,
                        onVoiceSearchClick = {},
                    )
                }

                AppRoutes.ABOUT -> AboutScreen()

                AppRoutes.BOOKMARK -> BookmarksScreen()

                AppRoutes.COLLECTIONS -> {
                    val collectionId = (route.extras[Keys.COLLECTION_ID] as? Number)
                        ?.toLong()
                        ?.takeIf { it > 0L }
                    CollectionsScreen(initialCollectionId = collectionId)
                }

                AppRoutes.EXPORT_IMPORT -> ExportImportScreen()

                AppRoutes.STORAGE_CLEANUP -> StorageCleanupScreen()

                AppRoutes.READ_HISTORY -> ReadHistoryScreen()

                AppRoutes.CHAP_INFO -> {
                    val chapterNo = (route.extras[Keys.READER_KEY_CHAPTER_NO] as? Number)?.toInt()
                        ?: (route.extras["chapterNo"] as? Number)?.toInt()
                        ?: 1
                    val language = (route.extras["language"] as? String)
                        ?: appPlatformLocale().language
                    ChapterInfoScreen(
                        initialChapterNo = chapterNo,
                        initialLanguage = language,
                    )
                }

                AppRoutes.TAFSIR -> {
                    val tafsirKey = route.extras["tafsirKey"] as? String
                    val chapterNo = (route.extras[Keys.READER_KEY_CHAPTER_NO] as? Number)?.toInt() ?: 1
                    val verseNo = (route.extras[Keys.READER_KEY_VERSE_NO] as? Number)?.toInt() ?: 1
                    val vm = appViewModel<TafsirReaderViewModel>()

                    LaunchedEffect(entry.id, tafsirKey, chapterNo, verseNo) {
                        TafsirManager.prepare(false) {
                            vm.onEvent(TafsirReaderEvent.Init(tafsirKey, chapterNo, verseNo))
                        }
                    }

                    TafsirReaderScreen()
                }

                AppRoutes.SHARE_AS_IMAGE -> {
                    val chapterNo = (route.extras[Keys.READER_KEY_CHAPTER_NO] as? Number)?.toInt() ?: 1
                    val verseNo = (route.extras[Keys.READER_KEY_VERSE_NO] as? Number)?.toInt() ?: 1
                    ShareAsImageScreen(
                        chapterNo = chapterNo,
                        verseNo = verseNo,
                    )
                }

                AppRoutes.TAJWEED -> {
                    val initialLessonId = route.extras[TajweedRouteExtras.LESSON_ID] as? String
                    val initialQuizCategoryId = route.extras[TajweedRouteExtras.QUIZ_CATEGORY_ID] as? String
                    val startQuiz = (route.extras[TajweedRouteExtras.START_QUIZ] as? Boolean) ?: false
                    TajweedScreen(
                        initialLessonId = initialLessonId,
                        initialQuizCategoryId = initialQuizCategoryId,
                        startQuiz = startQuiz,
                    )
                }

                "com.quranapp.android.activities.ActivityAppLogs" -> AppLogsScreen()

                else -> MainScreen()
            }
        }
    }
}
