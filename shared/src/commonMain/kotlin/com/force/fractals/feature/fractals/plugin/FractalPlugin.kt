package com.force.fractals.feature.fractals.plugin

import org.jetbrains.compose.resources.StringResource
import com.force.fractals.feature.fractals.domain.geometry.FractalGenerator

/**
 * Un fractal como plugin: agrupa todo lo que necesita para existir en la app.
 *
 * - [generator]: geometría y controles (dominio, Kotlin puro). Su `id` identifica al fractal.
 * - [nameRes] / [descriptionRes] / [formulaRes]: textos (es + en), expuestos como `@StringRes` para que el
 *   dominio no conozca `R`.
 *
 * Añadir un fractal es crear su generador y sumar un [FractalPlugin] en [FractalPlugins].
 */
internal class FractalPlugin(
    val generator: FractalGenerator,
    val nameRes: StringResource,
    val descriptionRes: StringResource,
    val formulaRes: StringResource,
) {
    val id: String get() = generator.id
}
