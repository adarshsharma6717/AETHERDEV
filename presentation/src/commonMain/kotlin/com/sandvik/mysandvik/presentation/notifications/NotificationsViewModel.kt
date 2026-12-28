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

enum class NotificationFilter { All, Unread }

enum class NotificationDay { Today, Yesterday, Earlier }

data class NotificationSection(val day: NotificationDay, val items: List<Notification>)

data class NotificationsState(
    val notifications: List<Notification> = emptyList(),
    val language: Language = Language.English,
    val filter: NotificationFilter = NotificationFilter.All,
) {
    val unreadCount: Int get() = notifications.count { !it.isRead }

    val sections: List<NotificationSection>
        get() = notifications
            .filter { filter == NotificationFilter.All || !it.isRead }
            .groupBy {
                when {
                    it.ageMinutes < MINUTES_PER_DAY -> NotificationDay.Today
                    it.ageMinutes < 2 * MINUTES_PER_DAY -> NotificationDay.Yesterday
                    else -> NotificationDay.Earlier
                }
            }
            .map { (day, items) -> NotificationSection(day, items) }
            .sortedBy { it.day }

    private companion object {
        const val MINUTES_PER_DAY = 1_440
    }
}

sealed interface NotificationsEvent {
    data class MarkRead(val id: String) : NotificationsEvent
    data object MarkAllRead : NotificationsEvent
    data class SetFilter(val filter: NotificationFilter) : NotificationsEvent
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
        if (event is NotificationsEvent.SetFilter) {
            _state.update { it.copy(filter = event.filter) }
            return
        }
        viewModelScope.launch {
            when (event) {
                is NotificationsEvent.MarkRead -> markRead(event.id)
                NotificationsEvent.MarkAllRead -> markAllRead()
                is NotificationsEvent.SetFilter -> Unit
            }
        }
    }
}
