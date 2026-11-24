package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Generador puro del **árbol binario recursivo**.
 *
 * Produce la lista de [Segment] en coordenadas normalizadas [0, 1]. No depende de Android:
 * toda la geometría es matemática pura y por tanto unit-testable.
 *
 * Reglas (ver spec):
 * - El tronco parte de la base central del lienzo y crece hacia arriba.
 * - Cada rama se divide en **dos** hijas, rotadas `+ángulo` y `-ángulo` respecto a la
 *   dirección del padre (RB-3).
 * - La longitud de cada generación es la del padre multiplicada por `lengthRatio`
 *   (fórmula natural autosemejante, AC-9).
 * - La recursión se detiene a `params.recursionDepth` o cuando la longitud cae por debajo
 *   de [MIN_LENGTH] (CB-2), garantizando finitud.
 */
class BinaryTreeGenerator : FractalGenerator {

    override val id: String = "binary-tree"

    /**
     * Controles del árbol. La profundidad llega a 10 porque el árbol crece como 2ⁿ
     * (máx. 2047 segmentos), a diferencia de Sierpinski que crece como 3ⁿ.
     */
    override val controls: List<ControlSpec> = listOf(
        ControlSpec(FractalControl.ANGLE, range = 10f..210f, defaultValue = 28f),
        ControlSpec(FractalControl.THICKNESS, range = 1f..12f, defaultValue = 6f),
        ControlSpec(FractalControl.LENGTH, range = 0.50f..0.80f, defaultValue = 0.70f),
        ControlSpec(FractalControl.DEPTH, range = 1f..10f, defaultValue = 8f, discrete = true),
    )

    override fun generate(params: FractalParameters): List<Segment> =
        generate(params, maxDepth = params.recursionDepth)

    /**
     * Variante con profundidad explícita, útil en tests y previews.
     *
     * @param params parámetros de dibujo (ángulo, grosor, ratio de longitud).
     * @param maxDepth profundidad máxima de recursión (número de generaciones de ramas).
     * @return segmentos en coordenadas normalizadas, listos para escalarse al lienzo.
     */
    fun generate(
        params: FractalParameters,
        maxDepth: Int,
    ): List<Segment> {
        require(maxDepth >= 0) { "maxDepth no puede ser negativo: $maxDepth" }

        val segments = ArrayList<Segment>()
        val angleRadians = params.angleDegrees.toDouble() * PI / 180.0

        // El tronco arranca en la base central y apunta "hacia arriba" (y decreciente).
        // En coordenadas de lienzo, "arriba" es -y, es decir el ángulo -PI/2.
        val startX = 0.5
        val startY = 1.0
        val initialLength = INITIAL_TRUNK_LENGTH.toDouble()
        val initialDirection = -PI / 2 // apunta hacia arriba

        branch(
            out = segments,
            x = startX,
            y = startY,
            direction = initialDirection,
            length = initialLength,
            depth = 0,
            maxDepth = maxDepth,
            angle = angleRadians,
            ratio = params.lengthRatio.toDouble(),
        )
        return segments
    }

    @Suppress("LongParameterList")
    private fun branch(
        out: MutableList<Segment>,
        x: Double,
        y: Double,
        direction: Double,
        length: Double,
        depth: Int,
        maxDepth: Int,
        angle: Double,
        ratio: Double,
    ) {
        if (depth > maxDepth || length < MIN_LENGTH) return

        val endX = x + cos(direction) * length
        val endY = y + sin(direction) * length

        // Regla de Leonardo da Vinci: la suma de las áreas de sección de las dos hijas iguala
        // la de la rama madre (d² = 2·d_hija²), así que cada generación mide 1/√2 de la anterior.
        val widthFactor = max(MIN_WIDTH_FACTOR, CHILD_WIDTH_RATIO.pow(depth)).toFloat()

        out.add(
            Segment(
                startX = x.toFloat(),
                startY = y.toFloat(),
                endX = endX.toFloat(),
                endY = endY.toFloat(),
                depth = depth,
                widthFactor = widthFactor,
            ),
        )

        val childLength = length * ratio
        // Dos hijas: rotadas +/- ángulo respecto a la dirección del padre.
        branch(out, endX, endY, direction - angle, childLength, depth + 1, maxDepth, angle, ratio)
        branch(out, endX, endY, direction + angle, childLength, depth + 1, maxDepth, angle, ratio)
    }

    companion object {
        /** Longitud del tronco en coordenadas normalizadas (fracción del alto del lienzo). */
        const val INITIAL_TRUNK_LENGTH = 0.28f

        /** Umbral por debajo del cual no vale la pena seguir ramificando (CB-2). */
        private const val MIN_LENGTH = 0.001

        /** Razón de grosor entre una rama y su madre al dividirse en dos: 1/√2 (regla de Leonardo). */
        const val CHILD_WIDTH_RATIO = 0.7071067811865476

        /** Grosor relativo mínimo para que las ramas finas sigan siendo visibles. */
        private const val MIN_WIDTH_FACTOR = 0.08
    }
}

private fun Double.pow(exp: Int): Double {
    var result = 1.0
    repeat(exp) { result *= this }
    return result
}
