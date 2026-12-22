package com.sandvik.mysandvik.data.mock.cart

import com.sandvik.mysandvik.domain.cart.Cart
import com.sandvik.mysandvik.domain.cart.CartLine
import com.sandvik.mysandvik.domain.cart.CartRepository
import com.sandvik.mysandvik.domain.shop.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Keeps one Cart per Account so switching Account never shows another Account's items. */
class InMemoryCartRepository : CartRepository {
    private val carts = MutableStateFlow<Map<String, List<CartLine>>>(emptyMap())

    override fun observe(accountId: String): Flow<Cart> = carts.map { Cart(accountId, it[accountId].orEmpty()) }

    override suspend fun add(accountId: String, product: Product, quantity: Int) = change(accountId) { lines ->
        if (lines.any { it.product.id == product.id }) {
            lines.map { if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it }
        } else {
            lines + CartLine(product, quantity)
        }
    }

    override suspend fun changeQuantity(accountId: String, productId: String, delta: Int) = change(accountId) { lines ->
        lines.map { if (it.product.id == productId) it.copy(quantity = it.quantity + delta) else it }
            .filter { it.quantity >= 1 }
    }

    override suspend fun remove(accountId: String, productId: String) = change(accountId) { lines ->
        lines.filterNot { it.product.id == productId }
    }

    override suspend fun clear(accountId: String) = change(accountId) { emptyList() }

    private fun change(accountId: String, transform: (List<CartLine>) -> List<CartLine>) {
        carts.update { it + (accountId to transform(it[accountId].orEmpty())) }
    }
}
