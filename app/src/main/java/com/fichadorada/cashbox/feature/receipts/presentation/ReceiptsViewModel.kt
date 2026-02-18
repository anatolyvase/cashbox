package com.fichadorada.cashbox.feature.receipts.presentation

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.feature.report.presentation.defaultTodayRange
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Receipt
import com.fichadorada.cashbox.utils.SessionStore
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.Date

class ReceiptsViewModel(
    private val api: CashierApi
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
        val isCancelPending: Boolean = false,
        val isLoading: Boolean = true,
        val isPrintLoading: Boolean = false,
        val receipts: List<Receipt> = emptyList(),
        val error: String? = null,
        val isAuthError: Boolean = false
    )

    var state = mutableStateOf(State())
        private set

    fun refetch(gameName: String? = null) {
        state.value = state.value.copy(isLoading = true, error = null, receipts = emptyList())
        viewModelScope.launch {
            try {
                val range = defaultTodayRange()
                val startMs = range.startMs ?: return@launch
                val endMs = range.endMs ?: return@launch

                Log.d("REFETCH", gameName.toString())

                val receipts =
                    api.fetchReceipts(Date(startMs), Date(endMs)).filter { if (gameName != "all") it.gameName == gameName else true }

                val currentTime = System.currentTimeMillis()
                receipts.forEach { it ->
                    val eventTime = it.eventDate * 1000L
                    val animationDuration = it.animationDuration.coerceAtLeast(10) * 1000L

                    if (currentTime >= eventTime && currentTime <= eventTime + animationDuration) {
                        it.status = "playing";
                        it.sumPayout = null
                    }
                }

                state.value = State(isLoading = false, receipts = receipts, error = null)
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
                        receipts = emptyList(),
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

                    Log.d("RECEIPT_PRINT", response)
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

    fun cancelReceipt(id: String) {
        state.value = state.value.copy(isCancelPending = true)
        viewModelScope.launch {
            try {
                api.cancelReceipt(id)
                refetch()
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
        fun factory(api: CashierApi): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReceiptsViewModel(api) as T
                }
            }
    }
}