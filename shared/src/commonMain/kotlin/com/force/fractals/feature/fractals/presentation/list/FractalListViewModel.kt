package com.force.fractals.feature.fractals.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.force.fractals.resources.Res
import com.force.fractals.resources.*
import com.force.fractals.core.common.AppError
import com.force.fractals.core.common.Outcome
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.feature.fractals.domain.usecase.GetFractals
import com.force.fractals.feature.fractals.plugin.FractalPlugins
import com.force.fractals.feature.fractals.presentation.model.FractalUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

/**
 * ViewModel MVI de la lista. Delega en el caso de uso [GetFractals]; no contiene lógica de
 * negocio. Expone un único [StateFlow] y emite navegación como [FractalListEffect].
 */
internal class FractalListViewModel(
    private val getFractals: GetFractals,
) : ViewModel() {

    private val _state = MutableStateFlow(FractalListState())
    val state: StateFlow<FractalListState> = _state.asStateFlow()

    private val _effects = Channel<FractalListEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        onIntent(FractalListIntent.Load)
    }

    fun onIntent(intent: FractalListIntent) {
        when (intent) {
            FractalListIntent.Load -> load()
            is FractalListIntent.Open -> open(intent.id)
        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, errorRes = null) }
        viewModelScope.launch {
            when (val result = getFractals()) {
                is Outcome.Success -> _state.update {
                    it.copy(isLoading = false, fractals = result.value.map(::toUi), errorRes = null)
                }

                is Outcome.Failure -> _state.update {
                    it.copy(isLoading = false, errorRes = result.error.toMessageRes())
                }
            }
        }
    }

    private fun open(id: String) {
        viewModelScope.launch { _effects.send(FractalListEffect.NavigateToDetail(id)) }
    }

    private fun toUi(fractal: Fractal): FractalUi =
        FractalUi(
            id = fractal.id,
            nameRes = FractalPlugins.nameRes(fractal.id),
            descriptionRes = FractalPlugins.descriptionRes(fractal.id),
            previewSegments = FractalPlugins.previewSegments(fractal.id),
        )

    private fun AppError.toMessageRes(): StringResource = when (this) {
        AppError.NotFound -> Res.string.fractals_error_not_found
        is AppError.Unknown -> Res.string.fractals_error_unknown
    }
}
