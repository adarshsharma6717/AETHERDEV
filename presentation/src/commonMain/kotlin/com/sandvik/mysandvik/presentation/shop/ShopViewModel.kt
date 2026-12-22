package com.sandvik.mysandvik.presentation.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.shop.GetProductCategoriesUseCase
import com.sandvik.mysandvik.domain.shop.GetProductUseCase
import com.sandvik.mysandvik.domain.shop.GetProductsUseCase
import com.sandvik.mysandvik.domain.shop.Product
import com.sandvik.mysandvik.domain.shop.ProductCategory
import com.sandvik.mysandvik.domain.shop.ProductCategorySummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ShopScreenStep { Categories, Products, Detail }

data class ShopState(
    val step: ShopScreenStep = ShopScreenStep.Categories,
    val categories: List<ProductCategorySummary> = emptyList(),
    val openCategory: ProductCategory? = null,
    val products: List<Product> = emptyList(),
    val product: Product? = null,
    val isLoading: Boolean = true,
    val language: Language = Language.English,
)

sealed interface ShopEvent {
    data class OpenCategory(val id: String) : ShopEvent
    data class OpenProduct(val id: String) : ShopEvent
    data object Back : ShopEvent
}

class ShopViewModel(
    private val getCategories: GetProductCategoriesUseCase,
    private val getProducts: GetProductsUseCase,
    private val getProduct: GetProductUseCase,
    observeLanguage: ObserveLanguageUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(ShopState(language = observeLanguage().value))
    val state: StateFlow<ShopState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val categories = getCategories()
            _state.update { it.copy(categories = categories, isLoading = false) }
        }
        viewModelScope.launch {
            observeLanguage().collect { language -> _state.update { it.copy(language = language) } }
        }
    }

    fun onEvent(event: ShopEvent) {
        when (event) {
            is ShopEvent.OpenCategory -> openCategory(event.id)
            is ShopEvent.OpenProduct -> openProduct(event.id)
            ShopEvent.Back -> _state.update {
                when (it.step) {
                    ShopScreenStep.Detail -> it.copy(step = ShopScreenStep.Products, product = null)
                    ShopScreenStep.Products -> it.copy(step = ShopScreenStep.Categories, openCategory = null, products = emptyList())
                    ShopScreenStep.Categories -> it
                }
            }
        }
    }

    private fun openCategory(id: String) {
        val category = _state.value.categories.firstOrNull { it.category.id == id }?.category ?: return
        _state.update { it.copy(step = ShopScreenStep.Products, openCategory = category, products = emptyList(), isLoading = true) }
        viewModelScope.launch {
            val products = getProducts(id)
            _state.update { if (it.openCategory == category) it.copy(products = products, isLoading = false) else it }
        }
    }

    private fun openProduct(id: String) {
        _state.update { it.copy(step = ShopScreenStep.Detail, product = null, isLoading = true) }
        viewModelScope.launch {
            val product = getProduct(id)
            _state.update { if (it.step == ShopScreenStep.Detail) it.copy(product = product, isLoading = false) else it }
        }
    }
}
