package com.sandvik.mysandvik.data.mock.notifications

import com.sandvik.mysandvik.domain.notifications.Notification
import com.sandvik.mysandvik.domain.notifications.NotificationPublisher
import com.sandvik.mysandvik.domain.notifications.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Seed content is invented: the Figma notification frames (N1, N1b) could not be read. */
class InMemoryNotificationRepository : NotificationRepository, NotificationPublisher {
    private val items = MutableStateFlow(SEED)
    private var nextId = SEED.size + 1

    override val notifications: StateFlow<List<Notification>> = items.asStateFlow()

    override suspend fun markRead(id: String) {
        items.update { list -> list.map { if (it.id == id) it.copy(isRead = true) else it } }
    }

    override suspend fun markAllRead() {
        items.update { list -> list.map { it.copy(isRead = true) } }
    }

    override suspend fun publish(title: String, message: String) {
        val notification = Notification("n${nextId++}", title, message, ageMinutes = 0, isRead = false)
        items.update { listOf(notification) + it }
    }

    private companion object {
        val SEED = listOf(
            Notification("n1", "Order 4500229871 shipped", "Your order has left the warehouse and is on its way.", 12, false),
            Notification("n2", "Quote Request Q-2026-0412 updated", "Your quote request is awaiting approval.", 120, false),
            Notification("n3", "Service due soon", "DB120 drill rig 14 is due for service in 7 days.", 1_440, false),
            Notification("n4", "Price list updated", "The 2027 price list is now available for your account.", 4_320, true),
            Notification("n5", "Welcome to My Sandvik", "Order parts, track your fleet and read manuals, even offline.", 7_200, true),
        )
    }
}
