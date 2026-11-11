package com.force.fractals

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.force.fractals.core.navigation.AppNavHost
import com.force.fractals.core.ui.theme.FractalExplorerTheme

/**
 * Raíz de la UI compartida (Android y Desktop). Cada plataforma la hospeda en su contenedor
 * (`MainActivity`, ventana de Compose Desktop) tras iniciar Koin con `appModules`.
 *
 * @param colorSchemeOverride esquema de color específico de la plataforma, si lo hay.
 */
@Composable
fun FractalExplorerRoot(colorSchemeOverride: ColorScheme? = null) {
    FractalExplorerTheme(colorSchemeOverride = colorSchemeOverride) {
        Surface(modifier = Modifier.fillMaxSize()) {
            AppNavHost()
        }
    }
}
