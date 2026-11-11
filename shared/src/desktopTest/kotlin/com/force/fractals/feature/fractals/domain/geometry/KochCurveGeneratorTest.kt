package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.math.hypot
import kotlin.math.pow

class KochCurveGeneratorTest {

    private val sut = KochCurveGenerator()

    private fun at(depth: Int) = sut.generate(FractalParameters(recursionDepth = depth))

    private fun Segment.length(): Float = hypot(endX - startX, endY - startY)

    @Test
    @DisplayName("declara el id koch-curve")
    fun declaresId() {
        assertEquals("koch-curve", sut.id)
    }

    @Test
    @DisplayName("expone profundidad (1–7, default 4) y grosor (1–8, default 2)")
    fun exposesOwnControls() {
        assertEquals(listOf(FractalControl.DEPTH, FractalControl.THICKNESS), sut.controls.map { it.control })
        val depth = sut.controls.first { it.control == FractalControl.DEPTH }
        assertEquals(1f..7f, depth.range)
        assertEquals(4f, depth.defaultValue)
        assertTrue(depth.discrete)
        assertEquals(1f..8f, sut.controls.first { it.control == FractalControl.THICKNESS }.range)
    }

    @Test
    @DisplayName("el número de segmentos es 4^n")
    fun segmentCountIsFourToTheN() {
        for (depth in 0..7) {
            assertEquals(4.0.pow(depth).toInt(), at(depth).size, "profundidad=$depth")
        }
    }

    @Test
    @DisplayName("a profundidad 0 es un único segmento horizontal")
    fun depthZeroIsHorizontalSegment() {
        val segment = at(0).single()
        assertEquals(segment.startY, segment.endY, EPS)
    }

    @Test
    @DisplayName("la curva es continua: cada segmento empieza donde acaba el anterior")
    fun curveIsContinuous() {
        val segments = at(4)
        segments.zipWithNext().forEach { (a, b) ->
            assertEquals(a.endX, b.startX, EPS)
            assertEquals(a.endY, b.startY, EPS)
        }
    }

    @Test
    @DisplayName("a profundidad 1 el pico sobresale hacia arriba, centrado, a √3/6 de la base")
    fun depthOnePeakPointsUp() {
        val segments = at(1)
        assertEquals(4, segments.size)
        val baseY = segments.first().startY
        val peak = segments[1].endY
        val base = segments.last().endX - segments.first().startX
        assertTrue(peak < baseY, "el pico debe estar más arriba (y menor)")
        assertEquals(base * 0.28867513f, baseY - peak, EPS)
        assertEquals(0.5f, segments[1].endX, EPS)
    }

    @Test
    @DisplayName("los cuatro segmentos de cada nivel miden lo mismo (1/3 del padre)")
    fun segmentsHaveEqualLength() {
        val segments = at(3)
        val first = segments.first().length()
        assertTrue(segments.all { kotlin.math.abs(it.length() - first) < EPS })
    }

    @Test
    @DisplayName("la longitud total crece como (4/3)^n")
    fun totalLengthGrowsAsFourThirds() {
        val base = at(0).single().length()
        for (depth in 1..6) {
            val total = at(depth).sumOf { it.length().toDouble() }
            assertEquals(base * (4.0 / 3.0).pow(depth), total, 1e-3, "profundidad=$depth")
        }
    }

    @Test
    @DisplayName("todos los puntos quedan dentro del lienzo normalizado [0,1]")
    fun withinNormalizedBounds() {
        val segments = at(7)
        assertTrue(segments.all { it.startX in 0f..1f && it.endX in 0f..1f })
        assertTrue(segments.all { it.startY in 0f..1f && it.endY in 0f..1f })
    }

    @Test
    @DisplayName("la curva queda centrada verticalmente")
    fun isVerticallyCentered() {
        val segments = at(6)
        val top = segments.minOf { minOf(it.startY, it.endY) }
        val bottom = segments.maxOf { maxOf(it.startY, it.endY) }
        assertEquals(1f, top + bottom, 1e-3f)
    }

    @Test
    @DisplayName("la banda (depth) crece de izquierda a derecha y cubre las 8 bandas")
    fun bandsGoLeftToRight() {
        val depths = at(5).map { it.depth }
        assertEquals((0..7).toSet(), depths.toSet())
        assertEquals(0, depths.first())
        assertEquals(7, depths.last())
    }

    @Test
    @DisplayName("es determinista y finita")
    fun deterministicAndFinite() {
        assertEquals(at(5), at(5))
        assertTrue(at(7).all { it.startX.isFinite() && it.endY.isFinite() })
    }

    private companion object {
        const val EPS = 1e-4f
    }
}
