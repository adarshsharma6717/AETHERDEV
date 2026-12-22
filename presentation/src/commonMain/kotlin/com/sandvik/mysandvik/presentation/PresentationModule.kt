package com.sandvik.mysandvik.presentation

import com.sandvik.mysandvik.domain.account.GetAccountsUseCase
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.account.SelectAccountUseCase
import com.sandvik.mysandvik.domain.auth.EnableBiometricSignInUseCase
import com.sandvik.mysandvik.domain.auth.SignInUseCase
import com.sandvik.mysandvik.domain.auth.SignOutUseCase
import com.sandvik.mysandvik.domain.home.GetHomeSummaryUseCase
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.language.SetLanguageUseCase
import com.sandvik.mysandvik.domain.notifications.MarkAllNotificationsReadUseCase
import com.sandvik.mysandvik.domain.notifications.MarkNotificationReadUseCase
import com.sandvik.mysandvik.domain.notifications.ObserveNotificationsUseCase
import com.sandvik.mysandvik.domain.notifications.PublishNotificationUseCase
import com.sandvik.mysandvik.presentation.home.HomeViewModel
import com.sandvik.mysandvik.presentation.notifications.NotificationsViewModel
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
    factoryOf(::ObserveCurrentAccountUseCase)
    factoryOf(::GetHomeSummaryUseCase)
    factoryOf(::ObserveLanguageUseCase)
    factoryOf(::SetLanguageUseCase)
    factoryOf(::ObserveNotificationsUseCase)
    factoryOf(::MarkNotificationReadUseCase)
    factoryOf(::MarkAllNotificationsReadUseCase)
    factoryOf(::PublishNotificationUseCase)
    viewModelOf(::ShellViewModel)
    viewModelOf(::NotificationsViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::SignInViewModel)
}
