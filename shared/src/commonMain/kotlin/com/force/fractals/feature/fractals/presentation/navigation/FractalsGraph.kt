package com.force.fractals.feature.fractals.presentation.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.force.fractals.feature.fractals.presentation.detail.FractalDetailScreen
import com.force.fractals.feature.fractals.presentation.detail.FractalDetailViewModel
import com.force.fractals.feature.fractals.presentation.list.FractalListEffect
import com.force.fractals.feature.fractals.presentation.list.FractalListScreen
import com.force.fractals.feature.fractals.presentation.list.FractalListViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Grafo de navegación de la feature `fractals`. Se compone en `core/navigation`; la feature
 * expone esta extensión pero NO crea su propio NavController (skill `navigation-compose`).
 *
 * @param onFractalClick navegación hacia el detalle, disparada por el Effect de la lista.
 */
fun NavGraphBuilder.fractalsGraph(
    onFractalClick: (String) -> Unit,
) {
    composable<FractalListRoute> {
        val viewModel: FractalListViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        // La navegación se dispara desde el Effect de MVI, no desde el composable.
        LaunchedEffect(viewModel) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is FractalListEffect.NavigateToDetail -> onFractalClick(effect.id)
                }
            }
        }

        FractalListScreen(
            state = state,
            onIntent = viewModel::onIntent,
        )
    }

    composable<FractalDetailRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<FractalDetailRoute>()
        val viewModel: FractalDetailViewModel = koinViewModel { parametersOf(route.id) }
        val state by viewModel.state.collectAsStateWithLifecycle()

        FractalDetailScreen(
            state = state,
            onIntent = viewModel::onIntent,
        )
    }
}
