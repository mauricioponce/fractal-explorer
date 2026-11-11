package com.force.fractals.feature.fractals.domain.usecase

import com.force.fractals.core.common.AppError
import com.force.fractals.core.common.Outcome
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.feature.fractals.domain.repository.FractalRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class GetFractalsTest {

    private val repository = mockk<FractalRepository>()
    private val sut = GetFractals(repository)

    @Test
    @DisplayName("devuelve el catálogo que entrega el repositorio (AC-1)")
    fun returnsCatalog() = runTest {
        // Given
        val catalog = listOf(
            Fractal("binary-tree"),
        )
        coEvery { repository.getFractals() } returns Outcome.Success(catalog)
        // When
        val result = sut()
        // Then
        assertEquals(Outcome.Success(catalog), result)
    }

    @Test
    @DisplayName("propaga el error del repositorio sin transformarlo")
    fun propagatesError() = runTest {
        // Given
        coEvery { repository.getFractals() } returns Outcome.Failure(AppError.Unknown("x"))
        // When
        val result = sut()
        // Then
        assertEquals(Outcome.Failure(AppError.Unknown("x")), result)
    }
}
