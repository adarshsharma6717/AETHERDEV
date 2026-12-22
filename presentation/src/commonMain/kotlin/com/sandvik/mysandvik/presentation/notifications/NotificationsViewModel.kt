package com.sandvik.mysandvik.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.notifications.MarkAllNotificationsReadUseCase
import com.sandvik.mysandvik.domain.notifications.MarkNotificationReadUseCase
import com.sandvik.mysandvik.domain.notifications.Notification
import com.sandvik.mysandvik.domain.notifications.ObserveNotificationsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationsState(
    val notifications: List<Notification> = emptyList(),
    val language: Language = Language.English,
) {
    val unreadCount: Int get() = notifications.count { !it.isRead }
}

sealed interface NotificationsEvent {
    data class MarkRead(val id: String) : NotificationsEvent
    data object MarkAllRead : NotificationsEvent
}

class NotificationsViewModel(
    observeNotifications: ObserveNotificationsUseCase,
    private val markRead: MarkNotificationReadUseCase,
    private val markAllRead: MarkAllNotificationsReadUseCase,
    observeLanguage: ObserveLanguageUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(
        NotificationsState(observeNotifications().value, observeLanguage().value),
    )
    val state: StateFlow<NotificationsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeNotifications().collect { list -> _state.update { it.copy(notifications = list) } }
        }
        viewModelScope.launch {
            observeLanguage().collect { language -> _state.update { it.copy(language = language) } }
        }
    }

    fun onEvent(event: NotificationsEvent) {
        viewModelScope.launch {
            when (event) {
                is NotificationsEvent.MarkRead -> markRead(event.id)
                NotificationsEvent.MarkAllRead -> markAllRead()
            }
        }
    }
}
