package com.sandvik.mysandvik.presentation.shell

import com.sandvik.mysandvik.data.mock.language.InMemoryLanguageRepository
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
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
    private val languages = InMemoryLanguageRepository()

    private fun shellViewModel() = ShellViewModel(ObserveLanguageUseCase(languages))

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
    fun tabsAreOrderedHomeShopFleetMore() {
        assertEquals(
            listOf(AppTab.Home, AppTab.Shop, AppTab.Fleet, AppTab.More),
            AppTab.entries,
        )
    }
}
