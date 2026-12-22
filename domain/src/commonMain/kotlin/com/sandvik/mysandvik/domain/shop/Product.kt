package com.sandvik.mysandvik.domain.shop

data class ProductCategory(val id: String, val name: String)

data class ProductCategorySummary(val category: ProductCategory, val productCount: Int)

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
