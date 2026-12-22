package com.sandvik.mysandvik.domain.auth

import com.sandvik.mysandvik.domain.account.AccountRepository

class SignOutUseCase(
    private val authProvider: AuthProvider,
    private val userRepository: UserRepository,
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke() {
        authProvider.signOut()
        userRepository.clear()
        accountRepository.clearSelection()
    }
}
