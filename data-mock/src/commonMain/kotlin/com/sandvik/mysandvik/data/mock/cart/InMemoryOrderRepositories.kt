package com.sandvik.mysandvik.data.mock.cart

import com.sandvik.mysandvik.domain.cart.CartLine
import com.sandvik.mysandvik.domain.cart.Order
import com.sandvik.mysandvik.domain.cart.OrderRepository
import com.sandvik.mysandvik.domain.cart.QuoteRequest
import com.sandvik.mysandvik.domain.cart.QuoteRequestRepository
import kotlinx.coroutines.delay

class InMemoryOrderRepository(private val latencyMillis: Long = 600) : OrderRepository {
    private var nextNumber = 4_500_229_900L

    override suspend fun place(accountId: String, lines: List<CartLine>): Order {
        delay(latencyMillis)
        return Order(
            reference = (nextNumber++).toString(),
            accountId = accountId,
            lines = lines,
            totalMinor = lines.sumOf { it.totalMinor },
            currency = lines.first().product.currency,
        )
    }
}

class InMemoryQuoteRequestRepository(private val latencyMillis: Long = 600) : QuoteRequestRepository {
    private var nextNumber = 413

    override suspend fun submit(accountId: String, lines: List<CartLine>): QuoteRequest {
        delay(latencyMillis)
        return QuoteRequest(
            reference = "Q-2026-${nextNumber++.toString().padStart(4, '0')}",
            accountId = accountId,
            lines = lines,
            totalMinor = lines.sumOf { it.totalMinor },
            currency = lines.first().product.currency,
        )
    }
}
