package com.jayra.app.security

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object LocaleHelper {
    fun setLanguage(languageTag: String) {
        val locales = LocaleListCompat.forLanguageTags(languageTag)
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun currentLanguageTag(): String {
        val current = AppCompatDelegate.getApplicationLocales()
        return if (current.isEmpty) "en" else current[0]?.language ?: "en"
    }
}
