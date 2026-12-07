package com.example.reciperoulette.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Tomato,
    onPrimary = Color.White,
    primaryContainer = TomatoContainer,
    onPrimaryContainer = OnTomatoContainer,
    secondary = Herb,
    onSecondary = Color.White,
    secondaryContainer = HerbContainer,
    onSecondaryContainer = OnHerbContainer,
    background = Cream,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink,
    surfaceVariant = CreamVariant,
    onSurfaceVariant = OnCreamVariant
)

private val DarkColors = darkColorScheme(
    primary = TomatoDark,
    onPrimary = OnTomatoContainer,
    primaryContainer = TomatoContainerDark,
    onPrimaryContainer = TomatoContainer,
    secondary = HerbDark,
    onSecondary = OnHerbContainer,
    secondaryContainer = HerbContainerDark,
    onSecondaryContainer = HerbContainer,
    background = BackgroundDark,
    onBackground = Cream,
    surface = BackgroundDark,
    onSurface = Cream,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = CreamVariant
)

// Dynamic color is turned off on purpose so the app always uses our own palette
@Composable
fun RecipeRouletteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}