package com.sandvik.mysandvik.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.account.Account
import com.sandvik.mysandvik.domain.account.GetAccountsUseCase
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.account.SelectAccountUseCase
import com.sandvik.mysandvik.domain.cart.ObserveCartUseCase
import com.sandvik.mysandvik.domain.home.GetHomeSummaryUseCase
import com.sandvik.mysandvik.domain.home.HomeSummary
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.language.SetLanguageUseCase
import com.sandvik.mysandvik.domain.notifications.ObserveNotificationsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HomeSheet { None, Language, Account }

data class HomeState(
    val account: Account? = null,
    val summary: HomeSummary? = null,
    val language: Language = Language.English,
    val unreadNotifications: Int = 0,
    val cartItemCount: Int = 0,
    val sheet: HomeSheet = HomeSheet.None,
    val accounts: List<Account> = emptyList(),
    val accountQuery: String = "",
) {
    val visibleAccounts: List<Account>
        get() = accounts.filter { it.name.contains(accountQuery.trim(), ignoreCase = true) }
}

sealed interface HomeEvent {
    data object OpenLanguageSheet : HomeEvent
    data object OpenAccountSheet : HomeEvent
    data object DismissSheet : HomeEvent
    data class LanguageSelected(val language: Language) : HomeEvent
    data class AccountSelected(val id: String) : HomeEvent
    data class AccountQueryChanged(val value: String) : HomeEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    observeAccount: ObserveCurrentAccountUseCase,
    private val getHomeSummary: GetHomeSummaryUseCase,
    private val getAccounts: GetAccountsUseCase,
    private val selectAccount: SelectAccountUseCase,
    observeLanguage: ObserveLanguageUseCase,
    private val setLanguage: SetLanguageUseCase,
    observeNotifications: ObserveNotificationsUseCase,
    observeCart: ObserveCartUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(
        HomeState(
            language = observeLanguage().value,
            unreadNotifications = observeNotifications().value.count { !it.isRead },
        ),
    )
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        loadAccounts()
        viewModelScope.launch {
            observeAccount().collectLatest { account ->
                _state.update { it.copy(account = account, summary = null) }
                if (account != null) {
                    val summary = getHomeSummary(account)
                    _state.update { it.copy(summary = summary) }
                }
            }
        }
        viewModelScope.launch {
            observeCart().collect { cart -> _state.update { it.copy(cartItemCount = cart.itemCount) } }
        }
        viewModelScope.launch {
            observeNotifications().collect { list ->
                _state.update { it.copy(unreadNotifications = list.count { n -> !n.isRead }) }
            }
        }
        viewModelScope.launch {
            observeLanguage().collect { language -> _state.update { it.copy(language = language) } }
        }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.OpenLanguageSheet -> _state.update { it.copy(sheet = HomeSheet.Language) }
            HomeEvent.OpenAccountSheet -> openAccountSheet()
            HomeEvent.DismissSheet -> _state.update { it.copy(sheet = HomeSheet.None, accountQuery = "") }
            is HomeEvent.LanguageSelected -> viewModelScope.launch {
                setLanguage(event.language)
                _state.update { it.copy(sheet = HomeSheet.None) }
            }
            is HomeEvent.AccountSelected -> viewModelScope.launch {
                _state.value.accounts.firstOrNull { it.id == event.id }?.let { selectAccount(it) }
                _state.update { it.copy(sheet = HomeSheet.None, accountQuery = "") }
            }
            is HomeEvent.AccountQueryChanged -> _state.update { it.copy(accountQuery = event.value) }
        }
    }

    private fun openAccountSheet() {
        _state.update { it.copy(sheet = HomeSheet.Account) }
        loadAccounts()
    }

    private fun loadAccounts() {
        viewModelScope.launch {
            val accounts = getAccounts()
            _state.update { it.copy(accounts = accounts) }
        }
    }
}
