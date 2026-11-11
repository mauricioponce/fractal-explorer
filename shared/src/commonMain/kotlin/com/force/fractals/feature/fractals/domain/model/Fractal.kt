package com.force.fractals.feature.fractals.domain.model

/**
 * Un fractal del catálogo.
 *
 * El dominio es Kotlin puro: no conoce `R`, `Context` ni texto ya traducido. El [id] es
 * estable y sirve de argumento de navegación. Con ese mismo id se resuelve su generador
 * (que define cómo se genera y qué controles expone) y su plugin de presentación.
 *
 * Los parámetros iniciales y sus rangos **no** se guardan aquí: son propios de cada fractal
 * y los declara su `FractalGenerator`.
 *
 * @property id identificador estable del fractal (p. ej. `"binary-tree"`).
 */
data class Fractal(
    val id: String,
)
