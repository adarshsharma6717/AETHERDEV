package com.sandvik.mysandvik.presentation.fleet

import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryCartRepository
import com.sandvik.mysandvik.data.mock.fleet.InMemoryFleetRepository
import com.sandvik.mysandvik.data.mock.language.InMemoryLanguageRepository
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.cart.AddPartToCartUseCase
import com.sandvik.mysandvik.domain.cart.AddToCartUseCase
import com.sandvik.mysandvik.domain.shop.GetProductUseCase
import com.sandvik.mysandvik.data.mock.shop.InMemoryShopRepository
import com.sandvik.mysandvik.domain.fleet.GetFleetSummaryUseCase
import com.sandvik.mysandvik.domain.cart.ObserveCartUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachineUseCase
import com.sandvik.mysandvik.domain.fleet.GetMachinesUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualContentUseCase
import com.sandvik.mysandvik.domain.fleet.GetManualsUseCase
import com.sandvik.mysandvik.domain.fleet.GetPartsUseCase
import com.sandvik.mysandvik.domain.fleet.MachineStatus
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
    private val carts = InMemoryCartRepository()

    private fun fleetViewModel(): FleetViewModel {
        val fleet = InMemoryFleetRepository()
        return FleetViewModel(
            observeAccount = ObserveCurrentAccountUseCase(accounts),
            getMachines = GetMachinesUseCase(accounts, fleet),
            getMachine = GetMachineUseCase(accounts, fleet),
            getManuals = GetManualsUseCase(accounts, fleet),
            getManualContent = GetManualContentUseCase(accounts, fleet),
            getParts = GetPartsUseCase(accounts, fleet),
            addPartToCart = AddPartToCartUseCase(accounts, carts),
            getSummary = GetFleetSummaryUseCase(accounts, fleet),
            getProduct = GetProductUseCase(InMemoryShopRepository()),
            addToCart = AddToCartUseCase(accounts, carts),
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

        assertEquals(listOf("m1", "m2", "m3", "m6"), viewModel.state.value.machines.map { it.id })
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
        assertEquals(MachineStatus.OnOrder, state.machine?.status)
    }

    @Test
    fun theHubKnowsTheWholeFleetNotJustTheListedMachines() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()

        val summary = viewModel.state.value.summary!!
        assertEquals(2_358, summary.totalCount)
        assertEquals(1_674, summary.activeCount)
        assertEquals(71, summary.activePercent)
    }

    @Test
    fun theMachineListCanBeFilteredByStatus() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()

        viewModel.onEvent(FleetEvent.SetStatusFilter(MachineStatus.Active))
        assertEquals(listOf("m1", "m3"), viewModel.state.value.visibleMachines.map { it.id })

        viewModel.onEvent(FleetEvent.SetStatusFilter(MachineStatus.OnOrder))
        assertEquals(listOf("m2"), viewModel.state.value.visibleMachines.map { it.id })

        viewModel.onEvent(FleetEvent.SetStatusFilter(null))
        assertEquals(4, viewModel.state.value.visibleMachines.size)
    }

    @Test
    fun theMachineListCanBeSearchedBySerialModelOrSiteAndCombinesWithTheFilter() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()

        viewModel.onEvent(FleetEvent.SetQuery("th545"))
        assertEquals(listOf("m2"), viewModel.state.value.visibleMachines.map { it.id })

        viewModel.onEvent(FleetEvent.SetQuery("SR1234"))
        assertEquals(listOf("m1"), viewModel.state.value.visibleMachines.map { it.id })

        viewModel.onEvent(FleetEvent.SetQuery("south deep"))
        viewModel.onEvent(FleetEvent.SetStatusFilter(MachineStatus.Inactive))
        assertEquals(listOf("m6"), viewModel.state.value.visibleMachines.map { it.id })
    }

    @Test
    fun recentlyViewedMachinesPutTheLatestFirstWithoutDuplicates() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()

        viewModel.onEvent(FleetEvent.OpenMachine("m3"))
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.Back)
        viewModel.onEvent(FleetEvent.OpenMachine("m2"))
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.Back)
        viewModel.onEvent(FleetEvent.OpenMachine("m3"))
        advanceUntilIdle()

        assertEquals(listOf("m3", "m2"), viewModel.state.value.recentlyViewed.take(2).map { it.id })
        assertEquals(viewModel.state.value.recentlyViewed.size, viewModel.state.value.recentlyViewed.distinctBy { it.id }.size)
    }

    @Test
    fun orderingTheServiceKitAddsItsProductToTheCart() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenMachine("m1"))
        advanceUntilIdle()
        assertEquals("BG01086468", viewModel.state.value.machine?.serviceReminder?.kitPartNumber)

        viewModel.onEvent(FleetEvent.OrderServiceKit)
        advanceUntilIdle()

        val cart = ObserveCartUseCase(accounts, carts)().first()
        assertEquals(listOf("BG01086468"), cart.lines.map { it.product.partNumber })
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
        assertEquals(listOf("d1", "d2", "d8", "d9"), viewModel.state.value.manuals.map { it.id })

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

        assertEquals(listOf("m1", "m2", "m3", "m6"), viewModel.state.value.machines.map { it.id })
        assertEquals(false, viewModel.state.value.machinesLoading)
    }

    @Test
    fun manualsCanBeDownloadedForOfflineUseAndFilteredToThoseDownloaded() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenMachine("m1"))
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenManuals)
        advanceUntilIdle()
        assertEquals(setOf("d1", "d8"), viewModel.state.value.downloadedIds)

        viewModel.onEvent(FleetEvent.ToggleDownload("d2"))
        viewModel.onEvent(FleetEvent.SetDownloadedOnly(true))
        assertEquals(listOf("d1", "d2", "d8"), viewModel.state.value.visibleManuals.map { it.id })

        viewModel.onEvent(FleetEvent.ToggleDownload("d1"))
        assertEquals(listOf("d2", "d8"), viewModel.state.value.visibleManuals.map { it.id })
    }

    @Test
    fun electronicManualsGroupTheManualsOfEveryMachineAndCanBeSearched() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()

        viewModel.onEvent(FleetEvent.OpenElectronicManuals)
        advanceUntilIdle()
        assertEquals(FleetStep.ElectronicManuals, viewModel.state.value.step)
        assertEquals(listOf("m1", "m2", "m3"), viewModel.state.value.visibleManualGroups.map { it.machine.id })

        viewModel.onEvent(FleetEvent.SetManualQuery("th545"))
        assertEquals(listOf("m2"), viewModel.state.value.visibleManualGroups.map { it.machine.id })

        viewModel.onEvent(FleetEvent.SetManualQuery(""))
        viewModel.onEvent(FleetEvent.SetDownloadedOnly(true))
        assertEquals(listOf("m1"), viewModel.state.value.visibleManualGroups.map { it.machine.id })
        assertEquals(listOf("d1", "d8"), viewModel.state.value.visibleManualGroups.single().manuals.map { it.id })

        viewModel.onEvent(FleetEvent.Back)
        assertEquals(FleetStep.Hub, viewModel.state.value.step)
    }

    @Test
    fun theSelectedPartIsAddedToTheCartInTheChosenQuantity() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        openIpc(viewModel)
        viewModel.onEvent(FleetEvent.SelectPart("m1-10"))
        assertEquals(1, viewModel.state.value.partQuantity)

        viewModel.onEvent(FleetEvent.DecreasePartQuantity)
        assertEquals(1, viewModel.state.value.partQuantity)
        viewModel.onEvent(FleetEvent.IncreasePartQuantity)
        viewModel.onEvent(FleetEvent.IncreasePartQuantity)
        viewModel.onEvent(FleetEvent.AddSelectedPartToCart)
        advanceUntilIdle()
        assertEquals(3, ObserveCartUseCase(accounts, carts)().first().itemCount)

        viewModel.onEvent(FleetEvent.SelectPart("m1-13"))
        assertEquals(1, viewModel.state.value.partQuantity)
    }

    private suspend fun kotlinx.coroutines.test.TestScope.openIpc(viewModel: FleetViewModel, machineId: String = "m1") {
        viewModel.onEvent(FleetEvent.OpenMachine(machineId))
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenIpc)
        advanceUntilIdle()
    }

    @Test
    fun theIpcListsThePartsOfTheOpenMachine() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()

        openIpc(viewModel)

        val state = viewModel.state.value
        assertEquals(FleetStep.Ipc, state.step)
        assertEquals(listOf(3, 7, 10, 13, 15), state.parts.map { it.hotspotNumber })
        assertNull(state.selectedPart)
    }

    @Test
    fun selectingAHotspotShowsThatPartsDetailsAndTappingAgainClearsIt() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        openIpc(viewModel)

        viewModel.onEvent(FleetEvent.SelectPart("m1-10"))
        assertEquals("55081177", viewModel.state.value.selectedPart?.partNumber)

        viewModel.onEvent(FleetEvent.SelectPart("m1-13"))
        assertEquals(13, viewModel.state.value.selectedPart?.hotspotNumber)

        viewModel.onEvent(FleetEvent.SelectPart("m1-13"))
        assertNull(viewModel.state.value.selectedPart)
    }

    @Test
    fun addingTheSelectedPartPutsItInTheCartOfTheCurrentAccount() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        openIpc(viewModel)
        viewModel.onEvent(FleetEvent.SelectPart("m1-10"))

        viewModel.onEvent(FleetEvent.AddSelectedPartToCart)
        viewModel.onEvent(FleetEvent.AddSelectedPartToCart)
        advanceUntilIdle()

        val cart = ObserveCartUseCase(accounts, carts)().first()
        assertEquals("south-deep", cart.accountId)
        assertEquals(2, cart.itemCount)
        assertEquals("55081177", cart.lines.single().product.partNumber)
        assertEquals(2 * 246_000L, cart.totalMinor)
        assertEquals("m1-10", viewModel.state.value.addedPartId)

        select(1)
        assertTrue(ObserveCartUseCase(accounts, carts)().first().isEmpty)
    }

    @Test
    fun addingDoesNothingWithoutASelectedPart() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        openIpc(viewModel)

        viewModel.onEvent(FleetEvent.AddSelectedPartToCart)
        advanceUntilIdle()

        assertTrue(ObserveCartUseCase(accounts, carts)().first().isEmpty)
    }

    @Test
    fun selectingAnotherPartClearsTheAddedConfirmation() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        openIpc(viewModel)
        viewModel.onEvent(FleetEvent.SelectPart("m1-10"))
        viewModel.onEvent(FleetEvent.AddSelectedPartToCart)
        advanceUntilIdle()

        viewModel.onEvent(FleetEvent.SelectPart("m1-13"))

        assertNull(viewModel.state.value.addedPartId)
    }

    @Test
    fun backLeavesTheIpcAndClearsItsParts() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        openIpc(viewModel)

        viewModel.onEvent(FleetEvent.Back)

        assertEquals(FleetStep.MachineDetail, viewModel.state.value.step)
        assertTrue(viewModel.state.value.parts.isEmpty())
    }

    @Test
    fun theIpcOfAnotherAccountsMachineHasNoParts() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        viewModel.onEvent(FleetEvent.OpenMachine("m1"))
        advanceUntilIdle()
        val fleet = InMemoryFleetRepository()

        assertTrue(GetPartsUseCase(accounts, fleet)("m4").isEmpty())
        assertTrue(GetPartsUseCase(accounts, fleet)("m1").isNotEmpty())
    }

    @Test
    fun aManualShownFromOutsideMyFleetOpensTheViewerAndBacksOutToItsMachine() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        val manual = InMemoryFleetRepository().manuals("m1").first()

        viewModel.onEvent(FleetEvent.ShowManual("m1", manual.id))
        advanceUntilIdle()
        assertEquals(FleetStep.ManualViewer, viewModel.state.value.step)
        assertEquals(manual.id, viewModel.state.value.manualContent?.manual?.id)

        viewModel.onEvent(FleetEvent.Back)
        assertEquals(FleetStep.Manuals, viewModel.state.value.step)
        viewModel.onEvent(FleetEvent.Back)
        assertEquals(FleetStep.MachineDetail, viewModel.state.value.step)
        assertEquals("m1", viewModel.state.value.machine?.id)
    }

    @Test
    fun aPartShownFromOutsideMyFleetIsSelectedInItsIpc() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        val part = InMemoryFleetRepository().parts("m1").first()

        viewModel.onEvent(FleetEvent.ShowPart("m1", part.id))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(FleetStep.Ipc, state.step)
        assertEquals(part.id, state.selectedPart?.id)
        assertEquals("m1", state.machine?.id)
    }

    @Test
    fun aManualOfAnotherAccountsMachineCannotBeShown() = runTest {
        select(0)
        val viewModel = fleetViewModel()
        advanceUntilIdle()
        val manual = InMemoryFleetRepository().manuals("m4").first()

        viewModel.onEvent(FleetEvent.ShowManual("m4", manual.id))
        advanceUntilIdle()

        assertEquals(FleetStep.Hub, viewModel.state.value.step)
        assertNull(viewModel.state.value.manualContent)
    }
}
