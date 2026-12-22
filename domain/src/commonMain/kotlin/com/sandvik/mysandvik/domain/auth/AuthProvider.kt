package com.sandvik.mysandvik.domain.auth

data class Credentials(val email: String, val password: String)

enum class AuthFailure { InvalidCredentials, Unavailable }

sealed interface AuthResult {
    data class Success(val user: User) : AuthResult
    data class Failure(val reason: AuthFailure) : AuthResult
}

/** Identity provider (Azure B2C). Implementations are per platform; the mock module supplies a fake. */
interface AuthProvider {
    suspend fun signIn(credentials: Credentials): AuthResult
    suspend fun signInWithSso(): AuthResult
    suspend fun signOut()
}
