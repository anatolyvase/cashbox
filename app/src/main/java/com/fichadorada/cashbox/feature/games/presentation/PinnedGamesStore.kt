package com.fichadorada.cashbox.feature.games.presentation

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gamesDataStore by preferencesDataStore(name = "games_prefs")

class PinnedGamesStore(
    private val context: Context
) {
    private val KEY_PINNED_IDS: Preferences.Key<Set<String>> =
        stringSetPreferencesKey("pinned_game_ids")

    val pinnedIdsFlow: Flow<Set<Int>> =
        context.gamesDataStore.data.map { prefs ->
            (prefs[KEY_PINNED_IDS] ?: emptySet())
                .mapNotNull { it.toIntOrNull() }
                .toSet()
        }

    suspend fun setPinnedIds(ids: Set<Int>) {
        context.gamesDataStore.edit { prefs ->
            prefs[KEY_PINNED_IDS] = ids.map { it.toString() }.toSet()
        }
    }
}