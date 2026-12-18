package com.example.spazabook.ui.utils

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object LocaleManager {

    private val tags = listOf("en", "zu", "af")

    fun apply(languageIndex: Int) {
        val tag = tags.getOrElse(languageIndex) { "en" }
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(tag)
        )
    }

    fun currentIndex(): Int {
        val tag = AppCompatDelegate.getApplicationLocales()
            .toLanguageTags()
            .substringBefore(",")
            .substringBefore("-")
        val index = tags.indexOf(tag)
        return if (index >= 0) index else 0
    }
}