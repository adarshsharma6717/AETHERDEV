package com.sandvik.mysandvik.presentation.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.account.Account
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.auth.ObserveCurrentUserUseCase
import com.sandvik.mysandvik.domain.auth.User
import com.sandvik.mysandvik.domain.cart.PendingOrder
import com.sandvik.mysandvik.domain.cart.ObservePendingOrdersUseCase
import com.sandvik.mysandvik.domain.connectivity.ObserveConnectivityUseCase
import com.sandvik.mysandvik.domain.connectivity.SetConnectivityUseCase
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** M1 the More menu, M2 My account, and the Pending orders list. */
enum class MoreStep { Menu, MyAccount, PendingOrders }

data class MoreState(
    val step: MoreStep = MoreStep.Menu,
    val user: User? = null,
    val account: Account? = null,
    val isOnline: Boolean = true,
    val pendingOrders: List<PendingOrder> = emptyList(),
    val language: Language = Language.English,
)

sealed interface MoreEvent {
    data object OpenMyAccount : MoreEvent
    data object OpenPendingOrders : MoreEvent
    data object Back : MoreEvent
    data class SetOnline(val online: Boolean) : MoreEvent
}

class MoreViewModel(
    observeUser: ObserveCurrentUserUseCase,
    observeAccount: ObserveCurrentAccountUseCase,
    observeConnectivity: ObserveConnectivityUseCase,
    observePendingOrders: ObservePendingOrdersUseCase,
    private val setConnectivity: SetConnectivityUseCase,
    observeLanguage: ObserveLanguageUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(
        MoreState(
            user = observeUser().value,
            account = observeAccount().value,
            isOnline = observeConnectivity().value,
            pendingOrders = observePendingOrders().value,
            language = observeLanguage().value,
        ),
    )
    val state: StateFlow<MoreState> = _state.asStateFlow()

    init {
        viewModelScope.launch { observeUser().collect { user -> _state.update { it.copy(user = user) } } }
        viewModelScope.launch { observeAccount().collect { account -> _state.update { it.copy(account = account) } } }
        viewModelScope.launch { observeConnectivity().collect { online -> _state.update { it.copy(isOnline = online) } } }
        viewModelScope.launch { observePendingOrders().collect { orders -> _state.update { it.copy(pendingOrders = orders) } } }
        viewModelScope.launch { observeLanguage().collect { language -> _state.update { it.copy(language = language) } } }
    }

    fun onEvent(event: MoreEvent) {
        when (event) {
            MoreEvent.OpenMyAccount -> _state.update { it.copy(step = MoreStep.MyAccount) }
            MoreEvent.OpenPendingOrders -> _state.update { it.copy(step = MoreStep.PendingOrders) }
            MoreEvent.Back -> _state.update { it.copy(step = MoreStep.Menu) }
            is MoreEvent.SetOnline -> setConnectivity(event.online)
        }
    }
}
