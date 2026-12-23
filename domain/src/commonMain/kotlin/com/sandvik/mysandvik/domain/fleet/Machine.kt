package com.sandvik.mysandvik.domain.fleet

enum class MachineStatus { Active, Inactive, OnOrder }

/** A recurring service coming up for a Machine, with the Product kit that covers it. */
data class ServiceReminder(val intervalHours: Int, val dueInHours: Int, val kitProductId: String, val kitPartNumber: String)

/** A unit in an Account's fleet. [name] is the identifier shown to people, usually the serial number. */
data class Machine(
    val id: String,
    val accountId: String,
    val name: String,
    val model: String,
    val type: String,
    val serialNumber: String,
    val site: String,
    val location: String,
    val status: MachineStatus,
    val operatingHours: Int,
    val serviceReminder: ServiceReminder? = null,
)

/** How big the Account's whole fleet is; the app only lists a sample of the Machines. */
data class FleetSummary(
    val activeCount: Int,
    val inactiveCount: Int,
    val onOrderCount: Int,
    val activePercent: Int,
    val inactivePercent: Int,
    val onOrderPercent: Int,
) {
    val totalCount: Int get() = activeCount + inactiveCount + onOrderCount

    fun count(status: MachineStatus): Int = when (status) {
        MachineStatus.Active -> activeCount
        MachineStatus.Inactive -> inactiveCount
        MachineStatus.OnOrder -> onOrderCount
    }
}

/** An electronic document describing a Machine. */
data class Manual(
    val id: String,
    val machineId: String,
    val title: String,
    val pageCount: Int,
    val revision: String,
    val sizeMb: Int = 0,
)

data class ManualPage(val heading: String, val body: String)

data class ManualContent(val manual: Manual, val pages: List<ManualPage>)
