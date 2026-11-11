package com.force.fractals.feature.fractals.domain.model

import kotlin.math.roundToInt

/**
 * Definición de un control tal como lo expone **un fractal concreto**: qué parámetro ajusta,
 * en qué rango y con qué valor inicial.
 *
 * Cada fractal declara sus propios specs (ver `FractalGenerator.controls`), de modo que el
 * rango y el default de, por ejemplo, la profundidad son propios de cada uno: el árbol
 * binario crece como 2ⁿ y Sierpinski como 3ⁿ, así que no pueden compartir límites.
 *
 * @property control parámetro que ajusta.
 * @property range rango válido para este fractal.
 * @property defaultValue valor inicial; debe estar dentro de [range].
 * @property discrete si es `true`, solo admite valores enteros (p. ej. niveles de recursión).
 */
data class ControlSpec(
    val control: FractalControl,
    val range: ClosedFloatingPointRange<Float>,
    val defaultValue: Float,
    val discrete: Boolean = false,
) {
    init {
        require(range.start < range.endInclusive) { "Rango vacío para $control: $range" }
        require(defaultValue in range) { "Default $defaultValue fuera de rango $range ($control)" }
        if (discrete) {
            require(range.start % 1f == 0f && range.endInclusive % 1f == 0f) {
                "Un control discreto necesita límites enteros ($control): $range"
            }
        }
    }

    /** Recorta [value] al rango de este fractal (y lo redondea si el control es discreto). */
    fun coerce(value: Float): Float {
        val clamped = value.coerceIn(range.start, range.endInclusive)
        return if (discrete) clamped.roundToInt().toFloat() else clamped
    }

    /** Número de pasos intermedios para un slider discreto; 0 si es continuo. */
    val steps: Int
        get() = if (discrete) (range.endInclusive - range.start).toInt() - 1 else 0
}
