package com.businesspro.platform.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = BusinessProBlue,
    onPrimary = Color.White,
    primaryContainer = BusinessProBlueLight,
    onPrimaryContainer = BusinessProBlueDark,

    secondary = BusinessProGreen,
    onSecondary = Color.White,
    secondaryContainer = BusinessProGreenLight,
    onSecondaryContainer = BusinessProGreenDark,

    tertiary = BusinessProOrange,
    onTertiary = Color.White,
    tertiaryContainer = BusinessProOrangeLight,
    onTertiaryContainer = BusinessProOrangeDark,

    background = BackgroundLight,
    onBackground = TextPrimaryLight,

    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,

    error = BusinessProRed,
    onError = Color.White,
    errorContainer = BusinessProRedLight,
    onErrorContainer = BusinessProRedDark,

    outline = BusinessProGrayLight,
    outlineVariant = BusinessProGrayLighter
)

private val DarkColorScheme = darkColorScheme(
    primary = BusinessProBlueLight,
    onPrimary = Color.Black,
    primaryContainer = BusinessProBlueDark,
    onPrimaryContainer = BusinessProBlueLight,

    secondary = BusinessProGreenLight,
    onSecondary = Color.Black,
    secondaryContainer = BusinessProGreenDark,
    onSecondaryContainer = BusinessProGreenLight,

    tertiary = BusinessProOrangeLight,
    onTertiary = Color.Black,
    tertiaryContainer = BusinessProOrangeDark,
    onTertiaryContainer = BusinessProOrangeLight,

    background = BackgroundDark,
    onBackground = TextPrimaryDark,

    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,

    error = BusinessProRedLight,
    onError = Color.Black,
    errorContainer = BusinessProRedDark,
    onErrorContainer = BusinessProRedLight,

    outline = BusinessProGrayDark,
    outlineVariant = BusinessProGray
)

@Composable
fun BusinessProTheme(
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