package com.sandvik.mysandvik.presentation.shop

import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.cart.CartWorld
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ShopViewModelTest {
    private val world = CartWorld()

    private fun shopViewModel(): ShopViewModel = world.shopViewModel()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startsOnTheCategoriesWithTheirProductCounts() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(ShopScreenStep.Categories, state.step)
        assertEquals(4, state.categories.size)
        assertTrue(state.categories.all { it.productCount > 0 })
    }

    @Test
    fun categoriesAdvertiseTheirFullCatalogueSizeNotJustTheSampledProducts() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()

        val kits = viewModel.state.value.categories.first { it.category.id == "kits" }
        assertEquals(248, kits.catalogueCount)
        assertTrue(kits.productCount < kits.catalogueCount)
    }

    @Test
    fun recommendsProductsForTheFleetOnTheCategoriesStep() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()

        val recommended = viewModel.state.value.recommended
        assertTrue(recommended.isNotEmpty())
        assertTrue(recommended.all { it.name.contains("DB120") })
    }

    @Test
    fun addToCartUsesTheQuantityChosenOnTheProductDetail() = runTest {
        world.selectAccount(0)
        val viewModel = shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        viewModel.onEvent(ShopEvent.ShowProduct("k1"))
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.quantity)

        viewModel.onEvent(ShopEvent.IncreaseQuantity)
        viewModel.onEvent(ShopEvent.IncreaseQuantity)
        viewModel.onEvent(ShopEvent.DecreaseQuantity)
        viewModel.onEvent(ShopEvent.AddToCart)
        advanceUntilIdle()

        assertEquals(2, cart.state.value.cart.lines.single().quantity)
    }

    @Test
    fun addingFromTheProductListPutsOneOfThatProductInTheCart() = runTest {
        world.selectAccount(0)
        val viewModel = shopViewModel()
        val cart = world.cartViewModel()
        advanceUntilIdle()
        viewModel.onEvent(ShopEvent.OpenCategory("kits"))
        advanceUntilIdle()

        viewModel.onEvent(ShopEvent.AddProductToCart("k2"))
        advanceUntilIdle()

        val line = cart.state.value.cart.lines.single()
        assertEquals("k2", line.product.id)
        assertEquals(1, line.quantity)
        assertEquals(ShopScreenStep.Products, viewModel.state.value.step)
    }

    @Test
    fun theQuantityCannotDropBelowOneAndResetsForTheNextProduct() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()
        viewModel.onEvent(ShopEvent.ShowProduct("k1"))
        advanceUntilIdle()

        viewModel.onEvent(ShopEvent.DecreaseQuantity)
        assertEquals(1, viewModel.state.value.quantity)

        viewModel.onEvent(ShopEvent.IncreaseQuantity)
        viewModel.onEvent(ShopEvent.ShowProduct("k2"))
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.quantity)
    }

    @Test
    fun openingACategoryListsOnlyItsProducts() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()
        val category = viewModel.state.value.categories.first()

        viewModel.onEvent(ShopEvent.OpenCategory(category.category.id))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(ShopScreenStep.Products, state.step)
        assertEquals(category.category, state.openCategory)
        assertEquals(category.productCount, state.products.size)
        assertTrue(state.products.all { it.categoryId == category.category.id })
    }

    @Test
    fun openingAProductLoadsItsDetailWithSpecifications() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()
        viewModel.onEvent(ShopEvent.OpenCategory(viewModel.state.value.categories.first().category.id))
        advanceUntilIdle()
        val listed = viewModel.state.value.products.first()

        viewModel.onEvent(ShopEvent.OpenProduct(listed.id))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(ShopScreenStep.Detail, state.step)
        assertEquals(listed.id, state.product?.id)
        assertTrue(state.product!!.specifications.isNotEmpty())
    }

    @Test
    fun backWalksFromDetailToProductsToCategories() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()
        viewModel.onEvent(ShopEvent.OpenCategory(viewModel.state.value.categories.first().category.id))
        advanceUntilIdle()
        viewModel.onEvent(ShopEvent.OpenProduct(viewModel.state.value.products.first().id))
        advanceUntilIdle()

        viewModel.onEvent(ShopEvent.Back)
        assertEquals(ShopScreenStep.Products, viewModel.state.value.step)
        assertNull(viewModel.state.value.product)

        viewModel.onEvent(ShopEvent.Back)
        assertEquals(ShopScreenStep.Categories, viewModel.state.value.step)
        assertNull(viewModel.state.value.openCategory)
    }

    @Test
    fun aProductShownFromOutsideTheShopGoesBackToTheCategories() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()
        viewModel.onEvent(ShopEvent.OpenCategory(viewModel.state.value.categories.first().category.id))
        advanceUntilIdle()

        viewModel.onEvent(ShopEvent.ShowProduct("f2"))
        advanceUntilIdle()
        assertEquals("f2", viewModel.state.value.product?.id)

        viewModel.onEvent(ShopEvent.Back)
        assertEquals(ShopScreenStep.Categories, viewModel.state.value.step)
    }

    @Test
    fun aSlowProductLoadCannotOverwriteALaterOne() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()
        viewModel.onEvent(ShopEvent.OpenCategory(viewModel.state.value.categories.first().category.id))
        advanceUntilIdle()
        val (first, second) = viewModel.state.value.products

        viewModel.onEvent(ShopEvent.OpenProduct(first.id))
        viewModel.onEvent(ShopEvent.Back)
        viewModel.onEvent(ShopEvent.OpenProduct(second.id))
        advanceUntilIdle()

        assertEquals(second.id, viewModel.state.value.product?.id)
        assertEquals(false, viewModel.state.value.isLoading)
    }

    @Test
    fun backDuringALoadStopsTheLoading() = runTest {
        val viewModel = shopViewModel()
        advanceUntilIdle()

        viewModel.onEvent(ShopEvent.OpenCategory(viewModel.state.value.categories.first().category.id))
        viewModel.onEvent(ShopEvent.Back)
        advanceUntilIdle()

        assertEquals(ShopScreenStep.Categories, viewModel.state.value.step)
        assertEquals(false, viewModel.state.value.isLoading)
    }

    @Test
    fun followsTheSelectedLanguage() = runTest {
        val viewModel = shopViewModel()
        world.languages.select(Language.Swedish)
        advanceUntilIdle()

        assertEquals(Language.Swedish, viewModel.state.value.language)
    }
}
