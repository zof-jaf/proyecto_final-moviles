package com.example.holocron.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/** Acento principal (ámbar, el color del Holocrón). */
val ColorAmarillo = Color(0xFFFFCA28)

/** Acento principal para el esquema claro (contraste suficiente sobre blanco). */
val ColorAmarilloOscuro = Color(0xFFB28A00)

private val DarkColorScheme = darkColorScheme(
    primary = ColorAmarillo,
    surface = Color(0xFF121212),
    background = Color(0xFF0A0A0A)
)

private val LightColorScheme = lightColorScheme(
    primary = ColorAmarilloOscuro,
    surface = Color(0xFFF5F5F5),
    background = Color(0xFFFFFFFF)
)

@Composable
fun HolocronTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
