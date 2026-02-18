package com.fichadorada.cashbox.feature.games.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Game
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class GamesViewModel(
    private val api: CashierApi,
    private val pinnedStore: PinnedGamesStore
) : ViewModel() {

    data class State(
        val isLoading: Boolean = true,
        val items: List<Game> = emptyList(),
        val pinnedIds: Set<Int> = emptySet(),
        val error: String? = null,
        val isAuthError: Boolean = false
    )

    var state = androidx.compose.runtime.mutableStateOf(State())
        private set

    init {
        viewModelScope.launch {
            pinnedStore.pinnedIdsFlow.collectLatest { pinned ->
                Log.d("PINNED", pinned.toString())
                state.value = state.value.copy(
                    pinnedIds = pinned,
                    items = applyPinnedSort(state.value.items, pinned)
                )
            }
        }
        refresh()
    }

    private fun applyPinnedSort(items: List<Game>, pinned: Set<Int>): List<Game> {
        if (items.isEmpty()) return items
        return items.sortedWith(
            compareByDescending<Game> { it.id in pinned }
                .thenBy { it.displayName.lowercase() }
        )
    }

    fun togglePinned(gameId: Int) {
        viewModelScope.launch {
            val current = state.value.pinnedIds
            val next = if (gameId in current) current - gameId else current + gameId

            state.value = state.value.copy(
                pinnedIds = next,
                items = applyPinnedSort(state.value.items, next)
            )

            pinnedStore.setPinnedIds(next)
        }
    }

    fun refresh() {
        state.value = state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val games = api.fetchGames()
                Log.d("GAMES", games.toString())

                val availableGames =
                    games.filter {
                        val isAvailable =
                            it.gameType in com.fichadorada.cashbox.config.Configuration.availableGameTypes
                        val isExtraAvailable = it.betAliasCode?.contains("animalitos") ?: false
                        isAvailable || isExtraAvailable
                    }

                val pinned = state.value.pinnedIds
                state.value = State(
                    isLoading = false,
                    items = applyPinnedSort(availableGames, pinned),
                    pinnedIds = pinned,
                    error = null
                )
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(isLoading = false, isAuthError = true)
                } else {
                    state.value = state.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            } catch (t: Throwable) {
                state.value = state.value.copy(
                    isLoading = false,
                    items = emptyList(),
                    error = t.message ?: "Unknown error"
                )
            }
        }
    }

    companion object {
        fun factory(api: CashierApi, pinnedStore: PinnedGamesStore): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GamesViewModel(api, pinnedStore) as T
                }
            }
    }
}