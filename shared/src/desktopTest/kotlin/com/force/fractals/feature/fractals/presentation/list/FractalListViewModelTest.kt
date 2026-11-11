package com.force.fractals.feature.fractals.presentation.list

import app.cash.turbine.test
import com.force.fractals.resources.Res
import com.force.fractals.resources.*
import com.force.fractals.core.common.AppError
import com.force.fractals.core.common.Outcome
import com.force.fractals.feature.fractals.domain.model.Fractal
import com.force.fractals.feature.fractals.domain.usecase.GetFractals
import com.force.fractals.testutil.MainDispatcherExtension
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class FractalListViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val getFractals = mockk<GetFractals>()

    private val catalog = listOf(
        Fractal("binary-tree"),
    )

    @Test
    @DisplayName("al cargar emite el catálogo con isLoading=false (AC-1)")
    fun loadsCatalog() = runTest {
        coEvery { getFractals() } returns Outcome.Success(catalog)

        val vm = FractalListViewModel(getFractals)

        vm.state.test {
            val loaded = awaitItem()
            assertEquals(false, loaded.isLoading)
            assertEquals(1, loaded.fractals.size)
            assertEquals("binary-tree", loaded.fractals.first().id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("ante fallo expone un errorRes legible")
    fun errorState() = runTest {
        coEvery { getFractals() } returns Outcome.Failure(AppError.Unknown("x"))

        val vm = FractalListViewModel(getFractals)

        vm.state.test {
            val state = awaitItem()
            assertEquals(false, state.isLoading)
            assertEquals(Res.string.fractals_error_unknown, state.errorRes)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @DisplayName("Open emite el Effect NavigateToDetail con el id (AC-2)")
    fun openEmitsNavigate() = runTest {
        coEvery { getFractals() } returns Outcome.Success(catalog)
        val vm = FractalListViewModel(getFractals)

        vm.effects.test {
            vm.onIntent(FractalListIntent.Open("binary-tree"))
            assertEquals(FractalListEffect.NavigateToDetail("binary-tree"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
