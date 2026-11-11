package com.force.fractals.feature.fractals.presentation.list

import org.jetbrains.compose.resources.StringResource
import com.force.fractals.feature.fractals.presentation.model.FractalUi

/** Estado inmutable de la pantalla de lista (MVI, skill `mvi-presentation`). */
internal data class FractalListState(
    val isLoading: Boolean = true,
    val fractals: List<FractalUi> = emptyList(),
    val errorRes: StringResource? = null,
) {
    val isEmpty: Boolean get() = !isLoading && errorRes == null && fractals.isEmpty()
}

/** Intents: todo lo que la usuaria o el sistema pueden pedir a la lista. */
internal sealed interface FractalListIntent {
    data object Load : FractalListIntent
    data class Open(val id: String) : FractalListIntent
}

/** Effects one-shot (fuera del State). */
internal sealed interface FractalListEffect {
    data class NavigateToDetail(val id: String) : FractalListEffect
}
