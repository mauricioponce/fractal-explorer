package com.force.fractals.feature.fractals.domain.model

import kotlin.math.roundToInt

/**
 * Valores de los parámetros de un fractal.
 *
 * Es un simple contenedor: **no conoce rangos**. Los límites y valores por defecto son
 * propios de cada fractal y viven en sus [ControlSpec] (ver `FractalGenerator.controls`).
 * Los campos que un fractal no expone conservan el valor base y no se usan.
 *
 * @property angleDegrees ángulo de bifurcación a cada lado, en grados.
 * @property branchThicknessDp grosor base de línea, en dp.
 * @property lengthRatio factor por el que se multiplica la longitud en cada generación.
 * @property recursionDepth niveles de recursión.
 */
data class FractalParameters(
    val angleDegrees: Float = BASE_ANGLE,
    val branchThicknessDp: Float = BASE_THICKNESS,
    val lengthRatio: Float = BASE_LENGTH_RATIO,
    val recursionDepth: Int = BASE_DEPTH,
) {
    /** Devuelve una copia con [control] puesto a [value], sin aplicar ningún límite. */
    fun with(control: FractalControl, value: Float): FractalParameters = when (control) {
        FractalControl.ANGLE -> copy(angleDegrees = value)
        FractalControl.THICKNESS -> copy(branchThicknessDp = value)
        FractalControl.LENGTH -> copy(lengthRatio = value)
        FractalControl.DEPTH -> copy(recursionDepth = value.roundToInt())
    }

    private companion object {
        // Valores base de los campos que un fractal no expone; los reales los define cada
        // fractal en sus ControlSpec.
        const val BASE_ANGLE = 28f
        const val BASE_THICKNESS = 6f
        const val BASE_LENGTH_RATIO = 0.70f
        const val BASE_DEPTH = 5
    }
}
