package com.dokumentiga.chessmaster.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF082B57),
    secondary = Color(0xFF3977B9),
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = Color(0xFF10233D),
    surface = Color.White,
    onSurface = Color(0xFF10233D),
    surfaceVariant = Color(0xFFEAF2FC),
    onSurfaceVariant = Color(0xFF526780),
    outline = Color(0xFF8298B3)
)

private val DarkColors = darkColorScheme(
    primary = BluePrimaryDark,
    onPrimary = Color(0xFF082B45),
    primaryContainer = Color(0xFF174A7E),
    onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = Color(0xFF9CC7F5),
    background = DarkBackground,
    surface = Color(0xFF14243A),
    surfaceVariant = Color(0xFF203653),
    onSurface = Color(0xFFEAF3FF),
    onSurfaceVariant = Color(0xFFB4C7DE)
)

@Composable
fun ChessMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
