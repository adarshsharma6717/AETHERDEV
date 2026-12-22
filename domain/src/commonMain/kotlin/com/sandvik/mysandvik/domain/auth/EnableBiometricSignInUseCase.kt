package com.sandvik.mysandvik.domain.auth

class EnableBiometricSignInUseCase(private val biometricAuth: BiometricAuth) {
    suspend operator fun invoke(): Boolean = biometricAuth.enable()
}
