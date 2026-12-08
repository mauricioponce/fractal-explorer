package com.force.fractals.feature.fractals.plugin

import org.jetbrains.compose.resources.StringResource
import com.force.fractals.resources.Res
import com.force.fractals.resources.*
import com.force.fractals.feature.fractals.domain.geometry.BarnsleyFernGenerator
import com.force.fractals.feature.fractals.domain.geometry.BinaryTreeGenerator
import com.force.fractals.feature.fractals.domain.geometry.JuliaSetGenerator
import com.force.fractals.feature.fractals.domain.geometry.KochCurveGenerator
import com.force.fractals.feature.fractals.domain.geometry.MandelbrotSetGenerator
import com.force.fractals.feature.fractals.domain.geometry.Segment
import com.force.fractals.feature.fractals.domain.geometry.SierpinskiCarpetGenerator
import com.force.fractals.feature.fractals.domain.geometry.SierpinskiTriangleGenerator
import com.force.fractals.feature.fractals.domain.geometry.WeierstrassFunctionGenerator

/**
 * **Único punto de registro** de fractales. El orden de la lista es el orden del catálogo en
 * pantalla. Catálogo, registry de generadores y textos se derivan de aquí.
 */
internal object FractalPlugins {

    val all: List<FractalPlugin> = listOf(
        FractalPlugin(
            generator = BinaryTreeGenerator(),
            nameRes = Res.string.fractal_binary_tree_name,
            descriptionRes = Res.string.fractal_binary_tree_description,
            formulaRes = Res.string.fractal_binary_tree_formula,
        ),
        FractalPlugin(
            generator = SierpinskiTriangleGenerator(),
            nameRes = Res.string.fractal_sierpinski_triangle_name,
            descriptionRes = Res.string.fractal_sierpinski_triangle_description,
            formulaRes = Res.string.fractal_sierpinski_triangle_formula,
        ),
        FractalPlugin(
            generator = SierpinskiCarpetGenerator(),
            nameRes = Res.string.fractal_sierpinski_carpet_name,
            descriptionRes = Res.string.fractal_sierpinski_carpet_description,
            formulaRes = Res.string.fractal_sierpinski_carpet_formula,
        ),
        FractalPlugin(
            generator = BarnsleyFernGenerator(),
            nameRes = Res.string.fractal_barnsley_fern_name,
            descriptionRes = Res.string.fractal_barnsley_fern_description,
            formulaRes = Res.string.fractal_barnsley_fern_formula,
        ),
        FractalPlugin(
            generator = KochCurveGenerator(),
            nameRes = Res.string.fractal_koch_curve_name,
            descriptionRes = Res.string.fractal_koch_curve_description,
            formulaRes = Res.string.fractal_koch_curve_formula,
        ),
        FractalPlugin(
            generator = JuliaSetGenerator(),
            nameRes = Res.string.fractal_julia_set_name,
            descriptionRes = Res.string.fractal_julia_set_description,
            formulaRes = Res.string.fractal_julia_set_formula,
        ),
        FractalPlugin(
            generator = MandelbrotSetGenerator(),
            nameRes = Res.string.fractal_mandelbrot_set_name,
            descriptionRes = Res.string.fractal_mandelbrot_set_description,
            formulaRes = Res.string.fractal_mandelbrot_set_formula,
        ),
        FractalPlugin(
            generator = WeierstrassFunctionGenerator(),
            nameRes = Res.string.fractal_weierstrass_function_name,
            descriptionRes = Res.string.fractal_weierstrass_function_description,
            formulaRes = Res.string.fractal_weierstrass_function_formula,
        ),
    )

    init {
        require(all.map { it.id }.toSet().size == all.size) { "Hay plugins con id duplicado" }
    }

    fun nameRes(id: String): StringResource = plugin(id).nameRes

    fun descriptionRes(id: String): StringResource = plugin(id).descriptionRes

    fun formulaRes(id: String): StringResource = plugin(id).formulaRes

    /** Segmentos del fractal con sus parámetros por defecto (miniaturas del listado). */
    fun previewSegments(id: String): List<Segment> {
        val generator = plugin(id).generator
        return generator.generate(generator.defaultParameters)
    }

    private fun plugin(id: String): FractalPlugin =
        all.firstOrNull { it.id == id } ?: error("No hay plugin registrado para $id")
}
