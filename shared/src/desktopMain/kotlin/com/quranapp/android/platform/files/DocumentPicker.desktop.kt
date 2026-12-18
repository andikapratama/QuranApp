package com.quranapp.android.platform.files

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import javax.swing.SwingUtilities

@Composable
actual fun rememberDocumentPicker(
    mimeTypes: List<String>,
    onPicked: (String?) -> Unit,
): () -> Unit {
    val currentOnPicked = rememberUpdatedState(onPicked)
    return remember(mimeTypes) {
        {
            SwingUtilities.invokeLater {
                val dialog = FileDialog(null as Frame?, "Open File", FileDialog.LOAD)
                dialog.isVisible = true
                val dir = dialog.directory
                val file = dialog.file
                dialog.dispose()
                val selected = if (dir != null && file != null) File(dir, file).absolutePath else null
                currentOnPicked.value(selected)
            }
        }
    }
}

@Composable
actual fun rememberDocumentCreator(
    mimeType: String,
    suggestedFileName: String,
    onCreated: (String?) -> Unit,
): () -> Unit {
    val currentOnCreated = rememberUpdatedState(onCreated)
    return remember(mimeType, suggestedFileName) {
        {
            SwingUtilities.invokeLater {
                val dialog = FileDialog(null as Frame?, "Save File", FileDialog.SAVE).apply {
                    file = suggestedFileName
                }
                dialog.isVisible = true
                val dir = dialog.directory
                val file = dialog.file
                dialog.dispose()
                val selected = if (dir != null && file != null) File(dir, file).absolutePath else null
                currentOnCreated.value(selected)
            }
        }
    }
}
