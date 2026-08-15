package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = FoundryOrangePrimary,
    onPrimary = Color.White,
    primaryContainer = FoundryCharcoalCardElevated,
    onPrimaryContainer = FoundryOrangeLight,
    secondary = FoundryPurpleSecondary,
    onSecondary = Color.White,
    secondaryContainer = FoundryCharcoalCardElevated,
    onSecondaryContainer = FoundryPurpleLight,
    tertiary = FoundryCyanAccent,
    onTertiary = Color.Black,
    background = FoundryCharcoalDark,
    onBackground = FoundryTextPrimaryDark,
    surface = FoundryCharcoalSurface,
    onSurface = FoundryTextPrimaryDark,
    surfaceVariant = FoundryCharcoalCard,
    onSurfaceVariant = FoundryTextSecondaryDark,
    outline = FoundryBorderDark,
    outlineVariant = FoundryBorderDark.copy(alpha = 0.6f)
)

private val LightColorScheme = lightColorScheme(
    primary = FoundryOrangePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFECE0),
    onPrimaryContainer = FoundryOrangeDark,
    secondary = FoundryPurpleSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = FoundryPurpleSecondary,
    tertiary = FoundryCyanAccent,
    onTertiary = Color.White,
    background = FoundryLightBg,
    onBackground = FoundryTextPrimaryLight,
    surface = FoundryLightSurface,
    onSurface = FoundryTextPrimaryLight,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = FoundryTextSecondaryLight,
    outline = FoundryLightBorder,
    outlineVariant = FoundryLightBorder.copy(alpha = 0.7f)
)

@Composable
fun FoundryTheme(
    themePreference: String = "DARK", // "SYSTEM", "LIGHT", "DARK"
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference.uppercase()) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

