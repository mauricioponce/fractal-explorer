package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters

/**
 * Define un fractal: qué controles expone (con su rango y default **propios**) y cómo genera
 * su geometría como lista de [Segment] en coordenadas normalizadas.
 *
 * Es la única fuente de verdad de cada fractal; ninguna constante compartida fija los límites
 * de otro. Todos producen segmentos, de modo que el renderer es el mismo. Implementaciones
 * puras (sin Android).
 */
interface FractalGenerator {

    /** Identificador estable del fractal (kebab-case, p. ej. `"barnsley-fern"`). */
    val id: String

    /** Controles que expone este fractal, en el orden en que se muestran. */
    val controls: List<ControlSpec>

    /** Produce los segmentos del fractal a partir de sus [params]. */
    fun generate(params: FractalParameters): List<Segment>

    /** Parámetros iniciales: el default de cada control que este fractal expone. */
    val defaultParameters: FractalParameters
        get() = controls.fold(FractalParameters()) { params, spec ->
            params.with(spec.control, spec.defaultValue)
        }

    /**
     * Aplica [value] a [control] respetando el rango de **este** fractal. Si el fractal no
     * expone ese control, [params] se devuelve sin cambios.
     */
    fun withControl(params: FractalParameters, control: FractalControl, value: Float): FractalParameters {
        val spec = controls.firstOrNull { it.control == control } ?: return params
        return params.with(control, spec.coerce(value))
    }
}
