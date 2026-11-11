package com.force.fractals

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.force.fractals.core.di.appModules
import org.koin.core.context.startKoin

/** Punto de entrada Desktop: inicia Koin y abre la ventana con la UI compartida. */
fun main() {
    startKoin {
        modules(appModules)
    }
    application {
        Window(onCloseRequest = ::exitApplication, title = "Fractal Explorer") {
            FractalExplorerRoot()
        }
    }
}
