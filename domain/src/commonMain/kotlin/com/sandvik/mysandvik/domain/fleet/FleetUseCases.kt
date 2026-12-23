package com.sandvik.mysandvik.domain.fleet

import com.sandvik.mysandvik.domain.account.AccountRepository

/** Lists the Machines of the selected Account. */
class GetMachinesUseCase(private val accounts: AccountRepository, private val fleet: FleetRepository) {
    suspend operator fun invoke(): List<Machine> {
        val account = accounts.currentAccount.value ?: return emptyList()
        return fleet.machines(account.id)
    }
}

/** The size and status split of the selected Account's whole fleet. */
class GetFleetSummaryUseCase(private val accounts: AccountRepository, private val fleet: FleetRepository) {
    suspend operator fun invoke(): FleetSummary? {
        val account = accounts.currentAccount.value ?: return null
        return fleet.summary(account.id)
    }
}

/** Returns a Machine only when it belongs to the selected Account. */
class GetMachineUseCase(private val accounts: AccountRepository, private val fleet: FleetRepository) {
    suspend operator fun invoke(id: String): Machine? {
        val account = accounts.currentAccount.value ?: return null
        return fleet.machine(id)?.takeIf { it.accountId == account.id }
    }
}

/** Lists a Machine's Manuals, only when the Machine belongs to the selected Account. */
class GetManualsUseCase(private val accounts: AccountRepository, private val fleet: FleetRepository) {
    suspend operator fun invoke(machineId: String): List<Manual> {
        val account = accounts.currentAccount.value ?: return emptyList()
        if (fleet.machine(machineId)?.accountId != account.id) return emptyList()
        return fleet.manuals(machineId)
    }
}

/** Returns a Manual's content only when its Machine belongs to the selected Account. */
class GetManualContentUseCase(private val accounts: AccountRepository, private val fleet: FleetRepository) {
    suspend operator fun invoke(id: String): ManualContent? {
        val account = accounts.currentAccount.value ?: return null
        val content = fleet.manualContent(id) ?: return null
        return content.takeIf { fleet.machine(it.manual.machineId)?.accountId == account.id }
    }
}

/** Lists the Parts of a Machine's IPC, only when the Machine belongs to the selected Account. */
class GetPartsUseCase(private val accounts: AccountRepository, private val fleet: FleetRepository) {
    suspend operator fun invoke(machineId: String): List<Part> {
        val account = accounts.currentAccount.value ?: return emptyList()
        if (fleet.machine(machineId)?.accountId != account.id) return emptyList()
        return fleet.parts(machineId)
    }
}
