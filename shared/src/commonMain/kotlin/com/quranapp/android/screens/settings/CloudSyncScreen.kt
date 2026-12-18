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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.common.SwitchItem
import com.quranapp.android.components.common.dialogs.AlertDialog
import com.quranapp.android.components.common.dialogs.AlertDialogAction
import com.quranapp.android.components.common.dialogs.AlertDialogActionStyle
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_check
import com.quranapp.android.generated.resources.dr_icon_refresh
import com.quranapp.android.generated.resources.ic_auto_backup
import com.quranapp.android.sync.CloudAuthTokenResult
import com.quranapp.android.sync.CloudSyncManager
import com.quranapp.android.sync.CloudSyncPreferences
import com.quranapp.android.sync.CloudSyncUiState
import com.quranapp.android.sync.currentAppPackageId
import com.quranapp.android.sync.rememberGoogleDriveConnectLauncher
import com.quranapp.android.theme.alpha
import com.quranapp.android.utils.miscellenous.DateUtils
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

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
    var confirmDisconnect by remember { mutableStateOf(false) }

    val isSyncing = syncState is CloudSyncUiState.Syncing

    val launchGoogleConnect = rememberGoogleDriveConnectLauncher { result ->
        when (result) {
            is CloudAuthTokenResult.Success -> {
                localAuthError = null
                scope.launch {
                    CloudSyncPreferences.setConnected()
                    CloudSyncManager.syncNow(explicitAccessToken = result.accessToken)
                }
            }

            is CloudAuthTokenResult.Cancelled -> {
                // User dismissed account picker; keep quiet
            }

            is CloudAuthTokenResult.NeedsUserConsent -> {
                localAuthError = "Izin Google Drive diperlukan untuk mulai menyinkronkan." to false
            }

            is CloudAuthTokenResult.Error -> {
                localAuthError = result.message to result.isDeveloperConfigError
                scope.launch {
                    CloudSyncPreferences.recordSyncError(result.message)
                }
            }
        }
    }

    val activeError: Pair<String, Boolean>? = when {
        localAuthError != null -> localAuthError
        syncState is CloudSyncUiState.Error -> {
            val e = syncState as CloudSyncUiState.Error
            e.message to e.isDeveloperConfigError
        }
        lastStoredError.isNotBlank() -> lastStoredError to lastStoredError.contains("DEVELOPER_ERROR")
        else -> null
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            AppBar(title = "Cloud Sync (Google Drive)")
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // --- Status / Hero Card ---
            Surface(
                shape = shapes.large,
                color = if (connected) {
                    colorScheme.primaryContainer.alpha(0.5f)
                } else {
                    colorScheme.surfaceContainer
                },
                border = BorderStroke(
                    1.dp,
                    if (connected) colorScheme.primary.alpha(0.28f) else colorScheme.outlineVariant.alpha(0.5f),
                ),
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
                                text = if (connected) "Terhubung ke Google Drive" else "Sinkronisasi Lintas Perangkat",
                                style = typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = when {
                                    isSyncing -> "Menyinkronkan data..."
                                    connected && accountEmail.isNotBlank() -> accountEmail
                                    connected -> "Folder privat appDataFolder aktif"
                                    else -> "Simpan & gabungkan data secara privat di Google Drive Anda — tanpa server pihak ketiga."
                                },
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (connected && lastSyncedAt > 0L) {
                        Text(
                            text = "Terakhir sinkron: ${formatRelativeSyncTime(lastSyncedAt)}",
                            style = typography.labelMedium,
                            color = colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    if (!connected) {
                        Button(
                            onClick = launchGoogleConnect,
                            enabled = !isSyncing,
                            modifier = Modifier.fillMaxWidth(),
                            shape = shapes.medium,
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = colorScheme.onPrimary,
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                text = "Hubungkan Google Drive",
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
                                        val res = CloudSyncManager.syncNow()
                                        if (res is CloudSyncUiState.Error && res.needsReconnect) {
                                            launchGoogleConnect()
                                        }
                                    }
                                },
                                enabled = !isSyncing,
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
                                    text = if (isSyncing) "Menyinkronkan..." else "Sinkronkan Sekarang",
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            // --- Error & Developer Setup Help (if OAuth client isn't registered yet) ---
            if (activeError != null) {
                val (errMsg, isDevConfig) = activeError
                Surface(
                    shape = shapes.medium,
                    color = colorScheme.errorContainer.alpha(0.55f),
                    border = BorderStroke(1.dp, colorScheme.error.alpha(0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Sinkronisasi Gagal",
                            style = typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.error,
                        )
                        Text(
                            text = errMsg,
                            style = typography.bodySmall,
                            color = colorScheme.onSurface,
                        )
                        if (isDevConfig) {
                            val pkg = remember { currentAppPackageId() }
                            HorizontalDivider(color = colorScheme.error.alpha(0.2f))
                            Text(
                                text = "Setup sekali di Google Cloud Console (gratis, tanpa server):\n" +
                                    "1. Aktifkan Google Drive API\n" +
                                    "2. Buat OAuth Consent Screen (External, tambahkan email Anda di Test Users)\n" +
                                    "3. Buat Android OAuth Client ID dengan package:\n   $pkg",
                                style = typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = colorScheme.onSurface.alpha(0.88f),
                            )
                        }
                    }
                }
            }

            // --- Auto-Sync Toggle (when connected) ---
            if (connected) {
                SwitchItem(
                    title = "Sinkronisasi Otomatis",
                    subtitle = "Sinkronkan otomatis saat membuka aplikasi dan setelah selesai membaca",
                    checked = autoSync,
                ) { enabled ->
                    scope.launch {
                        CloudSyncPreferences.setAutoSync(enabled)
                    }
                }
            }

            // --- What Gets Synced ---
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
                        text = "Data yang Disinkronkan",
                        style = typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                    )

                    val items = listOf(
                        "Terakhir Dibaca & Riwayat Bacaan (posisi terbaru otomatis menang)",
                        "Bookmark, Koleksi, & Surah Favorit (digabung tanpa menghapus data)",
                        "Progres Belajar Tajwid & Latihan Kuis",
                        "Pengaturan Reading Assist (Guided), ukuran teks, & pilihan script",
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
                        text = "Privasi: File sinkronisasi disimpan di folder aplikasi tersembunyi (appDataFolder) milik akun Google Drive Anda sendiri. Aplikasi tidak dapat melihat file Drive Anda yang lain.",
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            // --- Disconnect Button ---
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
                    Text("Putuskan Google Drive")
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (confirmDisconnect) {
        AlertDialog(
            isOpen = true,
            onClose = { confirmDisconnect = false },
            title = "Putuskan Google Drive?",
            actions = listOf(
                AlertDialogAction(text = "Batal"),
                AlertDialogAction(
                    text = "Putuskan",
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
                text = "Data di perangkat ini tidak akan dihapus, tetapi perubahan baru tidak lagi disinkronkan ke perangkat lain.",
                style = typography.bodyMedium,
            )
        }
    }
}

private fun formatRelativeSyncTime(syncedAtMillis: Long): String {
    val diffSec = ((DateUtils.now().toEpochMilliseconds() - syncedAtMillis) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> "Baru saja"
        diffSec < 3600L -> "${diffSec / 60L} menit yang lalu"
        diffSec < 86_400L -> "${diffSec / 3600L} jam yang lalu"
        else -> "${diffSec / 86_400L} hari yang lalu"
    }
}
