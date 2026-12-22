package com.sandvik.mysandvik.domain.cart

import kotlinx.coroutines.flow.StateFlow

/** An Order placed while offline that is saved and not yet sent. */
data class PendingOrder(
    val reference: String,
    val accountId: String,
    val lines: List<CartLine>,
    val totalMinor: Long,
    val currency: String,
)

/** Newest last, so Pending Orders are sent in the order they were placed. */
interface PendingOrderRepository {
    val orders: StateFlow<List<PendingOrder>>
    suspend fun save(accountId: String, lines: List<CartLine>): PendingOrder
    suspend fun remove(reference: String)
}

/** Where a placed Order ended up: with the server, or saved on the device until connectivity returns. */
sealed interface OrderPlacement {
    val reference: String

    data class Sent(val order: Order) : OrderPlacement {
        override val reference: String get() = order.reference
    }

    data class Pending(val order: PendingOrder) : OrderPlacement {
        override val reference: String get() = order.reference
    }
}
