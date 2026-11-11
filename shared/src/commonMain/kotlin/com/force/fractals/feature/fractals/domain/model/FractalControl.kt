package com.force.fractals.feature.fractals.domain.model

/**
 * Parámetros ajustables que un fractal puede exponer en la pantalla de detalle.
 *
 * Qué controles ofrece cada fractal, y con qué rango y default, lo declara su
 * `FractalGenerator` mediante una lista de [ControlSpec]. Este enum solo identifica el
 * parámetro; no conoce límites.
 */
enum class FractalControl {
    ANGLE,
    THICKNESS,
    LENGTH,
    DEPTH,
}
