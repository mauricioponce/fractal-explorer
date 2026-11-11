package com.force.fractals.feature.fractals.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class ControlSpecTest {

    @Test
    @DisplayName("coerce recorta al rango del propio spec")
    fun coerceClampsToRange() {
        val spec = ControlSpec(FractalControl.ANGLE, range = 10f..60f, defaultValue = 28f)
        assertEquals(60f, spec.coerce(999f))
        assertEquals(10f, spec.coerce(-5f))
        assertEquals(33f, spec.coerce(33f))
    }

    @Test
    @DisplayName("un control discreto redondea al entero más cercano tras recortar")
    fun discreteRoundsToInt() {
        val spec = ControlSpec(FractalControl.DEPTH, range = 1f..7f, defaultValue = 5f, discrete = true)
        assertEquals(4f, spec.coerce(3.6f))
        assertEquals(7f, spec.coerce(50f))
        assertEquals(1f, spec.coerce(0f))
    }

    @Test
    @DisplayName("steps = pasos intermedios del slider discreto; 0 si es continuo")
    fun stepsForSlider() {
        val discrete = ControlSpec(FractalControl.DEPTH, range = 1f..7f, defaultValue = 5f, discrete = true)
        val continuous = ControlSpec(FractalControl.ANGLE, range = 10f..60f, defaultValue = 28f)
        assertEquals(5, discrete.steps) // 1..7 → 7 valores → 5 pasos intermedios
        assertEquals(0, continuous.steps)
    }

    @Test
    @DisplayName("rechaza un default fuera de rango")
    fun rejectsDefaultOutOfRange() {
        assertThrows(IllegalArgumentException::class.java) {
            ControlSpec(FractalControl.DEPTH, range = 1f..7f, defaultValue = 9f, discrete = true)
        }
    }

    @Test
    @DisplayName("rechaza un rango vacío")
    fun rejectsEmptyRange() {
        assertThrows(IllegalArgumentException::class.java) {
            ControlSpec(FractalControl.ANGLE, range = 5f..5f, defaultValue = 5f)
        }
    }

    @Test
    @DisplayName("un control discreto exige límites enteros")
    fun discreteRequiresIntegerBounds() {
        assertThrows(IllegalArgumentException::class.java) {
            ControlSpec(FractalControl.DEPTH, range = 1.5f..7f, defaultValue = 3f, discrete = true)
        }
    }
}
