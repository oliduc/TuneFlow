package com.tuneflow.core.design

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class TranslationsTest {
    @After
    fun restoreEnglish() {
        Translations.language = AppLanguage.English
    }

    @Test
    fun englishIsTheDefaultAndTheFallback() {
        assertEquals(AppLanguage.English, AppLanguage.fromCode(null))
        assertEquals("Settings", tr("Settings"))
        assertEquals("Update 1.2 is available.", tr("Update {0} is available.", "1.2"))
    }

    @Test
    fun frenchTranslatesTextsAndBuiltMessages() {
        Translations.language = AppLanguage.French
        assertEquals("Paramètres", tr("Settings"))
        assertEquals("Not in the table", tr("Not in the table"))
        assertEquals("1 morceau", trCount(1, "{0} track", "{0} tracks"))
        assertEquals("0 morceau", trCount(0, "{0} track", "{0} tracks"))
        assertEquals("3 morceaux", trCount(3, "{0} track", "{0} tracks"))
        assertEquals("Échec du téléchargement (erreur HTTP 404).", trMessage("APK download failed with HTTP 404."))
    }

    @Test
    fun everyTranslationKeepsTheSameInsertedValues() {
        val placeholder = Regex("\\{\\d\\}")
        AppLanguage.entries.forEach { language ->
            language.translations.forEach { (source, translation) ->
                assertEquals(
                    source,
                    placeholder.findAll(source).map { it.value }.toSet(),
                    placeholder.findAll(translation).map { it.value }.toSet(),
                )
            }
        }
    }
}
