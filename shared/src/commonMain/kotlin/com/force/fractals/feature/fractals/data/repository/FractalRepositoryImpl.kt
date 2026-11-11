package com.force.fractals.feature.fractals.data.repository

import com.force.fractals.core.common.AppError
import com.force.fractals.core.common.Outcome
import com.force.fractals.core.dispatchers.DispatcherProvider
import com.force.fractals.feature.fractals.data.datasource.FractalCatalogDataSource
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.feature.fractals.domain.repository.FractalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext

/**
 * Implementación del repositorio sobre el catálogo en memoria.
 *
 * Captura cualquier fallo del datasource y lo mapea a [AppError] (skill `error-handling`):
 * no deja escapar excepciones crudas y re-lanza [CancellationException].
 */
internal class FractalRepositoryImpl(
    private val dataSource: FractalCatalogDataSource,
    private val dispatchers: DispatcherProvider,
) : FractalRepository {

    override suspend fun getFractals(): Outcome<List<Fractal>> =
        withContext(dispatchers.default) {
            runCatchingDomain { dataSource.fractals() }
        }

    override suspend fun getFractal(id: String): Outcome<Fractal> =
        withContext(dispatchers.default) {
            when (val result = runCatchingDomain { dataSource.fractals().firstOrNull { it.id == id } }) {
                is Outcome.Failure -> result
                is Outcome.Success ->
                    result.value?.let { Outcome.Success(it) } ?: Outcome.Failure(AppError.NotFound)
            }
        }

    private inline fun <T> runCatchingDomain(block: () -> T): Outcome<T> = try {
        Outcome.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Outcome.Failure(AppError.Unknown(e.message))
    }
}
