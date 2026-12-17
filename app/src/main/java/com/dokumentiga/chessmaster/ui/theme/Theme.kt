package com.dokumentiga.chessmaster.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = androidx.compose.ui.graphics.Color(0xFF52665A),
    background = WarmBackground,
    surface = androidx.compose.ui.graphics.Color(0xFFFFFEFA)
)

private val DarkColors = darkColorScheme(
    primary = ForestGreenDark,
    background = DarkBackground,
    surface = androidx.compose.ui.graphics.Color(0xFF18221C),
    secondary = androidx.compose.ui.graphics.Color(0xFFB9CCBE)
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
