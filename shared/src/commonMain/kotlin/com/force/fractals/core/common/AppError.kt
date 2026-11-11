package com.force.fractals.core.common

/**
 * Errores de negocio tipados que cruzan las capas hacia presentación.
 *
 * El dominio y la capa de datos exponen fallos como [AppError]; nunca propagan
 * excepciones de infraestructura (ver skill `error-handling`).
 */
sealed interface AppError {
    /** No se encontró el recurso solicitado. */
    data object NotFound : AppError

    /** Fallo no clasificado; [message] es solo para logs, no para UI. */
    data class Unknown(val message: String?) : AppError
}
