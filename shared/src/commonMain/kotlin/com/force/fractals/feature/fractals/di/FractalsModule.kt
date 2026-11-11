package com.force.fractals.feature.fractals.di

import com.force.fractals.feature.fractals.data.datasource.FractalCatalogDataSource
import com.force.fractals.feature.fractals.data.datasource.InMemoryFractalCatalogDataSource
import com.force.fractals.feature.fractals.data.repository.FractalRepositoryImpl
import com.force.fractals.feature.fractals.domain.geometry.FractalGenerator
import com.force.fractals.feature.fractals.domain.geometry.FractalGeneratorRegistry
import com.force.fractals.feature.fractals.domain.repository.FractalRepository
import com.force.fractals.feature.fractals.domain.usecase.GetFractal
import com.force.fractals.feature.fractals.domain.usecase.GetFractals
import com.force.fractals.feature.fractals.presentation.detail.FractalDetailViewModel
import com.force.fractals.feature.fractals.plugin.FractalPlugins
import com.force.fractals.feature.fractals.presentation.list.FractalListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Grafo Koin de la feature `fractals`. Enlaza interfaces de dominio a sus implementaciones
 * de datos y declara los ViewModels. Inyección por constructor; el dominio no conoce Koin
 * (skill `dependency-injection-koin`).
 */
val fractalsModule = module {
    // data
    single<FractalCatalogDataSource> { InMemoryFractalCatalogDataSource(get()) }
    single<FractalRepository> { FractalRepositoryImpl(get(), get()) }

    // domain — un generador por fractal (vienen de FractalPlugins), resueltos por el registry
    factory<List<FractalGenerator>> { FractalPlugins.all.map { it.generator } }
    factory { FractalGeneratorRegistry(get()) }
    factoryOf(::GetFractals)
    factoryOf(::GetFractal)

    // presentation
    viewModel { FractalListViewModel(get()) }
    viewModel { (id: String) -> FractalDetailViewModel(id, get(), get(), get()) }
}
