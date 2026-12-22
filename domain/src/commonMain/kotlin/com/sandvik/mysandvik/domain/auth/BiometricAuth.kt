package com.sandvik.mysandvik.domain.auth

/** Device biometric (Face ID / fingerprint) sign-in capability. */
interface BiometricAuth {
    /** Asks the device to enrol biometric sign-in; returns false if the user or device refuses. */
    suspend fun enable(): Boolean
}
