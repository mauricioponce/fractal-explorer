package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.math.hypot
import kotlin.math.roundToInt

class JuliaSetGeneratorTest {

    private val sut = JuliaSetGenerator()

    private fun at(depth: Int) = sut.generate(FractalParameters(recursionDepth = depth))

    @Test
    @DisplayName("declara el id julia-set")
    fun declaresId() {
        assertEquals("julia-set", sut.id)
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
    @DisplayName("la parte rellena es no vacía y menor que la malla completa")
    fun fillsPartOfTheGrid() {
        for (depth in 1..5) {
            val cells = (60 * depth) * (60 * depth)
            val count = at(depth).size
            assertTrue(count in 1 until cells, "profundidad $depth: $count de $cells celdas")
        }
    }

    @Test
    @DisplayName("más profundidad da más resolución, es decir más puntos")
    fun moreDepthMeansMorePoints() {
        val counts = (1..5).map { at(it).size }
        assertEquals(counts.sorted(), counts)
        assertTrue(counts.first() < counts.last())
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
    @DisplayName("el conjunto cabe en el disco inscrito (las esquinas escapan)")
    fun staysInsideInscribedDisc() {
        at(5).forEach {
            val distance = hypot(it.startX - 0.5f, it.startY - 0.5f)
            assertTrue(distance <= 0.5f, "fuera del disco: $it")
        }
    }

    @Test
    @DisplayName("es simétrico respecto al centro, como todo Julia de z² + c")
    fun isPointSymmetric() {
        // Se compara con tolerancia de 1e-4: 1 - x no es exacto en Float.
        fun key(v: Float) = (v * 10_000f).roundToInt()
        val points = at(3).map { key(it.startX) to key(it.startY) }.toSet()
        at(3).forEach {
            assertTrue(key(1f - it.startX) to key(1f - it.startY) in points, "falta el simétrico de $it")
        }
    }

    @Test
    @DisplayName("es determinista")
    fun isDeterministic() {
        assertEquals(at(3), at(3))
    }

    @Test
    @DisplayName("usa bandas radiales de profundidad de 0 a 7")
    fun depthBands() {
        val bands = at(5).map { it.depth }.toSet()
        assertTrue(bands.all { it in 0..7 })
        assertTrue(bands.size > 1)
    }
}
