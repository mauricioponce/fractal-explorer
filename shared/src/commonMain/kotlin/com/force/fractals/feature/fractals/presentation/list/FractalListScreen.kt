package com.force.fractals.feature.fractals.presentation.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import com.force.fractals.feature.fractals.presentation.detail.FractalCanvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.force.fractals.resources.Res
import com.force.fractals.resources.*
import com.force.fractals.core.ui.theme.FractalExplorerTheme
import com.force.fractals.core.ui.theme.FractalNeonTheme
import com.force.fractals.feature.fractals.presentation.model.FractalUi

/** Pantalla de lista: stateless, recibe `state` + `onIntent` (skill `compose-ui`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FractalListScreen(
    state: FractalListState,
    onIntent: (FractalListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    FractalNeonTheme {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(innerPadding))
            state.errorRes != null -> MessageState(
                text = stringResource(state.errorRes),
                modifier = Modifier.padding(innerPadding),
            )

            state.isEmpty -> MessageState(
                text = stringResource(Res.string.fractals_empty),
                modifier = Modifier.padding(innerPadding),
            )

            else -> FractalList(
                fractals = state.fractals,
                onOpen = { id -> onIntent(FractalListIntent.Open(id)) },
                contentPadding = innerPadding,
            )
        }
    }
    }
}

@Composable
private fun FractalList(
    fractals: List<FractalUi>,
    onOpen: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag(TestTags.LIST),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "gallery_title") { GalleryHeader(count = fractals.size) }
        items(fractals, key = { it.id }) { fractal ->
            FractalCard(fractal = fractal, onOpen = { onOpen(fractal.id) })
        }
    }
}

@Composable
private fun GalleryHeader(count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(Res.string.fractals_list_gallery_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/**
 * Tarjeta de galería: miniatura del fractal, nombre y descripción breve. Toda la tarjeta es
 * el objetivo táctil.
 */
@Composable
private fun FractalCard(fractal: FractalUi, onOpen: () -> Unit) {
    val name = stringResource(fractal.nameRes)
    val openCd = stringResource(Res.string.fractals_list_item_icon_cd, name)
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(TestTags.item(fractal.id))
            .semantics { contentDescription = openCd },
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                ) {
                    FractalCanvas(
                        segments = fractal.previewSegments,
                        baseThicknessDp = 1f,
                        modifier = Modifier.fillMaxSize().padding(6.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    fractal.descriptionRes?.let {
                        Text(
                            text = stringResource(it),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun MessageState(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text)
    }
}

/** Identificadores estables para tests de UI / E2E (skills `compose-ui`, `e2e-maestro`). */
internal object TestTags {
    const val LIST = "fractals_list"
    fun item(id: String): String = "fractals_item_$id"
}

@Preview
@Composable
private fun FractalListScreenPreview() {
    FractalExplorerTheme {
        FractalListScreen(
            state = FractalListState(
                isLoading = false,
                fractals = listOf(FractalUi("binary-tree", Res.string.fractal_binary_tree_name)),
            ),
            onIntent = {},
        )
    }
}
