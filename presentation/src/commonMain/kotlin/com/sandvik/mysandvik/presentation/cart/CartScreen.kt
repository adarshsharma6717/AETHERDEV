package com.sandvik.mysandvik.presentation.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.ButtonStyle
import com.sandvik.mysandvik.designsystem.components.SandvikButton
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.cart.CartLine
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text
import com.sandvik.mysandvik.presentation.shop.formatMoney
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CartScreen(onClose: () -> Unit, viewModel: CartViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    CartContent(state, viewModel::onEvent, onClose)
}

@Composable
fun CartContent(state: CartState, onEvent: (CartEvent) -> Unit, onClose: () -> Unit) {
    val colors = SandvikTheme.colors
    val language = state.language
    Column(Modifier.fillMaxSize().background(colors.background).pointerInput(Unit) {}) {
        when (state.step) {
            CartStep.Cart -> {
                Header(language.text(Str.CartTitle), onBack = onClose)
                if (state.cart.isEmpty) EmptyCart(language, onClose)
                else CartLines(state, onEvent)
            }
            CartStep.Review -> {
                Header(language.text(Str.ReviewOrder), onBack = { onEvent(CartEvent.BackToCart) })
                Review(state, onEvent)
            }
            CartStep.OrderConfirmed -> Confirmation(
                language.text(if (state.confirmationPending) Str.OrderSavedTitle else Str.OrderPlacedTitle),
                language.text(
                    if (state.confirmationPending) Str.OrderSavedMessage else Str.OrderPlacedMessage,
                    state.confirmationReference.orEmpty(),
                ),
                language.text(Str.BackToShop),
            ) { onEvent(CartEvent.Done); onClose() }
            CartStep.QuoteConfirmed -> Confirmation(
                language.text(Str.QuoteSubmittedTitle),
                language.text(Str.QuoteSubmittedMessage, state.confirmationReference.orEmpty()),
                language.text(Str.BackToShop),
            ) { onEvent(CartEvent.Done); onClose() }
        }
    }
}

@Composable
private fun Header(title: String, onBack: () -> Unit) {
    val colors = SandvikTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 58.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(colors.white).clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) { SandvikIconImage(SandvikIcon.ChevronLeft, colors.black, size = 22.dp) }
        BasicText(title, style = SandvikTheme.typography.title.copy(color = colors.black))
    }
}

@Composable
private fun ColumnScope.EmptyCart(language: Language, onClose: () -> Unit) {
    val colors = SandvikTheme.colors
    Column(
        Modifier.weight(1f).fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(language.text(Str.CartEmpty), style = SandvikTheme.typography.body.copy(color = colors.textSecondary))
        SandvikButton(language.text(Str.BackToShop), onClick = onClose, style = ButtonStyle.Outline)
    }
}

@Composable
private fun ColumnScope.CartLines(state: CartState, onEvent: (CartEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val language = state.language
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.cart.lines.forEach { line -> CartLineCard(line, onEvent) }
    }
    Column(
        Modifier.fillMaxWidth().background(colors.white).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TotalRow(language, formatMoney(state.cart.totalMinor, state.cart.currency))
        SandvikButton(language.text(Str.ReviewOrder), onClick = { onEvent(CartEvent.Review) })
    }
}

@Composable
private fun CartLineCard(line: CartLine, onEvent: (CartEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val product = line.product
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(product.name, style = type.bodyStrong.copy(color = colors.black))
            BasicText(product.partNumber, style = type.footnote.copy(color = colors.textSecondary))
            BasicText(
                formatMoney(line.totalMinor, product.currency),
                style = type.footnoteStrong.copy(color = colors.black),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (line.quantity > 1) RoundIcon(SandvikIcon.Minus) { onEvent(CartEvent.Decrease(product.id)) }
            else RoundIcon(SandvikIcon.Trash) { onEvent(CartEvent.Remove(product.id)) }
            BasicText(line.quantity.toString(), style = type.bodyStrong.copy(color = colors.black, textAlign = TextAlign.Center), modifier = Modifier.size(width = 24.dp, height = 20.dp))
            RoundIcon(SandvikIcon.Plus) { onEvent(CartEvent.Increase(product.id)) }
        }
    }
}

@Composable
private fun RoundIcon(icon: SandvikIcon, onClick: () -> Unit) {
    val colors = SandvikTheme.colors
    Box(
        Modifier.size(32.dp).clip(CircleShape).background(colors.background).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { SandvikIconImage(icon, colors.black, size = 18.dp) }
}

@Composable
private fun TotalRow(language: Language, total: String) {
    val colors = SandvikTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        BasicText(language.text(Str.OrderTotal), style = SandvikTheme.typography.heading.copy(color = colors.black))
        BasicText(total, style = SandvikTheme.typography.heading.copy(color = colors.black))
    }
}

@Composable
private fun ColumnScope.Review(state: CartState, onEvent: (CartEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BasicText(language.text(Str.OrderSummary), style = type.heading.copy(color = colors.black))
            state.cart.lines.forEach { line ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BasicText("${line.quantity} × ${line.product.name}", style = type.body.copy(color = colors.textSecondary), modifier = Modifier.weight(1f))
                    BasicText(formatMoney(line.totalMinor, line.product.currency), style = type.bodyStrong.copy(color = colors.black))
                }
            }
        }
    }
    Column(
        Modifier.fillMaxWidth().background(colors.white).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TotalRow(language, formatMoney(state.cart.totalMinor, state.cart.currency))
        if (state.isSubmitting) {
            BasicText("…", style = type.heading.copy(color = colors.textSecondary), modifier = Modifier.fillMaxWidth())
        } else {
            SandvikButton(language.text(Str.PlaceOrder), onClick = { onEvent(CartEvent.PlaceOrder) })
            if (state.isOnline) {
                SandvikButton(language.text(Str.RequestQuote), onClick = { onEvent(CartEvent.RequestQuote) }, style = ButtonStyle.Outline)
            } else {
                BasicText(language.text(Str.QuoteNeedsConnection), style = type.footnote.copy(color = colors.textSecondary), modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun Confirmation(title: String, message: String, buttonLabel: String, onDone: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(72.dp).background(colors.greenTint, CircleShape), contentAlignment = Alignment.Center) {
            SandvikIconImage(SandvikIcon.Check, colors.green, size = 36.dp)
        }
        BasicText(title, style = type.title.copy(color = colors.black))
        BasicText(message, style = type.body.copy(color = colors.textSecondary, textAlign = TextAlign.Center))
        SandvikButton(buttonLabel, onClick = onDone, modifier = Modifier.padding(top = 8.dp))
    }
}
