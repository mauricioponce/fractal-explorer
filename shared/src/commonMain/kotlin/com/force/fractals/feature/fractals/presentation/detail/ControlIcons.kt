package com.force.fractals.feature.fractals.presentation.detail

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.force.fractals.feature.fractals.domain.model.FractalControl

/**
 * Iconos propios de cada control. `material-icons-core` no trae glifos adecuados, así que se
 * dibujan como vectores de 24x24; el color lo aporta el `Icon` (tint).
 */
internal val FractalControl.icon: ImageVector
    get() = when (this) {
        FractalControl.ANGLE -> AngleIcon
        FractalControl.THICKNESS -> ThicknessIcon
        FractalControl.LENGTH -> LengthIcon
        FractalControl.DEPTH -> DepthIcon
    }

private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

private fun ImageVector.Builder.stroked(block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) =
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    )

/** Dos rayos que parten de un vértice, con el arco del ángulo. */
private val AngleIcon = icon("Angle") {
    stroked {
        moveTo(4f, 20f); lineTo(20f, 20f)
        moveTo(4f, 20f); lineTo(17f, 7f)
        moveTo(11f, 20f); arcTo(7f, 7f, 0f, false, false, 9f, 15f)
    }
}

/** Tres barras horizontales de grosor creciente. */
private val ThicknessIcon = icon("Thickness") {
    path(fill = SolidColor(Color.Black)) {
        moveTo(4f, 5f); horizontalLineTo(20f); verticalLineTo(6f); horizontalLineTo(4f); close()
        moveTo(4f, 10.5f); horizontalLineTo(20f); verticalLineTo(13.5f); horizontalLineTo(4f); close()
        moveTo(4f, 17f); horizontalLineTo(20f); verticalLineTo(21f); horizontalLineTo(4f); close()
    }
}

/** Flecha vertical de doble punta. */
private val LengthIcon = icon("Length") {
    stroked {
        moveTo(12f, 4f); verticalLineTo(20f)
        moveTo(8f, 8f); lineTo(12f, 4f); lineTo(16f, 8f)
        moveTo(8f, 16f); lineTo(12f, 20f); lineTo(16f, 16f)
    }
}

/** Cuadrados anidados: cada nivel de recursión contiene al siguiente (vale para cualquier fractal). */
private val DepthIcon = icon("Depth") {
    stroked {
        moveTo(3f, 3f); horizontalLineTo(21f); verticalLineTo(21f); horizontalLineTo(3f); close()
        moveTo(7f, 7f); horizontalLineTo(17f); verticalLineTo(17f); horizontalLineTo(7f); close()
        moveTo(10.5f, 10.5f); horizontalLineTo(13.5f); verticalLineTo(13.5f); horizontalLineTo(10.5f); close()
    }
}
