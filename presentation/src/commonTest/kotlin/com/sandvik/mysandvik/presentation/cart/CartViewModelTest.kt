package com.sandvik.mysandvik.presentation.cart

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
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CartViewModelTest {
    private val world = CartWorld()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun TestScope.addFromShop(shop: ShopViewModel, productId: String) {
        shop.onEvent(ShopEvent.OpenCategory(shop.state.value.categories.first { c -> c.category.id == productId.categoryId() }.category.id))
        advanceUntilIdle()
        shop.onEvent(ShopEvent.OpenProduct(productId))
        advanceUntilIdle()
        shop.onEvent(ShopEvent.AddToCart)
        advanceUntilIdle()
    }

    private fun String.categoryId() = when (first()) {
        'p' -> "drilling"
        'w' -> "wear"
        'f' -> "filters"
        'h' -> "hydraulics"
        else -> "kits"
    }

    @Test
    fun addingTheSameProductTwiceIncreasesItsQuantityAndTheTotals() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()

        addFromShop(shop, "p1")
        shop.onEvent(ShopEvent.AddToCart)
        advanceUntilIdle()

        val lines = cart.state.value.cart.lines
        assertEquals(1, lines.size)
        assertEquals(2, lines.single().quantity)
        assertEquals(2 * 485_000L, cart.state.value.cart.totalMinor)
        assertEquals(2, shop.state.value.cartItemCount)
    }

    @Test
    fun quantitiesCanBeChangedAndItemsRemovedWithCorrectTotals() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")
        addFromShop(shop, "f2")

        cart.onEvent(CartEvent.Increase("p1"))
        cart.onEvent(CartEvent.Increase("p1"))
        advanceUntilIdle()
        assertEquals(3 * 485_000L + 94_000L, cart.state.value.cart.totalMinor)

        cart.onEvent(CartEvent.Decrease("p1"))
        advanceUntilIdle()
        assertEquals(2 * 485_000L + 94_000L, cart.state.value.cart.totalMinor)

        cart.onEvent(CartEvent.Remove("p1"))
        advanceUntilIdle()
        assertEquals(listOf("f2"), cart.state.value.cart.lines.map { it.product.id })
        assertEquals(94_000L, cart.state.value.cart.totalMinor)
    }

    @Test
    fun decreasingTheLastUnitRemovesTheLine() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")

        cart.onEvent(CartEvent.Decrease("p1"))
        advanceUntilIdle()

        assertTrue(cart.state.value.cart.isEmpty)
    }

    @Test
    fun anEmptyCartCannotBeReviewed() = runTest {
        world.selectAccount(0)
        val cart = world.cartViewModel()
        advanceUntilIdle()

        cart.onEvent(CartEvent.Review)

        assertEquals(CartStep.Cart, cart.state.value.step)
    }

    @Test
    fun placingAnOrderShowsItsConfirmationAndEmptiesTheCart() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")

        cart.onEvent(CartEvent.Review)
        assertEquals(CartStep.Review, cart.state.value.step)
        cart.onEvent(CartEvent.PlaceOrder)
        assertTrue(cart.state.value.isSubmitting)
        advanceUntilIdle()

        assertEquals(CartStep.OrderConfirmed, cart.state.value.step)
        assertNotNull(cart.state.value.confirmationReference)
        assertTrue(cart.state.value.cart.isEmpty)
        assertEquals(0, shop.state.value.cartItemCount)
    }

    @Test
    fun submittingAQuoteRequestHasItsOwnConfirmationAndEmptiesTheCart() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")

        cart.onEvent(CartEvent.Review)
        cart.onEvent(CartEvent.RequestQuote)
        advanceUntilIdle()

        assertEquals(CartStep.QuoteConfirmed, cart.state.value.step)
        assertTrue(cart.state.value.confirmationReference!!.startsWith("Q-"))
        assertTrue(cart.state.value.cart.isEmpty)
    }

    @Test
    fun orderAndQuoteRequestReferencesDiffer() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()

        addFromShop(shop, "p1")
        cart.onEvent(CartEvent.Review)
        cart.onEvent(CartEvent.PlaceOrder)
        advanceUntilIdle()
        val orderReference = cart.state.value.confirmationReference
        cart.onEvent(CartEvent.Done)

        addFromShop(shop, "p1")
        cart.onEvent(CartEvent.Review)
        cart.onEvent(CartEvent.RequestQuote)
        advanceUntilIdle()

        assertNotNull(orderReference)
        assertTrue(orderReference != cart.state.value.confirmationReference)
    }

    @Test
    fun theConfirmationKeepsTheOrderTotalAndPoNumberAfterTheCartIsEmptied() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")
        val total = cart.state.value.cart.totalMinor

        cart.onEvent(CartEvent.Review)
        cart.onEvent(CartEvent.SetPoNumber("PO-2026-1184"))
        cart.onEvent(CartEvent.PlaceOrder)
        advanceUntilIdle()

        assertEquals(total, cart.state.value.confirmationTotalMinor)
        assertEquals("PO-2026-1184", cart.state.value.confirmationPoNumber)
        cart.onEvent(CartEvent.Done)
        assertEquals("", cart.state.value.poNumber)
    }

    @Test
    fun requestQuoteFromTheCartOpensCheckoutOnTheQuoteTab() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")

        cart.onEvent(CartEvent.StartQuote)
        assertEquals(CartStep.Review, cart.state.value.step)
        assertEquals(CheckoutMode.Quote, cart.state.value.mode)
        cart.onEvent(CartEvent.SelectMode(CheckoutMode.Order))
        assertEquals(CheckoutMode.Order, cart.state.value.mode)
    }

    @Test
    fun checkoutShowsTheSelectedAccountAsTheDeliveryAddress() = runTest {
        val account = world.selectAccount(0)
        val cart = world.cartViewModel()
        advanceUntilIdle()

        assertEquals(account, cart.state.value.account)
    }

    @Test
    fun tappingPlaceOrderTwiceOnlyPlacesOneOrder() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")
        cart.onEvent(CartEvent.Review)

        cart.onEvent(CartEvent.PlaceOrder)
        cart.onEvent(CartEvent.RequestQuote)
        advanceUntilIdle()

        assertEquals(CartStep.OrderConfirmed, cart.state.value.step)
    }

    @Test
    fun doneReturnsToAnEmptyCart() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")
        cart.onEvent(CartEvent.Review)
        cart.onEvent(CartEvent.PlaceOrder)
        advanceUntilIdle()

        cart.onEvent(CartEvent.Done)

        assertEquals(CartStep.Cart, cart.state.value.step)
        assertEquals(null, cart.state.value.confirmationReference)
    }

    @Test
    fun switchingAccountDoesNotLeakTheOtherAccountsCart() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")
        assertEquals(1, cart.state.value.cart.itemCount)

        world.selectAccount(1)
        advanceUntilIdle()
        assertTrue(cart.state.value.cart.isEmpty)
        assertEquals(0, shop.state.value.cartItemCount)

        addFromShop(shop, "f2")
        assertEquals(listOf("f2"), cart.state.value.cart.lines.map { it.product.id })

        world.selectAccount(0)
        advanceUntilIdle()
        assertEquals(listOf("p1"), cart.state.value.cart.lines.map { it.product.id })
    }

    @Test
    fun editsMadeWhileSubmittingAreIgnored() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")
        cart.onEvent(CartEvent.Review)
        cart.onEvent(CartEvent.PlaceOrder)

        cart.onEvent(CartEvent.Increase("p1"))
        cart.onEvent(CartEvent.Remove("p1"))
        advanceUntilIdle()

        assertEquals(CartStep.OrderConfirmed, cart.state.value.step)
        assertTrue(cart.state.value.cart.isEmpty)
    }

    @Test
    fun switchingAccountDuringReviewReturnsToTheCart() = runTest {
        world.selectAccount(0)
        val shop = world.shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        addFromShop(shop, "p1")
        cart.onEvent(CartEvent.Review)

        world.selectAccount(1)
        advanceUntilIdle()

        assertEquals(CartStep.Cart, cart.state.value.step)
    }
}
