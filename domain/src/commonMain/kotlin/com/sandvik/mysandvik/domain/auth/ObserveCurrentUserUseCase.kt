package com.sandvik.mysandvik.domain.auth

import kotlinx.coroutines.flow.StateFlow

class ObserveCurrentUserUseCase(private val users: UserRepository) {
    operator fun invoke(): StateFlow<User?> = users.currentUser
}
