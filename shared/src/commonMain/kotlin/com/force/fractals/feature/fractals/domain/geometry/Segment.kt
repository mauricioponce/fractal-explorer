package com.force.fractals.feature.fractals.domain.geometry

/**
 * Un segmento de rama en coordenadas normalizadas del área de dibujo.
 *
 * Coordenadas en [0, 1] respecto al tamaño del lienzo (origen arriba-izquierda, y hacia
 * abajo, como en Canvas). La presentación las escala al tamaño real. Mantener el dominio
 * independiente de píxeles permite testear la geometría sin Android.
 *
 * @property depth generación de la rama (0 = tronco). Útil para el degradado de grosor/color.
 * @property widthFactor factor de grosor relativo [0, 1] respecto al grosor base del tronco.
 */
data class Segment(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val depth: Int,
    val widthFactor: Float,
)
