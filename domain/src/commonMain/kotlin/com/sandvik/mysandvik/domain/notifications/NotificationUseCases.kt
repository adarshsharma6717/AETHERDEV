package com.sandvik.mysandvik.domain.notifications

import kotlinx.coroutines.flow.StateFlow

class ObserveNotificationsUseCase(private val repository: NotificationRepository) {
    operator fun invoke(): StateFlow<List<Notification>> = repository.notifications
}

class MarkNotificationReadUseCase(private val repository: NotificationRepository) {
    suspend operator fun invoke(id: String) = repository.markRead(id)
}

class MarkAllNotificationsReadUseCase(private val repository: NotificationRepository) {
    suspend operator fun invoke() = repository.markAllRead()
}

class PublishNotificationUseCase(private val publisher: NotificationPublisher) {
    suspend operator fun invoke(title: String, message: String) = publisher.publish(title, message)
}
