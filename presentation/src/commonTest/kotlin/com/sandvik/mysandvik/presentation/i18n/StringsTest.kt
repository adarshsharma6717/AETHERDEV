package com.sandvik.mysandvik.presentation.i18n

import com.sandvik.mysandvik.domain.language.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StringsTest {

    @Test
    fun translatesTextIntoTheSelectedLanguage() {
        assertEquals("Home", Language.English.text(Str.TabHome))
        assertEquals("Accueil", Language.French.text(Str.TabHome))
        assertEquals("首页", Language.Chinese.text(Str.TabHome))
    }

    @Test
    fun fillsPlaceholders() {
        assertEquals("Bonjour, Anna", Language.French.text(Str.GoodMorning, "Anna"))
        assertEquals("Offline data synced 5 min ago", Language.English.text(Str.OfflineSynced, "5"))
    }

    @Test
    fun everyLanguageHasEveryString() {
        Language.entries.forEach { language ->
            Str.entries.forEach { str -> assertTrue(language.text(str).isNotBlank(), "$language $str") }
        }
    }
}
