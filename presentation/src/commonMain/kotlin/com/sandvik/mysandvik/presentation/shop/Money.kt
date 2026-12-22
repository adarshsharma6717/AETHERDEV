package com.sandvik.mysandvik.presentation.shop

/** Formats a minor-unit amount as "4,850.00 ZAR". */
fun formatMoney(minor: Long, currency: String): String {
    val whole = (minor / 100).toString().reversed().chunked(3).joinToString(",").reversed()
    val cents = (minor % 100).toString().padStart(2, '0')
    return "$whole.$cents $currency"
}
