package com.sandvik.mysandvik.presentation.notifications

import com.sandvik.mysandvik.data.mock.language.InMemoryLanguageRepository
import com.sandvik.mysandvik.data.mock.notifications.InMemoryNotificationRepository
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.notifications.MarkAllNotificationsReadUseCase
import com.sandvik.mysandvik.domain.notifications.MarkNotificationReadUseCase
import com.sandvik.mysandvik.domain.notifications.ObserveNotificationsUseCase

fun notificationsViewModel(
    notifications: InMemoryNotificationRepository = InMemoryNotificationRepository(),
    languages: InMemoryLanguageRepository = InMemoryLanguageRepository(),
): NotificationsViewModel = NotificationsViewModel(
    observeNotifications = ObserveNotificationsUseCase(notifications),
    markRead = MarkNotificationReadUseCase(notifications),
    markAllRead = MarkAllNotificationsReadUseCase(notifications),
    observeLanguage = ObserveLanguageUseCase(languages),
)
