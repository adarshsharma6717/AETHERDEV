package com.sandvik.mysandvik.domain.language

import kotlinx.coroutines.flow.StateFlow

class ObserveLanguageUseCase(private val languages: LanguageRepository) {
    operator fun invoke(): StateFlow<Language> = languages.current
}
