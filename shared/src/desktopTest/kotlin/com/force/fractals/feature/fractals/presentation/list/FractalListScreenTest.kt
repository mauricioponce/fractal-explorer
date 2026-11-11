package com.force.fractals.feature.fractals.presentation.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.force.fractals.resources.Res
import com.force.fractals.resources.*
import com.force.fractals.core.ui.theme.FractalExplorerTheme
import com.force.fractals.feature.fractals.presentation.model.FractalUi
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Screen test de la lista: composable stateless con State fijo y onIntent espía (lambda),
 * sin ViewModel real ni MockK (skill `compose-ui-testing`).
 */
@OptIn(ExperimentalTestApi::class)
class FractalListScreenTest {


    private val binaryTree = FractalUi("binary-tree", Res.string.fractal_binary_tree_name)

    @Test
    fun showsItems_whenStateHasData() = runComposeUiTest {
        setContent {
            FractalExplorerTheme {
                FractalListScreen(
                    state = FractalListState(isLoading = false, fractals = listOf(binaryTree)),
                    onIntent = {},
                )
            }
        }

        onNodeWithTag(TestTags.LIST).assertIsDisplayed()
        onNodeWithTag(TestTags.item("binary-tree")).assertIsDisplayed()
    }

    @Test
    fun click_onItem_emitsOpenIntent() = runComposeUiTest {
        val intents = mutableListOf<FractalListIntent>()
        setContent {
            FractalExplorerTheme {
                FractalListScreen(
                    state = FractalListState(isLoading = false, fractals = listOf(binaryTree)),
                    onIntent = { intents.add(it) },
                )
            }
        }

        onNodeWithTag(TestTags.item("binary-tree")).performClick()

        assertEquals(FractalListIntent.Open("binary-tree"), intents.single())
    }
}
