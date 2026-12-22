package com.sandvik.mysandvik.domain.cart

/** A purchase of the contents of a Cart. */
data class Order(
    val reference: String,
    val accountId: String,
    val lines: List<CartLine>,
    val totalMinor: Long,
    val currency: String,
)

/** A request for a price quote on the contents of a Cart, distinct from an Order. */
data class QuoteRequest(
    val reference: String,
    val accountId: String,
    val lines: List<CartLine>,
    val totalMinor: Long,
    val currency: String,
)
