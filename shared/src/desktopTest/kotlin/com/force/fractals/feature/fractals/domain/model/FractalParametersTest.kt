package com.force.fractals.feature.fractals.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class FractalParametersTest {

    @Test
    @DisplayName("with asigna cada control a su campo sin aplicar límites")
    fun withSetsEachField() {
        val params = FractalParameters()
        assertEquals(45f, params.with(FractalControl.ANGLE, 45f).angleDegrees)
        assertEquals(9f, params.with(FractalControl.THICKNESS, 9f).branchThicknessDp)
        assertEquals(0.55f, params.with(FractalControl.LENGTH, 0.55f).lengthRatio)
        assertEquals(8, params.with(FractalControl.DEPTH, 8f).recursionDepth)
    }

    @Test
    @DisplayName("los parámetros no conocen rangos: aceptan cualquier valor")
    fun parametersDoNotKnowRanges() {
        // Los límites son de cada fractal (ControlSpec), no del contenedor de valores.
        val params = FractalParameters().with(FractalControl.DEPTH, 99f)
        assertEquals(99, params.recursionDepth)
    }

    @Test
    @DisplayName("la profundidad se redondea al entero más cercano")
    fun depthIsRounded() {
        assertEquals(4, FractalParameters().with(FractalControl.DEPTH, 3.6f).recursionDepth)
    }
}
