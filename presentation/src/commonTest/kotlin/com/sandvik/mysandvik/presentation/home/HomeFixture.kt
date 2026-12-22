package com.sandvik.mysandvik.presentation.home

import com.sandvik.mysandvik.data.mock.account.InMemoryAccountRepository
import com.sandvik.mysandvik.data.mock.cart.InMemoryCartRepository
import com.sandvik.mysandvik.data.mock.home.InMemoryHomeRepository
import com.sandvik.mysandvik.data.mock.language.InMemoryLanguageRepository
import com.sandvik.mysandvik.data.mock.notifications.InMemoryNotificationRepository
import com.sandvik.mysandvik.domain.account.GetAccountsUseCase
import com.sandvik.mysandvik.domain.account.ObserveCurrentAccountUseCase
import com.sandvik.mysandvik.domain.account.SelectAccountUseCase
import com.sandvik.mysandvik.domain.cart.ObserveCartUseCase
import com.sandvik.mysandvik.domain.home.GetHomeSummaryUseCase
import com.sandvik.mysandvik.domain.language.ObserveLanguageUseCase
import com.sandvik.mysandvik.domain.language.SetLanguageUseCase
import com.sandvik.mysandvik.domain.notifications.ObserveNotificationsUseCase

fun homeViewModel(
    accounts: InMemoryAccountRepository = InMemoryAccountRepository(),
    languages: InMemoryLanguageRepository = InMemoryLanguageRepository(),
    notifications: InMemoryNotificationRepository = InMemoryNotificationRepository(),
    carts: InMemoryCartRepository = InMemoryCartRepository(),
): HomeViewModel = HomeViewModel(
    observeAccount = ObserveCurrentAccountUseCase(accounts),
    getHomeSummary = GetHomeSummaryUseCase(InMemoryHomeRepository()),
    getAccounts = GetAccountsUseCase(accounts),
    selectAccount = SelectAccountUseCase(accounts),
    observeLanguage = ObserveLanguageUseCase(languages),
    setLanguage = SetLanguageUseCase(languages),
    observeNotifications = ObserveNotificationsUseCase(notifications),
    observeCart = ObserveCartUseCase(accounts, carts),
)
