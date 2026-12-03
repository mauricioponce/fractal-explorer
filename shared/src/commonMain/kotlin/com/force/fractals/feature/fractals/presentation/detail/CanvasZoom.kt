package com.force.fractals.feature.fractals.presentation.detail

import androidx.compose.ui.geometry.Offset
import kotlin.math.exp

/**
 * Zoom y desplazamiento del visor. Transformación de pantalla: `p_pantalla = p * scale + offset`.
 * Con `scale == 1` el fractal está encajado y `offset` es cero.
 */
internal data class CanvasZoom(val scale: Float = MIN_SCALE, val offset: Offset = Offset.Zero) {

    /**
     * Aplica un gesto: [zoom] multiplicativo anclado en [centroid] más un desplazamiento [pan].
     * El punto del fractal bajo el centroide se mantiene bajo el dedo. El resultado queda
     * acotado: escala en [MIN_SCALE, MAX_SCALE] y el contenido nunca se sale del visor.
     */
    fun transformed(centroid: Offset, pan: Offset, zoom: Float, width: Float, height: Float): CanvasZoom {
        val newScale = (scale * zoom).coerceIn(MIN_SCALE, MAX_SCALE)
        val ratio = newScale / scale
        val raw = centroid + pan - (centroid - offset) * ratio
        return CanvasZoom(
            scale = newScale,
            offset = Offset(
                x = raw.x.coerceIn(width * (1f - newScale), 0f),
                y = raw.y.coerceIn(height * (1f - newScale), 0f),
            ),
        )
    }

    companion object {
        const val MIN_SCALE = 1f
        const val MAX_SCALE = 16f

        /** Factor de zoom para un paso de la rueda del ratón (`delta` > 0 aleja). */
        fun wheelFactor(delta: Float): Float = exp(-delta * 0.1f)
    }
}
