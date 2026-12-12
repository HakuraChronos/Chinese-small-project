package com.shuijiao.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cambridge Dictionary–inspired academic palette
val CambridgeNavy = Color(0xFF1D2A57)
val CambridgeNavyDark = Color(0xFF111936)
val CambridgeYellow = Color(0xFFFEC400)
val CambridgeBlue = Color(0xFF0057B7)
val CambridgeSkyBg = Color(0xFFEAF2FF)

private val LightColorScheme = lightColorScheme(
    primary = CambridgeNavy,
    onPrimary = Color.White,
    primaryContainer = CambridgeSkyBg,
    onPrimaryContainer = CambridgeNavy,
    secondary = CambridgeBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF4CC),
    onSecondaryContainer = Color(0xFF3A2B00),
    tertiary = CambridgeYellow,
    onTertiary = CambridgeNavyDark,
    background = Color(0xFFF3F5F8),
    onBackground = Color(0xFF182032),
    surface = Color.White,
    onSurface = Color(0xFF182032),
    surfaceVariant = Color(0xFFE9EEF5),
    onSurfaceVariant = Color(0xFF4F5B72),
    outline = Color(0xFFD0D7E2)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = CambridgeNavyDark,
    primaryContainer = Color(0xFF233262),
    onPrimaryContainer = Color(0xFFD9E6FF),
    secondary = CambridgeYellow,
    onSecondary = CambridgeNavyDark,
    secondaryContainer = Color(0xFF3A3214),
    onSecondaryContainer = Color(0xFFFFE799),
    tertiary = CambridgeYellow,
    onTertiary = CambridgeNavyDark,
    background = Color(0xFF0F1526),
    onBackground = Color(0xFFEDF1F7),
    surface = Color(0xFF172038),
    onSurface = Color(0xFFEDF1F7),
    surfaceVariant = Color(0xFF222E4D),
    onSurfaceVariant = Color(0xFFB5C0D4),
    outline = Color(0xFF36456B)
)

@Composable
fun ShuiJiaoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
