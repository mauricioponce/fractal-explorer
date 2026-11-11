package com.force.fractals.feature.fractals.presentation.model

import com.force.fractals.feature.fractals.domain.geometry.Segment
import org.jetbrains.compose.resources.StringResource

/**
 * Modelo de presentación de un fractal para la lista.
 *
 * Expone `@StringRes` (no texto ya traducido), que la pantalla resuelve con
 * `stringResource` (skill `i18n-resources`).
 */
internal data class FractalUi(
    val id: String,
    val nameRes: StringResource,
    val descriptionRes: StringResource? = null,
    /** Segmentos con los parámetros por defecto, para la miniatura de la tarjeta. */
    val previewSegments: List<Segment> = emptyList(),
)
