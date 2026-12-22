package com.sandvik.mysandvik.domain.fleet

enum class MachineStatus { Active, ServiceDue, Inactive }

/** A unit in an Account's fleet. */
data class Machine(
    val id: String,
    val accountId: String,
    val name: String,
    val model: String,
    val serialNumber: String,
    val location: String,
    val status: MachineStatus,
    val operatingHours: Int,
)

/** An electronic document describing a Machine. */
data class Manual(
    val id: String,
    val machineId: String,
    val title: String,
    val pageCount: Int,
    val revision: String,
)

data class ManualPage(val heading: String, val body: String)

data class ManualContent(val manual: Manual, val pages: List<ManualPage>)
