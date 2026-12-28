package com.sandvik.mysandvik.presentation.offline

import com.sandvik.mysandvik.presentation.cart.CartEvent
import com.sandvik.mysandvik.presentation.cart.CartStep
import com.sandvik.mysandvik.presentation.cart.CartViewModel
import com.sandvik.mysandvik.presentation.cart.CartWorld
import com.sandvik.mysandvik.presentation.more.MoreEvent
import com.sandvik.mysandvik.presentation.shop.ShopEvent
import com.sandvik.mysandvik.presentation.shop.ShopViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import com.sandvik.mysandvik.presentation.shell.ShellEvent
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OfflineOrderTest {
    private val world = CartWorld()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun TestScope.placeOrder(shop: ShopViewModel, cart: CartViewModel, productId: String) {
        shop.onEvent(ShopEvent.ShowProduct(productId))
        advanceUntilIdle()
        shop.onEvent(ShopEvent.AddToCart)
        advanceUntilIdle()
        cart.onEvent(CartEvent.Review)
        cart.onEvent(CartEvent.PlaceOrder)
        advanceUntilIdle()
    }

    @Test
    fun theOfflineBannerFollowsTheConnectivityToggle() = runTest {
        val shell = world.shellViewModel()
        val more = world.moreViewModel()
        advanceUntilIdle()
        assertEquals(true, shell.state.value.isOnline)

        more.onEvent(MoreEvent.SetOnline(false))
        advanceUntilIdle()
        assertEquals(false, shell.state.value.isOnline)

        more.onEvent(MoreEvent.SetOnline(true))
        advanceUntilIdle()
        assertEquals(true, shell.state.value.isOnline)
    }

    @Test
    fun anOrderPlacedOfflineBecomesAPendingOrderAndEmptiesTheCart() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        val more = world.moreViewModel()
        advanceUntilIdle()
        world.connectivity.setOnline(false)

        placeOrder(shop, cart, "p1")

        assertEquals(CartStep.OrderConfirmed, cart.state.value.step)
        assertTrue(cart.state.value.confirmationPending)
        assertTrue(cart.state.value.cart.isEmpty)
        val pending = more.state.value.pendingOrders.single()
        assertEquals(cart.state.value.confirmationReference, pending.reference)
        assertEquals(485_000L, pending.totalMinor)
    }

    @Test
    fun anOrderPlacedOnlineIsNotPending() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        val more = world.moreViewModel()
        advanceUntilIdle()

        placeOrder(shop, cart, "p1")

        assertEquals(false, cart.state.value.confirmationPending)
        assertTrue(more.state.value.pendingOrders.isEmpty())
    }

    @Test
    fun goingBackOnlineSendsAllPendingOrdersAndPublishesANotification() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        val more = world.moreViewModel()
        world.shellViewModel()
        advanceUntilIdle()
        world.connectivity.setOnline(false)
        placeOrder(shop, cart, "p1")
        cart.onEvent(CartEvent.Done)
        placeOrder(shop, cart, "f2")
        assertEquals(2, more.state.value.pendingOrders.size)
        val before = world.notifications.notifications.value.size

        world.connectivity.setOnline(true)
        advanceUntilIdle()

        assertTrue(more.state.value.pendingOrders.isEmpty())
        val notifications = world.notifications.notifications.value
        assertEquals(before + 2, notifications.size)
        val published = notifications.take(2)
        assertTrue(published.all { it.title == "Pending order sent" && !it.isRead })
        assertTrue(published.all { Regex("P-\\d+ was sent as order \\d+\\.").containsMatchIn(it.message) })
    }

    @Test
    fun reconnectingAnnouncesHowManyPendingOrdersWereSentUntilDismissed() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        val shell = world.shellViewModel()
        advanceUntilIdle()
        world.connectivity.setOnline(false)
        placeOrder(shop, cart, "p1")

        world.connectivity.setOnline(true)
        advanceUntilIdle()
        assertEquals(1, shell.state.value.sentPendingOrders)

        shell.onEvent(ShellEvent.DismissBackOnline)
        assertEquals(0, shell.state.value.sentPendingOrders)
    }

    @Test
    fun aPendingOrderCanBeDeletedBeforeItIsSent() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        val more = world.moreViewModel()
        advanceUntilIdle()
        world.connectivity.setOnline(false)
        placeOrder(shop, cart, "p1")
        val reference = more.state.value.pendingOrders.single().reference

        more.onEvent(MoreEvent.DeletePendingOrder(reference))
        advanceUntilIdle()

        assertTrue(more.state.value.pendingOrders.isEmpty())
    }

    @Test
    fun reconnectingWithNothingPendingPublishesNothing() = runTest {
        world.shellViewModel()
        advanceUntilIdle()
        val before = world.notifications.notifications.value.size

        world.connectivity.setOnline(false)
        advanceUntilIdle()
        world.connectivity.setOnline(true)
        advanceUntilIdle()

        assertEquals(before, world.notifications.notifications.value.size)
    }

    @Test
    fun aQuoteRequestIsRefusedOfflineAndKeepsTheCart() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        shop.onEvent(ShopEvent.ShowProduct("p1"))
        advanceUntilIdle()
        shop.onEvent(ShopEvent.AddToCart)
        advanceUntilIdle()
        world.connectivity.setOnline(false)
        advanceUntilIdle()
        assertEquals(false, cart.state.value.isOnline)

        cart.onEvent(CartEvent.Review)
        cart.onEvent(CartEvent.RequestQuote)
        advanceUntilIdle()

        assertEquals(CartStep.Cart, cart.state.value.step)
        assertEquals(false, cart.state.value.cart.isEmpty)
    }
}
