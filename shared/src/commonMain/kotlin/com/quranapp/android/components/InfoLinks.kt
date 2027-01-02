package com.quranapp.android.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.quranapp.android.components.common.dialogs.AlertDialog
import com.quranapp.android.components.common.dialogs.AlertDialogAction
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.strLabelClose
import com.quranapp.android.generated.resources.strMsgCouldNotOpenPage
import com.quranapp.android.generated.resources.strMsgSomethingWrong
import com.quranapp.android.generated.resources.strMsgTryLater
import com.quranapp.android.platform.Platform
import com.quranapp.android.utils.app.Logger
import com.quranapp.android.utils.app.UrlsManager
import org.jetbrains.compose.resources.stringResource

@Composable
fun rememberInfoLinks(): (urlKey: String) -> Unit {
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        isOpen = showError,
        onClose = { showError = false },
        title = stringResource(Res.string.strMsgSomethingWrong),
        actions = listOf(AlertDialogAction(stringResource(Res.string.strLabelClose))),
    ) {
        Text(
            stringResource(Res.string.strMsgCouldNotOpenPage) + " " +
                stringResource(Res.string.strMsgTryLater)
        )
    }

    return { urlKey ->
        try {
            val url = UrlsManager.resolveUrl(urlKey)
            if (!url.isNullOrEmpty()) {
                Platform.links.browse(url)
            }
        } catch (e: Exception) {
            Logger.saveError(e, "InfoUtils.open")
            showError = true
        }
    }
}
