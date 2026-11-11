package com.force.fractals.core.di

import com.force.fractals.feature.fractals.di.fractalsModule
import org.koin.core.module.Module

/**
 * Lista única de módulos Koin de la app. La agregación de features vive aquí para mantener
 * el grafo centralizado; añadir una feature nueva es sumar su módulo a esta lista.
 */
val appModules: List<Module> = listOf(
    coreModule,
    fractalsModule,
)
