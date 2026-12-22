package com.sandvik.mysandvik.domain.account

class SelectAccountUseCase(private val accounts: AccountRepository) {
    suspend operator fun invoke(account: Account) = accounts.select(account)
}
