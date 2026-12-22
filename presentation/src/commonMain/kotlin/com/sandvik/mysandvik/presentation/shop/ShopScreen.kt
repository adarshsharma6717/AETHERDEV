package com.sandvik.mysandvik.presentation.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.ButtonStyle
import com.sandvik.mysandvik.designsystem.components.SandvikButton
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.shop.Product
import com.sandvik.mysandvik.domain.shop.ProductCategorySummary
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ShopScreen(onOpenCart: () -> Unit, viewModel: ShopViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    ShopContent(state, viewModel::onEvent, onOpenCart)
}

@Composable
fun ShopContent(state: ShopState, onEvent: (ShopEvent) -> Unit, onOpenCart: () -> Unit) {
    val colors = SandvikTheme.colors
    val language = state.language
    Column(Modifier.fillMaxSize().background(colors.background)) {
        when (state.step) {
            ShopScreenStep.Categories -> {
                ScreenHeader(language.text(Str.TabShop), onBack = null, cartItemCount = state.cartItemCount, onOpenCart = onOpenCart)
                Categories(state.categories, language) { onEvent(ShopEvent.OpenCategory(it)) }
            }
            ShopScreenStep.Products -> {
                ScreenHeader(state.openCategory?.name.orEmpty(), onBack = { onEvent(ShopEvent.Back) }, cartItemCount = state.cartItemCount, onOpenCart = onOpenCart)
                ProductList(state.products) { onEvent(ShopEvent.OpenProduct(it)) }
            }
            ShopScreenStep.Detail -> {
                ScreenHeader(state.openCategory?.name.orEmpty(), onBack = { onEvent(ShopEvent.Back) }, cartItemCount = state.cartItemCount, onOpenCart = onOpenCart)
                state.product?.let { ProductDetail(it, language) { onEvent(ShopEvent.AddToCart) } }
            }
        }
    }
}

@Composable
private fun ScreenHeader(title: String, onBack: (() -> Unit)?, cartItemCount: Int, onOpenCart: () -> Unit) {
    val colors = SandvikTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 58.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(colors.white).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { SandvikIconImage(SandvikIcon.ChevronLeft, colors.black, size = 22.dp) }
        }
        BasicText(title, style = SandvikTheme.typography.title.copy(color = colors.black), modifier = Modifier.weight(1f))
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(colors.white).clickable(onClick = onOpenCart),
            contentAlignment = Alignment.Center,
        ) {
            SandvikIconImage(SandvikIcon.Cart, colors.black, size = 22.dp)
            if (cartItemCount > 0) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(18.dp).background(colors.sand, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { BasicText(cartItemCount.toString(), style = SandvikTheme.typography.footnoteStrong.copy(color = colors.white)) }
            }
        }
    }
}

@Composable
private fun Categories(categories: List<ProductCategorySummary>, language: Language, onOpen: (String) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BasicText(language.text(Str.BrowseCategories), style = type.footnoteStrong.copy(color = colors.textSecondary))
        categories.forEach { summary ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.white)
                    .clickable { onOpen(summary.category.id) }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(40.dp).background(colors.sandTint, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) { SandvikIconImage(SandvikIcon.Package, colors.sand, size = 22.dp) }
                Column(Modifier.weight(1f)) {
                    BasicText(summary.category.name, style = type.bodyStrong.copy(color = colors.black))
                    BasicText(
                        language.text(Str.ProductsCount, summary.productCount.toString()),
                        style = type.footnote.copy(color = colors.textSecondary),
                    )
                }
                SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
            }
        }
    }
}

@Composable
private fun ProductList(products: List<Product>, onOpen: (String) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        products.forEach { product ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.white)
                    .clickable { onOpen(product.id) }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BasicText(product.name, style = type.bodyStrong.copy(color = colors.black))
                    BasicText(product.partNumber, style = type.footnote.copy(color = colors.textSecondary))
                    BasicText(
                        formatMoney(product.priceMinor, product.currency),
                        style = type.footnoteStrong.copy(color = colors.black),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
            }
        }
    }
}

@Composable
private fun ProductDetail(product: Product, language: Language, onAddToCart: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BasicText(product.name, style = type.heading.copy(color = colors.black))
            BasicText(
                "${language.text(Str.PartNumber)} ${product.partNumber}",
                style = type.footnote.copy(color = colors.textSecondary),
            )
            BasicText(product.description, style = type.body.copy(color = colors.textSecondary))
            BasicText(
                formatMoney(product.priceMinor, product.currency),
                style = type.bodyLarge.copy(color = colors.black),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BasicText(language.text(Str.Specifications), style = type.heading.copy(color = colors.black))
            product.specifications.forEach { spec ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    BasicText(spec.label, style = type.body.copy(color = colors.textSecondary))
                    BasicText(spec.value, style = type.bodyStrong.copy(color = colors.black))
                }
            }
        }
        SandvikButton(language.text(Str.AddToCart), onClick = onAddToCart, modifier = Modifier.fillMaxWidth(), style = ButtonStyle.Primary)
    }
}
