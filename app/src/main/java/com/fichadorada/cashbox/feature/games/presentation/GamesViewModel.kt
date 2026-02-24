package com.fichadorada.cashbox.feature.games.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.api.GameApi
import com.fichadorada.cashbox.http.serialization.Game
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.launch

class GamesViewModel(
    private val api: GameApi,
    private val pinnedStore: PinnedGamesStore
) : ViewModel() {

    data class State(
        val isLoading: Boolean = true,
        val items: List<Game> = emptyList(),
        val pinned: Set<String> = emptySet(),
        val error: String? = null,
        val isAuthError: Boolean = false
    )

    var state = mutableStateOf(State())
        private set

    init {
        viewModelScope.launch {
            state.value = state.value.copy(
                pinned = pinnedStore.get(),
            )
            refresh()
        }
    }

    private fun applyPinnedSort(items: List<Game>, pinned: Set<String>): List<Game> {
        if (items.isEmpty()) return items
        return items.sortedWith(
            compareByDescending<Game> { it.id.toString() in pinned }
                .thenBy { it.displayName.lowercase() }
        )
    }

    fun togglePin(id: String) {
        viewModelScope.launch {
            val pinned = state.value.pinned.toMutableList()
            if (pinned.contains(id)) {
                pinned.remove(id)
            } else {
                pinned.add(id)
            }
            pinnedStore.save(pinned)
            state.value = state.value.copy(
                pinned = pinned.toSet(),
                items = applyPinnedSort(state.value.items, pinned.toSet())
            )
        }
    }

    fun refresh() {
        state.value = state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val response = api.fetchGames()

                val availableGames =
                    response.filter {
                        val isAvailable =
                            it.gameType in com.fichadorada.cashbox.config.Configuration.availableGameTypes
                        val isExtraAvailable = it.betAliasCode?.contains("animalitos") ?: false
                        isAvailable || isExtraAvailable
                    }

                state.value = State(
                    isLoading = false,
                    items = applyPinnedSort(availableGames, pinnedStore.get()),
                    pinned = pinnedStore.get(),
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
                    pinned = pinnedStore.get(),
                    error = t.message ?: "Unknown error"
                )
            }
        }
    }
}
