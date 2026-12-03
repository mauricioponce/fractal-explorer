package com.force.fractals.feature.fractals.presentation.detail

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
 * Dibuja la lista de [Segment] (coordenadas normalizadas) en un lienzo con zoom.
 *
 * Es un componente de presentación puro: recibe los segmentos ya calculados por el dominio
 * y solo los pinta. Construir los `Path` (hasta miles de segmentos) se hace fuera del hilo
 * principal; mientras se recalculan se sigue dibujando la versión anterior. El grosor de cada
 * nivel parte de [baseThicknessDp] y se atenúa con el `widthFactor` del segmento.
 *
 * Zoom: pellizco y arrastre en pantallas táctiles, rueda del ratón en escritorio y doble toque
 * para volver al encuadre inicial. El zoom solo transforma el lienzo al dibujar, así que no
 * reconstruye los paths y los trazos siguen nítidos.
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

    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember { mutableStateOf(CanvasZoom()) }

    val layers by produceState(emptyList<StrokeLayer>(), segments, canvasSize) {
        if (canvasSize.width == 0 || canvasSize.height == 0) return@produceState
        val width = canvasSize.width.toFloat()
        val height = canvasSize.height.toFloat()
        // Si llegan segmentos nuevos, este producer se cancela y no publica un resultado viejo.
        value = withContext(Dispatchers.Default) { buildStrokeLayers(segments, width, height) }
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, gestureZoom, _ ->
                    zoom = zoom.transformed(
                        centroid, pan, gestureZoom,
                        size.width.toFloat(), size.height.toFloat(),
                    )
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { zoom = CanvasZoom() })
            }
            .pointerInput(Unit) {
                // Rueda del ratón (escritorio): acerca/aleja hacia el cursor.
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Scroll) {
                            val change = event.changes.first()
                            zoom = zoom.transformed(
                                change.position, Offset.Zero,
                                CanvasZoom.wheelFactor(change.scrollDelta.y),
                                size.width.toFloat(), size.height.toFloat(),
                            )
                            change.consume()
                        }
                    }
                }
            }
            .drawBehind {
                val maxDepth = (layers.maxOfOrNull { it.depth } ?: 1).coerceAtLeast(1)
                withTransform({
                    translate(zoom.offset.x, zoom.offset.y)
                    scale(zoom.scale, zoom.scale, pivot = Offset.Zero)
                }) {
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
