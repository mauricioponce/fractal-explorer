package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters

/**
 * Generador puro del **triángulo de Sierpinski**.
 *
 * Parte de un triángulo equilátero que ocupa el lienzo y lo subdivide recursivamente: cada
 * triángulo se reemplaza por sus tres sub-triángulos de las esquinas (el central se
 * descarta). Al llegar a `params.recursionDepth` dibuja los tres lados del triángulo
 * resultante como [Segment].
 *
 * Coordenadas normalizadas [0, 1]; geometría matemática pura (sin Android), unit-testable.
 * El número de triángulos finales es 3^depth, así que la recursión es finita y acotada.
 */
class SierpinskiTriangleGenerator : FractalGenerator {

    override val id: String = "sierpinski-triangle"

    /**
     * Controles de Sierpinski. La profundidad se limita a 7 porque crece como 3ⁿ
     * (máx. 6561 segmentos).
     */
    override val controls: List<ControlSpec> = listOf(
        ControlSpec(FractalControl.DEPTH, range = 1f..7f, defaultValue = 5f, discrete = true),
        ControlSpec(FractalControl.THICKNESS, range = 1f..12f, defaultValue = 3f),
    )

    override fun generate(params: FractalParameters): List<Segment> {
        val depth = params.recursionDepth
        require(depth >= 0) { "recursionDepth no puede ser negativo: $depth" }

        // Triángulo exterior equilátero (alto = base · √3/2), centrado en el cuadrado
        // normalizado con un pequeño margen.
        val base = 1f - 2f * MARGIN
        val height = base * SQRT3_OVER_2
        val topY = (1f - height) / 2f
        val top = Point(0.5f, topY)
        val bottomLeft = Point(MARGIN, topY + height)
        val bottomRight = Point(1f - MARGIN, topY + height)

        val segments = ArrayList<Segment>()
        subdivide(segments, top, bottomLeft, bottomRight, depth)
        return segments
    }

    private fun subdivide(out: MutableList<Segment>, a: Point, b: Point, c: Point, depth: Int) {
        if (depth == 0) {
            // Dibuja los tres lados del triángulo actual.
            out += edge(a, b, depth)
            out += edge(b, c, depth)
            out += edge(c, a, depth)
            return
        }
        // Puntos medios de cada lado.
        val ab = a.midpoint(b)
        val bc = b.midpoint(c)
        val ca = c.midpoint(a)
        // Tres sub-triángulos de las esquinas (el central se omite).
        subdivide(out, a, ab, ca, depth - 1)
        subdivide(out, ab, b, bc, depth - 1)
        subdivide(out, ca, bc, c, depth - 1)
    }

    private fun edge(from: Point, to: Point, depth: Int): Segment = Segment(
        startX = from.x,
        startY = from.y,
        endX = to.x,
        endY = to.y,
        depth = depth,
        widthFactor = 1f,
    )

    private data class Point(val x: Float, val y: Float) {
        fun midpoint(other: Point): Point = Point((x + other.x) / 2f, (y + other.y) / 2f)
    }

    private companion object {
        /** Margen alrededor del triángulo exterior, en coordenadas normalizadas. */
        const val MARGIN = 0.06f

        /** Relación alto/base de un triángulo equilátero: √3 / 2. */
        const val SQRT3_OVER_2 = 0.8660254f
    }
}
