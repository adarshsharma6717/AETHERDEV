package com.sandvik.mysandvik.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.sandvik.mysandvik.presentation.fleet.FilterChip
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
            viewModel.onEvent(SearchEvent.Submit)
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
                style = type.body.copy(color = colors.blue),
                modifier = Modifier.clickable { onEvent(SearchEvent.Clear); onClose() },
            )
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SearchFilter.entries.forEach { filter ->
                FilterChip(language.text(filter.label()), state.filter == filter) { onEvent(SearchEvent.SetFilter(filter)) }
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                state.showsEmptyState ->
                    BasicText(language.text(Str.NoResults), style = type.body.copy(color = colors.textSecondary))
                state.showsResults -> {
                    val results = state.visibleResults
                    Group(language.text(Str.ProductsTitle), results.products.map {
                        Row3(it.name, "${it.partNumber} · ${formatMoney(it.priceMinor, it.currency)}") { onOpen(SearchTarget.Product(it.id)) }
                    })
                    Group(language.text(Str.PartsTitle), results.parts.map {
                        Row3(it.name, "${it.partNumber} · ${formatMoney(it.priceMinor, it.currency)}") { onOpen(SearchTarget.Part(it.machineId, it.id)) }
                    })
                    Group(language.text(Str.MachinesTitle), results.machines.map {
                        Row3(it.name, "${it.model} · ${it.type}") { onOpen(SearchTarget.Machine(it.id)) }
                    })
                    Group(language.text(Str.Manuals), results.manuals.map {
                        Row3(it.title, language.text(Str.PagesCount, it.pageCount.toString())) { onOpen(SearchTarget.Manual(it.machineId, it.id)) }
                    })
                }
                !state.isSearching -> Suggestions(state, onEvent)
            }
        }
    }
}

private fun SearchFilter.label() = when (this) {
    SearchFilter.All -> Str.FilterAll
    SearchFilter.Parts -> Str.FilterParts
    SearchFilter.Machines -> Str.FilterMachines
    SearchFilter.Documents -> Str.FilterDocuments
}

@Composable
private fun Suggestions(state: SearchState, onEvent: (SearchEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    if (state.recentSearches.isNotEmpty()) {
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText(language.text(Str.RecentSearchesTitle), style = type.title.copy(color = colors.black), modifier = Modifier.weight(1f))
            BasicText(
                language.text(Str.ClearRecent),
                style = type.body.copy(color = colors.blue),
                modifier = Modifier.clickable { onEvent(SearchEvent.ClearRecent) },
            )
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white)) {
            state.recentSearches.forEachIndexed { index, term ->
                if (index > 0) Box(Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(colors.border))
                Row(
                    Modifier.fillMaxWidth().clickable { onEvent(SearchEvent.QueryChanged(term)) }.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SandvikIconImage(SandvikIcon.Clock, colors.textSecondary, size = 20.dp)
                    BasicText(term, style = type.body.copy(color = colors.black), modifier = Modifier.weight(1f))
                    SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
                }
            }
        }
    }
    // The scan card is shown as designed; scanning is not implemented.
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(16.dp)).background(colors.blueTint).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(colors.blue), contentAlignment = Alignment.Center) {
            SandvikIconImage(SandvikIcon.Scan, colors.white, size = 24.dp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(language.text(Str.ScanTitle), style = type.bodyStrong.copy(color = colors.black))
            BasicText(language.text(Str.ScanSubtitle), style = type.footnote.copy(color = colors.textSecondary))
        }
    }
    BasicText(
        language.text(Str.PopularInFleet),
        style = type.title.copy(color = colors.black),
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(Str.PopularMaintenanceKits, Str.PopularDrillBits, Str.PopularFilters, Str.PopularHoses).forEach { term ->
            val label = language.text(term)
            FilterChip(label, selected = false) { onEvent(SearchEvent.QueryChanged(label)) }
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
