package com.sandvik.mysandvik.presentation.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.SandvikButton
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.shop.Product
import com.sandvik.mysandvik.domain.shop.ProductCategorySummary
import com.sandvik.mysandvik.presentation.cart.QuantityStepper
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ShopScreen(onOpenCart: () -> Unit, onOpenSearch: () -> Unit, viewModel: ShopViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    ShopContent(state, viewModel::onEvent, onOpenCart, onOpenSearch)
}

@Composable
fun ShopContent(state: ShopState, onEvent: (ShopEvent) -> Unit, onOpenCart: () -> Unit, onOpenSearch: () -> Unit = {}) {
    val colors = SandvikTheme.colors
    val language = state.language
    Column(Modifier.fillMaxSize().background(colors.background)) {
        when (state.step) {
            ShopScreenStep.Categories -> Home(state, onEvent, onOpenCart, onOpenSearch)
            ShopScreenStep.Products -> {
                NavigationHeader(state.openCategory?.name.orEmpty(), onBack = { onEvent(ShopEvent.Back) }, onOpenCart = onOpenCart)
                ProductList(state, onEvent)
            }
            ShopScreenStep.Detail -> {
                NavigationHeader(language.text(Str.Product), onBack = { onEvent(ShopEvent.Back) }, onOpenCart = onOpenCart)
                state.product?.let { ProductDetail(it, state.quantity, language, onEvent) }
            }
        }
    }
}

@Composable
private fun NavigationHeader(title: String, onBack: () -> Unit, onOpenCart: () -> Unit) {
    val colors = SandvikTheme.colors
    Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 58.dp, bottom = 12.dp).height(40.dp)) {
        Box(Modifier.align(Alignment.CenterStart).size(40.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
            SandvikIconImage(SandvikIcon.ChevronLeft, colors.black, size = 24.dp)
        }
        BasicText(
            title,
            style = SandvikTheme.typography.heading.copy(color = colors.black, textAlign = TextAlign.Center),
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 48.dp),
            maxLines = 1,
        )
        Box(Modifier.align(Alignment.CenterEnd).size(40.dp).clip(CircleShape).clickable(onClick = onOpenCart), contentAlignment = Alignment.Center) {
            SandvikIconImage(SandvikIcon.Cart, colors.black, size = 24.dp)
        }
    }
}

@Composable
private fun Home(state: ShopState, onEvent: (ShopEvent) -> Unit, onOpenCart: () -> Unit, onOpenSearch: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 58.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText(language.text(Str.TabShop), style = type.largeTitle.copy(color = colors.black), modifier = Modifier.weight(1f))
            Box(Modifier.size(44.dp).clip(CircleShape).background(colors.white).clickable(onClick = onOpenCart), contentAlignment = Alignment.Center) {
                SandvikIconImage(SandvikIcon.Cart, colors.black, size = 24.dp)
                if (state.cartItemCount > 0) {
                    Box(Modifier.align(Alignment.TopEnd).size(18.dp).background(colors.red, CircleShape), contentAlignment = Alignment.Center) {
                        BasicText(state.cartItemCount.toString(), style = type.footnoteStrong.copy(color = colors.white))
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).background(colors.white).clickable(onClick = onOpenSearch).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SandvikIconImage(SandvikIcon.Search, colors.textSecondary, size = 20.dp)
            BasicText(language.text(Str.SearchPartsComponents), style = type.body.copy(color = colors.textTertiary), modifier = Modifier.weight(1f))
            SandvikIconImage(SandvikIcon.Scan, colors.black, size = 22.dp)
        }
        // Kit finder, Templates, Quotations and Orders are shown as designed but are not wired up yet.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickLink(Modifier.weight(1f), SandvikIcon.Kit, language.text(Str.KitFinder))
            QuickLink(Modifier.weight(1f), SandvikIcon.File, language.text(Str.Templates))
            QuickLink(Modifier.weight(1f), SandvikIcon.Tag, language.text(Str.Quotations))
            QuickLink(Modifier.weight(1f), SandvikIcon.Package, language.text(Str.Orders))
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText(language.text(Str.Categories), style = type.heading.copy(color = colors.black), modifier = Modifier.weight(1f))
            BasicText(language.text(Str.CategoriesAll), style = type.body.copy(color = colors.blue))
        }
        state.categories.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { summary ->
                    CategoryCard(summary, language, Modifier.weight(1f)) { onEvent(ShopEvent.OpenCategory(summary.category.id)) }
                }
                if (pair.size == 1) Box(Modifier.weight(1f))
            }
        }
        Row(
            Modifier.fillMaxWidth().background(colors.black, RoundedCornerShape(16.dp)).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BasicText(language.text(Str.Promotion), style = type.caption.copy(color = colors.sand))
                BasicText(language.text(Str.PromotionTitle), style = type.bodyLarge.copy(color = colors.white))
                BasicText(language.text(Str.PromotionValidUntil), style = type.footnote.copy(color = colors.textOnDarkSecondary))
            }
            SandvikIconImage(SandvikIcon.ChevronRight, colors.white, size = 20.dp)
        }
        if (state.recommended.isNotEmpty()) {
            BasicText(language.text(Str.RecommendedForFleet), style = type.heading.copy(color = colors.black))
            state.recommended.forEach { product -> ProductCard(product, language, onEvent) }
        }
        Box(Modifier.height(8.dp))
    }
}

