package com.force.fractals.feature.fractals.presentation.detail

import app.cash.turbine.test
import com.force.fractals.resources.Res
import com.force.fractals.resources.*
import com.force.fractals.core.common.AppError
import com.force.fractals.core.common.Outcome
import com.force.fractals.feature.fractals.domain.geometry.BinaryTreeGenerator
import com.force.fractals.feature.fractals.domain.geometry.FractalGeneratorRegistry
import com.force.fractals.feature.fractals.domain.geometry.SierpinskiTriangleGenerator
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.feature.fractals.domain.model.FractalControl
import com.force.fractals.feature.fractals.domain.usecase.GetFractal
import com.force.fractals.testutil.MainDispatcherExtension
import com.force.fractals.testutil.TestDispatcherProvider
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class FractalDetailViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val getFractal = mockk<GetFractal>()
    private val treeGenerator = BinaryTreeGenerator()
    private val sierpinskiGenerator = SierpinskiTriangleGenerator()
    private val registry = FractalGeneratorRegistry(listOf(treeGenerator, sierpinskiGenerator))

    private val binaryTree = Fractal("binary-tree")
    private val sierpinski = Fractal("sierpinski-triangle")

    private fun viewModel(id: String = "binary-tree") =
        FractalDetailViewModel(
            id,
            getFractal,
            registry,
            TestDispatcherProvider(mainDispatcher.dispatcher),
        )

    @Test
    @DisplayName("al cargar expone título, descripción y segmentos (AC-3, AC-4)")
    fun loadsFractal() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)

        val vm = viewModel()

        vm.state.test {
            val state = awaitItem()
            assertEquals(false, state.isLoading)
            assertEquals(Res.string.fractal_binary_tree_name, state.titleRes)
            assertEquals(Res.string.fractal_binary_tree_description, state.descriptionRes)
            assertTrue(state.segments.isNotEmpty())
            assertEquals(
                listOf(
                    FractalControl.ANGLE,
                    FractalControl.THICKNESS,
                    FractalControl.LENGTH,
                    FractalControl.DEPTH,
                ),
                state.controls.map { it.control },
            )
            // Los parámetros iniciales son los defaults propios del árbol.
            assertEquals(treeGenerator.defaultParameters, state.parameters)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("Sierpinski expone sus propios controles (profundidad + grosor) y se dibuja")
    fun sierpinskiLoadsWithOwnControls() = runTest {
        coEvery { getFractal("sierpinski-triangle") } returns Outcome.Success(sierpinski)

        val vm = viewModel(id = "sierpinski-triangle")

        vm.state.test {
            val state = awaitItem()
            assertEquals(Res.string.fractal_sierpinski_triangle_name, state.titleRes)
            assertEquals(
                listOf(FractalControl.DEPTH, FractalControl.THICKNESS),
                state.controls.map { it.control },
            )
            // Defaults propios de Sierpinski, distintos de los del árbol.
            assertEquals(sierpinskiGenerator.defaultParameters, state.parameters)
            assertTrue(state.segments.isNotEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("la profundidad se limita al máximo propio de cada fractal (árbol 10, Sierpinski 7)")
    fun depthIsClampedPerFractal() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)
        coEvery { getFractal("sierpinski-triangle") } returns Outcome.Success(sierpinski)

        val treeVm = viewModel(id = "binary-tree")
        val sierpinskiVm = viewModel(id = "sierpinski-triangle")

        treeVm.onIntent(FractalDetailIntent.DepthChanged(10))
        sierpinskiVm.onIntent(FractalDetailIntent.DepthChanged(10))

        // El mismo valor pedido da resultados distintos: el árbol admite 10, Sierpinski se
        // recorta a su propio máximo (7).
        assertEquals(10, treeVm.state.value.parameters.recursionDepth)
        assertEquals(7, sierpinskiVm.state.value.parameters.recursionDepth)
    }

    @Test
    @DisplayName("cambiar la profundidad regenera el dibujo de Sierpinski (más segmentos)")
    fun depthUpdatesSierpinski() = runTest {
        coEvery { getFractal("sierpinski-triangle") } returns Outcome.Success(sierpinski)
        val vm = viewModel(id = "sierpinski-triangle")

        vm.state.test {
            val before = awaitItem()
            vm.onIntent(FractalDetailIntent.DepthChanged(before.parameters.recursionDepth + 1))
            assertEquals(before.parameters.recursionDepth + 1, awaitItem().parameters.recursionDepth)
            val regenerated = awaitItem()
            assertTrue(regenerated.segments.size > before.segments.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("id inexistente deja el estado en error (AC-8)")
    fun notFoundSetsError() = runTest {
        coEvery { getFractal("nope") } returns Outcome.Failure(AppError.NotFound)

        val vm = viewModel(id = "nope")

        vm.state.test {
            val state = awaitItem()
            assertEquals(Res.string.fractals_error_not_found, state.errorRes)
            assertTrue(state.segments.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("cambiar el ángulo actualiza el parámetro y regenera el dibujo (AC-5)")
    fun angleUpdatesState() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)
        val vm = viewModel()

        vm.state.test {
            val before = awaitItem()
            vm.onIntent(FractalDetailIntent.AngleChanged(45f))
            // Primero se publica el parámetro; después llega la geometría recalculada.
            assertEquals(45f, awaitItem().parameters.angleDegrees)
            val regenerated = awaitItem()
            assertEquals(45f, regenerated.parameters.angleDegrees)
            assertNotEquals(before.segments, regenerated.segments)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("cambiar el grosor actualiza el parámetro (AC-6)")
    fun thicknessUpdatesState() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)
        val vm = viewModel()

        vm.state.test {
            awaitItem()
            vm.onIntent(FractalDetailIntent.ThicknessChanged(10f))
            assertEquals(10f, awaitItem().parameters.branchThicknessDp)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("cambiar la longitud actualiza el ratio y regenera el dibujo (AC-7)")
    fun lengthUpdatesState() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)
        val vm = viewModel()

        vm.state.test {
            val before = awaitItem()
            vm.onIntent(FractalDetailIntent.LengthRatioChanged(0.55f))
            assertEquals(0.55f, awaitItem().parameters.lengthRatio)
            val regenerated = awaitItem()
            assertEquals(0.55f, regenerated.parameters.lengthRatio)
            assertNotEquals(before.segments, regenerated.segments)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("cambiar los niveles de recursión del árbol regenera sus ramas")
    fun treeDepthUpdatesState() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)
        val vm = viewModel()

        vm.state.test {
            val before = awaitItem()
            vm.onIntent(FractalDetailIntent.DepthChanged(before.parameters.recursionDepth + 1))
            assertEquals(before.parameters.recursionDepth + 1, awaitItem().parameters.recursionDepth)
            val regenerated = awaitItem()
            // Árbol binario completo: un nivel más duplica los segmentos (+1).
            assertEquals(before.segments.size * 2 + 1, regenerated.segments.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("la geometría se calcula en el dispatcher default, no en main")
    fun geometryIsComputedOffMain() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)
        // Dispatcher "default" estándar: no ejecuta nada hasta que avancemos el scheduler.
        val background = StandardTestDispatcher(mainDispatcher.dispatcher.scheduler)
        val vm = FractalDetailViewModel(
            "binary-tree",
            getFractal,
            registry,
            TestDispatcherProvider(mainDispatcher.dispatcher, default = background),
        )

        // Main no se bloquea: la geometría inicial aún no existe.
        assertTrue(vm.state.value.isLoading)
        advanceUntilIdle()
        assertTrue(vm.state.value.segments.isNotEmpty())

        val before = vm.state.value.segments
        vm.onIntent(FractalDetailIntent.AngleChanged(45f))

        // El slider ya refleja el nuevo valor, pero los segmentos siguen siendo los viejos
        // porque el recálculo está pendiente en el dispatcher de fondo.
        assertEquals(45f, vm.state.value.parameters.angleDegrees)
        assertEquals(before, vm.state.value.segments)

        advanceUntilIdle()
        assertNotEquals(before, vm.state.value.segments)
    }

    @Test
    @DisplayName("un cambio nuevo cancela el cálculo anterior: solo se publica el más reciente")
    fun staleGenerationIsCancelled() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)
        val background = StandardTestDispatcher(mainDispatcher.dispatcher.scheduler)
        val vm = FractalDetailViewModel(
            "binary-tree",
            getFractal,
            registry,
            TestDispatcherProvider(mainDispatcher.dispatcher, default = background),
        )
        advanceUntilIdle()

        // Dos cambios seguidos antes de que el fondo termine: solo debe sobrevivir el segundo.
        vm.onIntent(FractalDetailIntent.AngleChanged(20f))
        vm.onIntent(FractalDetailIntent.AngleChanged(50f))
        advanceUntilIdle()

        val expected = treeGenerator.generate(
            treeGenerator.withControl(treeGenerator.defaultParameters, FractalControl.ANGLE, 50f),
        )
        assertEquals(50f, vm.state.value.parameters.angleDegrees)
        assertEquals(expected, vm.state.value.segments)
    }

    @Test
    @DisplayName("cambiar el grosor no recalcula la geometría (solo afecta al dibujado)")
    fun thicknessDoesNotRegenerateGeometry() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)
        val vm = viewModel()

        vm.state.test {
            val before = awaitItem()
            vm.onIntent(FractalDetailIntent.ThicknessChanged(9f))
            val after = awaitItem()
            assertEquals(9f, after.parameters.branchThicknessDp)
            // Misma instancia: no se generó una lista nueva.
            assertTrue(before.segments === after.segments)
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("un valor fuera de rango se recorta al rango del propio fractal (RB-1)")
    fun coercesOutOfRange() = runTest {
        coEvery { getFractal("binary-tree") } returns Outcome.Success(binaryTree)
        val vm = viewModel()
        val maxAngle = treeGenerator.controls
            .first { it.control == FractalControl.ANGLE }.range.endInclusive

        vm.state.test {
            awaitItem()
            vm.onIntent(FractalDetailIntent.AngleChanged(500f))
            assertEquals(maxAngle, awaitItem().parameters.angleDegrees)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
