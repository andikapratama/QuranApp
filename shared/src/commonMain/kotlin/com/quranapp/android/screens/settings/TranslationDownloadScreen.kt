package com.quranapp.android.screens.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import androidx.lifecycle.ViewModelProvider
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.common.ErrorMessageCard
import com.quranapp.android.components.common.IconButton
import com.quranapp.android.components.common.Loader
import com.quranapp.android.components.common.dialogs.MessageDialog
import com.quranapp.android.components.settings.TranslationDownloadList
import com.quranapp.android.extensions.AppViewModelFactory
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_refresh
import com.quranapp.android.generated.resources.strHintSearch
import com.quranapp.android.generated.resources.strLabelClose
import com.quranapp.android.generated.resources.strTitleDownloadTranslations
import com.quranapp.android.navigation.SettingRoutes
import com.quranapp.android.viewmodel.TranslationDownloadEvent
import com.quranapp.android.viewmodel.TranslationDownloadUiEvent
import com.quranapp.android.viewmodel.TranslationDownloadViewModel
import com.quranapp.android.viewmodel.TranslationEvent
import com.quranapp.android.viewmodel.TranslationViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TranslationDownloadScreen() {
    val navController = LocalSettingsNavController.current
    val viewModel = appViewModel<TranslationDownloadViewModel>()
    val uiState by viewModel.uiState.collectAsState()
    var message by remember { mutableStateOf<TranslationDownloadUiEvent.ShowMessage?>(null) }

    DisposableEffect(navController) {
        onDispose {
            runCatching {
                val entry = navController.getBackStackEntry(SettingRoutes.TRANSLATIONS)
                val translationVm = ViewModelProvider.create(entry, AppViewModelFactory)[TranslationViewModel::class]
                translationVm.onEvent(TranslationEvent.RefreshQuiet)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is TranslationDownloadUiEvent.ShowMessage -> message = event
            }
        }
    }

    val isDark = ThemeUtils.observeDarkTheme()

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            AppBar(
                stringResource(Res.string.strTitleDownloadTranslations),
                bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
                shadowElevation = if (isDark) 4.dp else 1.dp,
                searchPlaceholder = stringResource(Res.string.strHintSearch),
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = {
                    viewModel.onEvent(TranslationDownloadEvent.Search(it))
                },
                actions = {
                    IconButton(
                        painterResource(Res.drawable.dr_icon_refresh)
                    ) {
                        viewModel.onEvent(TranslationDownloadEvent.Refresh)
                    }
                }
            )
        }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(it.withoutBottom()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(modifier = Modifier.widthIn(max = 780.dp).fillMaxSize()) {
            when {
                uiState.isLoading -> Loader(true)
                uiState.error != null -> ErrorMessageCard(
                    error = uiState.error!!,
                    onRetry = { viewModel.onEvent(TranslationDownloadEvent.Refresh) }
                )

                else -> TranslationDownloadList(
                    groups = uiState.groups,
                    searchQuery = uiState.searchQuery,
                    downloadStates = uiState.downloadStates,
                    onEvent = viewModel::onEvent,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 48.dp + it.calculateBottomPadding(),
                    ),
                )
            }
            }
        }
    }

    val pending = message
    if (pending != null) {
        MessageDialog(
            title = pending.title,
            message = pending.message,
            confirmText = stringResource(Res.string.strLabelClose),
            onClose = { message = null },
        )
    }
}
