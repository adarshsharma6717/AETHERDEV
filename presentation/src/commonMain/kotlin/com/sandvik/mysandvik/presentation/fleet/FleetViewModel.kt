package com.sandvik.mysandvik.presentation.fleet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.cart.AddPartToCartUseCase
import com.sandvik.mysandvik.domain.cart.AddToCartUseCase
import com.sandvik.mysandvik.domain.fleet.FleetSummary
import com.sandvik.mysandvik.domain.fleet.GetFleetSummaryUseCase
import com.sandvik.mysandvik.domain.fleet.MachineStatus
import com.sandvik.mysandvik.domain.shop.GetProductUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachineUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachinesUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualContentUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualsUseCase
import com.sandvik.mysandvik.domain.fleet.GetPartsUseCase
import com.sandvik.mysandvik.domain.fleet.Machine
import com.sandvik.mysandvik.domain.fleet.ManualContent
import com.sandvik.mysandvik.domain.fleet.Manual
import com.sandvik.mysandvik.domain.fleet.Part
import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** F1 hub, F2 machine list, F3 machine detail, F4 manual list, F5 manual viewer, F6 IPC. */
enum class FleetStep { Hub, Machines, MachineDetail, Manuals, ManualViewer, Ipc, ElectronicManuals }

/** A Machine with its Manuals, as listed on the Electronic manuals screen. */
data class MachineManuals(val machine: Machine, val manuals: List<Manual>)

data class FleetState(
    val step: FleetStep = FleetStep.Hub,
    val machines: List<Machine> = emptyList(),
    val summary: FleetSummary? = null,
    val statusFilter: MachineStatus? = null,
    val query: String = "",
    val recentlyViewed: List<Machine> = emptyList(),
    val machine: Machine? = null,
    val manuals: List<Manual> = emptyList(),
    val manualContent: ManualContent? = null,
    val manualGroups: List<MachineManuals> = emptyList(),
    // Which Manuals are saved for offline use is UI-only for now: there is no download in the domain layer.
    val downloadedIds: Set<String> = setOf("d1", "d8"),
    val downloadedOnly: Boolean = false,
    val manualQuery: String = "",
    val partQuantity: Int = 1,
    val parts: List<Part> = emptyList(),
    val selectedPartId: String? = null,
    val addedPartId: String? = null,
    val machinesLoading: Boolean = true,
    val isLoading: Boolean = false,
    val language: Language = Language.English,
) {
    val selectedPart: Part? get() = parts.firstOrNull { it.id == selectedPartId }

    val visibleManuals: List<Manual>
        get() = manuals.filter { !downloadedOnly || it.id in downloadedIds }

    val visibleManualGroups: List<MachineManuals>
        get() = manualGroups.mapNotNull { group ->
            val machineMatches = listOf(group.machine.model, group.machine.serialNumber).any { it.contains(manualQuery.trim(), ignoreCase = true) }
            val manuals = group.manuals.filter {
                (!downloadedOnly || it.id in downloadedIds) && (machineMatches || it.title.contains(manualQuery.trim(), ignoreCase = true))
            }
            group.copy(manuals = manuals).takeIf { manuals.isNotEmpty() }
        }

    val visibleMachines: List<Machine>
        get() = machines.filter { machine ->
            (statusFilter == null || machine.status == statusFilter) &&
                listOf(machine.name, machine.model, machine.type, machine.site).any { it.contains(query.trim(), ignoreCase = true) }
        }
}

