package com.sandvik.mysandvik.presentation.fleet

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import com.sandvik.mysandvik.presentation.shell.LocalConnectivity
import com.sandvik.mysandvik.presentation.shell.OfflineNotice
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandvik.mysandvik.designsystem.components.PillStatus
import com.sandvik.mysandvik.designsystem.components.ButtonStyle
import com.sandvik.mysandvik.designsystem.components.SandvikButton
import com.sandvik.mysandvik.designsystem.components.SandvikIconImage
import com.sandvik.mysandvik.designsystem.components.StatusPill
import com.sandvik.mysandvik.designsystem.icons.SandvikIcon
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import com.sandvik.mysandvik.domain.fleet.Machine
import com.sandvik.mysandvik.domain.fleet.MachineStatus
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.presentation.i18n.Str
import com.sandvik.mysandvik.presentation.i18n.text

private fun MachineStatus.pill() = when (this) {
    MachineStatus.Active -> PillStatus.Active
    MachineStatus.Inactive -> PillStatus.Inactive
    MachineStatus.OnOrder -> PillStatus.OnOrder
}

private fun MachineStatus.label(language: Language) = language.text(
    when (this) {
        MachineStatus.Active -> Str.Active
        MachineStatus.Inactive -> Str.Inactive
        MachineStatus.OnOrder -> Str.OnOrder
    },
)

private fun formatCount(count: Int): String = count.toString().reversed().chunked(3).joinToString(",").reversed()

@Composable
private fun statusColor(status: MachineStatus): Color = when (status) {
    MachineStatus.Active -> SandvikTheme.colors.sand
    MachineStatus.Inactive -> SandvikTheme.colors.black
    MachineStatus.OnOrder -> SandvikTheme.colors.textTertiary
}

@Composable
internal fun CenteredHeader(title: String, onBack: () -> Unit) {
    val colors = SandvikTheme.colors
    Column {
        Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 58.dp, bottom = 12.dp).height(40.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.align(Alignment.CenterStart).size(40.dp).clip(CircleShape).background(colors.white).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { SandvikIconImage(SandvikIcon.ChevronLeft, colors.black, size = 22.dp) }
            BasicText(title, style = SandvikTheme.typography.bodyStrong.copy(color = colors.black))
        }
        OfflineNotice(Modifier.padding(bottom = 12.dp))
    }
}

@Composable
fun FleetHub(state: FleetState, onEvent: (FleetEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    val summary = state.summary
    val online = LocalConnectivity.current.isOnline
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 58.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText(language.text(Str.TabFleet), style = type.heading.copy(color = colors.black, fontSize = 34.sp), modifier = Modifier.weight(1f))
            Box(Modifier.size(40.dp).clip(CircleShape).background(colors.white).clickable { onEvent(FleetEvent.OpenMachines) }, contentAlignment = Alignment.Center) {
                SandvikIconImage(SandvikIcon.Search, colors.black, size = 20.dp)
            }
        }
        if (!online) OfflineNotice(Modifier.padding(bottom = 12.dp), horizontalPadding = 0.dp)
        if (summary != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusCard(MachineStatus.Active, summary.activePercent, summary.activeCount, language, Modifier.weight(1f))
                StatusCard(MachineStatus.Inactive, summary.inactivePercent, summary.inactiveCount, language, Modifier.weight(1f))
                StatusCard(MachineStatus.OnOrder, summary.onOrderPercent, summary.onOrderCount, language, Modifier.weight(1f))
            }
        }
        // Only Machines and Electronic manuals open anything; the other entries are shown as designed.
        Column(Modifier.padding(top = 16.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white)) {
            val onlineOnly = language.text(Str.OnlineOnly)
            MenuRow(SandvikIcon.Fleet, language.text(Str.MachinesTitle), if (online) summary?.totalCount?.let { formatCount(it) }.orEmpty() else "Offline") { onEvent(FleetEvent.OpenMachines) }
            MenuRow(SandvikIcon.Book, language.text(Str.FleetElectronicManuals), if (online) "" else "Downloaded only") { onEvent(FleetEvent.OpenElectronicManuals) }
            MenuRow(SandvikIcon.Download, language.text(Str.FleetDownloadedManuals), language.text(Str.FleetOfflineCount, "2"))
            MenuRow(SandvikIcon.Calendar, language.text(Str.FleetKitCalendar), if (online) "" else "Offline")
            MenuRow(SandvikIcon.File, language.text(Str.FleetDocuments), if (online) "" else onlineOnly)
            MenuRow(SandvikIcon.Pin, language.text(Str.FleetLocation), if (online) "" else onlineOnly)
            MenuRow(SandvikIcon.Package, language.text(Str.FleetMachineOrders), if (online) "" else onlineOnly)
            MenuRow(SandvikIcon.Kit, language.text(Str.FleetModels3d), if (online) language.text(Str.FleetPreview) else onlineOnly)
        }
        if (!online) {
            BasicText(
                language.text(Str.FleetOfflineFooter),
                style = type.footnote.copy(color = colors.textSecondary),
                modifier = Modifier.padding(top = 12.dp, start = 4.dp, end = 4.dp),
            )
        }
        if (state.recentlyViewed.isNotEmpty()) {
            BasicText(
                language.text(Str.FleetRecentlyViewed),
                style = type.bodyStrong.copy(color = colors.black),
                modifier = Modifier.padding(top = 20.dp, bottom = 10.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.recentlyViewed.forEach { MachineCard(it, language) { onEvent(FleetEvent.OpenMachine(it.id)) } }
            }
        }
        Box(Modifier.height(24.dp))
    }
}

