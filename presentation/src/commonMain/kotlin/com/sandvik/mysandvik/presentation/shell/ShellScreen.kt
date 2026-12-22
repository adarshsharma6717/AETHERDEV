package com.sandvik.mysandvik.presentation.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import com.sandvik.mysandvik.designsystem.components.SandvikTabBar
import com.sandvik.mysandvik.designsystem.components.TabBarItem
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.cart.CartScreen
import com.sandvik.mysandvik.presentation.fleet.FleetScreen
import com.sandvik.mysandvik.presentation.home.HomeScreen
import com.sandvik.mysandvik.presentation.home.HomeSheets
import com.sandvik.mysandvik.presentation.home.HomeViewModel
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text
import com.sandvik.mysandvik.presentation.notifications.NotificationsScreen
import com.sandvik.mysandvik.presentation.shop.ShopScreen
import org.koin.compose.viewmodel.koinViewModel

private fun AppTab.toTabBarItem(language: Language) = when (this) {
    AppTab.Home -> TabBarItem(language.text(Str.TabHome), SandvikIcon.Home)
    AppTab.Shop -> TabBarItem(language.text(Str.TabShop), SandvikIcon.Shop)
    AppTab.Fleet -> TabBarItem(language.text(Str.TabFleet), SandvikIcon.Fleet)
    AppTab.More -> TabBarItem(language.text(Str.TabMore), SandvikIcon.More)
}

@Composable
fun ShellScreen(
    viewModel: ShellViewModel = koinViewModel(),
    homeViewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val homeState by homeViewModel.state.collectAsState()
    val tabs = AppTab.entries
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(SandvikTheme.colors.background)) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                when (state.selectedTab) {
                    AppTab.Home -> HomeScreen(
                        homeState,
                        homeViewModel::onEvent,
                        onOpenNotifications = { viewModel.onEvent(ShellEvent.OpenNotifications) },
                    )
                    AppTab.Shop -> ShopScreen(onOpenCart = { viewModel.onEvent(ShellEvent.OpenCart) })
                    AppTab.Fleet -> FleetScreen()
                    else -> BasicText(
                        text = state.selectedTab.toTabBarItem(state.language).label,
                        style = SandvikTheme.typography.title.copy(color = SandvikTheme.colors.black),
                    )
                }
            }
            SandvikTabBar(
                items = tabs.map { it.toTabBarItem(state.language) },
                selectedIndex = tabs.indexOf(state.selectedTab),
                onSelect = { viewModel.onEvent(ShellEvent.TabSelected(tabs[it])) },
            )
        }
        HomeSheets(homeState, homeViewModel::onEvent)
        if (state.notificationsOpen) {
            NotificationsScreen(onBack = { viewModel.onEvent(ShellEvent.CloseNotifications) })
        }
        if (state.cartOpen) {
            CartScreen(onClose = { viewModel.onEvent(ShellEvent.CloseCart) })
        }
    }
}
