package com.sandvik.mysandvik.domain.account

import kotlinx.coroutines.flow.StateFlow

interface AccountRepository {
    val currentAccount: StateFlow<Account?>
    suspend fun accountsForCurrentUser(): List<Account>
    suspend fun select(account: Account)
    suspend fun clearSelection()
}
