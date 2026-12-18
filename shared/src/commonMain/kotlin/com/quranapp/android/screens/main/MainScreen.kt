package com.quranapp.android.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.quranapp.android.components.miscellenous.LastCrashReportDialog
import com.quranapp.android.components.player.RecitationPlayerSheet
import com.quranapp.android.screens.reader.ReaderIndexScreen

@Composable
fun MainScreen() {
    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LastCrashReportDialog()

    Box(modifier = Modifier.fillMaxSize()) {
        ReaderIndexScreen(bottomBarInset = navBarBottomInset)

        RecitationPlayerSheet(
            collapsedBottomInset = navBarBottomInset,
        )
    }
}
