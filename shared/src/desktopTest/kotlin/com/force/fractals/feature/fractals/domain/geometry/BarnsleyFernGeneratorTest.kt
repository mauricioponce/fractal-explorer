package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class BarnsleyFernGeneratorTest {

    private val sut = BarnsleyFernGenerator()

    private fun at(depth: Int) = sut.generate(FractalParameters(recursionDepth = depth))

    @Test
    @DisplayName("declara el tipo BARNSLEY_FERN")
    fun declaresType() {
        assertEquals("barnsley-fern", sut.id)
    }

    @Test
    @DisplayName("expone profundidad (1–5, default 3) y grosor (1–6)")
    fun exposesOwnControls() {
        assertEquals(listOf(FractalControl.DEPTH, FractalControl.THICKNESS), sut.controls.map { it.control })
        val depth = sut.controls.first { it.control == FractalControl.DEPTH }
        assertEquals(1f..5f, depth.range)
        assertEquals(3f, depth.defaultValue)
        assertTrue(depth.discrete)
    }

    @Test
    @DisplayName("genera 4000 puntos por nivel de profundidad")
    fun pointCountScalesWithDepth() {
        for (depth in 1..5) {
            assertEquals(depth * 4_000, at(depth).size, "profundidad $depth")
        }
    }

    @Test
    @DisplayName("cada punto es un segmento degenerado dentro de [0, 1]")
    fun pointsAreDegenerateAndNormalized() {
        at(5).forEach {
            assertEquals(it.startX, it.endX)
            assertEquals(it.startY, it.endY)
            assertTrue(it.startX in 0f..1f && it.startY in 0f..1f, "fuera de rango: $it")
        }
    }

    @Test
    @DisplayName("es determinista")
    fun isDeterministic() {
        assertEquals(at(3), at(3))
    }

    @Test
    @DisplayName("usa bandas de profundidad de 0 a 3")
    fun depthBands() {
        val bands = at(5).map { it.depth }.toSet()
        assertTrue(bands.all { it in 0..3 })
        assertTrue(bands.size > 1)
    }
}
