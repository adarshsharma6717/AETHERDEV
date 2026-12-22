package com.sandvik.mysandvik.data.mock.account

import com.sandvik.mysandvik.domain.account.Account
import com.sandvik.mysandvik.domain.account.AccountRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryAccountRepository(private val latencyMillis: Long = 300) : AccountRepository {
    private val selected = MutableStateFlow<Account?>(null)
    override val currentAccount: StateFlow<Account?> = selected.asStateFlow()

    override suspend fun accountsForCurrentUser(): List<Account> {
        delay(latencyMillis)
        return SEED_ACCOUNTS
    }

    override suspend fun select(account: Account) {
        selected.value = account
    }

    override suspend fun clearSelection() {
        selected.value = null
    }

    private companion object {
        val SEED_ACCOUNTS = listOf(
            Account("south-deep", "South Deep Gold Mine", "TA / S696283 / 001", "Westonaria, South Africa"),
            Account("mponeng", "Mponeng Operations", "TA / S701145 / 002", "Carletonville, South Africa"),
        )
    }
}
