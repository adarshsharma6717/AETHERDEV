package com.sandvik.mysandvik.data.mock.fleet

import com.sandvik.mysandvik.domain.fleet.FleetRepository
import com.sandvik.mysandvik.domain.fleet.Machine
import com.sandvik.mysandvik.domain.fleet.MachineStatus
import com.sandvik.mysandvik.domain.fleet.Manual
import com.sandvik.mysandvik.domain.fleet.ManualContent
import com.sandvik.mysandvik.domain.fleet.ManualPage
import kotlinx.coroutines.delay

/** Fleet content is invented: the Figma fleet frames (F1-F5) could not be read. */
class InMemoryFleetRepository(private val latencyMillis: Long = 200) : FleetRepository {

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

    private fun pagesFor(manual: Manual) = listOf(
        ManualPage("1. Safety", "Read all safety instructions before operating or servicing this machine. Lock out power before maintenance."),
        ManualPage("2. Overview", "${manual.title} describes the machine, its main components and recommended operating limits."),
        ManualPage("3. Routine checks", "Inspect hoses, filters and fasteners at every shift. Record findings in the service log."),
    )

    private companion object {
        fun machine(id: String, accountId: String, name: String, model: String, serial: String, location: String, status: MachineStatus, hours: Int) =
            Machine(id, accountId, name, model, serial, location, status, hours)

        val MACHINES = listOf(
            machine("m1", "south-deep", "Drill rig 14", "DB120", "SN-120-0414", "Level 82 west", MachineStatus.Active, 4_210),
            machine("m2", "south-deep", "Drill rig 16", "DB120", "SN-120-0416", "Level 82 east", MachineStatus.ServiceDue, 6_880),
            machine("m3", "south-deep", "Jaw crusher 2", "CJ211", "SN-211-0202", "Crusher plant", MachineStatus.Inactive, 12_450),
            machine("m4", "mponeng", "Drill rig 3", "DL432i", "SN-432-0103", "Shaft 6", MachineStatus.Active, 2_130),
            machine("m5", "mponeng", "Loader 7", "LH514", "SN-514-0007", "Stope 12", MachineStatus.ServiceDue, 9_320),
        )

        val MANUALS = listOf(
            Manual("d1", "m1", "Operator's manual DB120", 148, "Rev 7"),
            Manual("d2", "m1", "Maintenance manual DB120", 212, "Rev 5"),
            Manual("d3", "m2", "Operator's manual DB120", 148, "Rev 7"),
            Manual("d4", "m3", "Maintenance manual CJ211", 96, "Rev 3"),
            Manual("d5", "m4", "Operator's manual DL432i", 164, "Rev 4"),
            Manual("d6", "m5", "Operator's manual LH514", 130, "Rev 6"),
            Manual("d7", "m5", "Safety instructions LH514", 24, "Rev 2"),
        )
    }
}
