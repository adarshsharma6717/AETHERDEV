package com.sandvik.mysandvik.domain.home

/** Percentages of the fleet by status; the three values add up to 100. */
data class FleetOverview(val activePercent: Int, val inactivePercent: Int, val onOrderPercent: Int)

enum class RecentOrderStatus { Shipped, Pending }

data class RecentOrder(val title: String, val detail: String, val status: RecentOrderStatus, val isQuoteRequest: Boolean)

data class Promotion(val title: String, val validUntil: String)

data class HomeSummary(
    val userFirstName: String,
    val offlineSyncedMinutesAgo: Int,
    val unreadNotifications: Int,
    val cartItems: Int,
    val fleet: FleetOverview,
    val recentOrders: List<RecentOrder>,
    val promotion: Promotion,
)
