package com.example.fintech_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlueLight,
    onPrimary = Color.White,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = LightPrimaryContainer,
    secondary = BrandAccent,
    onSecondary = Color.White,
    background = BodyDark,
    onBackground = DarkOnSurface,
    surface = CardDark,
    onSurface = DarkOnSurface,
    outlineVariant = CardBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = BrandBlueDark,
    secondary = BrandAccent,
    onSecondary = Color.White,
    background = BodyLight,
    onBackground = LightOnSurface,
    surface = CardLight,
    onSurface = LightOnSurface,
    outlineVariant = CardBorderLight
)

@Composable
fun Fintech_appTheme(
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
