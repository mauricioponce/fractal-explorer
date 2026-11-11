package com.force.fractals.core.common

/**
 * Resultado tipado de una operación del dominio que puede fallar.
 *
 * Alternativa explícita a lanzar excepciones: la capa de datos mapea cualquier fallo a un
 * [AppError] y lo envuelve en [Failure]; el éxito viaja en [Success].
 */
sealed interface Outcome<out T> {
    data class Success<T>(val value: T) : Outcome<T>
    data class Failure(val error: AppError) : Outcome<Nothing>
}

/** Ejecuta [block] si el resultado es [Outcome.Success]. */
inline fun <T> Outcome<T>.onSuccess(block: (T) -> Unit): Outcome<T> {
    if (this is Outcome.Success) block(value)
    return this
}

/** Ejecuta [block] si el resultado es [Outcome.Failure]. */
inline fun <T> Outcome<T>.onFailure(block: (AppError) -> Unit): Outcome<T> {
    if (this is Outcome.Failure) block(error)
    return this
}
