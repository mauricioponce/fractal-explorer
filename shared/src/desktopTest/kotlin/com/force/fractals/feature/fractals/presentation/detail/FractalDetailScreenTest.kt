package com.force.fractals.feature.fractals.presentation.detail

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import com.force.fractals.resources.Res
import com.force.fractals.resources.*
import com.force.fractals.core.ui.theme.FractalExplorerTheme
import com.force.fractals.feature.fractals.domain.geometry.BinaryTreeGenerator
import com.force.fractals.feature.fractals.domain.geometry.SierpinskiTriangleGenerator
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Screen test del detalle: cubre el estado con contenido (descripción, canvas,
 * controles) y una interacción de slider que emite el Intent correcto.
 */
@OptIn(ExperimentalTestApi::class)
class FractalDetailScreenTest {


    private val tree = BinaryTreeGenerator()
    private val sierpinski = SierpinskiTriangleGenerator()

    // Cada fractal aporta sus propios controles y defaults; el test no fija ningún rango.
    private fun contentState() = FractalDetailState(
        isLoading = false,
        titleRes = Res.string.fractal_binary_tree_name,
        descriptionRes = Res.string.fractal_binary_tree_description,
        parameters = tree.defaultParameters,
        controls = tree.controls,
        segments = tree.generate(tree.defaultParameters),
    )

    private fun sierpinskiState() = FractalDetailState(
        isLoading = false,
        titleRes = Res.string.fractal_sierpinski_triangle_name,
        descriptionRes = Res.string.fractal_sierpinski_triangle_description,
        formulaRes = Res.string.fractal_sierpinski_triangle_formula,
        parameters = sierpinski.defaultParameters,
        controls = sierpinski.controls,
        segments = sierpinski.generate(sierpinski.defaultParameters),
    )

    @Test
    fun showsDescriptionAndCanvas() = runComposeUiTest {
        setContent {
            FractalExplorerTheme {
                FractalDetailScreen(state = contentState(), onIntent = {})
            }
        }

        onNodeWithTag(DetailTestTags.DESCRIPTION).assertIsDisplayed()
        onNodeWithTag(DetailTestTags.CANVAS).assertIsDisplayed()
        onNodeWithTag(DetailTestTags.CONTROLS).assertIsDisplayed()
    }

    @Test
    fun sierpinski_showsFormula() = runComposeUiTest {
        setContent {
            FractalExplorerTheme {
                FractalDetailScreen(state = sierpinskiState(), onIntent = {})
            }
        }

        onNodeWithTag(DetailTestTags.FORMULA).assertIsDisplayed()
        onNodeWithText("D = log(3) / log(2) ≈ 1.58496", substring = true).assertIsDisplayed()
    }

    @Test
    fun binaryTree_showsAngleThicknessLengthAndDepthSliders() = runComposeUiTest {
        setContent {
            FractalExplorerTheme {
                FractalDetailScreen(state = contentState(), onIntent = {})
            }
        }

        onNodeWithTag(DetailTestTags.ANGLE_SLIDER).assertIsDisplayed()
        onNodeWithTag(DetailTestTags.THICKNESS_SLIDER).assertIsDisplayed()
        onNodeWithTag(DetailTestTags.LENGTH_SLIDER).assertIsDisplayed()
        onNodeWithTag(DetailTestTags.DEPTH_SLIDER).assertIsDisplayed()
    }

    @Test
    fun sierpinski_showsDepthAndThicknessOnly() = runComposeUiTest {
        setContent {
            FractalExplorerTheme {
                FractalDetailScreen(state = sierpinskiState(), onIntent = {})
            }
        }

        onNodeWithTag(DetailTestTags.DEPTH_SLIDER).assertIsDisplayed()
        onNodeWithTag(DetailTestTags.THICKNESS_SLIDER).assertIsDisplayed()
        onNodeWithTag(DetailTestTags.ANGLE_SLIDER).assertDoesNotExist()
        onNodeWithTag(DetailTestTags.LENGTH_SLIDER).assertDoesNotExist()
    }




    @Test
    fun showsError_whenStateHasError() = runComposeUiTest {
        setContent {
            FractalExplorerTheme {
                FractalDetailScreen(
                    state = FractalDetailState(isLoading = false, errorRes = Res.string.fractals_error_not_found),
                    onIntent = {},
                )
            }
        }

        onNodeWithTag(DetailTestTags.ERROR).assertIsDisplayed()
    }

    @Test
    fun valueLabels_areFormatted() = runComposeUiTest {
        setContent {
            FractalExplorerTheme {
                FractalDetailScreen(state = contentState(), onIntent = {})
            }
        }
        // Árbol por defecto: grosor 6 dp, longitud 70 %, ángulo 28°, profundidad 8.
        onNodeWithText("6.0 dp").assertIsDisplayed()
        onNodeWithText("70 %").assertIsDisplayed()
        onNodeWithText("28°").assertIsDisplayed()
    }

    @Test
    fun movingAngleSlider_emitsAngleChangedIntent() = runComposeUiTest {
        val intents = mutableListOf<FractalDetailIntent>()
        setContent {
            FractalExplorerTheme {
                FractalDetailScreen(
                    state = contentState(),
                    onIntent = { intents.add(it) },
                )
            }
        }

        // Ajustar el slider de ángulo mediante su acción semántica de "set progress".
        onNodeWithTag(DetailTestTags.ANGLE_SLIDER)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(50f) }

        assertTrue(intents.any { it is FractalDetailIntent.AngleChanged })
    }
}
