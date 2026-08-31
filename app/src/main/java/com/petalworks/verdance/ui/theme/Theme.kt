package com.petalworks.verdance.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VerdanceColors = darkColorScheme(
    primary = BloomMagenta,
    secondary = LeafBright,
    tertiary = Amber,
    background = SoilDark,
    surface = SoilMid,
    onPrimary = Cream,
    onBackground = Cream,
    onSurface = Cream,
    error = Warn,
)

@Composable
fun VerdanceTheme(content: @Composable () -> Unit) {
    isSystemInDarkTheme() // the game always renders its own dark terrarium regardless of system theme
    MaterialTheme(
        colorScheme = VerdanceColors,
        typography = VerdanceTypography,
        content = content,
    )
}
