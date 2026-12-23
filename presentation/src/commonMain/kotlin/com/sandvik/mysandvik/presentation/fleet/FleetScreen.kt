package com.sandvik.mysandvik.presentation.fleet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.sandvik.mysandvik.designsystem.theme.SandvikTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FleetScreen(viewModel: FleetViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    FleetContent(state, viewModel::onEvent)
}

@Composable
fun FleetContent(state: FleetState, onEvent: (FleetEvent) -> Unit) {
    Column(Modifier.fillMaxSize().background(SandvikTheme.colors.background)) {
        when (state.step) {
            FleetStep.Hub -> FleetHub(state, onEvent)
            FleetStep.Machines -> MachinesScreen(state, onEvent)
            FleetStep.MachineDetail -> state.machine?.let { MachineDetailScreen(it, state.language, onEvent) }
            FleetStep.Manuals -> ManualsScreen(state, onEvent)
            FleetStep.ElectronicManuals -> ElectronicManualsScreen(state, onEvent)
            FleetStep.Ipc -> IpcScreen(state, onEvent)
            FleetStep.ManualViewer -> ViewerScreen(state, onEvent)
        }
    }
}

@Composable
internal fun DetailRow(label: String, value: String) {
    val colors = SandvikTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        BasicText(label, style = SandvikTheme.typography.body.copy(color = colors.textSecondary))
        BasicText(value, style = SandvikTheme.typography.bodyStrong.copy(color = colors.black))
    }
}
