package com.force.fractals.feature.fractals.domain.geometry

import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Cada fractal es dueño de sus controles: rango y default propios, sin constantes
 * compartidas entre fractales.
 */
class FractalGeneratorControlsTest {

    private val tree = BinaryTreeGenerator()
    private val sierpinski = SierpinskiTriangleGenerator()
    private val carpet = SierpinskiCarpetGenerator()

    private fun FractalGenerator.spec(control: FractalControl): ControlSpec =
        controls.first { it.control == control }

    @Test
    @DisplayName("el árbol y Sierpinski tienen rangos de profundidad distintos")
    fun depthRangesDiffer() {
        assertEquals(1f..10f, tree.spec(FractalControl.DEPTH).range)
        assertEquals(1f..7f, sierpinski.spec(FractalControl.DEPTH).range)
    }

    @Test
    @DisplayName("el árbol y Sierpinski tienen defaults de profundidad distintos")
    fun depthDefaultsDiffer() {
        assertEquals(8, tree.defaultParameters.recursionDepth)
        assertEquals(5, sierpinski.defaultParameters.recursionDepth)
    }

    @Test
    @DisplayName("el grosor por defecto es propio de cada fractal")
    fun thicknessDefaultsDiffer() {
        assertEquals(6f, tree.defaultParameters.branchThicknessDp)
        assertEquals(3f, sierpinski.defaultParameters.branchThicknessDp)
        assertEquals(2f, carpet.defaultParameters.branchThicknessDp)
    }

    @Test
    @DisplayName("la alfombra tiene su propio rango de profundidad y de grosor")
    fun carpetHasOwnRanges() {
        assertEquals(1f..5f, carpet.spec(FractalControl.DEPTH).range)
        assertEquals(4, carpet.defaultParameters.recursionDepth)
        // Su grosor máximo (6) es distinto al de los otros dos (12).
        assertEquals(1f..6f, carpet.spec(FractalControl.THICKNESS).range)
        assertEquals(1f..12f, tree.spec(FractalControl.THICKNESS).range)
    }

    @Test
    @DisplayName("la misma petición de profundidad se recorta a tres máximos distintos")
    fun sameRequestClampsToThreeMaximums() {
        val base = FractalParameters()
        assertEquals(10, tree.withControl(base, FractalControl.DEPTH, 99f).recursionDepth)
        assertEquals(7, sierpinski.withControl(base, FractalControl.DEPTH, 99f).recursionDepth)
        assertEquals(5, carpet.withControl(base, FractalControl.DEPTH, 99f).recursionDepth)
    }

    @Test
    @DisplayName("la alfombra a su profundidad máxima sigue siendo finita (18 725 segmentos)")
    fun carpetAtMaxDepthIsFinite() {
        val params = carpet.withControl(carpet.defaultParameters, FractalControl.DEPTH, 5f)
        // 4 lados del cuadrado exterior + 4 por cada uno de los (8^5 − 1)/7 = 4681 huecos.
        assertEquals(4 + 4 * 4681, carpet.generate(params).size)
    }

    @Test
    @DisplayName("la curva de Koch recorta la profundidad a 7 y queda acotada a 4^7 segmentos")
    fun kochClampsAndIsFinite() {
        val koch = KochCurveGenerator()
        val params = koch.withControl(koch.defaultParameters, FractalControl.DEPTH, 99f)
        assertEquals(7, params.recursionDepth)
        assertEquals(16_384, koch.generate(params).size)
    }



    @Test
    @DisplayName("el helecho recorta la profundidad a 5 y queda acotado a 20 000 puntos")
    fun fernClampsAndIsFinite() {
        val fern = BarnsleyFernGenerator()
        val params = fern.withControl(fern.defaultParameters, FractalControl.DEPTH, 99f)
        assertEquals(5, params.recursionDepth)
        assertEquals(20_000, fern.generate(params).size)
    }

    @Test
    @DisplayName("Julia recorta la profundidad a 5 y queda acotado a una malla de 300 × 300")
    fun juliaClampsAndIsFinite() {
        val julia = JuliaSetGenerator()
        val params = julia.withControl(julia.defaultParameters, FractalControl.DEPTH, 99f)
        assertEquals(5, params.recursionDepth)
        assertTrue(julia.generate(params).size <= 300 * 300)
    }

