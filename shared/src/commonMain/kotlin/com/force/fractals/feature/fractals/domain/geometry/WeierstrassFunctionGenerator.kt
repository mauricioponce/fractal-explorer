package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Generador puro de la **función de Weierstrass**:
 *
 *     f(x) = Σₙ aⁿ · cos(bⁿ · π · x),   n = 0 … N − 1
 *
 * con `a = 0,5` y `b = 13` (impar), que cumplen `a·b = 6,5 > 1 + 3π/2 ≈ 5,712`, la condición
 * de Weierstrass para que la serie infinita sea continua y no derivable en ningún punto.
 * El gráfico tiene dimensión de Hausdorff `D = 2 + log a / log b ≈ 1,72976`.
 *
 * La **profundidad** es el número de términos N de la suma (no una recursión). Cada término
 * añade oscilaciones 13 veces más rápidas y la mitad de amplitud, así que la curva se vuelve
 * más rugosa con cada uno.
 *
 * Salida: una polilínea continua (cada segmento empieza donde acaba el anterior) en
 * coordenadas normalizadas [0, 1]:
 * - Eje x: el intervalo [−1, 1] ocupa el ancho con margen. Como todos los `b` son impares,
 *   `f` es par y de período 2, así que ese intervalo muestra un período completo.
 * - Eje y: `f` se divide entre su máximo posible `Σ aⁿ` (valor en x = 0) para que el
 *   máximo toque el borde superior; la proporción entre ejes no es la real, la curva se
 *   ajusta al lienzo.
 *
 * El número de muestras sigue al último término: [SAMPLES_PER_PERIOD] por período, con
 * mínimo [MIN_SEGMENTS] y tope [MAX_SEGMENTS] (el límite de referencia de ~20 000).
 *
 * `depth` del segmento es la **banda de altura** (0–[BANDS] − 1, de abajo arriba) de su
 * punto medio: todos los segmentos son del mismo nivel, así que la banda da el degradado.
 *
 * Determinista, finita y sin aleatoriedad.
 */
class WeierstrassFunctionGenerator : FractalGenerator {

    override val id: String = "weierstrass-function"

    /**
     * Controles de la función. La profundidad (nº de términos) llega a 4 porque el último
     * término oscila 13³ = 2197 veces en [−1, 1] y pide ~17 576 segmentos; el quinto
     * superaría el tope y quedaría submuestreado.
     */
    override val controls: List<ControlSpec> = listOf(
        ControlSpec(FractalControl.DEPTH, range = 1f..4f, defaultValue = 3f, discrete = true),
        ControlSpec(FractalControl.THICKNESS, range = 1f..6f, defaultValue = 1.5f),
    )

    override fun generate(params: FractalParameters): List<Segment> {
        val terms = params.recursionDepth
        require(terms >= 1) { "recursionDepth debe ser al menos 1: $terms" }

        val segmentCount = segmentCountFor(terms)
        // Valor máximo de f (en x = 0): normaliza la curva a [-1, 1] en vertical.
        val peak = (0 until terms).sumOf { A.pow(it) }
        val plotWidth = 1.0 - 2.0 * MARGIN
        val plotHeight = 0.5 - MARGIN

        // Muestras calculadas desde enteros (x = -1 + 2i/n) para que sean simétricas.
        val xs = FloatArray(segmentCount + 1)
        val fs = DoubleArray(segmentCount + 1)
        val ys = FloatArray(segmentCount + 1)
        for (i in 0..segmentCount) {
            val x = -1.0 + 2.0 * i / segmentCount
            val value = weierstrass(x, terms) / peak
            xs[i] = (MARGIN + (x + 1.0) / 2.0 * plotWidth).toFloat()
            fs[i] = value
            ys[i] = (0.5 - value * plotHeight).toFloat()
        }

        return List(segmentCount) { i ->
            val middle = (fs[i] + fs[i + 1]) / 2.0
            Segment(
                startX = xs[i],
                startY = ys[i],
                endX = xs[i + 1],
                endY = ys[i + 1],
                depth = min(floor((middle + 1.0) / 2.0 * BANDS).toInt(), BANDS - 1).coerceAtLeast(0),
                widthFactor = 1f,
            )
        }
    }

    private fun weierstrass(x: Double, terms: Int): Double {
        var sum = 0.0
        var amplitude = 1.0
        var frequency = 1.0
        repeat(terms) {
            sum += amplitude * cos(frequency * PI * x)
            amplitude *= A
            frequency *= B
        }
        return sum
    }

    /** Segmentos necesarios para resolver el último término en [−1, 1], acotados. */
    private fun segmentCountFor(terms: Int): Int {
        val lastTermPeriods = B.pow(terms - 1)
        return max(MIN_SEGMENTS.toDouble(), SAMPLES_PER_PERIOD * lastTermPeriods)
            .coerceAtMost(MAX_SEGMENTS.toDouble())
            .toInt()
    }

    companion object {
        /** Razón de amplitud entre términos: `0 < a < 1`. */
        const val A = 0.5

        /** Razón de frecuencia entre términos: entero impar con `a·b > 1 + 3π/2`. */
        const val B = 13.0

        /** Muestras por período del último término; por debajo la curva se ve poligonal. */
        private const val SAMPLES_PER_PERIOD = 8

        /** Mínimo de segmentos para que los primeros términos se vean suaves. */
        private const val MIN_SEGMENTS = 128

        /** Tope de segmentos (límite de referencia de rendimiento). */
        private const val MAX_SEGMENTS = 20_000

        /** Margen alrededor de la curva, en coordenadas normalizadas. */
        private const val MARGIN = 0.06

        /** Número de bandas de altura usadas como `depth` para el degradado. */
        private const val BANDS = 8
    }
}
