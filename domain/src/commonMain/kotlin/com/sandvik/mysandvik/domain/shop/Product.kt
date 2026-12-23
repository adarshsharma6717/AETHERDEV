package com.sandvik.mysandvik.domain.shop

data class ProductCategory(val id: String, val name: String)

/** [productCount] is what the app can list; [catalogueCount] is the full size of the category in the catalogue. */
data class ProductCategorySummary(val category: ProductCategory, val productCount: Int, val catalogueCount: Int = productCount)

data class Specification(val label: String, val value: String)

data class Product(
    val id: String,
    val categoryId: String,
    val name: String,
    val partNumber: String,
    val description: String,
    val priceMinor: Long,
    val currency: String,
    val specifications: List<Specification>,
)
