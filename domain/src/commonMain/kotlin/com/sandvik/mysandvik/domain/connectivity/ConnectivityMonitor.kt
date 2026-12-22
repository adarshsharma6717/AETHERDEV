package com.sandvik.mysandvik.domain.connectivity

import kotlinx.coroutines.flow.StateFlow

/** Tells whether the device can reach the servers. */
interface ConnectivityMonitor {
    val isOnline: StateFlow<Boolean>
}

/** Lets a demo presenter simulate losing and regaining connectivity. Real monitors do not offer this. */
interface ConnectivitySimulator {
    fun setOnline(online: Boolean)
}
