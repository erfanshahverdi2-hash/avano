package com.avano.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val DarkColors = darkColorScheme(
    primary = Teal,
    onPrimary = Color(0xFF06110D),
    primaryContainer = Color(0xFF0C4B3A),
    onPrimaryContainer = Color(0xFFB8F5E4),
    secondary = Blue,
    onSecondary = Color(0xFF06121C),
    secondaryContainer = Color(0xFF123A57),
    onSecondaryContainer = Color(0xFFCDEBFF),
    tertiary = Pink,
    onTertiary = Color(0xFF1C0A10),
    tertiaryContainer = Color(0xFF5A2334),
    onTertiaryContainer = Color(0xFFFFD9E3),
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnVariant,
    outline = Color(0xFF33404F),
    error = Color(0xFFFF8A8A),
    onError = Color(0xFF2A0606)
)

private val LightColors = lightColorScheme(
    primary = TealDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB9F3E1),
    onPrimaryContainer = Color(0xFF002018),
    secondary = Color(0xFF1F6E9E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCDE8FF),
    onSecondaryContainer = Color(0xFF001E2E),
    tertiary = Color(0xFF9A3B57),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD9E3),
    onTertiaryContainer = Color(0xFF3E0016),
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnVariant,
    outline = Color(0xFFBFC9D8),
    error = Color(0xFFB3261E),
    onError = Color.White
)

@Composable
fun AvanoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    // App is Persian-first: force right-to-left layout.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colors,
            typography = AppTypography,
            content = content
        )
    }
}
