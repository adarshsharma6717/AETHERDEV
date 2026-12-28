package com.sandvik.mysandvik.presentation.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.cart.SendPendingOrdersUseCase
import com.sandvik.mysandvik.domain.connectivity.ObserveConnectivityUseCase
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.presentation.search.SearchTarget
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTab { Home, Shop, Fleet, More }

data class ShellState(
    val selectedTab: AppTab = AppTab.Home,
    val language: Language = Language.English,
    val notificationsOpen: Boolean = false,
    val cartOpen: Boolean = false,
    val searchOpen: Boolean = false,
    val isOnline: Boolean = true,
    /** How many Pending Orders the last reconnect sent; shown as the back-online notice until dismissed. */
    val sentPendingOrders: Int = 0,
)

sealed interface ShellEvent {
    data class TabSelected(val tab: AppTab) : ShellEvent
    data object OpenNotifications : ShellEvent
    data object CloseNotifications : ShellEvent
    data object OpenCart : ShellEvent
    data object CloseCart : ShellEvent
    data object OpenSearch : ShellEvent
    data object CloseSearch : ShellEvent
    data object DismissBackOnline : ShellEvent
    /** Closes search and brings the User to the tab that shows the result. */
    data class OpenSearchResult(val target: SearchTarget) : ShellEvent
}

/** Sends the Pending Orders whenever connectivity returns. */
class ShellViewModel(
    observeLanguage: ObserveLanguageUseCase,
    observeConnectivity: ObserveConnectivityUseCase,
    private val sendPendingOrders: SendPendingOrdersUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(
        ShellState(language = observeLanguage().value, isOnline = observeConnectivity().value),
    )
    val state: StateFlow<ShellState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeConnectivity().collect { online ->
                _state.update { it.copy(isOnline = online) }
                if (online) {
                    viewModelScope.launch {
                        val sent = sendPendingOrders()
                        if (sent > 0) _state.update { if (it.isOnline) it.copy(sentPendingOrders = it.sentPendingOrders + sent) else it }
                    }
                } else {
                    _state.update { it.copy(sentPendingOrders = 0) }
                }
            }
        }
        viewModelScope.launch {
            observeLanguage().collect { language -> _state.update { it.copy(language = language) } }
        }
    }

    fun onEvent(event: ShellEvent) {
        when (event) {
            is ShellEvent.TabSelected -> _state.update { it.copy(selectedTab = event.tab, notificationsOpen = false, cartOpen = false, searchOpen = false) }
            ShellEvent.OpenNotifications -> _state.update { it.copy(notificationsOpen = true) }
            ShellEvent.CloseNotifications -> _state.update { it.copy(notificationsOpen = false) }
            ShellEvent.OpenCart -> _state.update { it.copy(cartOpen = true) }
            ShellEvent.CloseCart -> _state.update { it.copy(cartOpen = false) }
            ShellEvent.OpenSearch -> _state.update { it.copy(searchOpen = true) }
            ShellEvent.DismissBackOnline -> _state.update { it.copy(sentPendingOrders = 0) }
            ShellEvent.CloseSearch -> _state.update { it.copy(searchOpen = false) }
            is ShellEvent.OpenSearchResult -> _state.update {
                it.copy(searchOpen = false, selectedTab = if (event.target is SearchTarget.Product) AppTab.Shop else AppTab.Fleet)
            }
        }
    }
}
