package com.sandvik.mysandvik.data.mock.auth

import com.sandvik.mysandvik.domain.auth.BiometricAuth
import kotlinx.coroutines.delay

class FakeBiometricAuth(
    private val enrolmentSucceeds: Boolean = true,
    private val latencyMillis: Long = 400,
) : BiometricAuth {
    var isEnabled: Boolean = false
        private set

    override suspend fun enable(): Boolean {
        delay(latencyMillis)
        isEnabled = enrolmentSucceeds
        return enrolmentSucceeds
    }
}