@Composable
private fun StatusCard(status: MachineStatus, percent: Int, count: Int, language: Language, modifier: Modifier) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val track = colors.border
    val arc = statusColor(status)
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(colors.white).padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                val inset = 3.5.dp.toPx()
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = stroke)
                drawArc(arc, -90f, 360f * percent / 100f, false, Offset(inset, inset), arcSize, style = stroke)
            }
            BasicText("$percent%", style = type.footnoteStrong.copy(color = colors.black))
        }
        BasicText(status.label(language), style = type.footnoteStrong.copy(color = colors.black), modifier = Modifier.padding(top = 8.dp))
        BasicText(language.text(Str.FleetMachinesCount, formatCount(count)), style = type.footnote.copy(color = colors.textSecondary))
    }
}

@Composable
private fun MenuRow(icon: SandvikIcon, label: String, trailing: String, onClick: (() -> Unit)? = null) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(
        Modifier.fillMaxWidth().let { if (onClick != null) it.clickable(onClick = onClick) else it }.padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SandvikIconImage(icon, colors.sand, size = 22.dp)
        BasicText(label, style = type.body.copy(color = colors.black), modifier = Modifier.weight(1f))
        if (trailing.isNotEmpty()) BasicText(trailing, style = type.footnote.copy(color = colors.textSecondary))
        SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 18.dp)
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(colors.background))
}

@Composable
private fun MachineCard(machine: Machine, language: Language, onClick: () -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).clickable(onClick = onClick).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(56.dp).background(colors.background, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            SandvikIconImage(SandvikIcon.Fleet, colors.textTertiary, size = 26.dp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(machine.serialNumber, style = type.bodyStrong.copy(color = colors.black))
            BasicText("${machine.model} · ${machine.type}", style = type.footnote.copy(color = colors.textSecondary))
            BasicText(listOf(machine.site, machine.location).filter { it.isNotEmpty() }.joinToString(" · "), style = type.footnote.copy(color = colors.textSecondary))
            StatusPill(machine.status.pill(), label = machine.status.label(language), modifier = Modifier.padding(top = 4.dp))
        }
        SandvikIconImage(SandvikIcon.ChevronRight, colors.textTertiary, size = 20.dp)
    }
}

