package com.sandvik.mysandvik.data.mock.cart

import com.sandvik.mysandvik.domain.cart.CartLine
import com.sandvik.mysandvik.domain.cart.PendingOrder
import com.sandvik.mysandvik.domain.cart.PendingOrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Held in memory only, so Pending Orders are lost when the app closes. */
class InMemoryPendingOrderRepository : PendingOrderRepository {
    private val items = MutableStateFlow<List<PendingOrder>>(emptyList())
    private var nextNumber = 1

    override val orders: StateFlow<List<PendingOrder>> = items.asStateFlow()

    override suspend fun save(accountId: String, lines: List<CartLine>): PendingOrder {
        val order = PendingOrder(
            reference = "PO-${nextNumber++.toString().padStart(4, '0')}",
            accountId = accountId,
            lines = lines,
            totalMinor = lines.sumOf { it.totalMinor },
            currency = lines.first().product.currency,
        )
        items.update { it + order }
        return order
    }

    override suspend fun remove(reference: String) {
        items.update { list -> list.filterNot { it.reference == reference } }
    }
}
