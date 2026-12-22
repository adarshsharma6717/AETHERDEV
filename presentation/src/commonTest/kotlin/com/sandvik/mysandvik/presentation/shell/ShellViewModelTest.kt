package com.sandvik.mysandvik.presentation.shell

import kotlin.test.Test
import kotlin.test.assertEquals

class ShellViewModelTest {

    @Test
    fun startsOnHomeTab() {
        val viewModel = ShellViewModel()

        assertEquals(AppTab.Home, viewModel.state.value.selectedTab)
    }

    @Test
    fun selectingATabMakesItTheActiveTab() {
        val viewModel = ShellViewModel()

        viewModel.onEvent(ShellEvent.TabSelected(AppTab.Fleet))

        assertEquals(AppTab.Fleet, viewModel.state.value.selectedTab)
    }

    @Test
    fun tabsAreOrderedHomeShopFleetMore() {
        assertEquals(
            listOf(AppTab.Home, AppTab.Shop, AppTab.Fleet, AppTab.More),
            AppTab.entries,
        )
    }
}