@Composable
private fun QuickLink(modifier: Modifier, icon: SandvikIcon, label: String) {
    val colors = SandvikTheme.colors
    Column(
        modifier.height(74.dp).clip(RoundedCornerShape(14.dp)).background(colors.white),
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SandvikIconImage(icon, colors.black, size = 22.dp)
        BasicText(label, style = SandvikTheme.typography.footnoteStrong.copy(color = colors.black), maxLines = 1)
    }
}

private fun categoryIcon(id: String) = when (id) {
    "kits" -> SandvikIcon.Kit
    "drilling" -> SandvikIcon.Wrench
    "filters" -> SandvikIcon.Filter
    else -> SandvikIcon.Package
}

@Composable
private fun CategoryCard(summary: ProductCategorySummary, language: Language, modifier: Modifier, onOpen: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(colors.white).clickable(onClick = onOpen).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(Modifier.size(40.dp).background(colors.sandTint, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            SandvikIconImage(categoryIcon(summary.category.id), colors.sand, size = 22.dp)
        }
        BasicText(summary.category.name, style = type.bodyStrong.copy(color = colors.black), modifier = Modifier.padding(top = 30.dp))
        BasicText(
            language.text(Str.CatalogueItems, formatCount(summary.catalogueCount)),
            style = type.footnote.copy(color = colors.textSecondary),
        )
    }
}

private fun formatCount(count: Int): String = count.toString().reversed().chunked(3).joinToString(",").reversed()

@Composable
private fun Chip(label: String, dark: Boolean = false, icon: SandvikIcon? = null) {
    val colors = SandvikTheme.colors
    Row(
        Modifier.height(36.dp).clip(RoundedCornerShape(18.dp)).background(if (dark) colors.black else colors.white).padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) SandvikIconImage(icon, colors.white, size = 16.dp)
        BasicText(label, style = SandvikTheme.typography.footnoteStrong.copy(color = if (dark) colors.white else colors.black), maxLines = 1)
    }
}

