package com.fichadorada.cashbox.feature.game.presentation

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.http.api.BettingApi
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.api.GameApi
import com.fichadorada.cashbox.http.serialization.Event
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.launch

enum class Multipliers {
    LOTTO100, KENO, FIGHT, RACE, NONE
}

class GameViewModel(private val api: GameApi, private val bettingApi: BettingApi) : ViewModel() {
    data class State(
        val isEventsLoading: Boolean = true,
        val isLoading: Boolean = true,
        val events: List<Event> = emptyList(),
        val multipliers: Map<String, Double> = emptyMap(),
        val players: List<String> = emptyList(),
        val error: String? = null,
        val isAuthError: Boolean = false,
    )

    var state = mutableStateOf(State())
        private set

    fun fetchEvents(gameId: Int, multipliers: Multipliers = Multipliers.NONE) {
        state.value = state.value.copy(isEventsLoading = true)
        viewModelScope.launch {
            try {
                val events = api.fetchEvents(gameId)
                if (multipliers == Multipliers.LOTTO100) {
                    val multipliers = bettingApi.fetchLotto100Multipliers(gameId)
                    state.value = state.value.copy(multipliers = multipliers)
                }
                if (multipliers == Multipliers.KENO) {
                    val multipliers = bettingApi.fetchKenoMultipliers(gameId)
                    state.value = state.value.copy(multipliers = multipliers)
                }
                if (multipliers == Multipliers.FIGHT) {
                    val multipliers = bettingApi.fetchFightMultipliers(events[0].id)
                    state.value = state.value.copy(
                        multipliers = multipliers.toMultiMap(),
                        players = multipliers.toPlayersList()
                    )
                }
                if (multipliers == Multipliers.RACE) {
                    val multipliers = bettingApi.fetchRaceBets(events[0].id)

                    Log.d("GameViewModel", "fetchRaceBets: ${multipliers.toPlainMap()}")
                    state.value = state.value.copy(
                        multipliers = multipliers.toPlainMap(),
                    )
                }
                state.value =
                    state.value.copy(events = events, isLoading = false, isEventsLoading = false)
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (e: Exception) {
                Log.e("GameViewModel", "fetchEvents", e)
                state.value =
                    state.value.copy(events = emptyList(), error = e.message, isLoading = false)
            }
        }
    }
}