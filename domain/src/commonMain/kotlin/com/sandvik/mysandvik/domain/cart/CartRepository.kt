package com.sandvik.mysandvik.domain.cart

import com.sandvik.mysandvik.domain.shop.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observe(accountId: String): Flow<Cart>
    suspend fun add(accountId: String, product: Product, quantity: Int)
    /** Adds [delta] to a line's quantity; a line that drops below one is removed. */
    suspend fun changeQuantity(accountId: String, productId: String, delta: Int)
    suspend fun remove(accountId: String, productId: String)
    suspend fun clear(accountId: String)
}

interface OrderRepository {
    suspend fun place(accountId: String, lines: List<CartLine>): Order
}

interface QuoteRequestRepository {
    suspend fun submit(accountId: String, lines: List<CartLine>): QuoteRequest
}
