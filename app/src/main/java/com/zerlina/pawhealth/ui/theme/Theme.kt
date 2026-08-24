package com.zerlina.pawhealth.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PawGreen,
    secondary = PawBlue,
    tertiary = PawAmber,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    primaryContainer = PawDarkGreen,
    onPrimaryContainer = Color.White,
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFB0B0B0),
    secondaryContainer = PawBlue.copy(alpha = 0.2f),
    tertiaryContainer = PawAmber.copy(alpha = 0.2f)
)

private val LightColorScheme = lightColorScheme(
    primary = PawGreen,
    secondary = PawBlue,
    tertiary = PawAmber,
    background = PawBackground,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = PawText,
    onSurface = PawText,
    primaryContainer = PawLightGreen,
    onPrimaryContainer = PawDarkGreen,
    surfaceVariant = PawSoftBackground,
    onSurfaceVariant = PawMuted,
    secondaryContainer = PawLightBlue,
    tertiaryContainer = PawLightAmber
)

@Composable
fun PawHealthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
