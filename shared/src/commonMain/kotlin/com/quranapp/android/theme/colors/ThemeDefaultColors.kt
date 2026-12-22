package com.quranapp.android.theme.colors

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

class ThemeDefaultColors : BaseColors() {
    override fun lightColors(): ColorScheme {
        return lightColorScheme(
            primary = Color(0xFF007A4D),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD6F2E4),
            onPrimaryContainer = Color(0xFF002114),
            secondary = Color(0xFF006B7A),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFCBEFF4),
            onSecondaryContainer = Color(0xFF002025),
            tertiary = Color(0xFF9C3E00),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFFFDBC8),
            onTertiaryContainer = Color(0xFF331100),
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFF0F0F0),
            onBackground = Color(0xFF000000),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF1B1B1F),
            surfaceVariant = Color(0xFFE1E2EC),
            onSurfaceVariant = Color(0xFF44464F),
            inverseOnSurface = Color(0xFFF2F0F4),
            inverseSurface = Color(0xFF303034),
            inversePrimary = Color(0xFF4BD399),
            surfaceContainer = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFFFF),
        )
    }

    override fun darkColors(): ColorScheme {
        return darkColorScheme(
            primary = Color(0xFF4BD399),
            onPrimary = Color(0xFF003823),
            primaryContainer = Color(0xFF005134),
            onPrimaryContainer = Color(0xFFC4F5DC),
            secondary = Color(0xFF5ED4E5),
            onSecondary = Color(0xFF00363E),
            secondaryContainer = Color(0xFF004F5A),
            onSecondaryContainer = Color(0xFFCBEFF4),
            tertiary = Color(0xFFFFB68C),
            onTertiary = Color(0xFF531F00),
            tertiaryContainer = Color(0xFF762E00),
            onTertiaryContainer = Color(0xFFFFDBC8),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF101010),
            onBackground = Color(0xFFE0E0E0),
            surface = Color(0xFF202020),
            onSurface = Color(0xFFE0E0E0),
            surfaceVariant = Color(0xFF303030),
            onSurfaceVariant = Color(0xFFC4C6D0),
            inverseOnSurface = Color(0xFF1B1B1F),
            inverseSurface = Color(0xFFE0E0E0),
            inversePrimary = Color(0xFF007A4D),
            surfaceContainerLow = Color(0xFF202020),
            surfaceContainer = Color(0xFF202020),
        )
    }
}