    @Test
    @DisplayName("Mandelbrot recorta la profundidad a 5 y queda acotado a una malla de 300 × 300")
    fun mandelbrotClampsAndIsFinite() {
        val mandelbrot = MandelbrotSetGenerator()
        val params = mandelbrot.withControl(mandelbrot.defaultParameters, FractalControl.DEPTH, 99f)
        assertEquals(5, params.recursionDepth)
        assertTrue(mandelbrot.generate(params).size <= 300 * 300)
    }

    @Test
    @DisplayName("Weierstrass recorta los términos a 4 y queda acotado a 20 000 segmentos")
    fun weierstrassClampsAndIsFinite() {
        val weierstrass = WeierstrassFunctionGenerator()
        val params = weierstrass.withControl(weierstrass.defaultParameters, FractalControl.DEPTH, 99f)

        assertEquals(4, params.recursionDepth)
        assertTrue(weierstrass.generate(params).size <= 20_000)
        assertEquals(1, weierstrass.withControl(params, FractalControl.DEPTH, -5f).recursionDepth)
    }

    @Test
    @DisplayName("la misma petición de profundidad se recorta distinto según el fractal")
    fun sameRequestClampsPerFractal() {
        val base = FractalParameters()
        // 10 es válido para el árbol pero excede el máximo de Sierpinski (7).
        assertEquals(10, tree.withControl(base, FractalControl.DEPTH, 10f).recursionDepth)
        assertEquals(7, sierpinski.withControl(base, FractalControl.DEPTH, 10f).recursionDepth)
        // Y un valor enorme se recorta al máximo propio de cada uno.
        assertEquals(10, tree.withControl(base, FractalControl.DEPTH, 99f).recursionDepth)
        assertEquals(7, sierpinski.withControl(base, FractalControl.DEPTH, 99f).recursionDepth)
    }

    @Test
    @DisplayName("el ángulo del árbol va de 0° a 360° y se recorta ahí")
    fun treeAngleRangeIs0To360() {
        assertEquals(0f..360f, tree.spec(FractalControl.ANGLE).range)
        assertEquals(360f, tree.withControl(tree.defaultParameters, FractalControl.ANGLE, 999f).angleDegrees)
        // A 360° la geometría sigue siendo finita y válida (sin NaN).
        val segments = tree.generate(tree.withControl(tree.defaultParameters, FractalControl.ANGLE, 360f))
        assertTrue(segments.isNotEmpty())
        assertTrue(segments.all { it.endX.isFinite() && it.endY.isFinite() })
    }

    @Test
    @DisplayName("withControl ignora un control que el fractal no expone")
    fun unexposedControlIsIgnored() {
        val params = sierpinski.defaultParameters
        // Sierpinski no expone ángulo: la petición no cambia nada.
        assertEquals(params, sierpinski.withControl(params, FractalControl.ANGLE, 45f))
        assertNotEquals(params, tree.withControl(tree.defaultParameters, FractalControl.ANGLE, 45f))
    }

    @Test
    @DisplayName("todo default queda dentro del rango de su propio spec")
    fun defaultsWithinOwnRange() {
        (tree.controls + sierpinski.controls).forEach { spec ->
            assertEquals(spec.defaultValue, spec.coerce(spec.defaultValue))
        }
    }

    @Test
    @DisplayName("el árbol a su profundidad máxima sigue siendo finito (2^(n+1)-1 segmentos)")
    fun treeAtMaxDepthIsFinite() {
        val params = tree.withControl(tree.defaultParameters, FractalControl.DEPTH, 10f)
        val segments = tree.generate(params)
        assertEquals((1 shl 11) - 1, segments.size)
    }

    @Test
    @DisplayName("Sierpinski a su profundidad máxima sigue siendo finito (3^n triángulos)")
    fun sierpinskiAtMaxDepthIsFinite() {
        val params = sierpinski.withControl(sierpinski.defaultParameters, FractalControl.DEPTH, 7f)
        assertEquals(2187 * 3, sierpinski.generate(params).size)
    }
}
