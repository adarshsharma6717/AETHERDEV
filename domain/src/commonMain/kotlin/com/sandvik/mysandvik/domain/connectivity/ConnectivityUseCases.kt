package com.sandvik.mysandvik.domain.connectivity

import kotlinx.coroutines.flow.StateFlow

class ObserveConnectivityUseCase(private val monitor: ConnectivityMonitor) {
    operator fun invoke(): StateFlow<Boolean> = monitor.isOnline
}

class SetConnectivityUseCase(private val simulator: ConnectivitySimulator) {
    operator fun invoke(online: Boolean) = simulator.setOnline(online)
}
