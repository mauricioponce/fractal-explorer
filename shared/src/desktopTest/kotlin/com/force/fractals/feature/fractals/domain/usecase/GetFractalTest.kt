package com.force.fractals.feature.fractals.domain.usecase

import com.force.fractals.core.common.AppError
import com.force.fractals.core.common.Outcome
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.feature.fractals.domain.repository.FractalRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class GetFractalTest {

    private val repository = mockk<FractalRepository>()
    private val sut = GetFractal(repository)

    @Test
    @DisplayName("devuelve Success con el fractal cuando el repositorio lo encuentra")
    fun found() = runTest {
        // Given
        val fractal = Fractal("binary-tree")
        coEvery { repository.getFractal("binary-tree") } returns Outcome.Success(fractal)
        // When
        val result = sut("binary-tree")
        // Then
        assertEquals(Outcome.Success(fractal), result)
        coVerify(exactly = 1) { repository.getFractal("binary-tree") }
    }

    @Test
    @DisplayName("propaga Failure(NotFound) cuando el id no existe (AC-8)")
    fun notFound() = runTest {
        // Given
        coEvery { repository.getFractal("nope") } returns Outcome.Failure(AppError.NotFound)
        // When
        val result = sut("nope")
        // Then
        assertEquals(Outcome.Failure(AppError.NotFound), result)
    }
}
