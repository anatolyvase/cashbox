package com.fichadorada.cashbox.feature.auth.ui.util

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.fichadorada.cashbox.models.Language
import java.util.Locale

@Composable
fun Localized(
    language: Language,
    context: Context,
    content: @Composable () -> Unit
) {
    val base = context
    val localized = remember(base, language) {
        val locale: Locale = when (language) {
            Language.EN -> Locale("en")
            Language.ES -> Locale("es")
            Language.FR -> Locale("fr")
            Language.PT -> Locale("pt")
            Language.RU -> Locale("ru")
        }
        val config = Configuration(base.resources.configuration)
        if (Build.VERSION.SDK_INT >= 24) {
            config.setLocales(LocaleList(locale))
        } else {
            @Suppress("DEPRECATION")
            config.setLocale(locale)
        }
        base.createConfigurationContext(config)
    }

    CompositionLocalProvider(LocalContext provides localized) {
        content()
    }
}