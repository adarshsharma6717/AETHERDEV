package com.sandvik.mysandvik.presentation.home

import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.language.InMemoryLanguageRepository
import com.sandvik.mysandvik.data.mock.notifications.InMemoryNotificationRepository
import com.sandvik.mysandvik.domain.language.Language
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
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun showsTheSummaryOfTheCurrentAccount() = runTest {
        val accounts = InMemoryAccountRepository()
        val viewModel = homeViewModel(accounts)
        advanceUntilIdle()
        assertNull(viewModel.state.value.account)

        accounts.select(accounts.accountsForCurrentUser().first())
        advanceUntilIdle()

        assertEquals("South Deep Gold Mine", viewModel.state.value.account?.name)
        assertNotNull(viewModel.state.value.summary)
    }

    @Test
    fun switchingAccountChangesTheDataShownOnHome() = runTest {
        val accounts = InMemoryAccountRepository()
        val viewModel = homeViewModel(accounts)
        accounts.select(accounts.accountsForCurrentUser().first())
        advanceUntilIdle()
        val southDeep = viewModel.state.value.summary

        viewModel.onEvent(HomeEvent.OpenAccountSheet)
        advanceUntilIdle()
        viewModel.onEvent(HomeEvent.AccountSelected("mponeng"))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals("Mponeng Operations", state.account?.name)
        assertNotEquals(southDeep, state.summary)
        assertEquals(HomeSheet.None, state.sheet)
    }

    @Test
    fun accountSheetListsAccountsAndFiltersBySearch() = runTest {
        val accounts = InMemoryAccountRepository()
        val viewModel = homeViewModel(accounts)
        accounts.select(accounts.accountsForCurrentUser().first())

        viewModel.onEvent(HomeEvent.OpenAccountSheet)
        advanceUntilIdle()
        assertEquals(HomeSheet.Account, viewModel.state.value.sheet)
        assertEquals(2, viewModel.state.value.visibleAccounts.size)

        viewModel.onEvent(HomeEvent.AccountQueryChanged("mpon"))
        assertEquals(listOf("Mponeng Operations"), viewModel.state.value.visibleAccounts.map { it.name })
    }

    @Test
    fun switchingLanguageUpdatesTheLanguageImmediately() = runTest {
        val languages = InMemoryLanguageRepository()
        val viewModel = homeViewModel(languages = languages)
        advanceUntilIdle()
        assertEquals(Language.English, viewModel.state.value.language)

        viewModel.onEvent(HomeEvent.OpenLanguageSheet)
        assertEquals(HomeSheet.Language, viewModel.state.value.sheet)
        viewModel.onEvent(HomeEvent.LanguageSelected(Language.French))
        advanceUntilIdle()

        assertEquals(Language.French, viewModel.state.value.language)
        assertEquals(Language.French, languages.current.value)
        assertEquals(HomeSheet.None, viewModel.state.value.sheet)
    }

    @Test
    fun dismissingASheetClosesIt() = runTest {
        val viewModel = homeViewModel()
        viewModel.onEvent(HomeEvent.OpenLanguageSheet)

        viewModel.onEvent(HomeEvent.DismissSheet)

        assertEquals(HomeSheet.None, viewModel.state.value.sheet)
    }

    @Test
    fun bellBadgeFollowsUnreadNotifications() = runTest {
        val notifications = InMemoryNotificationRepository()
        val viewModel = homeViewModel(notifications = notifications)
        advanceUntilIdle()
        assertEquals(3, viewModel.state.value.unreadNotifications)

        notifications.markAllRead()
        advanceUntilIdle()

        assertEquals(0, viewModel.state.value.unreadNotifications)
    }
}
