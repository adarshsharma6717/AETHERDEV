package com.sandvik.mysandvik.data.mock.shop

import com.sandvik.mysandvik.domain.shop.Product
import com.sandvik.mysandvik.domain.shop.ProductCategory
import com.sandvik.mysandvik.domain.shop.ProductCategorySummary
import com.sandvik.mysandvik.domain.shop.ShopRepository
import com.sandvik.mysandvik.domain.shop.Specification
import kotlinx.coroutines.delay

/** Catalogue content is invented: the Figma Shop frames (P1-P3) could not be read. */
class InMemoryShopRepository(private val latencyMillis: Long = 200) : ShopRepository {

    override suspend fun categories(): List<ProductCategorySummary> {
        delay(latencyMillis)
        return CATEGORIES.map { category ->
            ProductCategorySummary(category, PRODUCTS.count { it.categoryId == category.id })
        }
    }

    override suspend fun products(categoryId: String): List<Product> {
        delay(latencyMillis)
        return PRODUCTS.filter { it.categoryId == categoryId }
    }

    override suspend fun product(id: String): Product? {
        delay(latencyMillis)
        return PRODUCTS.firstOrNull { it.id == id }
    }

    private companion object {
        val CATEGORIES = listOf(
            ProductCategory("drilling", "Drilling tools"),
            ProductCategory("wear", "Wear parts"),
            ProductCategory("filters", "Filters"),
            ProductCategory("hydraulics", "Hydraulics"),
            ProductCategory("kits", "Maintenance kits"),
        )

        fun product(
            id: String, categoryId: String, name: String, partNumber: String, description: String,
            price: Long, vararg specs: Pair<String, String>,
        ) = Product(id, categoryId, name, partNumber, description, price * 100, "ZAR", specs.map { Specification(it.first, it.second) })

        val PRODUCTS = listOf(
            product("p1", "drilling", "Rock drill bit, 89 mm", "55064211", "Button bit for hard rock, long service life.", 4_850,
                "Diameter" to "89 mm", "Thread" to "T51", "Weight" to "6.2 kg"),
            product("p2", "drilling", "Drill rod T51, 3.1 m", "55072034", "Extension rod for top hammer rigs.", 3_120,
                "Length" to "3.1 m", "Thread" to "T51", "Weight" to "29 kg"),
            product("p3", "drilling", "Shank adapter T51", "55081177", "Transfers percussion from the drifter to the rod.", 2_460,
                "Thread" to "T51", "Length" to "525 mm"),
            product("w1", "wear", "Wear plate, liner", "55120301", "Hardened steel liner plate for crusher cheeks.", 8_900,
                "Material" to "Hardox 500", "Thickness" to "20 mm"),
            product("w2", "wear", "Jaw plate, fixed", "55120388", "Fixed jaw plate for primary jaw crushers.", 12_340,
                "Material" to "Manganese steel", "Weight" to "410 kg"),
            product("f1", "filters", "Hydraulic return filter", "55230012", "Return line filter element for DB120 rigs.", 1_290,
                "Filtration" to "10 µm", "Flow" to "160 l/min"),
            product("f2", "filters", "Air filter, primary", "55230045", "Primary air intake filter.", 940,
                "Efficiency" to "99.9 %", "Diameter" to "280 mm"),
            product("h1", "hydraulics", "Hydraulic hose, 1 in", "55340210", "High-pressure hose assembly with crimped ends.", 1_780,
                "Inner diameter" to "1 in", "Pressure" to "350 bar", "Length" to "1.5 m"),
            product("h2", "hydraulics", "Pressure relief valve", "55340377", "Cartridge relief valve, adjustable.", 5_240,
                "Setting range" to "50-350 bar", "Port" to "G 3/4"),
            product("k1", "kits", "Maintenance kit DB120 1800 hours", "BG01086468", "Filters, seals and consumables for a 1800 h service.", 0,
                "Service interval" to "1800 h", "Weight" to "8.2 kg").copy(priceMinor = 1_621_799),
            product("k2", "kits", "Maintenance kit DB120 1200 hours", "BG01086446", "Filters, seals and consumables for a 1200 h service.", 0,
                "Service interval" to "1200 h", "Weight" to "7.15 kg").copy(priceMinor = 1_224_939),
        )
    }
}
