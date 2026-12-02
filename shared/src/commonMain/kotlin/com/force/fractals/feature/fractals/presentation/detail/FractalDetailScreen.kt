package com.force.fractals.feature.fractals.presentation.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.force.fractals.resources.Res
import com.force.fractals.resources.*
import com.force.fractals.core.ui.theme.FractalExplorerTheme
import com.force.fractals.core.ui.theme.FractalNeonTheme
import com.force.fractals.feature.fractals.domain.geometry.BinaryTreeGenerator
import com.force.fractals.feature.fractals.domain.model.ControlSpec
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.model.FractalParameters
import kotlin.math.roundToInt

/** Pantalla de detalle: stateless (skill `compose-ui`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FractalDetailScreen(
    state: FractalDetailState,
    onIntent: (FractalDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    FractalNeonTheme {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.errorRes != null -> Text(
                    text = stringResource(state.errorRes),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .testTag(DetailTestTags.ERROR),
                )

                state.hasContent -> DetailContent(state = state, onIntent = onIntent)
            }
        }
    }
    }
}

@Composable
private fun DetailContent(
    state: FractalDetailState,
    onIntent: (FractalDetailIntent) -> Unit,
) {
    val title = state.titleRes?.let { stringResource(it) }.orEmpty()
    val canvasDescription = stringResource(Res.string.fractals_detail_canvas_cd, title)
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Descripción colapsable (AC-3). El título vive en la top bar global.
        DetailHeader(descriptionRes = state.descriptionRes, formulaRes = state.formulaRes)

        // Representación del fractal (AC-4): tarjeta que ocupa el espacio disponible.
        SectionCard(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            FractalCanvas(
                segments = state.segments,
                baseThicknessDp = state.parameters.branchThicknessDp,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .semantics {
                        contentDescription = canvasDescription
                    }
                    .testTag(DetailTestTags.CANVAS),
            )
        }

        // Controles en la parte inferior: solo los que este fractal expone.
        Controls(
            controls = state.controls,
            parameters = state.parameters,
            onIntent = onIntent,
        )
    }
}

/** Descripción del fractal; se pliega/despliega con un toggle. */
@Composable
private fun DetailHeader(
    formulaRes: org.jetbrains.compose.resources.StringResource?,
    descriptionRes: org.jetbrains.compose.resources.StringResource?,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    if (descriptionRes == null) return
    SectionCard {
        Column {
            if (expanded) {
                formulaRes?.let { FormulaBox(it) }
                Text(
                    text = stringResource(descriptionRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
                        .testTag(DetailTestTags.DESCRIPTION),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag(DetailTestTags.DESCRIPTION_TOGGLE),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.rotate(if (expanded) 180f else 0f),
                )
                Text(
                    text = stringResource(
                        if (expanded) Res.string.fractals_detail_details_hide
                        else Res.string.fractals_detail_details_show,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/** Bloque de fórmulas: etiqueta en cian y texto monoespaciado sobre fondo más oscuro. */
@Composable
private fun FormulaBox(formulaRes: org.jetbrains.compose.resources.StringResource) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 16.dp, end = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag(DetailTestTags.FORMULA),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(Res.string.fractals_detail_formula_label).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(formulaRes),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Tarjeta de sección: fondo elevado, esquinas redondeadas y borde sutil. */
@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        content()
    }
}

@Composable
private fun Controls(
    controls: List<ControlSpec>,
    parameters: FractalParameters,
    onIntent: (FractalDetailIntent) -> Unit,
) {
    // Un icono por parámetro; el slider del seleccionado se abre debajo. Sin selección,
    // solo se ve la fila de iconos y el fractal ocupa el resto de la pantalla.
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = controls.firstOrNull { it.control.name == selectedName }
    SectionCard(modifier = Modifier.fillMaxWidth().testTag(DetailTestTags.CONTROLS)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                controls.forEach { spec ->
                    val isSelected = spec == selected
                    val label = controlLabel(spec.control)
                    IconButton(
                        onClick = { selectedName = if (isSelected) null else spec.control.name },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                Color.Transparent
                            },
                            contentColor = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        ),
                        modifier = Modifier.testTag(DetailTestTags.controlIcon(spec.control)),
                    ) {
                        Icon(imageVector = spec.control.icon, contentDescription = label)
                    }
                }
            }
            // Rango y pasos del slider salen del ControlSpec del fractal, no de constantes
            // globales: cada fractal es dueño de sus límites.
            if (selected != null) ControlSlider(selected, parameters, onIntent)
        }
    }
}

@Composable
private fun controlLabel(control: FractalControl): String = stringResource(
    when (control) {
        FractalControl.ANGLE -> Res.string.fractals_control_angle
        FractalControl.THICKNESS -> Res.string.fractals_control_thickness
        FractalControl.LENGTH -> Res.string.fractals_control_length
        FractalControl.DEPTH -> Res.string.fractals_control_depth
    },
)

@Composable
private fun ControlSlider(
    spec: ControlSpec,
    parameters: FractalParameters,
    onIntent: (FractalDetailIntent) -> Unit,
) {
    when (spec.control) {
        FractalControl.ANGLE -> LabeledSlider(
            label = stringResource(Res.string.fractals_control_angle),
            value = parameters.angleDegrees,
            valueLabel = stringResource(
                Res.string.fractals_control_angle_value,
                parameters.angleDegrees.roundToInt(),
            ),
            spec = spec,
            testTag = DetailTestTags.ANGLE_SLIDER,
            onValueChange = { onIntent(FractalDetailIntent.AngleChanged(it)) },
        )

        FractalControl.THICKNESS -> LabeledSlider(
            label = stringResource(Res.string.fractals_control_thickness),
            value = parameters.branchThicknessDp,
            valueLabel = stringResource(
                Res.string.fractals_control_thickness_value,
                formatOneDecimal(parameters.branchThicknessDp),
            ),
            spec = spec,
            testTag = DetailTestTags.THICKNESS_SLIDER,
            onValueChange = { onIntent(FractalDetailIntent.ThicknessChanged(it)) },
        )

        FractalControl.LENGTH -> LabeledSlider(
            label = stringResource(Res.string.fractals_control_length),
            value = parameters.lengthRatio,
            valueLabel = stringResource(
                Res.string.fractals_control_length_value,
                (parameters.lengthRatio * 100).roundToInt(),
            ),
            spec = spec,
            testTag = DetailTestTags.LENGTH_SLIDER,
            onValueChange = { onIntent(FractalDetailIntent.LengthRatioChanged(it)) },
        )

        FractalControl.DEPTH -> LabeledSlider(
            label = stringResource(Res.string.fractals_control_depth),
            value = parameters.recursionDepth.toFloat(),
            valueLabel = stringResource(
                Res.string.fractals_control_depth_value,
                parameters.recursionDepth,
            ),
            spec = spec,
            testTag = DetailTestTags.DEPTH_SLIDER,
            onValueChange = { onIntent(FractalDetailIntent.DepthChanged(it.roundToInt())) },
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    valueLabel: String,
    spec: ControlSpec,
    testTag: String,
    onValueChange: (Float) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            // Valor actual en una "píldora" monoespaciada con el color de acento.
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = spec.range,
            steps = spec.steps,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}

/**
 * Formatea con un decimal sin depender de `String.format` (no existe en código común).
 * Los recursos de Compose Multiplatform solo admiten `%s`/`%d`, así que el número llega
 * ya formateado.
 */
internal fun formatOneDecimal(value: Float): String {
    val tenths = (value * 10).roundToInt()
    return "${tenths / 10}.${kotlin.math.abs(tenths % 10)}"
}


/** Identificadores estables para tests de UI. */
internal object DetailTestTags {
    const val DESCRIPTION = "fractal_detail_description"
    const val FORMULA = "fractal_detail_formula"
    const val DESCRIPTION_TOGGLE = "fractal_detail_description_toggle"
    const val CANVAS = "fractal_detail_canvas"
    const val CONTROLS = "fractal_detail_controls"
    fun controlIcon(control: FractalControl) = "fractal_detail_control_icon_${control.name}"
    const val ANGLE_SLIDER = "fractal_detail_angle_slider"
    const val THICKNESS_SLIDER = "fractal_detail_thickness_slider"
    const val LENGTH_SLIDER = "fractal_detail_length_slider"
    const val DEPTH_SLIDER = "fractal_detail_depth_slider"
    const val ERROR = "fractal_detail_error"
}

@Preview
@Composable
private fun FractalDetailScreenPreview() {
    val generator = BinaryTreeGenerator()
    val params = generator.defaultParameters
    FractalExplorerTheme {
        FractalDetailScreen(
            state = FractalDetailState(
                isLoading = false,
                titleRes = Res.string.fractal_binary_tree_name,
                descriptionRes = Res.string.fractal_binary_tree_description,
                formulaRes = Res.string.fractal_binary_tree_formula,
                parameters = params,
                controls = generator.controls,
                segments = generator.generate(params),
            ),
            onIntent = {},
        )
    }
}
