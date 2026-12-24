package com.example.sem_pogoda.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueDark80,
    secondary = SkyCyan,
    tertiary = SkyBlueLight,
    primaryContainer = SkyBlueDarkContainer,
    secondaryContainer = SkyBlueDark,
    background = SkyBackgroundDark,
    surface = SkyCardDark,
    surfaceVariant = SkyBlueDarkContainer,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = SkyBlueDark,
    secondary = SkyBlue,
    tertiary = SkyCyan,
    primaryContainer = SkyContainer,
    secondaryContainer = SkyContainer,
    background = SkyBackground,
    surface = SkyCard,
    surfaceVariant = SkyContainer,
    onBackground = SkyBlueDarkContainer,
    onSurface = SkyBlueDarkContainer
)

@Composable
fun Sem_PogodaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
