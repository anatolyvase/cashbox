package com.fichadorada.cashbox.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsStore(private val context: Context) {

    private val KEY_LANG = stringPreferencesKey("language_code")

    val languageFlow: Flow<String?> =
        context.dataStore.data.map { it[KEY_LANG] }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[KEY_LANG] = code }
    }

    suspend fun ensureDefault(code: String = "en") {
        context.dataStore.edit { prefs ->
            if (!prefs.contains(KEY_LANG)) prefs[KEY_LANG] = code
        }
    }
}