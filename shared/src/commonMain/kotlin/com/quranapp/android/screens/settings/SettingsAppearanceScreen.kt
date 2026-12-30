package com.quranapp.android.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.common.SwitchItem
import com.quranapp.android.components.reader.guided.ColorVisionModeSelector
import com.quranapp.android.components.reader.guided.colorVisionModeTitle
import com.quranapp.android.components.settings.ListItemCategoryLabel
import com.quranapp.android.components.settings.SettingsThemeItem
import com.quranapp.android.components.settings.ThemeItem
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.appearance
import com.quranapp.android.generated.resources.dynamic_color
import com.quranapp.android.generated.resources.dynamic_color_description
import com.quranapp.android.generated.resources.guided_color_vision_sub
import com.quranapp.android.generated.resources.guided_color_vision_title
import com.quranapp.android.generated.resources.strLabelSystemDefault
import com.quranapp.android.generated.resources.strLabelThemeDark
import com.quranapp.android.generated.resources.strLabelThemeLight
import com.quranapp.android.generated.resources.theme_amoled
import com.quranapp.android.generated.resources.theme_blue
import com.quranapp.android.generated.resources.theme_colors
import com.quranapp.android.generated.resources.theme_default
import com.quranapp.android.generated.resources.theme_mode
import com.quranapp.android.generated.resources.theme_mono
import com.quranapp.android.generated.resources.theme_purple
import com.quranapp.android.generated.resources.theme_red
import com.quranapp.android.generated.resources.theme_violet
import com.quranapp.android.generated.resources.theme_yellow
import com.quranapp.android.platform.AppThemeMode
import com.quranapp.android.reader.guided.GuidedReadingPreferences
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.colors.ThemeAmoledColors
import com.quranapp.android.theme.colors.ThemeBlueColors
import com.quranapp.android.theme.colors.ThemeDefaultColors
import com.quranapp.android.theme.colors.ThemeMonoColors
import com.quranapp.android.theme.colors.ThemePurpleColors
import com.quranapp.android.theme.colors.ThemeRedColors
import com.quranapp.android.theme.colors.ThemeVioletColors
import com.quranapp.android.theme.colors.ThemeYellowColors
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.theme.observeIsDynamicColor
import com.quranapp.android.theme.observeThemeColor
import com.quranapp.android.theme.observeThemeMode
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val cachedThemeColorItems: List<ThemeItem> by lazy {
    listOf(
        ThemeItem(ThemeUtils.THEME_COLOR_DEFAULT, Res.string.theme_default, ThemeDefaultColors()),
        ThemeItem(ThemeUtils.THEME_COLOR_AMOLED, Res.string.theme_amoled, ThemeAmoledColors()),
        ThemeItem(ThemeUtils.THEME_COLOR_BLUE, Res.string.theme_blue, ThemeBlueColors()),
        ThemeItem(ThemeUtils.THEME_COLOR_RED, Res.string.theme_red, ThemeRedColors()),
        ThemeItem(ThemeUtils.THEME_COLOR_PURPLE, Res.string.theme_purple, ThemePurpleColors()),
        ThemeItem(ThemeUtils.THEME_COLOR_VIOLET, Res.string.theme_violet, ThemeVioletColors()),
        ThemeItem(ThemeUtils.THEME_COLOR_YELLOW, Res.string.theme_yellow, ThemeYellowColors()),
        ThemeItem(ThemeUtils.THEME_COLOR_MONO, Res.string.theme_mono, ThemeMonoColors()),
    )
}

fun themeColorItems(): List<ThemeItem> = cachedThemeColorItems

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAppearanceScreen() {
    val themeItems = remember { themeColorItems() }
    val themeRows = remember(themeItems) { themeItems.chunked(4) }

    val coroutineScope = rememberCoroutineScope()
    val isDarkTheme = ThemeUtils.observeDarkTheme()
    val themeMode = ThemeUtils.observeThemeMode()
    val themeColor = ThemeUtils.observeThemeColor()
    val isDynamicColor = ThemeUtils.observeIsDynamicColor()
    val colorVisionMode = GuidedReadingPreferences.observeColorVisionMode()

    val themeModeOptions = remember {
        listOf(
            AppThemeMode.System to Res.string.strLabelSystemDefault,
            AppThemeMode.Light to Res.string.strLabelThemeLight,
            AppThemeMode.Dark to Res.string.strLabelThemeDark,
        )
    }

    Scaffold(
        containerColor = if (isDarkTheme) colorScheme.background else Color.White,
        topBar = {
            AppBar(
                title = stringResource(Res.string.appearance),
                bgColor = if (isDarkTheme) colorScheme.surfaceContainer else Color.White,
                shadowElevation = if (isDarkTheme) 4.dp else 1.dp,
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 16.dp,
                    bottom = 120.dp + paddingValues.calculateBottomPadding(),
                ),
        ) {
            // 1. Inline 3-way Theme Mode Selector (1 tap, no extra modal sheet)
            ListItemCategoryLabel(title = stringResource(Res.string.theme_mode))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                themeModeOptions.forEach { (mode, labelRes) ->
                    val selected = themeMode == mode
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shapes.medium)
                            .clickable {
                                coroutineScope.launch {
                                    ThemeUtils.setThemeMode(mode)
                                    ThemeUtils.applyNightMode(mode)
                                }
                            },
                        shape = shapes.medium,
                        color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (selected) colorScheme.primary else colorScheme.outlineVariant,
                        ),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                style = typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (ThemeUtils.isDynamicColorSupported()) {
                SwitchItem(
                    title = Res.string.dynamic_color,
                    subtitle = Res.string.dynamic_color_description,
                    checked = isDynamicColor,
                ) {
                    coroutineScope.launch {
                        ThemeUtils.setDynamicColor(it)
                    }
                }
            }

            if (!ThemeUtils.isDynamicColorSupported() || !isDynamicColor) {
                ListItemCategoryLabel(title = stringResource(Res.string.theme_colors))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    themeRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowItems.forEach { themeItem ->
                                Box(modifier = Modifier.weight(1f)) {
                                    SettingsThemeItem(
                                        themeItem = themeItem,
                                        isDarkTheme = isDarkTheme,
                                        currentThemeColor = themeColor,
                                    ) {
                                        coroutineScope.launch {
                                            ThemeUtils.setThemeColor(it)
                                        }
                                    }
                                }
                            }

                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = colorScheme.outlineVariant.copy(alpha = 0.5f),
            )

            // 2. Color Vision Accessibility Palette (canonical home)
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.guided_color_vision_title),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = colorVisionModeTitle(colorVisionMode),
                        style = typography.labelMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Text(
                    text = stringResource(Res.string.guided_color_vision_sub),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )

                ColorVisionModeSelector(
                    selected = colorVisionMode,
                    isDark = isDarkTheme,
                    onSelect = { mode ->
                        coroutineScope.launch { GuidedReadingPreferences.setColorVisionMode(mode) }
                    },
                )
            }
        }
        }
    }
}
