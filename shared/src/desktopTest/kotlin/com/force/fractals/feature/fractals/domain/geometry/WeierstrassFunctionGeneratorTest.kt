package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.ln

class WeierstrassFunctionGeneratorTest {

    private val sut = WeierstrassFunctionGenerator()

    private fun at(terms: Int) = sut.generate(FractalParameters(recursionDepth = terms))

    private fun List<Segment>.pathLength(): Double =
        sumOf { hypot((it.endX - it.startX).toDouble(), (it.endY - it.startY).toDouble()) }

    @Test
    @DisplayName("declara el id weierstrass-function")
    fun declaresId() {
        assertEquals("weierstrass-function", sut.id)
    }

    @Test
    @DisplayName("expone profundidad (1–4, default 3) y grosor (1–6, default 1,5)")
    fun exposesOwnControls() {
        assertEquals(listOf(FractalControl.DEPTH, FractalControl.THICKNESS), sut.controls.map { it.control })
        val depth = sut.controls.first { it.control == FractalControl.DEPTH }
        assertEquals(1f..4f, depth.range)
        assertEquals(3f, depth.defaultValue)
        assertTrue(depth.discrete)
        val thickness = sut.controls.first { it.control == FractalControl.THICKNESS }
        assertEquals(1f..6f, thickness.range)
        assertEquals(1.5f, thickness.defaultValue)
    }

    @Test
    @DisplayName("a y b cumplen la condición de Weierstrass: 0 < a < 1, b impar, ab > 1 + 3π/2")
    fun parametersSatisfyWeierstrassCondition() {
        val a = WeierstrassFunctionGenerator.A
        val b = WeierstrassFunctionGenerator.B
        assertTrue(a > 0.0 && a < 1.0)
        assertEquals(1.0, b % 2.0)
        assertTrue(a * b > 1.0 + 3.0 * PI / 2.0)
    }

    @Test
    @DisplayName("el número de segmentos sigue al último término y respeta mínimo y tope")
    fun segmentCountFollowsLastTerm() {
        assertEquals(128, at(1).size)
        assertEquals(128, at(2).size)
        assertEquals(8 * 169, at(3).size)
        assertEquals(8 * 2197, at(4).size)
        assertTrue(at(4).size <= 20_000)
    }

    @Test
    @DisplayName("la curva es continua: cada segmento empieza donde acaba el anterior")
    fun curveIsContinuous() {
        at(3).zipWithNext().forEach { (a, b) ->
            assertEquals(a.endX, b.startX, EPS)
            assertEquals(a.endY, b.startY, EPS)
        }
    }

    @Test
    @DisplayName("un solo término es un coseno: un valle en cada extremo y un pico central")
    fun singleTermIsCosine() {
        val segments = at(1)
        val ys = listOf(segments.first().startY) + segments.map { it.endY }
        // cos(πx) en [−1, 1]: f(−1) = f(1) = −1 (abajo, y grande) y f(0) = 1 (arriba, y pequeña).
        assertEquals(1f - MARGIN, ys.first(), EPS)
        assertEquals(1f - MARGIN, ys.last(), EPS)
        assertEquals(MARGIN, ys[ys.size / 2], EPS)
    }

    @Test
    @DisplayName("el máximo f(0) toca el margen superior y el mínimo f(±1) el inferior")
    fun extremesTouchMargins() {
        for (terms in 1..4) {
            val segments = at(terms)
            assertEquals(MARGIN, segments.minOf { minOf(it.startY, it.endY) }, EPS, "términos=$terms")
            assertEquals(1f - MARGIN, segments.maxOf { maxOf(it.startY, it.endY) }, EPS, "términos=$terms")
        }
    }

    @Test
    @DisplayName("ocupa el ancho entre márgenes, de izquierda a derecha")
    fun spansWidthLeftToRight() {
        val segments = at(3)
        assertEquals(MARGIN, segments.first().startX, EPS)
        assertEquals(1f - MARGIN, segments.last().endX, EPS)
        assertTrue(segments.zipWithNext().all { (a, b) -> a.endX <= b.endX })
    }

    @Test
    @DisplayName("la función es par: la curva es simétrica respecto a x = 0,5")
    fun curveIsSymmetric() {
        val segments = at(3)
        val n = segments.size
        for (i in 0 until n) {
            assertEquals(segments[i].startY, segments[n - 1 - i].endY, EPS, "i=$i")
        }
    }

    @Test
    @DisplayName("cada término añade rugosidad: la longitud de la curva crece")
    fun pathLengthGrowsWithTerms() {
        val lengths = (1..4).map { at(it).pathLength() }
        lengths.zipWithNext().forEach { (shorter, longer) -> assertTrue(longer > shorter, "$lengths") }
    }

    @Test
    @DisplayName("la dimensión del gráfico es 2 + log a / log b ≈ 1,72976")
    fun dimensionMatchesFormula() {
        val dimension = 2.0 + ln(WeierstrassFunctionGenerator.A) / ln(WeierstrassFunctionGenerator.B)
        assertEquals(1.72976, dimension, 1e-5)
        assertTrue(dimension > 1.0 && dimension < 2.0)
    }

    @Test
    @DisplayName("todos los puntos quedan dentro del lienzo normalizado [0,1]")
    fun withinNormalizedBounds() {
        for (terms in 1..4) {
            val segments = at(terms)
            assertTrue(segments.all { it.startX in 0f..1f && it.endX in 0f..1f }, "términos=$terms")
            assertTrue(segments.all { it.startY in 0f..1f && it.endY in 0f..1f }, "términos=$terms")
        }
    }

    @Test
    @DisplayName("la banda (depth) cubre las 8 bandas de altura")
    fun bandsCoverAllHeights() {
        assertEquals((0..7).toSet(), at(3).map { it.depth }.toSet())
    }

    @Test
    @DisplayName("es determinista y finita")
    fun deterministicAndFinite() {
        assertEquals(at(4), at(4))
        assertTrue(at(4).all { it.startX.isFinite() && it.startY.isFinite() && it.endY.isFinite() })
    }

    private companion object {
        const val EPS = 1e-4f
        const val MARGIN = 0.06f
    }
}
