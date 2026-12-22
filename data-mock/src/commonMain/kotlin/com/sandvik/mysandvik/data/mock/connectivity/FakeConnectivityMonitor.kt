package com.sandvik.mysandvik.data.mock.connectivity

import com.sandvik.mysandvik.domain.connectivity.ConnectivityMonitor
import com.sandvik.mysandvik.domain.connectivity.ConnectivitySimulator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Starts online; [setOnline] simulates going offline and coming back. */
class FakeConnectivityMonitor(initiallyOnline: Boolean = true) : ConnectivityMonitor, ConnectivitySimulator {
    private val online = MutableStateFlow(initiallyOnline)
    override val isOnline: StateFlow<Boolean> = online.asStateFlow()

    override fun setOnline(online: Boolean) {
        this.online.value = online
    }
}
