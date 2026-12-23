package com.sandvik.mysandvik.presentation.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.cart.AddToCartUseCase
import com.sandvik.mysandvik.domain.cart.ObserveCartUseCase
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.shop.GetProductCategoriesUseCase
import com.sandvik.mysandvik.domain.shop.GetProductUseCase
import com.sandvik.mysandvik.domain.shop.GetProductsUseCase
import com.sandvik.mysandvik.domain.shop.Product
import com.sandvik.mysandvik.domain.shop.ProductCategory
import com.sandvik.mysandvik.domain.shop.ProductCategorySummary
import kotlinx.coroutines.Job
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
    val quantity: Int = 1,
    val recommended: List<Product> = emptyList(),
    val isLoading: Boolean = true,
    val cartItemCount: Int = 0,
    val language: Language = Language.English,
)

sealed interface ShopEvent {
    data class OpenCategory(val id: String) : ShopEvent
    data class OpenProduct(val id: String) : ShopEvent
    /** Opens a Product from outside the Shop, such as a search result; Back then returns to the categories. */
    data class ShowProduct(val id: String) : ShopEvent
    data object AddToCart : ShopEvent
    data object IncreaseQuantity : ShopEvent
    data class AddProductToCart(val id: String) : ShopEvent
    data object DecreaseQuantity : ShopEvent
    data object Back : ShopEvent
}

class ShopViewModel(
    private val getCategories: GetProductCategoriesUseCase,
    private val getProducts: GetProductsUseCase,
    private val getProduct: GetProductUseCase,
    private val addToCart: AddToCartUseCase,
    observeCart: ObserveCartUseCase,
    observeLanguage: ObserveLanguageUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(ShopState(language = observeLanguage().value))
    val state: StateFlow<ShopState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            val categories = getCategories()
            // Stand-in for fleet-based recommendations: the first category's leading products.
            val recommended = categories.firstOrNull()?.let { getProducts(it.category.id).take(2) }.orEmpty()
            _state.update { it.copy(categories = categories, recommended = recommended, isLoading = false) }
        }
        viewModelScope.launch {
            observeCart().collect { cart -> _state.update { it.copy(cartItemCount = cart.itemCount) } }
        }
        viewModelScope.launch {
            observeLanguage().collect { language -> _state.update { it.copy(language = language) } }
        }
    }

    fun onEvent(event: ShopEvent) {
        when (event) {
            is ShopEvent.OpenCategory -> openCategory(event.id)
            is ShopEvent.OpenProduct -> openProduct(event.id)
            is ShopEvent.ShowProduct -> {
                _state.update { it.copy(openCategory = null, products = emptyList()) }
                openProduct(event.id)
            }
            ShopEvent.AddToCart -> _state.value.let { current ->
                current.product?.let { product -> viewModelScope.launch { addToCart(product, current.quantity) } }
            }
            ShopEvent.IncreaseQuantity -> _state.update { it.copy(quantity = it.quantity + 1) }
            is ShopEvent.AddProductToCart -> _state.value.let { current ->
                (current.products + current.recommended).firstOrNull { it.id == event.id }
                    ?.let { product -> viewModelScope.launch { addToCart(product) } }
            }
            ShopEvent.DecreaseQuantity -> _state.update { it.copy(quantity = (it.quantity - 1).coerceAtLeast(1)) }
            ShopEvent.Back -> back()
        }
    }

    private fun back() {
        loadJob?.cancel()
        _state.update {
            when (it.step) {
                // A Product opened directly (for example from search) has no category list to return to.
                ShopScreenStep.Detail -> it.copy(
                    step = if (it.openCategory == null) ShopScreenStep.Categories else ShopScreenStep.Products,
                    product = null,
                    isLoading = false,
                )
                ShopScreenStep.Products ->
                    it.copy(step = ShopScreenStep.Categories, openCategory = null, products = emptyList(), isLoading = false)
                ShopScreenStep.Categories -> it
            }
        }
    }

    private fun openCategory(id: String) {
        val category = _state.value.categories.firstOrNull { it.category.id == id }?.category ?: return
        loadJob?.cancel()
        _state.update { it.copy(step = ShopScreenStep.Products, openCategory = category, products = emptyList(), isLoading = true) }
        loadJob = viewModelScope.launch {
            val products = getProducts(id)
            _state.update { it.copy(products = products, isLoading = false) }
        }
    }

    private fun openProduct(id: String) {
        loadJob?.cancel()
        _state.update { it.copy(step = ShopScreenStep.Detail, product = null, quantity = 1, isLoading = true) }
        loadJob = viewModelScope.launch {
            val product = getProduct(id)
            _state.update {
                if (product == null) it.copy(step = if (it.openCategory == null) ShopScreenStep.Categories else ShopScreenStep.Products, isLoading = false)
                else it.copy(product = product, isLoading = false)
            }
        }
    }
}
