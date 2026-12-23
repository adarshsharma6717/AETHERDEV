package com.sandvik.mysandvik.domain.cart

import com.sandvik.mysandvik.domain.account.AccountRepository
import com.sandvik.mysandvik.domain.fleet.Part
import com.sandvik.mysandvik.domain.shop.Product
import com.sandvik.mysandvik.domain.shop.Specification

/** Puts a Part in the selected Account's Cart. The same part number from any Machine merges into one line. */
class AddPartToCartUseCase(private val accounts: AccountRepository, private val carts: CartRepository) {
    /** Returns false when there is no selected Account, so nothing was added. */
    suspend operator fun invoke(part: Part, quantity: Int = 1): Boolean {
        val account = accounts.currentAccount.value ?: return false
        carts.add(account.id, part.toCartProduct(), quantity)
        return true
    }

    private fun Part.toCartProduct() = Product(
        id = "part:$partNumber",
        categoryId = PARTS_CATEGORY,
        name = name,
        partNumber = partNumber,
        description = description,
        priceMinor = priceMinor,
        currency = currency,
        specifications = listOf(Specification("IPC", "#$hotspotNumber")),
    )

    private companion object {
        const val PARTS_CATEGORY = "parts"
    }
}
