package com.sandvik.mysandvik.domain.shop

class GetProductCategoriesUseCase(private val repository: ShopRepository) {
    suspend operator fun invoke(): List<ProductCategorySummary> = repository.categories()
}

class GetProductsUseCase(private val repository: ShopRepository) {
    suspend operator fun invoke(categoryId: String): List<Product> = repository.products(categoryId)
}

class GetProductUseCase(private val repository: ShopRepository) {
    suspend operator fun invoke(id: String): Product? = repository.product(id)
}
