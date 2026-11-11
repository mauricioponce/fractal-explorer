package com.force.fractals.feature.fractals.presentation.detail

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.force.fractals.feature.fractals.domain.geometry.Segment

/**
 * Todos los segmentos de una misma profundidad, agrupados en un único [Path].
 *
 * Dibujar un `Path` por nivel (≤ 8 llamadas) en vez de un `drawLine` por segmento (hasta
 * miles) reduce drásticamente el coste de cada frame.
 */
internal class StrokeLayer(
    val depth: Int,
    val widthFactor: Float,
    val path: Path,
)

/**
 * Cuadrado, en píxeles, al que se mapea el espacio normalizado [0, 1] × [0, 1] de los
 * generadores: el mayor cuadrado centrado dentro del lienzo.
 *
 * Escalar x e y por separado estiraba los fractales según la proporción del lienzo (un
 * cuadrado salía como rectángulo en una pantalla vertical). Con un único lado se conservan
 * las proporciones y los ángulos.
 */
internal data class SquareViewport(val side: Float, val offsetX: Float, val offsetY: Float)

/** Calcula el mayor cuadrado centrado en un lienzo de [width] × [height]. Función pura. */
internal fun fitSquare(width: Float, height: Float): SquareViewport {
    val side = minOf(width, height)
    return SquareViewport(
        side = side,
        offsetX = (width - side) / 2f,
        offsetY = (height - side) / 2f,
    )
}

/**
 * Agrupa [segments] (coordenadas normalizadas) por profundidad y los convierte a píxeles
 * dentro del [fitSquare] de un lienzo de [width] x [height]. Sin estado.
 */
internal fun buildStrokeLayers(
    segments: List<Segment>,
    width: Float,
    height: Float,
): List<StrokeLayer> {
    val view = fitSquare(width, height)
    return segments
        .groupBy { it.depth }
        .toList()
        .sortedBy { (depth, _) -> depth }
        .map { (depth, group) ->
            val path = Path()
            group.forEach { s ->
                path.moveTo(view.offsetX + s.startX * view.side, view.offsetY + s.startY * view.side)
                path.lineTo(view.offsetX + s.endX * view.side, view.offsetY + s.endY * view.side)
            }
            StrokeLayer(
                depth = depth,
                widthFactor = group.first().widthFactor,
                path = path,
            )
        }
}

/**
 * Dibuja la lista de [Segment] (coordenadas normalizadas) en un lienzo.
 *
 * Es un componente de presentación puro: recibe los segmentos ya calculados por el dominio
 * y solo los pinta. Los paths se construyen una vez por cambio de segmentos o de tamaño
 * (`drawWithCache`), no en cada frame. El grosor de cada nivel parte de [baseThicknessDp] y
 * se atenúa con el `widthFactor` del segmento.
 */
@Composable
internal fun FractalCanvas(
    segments: List<Segment>,
    baseThicknessDp: Float,
    modifier: Modifier = Modifier,
) {
    val trunkColor = MaterialTheme.colorScheme.secondary
    val leafColor = MaterialTheme.colorScheme.primary
    val baseStrokePx = with(LocalDensity.current) { baseThicknessDp.dp.toPx() }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val layers = buildStrokeLayers(segments, size.width, size.height)
                val maxDepth = (layers.maxOfOrNull { it.depth } ?: 1).coerceAtLeast(1)
                onDrawBehind {
                    layers.forEach { layer ->
                        drawPath(
                            path = layer.path,
                            color = lerp(trunkColor, leafColor, layer.depth.toFloat() / maxDepth),
                            style = Stroke(
                                width = (baseStrokePx * layer.widthFactor).coerceAtLeast(1f),
                                cap = StrokeCap.Round,
                            ),
                        )
                    }
                }
            },
    )
}
