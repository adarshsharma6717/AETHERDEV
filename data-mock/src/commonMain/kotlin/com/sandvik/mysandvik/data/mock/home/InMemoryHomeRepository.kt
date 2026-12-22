package com.sandvik.mysandvik.data.mock.home

import com.sandvik.mysandvik.domain.account.Account
import com.sandvik.mysandvik.domain.home.FleetOverview
import com.sandvik.mysandvik.domain.home.HomeRepository
import com.sandvik.mysandvik.domain.home.HomeSummary
import com.sandvik.mysandvik.domain.home.Promotion
import com.sandvik.mysandvik.domain.home.RecentOrder
import com.sandvik.mysandvik.domain.home.RecentOrderStatus
import kotlinx.coroutines.delay

class InMemoryHomeRepository(private val latencyMillis: Long = 200) : HomeRepository {
    override suspend fun summaryFor(account: Account): HomeSummary {
        delay(latencyMillis)
        return if (account.id == "mponeng") MPONENG else SOUTH_DEEP
    }

    private companion object {
        val PROMOTION = Promotion("15% off DB120 maintenance kits", "Valid until 31 Dec 2026")

        val SOUTH_DEEP = HomeSummary(
            userFirstName = "Anna",
            offlineSyncedMinutesAgo = 5,
            unreadNotifications = 3,
            cartItems = 2,
            fleet = FleetOverview(activePercent = 71, inactivePercent = 22, onOrderPercent = 6),
            recentOrders = listOf(
                RecentOrder("Order 4500229871", "2 lines · 29,467.66 ZAR", RecentOrderStatus.Shipped, isQuoteRequest = false),
                RecentOrder("Quote Request Q-2026-0412", "5 lines · awaiting approval", RecentOrderStatus.Pending, isQuoteRequest = true),
            ),
            promotion = PROMOTION,
        )

        // The Figma H1b frame could not be read in detail, so these figures are invented.
        val MPONENG = HomeSummary(
            userFirstName = "Anna",
            offlineSyncedMinutesAgo = 5,
            unreadNotifications = 1,
            cartItems = 0,
            fleet = FleetOverview(activePercent = 64, inactivePercent = 28, onOrderPercent = 8),
            recentOrders = listOf(
                RecentOrder("Order 4500231504", "4 lines · 61,120.00 ZAR", RecentOrderStatus.Shipped, isQuoteRequest = false),
                RecentOrder("Quote Request Q-2026-0431", "3 lines · awaiting approval", RecentOrderStatus.Pending, isQuoteRequest = true),
            ),
            promotion = PROMOTION,
        )
    }
}
