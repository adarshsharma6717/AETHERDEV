package com.sandvik.mysandvik.presentation.shell

import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.cart.CartWorld
import com.sandvik.mysandvik.presentation.search.SearchTarget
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

@OptIn(ExperimentalCoroutinesApi::class)
class ShellViewModelTest {
    private val world = CartWorld()
    private val languages = world.languages

    private fun shellViewModel() = world.shellViewModel()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun followsTheSelectedLanguage() = runTest {
        val viewModel = shellViewModel()

        languages.select(Language.German)
        advanceUntilIdle()

        assertEquals(Language.German, viewModel.state.value.language)
    }

    @Test
    fun startsOnHomeTab() {
        val viewModel = shellViewModel()

        assertEquals(AppTab.Home, viewModel.state.value.selectedTab)
    }

    @Test
    fun selectingATabMakesItTheActiveTab() {
        val viewModel = shellViewModel()

        viewModel.onEvent(ShellEvent.TabSelected(AppTab.Fleet))

        assertEquals(AppTab.Fleet, viewModel.state.value.selectedTab)
    }

    @Test
    fun opensAndClosesNotifications() {
        val viewModel = shellViewModel()

        viewModel.onEvent(ShellEvent.OpenNotifications)
        assertEquals(true, viewModel.state.value.notificationsOpen)

        viewModel.onEvent(ShellEvent.CloseNotifications)
        assertEquals(false, viewModel.state.value.notificationsOpen)
    }

    @Test
    fun openingAProductResultClosesSearchAndShowsTheShop() {
        val viewModel = shellViewModel()
        viewModel.onEvent(ShellEvent.OpenSearch)

        viewModel.onEvent(ShellEvent.OpenSearchResult(SearchTarget.Product("p1")))

        assertEquals(false, viewModel.state.value.searchOpen)
        assertEquals(AppTab.Shop, viewModel.state.value.selectedTab)
    }

    @Test
    fun openingAFleetResultClosesSearchAndShowsMyFleet() {
        val viewModel = shellViewModel()
        viewModel.onEvent(ShellEvent.OpenSearch)

        viewModel.onEvent(ShellEvent.OpenSearchResult(SearchTarget.Machine("m1")))

        assertEquals(false, viewModel.state.value.searchOpen)
        assertEquals(AppTab.Fleet, viewModel.state.value.selectedTab)
    }

    @Test
    fun tabsAreOrderedHomeShopFleetMore() {
        assertEquals(
            listOf(AppTab.Home, AppTab.Shop, AppTab.Fleet, AppTab.More),
            AppTab.entries,
        )
    }

    @Test
    fun selectingATabClosesOpenOverlays() {
        val viewModel = shellViewModel()
        viewModel.onEvent(ShellEvent.OpenNotifications)
        viewModel.onEvent(ShellEvent.OpenCart)
        viewModel.onEvent(ShellEvent.OpenSearch)

        viewModel.onEvent(ShellEvent.TabSelected(AppTab.More))

        val state = viewModel.state.value
        assertEquals(AppTab.More, state.selectedTab)
        assertEquals(false, state.notificationsOpen || state.cartOpen || state.searchOpen)
    }
}