@Composable
fun MachinesScreen(state: FleetState, onEvent: (FleetEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    val language = state.language
    val summary = state.summary
    val visible = state.visibleMachines
    val total = if (state.query.isBlank()) {
        summary?.let { s -> state.statusFilter?.let(s::count) ?: s.totalCount } ?: visible.size
    } else {
        visible.size
    }
    Column(Modifier.fillMaxSize()) {
        CenteredHeader(language.text(Str.MachinesTitle)) { onEvent(FleetEvent.Back) }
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
                    if (state.query.isEmpty()) {
                        BasicText(language.text(Str.FleetSearchMachines), style = type.body.copy(color = colors.textTertiary), maxLines = 1)
                    }
                    BasicTextField(
                        value = state.query,
                        onValueChange = { onEvent(FleetEvent.SetQuery(it)) },
                        singleLine = true,
                        textStyle = type.body.copy(color = colors.black),
                        cursorBrush = SolidColor(colors.black),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(language.text(Str.FleetAllCount, formatCount(summary?.totalCount ?: state.machines.size)), state.statusFilter == null) {
                    onEvent(FleetEvent.SetStatusFilter(null))
                }
                MachineStatus.entries.forEach { status ->
                    FilterChip(status.label(language), state.statusFilter == status) { onEvent(FleetEvent.SetStatusFilter(status)) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BasicText(
                    language.text(Str.ShowingRange, visible.size.toString(), formatCount(total)),
                    style = type.footnote.copy(color = colors.textSecondary),
                )
                BasicText(language.text(Str.FleetSortModel), style = type.footnoteStrong.copy(color = colors.blue))
            }
            if (visible.isEmpty() && !state.machinesLoading) {
                BasicText(language.text(Str.NoMachines), style = type.body.copy(color = colors.textSecondary))
            }
            visible.forEach { machine -> MachineCard(machine, language) { onEvent(FleetEvent.OpenMachine(machine.id)) } }
            Box(Modifier.height(8.dp))
        }
    }
}

@Composable
internal fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = SandvikTheme.colors
    Box(
        Modifier.height(36.dp).clip(RoundedCornerShape(18.dp)).background(if (selected) colors.black else colors.white).clickable(onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = SandvikTheme.typography.footnoteStrong.copy(color = if (selected) colors.white else colors.black), maxLines = 1)
    }
}

@Composable
fun MachineDetailScreen(machine: Machine, language: Language, onEvent: (FleetEvent) -> Unit) {
    val colors = SandvikTheme.colors
    val type = SandvikTheme.typography
    Column(Modifier.fillMaxSize()) {
        CenteredHeader(machine.serialNumber) { onEvent(FleetEvent.Back) }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp)).background(colors.white),
                contentAlignment = Alignment.Center,
            ) { SandvikIconImage(SandvikIcon.Fleet, colors.textTertiary, size = 64.dp) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BasicText(machine.model, style = type.heading.copy(color = colors.black), modifier = Modifier.weight(1f))
                StatusPill(machine.status.pill(), label = machine.status.label(language))
            }
            BasicText("${machine.type} · ${machine.serialNumber}", style = type.footnote.copy(color = colors.textSecondary))
            // Only Manuals opens anything; the other tiles are shown as designed.
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tile(SandvikIcon.Book, language.text(Str.Manuals), Modifier.weight(1f)) { onEvent(FleetEvent.OpenManuals) }
                Tile(SandvikIcon.File, language.text(Str.FleetDocumentsTile), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tile(SandvikIcon.Kit, language.text(Str.FleetKitsTile), Modifier.weight(1f))
                Tile(SandvikIcon.Pin, language.text(Str.FleetLocation), Modifier.weight(1f))
            }
            machine.serviceReminder?.let { reminder ->
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.sandTint).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BasicText(
                        language.text(Str.FleetServiceDue, reminder.intervalHours.toString(), reminder.dueInHours.toString()),
                        style = type.bodyStrong.copy(color = colors.black),
                    )
                    BasicText(
                        language.text(Str.FleetEngineHoursKit, formatCount(machine.operatingHours), reminder.kitPartNumber),
                        style = type.footnote.copy(color = colors.textSecondary),
                    )
                    SandvikButton(
                        language.text(Str.FleetOrderKit, reminder.intervalHours.toString()),
                        onClick = { onEvent(FleetEvent.OrderServiceKit) },
                        style = ButtonStyle.Dark,
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    )
                }
            }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.white).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BasicText(language.text(Str.FleetMachineInfo), style = type.bodyStrong.copy(color = colors.black))
                DetailRow(language.text(Str.SerialNumber), machine.serialNumber)
                DetailRow(language.text(Str.FleetSite), machine.site)
                if (machine.location.isNotEmpty()) DetailRow(language.text(Str.LocationLabel), machine.location)
                DetailRow(language.text(Str.FleetEngineHours), "${formatCount(machine.operatingHours)} h")
            }
            Box(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Tile(icon: SandvikIcon, label: String, modifier: Modifier, onClick: (() -> Unit)? = null) {
    val colors = SandvikTheme.colors
    Row(
        modifier.clip(RoundedCornerShape(16.dp)).background(colors.white).let { if (onClick != null) it.clickable(onClick = onClick) else it }.padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).background(colors.background, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            SandvikIconImage(icon, colors.sand, size = 22.dp)
        }
        BasicText(label, style = SandvikTheme.typography.footnoteStrong.copy(color = colors.black))
    }
}
