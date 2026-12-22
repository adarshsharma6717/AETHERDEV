package com.sandvik.mysandvik.data.mock.auth

import com.sandvik.mysandvik.domain.auth.User
import com.sandvik.mysandvik.domain.auth.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryUserRepository : UserRepository {
    private val user = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = user.asStateFlow()

    override suspend fun save(user: User) {
        this.user.value = user
    }

    override suspend fun clear() {
        user.value = null
    }
}
