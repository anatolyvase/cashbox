package com.fichadorada.cashbox.feature.tables.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.feature.tables.data.TablesApi
import com.fichadorada.cashbox.feature.tables.models.BoxHistory
import com.fichadorada.cashbox.feature.tables.models.Table
import com.fichadorada.cashbox.feature.tables.models.toDomain
import com.fichadorada.cashbox.http.api.CashierApi
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.launch

class TablesViewModel(
    private val tablesApi: TablesApi,
    private val cashierApi: CashierApi
) : ViewModel() {

    data class State(
        val isLoading: Boolean = true,
        val isPending: Boolean = false,
        val boxHistory: BoxHistory? = null,
        val topUpButtons: List<String> = emptyList(),
        val items: List<Table> = emptyList(),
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
                val response = tablesApi.fetchTables()

                Log.d("TablesViewModel", "Tables: $response")
                val info = cashierApi.fetchBillInfo()

                val tables = response.toDomain()
                state.value = State(
                    isLoading = false,
                    items = tables,
                    topUpButtons = info.getButtons(),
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

    fun history(id: Int, cnt: Int = 10) {
        viewModelScope.launch {
            state.value = state.value.copy(isPending = true)
            try {
                val history = tablesApi.fetchBoxHistory(id, cnt)
                state.value = state.value.copy(boxHistory = history.toDomain())
            } catch (t: Throwable) {
                Log.e("TablesViewModel", "Error fetching history", t)
            } finally {
                state.value = state.value.copy(isPending = false)
            }
        }
    }

    fun refill(id: Int, amount: String) {
        viewModelScope.launch {
            state.value = state.value.copy(isPending = true)
            try {
                tablesApi.refillBox(id, amount)
                refresh()
            } catch (e: Throwable) {
                Log.e("TablesViewModel", "Error top up", e)
            } finally {
                state.value = state.value.copy(isPending = false)
            }
        }
    }

    fun lock(id: String) {
        viewModelScope.launch {
            state.value = state.value.copy(isPending = true)
            try {
                tablesApi.lockBox(id)
                refresh()
            } catch (e: Throwable) {
                Log.e("TablesViewModel", "Error locking box", e)
            } finally {
                state.value = state.value.copy(isPending = false)
            }
        }
    }

    fun unlock(id: String) {
        viewModelScope.launch {
            state.value = state.value.copy(isPending = true)
            try {
                tablesApi.unlockBox(id)
                refresh()
            } catch (e: Throwable) {
                Log.e("TablesViewModel", "Error unlocking box", e)
            } finally {
                state.value = state.value.copy(isPending = false)
            }
        }
    }
}
