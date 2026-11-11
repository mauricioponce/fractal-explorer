package com.force.fractals.testutil

import com.force.fractals.core.dispatchers.DispatcherProvider
import kotlinx.coroutines.test.TestDispatcher

/**
 * [DispatcherProvider] para tests. Por defecto todos los dispatchers son [main]; se puede
 * pasar uno distinto en `default`/`io` para comprobar qué trabajo sale del hilo principal.
 */
class TestDispatcherProvider(
    main: TestDispatcher,
    default: TestDispatcher = main,
) : DispatcherProvider {
    override val main = main
    override val default = default
}
