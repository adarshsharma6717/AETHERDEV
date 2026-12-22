package com.sandvik.mysandvik.domain.auth

class SignInUseCase(
    private val authProvider: AuthProvider,
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(credentials: Credentials): AuthResult =
        authProvider.signIn(credentials).also { result ->
            if (result is AuthResult.Success) userRepository.save(result.user)
        }
}
