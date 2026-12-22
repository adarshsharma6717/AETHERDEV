package com.sandvik.mysandvik.presentation.fleet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.sandvik.mysandvik.designsystem.components.AddToCartButton
import com.sandvik.mysandvik.designsystem.components.IpcHotspot
import com.sandvik.mysandvik.designsystem.components.PillStatus
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.StatusPill
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.fleet.Machine
import com.sandvik.mysandvik.domain.fleet.MachineStatus
import com.sandvik.mysandvik.domain.fleet.Manual
import com.sandvik.mysandvik.domain.fleet.ManualPage
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.shop.formatMoney
import com.sandvik.mysandvik.presentation.i18n.text
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FleetScreen(viewModel: FleetViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    FleetContent(state, viewModel::onEvent)
}

@Composable
fun FleetContent(state: FleetState, onEvent: (FleetEvent) -> Unit) {
    val language = state.language
    Column(Modifier.fillMaxSize().background(SandvikTheme.colors.background)) {
        when (state.step) {
            FleetStep.Hub -> {
                Header(language.text(Str.TabFleet), onBack = null)
                Hub(state) { onEvent(FleetEvent.OpenMachines) }
            }
            FleetStep.Machines -> {
                Header(language.text(Str.MachinesTitle)) { onEvent(FleetEvent.Back) }
                MachineList(state.machines, language, state.machinesLoading) { onEvent(FleetEvent.OpenMachine(it)) }
            }
            FleetStep.MachineDetail -> {
                Header(state.machine?.name.orEmpty()) { onEvent(FleetEvent.Back) }
                state.machine?.let { MachineDetail(it, language, { onEvent(FleetEvent.OpenManuals) }) { onEvent(FleetEvent.OpenIpc) } }
            }
            FleetStep.Manuals -> {
                Header(language.text(Str.Manuals)) { onEvent(FleetEvent.Back) }
                ManualList(state.manuals, language, state.isLoading) { onEvent(FleetEvent.OpenManual(it)) }
            }
            FleetStep.Ipc -> {
                Header(language.text(Str.PartsCatalogue)) { onEvent(FleetEvent.Back) }
                Ipc(state, onEvent)
            }
            FleetStep.ManualViewer -> {
                Header(state.manualContent?.manual?.title.orEmpty()) { onEvent(FleetEvent.Back) }
                state.manualContent?.let { Viewer(it.pages) }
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

private fun MachineStatus.pill() = when (this) {
    MachineStatus.Active -> PillStatus.Active
    MachineStatus.ServiceDue -> PillStatus.ServiceDue
    MachineStatus.Inactive -> PillStatus.Inactive
}

private fun MachineStatus.label(language: Language) = language.text(
    when (this) {
        MachineStatus.Active -> Str.Active
        MachineStatus.ServiceDue -> Str.ServiceDue
        MachineStatus.Inactive -> Str.Inactive
    },
)

@Composable
private fun Hub(state: FleetState, onOpenMachines: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BasicText(language.text(Str.FleetOverview), style = type.footnoteStrong.copy(color = colors.textSecondary))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MachineStatus.entries.forEach { status ->
                val count = state.machines.count { it.status == status }
                StatusPill(status.pill(), label = "${status.label(language)} $count")
            }
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable(onClick = onOpenMachines).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(40.dp).background(colors.sandTint, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                SandvikIconImage(SandvikIcon.Fleet, colors.sand, size = 22.dp)
            }
            BasicText(language.text(Str.MachinesTitle), style = type.bodyStrong.copy(color = colors.black), modifier = Modifier.weight(1f))
            BasicText(state.machines.size.toString(), style = type.bodyStrong.copy(color = colors.textSecondary))
            SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
        }
    }
}

@Composable
private fun MachineList(machines: List<Machine>, language: Language, isLoading: Boolean, onOpen: (String) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (machines.isEmpty() && !isLoading) {
            BasicText(language.text(Str.NoMachines), style = type.body.copy(color = colors.textSecondary))
        }
        machines.forEach { machine ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable { onOpen(machine.id) }.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BasicText(machine.name, style = type.bodyStrong.copy(color = colors.black))
                    BasicText("${machine.model} · ${machine.location}", style = type.footnote.copy(color = colors.textSecondary))
                    StatusPill(machine.status.pill(), label = machine.status.label(language), modifier = Modifier.padding(top = 6.dp))
                }
                SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
            }
        }
    }
}

