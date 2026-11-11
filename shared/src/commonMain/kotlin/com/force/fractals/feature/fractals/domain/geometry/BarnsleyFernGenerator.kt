package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import kotlin.random.Random

/**
 * Generador puro del **helecho de Barnsley**, un sistema de funciones iteradas (IFS).
 *
 * Se parte del punto (0, 0) y en cada iteración se aplica una de cuatro transformaciones
 * afines elegida al azar (tallo 1 %, hojas sucesivas 85 %, hoja izquierda 7 %, hoja derecha
 * 7 %). Los puntos visitados dibujan el helecho.
 *
 * El renderer solo dibuja segmentos, así que cada punto se emite como un segmento degenerado
 * (inicio == fin); con `StrokeCap.Round` se pinta como un punto del grosor configurado.
 * El `depth` de cada segmento es la banda de altura (0 = base, [BANDS] − 1 = puntas), de modo
 * que el degradado de color por profundidad va del tallo a las puntas.
 *
 * El generador es determinista (semilla fija) y no depende de Android. La profundidad
 * controla el número de puntos: `recursionDepth * POINTS_PER_LEVEL`.
 */
class BarnsleyFernGenerator : FractalGenerator {

    override val id: String = "barnsley-fern"

    /**
     * La profundidad (1..5) se traduce en 4 000..20 000 puntos, dentro del presupuesto de
     * segmentos que el renderer maneja con fluidez. El grosor es el tamaño de cada punto.
     */
    override val controls: List<ControlSpec> = listOf(
        ControlSpec(FractalControl.DEPTH, range = 1f..5f, defaultValue = 3f, discrete = true),
        ControlSpec(FractalControl.THICKNESS, range = 1f..6f, defaultValue = 1.5f),
    )

    override fun generate(params: FractalParameters): List<Segment> {
        val depth = params.recursionDepth
        require(depth >= 0) { "recursionDepth no puede ser negativo: $depth" }

        val count = depth * POINTS_PER_LEVEL
        val random = Random(SEED)
        val segments = ArrayList<Segment>(count)

        val scale = (1f - 2f * MARGIN) / (Y_MAX - Y_MIN)
        // Centra horizontalmente el rango [X_MIN, X_MAX] dentro del cuadrado unidad.
        val offsetX = 0.5f - scale * (X_MIN + X_MAX) / 2f

        var x = 0f
        var y = 0f
        // Se descartan las primeras iteraciones: aún no han convergido al atractor.
        repeat(count + WARM_UP) { i ->
            val r = random.nextFloat()
            val nextX: Float
            val nextY: Float
            when {
                r < P_STEM -> {
                    nextX = 0f
                    nextY = 0.16f * y
                }
                r < P_STEM + P_MAIN -> {
                    nextX = 0.85f * x + 0.04f * y
                    nextY = -0.04f * x + 0.85f * y + 1.6f
                }
                r < P_STEM + P_MAIN + P_LEFT -> {
                    nextX = 0.20f * x - 0.26f * y
                    nextY = 0.23f * x + 0.22f * y + 1.6f
                }
                else -> {
                    nextX = -0.15f * x + 0.28f * y
                    nextY = 0.26f * x + 0.24f * y + 0.44f
                }
            }
            x = nextX
            y = nextY

            if (i >= WARM_UP) {
                val px = offsetX + scale * x
                val py = 1f - MARGIN - scale * (y - Y_MIN) // y hacia abajo
                val band = (((y - Y_MIN) / (Y_MAX - Y_MIN)) * BANDS).toInt().coerceIn(0, BANDS - 1)
                segments += Segment(
                    startX = px,
                    startY = py,
                    endX = px,
                    endY = py,
                    depth = band,
                    widthFactor = 1f,
                )
            }
        }
        return segments
    }

    private companion object {
        const val SEED = 1988L
        const val POINTS_PER_LEVEL = 4_000
        const val WARM_UP = 20
        const val BANDS = 4

        const val P_STEM = 0.01f
        const val P_MAIN = 0.85f
        const val P_LEFT = 0.07f

        /** Margen alrededor del helecho, en coordenadas normalizadas. */
        const val MARGIN = 0.06f

        // Límites conocidos del atractor.
        const val X_MIN = -2.1820f
        const val X_MAX = 2.6558f
        const val Y_MIN = 0f
        const val Y_MAX = 9.9983f
    }
}
