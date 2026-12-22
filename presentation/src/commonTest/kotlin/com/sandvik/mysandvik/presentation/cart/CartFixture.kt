package com.sandvik.mysandvik.presentation.cart

import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryCartRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryOrderRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryQuoteRequestRepository
import com.sandvik.mysandvik.data.mock.language.InMemoryLanguageRepository
import com.sandvik.mysandvik.data.mock.shop.InMemoryShopRepository
import com.sandvik.mysandvik.domain.account.Account
import com.sandvik.mysandvik.domain.cart.AddToCartUseCase
import com.sandvik.mysandvik.domain.cart.ObserveCartUseCase
import com.sandvik.mysandvik.domain.cart.PlaceOrderUseCase
import com.sandvik.mysandvik.domain.cart.RemoveFromCartUseCase
import com.sandvik.mysandvik.domain.cart.SubmitQuoteRequestUseCase
import com.sandvik.mysandvik.domain.cart.ChangeCartQuantityUseCase
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.shop.GetProductCategoriesUseCase
import com.sandvik.mysandvik.domain.shop.GetProductUseCase
import com.sandvik.mysandvik.domain.shop.GetProductsUseCase
import com.sandvik.mysandvik.presentation.shop.ShopViewModel

/** Real use cases over the mock repositories, sharing one Account and Cart store between the Shop and Cart screens. */
class CartWorld {
    val accounts = InMemoryAccountRepository()
    val languages = InMemoryLanguageRepository()
    private val shop = InMemoryShopRepository()
    private val carts = InMemoryCartRepository()
    private val orders = InMemoryOrderRepository()
    private val quotes = InMemoryQuoteRequestRepository()

    fun shopViewModel() = ShopViewModel(
        getCategories = GetProductCategoriesUseCase(shop),
        getProducts = GetProductsUseCase(shop),
        getProduct = GetProductUseCase(shop),
        addToCart = AddToCartUseCase(accounts, carts),
        observeCart = ObserveCartUseCase(accounts, carts),
        observeLanguage = ObserveLanguageUseCase(languages),
    )

    fun cartViewModel() = CartViewModel(
        observeCart = ObserveCartUseCase(accounts, carts),
        changeQuantity = ChangeCartQuantityUseCase(accounts, carts),
        removeFromCart = RemoveFromCartUseCase(accounts, carts),
        placeOrder = PlaceOrderUseCase(accounts, carts, orders),
        submitQuoteRequest = SubmitQuoteRequestUseCase(accounts, carts, quotes),
        observeLanguage = ObserveLanguageUseCase(languages),
    )

    suspend fun selectAccount(index: Int): Account =
        accounts.accountsForCurrentUser()[index].also { accounts.select(it) }
}
