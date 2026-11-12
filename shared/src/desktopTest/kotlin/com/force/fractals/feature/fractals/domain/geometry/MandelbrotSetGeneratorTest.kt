package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.math.roundToInt

class MandelbrotSetGeneratorTest {

    private val sut = MandelbrotSetGenerator()

    private fun at(depth: Int) = sut.generate(FractalParameters(recursionDepth = depth))

    // Se compara con tolerancia de 1e-4: 1 - y no es exacto en Float.
    private fun key(v: Float) = (v * 10_000f).roundToInt()

    @Test
    @DisplayName("declara el id mandelbrot-set")
    fun declaresId() {
        assertEquals("mandelbrot-set", sut.id)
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
    @DisplayName("ocupa una fracción razonable de la ventana (el conjunto tiene área)")
    fun hasAreaLikeTheRealSet() {
        // El área del conjunto es ≈ 1,506 sobre una ventana de 9: ≈ 17 %.
        val fraction = at(5).size / (300f * 300f)
        assertTrue(fraction in 0.12f..0.25f, "fracción $fraction")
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
    @DisplayName("es simétrico respecto al eje real (c y su conjugado pertenecen a la vez)")
    fun isSymmetricAboutRealAxis() {
        val points = at(3).map { key(it.startX) to key(it.startY) }.toSet()
        at(3).forEach {
            assertTrue(key(it.startX) to key(1f - it.startY) in points, "falta el simétrico de $it")
        }
    }

    @Test
    @DisplayName("incluye el origen y excluye c = 1 y c = −2,5 (fuera del conjunto)")
    fun containsOriginButNotOutsidePoints() {
        val points = at(5).map { key(it.startX) to key(it.startY) }
        // El origen (c = 0) cae a 2/3 del ancho (re ∈ [−2, 1]) y a mitad de alto.
        val nearOrigin = points.any { (x, y) ->
            kotlin.math.abs(x - 6_667) < 200 && kotlin.math.abs(y - 5_000) < 200
        }
        assertTrue(nearOrigin, "no hay puntos cerca de c = 0")
        // A la derecha de c = 0,5 no queda nada (el extremo derecho es 0,25).
        assertTrue(points.none { (x, _) -> x > 8_000 }, "hay puntos a la derecha de c ≈ 0,5")
    }

    @Test
    @DisplayName("es determinista")
    fun isDeterministic() {
        assertEquals(at(3), at(3))
    }

    @Test
    @DisplayName("usa bandas horizontales de profundidad de 0 a 7")
    fun depthBands() {
        val bands = at(5).map { it.depth }.toSet()
        assertTrue(bands.all { it in 0..7 })
        assertTrue(bands.size > 1)
    }
}
