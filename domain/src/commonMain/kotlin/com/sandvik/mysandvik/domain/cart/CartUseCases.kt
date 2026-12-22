package com.sandvik.mysandvik.domain.cart

import com.sandvik.mysandvik.domain.account.AccountRepository
import com.sandvik.mysandvik.domain.connectivity.ConnectivityMonitor
import com.sandvik.mysandvik.domain.shop.Product
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

/** Emits the Cart of the selected Account, switching when the Account changes. */
class ObserveCartUseCase(private val accounts: AccountRepository, private val carts: CartRepository) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Cart> = accounts.currentAccount.flatMapLatest { account ->
        if (account == null) flowOf(Cart(accountId = "")) else carts.observe(account.id)
    }
}

class AddToCartUseCase(private val accounts: AccountRepository, private val carts: CartRepository) {
    suspend operator fun invoke(product: Product, quantity: Int = 1) {
        val account = accounts.currentAccount.value ?: return
        if (quantity > 0) carts.add(account.id, product, quantity)
    }
}

class ChangeCartQuantityUseCase(private val accounts: AccountRepository, private val carts: CartRepository) {
    suspend operator fun invoke(productId: String, delta: Int) {
        val account = accounts.currentAccount.value ?: return
        carts.changeQuantity(account.id, productId, delta)
    }
}

class RemoveFromCartUseCase(private val accounts: AccountRepository, private val carts: CartRepository) {
    suspend operator fun invoke(productId: String) {
        val account = accounts.currentAccount.value ?: return
        carts.remove(account.id, productId)
    }
}

/**
 * Places an Order for the selected Account's Cart and empties the Cart. While offline the Order is saved as a
 * Pending Order instead. Returns null when there is nothing to order.
 */
class PlaceOrderUseCase(
    private val accounts: AccountRepository,
    private val carts: CartRepository,
    private val orders: OrderRepository,
    private val connectivity: ConnectivityMonitor,
    private val pendingOrders: PendingOrderRepository,
) {
    suspend operator fun invoke(): OrderPlacement? {
        val account = accounts.currentAccount.value ?: return null
        val lines = carts.snapshot(account.id).lines.ifEmpty { return null }
        val placement = if (connectivity.isOnline.value) {
            OrderPlacement.Sent(orders.place(account.id, lines))
        } else {
            OrderPlacement.Pending(pendingOrders.save(account.id, lines))
        }
        carts.clear(account.id)
        return placement
    }
}

/**
 * Submits a Quote Request for the selected Account's Cart and empties the Cart. Returns null, leaving the Cart
 * untouched, when the Cart is empty or the device is offline: a quote needs the server, unlike an Order it is not queued.
 */
class SubmitQuoteRequestUseCase(
    private val accounts: AccountRepository,
    private val carts: CartRepository,
    private val quotes: QuoteRequestRepository,
    private val connectivity: ConnectivityMonitor,
) {
    suspend operator fun invoke(): QuoteRequest? {
        if (!connectivity.isOnline.value) return null
        val account = accounts.currentAccount.value ?: return null
        val lines = carts.snapshot(account.id).lines.ifEmpty { return null }
        val quote = quotes.submit(account.id, lines)
        carts.clear(account.id)
        return quote
    }
}

private suspend fun CartRepository.snapshot(accountId: String): Cart = observe(accountId).first()
