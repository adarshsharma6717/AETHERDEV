package com.sandvik.mysandvik.presentation.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import com.sandvik.mysandvik.presentation.home.HomeSheet
import androidx.compose.runtime.collectAsState
import com.sandvik.mysandvik.designsystem.components.SandvikTabBar
import com.sandvik.mysandvik.designsystem.components.TabBarItem
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.designsystem.theme.SystemBarIcons
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.cart.CartScreen
import com.sandvik.mysandvik.presentation.fleet.FleetEvent
import com.sandvik.mysandvik.presentation.fleet.FleetScreen
import com.sandvik.mysandvik.presentation.fleet.FleetViewModel
import com.sandvik.mysandvik.presentation.more.MoreScreen
import com.sandvik.mysandvik.presentation.search.SearchScreen
import com.sandvik.mysandvik.presentation.search.SearchTarget
import com.sandvik.mysandvik.presentation.shop.ShopEvent
import com.sandvik.mysandvik.presentation.shop.ShopViewModel
import com.sandvik.mysandvik.presentation.home.HomeEvent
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

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ShellScreen(
    viewModel: ShellViewModel = koinViewModel(),
    homeViewModel: HomeViewModel = koinViewModel(),
    shopViewModel: ShopViewModel = koinViewModel(),
    fleetViewModel: FleetViewModel = koinViewModel(),
    onSignOut: () -> Unit = {},
) {
    SystemBarIcons(light = false)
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
                        onOpenCart = { viewModel.onEvent(ShellEvent.OpenCart) },
                        onOpenSearch = { viewModel.onEvent(ShellEvent.OpenSearch) },
                    )
                    AppTab.Shop -> ShopScreen(
                        onOpenCart = { viewModel.onEvent(ShellEvent.OpenCart) },
                        onOpenSearch = { viewModel.onEvent(ShellEvent.OpenSearch) },
                        viewModel = shopViewModel,
                    )
                    AppTab.Fleet -> FleetScreen(fleetViewModel)
                    AppTab.More -> MoreScreen(
                        onOpenLanguage = { homeViewModel.onEvent(HomeEvent.OpenLanguageSheet) },
                        onSwitchAccount = { homeViewModel.onEvent(HomeEvent.OpenAccountSheet) },
                        onOpenNotifications = { viewModel.onEvent(ShellEvent.OpenNotifications) },
                        onSignOut = {
                            viewModel.onEvent(ShellEvent.TabSelected(AppTab.Home))
                            onSignOut()
                        },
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
        BackHandler(enabled = homeState.sheet != HomeSheet.None) { homeViewModel.onEvent(HomeEvent.DismissSheet) }
        BackHandler(enabled = state.notificationsOpen) { viewModel.onEvent(ShellEvent.CloseNotifications) }
        BackHandler(enabled = state.searchOpen) { viewModel.onEvent(ShellEvent.CloseSearch) }
        BackHandler(enabled = state.cartOpen) { viewModel.onEvent(ShellEvent.CloseCart) }
        if (state.notificationsOpen) {
            NotificationsScreen(onBack = { viewModel.onEvent(ShellEvent.CloseNotifications) })
        }
        if (state.searchOpen) {
            SearchScreen(
                onClose = { viewModel.onEvent(ShellEvent.CloseSearch) },
                onOpen = { target ->
                    when (target) {
                        is SearchTarget.Product -> shopViewModel.onEvent(ShopEvent.ShowProduct(target.id))
                        is SearchTarget.Machine -> fleetViewModel.onEvent(FleetEvent.OpenMachine(target.id))
                        is SearchTarget.Manual -> fleetViewModel.onEvent(FleetEvent.ShowManual(target.machineId, target.id))
                        is SearchTarget.Part -> fleetViewModel.onEvent(FleetEvent.ShowPart(target.machineId, target.id))
                    }
                    viewModel.onEvent(ShellEvent.OpenSearchResult(target))
                },
            )
        }
        if (state.cartOpen) {
            CartScreen(onClose = { viewModel.onEvent(ShellEvent.CloseCart) })
        }
        if (!state.isOnline) OfflineBanner(state.language, Modifier.align(Alignment.TopCenter))
    }
}

/** Drawn over the screens' status-bar gap so it neither shifts them nor hides behind overlays. */
@Composable
private fun OfflineBanner(language: Language, modifier: Modifier = Modifier) {
    val colors = SandvikTheme.colors
    Box(
        modifier.fillMaxWidth().background(colors.darkSurface).padding(start = 16.dp, end = 16.dp, top = 36.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            language.text(Str.OfflineBanner),
            style = SandvikTheme.typography.footnoteStrong.copy(color = colors.white, textAlign = TextAlign.Center),
        )
    }
}
