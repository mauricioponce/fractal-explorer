package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import kotlin.math.floor
import kotlin.math.min

/**
 * Generador puro de la **curva de Koch**.
 *
 * Parte de un segmento horizontal y, en cada nivel, reemplaza cada segmento por cuatro:
 * se divide en tres tercios iguales y el tercio central se sustituye por los dos lados de un
 * triángulo equilátero que sobresale hacia arriba. Con profundidad n hay 4ⁿ segmentos, cada
 * uno de longitud (1/3)ⁿ de la base, así que la longitud total crece como (4/3)ⁿ.
 *
 * Cada segmento lleva como `depth` la **banda horizontal** (0..[BANDS] − 1, de izquierda a
 * derecha) a la que pertenece su punto medio: como todos los segmentos finales son del mismo
 * nivel de recursión, el nivel no distingue nada y la banda da un degradado a lo largo de la
 * curva.
 *
 * Coordenadas normalizadas [0, 1]; geometría matemática pura (sin Android), unit-testable.
 * La curva se centra verticalmente: su altura máxima es √3/6 de la base.
 */
class KochCurveGenerator : FractalGenerator {

    override val id: String = "koch-curve"

    /**
     * Controles de la curva de Koch. La profundidad se limita a 7 porque crece como 4ⁿ
     * (máx. 16 384 segmentos, dentro del tope de ~20 000).
     */
    override val controls: List<ControlSpec> = listOf(
        ControlSpec(FractalControl.DEPTH, range = 1f..7f, defaultValue = 4f, discrete = true),
        ControlSpec(FractalControl.THICKNESS, range = 1f..8f, defaultValue = 2f),
    )

    override fun generate(params: FractalParameters): List<Segment> {
        val depth = params.recursionDepth
        require(depth >= 0) { "recursionDepth no puede ser negativo: $depth" }

        // Base horizontal con margen; la curva (alto máx. √3/6 · base) se centra en vertical.
        val base = 1f - 2f * MARGIN
        val baseY = 0.5f + base * HEIGHT_RATIO / 2f
        val start = Point(MARGIN, baseY)
        val end = Point(1f - MARGIN, baseY)

        val segments = ArrayList<Segment>(pow4(depth))
        subdivide(segments, start, end, depth)
        return segments
    }

    private fun subdivide(out: MutableList<Segment>, from: Point, to: Point, level: Int) {
        if (level == 0) {
            out += edge(from, to)
            return
        }
        val dx = (to.x - from.x) / 3f
        val dy = (to.y - from.y) / 3f
        val a = Point(from.x + dx, from.y + dy)
        val c = Point(from.x + 2f * dx, from.y + 2f * dy)
        // Vértice del triángulo: el tercio central rotado −60° (y crece hacia abajo, así que
        // el signo negativo lo hace sobresalir hacia arriba en un recorrido izquierda → derecha).
        val peak = Point(
            x = a.x + dx * COS_60 + dy * SIN_60,
            y = a.y - dx * SIN_60 + dy * COS_60,
        )
        subdivide(out, from, a, level - 1)
        subdivide(out, a, peak, level - 1)
        subdivide(out, peak, c, level - 1)
        subdivide(out, c, to, level - 1)
    }

    private fun edge(from: Point, to: Point): Segment {
        val midX = (from.x + to.x) / 2f
        val band = floor((midX - MARGIN) / (1f - 2f * MARGIN) * BANDS).toInt()
        return Segment(
            startX = from.x,
            startY = from.y,
            endX = to.x,
            endY = to.y,
            depth = min(band, BANDS - 1).coerceAtLeast(0),
            widthFactor = 1f,
        )
    }

    private fun pow4(n: Int): Int = 1 shl (2 * n.coerceAtMost(MAX_PREALLOCATED_DEPTH))

    private data class Point(val x: Float, val y: Float)

    private companion object {
        /** Margen alrededor de la base, en coordenadas normalizadas. */
        const val MARGIN = 0.06f

        /** Altura máxima de la curva respecto a su base: √3 / 6. */
        const val HEIGHT_RATIO = 0.28867513f

        const val COS_60 = 0.5f
        const val SIN_60 = 0.8660254f

        /** Número de bandas horizontales usadas como `depth` para el degradado. */
        const val BANDS = 8

        /** Evita desbordar el `Int` al preasignar la lista con profundidades enormes. */
        const val MAX_PREALLOCATED_DEPTH = 10
    }
}
