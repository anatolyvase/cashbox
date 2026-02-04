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
import kotlinx.coroutines.launch

class GamesViewModel(
    private val api: CashierApi
) : ViewModel() {

    data class State(
        val isLoading: Boolean = true,
        val items: List<Game> = emptyList(),
        val error: String? = null,
        val isAuthError: Boolean = false
    )

    var state = androidx.compose.runtime.mutableStateOf(State())
        private set

    init {
        refresh()
    }

    fun refresh() {
        state.value = state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val games = api.fetchGames()
                Log.d("GAMES", games.toString())
                val availableGames =
                    games.filter {
                        val isAvailable = it.gameType in com.fichadorada.cashbox.config.Configuration.availableGameTypes
                        val isExtraAvailable = it.betAliasCode?.contains("animalitos") ?: false
                        isAvailable || isExtraAvailable
                    }
                state.value = State(isLoading = false, items = availableGames, error = null)
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (t: Throwable) {
                state.value = State(
                    isLoading = false,
                    items = emptyList(),
                    error = t.message ?: "Unknown error"
                )
            }
        }
    }

    companion object {
        fun factory(api: CashierApi): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GamesViewModel(api) as T
                }
            }
    }
}