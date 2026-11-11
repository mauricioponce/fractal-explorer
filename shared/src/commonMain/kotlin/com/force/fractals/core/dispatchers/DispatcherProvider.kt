package com.force.fractals.core.dispatchers

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Abstracción inyectable sobre los dispatchers de corrutinas.
 *
 * Evita hardcodear `Dispatchers.*` (ver skill `coroutines-flow`), de modo que los tests
 * puedan sustituirlos por un `TestDispatcher`.
 */
interface DispatcherProvider {
    val main: CoroutineDispatcher
    val default: CoroutineDispatcher
}

/** Implementación de producción respaldada por [Dispatchers]. */
class DefaultDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Main
    override val default: CoroutineDispatcher = Dispatchers.Default
}
