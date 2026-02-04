package com.fichadorada.cashbox.feature.game.presentation

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Event
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.launch


class GameViewModel(private val api: CashierApi) : ViewModel() {
    data class State(
        val isLoading: Boolean = true,
        val events: List<Event> = emptyList(),
        val multipliers: Map<String, Int> = emptyMap(),
        val error: String? = null,
        val isAuthError: Boolean = false,
    )

    var state = mutableStateOf(State())
        private set

    fun fetchEvents(gameId: Int, fetchMultiplier: Boolean = false) {
        viewModelScope.launch {
            try {
                val events = api.fetchEvents(gameId)
                if (fetchMultiplier) {
                    val multipliers = api.fetchLotto100Multipliers(gameId)
                    state.value = state.value.copy(multipliers = multipliers)
                }
                state.value = state.value.copy(events = events, isLoading = false)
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

    fun fetchMultipliers(gameId: String) {
        viewModelScope.launch {

        }
    }

    companion object {
        fun factory(api: CashierApi): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GameViewModel(api) as T
                }
            }
    }
}