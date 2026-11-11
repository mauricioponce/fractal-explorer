package com.force.fractals.feature.fractals.domain.usecase

import com.force.fractals.core.common.Outcome
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.feature.fractals.domain.repository.FractalRepository

/** Caso de uso: obtener el catálogo de fractales (AC-1). */
class GetFractals(private val repository: FractalRepository) {
    suspend operator fun invoke(): Outcome<List<Fractal>> = repository.getFractals()
}
