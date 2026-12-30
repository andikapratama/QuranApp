package com.quranapp.android.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.common.SwitchItem
import com.quranapp.android.components.settings.ResourceDownloadSrcSheet
import com.quranapp.android.components.settings.SettingsItem
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.advanced_settings
import com.quranapp.android.generated.resources.appLogs
import com.quranapp.android.generated.resources.crashLogs
import com.quranapp.android.generated.resources.dr_icon_bug
import com.quranapp.android.generated.resources.dr_icon_download
import com.quranapp.android.generated.resources.titleResourceDownloadSource
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.preferences.AppPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.app.DownloadSourceUtils
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun AdvancedSettingsScreen() {
    val navController = LocalSettingsNavController.current
    val coroutineScope = rememberCoroutineScope()
    val isDark = ThemeUtils.observeDarkTheme()

    var showResourceDownloadSrcSheet by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            AppBar(
                title = stringResource(Res.string.advanced_settings),
                bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
                shadowElevation = if (isDark) 4.dp else 1.dp,
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues.withoutBottom())
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 16.dp,
                    bottom = 150.dp + paddingValues.calculateBottomPadding(),
                ),
        ) {
            val primaryProxy = AppPreferences.observeResourceDownloadProxy()
            val activeProxy = AppPreferences.observeActiveResourceDownloadProxy()

            SettingsItem(
                title = Res.string.titleResourceDownloadSource,
                icon = Res.drawable.dr_icon_download,
                subtitleStr = DownloadSourceUtils.getDownloadSourceSummary(
                    primary = primaryProxy,
                    active = activeProxy,
                ),
            ) {
                showResourceDownloadSrcSheet = true
            }

            SettingsItem(
                title = Res.string.appLogs,
                icon = Res.drawable.dr_icon_bug,
                subtitle = Res.string.crashLogs,
            ) {
                navController.navigate(SettingRoutes.APP_LOGS)
            }

            SwitchItem(
                title = "Developer mode",
                subtitle = "Enables additional developer capabilities, e.g., custom translation import.",
                checked = AppPreferences.observeDeveloperModeEnabled(),
            ) {
                coroutineScope.launch {
                    AppPreferences.setDeveloperModeEnabled(it)
                }
            }
        }
        }
    }

    ResourceDownloadSrcSheet(isOpen = showResourceDownloadSrcSheet) {
        showResourceDownloadSrcSheet = false
    }
}
