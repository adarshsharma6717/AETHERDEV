package com.sandvik.mysandvik.presentation.fleet

import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.fleet.InMemoryFleetRepository
import com.sandvik.mysandvik.data.mock.language.InMemoryLanguageRepository
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachineUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachinesUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualContentUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualsUseCase
import com.sandvik.mysandvik.domain.fleet.MachineStatus
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FleetViewModelTest {
    private val accounts = InMemoryAccountRepository()

    private fun fleetViewModel(): FleetViewModel {
        val fleet = InMemoryFleetRepository()
        return FleetViewModel(
            observeAccount = ObserveCurrentAccountUseCase(accounts),
            getMachines = GetMachinesUseCase(accounts, fleet),
            getMachine = GetMachineUseCase(accounts, fleet),
            getManuals = GetManualsUseCase(accounts, fleet),
            getManualContent = GetManualContentUseCase(accounts, fleet),
            observeLanguage = ObserveLanguageUseCase(InMemoryLanguageRepository()),
        )
    }

    private suspend fun select(index: Int) = accounts.select(accounts.accountsForCurrentUser()[index])

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun listsOnlyTheMachinesOfTheSelectedAccount() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()

        assertEquals(listOf("m1", "m2", "m3"), viewModel.state.value.machines.map { it.id })
    }

    @Test
    fun switchingAccountChangesTheMachinesAndReturnsToTheHub() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenMachines)
        viewModel.onEvent(FleetEvent.OpenMachine("m1"))
        advanceUntilIdle()

        select(1)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(FleetStep.Hub, state.step)
        assertNull(state.machine)
        assertEquals(listOf("m4", "m5"), state.machines.map { it.id })
    }

    @Test
    fun machineDetailShowsItsStatus() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()

        viewModel.onEvent(FleetEvent.OpenMachine("m2"))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(FleetStep.MachineDetail, state.step)
        assertEquals(MachineStatus.ServiceDue, state.machine?.status)
    }

    @Test
    fun aMachineOfAnotherAccountCannotBeOpened() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenMachines)

        viewModel.onEvent(FleetEvent.OpenMachine("m4"))
        advanceUntilIdle()

        assertEquals(FleetStep.Machines, viewModel.state.value.step)
        assertNull(viewModel.state.value.machine)
    }

    @Test
    fun manualsAreListedForTheOpenMachineAndOpenInTheViewer() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenMachine("m1"))
        advanceUntilIdle()

        viewModel.onEvent(FleetEvent.OpenManuals)
        advanceUntilIdle()
        assertEquals(FleetStep.Manuals, viewModel.state.value.step)
        assertEquals(listOf("d1", "d2"), viewModel.state.value.manuals.map { it.id })

        viewModel.onEvent(FleetEvent.OpenManual("d2"))
        advanceUntilIdle()
        val state = viewModel.state.value
        assertEquals(FleetStep.ManualViewer, state.step)
        assertEquals("d2", state.manualContent?.manual?.id)
        assertTrue(state.manualContent!!.pages.isNotEmpty())
    }

    @Test
    fun backWalksFromTheViewerToTheHub() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenMachines)
        viewModel.onEvent(FleetEvent.OpenMachine("m1"))
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenManuals)
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenManual("d1"))
        advanceUntilIdle()

        val steps = buildList {
            repeat(4) {
                viewModel.onEvent(FleetEvent.Back)
                add(viewModel.state.value.step)
            }
        }

        assertEquals(listOf(FleetStep.Manuals, FleetStep.MachineDetail, FleetStep.Machines, FleetStep.Hub), steps)
    }

    @Test
    fun aSlowLoadCannotOverwriteALaterOne() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()

        viewModel.onEvent(FleetEvent.OpenMachine("m1"))
        viewModel.onEvent(FleetEvent.OpenMachine("m2"))
        advanceUntilIdle()

        assertEquals("m2", viewModel.state.value.machine?.id)
    }

    @Test
    fun aManualOfAnotherAccountCannotBeOpened() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenMachine("m1"))
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenManuals)
        advanceUntilIdle()

        viewModel.onEvent(FleetEvent.OpenManual("d5"))
        advanceUntilIdle()

        assertEquals(FleetStep.Manuals, viewModel.state.value.step)
        assertNull(viewModel.state.value.manualContent)
    }

    @Test
    fun openingAMachineDoesNotEndTheMachineListLoad() = runTest {
        select(0)
        val viewModel = fleetViewModel()

        viewModel.onEvent(FleetEvent.OpenMachine("m1"))
        advanceUntilIdle()

        assertEquals(listOf("m1", "m2", "m3"), viewModel.state.value.machines.map { it.id })
        assertEquals(false, viewModel.state.value.machinesLoading)
    }
}
