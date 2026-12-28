package com.sandvik.mysandvik.presentation.notifications

import com.sandvik.mysandvik.data.mock.notifications.InMemoryNotificationRepository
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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun listsNotificationsWithUnreadAndReadStates() = runTest {
        val viewModel = notificationsViewModel()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(5, state.notifications.size)
        assertEquals(3, state.unreadCount)
        assertEquals(listOf(false, false, false, true, true), state.notifications.map { it.isRead })
    }

    @Test
    fun markingOneAsReadUpdatesTheList() = runTest {
        val viewModel = notificationsViewModel()
        advanceUntilIdle()
        val target = viewModel.state.value.notifications.first()

        viewModel.onEvent(NotificationsEvent.MarkRead(target.id))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.notifications.first { it.id == target.id }.isRead)
        assertEquals(2, state.unreadCount)
    }

    @Test
    fun markingAllAsReadClearsTheUnreadCount() = runTest {
        val viewModel = notificationsViewModel()
        advanceUntilIdle()

        viewModel.onEvent(NotificationsEvent.MarkAllRead)
        advanceUntilIdle()

        assertEquals(0, viewModel.state.value.unreadCount)
        assertTrue(viewModel.state.value.notifications.all { it.isRead })
    }

    @Test
    fun anotherFeatureCanPublishANotificationThatShowsFirstAsUnread() = runTest {
        val repository = InMemoryNotificationRepository()
        val viewModel = notificationsViewModel(repository)
        advanceUntilIdle()

        repository.publish("Pending Orders sent", "2 Pending Orders were sent.")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(6, state.notifications.size)
        assertEquals("Pending Orders sent", state.notifications.first().title)
        assertFalse(state.notifications.first().isRead)
        assertEquals(4, state.unreadCount)
    }

    @Test
    fun groupsNotificationsByDay() = runTest {
        val viewModel = notificationsViewModel()
        advanceUntilIdle()

        val sections = viewModel.state.value.sections
        assertEquals(
            listOf(NotificationDay.Today, NotificationDay.Yesterday, NotificationDay.Earlier),
            sections.map { it.day },
        )
        assertEquals(listOf(2, 2, 1), sections.map { it.items.size })
    }

    @Test
    fun theUnreadFilterOnlyShowsUnreadAndEmptiesAsTheyAreRead() = runTest {
        val viewModel = notificationsViewModel()
        advanceUntilIdle()

        viewModel.onEvent(NotificationsEvent.SetFilter(NotificationFilter.Unread))
        advanceUntilIdle()
        assertEquals(listOf(2, 1), viewModel.state.value.sections.map { it.items.size })
        assertTrue(viewModel.state.value.sections.flatMap { it.items }.none { it.isRead })

        viewModel.onEvent(NotificationsEvent.MarkAllRead)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.sections.isEmpty())
    }
}
