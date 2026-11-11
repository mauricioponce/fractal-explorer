package com.force.fractals.di

import com.force.fractals.core.dispatchers.DispatcherProvider
import com.force.fractals.feature.fractals.di.fractalsModule
import org.junit.jupiter.api.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

/**
 * Verifica que el grafo Koin de la feature es resoluble en verify-time
 * (skill `dependency-injection-koin` M5): un binding faltante falla aquí, no en runtime.
 */
class KoinGraphTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `el modulo de fractals define todas sus dependencias`() {
        // El ViewModel de detalle recibe un `id: String` por parámetro en runtime; se indica
        // a verify() para que no lo considere un binding faltante del grafo.
        // - `String`: el id llega por parametersOf() en runtime.
        // - `DispatcherProvider`: lo provee `coreModule`, que vive fuera de esta feature.
        fractalsModule.verify(
            extraTypes = listOf(String::class, DispatcherProvider::class),
        )
    }
}
