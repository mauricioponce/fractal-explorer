package com.force.fractals.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    secondary = Color(0xFF6D4C41),
    tertiary = Color(0xFF00695C),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    secondary = Color(0xFFBCAAA4),
    tertiary = Color(0xFF4DB6AC),
)

/**
 * Paleta "neón oscuro" de la pantalla de detalle: fondo azul noche, tarjetas elevadas con
 * borde sutil y acento cian. Los fractales se dibujan con `secondary` → `primary`.
 */
private val NeonDarkColors = darkColorScheme(
    primary = Color(0xFF22D3EE),
    onPrimary = Color(0xFF031A22),
    secondary = Color(0xFF14B8A6),
    tertiary = Color(0xFFA78BFA),
    background = Color(0xFF0B1220),
    onBackground = Color(0xFFE6EDF7),
    surface = Color(0xFF0B1220),
    onSurface = Color(0xFFE6EDF7),
    onSurfaceVariant = Color(0xFF8FA0B8),
    surfaceContainer = Color(0xFF111A2B),
    surfaceContainerHigh = Color(0xFF16233A),
    surfaceContainerLowest = Color(0xFF080D18),
    outlineVariant = Color(0xFF1E2A3F),
)

/** Aplica la paleta neón oscuro a [content] sin alterar el theme del resto de la app. */
@Composable
fun FractalNeonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NeonDarkColors,
        typography = MaterialTheme.typography,
        content = content,
    )
}

/**
 * Theme Material3 de la app, común a todas las plataformas.
 *
 * @param colorSchemeOverride esquema que impone la plataforma (p. ej. color dinámico de
 * Android 12+, que depende de `Context` y por eso se calcula en `:androidApp`). Si es
 * `null` se usa la paleta propia, clara u oscura según [darkTheme].
 */
@Composable
fun FractalExplorerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorSchemeOverride: ColorScheme? = null,
    content: @Composable () -> Unit,
) {
    val colorScheme = colorSchemeOverride ?: if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        content = content,
    )
}
