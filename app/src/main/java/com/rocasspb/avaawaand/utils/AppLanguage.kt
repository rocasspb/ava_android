package com.rocasspb.avaawaand.utils

import android.content.Context

/**
 * Languages the app (UI and bulletin text) is available in. Bulletin codes such as danger levels,
 * problem types and aspects stay English in every language; only display text is translated.
 */
object AppLanguage {
    val SUPPORTED = listOf("en", "de")
    const val DEFAULT = "en"

    /** Picks the first supported language from an ordered list of BCP-47 tags, else English. */
    fun resolve(languageTags: List<String>): String {
        for (tag in languageTags) {
            val primary = tag.lowercase().substringBefore('-').substringBefore('_')
            if (primary in SUPPORTED) return primary
        }
        return DEFAULT
    }

    /** The language the UI is currently displayed in (honours the per-app language setting). */
    fun current(context: Context): String {
        val locales = context.resources.configuration.locales
        return resolve((0 until locales.size()).map { locales[it].toLanguageTag() })
    }
}
