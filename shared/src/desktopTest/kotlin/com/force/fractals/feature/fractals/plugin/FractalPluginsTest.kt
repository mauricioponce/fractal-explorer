package com.force.fractals.feature.fractals.plugin

import com.force.fractals.feature.fractals.data.datasource.InMemoryFractalCatalogDataSource
import com.force.fractals.feature.fractals.domain.geometry.FractalGeneratorRegistry
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class FractalPluginsTest {

    private val plugins = FractalPlugins.all

    @Test
    @DisplayName("los ids de los plugins son únicos y están en kebab-case")
    fun idsAreUniqueKebabCase() {
        assertEquals(plugins.size, plugins.map { it.id }.toSet().size)
        assertTrue(plugins.all { it.id.matches(Regex("[a-z]+(-[a-z]+)*")) })
    }

    @Test
    @DisplayName("el catálogo se deriva de los plugins, en el mismo orden")
    fun catalogFollowsPlugins() {
        val catalog = InMemoryFractalCatalogDataSource(plugins.map { it.generator }).fractals()
        assertEquals(plugins.map { it.id }, catalog.map { it.id })
    }

    @Test
    @DisplayName("cada plugin resuelve su generador y sus textos por id")
    fun everyPluginResolves() {
        val registry = FractalGeneratorRegistry(plugins.map { it.generator })
        plugins.forEach {
            assertEquals(it.generator, registry.forId(it.id))
            assertEquals(it.nameRes, FractalPlugins.nameRes(it.id))
            assertEquals(it.descriptionRes, FractalPlugins.descriptionRes(it.id))
            assertEquals(it.formulaRes, FractalPlugins.formulaRes(it.id))
        }
    }

    @Test
    @DisplayName("el catálogo incluye los ocho fractales actuales")
    fun containsKnownFractals() {
        assertEquals(
            listOf(
                "binary-tree", "sierpinski-triangle", "sierpinski-carpet", "barnsley-fern", "koch-curve",
                "julia-set", "mandelbrot-set", "weierstrass-function",
            ),
            plugins.map { it.id },
        )
    }
}
