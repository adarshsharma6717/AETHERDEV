package com.sandvik.mysandvik.presentation.cart

import com.sandvik.mysandvik.presentation.shell.OfflineNotice
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.ButtonStyle
import com.sandvik.mysandvik.designsystem.components.SandvikButton
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.SandvikSegmentedControl
import com.sandvik.mysandvik.designsystem.components.SandvikTextField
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
                OfflineNotice(Modifier.padding(bottom = 8.dp))
                Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    SandvikSegmentedControl(
                        options = listOf(
                            language.text(Str.ActiveCarts, state.cart.lines.size.toString()),
                            language.text(Str.SavedCarts),
                        ),
                        selectedIndex = state.tab.ordinal,
                        onSelect = { onEvent(CartEvent.SelectTab(CartTab.entries[it])) },
                    )
                }
                when {
                    state.tab == CartTab.Saved -> EmptyState(language.text(Str.SavedCartsEmpty))
                    state.cart.isEmpty -> EmptyCart(language, onClose)
                    else -> CartLines(state, onEvent)
                }
            }
            CartStep.Review -> {
                Header(language.text(Str.Checkout), onBack = { onEvent(CartEvent.BackToCart) })
                Review(state, onEvent)
            }
            CartStep.OrderConfirmed -> OrderConfirmation(state, onDone = { onEvent(CartEvent.Done); onClose() })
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
    Box(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 58.dp, bottom = 12.dp).height(40.dp)) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) { SandvikIconImage(SandvikIcon.ChevronLeft, colors.black, size = 24.dp) }
        BasicText(
            title,
            style = SandvikTheme.typography.bodyStrong.copy(color = colors.black),
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun ColumnScope.EmptyState(message: String) {
    Box(Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        BasicText(message, style = SandvikTheme.typography.body.copy(color = SandvikTheme.colors.textSecondary))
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
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.cart.lines.forEach { line -> CartLineCard(line, language, onEvent) }
        QuickAddRow(language)
        SummaryCard(state)
    }
    Column(
        Modifier.fillMaxWidth().background(colors.white).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SandvikButton(language.text(Str.Checkout), onClick = { onEvent(CartEvent.Review) })
        SandvikButton(language.text(Str.RequestQuote), onClick = { onEvent(CartEvent.StartQuote) }, style = ButtonStyle.Outline)
    }
}

@Composable
private fun CartLineCard(line: CartLine, language: Language, onEvent: (CartEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val product = line.product
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).background(colors.background),
            contentAlignment = Alignment.Center,
        ) { SandvikIconImage(SandvikIcon.Package, colors.textSecondary, size = 28.dp) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(product.name.uppercase(), style = type.footnoteStrong.copy(color = colors.black), maxLines = 2)
            BasicText(language.text(Str.ItemNumber, product.partNumber), style = type.footnote.copy(color = colors.textSecondary))
            BasicText(formatMoney(line.totalMinor, product.currency), style = type.bodyStrong.copy(color = colors.sand))
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuantityStepper(
                    line.quantity,
                    onMinus = { onEvent(CartEvent.Decrease(product.id)) },
                    onPlus = { onEvent(CartEvent.Increase(product.id)) },
                )
                Box(Modifier.size(32.dp).clip(CircleShape).clickable { onEvent(CartEvent.Remove(product.id)) }, contentAlignment = Alignment.Center) {
                    SandvikIconImage(SandvikIcon.Trash, colors.red, size = 20.dp)
                }
            }
        }
    }
}

@Composable
internal fun QuantityStepper(quantity: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    val colors = SandvikTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Row(
        Modifier.clip(shape).border(1.dp, colors.border, shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepperButton(SandvikIcon.Minus, onMinus)
        BasicText(
            quantity.toString(),
            style = SandvikTheme.typography.bodyStrong.copy(color = colors.black, textAlign = TextAlign.Center),
            modifier = Modifier.size(width = 32.dp, height = 20.dp),
        )
        StepperButton(SandvikIcon.Plus, onPlus)
    }
}

@Composable
private fun StepperButton(icon: SandvikIcon, onClick: () -> Unit) {
    Box(Modifier.size(36.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        SandvikIconImage(icon, SandvikTheme.colors.black, size = 18.dp)
    }
}

// Quick add by item number is shown as in the design but has no behaviour yet.
@Composable
private fun QuickAddRow(language: Language) {
    val colors = SandvikTheme.colors
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SandvikIconImage(SandvikIcon.Plus, colors.blue, size = 20.dp)
        BasicText(
            language.text(Str.QuickAddByItemNumber),
            style = SandvikTheme.typography.body.copy(color = colors.blue),
            modifier = Modifier.weight(1f),
        )
        SandvikIconImage(SandvikIcon.Scan, colors.blue, size = 22.dp)
    }
}

@Composable
private fun SummaryCard(state: CartState) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BasicText(language.text(Str.CartSummary), style = type.heading.copy(color = colors.black))
        SummaryRow(language.text(Str.NumberOfLines), state.cart.lines.size.toString())
        Divider()
        SummaryRow(language.text(Str.TotalExclVat), formatMoney(state.cart.totalMinor, state.cart.currency), emphasised = true)
    }
}

