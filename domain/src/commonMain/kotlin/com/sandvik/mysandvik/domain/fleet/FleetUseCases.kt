package com.sandvik.mysandvik.domain.fleet

import com.sandvik.mysandvik.domain.account.AccountRepository

/** Lists the Machines of the selected Account. */
class GetMachinesUseCase(private val accounts: AccountRepository, private val fleet: FleetRepository) {
    suspend operator fun invoke(): List<Machine> {
        val account = accounts.currentAccount.value ?: return emptyList()
        return fleet.machines(account.id)
    }
}

/** Returns a Machine only when it belongs to the selected Account. */
class GetMachineUseCase(private val accounts: AccountRepository, private val fleet: FleetRepository) {
    suspend operator fun invoke(id: String): Machine? {
        val account = accounts.currentAccount.value ?: return null
        return fleet.machine(id)?.takeIf { it.accountId == account.id }
    }
}

class GetManualsUseCase(private val fleet: FleetRepository) {
    suspend operator fun invoke(machineId: String): List<Manual> = fleet.manuals(machineId)
}

class GetManualContentUseCase(private val fleet: FleetRepository) {
    suspend operator fun invoke(id: String): ManualContent? = fleet.manualContent(id)
}
