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
import org.koin.compose.viewmodel.koinViewModel

private fun AppTab.toTabBarItem() = when (this) {
    AppTab.Home -> TabBarItem("Home", SandvikIcon.Home)
    AppTab.Shop -> TabBarItem("Shop", SandvikIcon.Shop)
    AppTab.Fleet -> TabBarItem("My fleet", SandvikIcon.Fleet)
    AppTab.More -> TabBarItem("More", SandvikIcon.More)
}

@Composable
fun ShellScreen(viewModel: ShellViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    val tabs = AppTab.entries
    Column(Modifier.fillMaxSize().background(SandvikTheme.colors.background)) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            BasicText(
                text = state.selectedTab.toTabBarItem().label,
                style = SandvikTheme.typography.title.copy(color = SandvikTheme.colors.black),
            )
        }
        SandvikTabBar(
            items = tabs.map { it.toTabBarItem() },
            selectedIndex = tabs.indexOf(state.selectedTab),
            onSelect = { viewModel.onEvent(ShellEvent.TabSelected(tabs[it])) },
        )
    }
}
