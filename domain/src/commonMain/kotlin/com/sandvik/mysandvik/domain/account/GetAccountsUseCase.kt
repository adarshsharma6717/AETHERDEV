package com.sandvik.mysandvik.domain.account

class GetAccountsUseCase(private val accounts: AccountRepository) {
    suspend operator fun invoke(): List<Account> = accounts.accountsForCurrentUser()
}
