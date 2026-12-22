package com.sandvik.mysandvik.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.SandvikSearchField
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text
import com.sandvik.mysandvik.presentation.shop.formatMoney
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SearchScreen(onClose: () -> Unit, onOpen: (SearchTarget) -> Unit, viewModel: SearchViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    SearchContent(
        state,
        viewModel::onEvent,
        onClose,
        onOpen = { target ->
            viewModel.onEvent(SearchEvent.Clear)
            onOpen(target)
        },
    )
}

@Composable
fun SearchContent(state: SearchState, onEvent: (SearchEvent) -> Unit, onClose: () -> Unit, onOpen: (SearchTarget) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    Column(Modifier.fillMaxSize().background(colors.background).pointerInput(Unit) {}) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 58.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SandvikSearchField(
                value = state.query,
                onValueChange = { onEvent(SearchEvent.QueryChanged(it)) },
                placeholder = language.text(Str.SearchPartsMachines),
                modifier = Modifier.weight(1f),
                autoFocus = true,
            )
            BasicText(
                language.text(Str.CancelAction),
                style = type.bodyStrong.copy(color = colors.blue),
                modifier = Modifier.clickable { onEvent(SearchEvent.Clear); onClose() },
            )
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                state.showsEmptyState ->
                    BasicText(language.text(Str.NoResults), style = type.body.copy(color = colors.textSecondary))
                state.showsResults -> {
                    val results = state.results
                    Group(language.text(Str.ProductsTitle), results.products.map {
                        Row3(it.name, "${it.partNumber} · ${formatMoney(it.priceMinor, it.currency)}") { onOpen(SearchTarget.Product(it.id)) }
                    })
                    Group(language.text(Str.PartsTitle), results.parts.map {
                        Row3(it.name, "${it.partNumber} · ${formatMoney(it.priceMinor, it.currency)}") { onOpen(SearchTarget.Part(it.machineId, it.id)) }
                    })
                    Group(language.text(Str.MachinesTitle), results.machines.map {
                        Row3(it.name, "${it.model} · ${it.location}") { onOpen(SearchTarget.Machine(it.id)) }
                    })
                    Group(language.text(Str.Manuals), results.manuals.map {
                        Row3(it.title, language.text(Str.PagesCount, it.pageCount.toString())) { onOpen(SearchTarget.Manual(it.machineId, it.id)) }
                    })
                }
                !state.isSearching ->
                    BasicText(language.text(Str.SearchPrompt), style = type.body.copy(color = colors.textSecondary))
            }
        }
    }
}

private class Row3(val title: String, val subtitle: String, val onClick: () -> Unit)

@Composable
private fun Group(title: String, rows: List<Row3>) {
    if (rows.isEmpty()) return
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    BasicText(title, style = type.footnoteStrong.copy(color = colors.textSecondary), modifier = Modifier.padding(top = 8.dp))
    rows.forEach { row ->
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable(onClick = row.onClick).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(row.title, style = type.bodyStrong.copy(color = colors.black))
                BasicText(row.subtitle, style = type.footnote.copy(color = colors.textSecondary))
            }
            SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
        }
    }
}
