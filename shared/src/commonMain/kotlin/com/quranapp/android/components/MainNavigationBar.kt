package com.quranapp.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quranapp.android.components.common.dialogs.SimpleTooltip
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.col_graduation
import com.quranapp.android.generated.resources.col_moon_star
import com.quranapp.android.generated.resources.col_sun
import com.quranapp.android.generated.resources.dr_icon_search
import com.quranapp.android.generated.resources.dr_icon_settings
import com.quranapp.android.generated.resources.ic_library
import com.quranapp.android.generated.resources.library
import com.quranapp.android.generated.resources.nav_learn
import com.quranapp.android.generated.resources.quran_kareem
import com.quranapp.android.generated.resources.strHintSearch
import com.quranapp.android.generated.resources.strTitleQuran
import com.quranapp.android.generated.resources.strTitleSettings
import com.quranapp.android.generated.resources.theme_dark
import com.quranapp.android.generated.resources.theme_light
import com.quranapp.android.generated.resources.theme_switch_to_dark
import com.quranapp.android.generated.resources.theme_switch_to_light
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.AppThemeMode
import com.quranapp.android.platform.Platform
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.alpha
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.app.FeatureBadgeManager
import com.quranapp.android.utils.app.FeatureNode
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

enum class MainDestination {
    LEARN,
    QURAN,
    LIBRARY,
}

val MainBottomNavBarHeight = 68.dp

@Composable
fun mainBottomNavigationOuterHeight(): Dp {
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return MainBottomNavBarHeight + navBarBottom
}

/**
 * Compact shared top app bar for Home destinations (Quran, Learn, Library)
 * with Search, Light/Dark theme toggle, and Menu button.
 */
@Composable
fun MainDestinationTopBar(
    title: String,
    modifier: Modifier = Modifier,
) {
    val isDarkTheme = ThemeUtils.observeDarkTheme()
    val themeScope = rememberCoroutineScope()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.surfaceContainer)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )

        SimpleTooltip(text = stringResource(Res.string.strHintSearch)) {
            IconButton(
                onClick = {
                    Platform.navigator.navigate(AppRoute.Screen(AppRoutes.SEARCH))
                },
            ) {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_search),
                    contentDescription = stringResource(Res.string.strHintSearch),
                    tint = colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        SimpleTooltip(
            text = stringResource(if (isDarkTheme) Res.string.theme_light else Res.string.theme_dark),
        ) {
            IconButton(
                onClick = {
                    val nextMode = if (isDarkTheme) AppThemeMode.Light else AppThemeMode.Dark
                    themeScope.launch {
                        ThemeUtils.setThemeMode(nextMode)
                        ThemeUtils.applyNightMode(nextMode)
                    }
                },
            ) {
                Icon(
                    painter = painterResource(
                        if (isDarkTheme) Res.drawable.col_sun else Res.drawable.col_moon_star
                    ),
                    contentDescription = stringResource(
                        if (isDarkTheme) Res.string.theme_switch_to_light else Res.string.theme_switch_to_dark,
                    ),
                    tint = colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        val badgeState by FeatureBadgeManager.state.collectAsState()
        SimpleTooltip(text = stringResource(Res.string.strTitleSettings)) {
            IconButton(
                onClick = {
                    Platform.navigator.navigate(AppRoute.Screen(AppRoutes.SETTINGS))
                },
            ) {
                BadgedBox(
                    badge = {
                        if (badgeState.shouldShow(FeatureNode.SETTINGS)) {
                            Badge(containerColor = colorScheme.primary)
                        }
                    },
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_settings),
                        contentDescription = stringResource(Res.string.strTitleSettings),
                        tint = colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/**
 * Phone bottom navigation bar with Learn (left), Quran calligraphy pill (center), Library (right).
 */
@Composable
fun MainBottomNavigationBar(
    currentDestination: MainDestination,
    onSelectDestination: (MainDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dividerColor = colorScheme.outlineVariant.alpha(0.55f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.surfaceContainer)
            .drawBehind {
                drawLine(
                    color = dividerColor,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(MainBottomNavBarHeight)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavItem(
                label = stringResource(Res.string.nav_learn),
                icon = Res.drawable.col_graduation,
                isActive = currentDestination == MainDestination.LEARN,
                onClick = { onSelectDestination(MainDestination.LEARN) },
            )

            val isQuranSelected = currentDestination == MainDestination.QURAN
            Box(
                modifier = Modifier
                    .height(50.dp)
                    .width(142.dp)
                    .clip(CircleShape)
                    .background(if (isQuranSelected) colorScheme.primary else Color.Transparent)
                    .border(
                        width = 1.dp,
                        color = if (isQuranSelected) Color.Transparent else colorScheme.outlineVariant,
                        shape = CircleShape,
                    )
                    .clickable { onSelectDestination(MainDestination.QURAN) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.quran_kareem),
                    contentDescription = stringResource(Res.string.strTitleQuran),
                    tint = if (isQuranSelected) {
                        colorScheme.onPrimary
                    } else {
                        colorScheme.onSurface.alpha(0.75f)
                    },
                )
            }

            BottomNavItem(
                label = stringResource(Res.string.library),
                icon = Res.drawable.ic_library,
                isActive = currentDestination == MainDestination.LIBRARY,
                onClick = { onSelectDestination(MainDestination.LIBRARY) },
            )
        }
    }
}

@Composable
private fun RowScope.BottomNavItem(
    label: String,
    icon: DrawableResource,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (isActive) colorScheme.primary else colorScheme.onSurface.alpha(0.72f)

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(CircleShape)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = typography.labelSmall,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = tint,
        )
    }
}

/**
 * Tablet & Desktop navigation rail displaying the same 3 destinations with the Quran calligraphy badge.
 */
@Composable
fun MainNavigationRail(
    currentDestination: MainDestination,
    onSelectDestination: (MainDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dividerColor = colorScheme.outlineVariant.alpha(0.55f)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(96.dp)
            .background(colorScheme.surfaceContainer)
            .drawBehind {
                drawLine(
                    color = dividerColor,
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(vertical = 18.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val isQuranSelected = currentDestination == MainDestination.QURAN
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isQuranSelected) colorScheme.primary else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = if (isQuranSelected) Color.Transparent else colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp),
                )
                .clickable { onSelectDestination(MainDestination.QURAN) }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(Res.drawable.quran_kareem),
                contentDescription = stringResource(Res.string.strTitleQuran),
                tint = if (isQuranSelected) {
                    colorScheme.onPrimary
                } else {
                    colorScheme.onSurface.alpha(0.8f)
                },
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        RailNavItem(
            label = stringResource(Res.string.nav_learn),
            icon = Res.drawable.col_graduation,
            isActive = currentDestination == MainDestination.LEARN,
            onClick = { onSelectDestination(MainDestination.LEARN) },
        )

        RailNavItem(
            label = stringResource(Res.string.library),
            icon = Res.drawable.ic_library,
            isActive = currentDestination == MainDestination.LIBRARY,
            onClick = { onSelectDestination(MainDestination.LIBRARY) },
        )
    }
}

@Composable
private fun RailNavItem(
    label: String,
    icon: DrawableResource,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (isActive) colorScheme.primary.alpha(0.12f) else Color.Transparent
    val tint = if (isActive) colorScheme.primary else colorScheme.onSurface.alpha(0.75f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = typography.labelSmall,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = tint,
        )
    }
}
