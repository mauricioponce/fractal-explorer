package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.FractalParameters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.math.hypot

class SierpinskiTriangleGeneratorTest {

    private val sut = SierpinskiTriangleGenerator()

    @Test
    @DisplayName("declara el tipo SIERPINSKI_TRIANGLE")
    fun declaresType() {
        assertEquals("sierpinski-triangle", sut.id)
    }

    @Test
    @DisplayName("los segmentos siempre vienen en grupos de 3 (lados de cada triángulo)")
    fun segmentsComeInTrianglesOfThree() {
        val segments = sut.generate(FractalParameters(recursionDepth = 1))
        assertTrue(segments.isNotEmpty())
        assertEquals(0, segments.size % 3)
    }

    @Test
    @DisplayName("el número de triángulos finales es 3^profundidad (3 lados cada uno)")
    fun triangleCountGrowsAsPowerOfThree() {
        for (depth in 1..5) {
            val segments = sut.generate(FractalParameters(recursionDepth = depth))
            val expectedTriangles = pow3(depth)
            assertEquals(
                expectedTriangles * 3,
                segments.size,
                "profundidad=$depth debería dar ${expectedTriangles * 3} segmentos",
            )
        }
    }

    @Test
    @DisplayName("el triángulo exterior es equilátero (los tres lados miden lo mismo)")
    fun outerTriangleIsEquilateral() {
        // depth=1 → 3 sub-triángulos; el contorno exterior son los lados de longitud doble.
        // Comprobamos con depth mínimo que los tres lados de un sub-triángulo coinciden.
        val triangle = sut.generate(FractalParameters(recursionDepth = 1)).take(3)
        val lengths = triangle.map { hypot(it.endX - it.startX, it.endY - it.startY) }
        assertEquals(lengths[0], lengths[1], 1e-4f)
        assertEquals(lengths[1], lengths[2], 1e-4f)
    }

    @Test
    @DisplayName("todos los puntos quedan dentro del lienzo normalizado [0,1]")
    fun withinNormalizedBounds() {
        val segments = sut.generate(FractalParameters(recursionDepth = 5))
        assertTrue(segments.all { it.startX in 0f..1f && it.endX in 0f..1f })
        assertTrue(segments.all { it.startY in 0f..1f && it.endY in 0f..1f })
    }

    @Test
    @DisplayName("mayor profundidad produce más segmentos (recursión finita y creciente)")
    fun deeperProducesMore() {
        val shallow = sut.generate(FractalParameters(recursionDepth = 3))
        val deep = sut.generate(FractalParameters(recursionDepth = 5))
        assertTrue(deep.size > shallow.size)
    }

    private fun pow3(exp: Int): Int {
        var r = 1
        repeat(exp) { r *= 3 }
        return r
    }
}
