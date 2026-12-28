package com.sandvik.mysandvik.presentation.home

import com.sandvik.mysandvik.presentation.shell.LastSyncedAt
import com.sandvik.mysandvik.presentation.shell.LocalConnectivity
import com.sandvik.mysandvik.presentation.shell.BackOnlineNotice
import com.sandvik.mysandvik.presentation.shell.OfflineNotice
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.PillStatus
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.StatusPill
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.home.HomeSummary
import com.sandvik.mysandvik.domain.home.RecentOrder
import com.sandvik.mysandvik.domain.home.RecentOrderStatus
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text

@Composable
fun HomeScreen(state: HomeState, onEvent: (HomeEvent) -> Unit, onOpenNotifications: () -> Unit, onOpenCart: () -> Unit, onOpenSearch: () -> Unit) {
    val colors = SandvikTheme.colors
    val language = state.language
    val summary = state.summary
    val online = LocalConnectivity.current.isOnline
    Column(Modifier.fillMaxSize().background(colors.background)) {
        HomeHeader(state, onEvent, onOpenNotifications, onOpenCart)
        OfflineNotice()
        BackOnlineNotice()
        if (summary != null) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 26.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Greeting(summary, language)
                SearchEntry(language, onOpenSearch)
                QuickActions(language)
                if (!online) OfflineAvailableCard(language)
                FleetOverviewCard(summary, language)
                RecentOrdersCard(summary, language)
                if (online) PromotionCard(summary, language)
            }
        }
    }
}

@Composable
private fun HomeHeader(state: HomeState, onEvent: (HomeEvent) -> Unit, onOpenNotifications: () -> Unit, onOpenCart: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 58.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.white)
                .clickable { onEvent(HomeEvent.OpenAccountSheet) }
                .padding(start = 6.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(36.dp).background(colors.black, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                SandvikIconImage(SandvikIcon.Building, colors.white, size = 18.dp)
            }
            Column(Modifier.weight(1f)) {
                BasicText(
                    state.account?.name.orEmpty(),
                    style = type.footnoteStrong.copy(color = colors.black),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                BasicText(state.account?.customerCode.orEmpty(), style = type.caption.copy(color = colors.textSecondary))
            }
            SandvikIconImage(SandvikIcon.ChevronDown, colors.black, size = 16.dp)
        }
        Row(
            Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.white)
                .clickable { onEvent(HomeEvent.OpenLanguageSheet) }
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SandvikIconImage(SandvikIcon.Globe, colors.black, size = 18.dp)
            BasicText(state.language.code.uppercase(), style = type.footnoteStrong.copy(color = colors.black))
        }
        BadgedIconButton(SandvikIcon.Bell, state.unreadNotifications, onClick = onOpenNotifications)
        BadgedIconButton(SandvikIcon.Cart, state.cartItemCount, onClick = onOpenCart)
    }
}

@Composable
private fun BadgedIconButton(icon: SandvikIcon, count: Int, onClick: () -> Unit = {}) {
    val colors = SandvikTheme.colors
    Box {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(colors.white).clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            SandvikIconImage(icon, colors.black, size = 22.dp)
        }
        if (count > 0) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                    .background(colors.red, RoundedCornerShape(9.dp))
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center,
            ) { BasicText(count.toString(), style = SandvikTheme.typography.caption.copy(color = colors.white)) }
        }
    }
}

@Composable
private fun Greeting(summary: HomeSummary, language: Language) {
    val colors = SandvikTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BasicText(
            language.text(Str.GoodMorning, summary.userFirstName),
            style = SandvikTheme.typography.title.copy(color = colors.black),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).background(colors.green, CircleShape))
            BasicText(
                language.text(Str.OfflineSynced, summary.offlineSyncedMinutesAgo.toString()),
                style = SandvikTheme.typography.footnote.copy(color = colors.textSecondary),
            )
        }
    }
}

@Composable
private fun SearchEntry(language: Language, onClick: () -> Unit) {
    val colors = SandvikTheme.colors
    Row(
        Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(12.dp)).background(colors.white).clickable(onClick = onClick).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SandvikIconImage(SandvikIcon.Search, colors.textTertiary, size = 20.dp)
        BasicText(
            language.text(Str.SearchPartsMachines),
            style = SandvikTheme.typography.bodyRegular.copy(color = colors.textTertiary),
            modifier = Modifier.weight(1f),
        )
        SandvikIconImage(SandvikIcon.Scan, colors.black, size = 22.dp)
    }
}

