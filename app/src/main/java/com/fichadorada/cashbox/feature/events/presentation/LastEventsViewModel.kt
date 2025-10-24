package com.fichadorada.cashbox.feature.events.presentation

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.LastEvent
import kotlinx.coroutines.launch

class LastEventsViewModel(val api: CashierApi) : ViewModel() {
    data class State(
        val isLoading: Boolean = true,
        val events: List<LastEvent> = emptyList(),
        val error: String? = null
    )

    var state = mutableStateOf(State())
        private set

    fun refetch(gameId: String) {
        state.value = state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val response = api.fetchLastEvents(gameId)
                state.value = State(isLoading = false, events = response, error = null)
            } catch (t: Throwable) {
                t.printStackTrace()
                state.value =
                    State(
                        isLoading = false,
                        events = emptyList(),
                        error = t.message ?: "Unknown error"
                    )
            }
        }
    }

    fun search(gameId: String, eventId: String) {
        state.value = state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val response = api.fetchEventResult(gameId, eventId)
                state.value = State(isLoading = false, events = listOf(response), error = null)
            } catch (t: Throwable) {
                t.printStackTrace()
                state.value =
                    State(
                        isLoading = false,
                        events = emptyList(),
                        error = "Event not found"
                    )
            }
        }
    }

    companion object {
        fun factory(api: CashierApi): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LastEventsViewModel(api) as T
                }
            }
    }
}