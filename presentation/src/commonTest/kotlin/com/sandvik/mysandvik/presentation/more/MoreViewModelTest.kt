package com.sandvik.mysandvik.presentation.more

import com.sandvik.mysandvik.domain.auth.User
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MoreViewModelTest {
    private val world = CartWorld()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun myAccountShowsTheProfileAndTheSelectedAccount() = runTest {
        world.users.save(User("u1", "anna.berg@southdeep.co.za", "Anna Berg"))
        val account = world.selectAccount(0)
        val viewModel = world.moreViewModel()

        viewModel.onEvent(MoreEvent.OpenMyAccount)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(MoreStep.MyAccount, state.step)
        assertEquals("Anna Berg", state.user?.name)
        assertEquals(account.name, state.account?.name)
    }

    @Test
    fun signingOutClearsTheProfile() = runTest {
        world.users.save(User("u1", "anna.berg@southdeep.co.za", "Anna Berg"))
        val viewModel = world.moreViewModel()
        advanceUntilIdle()

        world.users.clear()
        advanceUntilIdle()

        assertNull(viewModel.state.value.user)
    }

    @Test
    fun theConnectivityToggleSwitchesTheAppOfflineAndBack() = runTest {
        val viewModel = world.moreViewModel()
        advanceUntilIdle()

        viewModel.onEvent(MoreEvent.SetOnline(false))
        advanceUntilIdle()
        assertEquals(false, viewModel.state.value.isOnline)

        viewModel.onEvent(MoreEvent.SetOnline(true))
        advanceUntilIdle()
        assertEquals(true, viewModel.state.value.isOnline)
    }

    @Test
    fun theMenuCountsUnreadNotifications() = runTest {
        val viewModel = world.moreViewModel()
        advanceUntilIdle()
        val unread = world.notifications.notifications.value.count { !it.isRead }
        assertEquals(unread, viewModel.state.value.unreadNotifications)
        assertTrue(unread > 0)

        world.notifications.markAllRead()
        advanceUntilIdle()
        assertEquals(0, viewModel.state.value.unreadNotifications)
    }

    @Test
    fun faceIdAndPushNotificationsStartOnAndCanBeSwitchedOff() {
        val viewModel = world.moreViewModel()
        assertEquals(true, viewModel.state.value.faceIdEnabled)
        assertEquals(true, viewModel.state.value.pushEnabled)

        viewModel.onEvent(MoreEvent.SetFaceId(false))
        viewModel.onEvent(MoreEvent.SetPush(false))

        assertEquals(false, viewModel.state.value.faceIdEnabled)
        assertEquals(false, viewModel.state.value.pushEnabled)
    }

    @Test
    fun backReturnsToTheMenu() {
        val viewModel = world.moreViewModel()
        viewModel.onEvent(MoreEvent.OpenPendingOrders)

        viewModel.onEvent(MoreEvent.Back)

        assertEquals(MoreStep.Menu, viewModel.state.value.step)
    }
}
