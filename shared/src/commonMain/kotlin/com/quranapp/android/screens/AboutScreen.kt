package com.quranapp.android.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quranapp.android.api.ApiConfig
import com.quranapp.android.components.common.AppBar
import com.quranapp.android.components.common.ListItem
import com.quranapp.android.components.rememberInfoLinks
import com.quranapp.android.extensions.withoutBottom
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.about_license_desc
import com.quranapp.android.generated.resources.about_license_title
import com.quranapp.android.generated.resources.about_open_source_title
import com.quranapp.android.generated.resources.about_upstream_desc
import com.quranapp.android.generated.resources.about_upstream_title
import com.quranapp.android.generated.resources.appLogs
import com.quranapp.android.generated.resources.dr_icon_bug
import com.quranapp.android.generated.resources.dr_icon_chevron_right
import com.quranapp.android.generated.resources.dr_icon_help
import com.quranapp.android.generated.resources.dr_icon_info
import com.quranapp.android.generated.resources.dr_icon_privacy_policy
import com.quranapp.android.generated.resources.dr_logo
import com.quranapp.android.generated.resources.github
import com.quranapp.android.generated.resources.icon_copy
import com.quranapp.android.generated.resources.icon_github_2
import com.quranapp.android.generated.resources.strTitleAboutUs
import com.quranapp.android.generated.resources.strTitleAppVersion
import com.quranapp.android.generated.resources.strTitleHelpSupport
import com.quranapp.android.generated.resources.strTitlePrivacyPolicy
import com.quranapp.android.generated.resources.strTitleSendFeedback
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import com.quranapp.android.platform.Platform
import com.quranapp.android.theme.ThemeUtils
import com.quranapp.android.theme.observeDarkTheme
import com.quranapp.android.utils.app.APP_VERSION_NAME
import com.quranapp.android.utils.app.UrlsManager
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private data class AboutItem(
    val icon: DrawableResource,
    val title: StringResource,
    val onClick: () -> Unit,
)

@Composable
private fun aboutItems(openLink: (String) -> Unit): List<AboutItem> {
    return listOf(
        AboutItem(Res.drawable.dr_icon_info, Res.string.strTitleAboutUs) {
            openLink(UrlsManager.URL_KEY_ABOUT)
        },
        AboutItem(Res.drawable.dr_icon_bug, Res.string.strTitleSendFeedback) {
            openLink(UrlsManager.URL_KEY_FEEDBACK)
        },
        AboutItem(Res.drawable.dr_icon_help, Res.string.strTitleHelpSupport) {
            openLink(UrlsManager.URL_KEY_HELP)
        },
        AboutItem(Res.drawable.dr_icon_privacy_policy, Res.string.strTitlePrivacyPolicy) {
            openLink(UrlsManager.URL_KEY_PRIVACY_POLICY)
        },
        AboutItem(Res.drawable.icon_github_2, Res.string.github) {
            Platform.links.browse(ApiConfig.GITHUB_REPOSITORY_URL)
        },
        AboutItem(Res.drawable.dr_icon_bug, Res.string.appLogs) {
            Platform.navigator.navigate(AppRoute.Screen(AppRoutes.APP_LOGS))
        },
    )
}

@Composable
fun AboutScreen() {
    val items = aboutItems(rememberInfoLinks())
    val isDark = ThemeUtils.observeDarkTheme()

    Scaffold(
        containerColor = if (isDark) colorScheme.background else Color.White,
        topBar = {
            AppBar(
                title = stringResource(Res.string.strTitleAboutUs),
                bgColor = if (isDark) colorScheme.surfaceContainer else Color.White,
                shadowElevation = if (isDark) 4.dp else 1.dp,
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it.withoutBottom())
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 16.dp + it.calculateBottomPadding(),
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VersionCard()
            items.forEach { item ->
                ListItem(
                    title = item.title,
                    leading = {
                        Icon(
                            painter = painterResource(item.icon),
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp),
                            tint = colorScheme.onSurface
                        )
                    },
                    trailing = {
                        Icon(
                            painter = painterResource(Res.drawable.dr_icon_chevron_right),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                ) { item.onClick() }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(Res.string.about_open_source_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            ListItem(
                title = Res.string.about_upstream_title,
                subtitle = Res.string.about_upstream_desc,
                leading = {
                    Icon(
                        painter = painterResource(Res.drawable.icon_github_2),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = colorScheme.onSurface,
                    )
                },
                trailing = {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_chevron_right),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                },
            ) {
                Platform.links.browse(ApiConfig.UPSTREAM_REPOSITORY_URL)
            }

            ListItem(
                title = Res.string.about_license_title,
                subtitle = Res.string.about_license_desc,
                leading = {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_info),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = colorScheme.onSurface,
                    )
                },
                trailing = {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_chevron_right),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                },
            ) {
                Platform.links.browse(ApiConfig.GITHUB_LICENSE_URL)
            }
        }
    }
}

@Composable
private fun VersionCard() {
    ListItem(
        title = Res.string.strTitleAppVersion,
        subtitleStr = APP_VERSION_NAME,
        leading = {
            Icon(
                painter = painterResource(Res.drawable.dr_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp),
                tint = Color.Unspecified
            )
        },
        trailing = {
            Icon(
                painter = painterResource(Res.drawable.icon_copy),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
    ) {
        Platform.system.clipboardManager.copy(APP_VERSION_NAME)
        Platform.messages.showClipboard("Version name copied")
    }
}
