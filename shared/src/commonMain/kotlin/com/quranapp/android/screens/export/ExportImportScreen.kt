package com.quranapp.android.screens.export

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.quranapp.android.backup.ExportKeys
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.common.ListItem
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_settings
import com.quranapp.android.generated.resources.ic_bookmark
import com.quranapp.android.generated.resources.labelExport
import com.quranapp.android.generated.resources.labelImport
import com.quranapp.android.generated.resources.msgExportBookmarks
import com.quranapp.android.generated.resources.msgExportSettings
import com.quranapp.android.generated.resources.msgImportBookmarks
import com.quranapp.android.generated.resources.msgImportSettings
import com.quranapp.android.generated.resources.strTitleBookmarks
import com.quranapp.android.generated.resources.strTitleSettings
import com.quranapp.android.generated.resources.titleExportData
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal data class ExportOption(
    val key: String,
    val title: StringResource,
    val description: StringResource,
    val icon: DrawableResource,
)

internal fun dataOptions(forExport: Boolean) = listOf(
    ExportOption(
        ExportKeys.SETTINGS,
        Res.string.strTitleSettings,
        if (forExport) Res.string.msgExportSettings else Res.string.msgImportSettings,
        Res.drawable.dr_icon_settings,
    ),
    ExportOption(
        ExportKeys.BOOKMARKS,
        Res.string.strTitleBookmarks,
        if (forExport) Res.string.msgExportBookmarks else Res.string.msgImportBookmarks,
        Res.drawable.ic_bookmark,
    ),
)

internal val exportSelectionSaver = listSaver<Set<String>, String>(
    save = { value -> value.toList() },
    restore = { saved -> saved.toSet() },
)

internal fun selectedScopes(selectedItems: Set<String>): Map<String, Boolean> {
    return dataOptions(forExport = true).associate { it.key to (it.key in selectedItems) }
}

@Composable
fun ExportImportScreen() {
    val tabs = listOf(Res.string.labelExport, Res.string.labelImport)
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabs.size },
    )
    val coroutineScope = rememberCoroutineScope()
    val isDark = ThemeUtils.observeDarkTheme()

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            AppBar(
                title = stringResource(Res.string.titleExportData),
                bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
                shadowElevation = 0.dp,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding.withoutBottom()),
        ) {
            PrimaryTabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = if (isDark) colorScheme.surfaceContainer else Color.White,
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(stringResource(title), style = typography.labelLarge) },
                        selected = pagerState.currentPage == index,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
            ) { page ->
                if (page == 0) ExportPage()
                if (page == 1) ImportPage()
            }
        }
    }
}

@Composable
internal fun CategorySelection(
    forExport: Boolean,
    selectedItems: Set<String>,
    onSelectedItemsChange: (Set<String>) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val options = dataOptions(forExport)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.medium,
        color = colorScheme.surfaceContainerLow,
    ) {
        Column {
            options.forEachIndexed { index, option ->
                DataOptionRow(
                    option = option,
                    checked = option.key in selectedItems,
                    onCheckedChange = { checked ->
                        onSelectedItemsChange(
                            if (checked) selectedItems + option.key else selectedItems - option.key
                        )
                    },
                )

                if (index < options.lastIndex) {
                    HorizontalDivider(color = colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
internal fun SelectedActionButton(
    text: String,
    icon: DrawableResource,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .height(56.dp),
        shape = RoundedCornerShape(50),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = typography.titleMedium,
        )
    }
}

@Composable
private fun DataOptionRow(
    option: ExportOption,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ListItem(
        title = option.title,
        subtitle = option.description,
        leading = {
            Icon(
                painter = painterResource(option.icon),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
            )
        },
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        }
    ) { onCheckedChange(!checked) }
}
