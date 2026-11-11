package com.force.fractals.feature.fractals.data.datasource

import com.force.fractals.feature.fractals.domain.geometry.FractalGenerator
import com.force.fractals.feature.fractals.domain.model.Fractal

/** Fuente de datos del catálogo. Abstrae de dónde salen los fractales (hoy, en memoria). */
internal interface FractalCatalogDataSource {
    fun fractals(): List<Fractal>
}

/**
 * Catálogo en memoria derivado de los generadores registrados: un [Fractal] por generador,
 * en el mismo orden. Añadir un fractal no requiere tocar esta clase.
 */
internal class InMemoryFractalCatalogDataSource(
    private val generators: List<FractalGenerator>,
) : FractalCatalogDataSource {

    override fun fractals(): List<Fractal> = generators.map { Fractal(id = it.id) }
}
