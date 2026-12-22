package com.sandvik.mysandvik.presentation.shop

import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyTest {
    @Test
    fun formatsWithThousandsSeparatorsAndCents() {
        assertEquals("29,467.66 ZAR", formatMoney(2_946_766, "ZAR"))
        assertEquals("940.05 ZAR", formatMoney(94_005, "ZAR"))
        assertEquals("0.07 ZAR", formatMoney(7, "ZAR"))
    }
}
