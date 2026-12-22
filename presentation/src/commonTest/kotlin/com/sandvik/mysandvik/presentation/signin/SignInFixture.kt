package com.sandvik.mysandvik.presentation.signin

import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.auth.FakeAuthProvider
import com.sandvik.mysandvik.data.mock.auth.FakeBiometricAuth
import com.sandvik.mysandvik.data.mock.auth.InMemoryUserRepository
import com.sandvik.mysandvik.domain.account.GetAccountsUseCase
import com.sandvik.mysandvik.domain.account.SelectAccountUseCase
import com.sandvik.mysandvik.domain.auth.EnableBiometricSignInUseCase
import com.sandvik.mysandvik.domain.auth.SignInUseCase
import com.sandvik.mysandvik.domain.auth.SignOutUseCase

fun signInViewModel(
    biometric: FakeBiometricAuth = FakeBiometricAuth(),
    accounts: InMemoryAccountRepository = InMemoryAccountRepository(),
    users: InMemoryUserRepository = InMemoryUserRepository(),
): SignInViewModel {
    val authProvider = FakeAuthProvider()
    return SignInViewModel(
        signIn = SignInUseCase(authProvider, users),
        enableBiometric = EnableBiometricSignInUseCase(biometric),
        getAccounts = GetAccountsUseCase(accounts),
        selectAccount = SelectAccountUseCase(accounts),
        signOut = SignOutUseCase(authProvider, users, accounts),
    )
}
