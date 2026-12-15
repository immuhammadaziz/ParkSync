package com.example.parksync.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = AccentPrimary,
    onPrimaryContainer = Color.White,
    secondary = SecondaryGrey,
    onSecondary = Color.White,
    secondaryContainer = BackgroundSurface,
    onSecondaryContainer = TextDark,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    background = BackgroundSurface,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = BackgroundSurface,
    onSurfaceVariant = SecondaryGrey,
    surfaceContainer = BackgroundSurface,
    surfaceContainerLow = BackgroundSurface,
    surfaceContainerHigh = BackgroundSurface,
    outline = BorderOutline,
    outlineVariant = BorderOutline,
    error = DangerRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = AccentPrimary,
    onPrimaryContainer = Color.White,
    secondary = SecondaryGrey,
    onSecondary = Color.White,
    secondaryContainer = BackgroundSurface,
    onSecondaryContainer = TextDark,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    background = BackgroundSurface,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = BackgroundSurface,
    onSurfaceVariant = SecondaryGrey,
    surfaceContainer = BackgroundSurface,
    surfaceContainerLow = BackgroundSurface,
    surfaceContainerHigh = BackgroundSurface,
    outline = BorderOutline,
    outlineVariant = BorderOutline,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun ParkSyncTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
