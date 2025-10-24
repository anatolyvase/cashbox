package com.fichadorada.cashbox.feature.games.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.http.api.CashierApi
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.launch

class UserViewModel(
    private val api: CashierApi
) : ViewModel() {
    data class State(
        val isLoading: Boolean = true,
        val username: String = Configuration.user.login,
        val balance: Double = 0.00,
        val error: String? = null,
        val isAuthError: Boolean = false,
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
                val response = api.fetchBalance()
                state.value = State(
                    isLoading = false,
                    balance = response.balanceNum,
                    username = Configuration.user.login,
                    error = null
                )
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (t: Throwable) {
                state.value = State(
                    isLoading = false,
                    balance = 0.00,
                    username = "unknown",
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
                    return UserViewModel(api) as T
                }
            }
    }
}