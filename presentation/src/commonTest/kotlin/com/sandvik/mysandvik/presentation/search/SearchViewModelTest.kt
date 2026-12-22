package com.sandvik.mysandvik.presentation.search

import com.sandvik.mysandvik.presentation.cart.CartWorld
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val world = CartWorld()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun kotlinx.coroutines.test.TestScope.search(viewModel: SearchViewModel, query: String) {
        viewModel.onEvent(SearchEvent.QueryChanged(query))
        advanceUntilIdle()
    }

    @Test
    fun groupsResultsByType() = runTest {
        world.selectAccount(0)
        val viewModel = world.searchViewModel()

        search(viewModel, "drill")

        val state = viewModel.state.value
        assertTrue(state.showsResults)
        assertTrue(state.results.products.isNotEmpty(), "products")
        assertTrue(state.results.machines.isNotEmpty(), "machines")
        assertTrue(state.results.machines.all { it.name.contains("drill", ignoreCase = true) })
    }

    @Test
    fun findsPartsAndManualsOfTheSelectedAccountsMachines() = runTest {
        world.selectAccount(0)
        val viewModel = world.searchViewModel()
        val everything = world.searchViewModel()
        search(everything, "e")
        val part = everything.state.value.results.parts.first()
        val manual = everything.state.value.results.manuals.first()

        search(viewModel, part.partNumber)
        assertTrue(viewModel.state.value.results.parts.any { it.id == part.id })

        search(viewModel, manual.title)
        assertTrue(viewModel.state.value.results.manuals.any { it.id == manual.id })
    }

    @Test
    fun machinesOfOtherAccountsAreNotFound() = runTest {
        world.selectAccount(0)
        val viewModel = world.searchViewModel()

        search(viewModel, "Loader 7")

        assertTrue(viewModel.state.value.results.machines.isEmpty())
    }

    @Test
    fun showsTheEmptyStateWhenNothingMatches() = runTest {
        world.selectAccount(0)
        val viewModel = world.searchViewModel()

        search(viewModel, "zzzzzz")

        val state = viewModel.state.value
        assertTrue(state.showsEmptyState)
        assertEquals(false, state.showsResults)
    }

    @Test
    fun aBlankQueryShowsNeitherResultsNorTheEmptyState() = runTest {
        world.selectAccount(0)
        val viewModel = world.searchViewModel()
        search(viewModel, "drill")

        search(viewModel, "  ")

        val state = viewModel.state.value
        assertEquals(false, state.showsResults)
        assertEquals(false, state.showsEmptyState)
        assertTrue(state.results.isEmpty)
    }

    @Test
    fun aSlowSearchCannotOverwriteALaterOne() = runTest {
        world.selectAccount(0)
        val viewModel = world.searchViewModel()

        viewModel.onEvent(SearchEvent.QueryChanged("drill"))
        viewModel.onEvent(SearchEvent.QueryChanged("zzzzzz"))
        advanceUntilIdle()

        assertTrue(viewModel.state.value.showsEmptyState)
    }
}
