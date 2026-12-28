package com.sandvik.mysandvik.domain.cart

import com.sandvik.mysandvik.domain.notifications.NotificationPublisher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Sends every Pending Order in the order it was placed and notifies the User of each. Stops at the first failure,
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
        var sent = 0
        while (true) {
            val order = pending.orders.value.firstOrNull() ?: break
            try {
                val placed = orders.place(order.accountId, order.lines)
                sent++
                pending.remove(order.reference)
                notifications.publish(
                    title = "Pending order sent",
                    message = "${order.reference} was sent as order ${placed.reference}.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                break
            }
        }
        sent
    }
}

class ObservePendingOrdersUseCase(private val pending: PendingOrderRepository) {
    operator fun invoke(): StateFlow<List<PendingOrder>> = pending.orders
}

class DeletePendingOrderUseCase(private val pending: PendingOrderRepository) {
    suspend operator fun invoke(reference: String) = pending.remove(reference)
}
