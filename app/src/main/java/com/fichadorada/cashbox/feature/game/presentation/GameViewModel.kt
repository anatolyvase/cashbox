package com.fichadorada.cashbox.feature.game.presentation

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
        val error: String? = null,
        val isAuthError: Boolean = false,
    )

    var state = androidx.compose.runtime.mutableStateOf(State())
        private set

    fun fetchEvents(gameId: Int) {
        viewModelScope.launch {
            try {
                val events = api.fetchEvents(gameId)
                state.value = state.value.copy(events = events, isLoading = false)
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (e: Exception) {
                state.value =
                    state.value.copy(events = emptyList(), error = e.message, isLoading = false)
            }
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