package com.sandvik.mysandvik.presentation.fleet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.IpcHotspot
import com.sandvik.mysandvik.designsystem.components.PillStatus
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.SandvikSegmentedControl
import com.sandvik.mysandvik.designsystem.components.StatusPill
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.fleet.Manual
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.cart.QuantityStepper
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text

@Composable
private fun FileTile() {
    val colors = SandvikTheme.colors
    Box(Modifier.size(40.dp).background(colors.background, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
        SandvikIconImage(SandvikIcon.File, colors.red, size = 22.dp)
    }
}

@Composable
private fun ManualRow(
    manual: Manual,
    downloaded: Boolean,
    language: Language,
    divider: Boolean,
    onOpen: () -> Unit,
    onToggleDownload: () -> Unit,
) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    if (divider) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.background))
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FileTile()
        Column(Modifier.weight(1f)) {
            BasicText(manual.title, style = type.body.copy(color = colors.black), maxLines = 1)
            BasicText(language.text(Str.ManualMeta, manual.sizeMb.toString()), style = type.footnote.copy(color = colors.textSecondary))
        }
        if (downloaded) {
            StatusPill(PillStatus.Active, label = language.text(Str.ManualOffline), modifier = Modifier.clickable(onClick = onToggleDownload))
        } else {
            Box(Modifier.size(36.dp).clickable(onClick = onToggleDownload), contentAlignment = Alignment.Center) {
                SandvikIconImage(SandvikIcon.Download, colors.blue, size = 22.dp)
            }
        }
    }
}

@Composable
private fun InteractiveCatalogueRow(language: Language, divider: Boolean, onOpen: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    if (divider) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.background))
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FileTile()
        Column(Modifier.weight(1f)) {
            BasicText(language.text(Str.PartsCatalogue), style = type.body.copy(color = colors.black), maxLines = 1)
            BasicText(language.text(Str.ManualInteractive), style = type.footnote.copy(color = colors.textSecondary))
        }
        SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 18.dp)
    }
}

