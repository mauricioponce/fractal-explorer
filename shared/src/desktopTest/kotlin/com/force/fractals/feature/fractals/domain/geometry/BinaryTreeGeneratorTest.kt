package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.FractalParameters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.math.hypot

class BinaryTreeGeneratorTest {

    private val sut = BinaryTreeGenerator()

    @Test
    @DisplayName("con maxDepth=0 genera solo el tronco (un segmento)")
    fun onlyTrunk() {
        // Given / When
        val segments = sut.generate(FractalParameters(), maxDepth = 0)
        // Then
        assertEquals(1, segments.size)
        assertEquals(0, segments.first().depth)
    }

    @Test
    @DisplayName("cada rama se divide en dos: el total es 2^(depth+1)-1 segmentos")
    fun splitsInTwo() {
        // Given
        val maxDepth = 5
        // When
        val segments = sut.generate(FractalParameters(), maxDepth = maxDepth)
        // Then: árbol binario completo -> 2^(n+1)-1 nodos
        val expected = (1 shl (maxDepth + 1)) - 1
        assertEquals(expected, segments.size)
    }

    @Test
    @DisplayName("la longitud de cada generación es la del padre por el ratio (fórmula natural)")
    fun lengthFollowsRatio() {
        // Given
        val ratio = 0.6f
        val params = FractalParameters(lengthRatio = ratio)
        // When
        val segments = sut.generate(params, maxDepth = 3)
        // Then: comparar la longitud media por profundidad
        val lengthByDepth = segments.groupBy { it.depth }
            .mapValues { (_, segs) -> segs.map { it.length() }.average() }
        val l0 = lengthByDepth.getValue(0)
        val l1 = lengthByDepth.getValue(1)
        val l2 = lengthByDepth.getValue(2)
        assertEquals(ratio.toDouble(), l1 / l0, 1e-4)
        assertEquals(ratio.toDouble(), l2 / l1, 1e-4)
    }

    @Test
    @DisplayName("todos los puntos quedan dentro del lienzo normalizado tras el tronco base")
    fun withinNormalizedBounds() {
        // Given / When
        val segments = sut.generate(FractalParameters(), maxDepth = 8)
        // Then: las x/y están en un rango razonable [-0.5, 1.5] (sin desbordes groseros)
        assertTrue(segments.all { it.startX in -0.5f..1.5f && it.endX in -0.5f..1.5f })
        assertTrue(segments.all { it.startY in -1.0f..1.5f && it.endY in -1.0f..1.5f })
    }

    @Test
    @DisplayName("el tronco arranca en la base central y crece hacia arriba")
    fun trunkStartsAtBase() {
        // Given / When
        val trunk = sut.generate(FractalParameters(), maxDepth = 0).first()
        // Then
        assertEquals(0.5f, trunk.startX, 1e-4f)
        assertEquals(1.0f, trunk.startY, 1e-4f)
        assertTrue(trunk.endY < trunk.startY) // hacia arriba = y decreciente
    }

    @Test
    @DisplayName("no entra en recursión infinita: el número de segmentos es finito y acotado")
    fun finiteRecursion() {
        // Given / When
        val segments = sut.generate(FractalParameters(lengthRatio = 0.80f), maxDepth = 10)
        // Then
        val maxNodes = (1 shl (10 + 1)) - 1
        assertTrue(segments.isNotEmpty())
        assertTrue(segments.size <= maxNodes)
    }

    private fun Segment.length(): Double =
        hypot((endX - startX).toDouble(), (endY - startY).toDouble())
}
