package com.sandvik.mysandvik.domain.notifications

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val ageMinutes: Int,
    val isRead: Boolean,
)