@Composable
fun ManualsScreen(state: FleetState, onEvent: (FleetEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    val machine = state.machine
    val manuals = state.visibleManuals
    // The interactive parts catalogue counts as one more item next to the Manuals.
    val total = state.manuals.size + 1
    Column(Modifier.fillMaxSize()) {
        CenteredHeader(language.text(Str.ManualsTitleFor, machine?.serialNumber.orEmpty())) { onEvent(FleetEvent.Back) }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.greenTint).padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SandvikIconImage(SandvikIcon.Download, colors.green, size = 22.dp)
                BasicText(language.text(Str.ManualsOfflineBanner), style = type.footnote.copy(color = colors.black))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(language.text(Str.FleetAllCount, total.toString()), !state.downloadedOnly) { onEvent(FleetEvent.SetDownloadedOnly(false)) }
                Pill(
                    language.text(Str.ManualsDownloadedCount, state.manuals.count { it.id in state.downloadedIds }.toString()),
                    state.downloadedOnly,
                ) { onEvent(FleetEvent.SetDownloadedOnly(true)) }
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white)) {
                if (manuals.isEmpty() && !state.isLoading && state.downloadedOnly) {
                    BasicText(language.text(Str.NoManuals), style = type.body.copy(color = colors.textSecondary), modifier = Modifier.padding(16.dp))
                }
                manuals.forEachIndexed { index, manual ->
                    ManualRow(manual, manual.id in state.downloadedIds, language, index > 0, { onEvent(FleetEvent.OpenManual(manual.id)) }) {
                        onEvent(FleetEvent.ToggleDownload(manual.id))
                    }
                }
                if (!state.downloadedOnly && !state.isLoading) InteractiveCatalogueRow(language, manuals.isNotEmpty()) { onEvent(FleetEvent.OpenIpc) }
            }
            if (machine != null) {
                BasicText(
                    language.text(Str.ManualsFooter, machine.serialNumber, machine.model),
                    style = type.footnote.copy(color = colors.textSecondary),
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            Box(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Pill(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = SandvikTheme.colors
    Box(
        Modifier.height(36.dp).clip(RoundedCornerShape(18.dp)).background(if (selected) colors.black else colors.white)
            .clickable(onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = SandvikTheme.typography.footnoteStrong.copy(color = if (selected) colors.white else colors.black), maxLines = 1)
    }
}

@Composable
fun ElectronicManualsScreen(state: FleetState, onEvent: (FleetEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    val allCount = state.manualGroups.sumOf { it.manuals.size }
    val downloadedCount = state.manualGroups.sumOf { group -> group.manuals.count { it.id in state.downloadedIds } }
    Column(Modifier.fillMaxSize()) {
        CenteredHeader(language.text(Str.FleetElectronicManuals)) { onEvent(FleetEvent.Back) }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).background(colors.white).padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SandvikIconImage(SandvikIcon.Search, colors.textTertiary, size = 20.dp)
                Box(Modifier.weight(1f)) {
                    if (state.manualQuery.isEmpty()) {
                        BasicText(language.text(Str.ManualsSearch), style = type.body.copy(color = colors.textTertiary), maxLines = 1)
                    }
                    BasicTextField(
                        value = state.manualQuery,
                        onValueChange = { onEvent(FleetEvent.SetManualQuery(it)) },
                        singleLine = true,
                        textStyle = type.body.copy(color = colors.black),
                        cursorBrush = SolidColor(colors.black),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            SandvikSegmentedControl(
                options = listOf(language.text(Str.ManualsAllParen, allCount.toString()), language.text(Str.ManualsDownloadedParen, downloadedCount.toString())),
                selectedIndex = if (state.downloadedOnly) 1 else 0,
                onSelect = { onEvent(FleetEvent.SetDownloadedOnly(it == 1)) },
            )
            state.visibleManualGroups.forEach { group ->
                BasicText("${group.machine.model} · ${group.machine.serialNumber}", style = type.footnote.copy(color = colors.textSecondary))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white)) {
                    group.manuals.forEachIndexed { index, manual ->
                        ManualRow(
                            manual, manual.id in state.downloadedIds, language, index > 0,
                            { onEvent(FleetEvent.ShowManual(group.machine.id, manual.id)) },
                        ) { onEvent(FleetEvent.ToggleDownload(manual.id)) }
                    }
                }
            }
            Box(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ViewerScreen(state: FleetState, onEvent: (FleetEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    val content = state.manualContent
    val machine = state.machine
    val saved = content != null && content.manual.id in state.downloadedIds
    Column(Modifier.fillMaxSize()) {
        CenteredHeader(content?.manual?.title.orEmpty()) { onEvent(FleetEvent.Back) }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            val subtitle = listOfNotNull(
                machine?.let { "${it.model} · ${it.serialNumber}" },
                content?.let { language.text(Str.PagesCount, it.manual.pageCount.toString()) },
            ).joinToString(" · ")
            BasicText(subtitle, style = type.footnote.copy(color = colors.textSecondary), modifier = Modifier.weight(1f))
            if (saved) StatusPill(PillStatus.Active, label = language.text(Str.ManualOffline))
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(top = 8.dp).background(colors.toggleOff).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content?.pages?.forEach { page ->
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.white).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BasicText(page.heading, style = type.heading.copy(color = colors.black))
                    BasicText(page.body, style = type.body.copy(color = colors.textSecondary))
                }
            }
        }
        // Contents, Search and Share are shown as designed; only Save changes anything.
        Row(Modifier.fillMaxWidth().background(colors.white).padding(vertical = 10.dp), horizontalArrangement = Arrangement.SpaceAround) {
            ViewerAction(SandvikIcon.More, language.text(Str.ViewerContents), colors.black, null)
            ViewerAction(SandvikIcon.Search, language.text(Str.ViewerSearch), colors.black, null)
            ViewerAction(
                SandvikIcon.Download,
                language.text(if (saved) Str.ViewerSaved else Str.ViewerSave),
                if (saved) colors.green else colors.black,
            ) { content?.let { onEvent(FleetEvent.ToggleDownload(it.manual.id)) } }
            ViewerAction(SandvikIcon.Send, language.text(Str.ViewerShare), colors.black, null)
        }
    }
}

@Composable
private fun ViewerAction(icon: SandvikIcon, label: String, color: Color, onClick: (() -> Unit)?) {
    Column(
        Modifier.let { if (onClick != null) it.clickable(onClick = onClick) else it }.padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SandvikIconImage(icon, color, size = 22.dp)
        BasicText(label, style = SandvikTheme.typography.footnote.copy(color = color))
    }
}

@Composable
fun IpcScreen(state: FleetState, onEvent: (FleetEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    val selected = state.selectedPart
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            CenteredHeader(language.text(Str.PartsCatalogue)) { onEvent(FleetEvent.Back) }
            state.machine?.let {
                BasicText(
                    "${it.model} · ${it.serialNumber}",
                    style = type.footnote.copy(color = colors.textSecondary),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
            }
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SandvikIconImage(SandvikIcon.Help, colors.textSecondary, size = 18.dp)
                BasicText(language.text(Str.SelectPartHint), style = type.footnote.copy(color = colors.textSecondary))
            }
            BoxWithConstraints(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(440.dp)
                    .clip(RoundedCornerShape(16.dp)).background(colors.white).border(BorderStroke(1.dp, colors.border), RoundedCornerShape(16.dp)),
            ) {
                // Placeholder illustration: the real IPC artwork is not available.
                SandvikIconImage(SandvikIcon.Wrench, colors.border, size = 140.dp, modifier = Modifier.align(Alignment.Center))
                state.parts.forEach { part ->
                    IpcHotspot(
                        number = part.hotspotNumber,
                        selected = part.id == state.selectedPartId,
                        onClick = { onEvent(FleetEvent.SelectPart(part.id)) },
                        modifier = Modifier.offset(maxWidth * part.x - 16.dp, maxHeight * part.y - 16.dp),
                    )
                }
                Column(Modifier.align(Alignment.TopEnd).padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ZoomButton(SandvikIcon.Plus)
                    ZoomButton(SandvikIcon.Minus)
                }
            }
        }
        if (selected != null) {
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).background(colors.white).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(32.dp).background(colors.blue, CircleShape), contentAlignment = Alignment.Center) {
                        BasicText(selected.hotspotNumber.toString(), style = type.footnoteStrong.copy(color = colors.white))
                    }
                    Column(Modifier.weight(1f)) {
                        BasicText(selected.name, style = type.bodyStrong.copy(color = colors.black))
                        BasicText(language.text(Str.IpcItemNo, selected.partNumber), style = type.footnote.copy(color = colors.blue))
                    }
                    Box(
                        Modifier.size(32.dp).clip(CircleShape).background(colors.background).clickable { onEvent(FleetEvent.SelectPart(selected.id)) },
                        contentAlignment = Alignment.Center,
                    ) { SandvikIconImage(SandvikIcon.X, colors.black, size = 16.dp) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoPill(language.text(Str.CheckAvailability))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    QuantityStepper(
                        state.partQuantity,
                        onMinus = { onEvent(FleetEvent.DecreasePartQuantity) },
                        onPlus = { onEvent(FleetEvent.IncreasePartQuantity) },
                    )
                    com.sandvik.mysandvik.designsystem.components.AddToCartButton(
                        language.text(if (state.addedPartId == selected.id) Str.AddedToCart else Str.AddToCart),
                        onClick = { onEvent(FleetEvent.AddSelectedPartToCart) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomButton(icon: SandvikIcon) {
    val colors = SandvikTheme.colors
    Box(
        Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(colors.white).border(BorderStroke(1.dp, colors.border), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) { SandvikIconImage(icon, colors.black, size = 18.dp) }
}

@Composable
private fun InfoPill(label: String) {
    val colors = SandvikTheme.colors
    Box(Modifier.clip(RoundedCornerShape(16.dp)).background(colors.background).padding(horizontal = 12.dp, vertical = 6.dp)) {
        BasicText(label, style = SandvikTheme.typography.footnoteStrong.copy(color = colors.black), maxLines = 1)
    }
}
