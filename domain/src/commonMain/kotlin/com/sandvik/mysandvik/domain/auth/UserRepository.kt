package com.sandvik.mysandvik.domain.auth

import kotlinx.coroutines.flow.StateFlow

interface UserRepository {
    val currentUser: StateFlow<User?>
    suspend fun save(user: User)
    suspend fun clear()
}
