package com.sandvik.mysandvik.presentation.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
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
)

sealed interface ShellEvent {
    data class TabSelected(val tab: AppTab) : ShellEvent
    data object OpenNotifications : ShellEvent
    data object CloseNotifications : ShellEvent
    data object OpenCart : ShellEvent
    data object CloseCart : ShellEvent
}

class ShellViewModel(observeLanguage: ObserveLanguageUseCase) : ViewModel() {
    private val _state = MutableStateFlow(ShellState(language = observeLanguage().value))
    val state: StateFlow<ShellState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeLanguage().collect { language -> _state.update { it.copy(language = language) } }
        }
    }

    fun onEvent(event: ShellEvent) {
        when (event) {
            is ShellEvent.TabSelected -> _state.update { it.copy(selectedTab = event.tab) }
            ShellEvent.OpenNotifications -> _state.update { it.copy(notificationsOpen = true) }
            ShellEvent.CloseNotifications -> _state.update { it.copy(notificationsOpen = false) }
            ShellEvent.OpenCart -> _state.update { it.copy(cartOpen = true) }
            ShellEvent.CloseCart -> _state.update { it.copy(cartOpen = false) }
        }
    }
}
