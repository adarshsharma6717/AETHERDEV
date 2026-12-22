package com.sandvik.mysandvik.presentation

import com.sandvik.mysandvik.domain.account.GetAccountsUseCase
import com.sandvik.mysandvik.domain.account.SelectAccountUseCase
import com.sandvik.mysandvik.domain.auth.EnableBiometricSignInUseCase
import com.sandvik.mysandvik.domain.auth.SignInUseCase
import com.sandvik.mysandvik.domain.auth.SignOutUseCase
import com.sandvik.mysandvik.presentation.shell.ShellViewModel
import com.sandvik.mysandvik.presentation.signin.SignInViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    factoryOf(::SignInUseCase)
    factoryOf(::EnableBiometricSignInUseCase)
    factoryOf(::GetAccountsUseCase)
    factoryOf(::SelectAccountUseCase)
    factoryOf(::SignOutUseCase)
    viewModelOf(::ShellViewModel)
    viewModelOf(::SignInViewModel)
}
