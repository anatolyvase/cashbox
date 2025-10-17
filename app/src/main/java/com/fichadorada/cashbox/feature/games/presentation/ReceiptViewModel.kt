package com.fichadorada.cashbox.feature.games.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Receipt
import com.fichadorada.cashbox.http.serialization.ReceiptBet
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class ReceiptViewModel(
    private val api: CashierApi
) : ViewModel() {
    private val _printJobs = MutableSharedFlow<String>()
    val printJobs = _printJobs.asSharedFlow()

    data class State(
        val isLoading: Boolean = true,
        val isPrintLoading: Boolean = false,
        val isCopyLoading: Boolean = false,
        val data: Receipt? = null,
        val bets: List<ReceiptBet> = emptyList(),
        val error: String? = null
    )

    var state = androidx.compose.runtime.mutableStateOf(State())
        private set

    fun fetch(id: String) {
        state.value = state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val receipt = api.fetchReceipt(id)
                val bets = api.fetchReceiptBets(id)
                Log.d("BETS", bets.toString())
                state.value = State(isLoading = false, data = receipt, bets = bets, error = null)
            } catch (t: Throwable) {
                t.printStackTrace()
                state.value =
                    State(
                        isLoading = false,
                        data = null,
                        bets = emptyList(),
                        error = t.message ?: "Unknown error"
                    )
            }
        }
    }

    fun fetchPrint(id: String) {
        state.value = state.value.copy(isPrintLoading = true)
        viewModelScope.launch {
            try {
                val response = api.fetchReceiptPrint(id)
                _printJobs.emit(response)
                state.value = state.value.copy(isPrintLoading = false)
            } catch (t: Throwable) {
                state.value = state.value.copy(isPrintLoading = false)
            }
        }
    }

    fun makeCopy(id: String) {
        state.value = state.value.copy(isCopyLoading = true)
        viewModelScope.launch {
            try {
                val response = api.makeReceiptCopy(id)
                val copyId = response.message
                val print = api.fetchReceiptPrint(copyId)
                _printJobs.emit(print)
                state.value = state.value.copy(isCopyLoading = false)
            } catch (t: Throwable) {
                state.value = state.value.copy(isCopyLoading = false)
            }
        }
    }

    companion object {
        fun factory(api: CashierApi): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReceiptViewModel(api) as T
                }
            }
    }
}