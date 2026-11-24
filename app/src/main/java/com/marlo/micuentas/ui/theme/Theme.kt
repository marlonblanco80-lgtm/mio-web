package com.marlo.micuentas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Verde,
    onPrimary = Color.White,
    primaryContainer = VerdeFondo,
    onPrimaryContainer = VerdeOscuro,
    secondary = VerdeClaro,
    onSecondary = Color.White,
    error = RojoDeuda,
    background = Color(0xFFF6F7F4),
    surface = Color(0xFFFFFFFF)
)

private val DarkColors = darkColorScheme(
    primary = VerdeClaro,
    onPrimary = Color(0xFF0B3D0F),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = VerdeClaro,
    onSecondary = Color(0xFF0B3D0F),
    error = Color(0xFFEF9A9A)
)

@Composable
fun MiCuentasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