@Composable
private fun MachineDetail(machine: Machine, language: Language, onOpenManuals: () -> Unit, onOpenIpc: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BasicText(machine.model, style = type.heading.copy(color = colors.black))
            StatusPill(machine.status.pill(), label = machine.status.label(language))
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DetailRow(language.text(Str.SerialNumber), machine.serialNumber)
            DetailRow(language.text(Str.LocationLabel), machine.location)
            BasicText(language.text(Str.OperatingHours, machine.operatingHours.toString()), style = type.body.copy(color = colors.textSecondary))
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable(onClick = onOpenManuals).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SandvikIconImage(SandvikIcon.Book, colors.sand, size = 22.dp)
            BasicText(language.text(Str.Manuals), style = type.bodyStrong.copy(color = colors.black), modifier = Modifier.weight(1f))
            SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable(onClick = onOpenIpc).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SandvikIconImage(SandvikIcon.Wrench, colors.sand, size = 22.dp)
            BasicText(language.text(Str.PartsCatalogue), style = type.bodyStrong.copy(color = colors.black), modifier = Modifier.weight(1f))
            SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val colors = SandvikTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        BasicText(label, style = SandvikTheme.typography.body.copy(color = colors.textSecondary))
        BasicText(value, style = SandvikTheme.typography.bodyStrong.copy(color = colors.black))
    }
}

@Composable
private fun ManualList(manuals: List<Manual>, language: Language, isLoading: Boolean, onOpen: (String) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (manuals.isEmpty() && !isLoading) {
            BasicText(language.text(Str.NoManuals), style = type.body.copy(color = colors.textSecondary))
        }
        manuals.forEach { manual ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable { onOpen(manual.id) }.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SandvikIconImage(SandvikIcon.File, colors.sand, size = 22.dp)
                Column(Modifier.weight(1f)) {
                    BasicText(manual.title, style = type.bodyStrong.copy(color = colors.black))
                    BasicText(
                        "${manual.revision} · ${language.text(Str.PagesCount, manual.pageCount.toString())}",
                        style = type.footnote.copy(color = colors.textSecondary),
                    )
                }
                SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
            }
        }
    }
}

@Composable
private fun Viewer(pages: List<ManualPage>) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        pages.forEach { page ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BasicText(page.heading, style = type.heading.copy(color = colors.black))
                BasicText(page.body, style = type.body.copy(color = colors.textSecondary))
            }
        }
    }
}

@Composable
private fun Ipc(state: FleetState, onEvent: (FleetEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    val selected = state.selectedPart
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(16.dp)).background(colors.sandTint),
        ) {
            // Placeholder illustration: the real IPC artwork is not available.
            SandvikIconImage(SandvikIcon.Wrench, colors.sand, size = 120.dp, modifier = Modifier.align(Alignment.Center))
            state.parts.forEach { part ->
                IpcHotspot(
                    number = part.hotspotNumber,
                    selected = part.id == state.selectedPartId,
                    onClick = { onEvent(FleetEvent.SelectPart(part.id)) },
                    modifier = Modifier.offset(maxWidth * part.x - 16.dp, maxHeight * part.y - 16.dp),
                )
            }
        }
        if (selected == null) {
            if (!state.isLoading) BasicText(language.text(Str.SelectPartHint), style = type.body.copy(color = colors.textSecondary))
        } else {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BasicText("${selected.hotspotNumber}. ${selected.name}", style = type.heading.copy(color = colors.black))
                BasicText("${language.text(Str.PartNumber)} ${selected.partNumber}", style = type.footnote.copy(color = colors.textSecondary))
                BasicText(selected.description, style = type.body.copy(color = colors.textSecondary))
                BasicText(formatMoney(selected.priceMinor, selected.currency), style = type.bodyLarge.copy(color = colors.black))
                AddToCartButton(language.text(Str.AddToCart), onClick = { onEvent(FleetEvent.AddSelectedPartToCart) })
                if (state.addedPartId == selected.id) {
                    BasicText(language.text(Str.AddedToCart), style = type.footnoteStrong.copy(color = colors.green))
                }
            }
        }
    }
}
