package com.sandvik.mysandvik.domain.cart

import com.sandvik.mysandvik.domain.shop.Product

data class CartLine(val product: Product, val quantity: Int) {
    val totalMinor: Long get() = product.priceMinor * quantity
}

/** The Products a User intends to buy or get a quote for, belonging to one Account. */
data class Cart(val accountId: String, val lines: List<CartLine> = emptyList()) {
    val itemCount: Int get() = lines.sumOf { it.quantity }
    val totalMinor: Long get() = lines.sumOf { it.totalMinor }
    val currency: String get() = lines.firstOrNull()?.product?.currency.orEmpty()
    val isEmpty: Boolean get() = lines.isEmpty()
}
