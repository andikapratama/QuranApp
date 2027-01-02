package com.quranapp.android.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.common.Chip
import com.quranapp.android.components.common.Loader
import com.quranapp.android.components.common.dialogs.AlertDialog
import com.quranapp.android.components.common.dialogs.AlertDialogAction
import com.quranapp.android.components.common.dialogs.AlertDialogActionStyle
import com.quranapp.android.extensions.appViewModel
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.estimatedSize
import com.quranapp.android.generated.resources.labelDownload
import com.quranapp.android.generated.resources.msgDownloadFontsSize
import com.quranapp.android.generated.resources.msgDownloadKFQPCResources
import com.quranapp.android.generated.resources.msgDownloadingFonts
import com.quranapp.android.generated.resources.msgExtractingFonts
import com.quranapp.android.generated.resources.settings_scripts_testing_notice
import com.quranapp.android.generated.resources.strLabelCancel
import com.quranapp.android.generated.resources.strTitleScripts
import com.quranapp.android.generated.resources.textDownloading
import com.quranapp.android.generated.resources.titleDownloadScriptResources
import com.quranapp.android.locale.LocalAppLocale
import com.quranapp.android.preferences.ReaderPreferences
import com.quranapp.android.task.TaskState
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.rememberLpmqFontFamily
import com.quranapp.android.utils.miscellenous.formatFileSize
import com.quranapp.android.utils.reader.QuranScriptUtils
import com.quranapp.android.utils.reader.QuranScriptVariant
import com.quranapp.android.utils.reader.arabicFontFeatureSettings
import com.quranapp.android.utils.reader.getQuranScriptFontPackSizeMb
import com.quranapp.android.utils.reader.getQuranScriptName
import com.quranapp.android.utils.reader.getQuranScriptPreview
import com.quranapp.android.utils.reader.getQuranScriptVariantName
import com.quranapp.android.utils.reader.isKFQPCScript
import com.quranapp.android.utils.reader.isQuranAtlasScript
import com.quranapp.android.viewmodel.ScriptEvent
import com.quranapp.android.viewmodel.ScriptsViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ScriptsScreen() {
    val scope = rememberCoroutineScope()
    val viewModel = appViewModel<ScriptsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isDark = ThemeUtils.observeDarkTheme()
    val lpmqFont = rememberLpmqFontFamily()
    val ligatureConfig = ReaderPreferences.observeArabicLigatureConfig()
    val lpmqFeatures = remember(ligatureConfig) { arabicFontFeatureSettings(ligatureConfig) }

    var showDownloadAlert by remember {
        mutableStateOf<Pair<String, QuranScriptUtils.DownloadedFontsInfo>?>(null)
    }
    var showAtlasDownloadAlert by remember { mutableStateOf<String?>(null) }

    val selectedScript = ReaderPreferences.observeQuranScript()
    val selectedVariant = ReaderPreferences.observeQuranScriptVariant()
    val scriptKeys = remember(uiState.scripts) { uiState.scripts.keys.toList() }

    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            AppBar(
                title = stringResource(Res.string.strTitleScripts),
                bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
                shadowElevation = if (isDark) 4.dp else 1.dp,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "testing_notice") {
                    Text(
                        text = stringResource(Res.string.settings_scripts_testing_notice),
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isDark) colorScheme.surfaceContainerLow else Color(0xFFF6F6F4),
                                shape = RoundedCornerShape(12.dp),
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }

                items(scriptKeys, key = { it }) { script ->
                    ScriptItem(
                        script = script,
                        variants = uiState.scripts.getOrDefault(script, emptyList()),
                        selectedScript = selectedScript,
                        selectedVariant = selectedVariant,
                        downloadStates = uiState.downloadStates,
                        isDark = isDark,
                        lpmqFont = lpmqFont,
                        lpmqFeatures = lpmqFeatures,
                        onCancelDownload = { key ->
                            viewModel.onEvent(ScriptEvent.CancelDownload(key))
                        },
                    ) { newScript, newVariant ->
                        if (script.isKFQPCScript()) {
                            val fontDownloadedCount =
                                QuranScriptUtils.getKFQPCFontDownloadedCount(script)

                            if (fontDownloadedCount.remaining > 0) {
                                showDownloadAlert = script to fontDownloadedCount
                                return@ScriptItem
                            }
                        }

                        scope.launch {
                            if (script.isQuranAtlasScript() && !viewModel.isAtlasInstalled(script)) {
                                showAtlasDownloadAlert = script
                                return@launch
                            }

                            ReaderPreferences.setQuranScriptWithVariant(newScript, newVariant)
                        }
                    }
                }
            }
        }
    }

    ScriptDownloadRequestAlert(
        viewModel = viewModel,
        info = showDownloadAlert,
    ) {
        showDownloadAlert = null
    }

    ScriptAtlasDownloadRequestAlert(
        viewModel = viewModel,
        scriptKey = showAtlasDownloadAlert,
        onDismiss = { showAtlasDownloadAlert = null },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScriptItem(
    script: String,
    variants: List<QuranScriptVariant>,
    selectedScript: String,
    selectedVariant: QuranScriptVariant?,
    downloadStates: Map<String, TaskState>,
    isDark: Boolean,
    lpmqFont: FontFamily,
    lpmqFeatures: String?,
    onCancelDownload: (String) -> Unit,
    onSelect: (String, QuranScriptVariant?) -> Unit,
) {
    val appLocale = LocalAppLocale.current
    val isSelected = script == selectedScript
    val downloadState = downloadStates[script]
    val isDownloading = downloadState?.isEnqueued == true || downloadState?.isRunning == true
    val applyTint = script != QuranScriptUtils.SCRIPT_KFQPC_V4
    val cardShape = MaterialTheme.shapes.medium

    Surface(
        shape = cardShape,
        color = if (isDark) colorScheme.surfaceContainerLow else Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) colorScheme.primary else colorScheme.outlineVariant.alpha(0.5f),
                shape = cardShape,
            )
            .clickable {
                if (!isDownloading && script != selectedScript) {
                    onSelect(script, variants.firstOrNull())
                }
            },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (script == QuranScriptUtils.SCRIPT_LPMQ_MSI) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                            style = TextStyle(
                                fontFamily = lpmqFont,
                                fontSize = 24.sp,
                                lineHeight = 48.sp,
                                color = colorScheme.onSurface,
                                fontFeatureSettings = lpmqFeatures,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            } else {
                Image(
                    painter = painterResource(script.getQuranScriptPreview(isDark)),
                    contentDescription = script.getQuranScriptName(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(12.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = if (applyTint) ColorFilter.tint(colorScheme.onSurface) else null,
                )
            }

            HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.35f))

            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (isDownloading) {
                        Loader(size = 20.dp)
                    } else {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                if (script != selectedScript) {
                                    onSelect(script, variants.firstOrNull())
                                }
                            },
                        )
                    }

                    if (!isDownloading) {
                        Text(
                            text = script.getQuranScriptName(),
                            style = typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        val progressText = when (downloadState) {
                            is TaskState.Running -> {
                                val pct = downloadState.progress?.percentage
                                if (pct != null && pct in 0..99) {
                                    appLocale.format(
                                        $$"%1$s (%2$d%%)",
                                        stringResource(
                                            if (script.isQuranAtlasScript()) {
                                                Res.string.textDownloading
                                            } else {
                                                Res.string.msgDownloadingFonts
                                            },
                                        ),
                                        pct,
                                    )
                                } else if (script.isQuranAtlasScript()) {
                                    stringResource(Res.string.textDownloading)
                                } else {
                                    stringResource(Res.string.msgExtractingFonts)
                                }
                            }
                            else -> stringResource(Res.string.textDownloading)
                        }
                        Text(
                            text = progressText,
                            modifier = Modifier.weight(1f),
                            style = typography.bodyMedium.copy(
                                color = colorScheme.onSurface.alpha(0.75f),
                                fontStyle = FontStyle.Italic,
                            ),
                        )
                        TextButton(onClick = { onCancelDownload(script) }) {
                            Text(stringResource(Res.string.strLabelCancel))
                        }
                    }
                }

                if (isSelected && variants.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        variants.forEach { variant ->
                            Chip(
                                label = { Text(variant.getQuranScriptVariantName()) },
                                selected = selectedVariant == variant,
                            ) {
                                onSelect(script, variant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScriptDownloadRequestAlert(
    viewModel: ScriptsViewModel,
    info: Pair<String, QuranScriptUtils.DownloadedFontsInfo>?,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        isOpen = info != null,
        onClose = onDismiss,
        title = stringResource(Res.string.titleDownloadScriptResources),
        actions = listOf(
            AlertDialogAction(text = stringResource(Res.string.strLabelCancel)),
            AlertDialogAction(
                text = stringResource(Res.string.labelDownload),
                style = AlertDialogActionStyle.Primary,
                onClick = {
                    viewModel.onEvent(ScriptEvent.DownloadScript(info!!.first))
                },
            ),
        ),
    ) {
        if (info == null) return@AlertDialog

        val msg = StringBuilder(stringResource(Res.string.msgDownloadKFQPCResources)).append("\n")
        val downloadSize = info.first.getQuranScriptFontPackSizeMb()

        if (info.second.remaining > 0) {
            msg.append("\n").append(
                stringResource(
                    Res.string.msgDownloadFontsSize,
                    downloadSize.first / 1000,
                    downloadSize.second / 1000,
                ),
            )
        }

        Text(msg.toString())
    }
}

@Composable
private fun ScriptAtlasDownloadRequestAlert(
    viewModel: ScriptsViewModel,
    scriptKey: String?,
    onDismiss: () -> Unit,
) {
    val estimatedSizeBytes = scriptKey?.getQuranScriptFontPackSizeMb()?.first ?: 0

    AlertDialog(
        isOpen = scriptKey != null,
        onClose = onDismiss,
        title = stringResource(Res.string.titleDownloadScriptResources),
        actions = listOf(
            AlertDialogAction(text = stringResource(Res.string.strLabelCancel)),
            AlertDialogAction(
                text = stringResource(Res.string.labelDownload),
                style = AlertDialogActionStyle.Primary,
                onClick = {
                    val key = scriptKey ?: return@AlertDialogAction
                    viewModel.onEvent(ScriptEvent.DownloadAtlas(key, 6))
                },
            ),
        ),
    ) {
        if (scriptKey == null) return@AlertDialog

        Text(
            scriptKey.getQuranScriptName() + "\n" +
                stringResource(
                    Res.string.estimatedSize,
                    formatFileSize(estimatedSizeBytes * 1000L),
                ),
        )
    }
}
