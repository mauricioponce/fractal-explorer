package com.force.fractals

import android.app.Application
import com.force.fractals.core.di.appModules
import org.koin.core.context.startKoin

/** Punto de entrada Android: inicializa el grafo de dependencias de Koin. */
class FractalExplorerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            modules(appModules)
        }
    }
}
