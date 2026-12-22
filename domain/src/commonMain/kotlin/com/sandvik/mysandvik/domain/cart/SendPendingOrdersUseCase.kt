package com.sandvik.mysandvik.domain.cart

import com.sandvik.mysandvik.domain.notifications.NotificationPublisher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Sends every Pending Order in the order it was placed and tells the User. Stops at the first failure,
 * leaving the rest pending. Calls are serialised, so one instance must be shared by whoever triggers it.
 */
class SendPendingOrdersUseCase(
    private val pending: PendingOrderRepository,
    private val orders: OrderRepository,
    private val notifications: NotificationPublisher,
) {
    private val lock = Mutex()

    /** Returns how many Pending Orders were sent. */
    suspend operator fun invoke(): Int = lock.withLock {
        val sent = mutableListOf<Order>()
        while (true) {
            val order = pending.orders.value.firstOrNull() ?: break
            try {
                sent += orders.place(order.accountId, order.lines)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                break
            }
            pending.remove(order.reference)
        }
        if (sent.isNotEmpty()) {
            val count = sent.size
            val noun = if (count == 1) "order was" else "orders were"
            notifications.publish(
                title = "Pending orders sent",
                message = "$count pending $noun sent: ${sent.joinToString { it.reference }}.",
            )
        }
        sent.size
    }
}

class ObservePendingOrdersUseCase(private val pending: PendingOrderRepository) {
    operator fun invoke(): StateFlow<List<PendingOrder>> = pending.orders
}
