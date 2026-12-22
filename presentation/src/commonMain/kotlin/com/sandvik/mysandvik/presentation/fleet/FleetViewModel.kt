package com.sandvik.mysandvik.presentation.fleet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachineUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachinesUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualContentUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualsUseCase
import com.sandvik.mysandvik.domain.fleet.Machine
import com.sandvik.mysandvik.domain.fleet.ManualContent
import com.sandvik.mysandvik.domain.fleet.Manual
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** F1 hub, F2 machine list, F3 machine detail, F4 manual list, F5 manual viewer. */
enum class FleetStep { Hub, Machines, MachineDetail, Manuals, ManualViewer }

data class FleetState(
    val step: FleetStep = FleetStep.Hub,
    val machines: List<Machine> = emptyList(),
    val machine: Machine? = null,
    val manuals: List<Manual> = emptyList(),
    val manualContent: ManualContent? = null,
    val machinesLoading: Boolean = true,
    val isLoading: Boolean = false,
    val language: Language = Language.English,
)

sealed interface FleetEvent {
    data object OpenMachines : FleetEvent
    data class OpenMachine(val id: String) : FleetEvent
    data object OpenManuals : FleetEvent
    data class OpenManual(val id: String) : FleetEvent
    data object Back : FleetEvent
}

class FleetViewModel(
    observeAccount: ObserveCurrentAccountUseCase,
    private val getMachines: GetMachinesUseCase,
    private val getMachine: GetMachineUseCase,
    private val getManuals: GetManualsUseCase,
    private val getManualContent: GetManualContentUseCase,
    observeLanguage: ObserveLanguageUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(FleetState(language = observeLanguage().value))
    val state: StateFlow<FleetState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            observeAccount().collectLatest {
                loadJob?.cancel()
                _state.value = FleetState(language = _state.value.language)
                val machines = getMachines()
                _state.update { it.copy(machines = machines, machinesLoading = false) }
            }
        }
        viewModelScope.launch {
            observeLanguage().collect { language -> _state.update { it.copy(language = language) } }
        }
    }

    fun onEvent(event: FleetEvent) {
        when (event) {
            FleetEvent.OpenMachines -> _state.update { it.copy(step = FleetStep.Machines) }
            is FleetEvent.OpenMachine -> openMachine(event.id)
            FleetEvent.OpenManuals -> openManuals()
            is FleetEvent.OpenManual -> openManual(event.id)
            FleetEvent.Back -> back()
        }
    }

    private fun back() {
        loadJob?.cancel()
        _state.update {
            when (it.step) {
                FleetStep.ManualViewer -> it.copy(step = FleetStep.Manuals, manualContent = null, isLoading = false)
                FleetStep.Manuals -> it.copy(step = FleetStep.MachineDetail, manuals = emptyList(), isLoading = false)
                FleetStep.MachineDetail -> it.copy(step = FleetStep.Machines, machine = null, isLoading = false)
                FleetStep.Machines -> it.copy(step = FleetStep.Hub)
                FleetStep.Hub -> it
            }
        }
    }

    private fun openMachine(id: String) {
        loadJob?.cancel()
        _state.update { it.copy(step = FleetStep.MachineDetail, machine = null, isLoading = true) }
        loadJob = viewModelScope.launch {
            val machine = getMachine(id)
            _state.update {
                if (machine == null) it.copy(step = FleetStep.Machines, isLoading = false)
                else it.copy(machine = machine, isLoading = false)
            }
        }
    }

    private fun openManuals() {
        val machine = _state.value.machine ?: return
        loadJob?.cancel()
        _state.update { it.copy(step = FleetStep.Manuals, manuals = emptyList(), isLoading = true) }
        loadJob = viewModelScope.launch {
            val manuals = getManuals(machine.id)
            _state.update { it.copy(manuals = manuals, isLoading = false) }
        }
    }

    private fun openManual(id: String) {
        loadJob?.cancel()
        _state.update { it.copy(step = FleetStep.ManualViewer, manualContent = null, isLoading = true) }
        loadJob = viewModelScope.launch {
            val content = getManualContent(id)
            _state.update {
                if (content == null) it.copy(step = FleetStep.Manuals, isLoading = false)
                else it.copy(manualContent = content, isLoading = false)
            }
        }
    }
}
