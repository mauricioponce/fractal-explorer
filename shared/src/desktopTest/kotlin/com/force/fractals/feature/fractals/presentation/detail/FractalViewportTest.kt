package com.force.fractals.feature.fractals.presentation.detail

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class FractalViewportTest {

    @Test
    @DisplayName("en un lienzo vertical el cuadrado usa el ancho y se centra en vertical")
    fun portraitCanvas() {
        val view = fitSquare(width = 880f, height = 1200f)
        assertEquals(880f, view.side)
        assertEquals(0f, view.offsetX)
        assertEquals(160f, view.offsetY)
    }

    @Test
    @DisplayName("en un lienzo horizontal el cuadrado usa el alto y se centra en horizontal")
    fun landscapeCanvas() {
        val view = fitSquare(width = 1200f, height = 800f)
        assertEquals(800f, view.side)
        assertEquals(200f, view.offsetX)
        assertEquals(0f, view.offsetY)
    }

    @Test
    @DisplayName("en un lienzo cuadrado ocupa todo, sin desplazamiento")
    fun squareCanvas() {
        val view = fitSquare(width = 500f, height = 500f)
        assertEquals(500f, view.side)
        assertEquals(0f, view.offsetX)
        assertEquals(0f, view.offsetY)
    }
}
