package com.sandvik.mysandvik.presentation.cart

import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryCartRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryOrderRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryPendingOrderRepository
import com.sandvik.mysandvik.data.mock.connectivity.FakeConnectivityMonitor
import com.sandvik.mysandvik.data.mock.fleet.InMemoryFleetRepository
import com.sandvik.mysandvik.data.mock.notifications.InMemoryNotificationRepository
import com.sandvik.mysandvik.domain.auth.ObserveCurrentUserUseCase
import com.sandvik.mysandvik.domain.cart.DeletePendingOrderUseCase
import com.sandvik.mysandvik.domain.cart.ObservePendingOrdersUseCase
import com.sandvik.mysandvik.domain.notifications.ObserveNotificationsUseCase
import com.sandvik.mysandvik.domain.cart.SendPendingOrdersUseCase
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.connectivity.ObserveConnectivityUseCase
import com.sandvik.mysandvik.domain.connectivity.SetConnectivityUseCase
import com.sandvik.mysandvik.domain.search.SearchUseCase
import com.sandvik.mysandvik.data.mock.auth.InMemoryUserRepository
import com.sandvik.mysandvik.presentation.more.MoreViewModel
import com.sandvik.mysandvik.presentation.search.SearchViewModel
import com.sandvik.mysandvik.presentation.shell.ShellViewModel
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
    val users = InMemoryUserRepository()
    val connectivity = FakeConnectivityMonitor()
    val pendingOrders = InMemoryPendingOrderRepository()
    val notifications = InMemoryNotificationRepository()
    private val fleet = InMemoryFleetRepository()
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
        placeOrder = PlaceOrderUseCase(accounts, carts, orders, connectivity, pendingOrders),
        submitQuoteRequest = SubmitQuoteRequestUseCase(accounts, carts, quotes, connectivity),
        observeAccount = ObserveCurrentAccountUseCase(accounts),
        observeConnectivity = ObserveConnectivityUseCase(connectivity),
        observeLanguage = ObserveLanguageUseCase(languages),
    )

    fun shellViewModel() = ShellViewModel(
        observeLanguage = ObserveLanguageUseCase(languages),
        observeConnectivity = ObserveConnectivityUseCase(connectivity),
        sendPendingOrders = SendPendingOrdersUseCase(pendingOrders, orders, notifications),
    )

    fun moreViewModel() = MoreViewModel(
        observeUser = ObserveCurrentUserUseCase(users),
        observeAccount = ObserveCurrentAccountUseCase(accounts),
        observeConnectivity = ObserveConnectivityUseCase(connectivity),
        observePendingOrders = ObservePendingOrdersUseCase(pendingOrders),
        observeNotifications = ObserveNotificationsUseCase(notifications),
        deletePendingOrder = DeletePendingOrderUseCase(pendingOrders),
        setConnectivity = SetConnectivityUseCase(connectivity),
        observeLanguage = ObserveLanguageUseCase(languages),
    )

    fun searchViewModel() = SearchViewModel(
        search = SearchUseCase(accounts, shop, fleet),
        observeLanguage = ObserveLanguageUseCase(languages),
    )

    suspend fun selectAccount(index: Int): Account =
        accounts.accountsForCurrentUser()[index].also { accounts.select(it) }
}
