package com.force.fractals.feature.fractals.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.force.fractals.resources.Res
import com.force.fractals.resources.*
import com.force.fractals.core.common.AppError
import com.force.fractals.core.common.Outcome
import com.force.fractals.core.dispatchers.DispatcherProvider
import com.force.fractals.feature.fractals.domain.geometry.FractalGenerator
import com.force.fractals.feature.fractals.domain.geometry.FractalGeneratorRegistry
import com.force.fractals.feature.fractals.domain.geometry.Segment
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import com.force.fractals.feature.fractals.domain.usecase.GetFractal
import com.force.fractals.feature.fractals.plugin.FractalPlugins
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import kotlinx.coroutines.withContext

/**
 * ViewModel MVI del detalle. Carga el fractal por id y, ante cada cambio de parámetro,
 * regenera los segmentos con el [FractalGenerator] de su tipo (vía [FractalGeneratorRegistry]).
 *
 * Los controles, sus rangos y sus valores iniciales los define cada generador; el ViewModel
 * no conoce ningún límite. La geometría se calcula en `dispatchers.default`, nunca en main
 * (skill `coroutines-flow` M1). El valor del parámetro se publica al instante para que el
 * slider responda sin retraso; los segmentos llegan cuando el cálculo termina. Un cambio
 * nuevo cancela el cálculo anterior, de modo que un resultado obsoleto nunca pisa a uno más
 * reciente.
 */
internal class FractalDetailViewModel(
    private val fractalId: String,
    private val getFractal: GetFractal,
    private val generators: FractalGeneratorRegistry,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _state = MutableStateFlow(FractalDetailState())
    val state: StateFlow<FractalDetailState> = _state.asStateFlow()

    // Generador del fractal cargado; define sus controles y calcula su geometría.
    private var currentGenerator: FractalGenerator? = null

    // Cálculo de geometría en curso; se cancela cuando llega un cambio más reciente.
    private var generationJob: Job? = null

    init {
        onIntent(FractalDetailIntent.Load)
    }

    fun onIntent(intent: FractalDetailIntent) {
        when (intent) {
            FractalDetailIntent.Load -> load()
            is FractalDetailIntent.AngleChanged ->
                change(FractalControl.ANGLE, intent.degrees)

            is FractalDetailIntent.ThicknessChanged ->
                change(FractalControl.THICKNESS, intent.dp)

            is FractalDetailIntent.LengthRatioChanged ->
                change(FractalControl.LENGTH, intent.ratio)

            is FractalDetailIntent.DepthChanged ->
                change(FractalControl.DEPTH, intent.depth.toFloat())



        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, errorRes = null) }
        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            when (val result = getFractal(fractalId)) {
                is Outcome.Success -> showFractal(result.value)
                is Outcome.Failure -> _state.update {
                    it.copy(isLoading = false, errorRes = result.error.toMessageRes())
                }
            }
        }
    }

    private suspend fun showFractal(fractal: Fractal) {
        val generator = generators.forId(fractal.id)
        val params = generator.defaultParameters
        val segments = generate(generator, params)
        currentGenerator = generator
        _state.update {
            it.copy(
                isLoading = false,
                errorRes = null,
                titleRes = FractalPlugins.nameRes(fractal.id),
                descriptionRes = FractalPlugins.descriptionRes(fractal.id),
                formulaRes = FractalPlugins.formulaRes(fractal.id),
                parameters = params,
                controls = generator.controls,
                segments = segments,
            )
        }
    }

    private fun change(control: FractalControl, value: Float) {
        val generator = currentGenerator
        // Ignorar cambios de parámetro si todavía no hay fractal cargado o hay error.
        if (generator == null || !_state.value.hasContent) return

        val old = _state.value.parameters
        // El generador aplica el rango de ESTE fractal (y no hace nada si no expone el control).
        val new = generator.withControl(old, control, value)
        if (new == old) return

        // 1) El parámetro se publica ya: el slider no espera al cálculo.
        _state.update { it.copy(parameters = new) }

        // 2) La geometría solo se recalcula si el cambio la afecta (el grosor no).
        if (new.changesGeometryComparedTo(old)) regenerate(generator, new)
    }

    private fun regenerate(generator: FractalGenerator, params: FractalParameters) {
        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            // Si llega un cambio más reciente, esta corrutina se cancela al volver de
            // withContext y no publica un resultado obsoleto.
            val segments = generate(generator, params)
            _state.update { it.copy(segments = segments) }
        }
    }

    private suspend fun generate(
        generator: FractalGenerator,
        params: FractalParameters,
    ): List<Segment> = withContext(dispatchers.default) { generator.generate(params) }

    private fun FractalParameters.changesGeometryComparedTo(other: FractalParameters): Boolean =
        angleDegrees != other.angleDegrees ||
            lengthRatio != other.lengthRatio ||
            recursionDepth != other.recursionDepth

    private fun AppError.toMessageRes(): StringResource = when (this) {
        AppError.NotFound -> Res.string.fractals_error_not_found
        is AppError.Unknown -> Res.string.fractals_error_unknown
    }
}
