package com.example.holocron.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AmarilloHolocron = Color(0xFFFFCA28)
private val AmarilloOscuro = Color(0xFFB28A00)

private val DarkColorScheme = darkColorScheme(
    primary = AmarilloHolocron,
    onPrimary = Color(0xFF1A1A1A),
    secondary = Color(0xFFFFE082),
    background = Color(0xFF0B0B0D),
    surface = Color(0xFF15151A),
    surfaceVariant = Color(0xFF25252C)
)

private val LightColorScheme = lightColorScheme(
    primary = AmarilloOscuro,
    onPrimary = Color(0xFF1A1A1A),
    secondary = Color(0xFF7A5C00),
    background = Color(0xFFFFFDF8),
    surface = Color(0xFFF8F4EA),
    surfaceVariant = Color(0xFFF0E9D8)
)

@Composable
fun HolocronTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}
