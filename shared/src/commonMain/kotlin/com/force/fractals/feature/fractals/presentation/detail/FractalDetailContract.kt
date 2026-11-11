package com.force.fractals.feature.fractals.presentation.detail

import org.jetbrains.compose.resources.StringResource
import com.force.fractals.feature.fractals.domain.geometry.Segment
import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalParameters

/**
 * Estado inmutable de la pantalla de detalle (MVI).
 *
 * Expone `@StringRes` para título/descripción, los [segments] ya generados a partir de los
 * [parameters] actuales (el composable solo dibuja) y los [controls] que este fractal
 * ofrece, cada uno con su propio rango y default.
 */
internal data class FractalDetailState(
    val isLoading: Boolean = true,
    val titleRes: StringResource? = null,
    val descriptionRes: StringResource? = null,
    val formulaRes: StringResource? = null,
    val parameters: FractalParameters = FractalParameters(),
    val controls: List<ControlSpec> = emptyList(),
    val segments: List<Segment> = emptyList(),
    val errorRes: StringResource? = null,
) {
    val hasContent: Boolean get() = !isLoading && errorRes == null && titleRes != null
}

/** Intents de la pantalla de detalle. */
internal sealed interface FractalDetailIntent {
    data object Load : FractalDetailIntent
    data class AngleChanged(val degrees: Float) : FractalDetailIntent
    data class ThicknessChanged(val dp: Float) : FractalDetailIntent
    data class LengthRatioChanged(val ratio: Float) : FractalDetailIntent
    data class DepthChanged(val depth: Int) : FractalDetailIntent
}
