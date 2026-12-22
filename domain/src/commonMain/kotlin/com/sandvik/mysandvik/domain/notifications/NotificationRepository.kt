package com.sandvik.mysandvik.domain.notifications

import kotlinx.coroutines.flow.StateFlow

/** Newest first. */
interface NotificationRepository {
    val notifications: StateFlow<List<Notification>>
    suspend fun markRead(id: String)
    suspend fun markAllRead()
}
