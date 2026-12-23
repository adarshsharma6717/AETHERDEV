package com.sandvik.mysandvik.data.mock.fleet

import com.sandvik.mysandvik.domain.fleet.FleetRepository
import com.sandvik.mysandvik.domain.fleet.FleetSummary
import com.sandvik.mysandvik.domain.fleet.Machine
import com.sandvik.mysandvik.domain.fleet.MachineStatus
import com.sandvik.mysandvik.domain.fleet.Manual
import com.sandvik.mysandvik.domain.fleet.ManualContent
import com.sandvik.mysandvik.domain.fleet.ManualPage
import com.sandvik.mysandvik.domain.fleet.Part
import com.sandvik.mysandvik.domain.fleet.ServiceReminder
import kotlinx.coroutines.delay

/** Fleet content follows the Figma fleet frames (F1-F3); only a sample of each Account's Machines is listed. */
class InMemoryFleetRepository(private val latencyMillis: Long = 200) : FleetRepository {

    override suspend fun summary(accountId: String): FleetSummary {
        delay(latencyMillis)
        return SUMMARIES.getValue(accountId)
    }

    override suspend fun machines(accountId: String): List<Machine> {
        delay(latencyMillis)
        return MACHINES.filter { it.accountId == accountId }
    }

    override suspend fun machine(id: String): Machine? {
        delay(latencyMillis)
        return MACHINES.firstOrNull { it.id == id }
    }

    override suspend fun manuals(machineId: String): List<Manual> {
        delay(latencyMillis)
        return MANUALS.filter { it.machineId == machineId }
    }

    override suspend fun manualContent(id: String): ManualContent? {
        delay(latencyMillis)
        val manual = MANUALS.firstOrNull { it.id == id } ?: return null
        return ManualContent(manual, pagesFor(manual))
    }

    override suspend fun parts(machineId: String): List<Part> {
        delay(latencyMillis)
        val machine = MACHINES.firstOrNull { it.id == machineId } ?: return emptyList()
        return CATALOGUES[machine.model].orEmpty().map { it.copy(id = "$machineId-${it.hotspotNumber}", machineId = machineId) }
    }

    private fun pagesFor(manual: Manual) = listOf(
        ManualPage("1. Safety", "Read all safety instructions before operating or servicing this machine. Lock out power before maintenance."),
        ManualPage("2. Overview", "${manual.title} describes the machine, its main components and recommended operating limits."),
        ManualPage("3. Routine checks", "Inspect hoses, filters and fasteners at every shift. Record findings in the service log."),
    )

    private companion object {
        fun machine(
            id: String, accountId: String, serial: String, model: String, type: String, site: String, location: String,
            status: MachineStatus, hours: Int, reminder: ServiceReminder? = null,
        ) = Machine(id, accountId, serial, model, type, serial, site, location, status, hours, reminder)

        val SUMMARIES = mapOf(
            "south-deep" to FleetSummary(1_674, 519, 165, 71, 22, 6),
            "mponeng" to FleetSummary(768, 336, 96, 64, 28, 8),
        )

        val MACHINES = listOf(
            machine("m1", "south-deep", "SR123456", "DB120", "Production drill rig", "South Deep Gold Mine", "Main shaft", MachineStatus.Active, 1_682,
                ServiceReminder(intervalHours = 1_800, dueInHours = 120, kitProductId = "k1", kitPartNumber = "BG01086468")),
            machine("m2", "south-deep", "102-10191", "TH545i", "Underground truck", "South Deep Gold Mine", "", MachineStatus.OnOrder, 0),
            machine("m3", "south-deep", "SR118842", "LH517i", "Underground loader", "South Deep Gold Mine", "Twin shaft", MachineStatus.Active, 5_940),
            machine("m6", "south-deep", "SR109934", "DD422i", "Development drill", "South Deep Gold Mine", "", MachineStatus.Inactive, 9_120),
            machine("m4", "mponeng", "SR204417", "DL432i", "Production drill rig", "Mponeng Operations", "Shaft 6", MachineStatus.Active, 2_130),
            machine("m5", "mponeng", "SR205533", "LH514", "Underground loader", "Mponeng Operations", "Stope 12", MachineStatus.Active, 9_320),
        )

        fun part(number: Int, name: String, partNumber: String, description: String, price: Long, x: Float, y: Float) =
            Part("", "", number, name, partNumber, description, price * 100, "ZAR", x, y)

        // Parts are shared by every Machine of the same model.
        val CATALOGUES = mapOf(
            "DB120" to listOf(
                part(3, "Feed chain", "55610031", "Replacement feed chain for the rock drill feed.", 9_400, 0.22f, 0.30f),
                part(7, "Hydraulic hose, 1 in", "55340210", "High-pressure hose assembly with crimped ends.", 1_780, 0.70f, 0.28f),
                part(10, "Drifter shank adapter", "55081177", "Transfers percussion from the drifter to the rod.", 2_460, 0.45f, 0.52f),
                part(13, "Pressure relief valve", "55340377", "Cartridge relief valve, adjustable.", 5_240, 0.74f, 0.68f),
                part(15, "Hydraulic return filter", "55230012", "Return line filter element.", 1_290, 0.28f, 0.72f),
            ),
            "LH517i" to listOf(
                part(1, "Bucket tooth", "55780010", "Bucket tooth for the loader bucket.", 2_800, 0.25f, 0.60f),
                part(6, "Lift cylinder seal kit", "55450019", "Complete seal set for the lift cylinder.", 6_730, 0.55f, 0.35f),
                part(8, "Toggle seat", "55120455", "Toggle seat for the articulation joint.", 3_150, 0.50f, 0.70f),
            ),
            "DL432i" to listOf(
                part(4, "Rotation motor seal kit", "55450044", "Seal kit for the rotation motor.", 4_100, 0.35f, 0.45f),
                part(10, "Drill rod T51, 3.1 m", "55072034", "Extension rod for top hammer rigs.", 3_120, 0.62f, 0.30f),
                part(13, "Air filter, primary", "55230045", "Primary air intake filter.", 940, 0.70f, 0.70f),
            ),
            "LH514" to listOf(
                part(1, "Bucket tooth", "55780010", "Bucket tooth for the loader bucket.", 2_800, 0.25f, 0.60f),
                part(6, "Lift cylinder seal kit", "55450019", "Complete seal set for the lift cylinder.", 6_730, 0.55f, 0.35f),
                part(11, "Hydraulic filter", "55230012", "Return line filter element.", 1_290, 0.75f, 0.65f),
            ),
        )

        val MANUALS = listOf(
            Manual("d1", "m1", "Operator's manual", 148, "Rev 7", 24),
            Manual("d2", "m1", "Maintenance manual", 212, "Rev 5", 38),
            Manual("d3", "m2", "Operator's manual", 148, "Rev 7", 31),
            Manual("d4", "m3", "Operator's manual", 96, "Rev 3", 22),
            Manual("d5", "m4", "Operator's manual", 164, "Rev 4", 28),
            Manual("d6", "m5", "Operator's manual", 130, "Rev 6", 26),
            Manual("d7", "m5", "Safety instructions", 24, "Rev 2", 4),
            Manual("d8", "m1", "Safety instructions", 24, "Rev 2", 4),
            Manual("d9", "m1", "Electrical diagrams", 60, "Rev 3", 16),
        )
    }
}
