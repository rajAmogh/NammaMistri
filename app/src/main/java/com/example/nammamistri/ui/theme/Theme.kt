package com.example.nammamistri.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = OrangeLight,
    onPrimary = Color.Black,
    primaryContainer = Orange40,
    onPrimaryContainer = Orange80,
    secondary = Amber80,
    onSecondary = Color.Black,
    secondaryContainer = Amber40,
    onSecondaryContainer = Amber80,
    tertiary = Slate80,
    onTertiary = Color.Black,
    tertiaryContainer = Slate40,
    background = DarkBackground,
    onBackground = LightText,
    surface = DarkSurface,
    onSurface = LightText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFBDBDBD),
    error = ErrorRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Orange40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0B2),
    onPrimaryContainer = Color(0xFFBF360C),
    secondary = Amber40,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF8E1),
    onSecondaryContainer = Color(0xFFE65100),
    tertiary = Slate40,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFD8DC),
    background = LightBackground,
    onBackground = DarkText,
    surface = LightSurface,
    onSurface = DarkText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF616161),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun NammaMistriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Use custom scheme always for consistent construction-site readability
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}