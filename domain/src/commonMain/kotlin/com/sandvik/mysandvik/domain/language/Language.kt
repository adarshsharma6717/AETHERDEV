package com.sandvik.mysandvik.domain.language

enum class Language(val code: String, val nativeName: String, val englishName: String) {
    English("en", "English", "English"),
    French("fr", "Français", "French"),
    Finnish("fi", "Suomi", "Finnish"),
    Russian("ru", "Русский", "Russian"),
    Norwegian("no", "Norsk", "Norwegian"),
    German("de", "Deutsch", "German"),
    Swedish("sv", "Svenska", "Swedish"),
    Portuguese("pt", "Português", "Portuguese"),
    Chinese("zh", "中文", "Chinese (Simplified)"),
    Polish("pl", "Polski", "Polish"),
}
