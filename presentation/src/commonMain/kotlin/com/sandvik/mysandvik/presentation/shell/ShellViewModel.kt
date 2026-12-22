package com.sandvik.mysandvik.presentation.shell

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTab { Home, Shop, Fleet, More }

data class ShellState(val selectedTab: AppTab = AppTab.Home)

sealed interface ShellEvent {
    data class TabSelected(val tab: AppTab) : ShellEvent
}

class ShellViewModel : ViewModel() {
    private val _state = MutableStateFlow(ShellState())
    val state: StateFlow<ShellState> = _state.asStateFlow()

    fun onEvent(event: ShellEvent) {
        when (event) {
            is ShellEvent.TabSelected -> _state.update { it.copy(selectedTab = event.tab) }
        }
    }
}
