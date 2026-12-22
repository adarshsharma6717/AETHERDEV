package com.sandvik.mysandvik.domain.shop

interface ShopRepository {
    suspend fun categories(): List<ProductCategorySummary>
    suspend fun products(categoryId: String): List<Product>
    suspend fun product(id: String): Product?
}
