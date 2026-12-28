package com.sandvik.mysandvik.data.mock.auth

import com.sandvik.mysandvik.domain.auth.AuthFailure
import com.sandvik.mysandvik.domain.auth.AuthProvider
import com.sandvik.mysandvik.domain.auth.AuthResult
import com.sandvik.mysandvik.domain.auth.Credentials
import com.sandvik.mysandvik.domain.auth.User
import kotlinx.coroutines.delay

/**
 * Stands in for Azure B2C. Any well-formed email with a password other than [REJECTED_PASSWORD] signs in,
 * so the failure path can be exercised by typing that password.
 */
class FakeAuthProvider(private val latencyMillis: Long = 800) : AuthProvider {
    override suspend fun signIn(credentials: Credentials): AuthResult {
        delay(latencyMillis)
        if (credentials.password == REJECTED_PASSWORD || '@' !in credentials.email) {
            return AuthResult.Failure(AuthFailure.InvalidCredentials)
        }
        return AuthResult.Success(userFor(credentials.email))
    }

    override suspend fun signInWithSso(): AuthResult {
        delay(latencyMillis)
        return AuthResult.Success(userFor(SSO_EMAIL))
    }

    override suspend fun signOut() = Unit

    private fun userFor(email: String) =
        User(
            id = email,
            email = email,
            name = email.substringBefore('@').split('.').joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } },
            jobTitle = "Maintenance planner",
            phone = "+27 82 555 0142",
        )

    companion object {
        const val REJECTED_PASSWORD = "wrong"
        private const val SSO_EMAIL = "anna.berg@southdeep.co.za"
    }
}
