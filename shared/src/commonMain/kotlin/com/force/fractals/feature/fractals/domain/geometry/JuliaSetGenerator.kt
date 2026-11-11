package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Generador puro del **conjunto de Julia relleno** asociado a `f(z) = z² + c`, con
 * `c = −0,835 − 0,2321 i`.
 *
 * El conjunto relleno son los puntos `z₀` cuya órbita `zₙ₊₁ = zₙ² + c` permanece acotada.
 * Se aproxima sobre una malla: cada celda cuyo centro no escapa tras [MAX_ITERATIONS]
 * iteraciones (|z| > 2) se considera dentro y se emite como un punto, es decir, un
 * [Segment] degenerado (inicio = fin) que el renderer pinta con `StrokeCap.Round`. Así
 * `FractalCanvas` sigue siendo el mismo para todos los fractales.
 *
 * - `depth` del segmento es la **banda radial** (0–7) de su distancia al origen del plano
 *   complejo, de modo que el degradado de color va del centro hacia afuera.
 * - La profundidad del control fija la resolución de la malla: `60 × profundidad` celdas por
 *   lado (60 … 300). Aquí no hay recursión; se reutiliza `DEPTH` igual que en el helecho,
 *   donde fija el número de puntos.
 * - El conjunto se ve en la ventana `[−1,6; 1,6]²`: contiene todo el conjunto relleno, cuyo
 *   radio es ≈ 1,55 para este `c`.
 *
 * Determinista y sin aleatoriedad. Las coordenadas se calculan a partir de enteros para que
 * la malla sea exactamente simétrica: `f(−z) = f(z)`, luego el conjunto es simétrico
 * respecto al origen. Con la profundidad máxima son 90 000 celdas × 30 iteraciones como
 * mucho, acotado y finito.
 */
class JuliaSetGenerator : FractalGenerator {

    override val id: String = "julia-set"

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
            val im0 = (n - 1 - 2 * row) * HALF_WINDOW / n
            for (col in 0 until n) {
                val re0 = (2 * col + 1 - n) * HALF_WINDOW / n
                if (!escapes(re0, im0)) {
                    points += point(row, col, n, re0, im0)
                }
            }
        }
        return points
    }

    /** `true` si la órbita de `z₀ = re0 + im0·i` supera el radio de escape antes del tope. */
    private fun escapes(re0: Float, im0: Float): Boolean {
        var re = re0
        var im = im0
        repeat(MAX_ITERATIONS) {
            val re2 = re * re
            val im2 = im * im
            if (re2 + im2 > ESCAPE_RADIUS_SQUARED) return true
            im = 2f * re * im + C_IM
            re = re2 - im2 + C_RE
        }
        return false
    }

    private fun point(row: Int, col: Int, n: Int, re: Float, im: Float): Segment {
        val x = MARGIN + (col + 0.5f) / n * (1f - 2f * MARGIN)
        val y = MARGIN + (row + 0.5f) / n * (1f - 2f * MARGIN)
        val radius = sqrt(re * re + im * im)
        val band = min((radius / HALF_WINDOW * BANDS).toInt(), BANDS - 1)
        return Segment(
            startX = x,
            startY = y,
            endX = x,
            endY = y,
            depth = band,
            widthFactor = 1f,
        )
    }

    private companion object {
        /** Parte real de la constante `c`. */
        const val C_RE = -0.835f

        /** Parte imaginaria de la constante `c`. */
        const val C_IM = -0.2321f

        /**
         * Iteraciones máximas antes de dar un punto por perteneciente al conjunto. Para este
         * `c` el conjunto relleno es casi de medida cero (polvo en espiral): con 100
         * iteraciones ninguna celda de una malla de 60 × 60 sobrevive y con 300 × 300 solo
         * quedan ~50. 30 iteraciones dibujan una vecindad del conjunto, que es lo que una
         * malla puede mostrar.
         */
        const val MAX_ITERATIONS = 30

        /** Si |z| > 2 la órbita escapa para cualquier |c| ≤ 2; se compara el cuadrado. */
        const val ESCAPE_RADIUS_SQUARED = 4f

        /** Semiancho de la ventana del plano complejo: [−1,6; 1,6] en ambos ejes. */
        const val HALF_WINDOW = 1.6f

        /** Celdas por lado y por nivel de profundidad. */
        const val CELLS_PER_LEVEL = 60

        /** Número de bandas radiales de color. */
        const val BANDS = 8

        /** Margen alrededor de la ventana, en coordenadas normalizadas. */
        const val MARGIN = 0.04f
    }
}
