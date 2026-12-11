package com.zelagentic.studio.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ZelColors {
    val Background = Color(0xFF0A0E1A)
    val Surface = Color(0xFF121826)
    val Mint = Color(0xFF00E5A0)
    val Violet = Color(0xFF7C4DFF)
    val Sky = Color(0xFF00BFFF)
    val Gold = Color(0xFFFFD700)
    val Danger = Color(0xFFFF5252)
}

private val ZelDarkColors = darkColorScheme(
    primary = ZelColors.Mint,
    onPrimary = Color.Black,
    secondary = ZelColors.Violet,
    onSecondary = Color.White,
    tertiary = ZelColors.Sky,
    background = ZelColors.Background,
    onBackground = Color.White,
    surface = ZelColors.Surface,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1B2335),
    onSurfaceVariant = Color(0xFFB8C0D4),
    error = ZelColors.Danger
)

@Composable
fun ZelAlphaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ZelDarkColors,
        content = content
    )
}
