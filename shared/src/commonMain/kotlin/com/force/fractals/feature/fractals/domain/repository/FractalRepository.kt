package com.force.fractals.feature.fractals.domain.repository

import com.force.fractals.core.common.Outcome
import com.force.fractals.feature.fractals.domain.model.Fractal

/**
 * Fuente del catálogo de fractales. Definida en el dominio como interfaz; la implementación
 * concreta vive en `data`. Expone resultados tipados ([Outcome]); nunca propaga excepciones
 * de infraestructura (ver skill `error-handling`).
 */
interface FractalRepository {

    /** Devuelve todos los fractales del catálogo. */
    suspend fun getFractals(): Outcome<List<Fractal>>

    /** Devuelve un fractal por su id, o `AppError.NotFound` si no existe. */
    suspend fun getFractal(id: String): Outcome<Fractal>
}