@Composable
private fun SummaryRow(label: String, value: String, emphasised: Boolean = false, strongLabel: Boolean = emphasised) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        BasicText(label, style = (if (strongLabel) type.bodyStrong else type.body).copy(color = if (strongLabel) colors.black else colors.textSecondary))
        BasicText(value, style = type.bodyStrong.copy(color = if (emphasised) colors.sand else colors.black))
    }
}

@Composable
private fun Divider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(SandvikTheme.colors.border))
}

@Composable
private fun ColumnScope.Review(state: CartState, onEvent: (CartEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        SandvikSegmentedControl(
            options = listOf(language.text(Str.CheckoutOrderTab), language.text(Str.CheckoutQuoteTab)),
            selectedIndex = state.mode.ordinal,
            onSelect = { onEvent(CartEvent.SelectMode(CheckoutMode.entries[it])) },
        )
    }
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.account?.let { account ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SandvikIconImage(SandvikIcon.Pin, colors.black, size = 20.dp)
                Column(Modifier.weight(1f)) {
                    BasicText(language.text(Str.DeliverTo), style = type.footnote.copy(color = colors.textSecondary))
                    BasicText(account.name, style = type.bodyStrong.copy(color = colors.black))
                    BasicText(account.location, style = type.footnote.copy(color = colors.textSecondary))
                }
                BasicText(language.text(Str.Change), style = type.footnoteStrong.copy(color = colors.blue))
            }
        }
        SandvikTextField(
            label = language.text(Str.RequestedDeliveryDate),
            value = state.deliveryDate,
            onValueChange = { onEvent(CartEvent.SetDeliveryDate(it)) },
            keyboardType = KeyboardType.Text,
        )
        SandvikTextField(
            label = language.text(Str.PoNumber),
            value = state.poNumber,
            onValueChange = { onEvent(CartEvent.SetPoNumber(it)) },
            keyboardType = KeyboardType.Text,
        )
        SandvikTextField(
            label = language.text(Str.CommentOptional),
            value = state.comment,
            onValueChange = { onEvent(CartEvent.SetComment(it)) },
            keyboardType = KeyboardType.Text,
        )
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BasicText(language.text(Str.ItemsCount, state.cart.lines.size.toString()), style = type.heading.copy(color = colors.black))
            state.cart.lines.forEach { line ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BasicText("${line.quantity} × ${line.product.name}", style = type.body.copy(color = colors.textSecondary), modifier = Modifier.weight(1f))
                    BasicText(formatMoney(line.totalMinor, line.product.currency), style = type.body.copy(color = colors.black))
                }
                Divider()
            }
            SummaryRow(language.text(Str.TotalExclVat), formatMoney(state.cart.totalMinor, state.cart.currency), emphasised = true)
        }
    }
    Column(Modifier.fillMaxWidth().background(colors.white).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when {
            state.isSubmitting ->
                BasicText("…", style = type.heading.copy(color = colors.textSecondary), modifier = Modifier.fillMaxWidth())
            state.mode == CheckoutMode.Order ->
                SandvikButton(language.text(Str.PlaceOrder), onClick = { onEvent(CartEvent.PlaceOrder) })
            state.isOnline ->
                SandvikButton(language.text(Str.RequestQuote), onClick = { onEvent(CartEvent.RequestQuote) })
            else ->
                BasicText(language.text(Str.QuoteNeedsConnection), style = type.footnote.copy(color = colors.textSecondary), modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun OrderConfirmation(state: CartState, onDone: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    val pending = state.confirmationPending
    val reference = state.confirmationReference.orEmpty()
    Column(Modifier.fillMaxSize().background(colors.white).padding(24.dp)) {
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(112.dp).background(colors.greenTint, CircleShape), contentAlignment = Alignment.Center) {
                SandvikIconImage(SandvikIcon.Check, colors.green, size = 48.dp)
            }
            BasicText(
                language.text(if (pending) Str.OrderSavedTitle else Str.OrderPlacedTitle),
                style = type.title.copy(color = colors.black),
            )
            BasicText(
                language.text(if (pending) Str.OrderSavedMessage else Str.OrderPlacedSent, reference),
                style = type.body.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
            )
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.background).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryRow(language.text(Str.OrderNumber), reference)
                if (state.confirmationPoNumber.isNotBlank()) {
                    Divider()
                    SummaryRow(language.text(Str.PoNumber), state.confirmationPoNumber)
                }
                Divider()
                SummaryRow(
                    language.text(Str.OrderTotal),
                    formatMoney(state.confirmationTotalMinor, state.confirmationCurrency),
                    emphasised = true,
                    strongLabel = false,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SandvikButton(language.text(Str.BackToShop), onClick = onDone)
            SandvikButton(language.text(Str.TrackOrder), onClick = onDone, style = ButtonStyle.Secondary)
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
        Box(Modifier.size(112.dp).background(colors.greenTint, CircleShape), contentAlignment = Alignment.Center) {
            SandvikIconImage(SandvikIcon.Check, colors.green, size = 48.dp)
        }
        BasicText(title, style = type.title.copy(color = colors.black))
        BasicText(message, style = type.body.copy(color = colors.textSecondary, textAlign = TextAlign.Center))
        SandvikButton(buttonLabel, onClick = onDone, modifier = Modifier.padding(top = 8.dp))
    }
}