@Composable
private fun ColumnScope.ProductList(state: ShopState, onEvent: (ShopEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val language = state.language
    val total = state.categories.firstOrNull { it.category.id == state.openCategory?.id }?.catalogueCount ?: state.products.size
    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // The filter and sort chips are shown as designed; they do not change the list yet.
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(language.text(Str.FiltersCount, "2"), dark = true, icon = SandvikIcon.Filter)
            Chip(language.text(Str.SortRelevance))
            Chip(language.text(Str.FitsMachine))
        }
        BasicText(
            language.text(Str.ShowingRange, state.products.size.toString(), formatCount(total)),
            style = SandvikTheme.typography.footnote.copy(color = colors.textSecondary),
        )
        state.products.forEach { product -> ProductCard(product, language, onEvent) }
        Box(Modifier.height(8.dp))
    }
}

@Composable
private fun ProductCard(product: Product, language: Language, onEvent: (ShopEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable { onEvent(ShopEvent.OpenProduct(product.id)) }.padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)).background(colors.background), contentAlignment = Alignment.Center) {
            SandvikIconImage(SandvikIcon.Package, colors.textSecondary, size = 28.dp)
        }
        Column(Modifier.weight(1f).height(84.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(product.name.uppercase(), style = type.footnoteStrong.copy(color = colors.black), maxLines = 2)
                BasicText(language.text(Str.ItemNumber, product.partNumber), style = type.footnote.copy(color = colors.textSecondary))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BasicText(formatMoney(product.priceMinor, product.currency), style = type.bodyStrong.copy(color = colors.sand))
                Row(
                    Modifier.height(32.dp).clip(RoundedCornerShape(8.dp)).background(colors.blue).clickable { onEvent(ShopEvent.AddProductToCart(product.id)) }.padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SandvikIconImage(SandvikIcon.Plus, Color.White, size = 14.dp)
                    BasicText(language.text(Str.AddShort), style = type.footnoteStrong.copy(color = Color.White))
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.ProductDetail(product: Product, quantity: Int, language: Language, onEvent: (ShopEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val group = product.specifications.firstOrNull { it.label == "Group" }?.value
    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(20.dp)).background(colors.white),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SandvikIconImage(SandvikIcon.Package, colors.textSecondary, size = 64.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(6.dp).background(colors.black, CircleShape))
                Box(Modifier.size(6.dp).background(colors.border, CircleShape))
                Box(Modifier.size(6.dp).background(colors.border, CircleShape))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BasicText(product.name.uppercase(), style = type.heading.copy(color = colors.black))
            BasicText(
                language.text(Str.ItemNumber, product.partNumber) + (group?.let { " · $it" } ?: ""),
                style = type.footnote.copy(color = colors.textSecondary),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).background(colors.textSecondary, CircleShape))
                BasicText(language.text(Str.CheckAvailability), style = type.footnoteStrong.copy(color = colors.textSecondary))
            }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BasicText(language.text(Str.NetPrice), style = type.footnote.copy(color = colors.textSecondary))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                BasicText(formatMoney(product.priceMinor, product.currency), style = type.title.copy(color = colors.sand))
                BasicText(language.text(Str.EachExclVat), style = type.footnote.copy(color = colors.textSecondary), modifier = Modifier.padding(bottom = 3.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                SandvikIconImage(SandvikIcon.Calendar, colors.blue, size = 18.dp)
                BasicText(language.text(Str.CheckExpectedDelivery), style = type.body.copy(color = colors.blue))
            }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BasicText(language.text(Str.Details), style = type.heading.copy(color = colors.black))
            product.specifications.forEach { spec ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    BasicText(spec.label, style = type.body.copy(color = colors.textSecondary))
                    BasicText(spec.value, style = type.body.copy(color = colors.black))
                }
            }
        }
        Box(Modifier.height(8.dp))
    }
    Row(
        Modifier.fillMaxWidth().background(colors.white).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuantityStepper(quantity, onMinus = { onEvent(ShopEvent.DecreaseQuantity) }, onPlus = { onEvent(ShopEvent.IncreaseQuantity) })
        SandvikButton(language.text(Str.AddToCart), onClick = { onEvent(ShopEvent.AddToCart) }, modifier = Modifier.weight(1f))
    }
}
