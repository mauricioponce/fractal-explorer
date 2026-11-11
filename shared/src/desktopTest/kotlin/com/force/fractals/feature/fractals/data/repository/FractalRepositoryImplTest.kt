package com.force.fractals.feature.fractals.data.repository

import com.force.fractals.core.common.AppError
import com.force.fractals.core.common.Outcome
import com.force.fractals.feature.fractals.data.datasource.FractalCatalogDataSource
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.testutil.TestDispatcherProvider
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class FractalRepositoryImplTest {

    private val dataSource = mockk<FractalCatalogDataSource>()
    private val dispatcher = StandardTestDispatcher()
    private val sut = FractalRepositoryImpl(dataSource, TestDispatcherProvider(dispatcher))

    private val binaryTree =
        Fractal("binary-tree")

    @Test
    @DisplayName("getFractals devuelve Success con el catálogo del datasource")
    fun getFractalsSuccess() = runTest(dispatcher) {
        every { dataSource.fractals() } returns listOf(binaryTree)

        val result = sut.getFractals()

        assertEquals(Outcome.Success(listOf(binaryTree)), result)
    }

    @Test
    @DisplayName("getFractal devuelve Success cuando el id existe")
    fun getFractalFound() = runTest(dispatcher) {
        every { dataSource.fractals() } returns listOf(binaryTree)

        val result = sut.getFractal("binary-tree")

        assertEquals(Outcome.Success(binaryTree), result)
    }

    @Test
    @DisplayName("getFractal devuelve Failure(NotFound) cuando el id no existe (CB-1)")
    fun getFractalNotFound() = runTest(dispatcher) {
        every { dataSource.fractals() } returns listOf(binaryTree)

        val result = sut.getFractal("missing")

        assertEquals(Outcome.Failure(AppError.NotFound), result)
    }

    @Test
    @DisplayName("mapea una excepción del datasource a AppError.Unknown (error-handling M2)")
    fun mapsExceptionToUnknown() = runTest(dispatcher) {
        every { dataSource.fractals() } throws IllegalStateException("boom")

        val result = sut.getFractals()

        assertTrue(result is Outcome.Failure)
        assertTrue((result as Outcome.Failure).error is AppError.Unknown)
    }
}
