package com.fichadorada.cashbox.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fichadorada.cashbox.models.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsStore(private val context: Context) {

    private val KEY_LANG = stringPreferencesKey("language_code")
    private val KEY_USER = stringPreferencesKey("user_json")

    val languageFlow: Flow<String?> =
        context.dataStore.data.map { it[KEY_LANG] }
    val userFlow: Flow<User?> =
        context.dataStore.data.map { prefs ->
            prefs[KEY_USER]?.let {
                try {
                    Json.decodeFromString<User>(it)
                } catch (e: Exception) {
                    null
                }
            }
        }

    suspend fun setUser(user: User) {
        val json = Json.encodeToString(user)
        context.dataStore.edit { it[KEY_USER] = json }
    }

    suspend fun clearUser() {
        context.dataStore.edit { it.remove(KEY_USER) }
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[KEY_LANG] = code }
    }

    suspend fun ensureDefault(code: String = "en") {
        context.dataStore.edit { prefs ->
            if (!prefs.contains(KEY_LANG)) prefs[KEY_LANG] = code
        }
    }
}