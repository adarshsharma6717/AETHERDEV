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
        assertTrue(state.results.machines.all { it.type.contains("drill", ignoreCase = true) })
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

        search(viewModel, "DL432i")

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

    @Test
    fun startsWithRecentSearchesAndClearRemovesThem() {
        val viewModel = world.searchViewModel()
        assertEquals(
            listOf("DB120 maintenance kit", "BG01086468", "SR123456", "Hydraulic filter 10 \u00b5m"),
            viewModel.state.value.recentSearches,
        )

        viewModel.onEvent(SearchEvent.ClearRecent)

        assertTrue(viewModel.state.value.recentSearches.isEmpty())
    }

    @Test
    fun runningASearchRemembersItAtTheTopOfRecents() = runTest {
        world.selectAccount(0)
        val viewModel = world.searchViewModel()

        search(viewModel, "drill")
        viewModel.onEvent(SearchEvent.Submit)

        assertEquals("drill", viewModel.state.value.recentSearches.first())
        assertEquals(5, viewModel.state.value.recentSearches.size)
    }

    @Test
    fun theTypeFilterNarrowsVisibleResults() = runTest {
        world.selectAccount(0)
        val viewModel = world.searchViewModel()
        search(viewModel, "drill")

        viewModel.onEvent(SearchEvent.SetFilter(SearchFilter.Machines))

        val visible = viewModel.state.value.visibleResults
        assertTrue(visible.machines.isNotEmpty())
        assertTrue(visible.products.isEmpty() && visible.parts.isEmpty() && visible.manuals.isEmpty())
    }
}
