package com.sandvik.mysandvik.presentation.more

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
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.SandvikToggle
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text
import com.sandvik.mysandvik.presentation.shop.formatMoney
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MoreScreen(onOpenLanguage: () -> Unit, onSignOut: () -> Unit, viewModel: MoreViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    MoreContent(
        state,
        viewModel::onEvent,
        onOpenLanguage,
        onSignOut = {
            viewModel.onEvent(MoreEvent.Back)
            onSignOut()
        },
    )
}

@Composable
fun MoreContent(state: MoreState, onEvent: (MoreEvent) -> Unit, onOpenLanguage: () -> Unit, onSignOut: () -> Unit) {
    val language = state.language
    Column(Modifier.fillMaxSize().background(SandvikTheme.colors.background)) {
        when (state.step) {
            MoreStep.Menu -> {
                Header(language.text(Str.TabMore), onBack = null)
                Menu(state, onEvent, onOpenLanguage, onSignOut)
            }
            MoreStep.MyAccount -> {
                Header(language.text(Str.MyAccount)) { onEvent(MoreEvent.Back) }
                MyAccount(state, onSignOut)
            }
            MoreStep.PendingOrders -> {
                Header(language.text(Str.PendingOrdersTitle)) { onEvent(MoreEvent.Back) }
                PendingOrders(state)
            }
        }
    }
}

@Composable
private fun Header(title: String, onBack: (() -> Unit)?) {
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
        BasicText(title, style = SandvikTheme.typography.title.copy(color = colors.black))
    }
}

@Composable
private fun Menu(state: MoreState, onEvent: (MoreEvent) -> Unit, onOpenLanguage: () -> Unit, onSignOut: () -> Unit) {
    val language = state.language
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MenuRow(SandvikIcon.User, language.text(Str.MyAccount), onClick = { onEvent(MoreEvent.OpenMyAccount) })
        MenuRow(SandvikIcon.Globe, language.text(Str.LanguageTitle), onClick = onOpenLanguage)
        MenuRow(
            SandvikIcon.Package,
            language.text(Str.PendingOrdersTitle),
            detail = state.pendingOrders.size.takeIf { it > 0 }?.toString(),
            onClick = { onEvent(MoreEvent.OpenPendingOrders) },
        )
        BasicText(
            language.text(Str.SettingsTitle),
            style = type.footnoteStrong.copy(color = colors.textSecondary),
            modifier = Modifier.padding(top = 8.dp),
        )
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SandvikIconImage(SandvikIcon.WifiOff, colors.black, size = 22.dp)
            BasicText(language.text(Str.OfflineMode), style = type.bodyStrong.copy(color = colors.black), modifier = Modifier.weight(1f))
            SandvikToggle(checked = !state.isOnline, onCheckedChange = { onEvent(MoreEvent.SetOnline(!it)) })
        }
        MenuRow(SandvikIcon.Logout, language.text(Str.SignOutAction), tint = colors.red, onClick = onSignOut)
    }
}

@Composable
private fun MenuRow(
    icon: SandvikIcon,
    label: String,
    detail: String? = null,
    tint: androidx.compose.ui.graphics.Color = SandvikTheme.colors.black,
    onClick: () -> Unit,
) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable(onClick = onClick).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SandvikIconImage(icon, tint, size = 22.dp)
        BasicText(label, style = type.bodyStrong.copy(color = tint), modifier = Modifier.weight(1f))
        if (detail != null) BasicText(detail, style = type.footnoteStrong.copy(color = colors.textSecondary))
        SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
    }
}

@Composable
private fun MyAccount(state: MoreState, onSignOut: () -> Unit) {
    val language = state.language
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileRow(language.text(Str.NameLabel), state.user?.name.orEmpty())
            ProfileRow(language.text(Str.EmailLabel), state.user?.email.orEmpty())
            ProfileRow(language.text(Str.AccountLabel), state.account?.name.orEmpty())
        }
        BasicText(
            language.text(Str.SignOutAction),
            style = type.bodyStrong.copy(color = colors.red),
            modifier = Modifier.padding(top = 8.dp).clickable(onClick = onSignOut),
        )
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        BasicText(label, style = type.footnote.copy(color = colors.textSecondary))
        BasicText(value, style = type.bodyStrong.copy(color = colors.black))
    }
}

@Composable
private fun PendingOrders(state: MoreState) {
    val language = state.language
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.pendingOrders.isEmpty()) {
            BasicText(language.text(Str.NoPendingOrders), style = type.body.copy(color = colors.textSecondary))
        }
        state.pendingOrders.forEach { order ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                BasicText(order.reference, style = type.bodyStrong.copy(color = colors.black))
                BasicText(
                    "${language.text(Str.LinesCount, order.lines.sumOf { it.quantity }.toString())} · ${formatMoney(order.totalMinor, order.currency)}",
                    style = type.footnote.copy(color = colors.textSecondary),
                )
                BasicText(language.text(Str.WaitingToSend), style = type.footnoteStrong.copy(color = colors.sand))
            }
        }
    }
}
