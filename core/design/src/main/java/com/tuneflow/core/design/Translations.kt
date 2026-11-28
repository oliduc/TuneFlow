package com.tuneflow.core.design

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Languages offered in the settings. To add one, write its table of translations like
 * [FrenchTranslations] and add an entry here.
 */
enum class AppLanguage(
    val code: String,
    val nativeName: String,
    internal val translations: Map<String, String>,
) {
    English("en", "English", emptyMap()),
    French("fr", "Français", FrenchTranslations),
    ;

    val locale: Locale
        get() = Locale.forLanguageTag(code)

    companion object {
        fun fromCode(code: String?): AppLanguage = entries.firstOrNull { it.code == code } ?: English
    }
}

/** The language in use. Screens that show translated text are redrawn when it changes. */
object Translations {
    var language by mutableStateOf(AppLanguage.English)
}

/** Remembers the chosen language on the device. */
object LanguageStore {
    private const val PREFERENCES = "tuneflow_language_preferences"
    private const val KEY = "language"

    fun load(context: Context) {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        Translations.language = AppLanguage.fromCode(preferences.getString(KEY, null))
    }

    fun select(
        context: Context,
        language: AppLanguage,
    ) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY, language.code).apply()
        Translations.language = language
    }
}

/** Translates a text of the application, then replaces {0}, {1}… with the given values. */
fun tr(
    text: String,
    vararg values: Any?,
): String = fill(Translations.language.translations[text] ?: text, values.map { it.toString() })

/** Picks the singular or plural form for a count; French also uses the singular for zero. */
fun trCount(
    count: Int,
    one: String,
    many: String,
): String {
    val singular = count == 1 || (count == 0 && Translations.language == AppLanguage.French)
    return tr(if (singular) one else many, count)
}

/**
 * Translates a message built elsewhere, such as an error, whose inserted values are unknown here.
 * Never use it on names coming from the music library.
 */
fun trMessage(message: String): String {
    val translations = Translations.language.translations
    return translations[message] ?: translateBuiltMessage(message, translations) ?: message
}

private fun translateBuiltMessage(
    message: String,
    translations: Map<String, String>,
): String? =
    translations.entries.firstNotNullOfOrNull { (source, translation) ->
        // Only sentences with a fixed beginning are recognised.
        if (source.contains("{0}") && !source.startsWith("{")) {
            val pattern = source.split(PLACEHOLDER).joinToString("(.*?)") { Regex.escape(it) }
            Regex(pattern, RegexOption.DOT_MATCHES_ALL)
                .matchEntire(message)
                ?.let { fill(translation, it.groupValues.drop(1)) }
        } else {
            null
        }
    }

private val PLACEHOLDER = Regex("\\{(\\d)\\}")

private fun fill(
    text: String,
    values: List<String>,
): String =
    PLACEHOLDER.replace(text) { match ->
        values.getOrNull(match.groupValues[1].toInt()) ?: match.value
    }