@Composable
private fun QuickActions(language: Language) {
    val colors = SandvikTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction(Modifier.weight(1f), SandvikIcon.Scan, colors.blue, colors.blueTint, language.text(Str.ScanBarcode))
            QuickAction(Modifier.weight(1f), SandvikIcon.Kit, colors.sand, colors.sandTint, language.text(Str.KitFinder))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction(Modifier.weight(1f), SandvikIcon.Package, colors.black, colors.background, language.text(Str.Orders))
            QuickAction(Modifier.weight(1f), SandvikIcon.Book, colors.green, colors.greenTint, language.text(Str.Manuals))
        }
    }
}

@Composable
private fun QuickAction(modifier: Modifier, icon: SandvikIcon, tint: Color, tintBackground: Color, label: String) {
    val colors = SandvikTheme.colors
    Column(
        modifier.background(colors.white, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp).background(tintBackground, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            SandvikIconImage(icon, tint, size = 22.dp)
        }
        BasicText(label, style = SandvikTheme.typography.bodyStrong.copy(color = colors.black))
    }
}

@Composable
private fun CardHeader(title: String, action: String) {
    val colors = SandvikTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BasicText(title, style = SandvikTheme.typography.heading.copy(color = colors.black), modifier = Modifier.weight(1f))
        BasicText(action, style = SandvikTheme.typography.body.copy(color = colors.blue))
    }
}

@Composable
private fun OfflineAvailableCard(language: Language) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxWidth().background(colors.white, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BasicText(language.text(Str.OfflineAvailableTitle), style = type.bodyStrong.copy(color = colors.black))
        listOf(
            language.text(Str.OfflineAvailableManuals),
            language.text(Str.OfflineAvailableFleet, LastSyncedAt),
            language.text(Str.OfflineAvailableOrders),
        ).forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                SandvikIconImage(SandvikIcon.Check, colors.green, size = 18.dp)
                BasicText(line, style = type.footnote.copy(color = colors.textSecondary))
            }
        }
    }
}

@Composable
private fun FleetOverviewCard(summary: HomeSummary, language: Language) {
    val colors = SandvikTheme.colors
    val fleet = summary.fleet
    Column(
        Modifier.fillMaxWidth().background(colors.white, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CardHeader(language.text(Str.FleetOverview), language.text(Str.ViewAll))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FleetRing(Modifier.weight(1f), fleet.activePercent, colors.sand, language.text(Str.Active))
            FleetRing(Modifier.weight(1f), fleet.inactivePercent, colors.black, language.text(Str.Inactive))
            FleetRing(Modifier.weight(1f), fleet.onOrderPercent, colors.textSecondary, language.text(Str.OnOrder))
        }
    }
}

@Composable
private fun FleetRing(modifier: Modifier, percent: Int, color: Color, label: String) {
    val colors = SandvikTheme.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(72.dp)) {
                val stroke = 7.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(colors.background, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                drawArc(
                    color,
                    -90f,
                    360f * percent / 100f,
                    false,
                    Offset(inset, inset),
                    arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Butt),
                )
            }
            BasicText(
                "$percent%",
                style = SandvikTheme.typography.bodyLarge.copy(color = colors.black, textAlign = TextAlign.Center),
            )
        }
        BasicText(label, style = SandvikTheme.typography.footnote.copy(color = colors.textSecondary))
    }
}

@Composable
private fun RecentOrdersCard(summary: HomeSummary, language: Language) {
    val colors = SandvikTheme.colors
    Column(
        Modifier.fillMaxWidth().background(colors.white, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CardHeader(language.text(Str.RecentOrders), language.text(Str.SeeAll))
        summary.recentOrders.forEachIndexed { index, order ->
            if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
            RecentOrderRow(order, language)
        }
    }
}

@Composable
private fun RecentOrderRow(order: RecentOrder, language: Language) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).background(colors.background, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            SandvikIconImage(if (order.isQuoteRequest) SandvikIcon.File else SandvikIcon.Package, colors.black, size = 20.dp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(order.title, style = type.body.copy(color = colors.black))
            BasicText(order.detail, style = type.footnote.copy(color = colors.textSecondary))
        }
        when (order.status) {
            RecentOrderStatus.Shipped -> StatusPill(PillStatus.InStock, label = language.text(Str.Shipped))
            RecentOrderStatus.Pending -> StatusPill(PillStatus.OnOrder, label = language.text(Str.Pending))
        }
    }
}

@Composable
private fun PromotionCard(summary: HomeSummary, language: Language) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(
        Modifier.fillMaxWidth().background(colors.black, RoundedCornerShape(16.dp)).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BasicText(language.text(Str.Promotion), style = type.caption.copy(color = colors.sand))
            BasicText(summary.promotion.title, style = type.bodyLarge.copy(color = colors.white))
            BasicText(summary.promotion.validUntil, style = type.footnote.copy(color = colors.textOnDarkSecondary))
        }
        SandvikIconImage(SandvikIcon.ChevronRight, colors.white, size = 20.dp)
    }
}
