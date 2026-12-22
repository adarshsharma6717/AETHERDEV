package com.sandvik.mysandvik.data.mock.language

import com.sandvik.mysandvik.domain.language.Language
import com.sandvik.mysandvik.domain.language.LanguageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryLanguageRepository : LanguageRepository {
    private val selected = MutableStateFlow(Language.English)
    override val current: StateFlow<Language> = selected.asStateFlow()

    override suspend fun select(language: Language) {
        selected.value = language
    }
}
