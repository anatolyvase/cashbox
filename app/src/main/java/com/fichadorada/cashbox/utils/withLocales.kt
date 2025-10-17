package com.fichadorada.cashbox.utils

import android.content.Context
import android.os.Build
import java.util.Locale

fun Context.withLocales(langTags: String): Context {
    val config = resources.configuration
    val newConfig = android.content.res.Configuration(config)
    if (Build.VERSION.SDK_INT >= 24) {
        val list = android.os.LocaleList.forLanguageTags(langTags)
        newConfig.setLocales(list)
    } else {
        val first = langTags.split(',').first()
        val locale = Locale.forLanguageTag(first)
        Locale.setDefault(locale)
        newConfig.setLocale(locale)
    }
    return createConfigurationContext(newConfig)
}