sealed interface FleetEvent {
    data object OpenMachines : FleetEvent
    data class OpenMachine(val id: String) : FleetEvent
    data class SetStatusFilter(val status: MachineStatus?) : FleetEvent
    data class SetQuery(val query: String) : FleetEvent
    data object OrderServiceKit : FleetEvent
    data object OpenManuals : FleetEvent
    data class OpenManual(val id: String) : FleetEvent
    data object OpenIpc : FleetEvent
    data object OpenElectronicManuals : FleetEvent
    data class SetDownloadedOnly(val downloadedOnly: Boolean) : FleetEvent
    data class SetManualQuery(val query: String) : FleetEvent
    data class ToggleDownload(val manualId: String) : FleetEvent
    data object IncreasePartQuantity : FleetEvent
    data object DecreasePartQuantity : FleetEvent
    data class SelectPart(val id: String) : FleetEvent
    data object AddSelectedPartToCart : FleetEvent
    /** Opens a Machine's Manual or Part from outside My fleet, such as a search result; Back climbs from there. */
    data class ShowManual(val machineId: String, val manualId: String) : FleetEvent
    data class ShowPart(val machineId: String, val partId: String) : FleetEvent
    data object Back : FleetEvent
}

class FleetViewModel(
    observeAccount: ObserveCurrentAccountUseCase,
    private val getMachines: GetMachinesUseCase,
    private val getMachine: GetMachineUseCase,
    private val getManuals: GetManualsUseCase,
    private val getManualContent: GetManualContentUseCase,
    private val getParts: GetPartsUseCase,
    private val addPartToCart: AddPartToCartUseCase,
    private val getSummary: GetFleetSummaryUseCase,
    private val getProduct: GetProductUseCase,
    private val addToCart: AddToCartUseCase,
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
                val summary = getSummary()
                // Stand-in for real viewing history: the first Machine counts as already viewed.
                _state.update { it.copy(machines = machines, summary = summary, recentlyViewed = machines.take(1), machinesLoading = false) }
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
            is FleetEvent.SetStatusFilter -> _state.update { it.copy(statusFilter = event.status) }
            is FleetEvent.SetQuery -> _state.update { it.copy(query = event.query) }
            FleetEvent.OrderServiceKit -> orderServiceKit()
            FleetEvent.OpenManuals -> openManuals()
            is FleetEvent.OpenManual -> openManual(event.id)
            FleetEvent.OpenIpc -> openIpc()
            FleetEvent.OpenElectronicManuals -> openElectronicManuals()
            is FleetEvent.SetDownloadedOnly -> _state.update { it.copy(downloadedOnly = event.downloadedOnly) }
            is FleetEvent.SetManualQuery -> _state.update { it.copy(manualQuery = event.query) }
            is FleetEvent.ToggleDownload -> _state.update {
                it.copy(downloadedIds = if (event.manualId in it.downloadedIds) it.downloadedIds - event.manualId else it.downloadedIds + event.manualId)
            }
            FleetEvent.IncreasePartQuantity -> _state.update { it.copy(partQuantity = it.partQuantity + 1, addedPartId = null) }
            FleetEvent.DecreasePartQuantity -> _state.update { it.copy(partQuantity = (it.partQuantity - 1).coerceAtLeast(1), addedPartId = null) }
            is FleetEvent.SelectPart -> _state.update {
                if (it.step != FleetStep.Ipc || it.parts.none { part -> part.id == event.id }) it
                else it.copy(selectedPartId = event.id.takeUnless { id -> id == it.selectedPartId }, addedPartId = null, partQuantity = 1)
            }
            FleetEvent.AddSelectedPartToCart -> addSelectedPart()
            is FleetEvent.ShowManual -> showManual(event.machineId, event.manualId)
            is FleetEvent.ShowPart -> showPart(event.machineId, event.partId)
            FleetEvent.Back -> back()
        }
    }

    private fun back() {
        loadJob?.cancel()
        _state.update {
            // Still loading a Machine opened from outside My fleet, so there is no Machine to return to.
            if (it.machine == null && it.step in setOf(FleetStep.Ipc, FleetStep.ManualViewer, FleetStep.Manuals)) {
                return@update it.copy(step = FleetStep.Hub, isLoading = false)
            }
            when (it.step) {
                FleetStep.Ipc -> it.copy(step = FleetStep.MachineDetail, parts = emptyList(), selectedPartId = null, addedPartId = null, isLoading = false)
                FleetStep.ManualViewer -> it.copy(step = FleetStep.Manuals, manualContent = null, isLoading = false)
                FleetStep.Manuals -> it.copy(step = FleetStep.MachineDetail, manuals = emptyList(), isLoading = false)
                FleetStep.MachineDetail -> it.copy(step = FleetStep.Machines, machine = null, isLoading = false)
                FleetStep.Machines -> it.copy(step = FleetStep.Hub, query = "", statusFilter = null)
                FleetStep.ElectronicManuals -> it.copy(step = FleetStep.Hub, manualGroups = emptyList(), downloadedOnly = false, manualQuery = "", isLoading = false)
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
                else it.copy(
                    machine = machine,
                    recentlyViewed = (listOf(machine) + it.recentlyViewed.filter { recent -> recent.id != machine.id }).take(3),
                    isLoading = false,
                )
            }
        }
    }

    private fun orderServiceKit() {
        val reminder = _state.value.machine?.serviceReminder ?: return
        viewModelScope.launch { getProduct(reminder.kitProductId)?.let { addToCart(it) } }
    }

    private fun openManuals() {
        val machine = _state.value.machine ?: return
        loadJob?.cancel()
        _state.update { it.copy(step = FleetStep.Manuals, manuals = emptyList(), downloadedOnly = false, isLoading = true) }
        loadJob = viewModelScope.launch {
            val manuals = getManuals(machine.id)
            _state.update { it.copy(manuals = manuals, isLoading = false) }
        }
    }

    private fun openIpc() {
        val machine = _state.value.machine ?: return
        loadJob?.cancel()
        _state.update { it.copy(step = FleetStep.Ipc, parts = emptyList(), selectedPartId = null, addedPartId = null, isLoading = true) }
        loadJob = viewModelScope.launch {
            val parts = getParts(machine.id)
            _state.update { it.copy(parts = parts, isLoading = false) }
        }
    }

    private fun openElectronicManuals() {
        loadJob?.cancel()
        _state.update { it.copy(step = FleetStep.ElectronicManuals, manualGroups = emptyList(), downloadedOnly = false, manualQuery = "", isLoading = true) }
        loadJob = viewModelScope.launch {
            val groups = _state.value.machines.map { MachineManuals(it, getManuals(it.id)) }.filter { it.manuals.isNotEmpty() }
            _state.update { it.copy(manualGroups = groups, isLoading = false) }
        }
    }

    private fun addSelectedPart() {
        val part = _state.value.selectedPart ?: return
        val quantity = _state.value.partQuantity
        viewModelScope.launch {
            val added = addPartToCart(part, quantity)
            _state.update { if (added && it.selectedPartId == part.id) it.copy(addedPartId = part.id) else it }
        }
    }

    private fun showManual(machineId: String, manualId: String) {
        loadJob?.cancel()
        _state.update { it.copy(step = FleetStep.ManualViewer, machine = null, manualContent = null, manuals = emptyList(), isLoading = true) }
        loadJob = viewModelScope.launch {
            val machine = getMachine(machineId)
            val manuals = if (machine == null) emptyList() else getManuals(machineId)
            val content = if (machine == null) null else getManualContent(manualId)
            _state.update {
                if (content == null) it.copy(step = FleetStep.Hub, isLoading = false)
                else it.copy(machine = machine, manuals = manuals, manualContent = content, isLoading = false)
            }
        }
    }

    private fun showPart(machineId: String, partId: String) {
        loadJob?.cancel()
        _state.update { it.copy(step = FleetStep.Ipc, machine = null, parts = emptyList(), selectedPartId = null, addedPartId = null, isLoading = true) }
        loadJob = viewModelScope.launch {
            val machine = getMachine(machineId)
            val parts = if (machine == null) emptyList() else getParts(machineId)
            _state.update {
                if (machine == null || parts.none { part -> part.id == partId }) it.copy(step = FleetStep.Hub, isLoading = false)
                else it.copy(machine = machine, parts = parts, selectedPartId = partId, isLoading = false)
            }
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
