package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters

/**
 * Generador puro de la **alfombra de Sierpinski**.
 *
 * Parte de un cuadrado, lo divide en una cuadrícula de 3×3, quita el cuadrado central y
 * repite el proceso en cada uno de los 8 cuadrados restantes. Como el renderer dibuja
 * segmentos, la alfombra se representa por el **contorno** del cuadrado exterior y de cada
 * hueco retirado.
 *
 * Cada segmento lleva como `depth` el nivel del hueco (0 = cuadrado exterior, 1 = hueco
 * central, 2 = huecos de segundo nivel, …), de modo que el degradado de color por
 * profundidad distingue los niveles.
 *
 * Coordenadas normalizadas [0, 1] dentro de un cuadrado; geometría matemática pura (sin
 * Android), unit-testable. Con profundidad n hay `(8ⁿ − 1) / 7` huecos de 4 lados cada uno,
 * así que la recursión es finita y acotada.
 */
class SierpinskiCarpetGenerator : FractalGenerator {

    override val id: String = "sierpinski-carpet"

    /**
     * Controles de la alfombra. La profundidad se limita a 5 porque el número de huecos crece
     * como 8ⁿ (a profundidad 5 son 4681 huecos → 18 725 segmentos), bastante más rápido que
     * el árbol (2ⁿ) o el triángulo (3ⁿ). El grosor es más fino porque hay muchas líneas.
     */
    override val controls: List<ControlSpec> = listOf(
        ControlSpec(FractalControl.DEPTH, range = 1f..5f, defaultValue = 4f, discrete = true),
        ControlSpec(FractalControl.THICKNESS, range = 1f..6f, defaultValue = 2f),
    )

    override fun generate(params: FractalParameters): List<Segment> {
        val depth = params.recursionDepth
        require(depth >= 0) { "recursionDepth no puede ser negativo: $depth" }

        val segments = ArrayList<Segment>()
        val side = 1f - 2f * MARGIN

        // Cuadrado exterior (nivel 0) y huecos recursivos (niveles 1..depth).
        outline(segments, MARGIN, MARGIN, side, level = 0)
        carve(segments, MARGIN, MARGIN, side, level = 1, maxLevel = depth)
        return segments
    }

    /** Retira el cuadrado central de la celda y recurre en las 8 celdas que quedan. */
    private fun carve(
        out: MutableList<Segment>,
        x: Float,
        y: Float,
        size: Float,
        level: Int,
        maxLevel: Int,
    ) {
        if (level > maxLevel) return

        val third = size / 3f
        outline(out, x + third, y + third, third, level)

        for (row in 0..2) {
            for (col in 0..2) {
                if (row == 1 && col == 1) continue // el central es el hueco
                carve(out, x + col * third, y + row * third, third, level + 1, maxLevel)
            }
        }
    }

    /** Añade los 4 lados del cuadrado de lado [size] cuya esquina superior izquierda es (x, y). */
    private fun outline(out: MutableList<Segment>, x: Float, y: Float, size: Float, level: Int) {
        val right = x + size
        val bottom = y + size
        out += edge(x, y, right, y, level)
        out += edge(right, y, right, bottom, level)
        out += edge(right, bottom, x, bottom, level)
        out += edge(x, bottom, x, y, level)
    }

    private fun edge(x1: Float, y1: Float, x2: Float, y2: Float, level: Int): Segment =
        Segment(
            startX = x1,
            startY = y1,
            endX = x2,
            endY = y2,
            depth = level,
            widthFactor = 1f,
        )

    private companion object {
        /** Margen alrededor del cuadrado exterior, en coordenadas normalizadas. */
        const val MARGIN = 0.06f
    }
}
