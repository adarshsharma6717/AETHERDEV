package com.sandvik.mysandvik.domain.notifications

/** Lets other features, such as sending Pending Orders, add a notification for the User. */
interface NotificationPublisher {
    suspend fun publish(title: String, message: String)
}
