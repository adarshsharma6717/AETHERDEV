package com.sandvik.mysandvik.domain.fleet

interface FleetRepository {
    suspend fun machines(accountId: String): List<Machine>
    suspend fun summary(accountId: String): FleetSummary
    suspend fun machine(id: String): Machine?
    suspend fun manuals(machineId: String): List<Manual>
    suspend fun manualContent(id: String): ManualContent?
    suspend fun parts(machineId: String): List<Part>
}
