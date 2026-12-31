package com.vision2027.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Lavender = Color(0xFFEDE6FA)
private val Beige = Color(0xFFF6EDE1)
private val Burgundy = Color(0xFF702747)
private val Ink = Color(0xFF261C26)
private val BurgundyLight = Color(0xFFE08AB0)

private val LightColors = lightColorScheme(
    primary = Burgundy,
    onPrimary = Color.White,
    background = Beige,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    secondaryContainer = Lavender,
    onSecondaryContainer = Burgundy
)

private val DarkColors = darkColorScheme(
    primary = BurgundyLight,
    onPrimary = Color(0xFF1a121a),
    background = Color(0xFF1a121a),
    onBackground = Color(0xFFf3eaf3),
    surface = Color(0xFF2a1f2e),
    onSurface = Color(0xFFf3eaf3),
    secondaryContainer = Color(0xFF241a2b),
    onSecondaryContainer = BurgundyLight
)

@Composable
fun VisionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}