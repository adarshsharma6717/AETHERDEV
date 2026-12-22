package com.sandvik.mysandvik.domain.account

import kotlinx.coroutines.flow.StateFlow

class ObserveCurrentAccountUseCase(private val accounts: AccountRepository) {
    operator fun invoke(): StateFlow<Account?> = accounts.currentAccount
}
