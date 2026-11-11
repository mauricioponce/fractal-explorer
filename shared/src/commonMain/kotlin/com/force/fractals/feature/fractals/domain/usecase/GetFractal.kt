package com.force.fractals.feature.fractals.domain.usecase

import com.force.fractals.core.common.Outcome
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.feature.fractals.domain.repository.FractalRepository

/** Caso de uso: obtener un fractal por id (AC-8: `NotFound` si no existe). */
class GetFractal(private val repository: FractalRepository) {
    suspend operator fun invoke(id: String): Outcome<Fractal> = repository.getFractal(id)
}
