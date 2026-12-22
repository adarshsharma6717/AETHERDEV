package com.sandvik.mysandvik.domain.language

import kotlinx.coroutines.flow.StateFlow

interface LanguageRepository {
    val current: StateFlow<Language>
    suspend fun select(language: Language)
}
