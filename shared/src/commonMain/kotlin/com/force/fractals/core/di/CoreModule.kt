package com.force.fractals.core.di

import com.force.fractals.core.dispatchers.DefaultDispatcherProvider
import com.force.fractals.core.dispatchers.DispatcherProvider
import org.koin.dsl.module

/**
 * Módulo Koin raíz: provee dependencias transversales (`core`) y agrega los módulos de
 * cada feature. El dominio no conoce Koin (ver skill `dependency-injection-koin`).
 */
val coreModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider() }
}
