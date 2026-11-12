package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import kotlin.math.min

/**
 * Generador puro del **conjunto de Mandelbrot**: los `c` del plano complejo para los que la
 * órbita `zₙ₊₁ = zₙ² + c`, con `z₀ = 0`, permanece acotada.
 *
 * Es el "mapa" de todos los conjuntos de Julia: aquí `z₀` es fijo y varía `c`, al revés que
 * en [JuliaSetGenerator]. Se aproxima sobre una malla; cada celda cuyo `c` no escapa tras
 * [MAX_ITERATIONS] iteraciones (|z| > 2) se emite como un punto, es decir, un [Segment]
 * degenerado (inicio = fin) que el renderer pinta con `StrokeCap.Round`. `FractalCanvas` es
 * el mismo para todos los fractales.
 *
 * - `depth` del segmento es la **banda horizontal** (0–7) de la parte real de `c`, de
 *   izquierda a derecha, que da el degradado de color a lo largo del conjunto.
 * - La profundidad del control fija la resolución de la malla: `60 × profundidad` celdas por
 *   lado (60 … 300). No hay recursión; se reutiliza `DEPTH` igual que en Julia y el helecho.
 * - Se ve la ventana `[−2; 1] × [−1,5; 1,5]`: el conjunto ocupa `re ∈ [−2; 0,25]` e
 *   `im ∈ [−1,12; 1,12]` aproximadamente.
 *
 * Determinista y sin aleatoriedad. Las coordenadas parten de enteros, así que la malla es
 * exactamente simétrica respecto al eje real: `conj(c)` pertenece al conjunto si y solo si
 * `c` pertenece. Con la profundidad máxima son 90 000 celdas × 50 iteraciones como mucho
 * (≈ 15 000 puntos dibujados), acotado y finito.
 */
class MandelbrotSetGenerator : FractalGenerator {

    override val id: String = "mandelbrot-set"

    /**
     * La profundidad fija la resolución de la malla (el coste crece como su cuadrado). El
     * grosor es el tamaño del punto: debe acompañar a la resolución para que el conjunto se
     * vea relleno y no punteado.
     */
    override val controls: List<ControlSpec> = listOf(
        ControlSpec(FractalControl.DEPTH, range = 1f..5f, defaultValue = 3f, discrete = true),
        ControlSpec(FractalControl.THICKNESS, range = 1f..6f, defaultValue = 2f),
    )

    override fun generate(params: FractalParameters): List<Segment> {
        val depth = params.recursionDepth
        require(depth >= 1) { "recursionDepth debe ser al menos 1: $depth" }

        val n = CELLS_PER_LEVEL * depth
        val points = ArrayList<Segment>()
        for (row in 0 until n) {
            // Fila 0 arriba del lienzo = parte imaginaria positiva (el eje y de Canvas baja).
            val im = (n - 1 - 2 * row) * HALF_WINDOW / n
            for (col in 0 until n) {
                val re = CENTER_RE + (2 * col + 1 - n) * HALF_WINDOW / n
                if (!escapes(re, im)) {
                    points += point(row, col, n, re)
                }
            }
        }
        return points
    }

    /** `true` si la órbita de `z₀ = 0` con `c = cRe + cIm·i` supera el radio de escape. */
    private fun escapes(cRe: Float, cIm: Float): Boolean {
        var re = 0f
        var im = 0f
        repeat(MAX_ITERATIONS) {
            val re2 = re * re
            val im2 = im * im
            if (re2 + im2 > ESCAPE_RADIUS_SQUARED) return true
            im = 2f * re * im + cIm
            re = re2 - im2 + cRe
        }
        return false
    }

    private fun point(row: Int, col: Int, n: Int, cRe: Float): Segment {
        val x = MARGIN + (col + 0.5f) / n * (1f - 2f * MARGIN)
        val y = MARGIN + (row + 0.5f) / n * (1f - 2f * MARGIN)
        val band = min(((cRe - (CENTER_RE - HALF_WINDOW)) / (2f * HALF_WINDOW) * BANDS).toInt(), BANDS - 1)
        return Segment(
            startX = x,
            startY = y,
            endX = x,
            endY = y,
            depth = band.coerceAtLeast(0),
            widthFactor = 1f,
        )
    }

    private companion object {
        /** Iteraciones máximas antes de dar un `c` por perteneciente al conjunto. */
        const val MAX_ITERATIONS = 50

        /** Si |z| > 2 la órbita escapa; se compara el cuadrado. */
        const val ESCAPE_RADIUS_SQUARED = 4f

        /** Centro de la ventana en el eje real: la ventana es [−2; 1] × [−1,5; 1,5]. */
        const val CENTER_RE = -0.5f

        /** Semiancho de la ventana (cuadrada, para conservar las proporciones). */
        const val HALF_WINDOW = 1.5f

        /** Celdas por lado y por nivel de profundidad. */
        const val CELLS_PER_LEVEL = 60

        /** Número de bandas horizontales de color. */
        const val BANDS = 8

        /** Margen alrededor de la ventana, en coordenadas normalizadas. */
        const val MARGIN = 0.04f
    }
}
