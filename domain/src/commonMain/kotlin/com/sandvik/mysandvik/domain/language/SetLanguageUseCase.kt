package com.sandvik.mysandvik.domain.language

class SetLanguageUseCase(private val languages: LanguageRepository) {
    suspend operator fun invoke(language: Language) = languages.select(language)
}
