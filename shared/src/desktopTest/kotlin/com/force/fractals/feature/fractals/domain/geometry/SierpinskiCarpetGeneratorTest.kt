package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.math.abs

class SierpinskiCarpetGeneratorTest {

    private val sut = SierpinskiCarpetGenerator()

    private fun at(depth: Int) = sut.generate(FractalParameters(recursionDepth = depth))

    /** Huecos retirados hasta la profundidad n: 1 + 8 + 64 + … = (8ⁿ − 1) / 7. */
    private fun holes(depth: Int): Int {
        var total = 0
        var perLevel = 1
        repeat(depth) {
            total += perLevel
            perLevel *= 8
        }
        return total
    }

    @Test
    @DisplayName("declara el tipo SIERPINSKI_CARPET")
    fun declaresType() {
        assertEquals("sierpinski-carpet", sut.id)
    }

    @Test
    @DisplayName("expone profundidad (1–5, default 4) y grosor (1–6, default 2)")
    fun exposesOwnControls() {
        assertEquals(listOf(FractalControl.DEPTH, FractalControl.THICKNESS), sut.controls.map { it.control })
        val depth = sut.controls.first { it.control == FractalControl.DEPTH }
        assertEquals(1f..5f, depth.range)
        assertEquals(4f, depth.defaultValue)
        assertTrue(depth.discrete)
    }

    @Test
    @DisplayName("el número de segmentos es 4 (exterior) + 4 por hueco, con (8^n − 1)/7 huecos")
    fun segmentCountMatchesHoleFormula() {
        for (depth in 1..5) {
            assertEquals(
                4 + 4 * holes(depth),
                at(depth).size,
                "profundidad=$depth",
            )
        }
    }

    @Test
    @DisplayName("a profundidad 1 hay el cuadrado exterior y un único hueco central")
    fun depthOneIsOuterSquareAndCentralHole() {
        val segments = at(1)
        assertEquals(8, segments.size)
        assertEquals(4, segments.count { it.depth == 0 })
        assertEquals(4, segments.count { it.depth == 1 })
    }

    @Test
    @DisplayName("el hueco central ocupa exactamente el tercio medio del cuadrado exterior")
    fun centralHoleIsMiddleThird() {
        val segments = at(1)
        val outer = segments.filter { it.depth == 0 }
        val hole = segments.filter { it.depth == 1 }

        val left = outer.minOf { minOf(it.startX, it.endX) }
        val right = outer.maxOf { maxOf(it.startX, it.endX) }
        val top = outer.minOf { minOf(it.startY, it.endY) }
        val bottom = outer.maxOf { maxOf(it.startY, it.endY) }
        val third = (right - left) / 3f

        assertEquals(left + third, hole.minOf { minOf(it.startX, it.endX) }, EPS)
        assertEquals(right - third, hole.maxOf { maxOf(it.startX, it.endX) }, EPS)
        assertEquals(top + third, hole.minOf { minOf(it.startY, it.endY) }, EPS)
        assertEquals(bottom - third, hole.maxOf { maxOf(it.startY, it.endY) }, EPS)
    }

    @Test
    @DisplayName("el cuadrado exterior es un cuadrado (ancho == alto)")
    fun outerIsSquare() {
        val outer = at(3).filter { it.depth == 0 }
        val width = outer.maxOf { maxOf(it.startX, it.endX) } - outer.minOf { minOf(it.startX, it.endX) }
        val height = outer.maxOf { maxOf(it.startY, it.endY) } - outer.minOf { minOf(it.startY, it.endY) }
        assertEquals(width, height, EPS)
    }

    @Test
    @DisplayName("todos los lados son horizontales o verticales")
    fun edgesAreAxisAligned() {
        assertTrue(at(3).all { abs(it.startX - it.endX) < EPS || abs(it.startY - it.endY) < EPS })
    }

    @Test
    @DisplayName("todos los puntos quedan dentro del lienzo normalizado [0,1]")
    fun withinNormalizedBounds() {
        val segments = at(5)
        assertTrue(segments.all { it.startX in 0f..1f && it.endX in 0f..1f })
        assertTrue(segments.all { it.startY in 0f..1f && it.endY in 0f..1f })
    }

    @Test
    @DisplayName("cada nivel de hueco queda en su propia profundidad (0..n) para el degradado")
    fun levelsMapToDepth() {
        assertEquals((0..4).toSet(), at(4).map { it.depth }.toSet())
    }

    @Test
    @DisplayName("mayor profundidad produce más segmentos (finito y creciente)")
    fun deeperProducesMore() {
        assertTrue(at(5).size > at(3).size)
    }

    private companion object {
        const val EPS = 1e-4f
    }
}
