package com.force.fractals.core.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import com.force.fractals.feature.fractals.plugin.FractalPlugins
import com.force.fractals.core.ui.theme.FractalNeonTheme
import com.force.fractals.feature.fractals.presentation.navigation.FractalDetailRoute
import com.force.fractals.feature.fractals.presentation.navigation.FractalListRoute
import com.force.fractals.feature.fractals.presentation.navigation.fractalsGraph
import com.force.fractals.resources.Res
import com.force.fractals.resources.app_title
import com.force.fractals.resources.fractals_detail_back_cd
import org.jetbrains.compose.resources.stringResource

/**
 * NavHost raíz de la app. Compone los grafos de cada feature. El NavController vive aquí;
 * las features exponen grafos (`fractalsGraph`), no crean su propio controller
 * (ver skill `navigation-compose`).
 *
 * La top bar con el título de la app vive **fuera** del NavHost, así que se mantiene al pasar
 * de la lista al detalle; en el detalle muestra además el botón de volver y el nombre del fractal como título.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val currentEntry = navController.currentBackStackEntryAsState().value
    // En el detalle, el título de la barra pasa a ser el nombre del fractal abierto.
    val detailId = currentEntry
        ?.takeIf { it.destination.hasRoute<FractalDetailRoute>() }
        ?.toRoute<FractalDetailRoute>()
        ?.id
    val canGoBack = detailId != null
    val titleRes = detailId?.let { FractalPlugins.nameRes(it) } ?: Res.string.app_title

    FractalNeonTheme {
        Scaffold(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = stringResource(titleRes),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        },
                        navigationIcon = {
                            if (canGoBack) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier.testTag(AppTestTags.BACK),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(Res.string.fractals_detail_back_cd),
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            titleContentColor = MaterialTheme.colorScheme.primary,
                            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier.testTag(AppTestTags.TOP_BAR),
                    )
                    HorizontalDivider(
                        modifier = Modifier,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = FractalListRoute,
                modifier = Modifier.padding(innerPadding),
            ) {
                fractalsGraph(
                    onFractalClick = { id -> navController.navigate(FractalDetailRoute(id)) },
                )
            }
        }
    }
}

/** Identificadores estables para tests de UI de la top bar global. */
object AppTestTags {
    const val TOP_BAR = "app_top_bar"
    const val BACK = "app_back"
}
