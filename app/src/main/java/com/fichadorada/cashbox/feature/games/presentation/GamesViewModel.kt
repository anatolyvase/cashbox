package com.fichadorada.cashbox.feature.games.presentation
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Game
import kotlinx.coroutines.launch

class GamesViewModel(
    private val api: CashierApi
) : ViewModel() {

    data class State(
        val isLoading: Boolean = true,
        val items: List<Game> = emptyList(),
        val error: String? = null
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
                val availableGames = games.filter { it.gameType in com.fichadorada.cashbox.config.Configuration.availableGameTypes }
                state.value = State(isLoading = false, items = availableGames, error = null)
            } catch (t: Throwable) {
                state.value = State(isLoading = false, items = emptyList(), error = t.message ?: "Unknown error")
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