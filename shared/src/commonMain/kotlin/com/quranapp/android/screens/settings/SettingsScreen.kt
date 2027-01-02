package com.quranapp.android.screens.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.quranapp.android.extensions.predictivePopEnterTransition
import com.quranapp.android.extensions.predictivePopExitTransition
import com.quranapp.android.extensions.route
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.platform.rememberBackInvoker
import com.quranapp.android.screens.onboarding.OnboardingScreen
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.app.IS_TESTING_BUILD


val LocalSettingsNavController = compositionLocalOf<NavHostController> {
    error("NavHostController is not provided")
}

@Composable
fun SettingsScreen(
    initialDestination: String? = null,
    navigationRequestKey: Int = 0,
    onExit: (() -> Unit)? = null,
) {
    val navController = rememberNavController()
    val fallbackBack = rememberBackInvoker()
    val exitSettings = onExit ?: fallbackBack

    LaunchedEffect(initialDestination, navigationRequestKey) {
        if (navigationRequestKey <= 0 || initialDestination == null) return@LaunchedEffect

        navController.navigate(initialDestination) {
            launchSingleTop = true
            restoreState = true
        }
    }

    val startDestination = remember { initialDestination ?: SettingRoutes.MAIN }

    val isDark = ThemeUtils.observeDarkTheme()

    CompositionLocalProvider(LocalSettingsNavController provides navController) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = if (isDark) MaterialTheme.colorScheme.background else Color.White,
        ) {
            NavHost(
                modifier = Modifier.fillMaxSize(),
                navController = navController,
                startDestination = startDestination,
                predictivePopEnterTransition = predictivePopEnterTransition,
                predictivePopExitTransition = predictivePopExitTransition,
            ) {
                route(SettingRoutes.MAIN) { SettingsMainScreen() }
                route(SettingRoutes.GUIDED_ASSIST) { SettingsGuidedAssistScreen() }
                if (IS_TESTING_BUILD) {
                    route(SettingRoutes.SCRIPTS) { ScriptsScreen() }
                }
                route(SettingRoutes.LANGUAGE) { LanguageSelectionScreen() }
                route(SettingRoutes.APPEARANCE) { SettingsAppearanceScreen() }
                route(SettingRoutes.TRANSLATIONS) { TranslationSelectionScreen() }
                route(SettingRoutes.TRANSLATIONS_DOWNLOAD) { TranslationDownloadScreen() }
                route(SettingRoutes.TAFSIR) { TafsirSelectionScreen() }
                route(SettingRoutes.WWB) { SettingsWbwScreen() }
                route(SettingRoutes.RECITATION_DOWNLOAD) { RecitationDownloadScreen() }
                route(SettingRoutes.CLOUD_SYNC) { CloudSyncScreen() }
                route(SettingRoutes.ONBOARDING) {
                    OnboardingScreen(
                        onComplete = {
                            if (!navController.popBackStack()) {
                                exitSettings()
                            }
                        },
                        isReplay = true,
                    )
                }
            }
        }
    }
}
