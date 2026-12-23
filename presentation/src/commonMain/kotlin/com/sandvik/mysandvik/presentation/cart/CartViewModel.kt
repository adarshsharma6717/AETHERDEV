package com.sandvik.mysandvik.presentation.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.account.Account
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.cart.Cart
import com.sandvik.mysandvik.domain.cart.ObserveCartUseCase
import com.sandvik.mysandvik.domain.cart.OrderPlacement
import com.sandvik.mysandvik.domain.cart.PlaceOrderUseCase
import com.sandvik.mysandvik.domain.cart.RemoveFromCartUseCase
import com.sandvik.mysandvik.domain.cart.SubmitQuoteRequestUseCase
import com.sandvik.mysandvik.domain.cart.ChangeCartQuantityUseCase
import com.sandvik.mysandvik.domain.connectivity.ObserveConnectivityUseCase
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** C1 Cart, C2 order review, C3 order confirmation, C4 quote request confirmation. */
enum class CartStep { Cart, Review, OrderConfirmed, QuoteConfirmed }

enum class CartTab { Active, Saved }

enum class CheckoutMode { Order, Quote }

data class CartState(
    val step: CartStep = CartStep.Cart,
    val tab: CartTab = CartTab.Active,
    val mode: CheckoutMode = CheckoutMode.Order,
    val account: Account? = null,
    val deliveryDate: String = "",
    val poNumber: String = "",
    val comment: String = "",
    val confirmationTotalMinor: Long = 0,
    val confirmationCurrency: String = "",
    val confirmationPoNumber: String = "",
    val cart: Cart = Cart(accountId = ""),
    val isSubmitting: Boolean = false,
    val confirmationReference: String? = null,
    val confirmationPending: Boolean = false,
    val language: Language = Language.English,
    val isOnline: Boolean = true,
)

sealed interface CartEvent {
    data class Increase(val productId: String) : CartEvent
    data class Decrease(val productId: String) : CartEvent
    data class Remove(val productId: String) : CartEvent
    data object Review : CartEvent
    data object StartQuote : CartEvent
    data class SelectTab(val tab: CartTab) : CartEvent
    data class SelectMode(val mode: CheckoutMode) : CartEvent
    data class SetDeliveryDate(val value: String) : CartEvent
    data class SetPoNumber(val value: String) : CartEvent
    data class SetComment(val value: String) : CartEvent
    data object BackToCart : CartEvent
    data object PlaceOrder : CartEvent
    data object RequestQuote : CartEvent
    data object Done : CartEvent
}

private class Submitted(val reference: String, val pending: Boolean = false)

class CartViewModel(
    observeCart: ObserveCartUseCase,
    private val changeQuantity: ChangeCartQuantityUseCase,
    private val removeFromCart: RemoveFromCartUseCase,
    private val placeOrder: PlaceOrderUseCase,
    private val submitQuoteRequest: SubmitQuoteRequestUseCase,
    observeAccount: ObserveCurrentAccountUseCase,
    observeLanguage: ObserveLanguageUseCase,
    observeConnectivity: ObserveConnectivityUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(
        CartState(language = observeLanguage().value, isOnline = observeConnectivity().value, account = observeAccount().value),
    )
    val state: StateFlow<CartState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeCart().collect { cart ->
                _state.update {
                    // An empty Cart has nothing to review, unless a confirmation is being shown.
                    // A Review that no longer matches the Cart (emptied, or another Account selected) is abandoned.
                    val stale = cart.isEmpty || cart.accountId != it.cart.accountId
                    val step = if (stale && it.step == CartStep.Review && !it.isSubmitting) CartStep.Cart else it.step
                    it.copy(cart = cart, step = step)
                }
            }
        }
        viewModelScope.launch {
            observeAccount().collect { account -> _state.update { it.copy(account = account) } }
        }
        viewModelScope.launch {
            observeConnectivity().collect { online -> _state.update { it.copy(isOnline = online) } }
        }
        viewModelScope.launch {
            observeLanguage().collect { language -> _state.update { it.copy(language = language) } }
        }
    }

    fun onEvent(event: CartEvent) {
        when (event) {
            is CartEvent.Increase -> adjustQuantity(event.productId, +1)
            is CartEvent.Decrease -> adjustQuantity(event.productId, -1)
            is CartEvent.Remove -> if (!_state.value.isSubmitting) viewModelScope.launch { removeFromCart(event.productId) }
            CartEvent.Review -> openCheckout(CheckoutMode.Order)
            CartEvent.StartQuote -> openCheckout(CheckoutMode.Quote)
            is CartEvent.SelectTab -> _state.update { it.copy(tab = event.tab) }
            is CartEvent.SelectMode -> _state.update { if (it.isSubmitting) it else it.copy(mode = event.mode) }
            is CartEvent.SetDeliveryDate -> _state.update { it.copy(deliveryDate = event.value) }
            is CartEvent.SetPoNumber -> _state.update { it.copy(poNumber = event.value) }
            is CartEvent.SetComment -> _state.update { it.copy(comment = event.value) }
            CartEvent.BackToCart -> _state.update {
                if (it.step == CartStep.Review && !it.isSubmitting) it.copy(step = CartStep.Cart) else it
            }
            CartEvent.PlaceOrder -> submit(CartStep.OrderConfirmed) { placeOrder()?.let { Submitted(it.reference, it is OrderPlacement.Pending) } }
            CartEvent.RequestQuote -> submit(CartStep.QuoteConfirmed) { submitQuoteRequest()?.let { Submitted(it.reference) } }
            CartEvent.Done -> _state.update {
                it.copy(
                    step = CartStep.Cart,
                    confirmationReference = null,
                    confirmationPending = false,
                    deliveryDate = "",
                    poNumber = "",
                    comment = "",
                )
            }
        }
    }

    private fun openCheckout(mode: CheckoutMode) = _state.update {
        if (it.step == CartStep.Cart && !it.cart.isEmpty) it.copy(step = CartStep.Review, mode = mode) else it
    }

    private fun adjustQuantity(productId: String, delta: Int) {
        if (_state.value.isSubmitting) return
        viewModelScope.launch { changeQuantity(productId, delta) }
    }

    private fun submit(confirmedStep: CartStep, action: suspend () -> Submitted?) {
        val current = _state.value
        if (current.step != CartStep.Review || current.isSubmitting) return
        val total = current.cart.totalMinor
        val currency = current.cart.currency
        val poNumber = current.poNumber
        _state.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val submitted = try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            _state.update {
                if (submitted == null) it.copy(isSubmitting = false, step = CartStep.Cart)
                else it.copy(
                    isSubmitting = false,
                    step = confirmedStep,
                    confirmationReference = submitted.reference,
                    confirmationPending = submitted.pending,
                    confirmationTotalMinor = total,
                    confirmationCurrency = currency,
                    confirmationPoNumber = poNumber,
                )
            }
        }
    }
}
