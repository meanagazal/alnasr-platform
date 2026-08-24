package com.manna.alnasr.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Dark = darkColorScheme(
    primary = Color(0xFFD5B36A),
    onPrimary = Color(0xFF1D1608),
    secondary = Color(0xFF83B69E),
    background = Color(0xFF07110D),
    surface = Color(0xFF0D1A15),
    surfaceVariant = Color(0xFF14251E),
    onBackground = Color(0xFFF5F0E7),
    onSurface = Color(0xFFF5F0E7),
    outline = Color(0xFF3C4E46)
)

private val Light = lightColorScheme(
    primary = Color(0xFF785B19),
    onPrimary = Color.White,
    secondary = Color(0xFF356B53),
    background = Color(0xFFF7F4EC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEDE8DB),
    onBackground = Color(0xFF17221D),
    onSurface = Color(0xFF17221D),
    outline = Color(0xFF9A988E)
)

@Composable
fun AlNasrTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
