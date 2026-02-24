package com.fichadorada.cashbox.feature.receipts.presentation

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.api.ReceiptApi
import com.fichadorada.cashbox.http.serialization.Receipt
import com.fichadorada.cashbox.http.serialization.ReceiptBet
import com.fichadorada.cashbox.utils.SessionStore
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class ReceiptViewModel(
    private val api: ReceiptApi
) : ViewModel() {
    private val _printJobs = MutableSharedFlow<String>()
    val printJobs = _printJobs.asSharedFlow()
    private val style = """        
            <style>
                @page {
                    size: auto; 
                    margin: 0; 
                    padding: 0;
                }
            </style>
        """

    data class State(
        val isLoading: Boolean = true,
        val isPrintLoading: Boolean = false,
        val isCancelPending: Boolean = false,
        val isCopyLoading: Boolean = false,
        val isPayoutPending: Boolean = false,
        val data: Receipt? = null,
        val bets: List<ReceiptBet> = emptyList(),
        val error: String? = null,
        val isAuthError: Boolean = false,
    )

    var state = mutableStateOf(State())
        private set

    fun fetch(id: String) {
        state.value = state.value.copy(isLoading = true, error = null, data = null)
        viewModelScope.launch {
            try {
                val receipt = api.fetchReceipt(id)
                val bets = api.fetchReceiptBets(id)

                val currentTime = System.currentTimeMillis()
                val eventTime = receipt.eventDate * 1000L
                val animationDuration = receipt.animationDuration.coerceAtLeast(10) * 1000L

                if (currentTime >= eventTime && currentTime <= eventTime + animationDuration) {
                    receipt.status = "playing";
                    receipt.sumPayout = null;
                    bets.forEach { it ->
                        it.status = "playing";
                        it.payout = null
                    }
                }

                Log.d("ReceiptViewModel", "bets: $bets")

                state.value = State(isLoading = false, data = receipt, bets = bets, error = null)
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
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
                if (!SessionStore.isDisablePrint()) {
                    val response = api.fetchReceiptPrint(id)
                    _printJobs.emit(style + response)
                }
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (t: Throwable) {
                t.printStackTrace()
            } finally {
                state.value = state.value.copy(isPrintLoading = false)
            }
        }
    }

    fun makeCopy(id: String, onQrShow: (id: String) -> Unit = {}) {
        state.value = state.value.copy(isCopyLoading = true)
        viewModelScope.launch {
            try {
                val response = api.makeReceiptCopy(id)
                val copyId = response.message

                if (SessionStore.isGenerateQR()) {
                    onQrShow(copyId)
                    return@launch
                }

                if (!SessionStore.isDisablePrint()) {
                    val print = api.fetchReceiptPrint(copyId)
                    _printJobs.emit(style + print)
                }
                fetch(copyId)
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (t: Throwable) {
                t.printStackTrace()
            } finally {
                state.value = state.value.copy(isCopyLoading = false)
            }
        }
    }

    fun payout(id: String, print: Boolean = false) {
        state.value = state.value.copy(isPayoutPending = true)
        viewModelScope.launch {
            try {
                val response = api.payout(id)

                if (!response.result)
                    throw Throwable("Unable to payout")

                if (print && !SessionStore.isDisablePrint()) {
                    val print = api.fetchReceiptPrint(id)
                    _printJobs.emit(style + print)
                }

                fetch(id)
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (t: Throwable) {
                t.printStackTrace()
            } finally {
                state.value = state.value.copy(isPayoutPending = false)
            }
        }
    }

    fun cancel(id: String) {
        state.value = state.value.copy(isCancelPending = true)
        viewModelScope.launch {
            try {
                api.cancelReceipt(id)
                fetch(id)
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (t: Throwable) {
                t.printStackTrace()
            } finally {
                state.value = state.value.copy(isCancelPending = false)
            }
        }
    }

    companion object {
        fun factory(cashierApi: CashierApi): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReceiptViewModel(ReceiptApi(cashierApi.base)) as T
                }
            }
    }
}
