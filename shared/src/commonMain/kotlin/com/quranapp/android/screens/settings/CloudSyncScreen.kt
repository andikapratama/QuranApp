package com.quranapp.android.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.components.common.SwitchItem
import com.quranapp.android.components.common.dialogs.AlertDialog
import com.quranapp.android.components.common.dialogs.AlertDialogAction
import com.quranapp.android.components.common.dialogs.AlertDialogActionStyle
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.cloudSyncGoogleDrive
import com.quranapp.android.generated.resources.cloud_sync_appdata_active
import com.quranapp.android.generated.resources.cloud_sync_auto_sub
import com.quranapp.android.generated.resources.cloud_sync_auto_title
import com.quranapp.android.generated.resources.cloud_sync_connect_button
import com.quranapp.android.generated.resources.cloud_sync_connecting_button
import com.quranapp.android.generated.resources.cloud_sync_connected_title
import com.quranapp.android.generated.resources.cloud_sync_consent_needed
import com.quranapp.android.generated.resources.cloud_sync_disconnect_button
import com.quranapp.android.generated.resources.cloud_sync_disconnect_confirm
import com.quranapp.android.generated.resources.cloud_sync_disconnect_msg
import com.quranapp.android.generated.resources.cloud_sync_disconnect_title
import com.quranapp.android.generated.resources.cloud_sync_disconnected_desc
import com.quranapp.android.generated.resources.cloud_sync_disconnected_title
import com.quranapp.android.generated.resources.cloud_sync_failed_title
import com.quranapp.android.generated.resources.cloud_sync_item_history
import com.quranapp.android.generated.resources.cloud_sync_item_library
import com.quranapp.android.generated.resources.cloud_sync_item_settings
import com.quranapp.android.generated.resources.cloud_sync_item_tajweed
import com.quranapp.android.generated.resources.cloud_sync_last_synced
import com.quranapp.android.generated.resources.cloud_sync_privacy_note
import com.quranapp.android.generated.resources.cloud_sync_sync_now_button
import com.quranapp.android.generated.resources.cloud_sync_syncing_button
import com.quranapp.android.generated.resources.cloud_sync_syncing_status
import com.quranapp.android.generated.resources.cloud_sync_time_days_ago
import com.quranapp.android.generated.resources.cloud_sync_time_hours_ago
import com.quranapp.android.generated.resources.cloud_sync_time_just_now
import com.quranapp.android.generated.resources.cloud_sync_time_minutes_ago
import com.quranapp.android.generated.resources.cloud_sync_unavailable_desc
import com.quranapp.android.generated.resources.cloud_sync_what_synced_title
import com.quranapp.android.generated.resources.dr_icon_check
import com.quranapp.android.generated.resources.dr_icon_close
import com.quranapp.android.generated.resources.dr_icon_refresh
import com.quranapp.android.generated.resources.ic_auto_backup
import com.quranapp.android.generated.resources.strLabelCancel
import com.quranapp.android.sync.CloudAuthTokenResult
import com.quranapp.android.sync.CloudSyncManager
import com.quranapp.android.sync.CloudSyncPreferences
import com.quranapp.android.sync.CloudSyncUiState
import com.quranapp.android.sync.rememberGoogleDriveConnectLauncher
import com.quranapp.android.theme.alpha
import com.quranapp.android.utils.miscellenous.DateUtils
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CloudSyncScreen() {
    val scope = rememberCoroutineScope()
    val connected = CloudSyncPreferences.observeConnected()
    val autoSync = CloudSyncPreferences.observeAutoSync()
    val accountEmail = CloudSyncPreferences.observeAccountEmail()
    val lastSyncedAt = CloudSyncPreferences.observeLastSyncedAt()
    val lastStoredError = CloudSyncPreferences.observeLastError()
    val syncState by CloudSyncManager.uiState.collectAsStateWithLifecycle()

    var localAuthError by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var isConnecting by remember { mutableStateOf(false) }
    var confirmDisconnect by remember { mutableStateOf(false) }

    // Clear stale persisted errors when disconnected so old failed connect attempts don't linger
    LaunchedEffect(connected, lastStoredError) {
        if (!connected && lastStoredError.isNotBlank()) {
            CloudSyncPreferences.clearLastError()
        }
    }

    val isSyncing = syncState is CloudSyncUiState.Syncing
    val isBusy = isSyncing || isConnecting
    val consentNeededMessage = stringResource(Res.string.cloud_sync_consent_needed)
    val unavailableMessage = stringResource(Res.string.cloud_sync_unavailable_desc)

    val launchGoogleConnectRaw = rememberGoogleDriveConnectLauncher { result ->
        isConnecting = false
        when (result) {
            is CloudAuthTokenResult.Success -> {
                localAuthError = null
                scope.launch {
                    CloudSyncPreferences.setConnected()
                    CloudSyncManager.syncNow(explicitAccessToken = result.accessToken)
                }
            }

            is CloudAuthTokenResult.Cancelled -> Unit

            is CloudAuthTokenResult.NeedsUserConsent -> {
                localAuthError = consentNeededMessage to false
            }

            is CloudAuthTokenResult.Error -> {
                localAuthError = result.message to result.isDeveloperConfigError
            }
        }
    }

    val launchGoogleConnect: () -> Unit = {
        localAuthError = null
        CloudSyncManager.clearError()
        isConnecting = true
        scope.launch { CloudSyncPreferences.clearLastError() }
        launchGoogleConnectRaw()
    }

    val activeErrorMessage: String? = when {
        localAuthError != null -> {
            val (msg, isDev) = localAuthError!!
            if (isDev || msg.isBlank()) unavailableMessage else msg
        }
        syncState is CloudSyncUiState.Error -> {
            val e = syncState as CloudSyncUiState.Error
            if (e.isDeveloperConfigError || e.message.isBlank()) unavailableMessage else e.message
        }
        connected && lastStoredError.isNotBlank() -> lastStoredError
        else -> null
    }

    val isDark = ThemeUtils.observeDarkTheme()

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            AppBar(
                title = stringResource(Res.string.cloudSyncGoogleDrive),
                bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
                shadowElevation = if (isDark) 4.dp else 1.dp,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues.withoutBottom())
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 24.dp + paddingValues.calculateBottomPadding(),
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = shapes.large,
                color = if (connected) {
                    colorScheme.primaryContainer.alpha(0.5f)
                } else {
                    colorScheme.surfaceContainerLow
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = shapes.medium,
                            color = if (connected) colorScheme.primary else colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(46.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_auto_backup),
                                    contentDescription = null,
                                    tint = if (connected) colorScheme.onPrimary else colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    if (connected) Res.string.cloud_sync_connected_title
                                    else Res.string.cloud_sync_disconnected_title,
                                ),
                                style = typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = when {
                                    isSyncing -> stringResource(Res.string.cloud_sync_syncing_status)
                                    connected && accountEmail.isNotBlank() -> accountEmail
                                    connected -> stringResource(Res.string.cloud_sync_appdata_active)
                                    else -> stringResource(Res.string.cloud_sync_disconnected_desc)
                                },
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (connected && lastSyncedAt > 0L) {
                        Text(
                            text = stringResource(
                                Res.string.cloud_sync_last_synced,
                                formatRelativeSyncTime(lastSyncedAt),
                            ),
                            style = typography.labelMedium,
                            color = colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    if (!connected) {
                        Button(
                            onClick = launchGoogleConnect,
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth(),
                            shape = shapes.medium,
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = colorScheme.onPrimary,
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                text = stringResource(
                                    if (isConnecting) Res.string.cloud_sync_connecting_button
                                    else Res.string.cloud_sync_connect_button,
                                ),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    localAuthError = null
                                    scope.launch {
                                        CloudSyncPreferences.clearLastError()
                                        val res = CloudSyncManager.syncNow()
                                        if (res is CloudSyncUiState.Error && res.needsReconnect) {
                                            launchGoogleConnect()
                                        }
                                    }
                                },
                                enabled = !isBusy,
                                modifier = Modifier.weight(1f),
                                shape = shapes.medium,
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colorScheme.onPrimary,
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(Res.drawable.dr_icon_refresh),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(
                                        if (isSyncing) Res.string.cloud_sync_syncing_button
                                        else Res.string.cloud_sync_sync_now_button,
                                    ),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            if (activeErrorMessage != null) {
                Surface(
                    shape = shapes.medium,
                    color = colorScheme.errorContainer.alpha(0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.cloud_sync_failed_title),
                                style = typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.error,
                            )
                            Text(
                                text = activeErrorMessage,
                                style = typography.bodySmall,
                                color = colorScheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = {
                                localAuthError = null
                                CloudSyncManager.clearError()
                                scope.launch { CloudSyncPreferences.clearLastError() }
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.dr_icon_close),
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            if (connected) {
                SwitchItem(
                    title = stringResource(Res.string.cloud_sync_auto_title),
                    subtitle = stringResource(Res.string.cloud_sync_auto_sub),
                    checked = autoSync,
                ) { enabled ->
                    scope.launch {
                        CloudSyncPreferences.setAutoSync(enabled)
                    }
                }
            }

            Surface(
                shape = shapes.medium,
                color = colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.cloud_sync_what_synced_title),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                    )

                    val items = listOf(
                        stringResource(Res.string.cloud_sync_item_history),
                        stringResource(Res.string.cloud_sync_item_library),
                        stringResource(Res.string.cloud_sync_item_tajweed),
                        stringResource(Res.string.cloud_sync_item_settings),
                    )

                    items.forEach { line ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.dr_icon_check),
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                            Text(
                                text = line,
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.4f))

                    Text(
                        text = stringResource(Res.string.cloud_sync_privacy_note),
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (connected) {
                OutlinedButton(
                    onClick = { confirmDisconnect = true },
                    enabled = !isSyncing,
                    modifier = Modifier.fillMaxWidth(),
                    shape = shapes.medium,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colorScheme.error,
                    ),
                    border = BorderStroke(1.dp, colorScheme.error.alpha(0.45f)),
                ) {
                    Text(stringResource(Res.string.cloud_sync_disconnect_button))
                }
            }

            Spacer(Modifier.height(16.dp))
        }
        }
    }

    if (confirmDisconnect) {
        AlertDialog(
            isOpen = true,
            onClose = { confirmDisconnect = false },
            title = stringResource(Res.string.cloud_sync_disconnect_title),
            actions = listOf(
                AlertDialogAction(text = stringResource(Res.string.strLabelCancel)),
                AlertDialogAction(
                    text = stringResource(Res.string.cloud_sync_disconnect_confirm),
                    style = AlertDialogActionStyle.Danger,
                    onClick = {
                        scope.launch {
                            CloudSyncManager.disconnect()
                            localAuthError = null
                        }
                    },
                ),
            ),
        ) {
            Text(
                text = stringResource(Res.string.cloud_sync_disconnect_msg),
                style = typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun formatRelativeSyncTime(syncedAtMillis: Long): String {
    val diffSec = ((DateUtils.now().toEpochMilliseconds() - syncedAtMillis) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> stringResource(Res.string.cloud_sync_time_just_now)
        diffSec < 3600L -> stringResource(Res.string.cloud_sync_time_minutes_ago, (diffSec / 60L).toInt())
        diffSec < 86_400L -> stringResource(Res.string.cloud_sync_time_hours_ago, (diffSec / 3600L).toInt())
        else -> stringResource(Res.string.cloud_sync_time_days_ago, (diffSec / 86_400L).toInt())
    }
}
