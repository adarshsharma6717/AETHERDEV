package com.sandvik.mysandvik.domain.notifications

enum class NotificationKind { OrderShipped, Quotation, Maintenance, Bulletin, Delivered, General }

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val ageMinutes: Int,
    val isRead: Boolean,
    val kind: NotificationKind = NotificationKind.General,
    val timeLabel: String = "",
)
