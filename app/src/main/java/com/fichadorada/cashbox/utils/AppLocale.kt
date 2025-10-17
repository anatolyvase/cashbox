package com.fichadorada.cashbox.utils

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

fun setAppLocale(langTag: String?) {
    val locales = when {
        langTag.isNullOrBlank() || langTag.equals("system", true) ->
            LocaleListCompat.getEmptyLocaleList()
        else ->
            LocaleListCompat.forLanguageTags(langTag)
    }
    AppCompatDelegate.setApplicationLocales(locales)
}