package com.sandvik.mysandvik.data.mock.notifications

import com.sandvik.mysandvik.domain.notifications.Notification
import com.sandvik.mysandvik.domain.notifications.NotificationKind
import com.sandvik.mysandvik.domain.notifications.NotificationPublisher
import com.sandvik.mysandvik.domain.notifications.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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
            Notification("n1", "Order shipped", "Order 4500229871 is on its way. ETA 28 Nov 2026.", 120, false, NotificationKind.OrderShipped, "10:24"),
            Notification("n2", "Quotation approved", "Q-2026-0412 (5 lines) is approved. Convert it to an order before 15 Dec.", 300, false, NotificationKind.Quotation, "08:10"),
            Notification("n3", "Maintenance due soon", "SR123456 \u00b7 DB120: 1800 h service due in ~120 h. Kit BG01086468 recommended.", 1_500, false, NotificationKind.Maintenance, "16:45"),
            Notification("n4", "New bulletin for DB120", "Technical bulletin TB-2026-118: hydraulic hose inspection interval updated.", 1_800, true, NotificationKind.Bulletin, "09:02"),
            Notification("n5", "Order delivered", "Order 4500227650 was delivered to South Deep Gold Mine \u2014 Main store.", 14_400, true, NotificationKind.Delivered, "18 Nov"),
        )
    }
}
