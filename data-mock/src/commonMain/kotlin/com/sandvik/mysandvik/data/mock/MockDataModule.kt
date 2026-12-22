package com.sandvik.mysandvik.data.mock

import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.auth.FakeAuthProvider
import com.sandvik.mysandvik.data.mock.auth.FakeBiometricAuth
import com.sandvik.mysandvik.data.mock.auth.InMemoryUserRepository
import com.sandvik.mysandvik.domain.account.AccountRepository
import com.sandvik.mysandvik.domain.auth.AuthProvider
import com.sandvik.mysandvik.domain.auth.BiometricAuth
import com.sandvik.mysandvik.domain.auth.UserRepository
import org.koin.dsl.module

/** Binds mock implementations of the domain repositories. Swap this module to connect a real data source. */
val mockDataModule = module {
    single<AuthProvider> { FakeAuthProvider() }
    single<BiometricAuth> { FakeBiometricAuth() }
    single<UserRepository> { InMemoryUserRepository() }
    single<AccountRepository> { InMemoryAccountRepository() }
}
