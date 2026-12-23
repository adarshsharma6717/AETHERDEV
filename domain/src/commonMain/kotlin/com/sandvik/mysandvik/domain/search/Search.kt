package com.sandvik.mysandvik.domain.search

import com.sandvik.mysandvik.domain.account.AccountRepository
import com.sandvik.mysandvik.domain.fleet.FleetRepository
import com.sandvik.mysandvik.domain.fleet.Machine
import com.sandvik.mysandvik.domain.fleet.Manual
import com.sandvik.mysandvik.domain.fleet.Part
import com.sandvik.mysandvik.domain.shop.Product
import com.sandvik.mysandvik.domain.shop.ShopRepository

/** What a search found, grouped by type. */
data class SearchResults(
    val products: List<Product> = emptyList(),
    val parts: List<Part> = emptyList(),
    val machines: List<Machine> = emptyList(),
    val manuals: List<Manual> = emptyList(),
) {
    val isEmpty: Boolean get() = products.isEmpty() && parts.isEmpty() && machines.isEmpty() && manuals.isEmpty()
}

/**
 * Searches Products, and the Parts, Machines and Manuals of the selected Account's fleet.
 * A blank query finds nothing.
 */
class SearchUseCase(
    private val accounts: AccountRepository,
    private val shop: ShopRepository,
    private val fleet: FleetRepository,
) {
    suspend operator fun invoke(query: String): SearchResults {
        val term = query.trim()
        if (term.isEmpty()) return SearchResults()
        val products = shop.categories().flatMap { shop.products(it.category.id) }
            .filter { it.name.matches(term) || it.partNumber.matches(term) }
        val account = accounts.currentAccount.value ?: return SearchResults(products = products)
        val allMachines = fleet.machines(account.id)
        return SearchResults(
            products = products,
            parts = allMachines.flatMap { fleet.parts(it.id) }
                .filter { it.name.matches(term) || it.partNumber.matches(term) }
                .distinctBy { it.partNumber },
            machines = allMachines.filter { it.name.matches(term) || it.model.matches(term) || it.type.matches(term) || it.serialNumber.matches(term) },
            manuals = allMachines.flatMap { fleet.manuals(it.id) }.filter { it.title.matches(term) },
        )
    }

    private fun String.matches(term: String) = contains(term, ignoreCase = true)
}
