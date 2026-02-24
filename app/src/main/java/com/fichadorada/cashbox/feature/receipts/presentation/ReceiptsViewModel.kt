package com.fichadorada.cashbox.feature.receipts.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.feature.report.presentation.defaultTodayRange
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.api.ReceiptApi
import com.fichadorada.cashbox.http.serialization.Receipt
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.launch
import java.util.Date

class ReceiptsViewModel(
    private val api: ReceiptApi
) : ViewModel() {
    data class State(
        val isLoading: Boolean = true,
        val isPrintLoading: Boolean = false,
        val items: List<Receipt> = emptyList(),
        val error: String? = null,
        val isAuthError: Boolean = false
    )

    var state = mutableStateOf(State())
        private set

    fun fetch(gameName: String? = null) {
        state.value = state.value.copy(isLoading = true, error = null, items = emptyList())
        viewModelScope.launch {
            try {
                val range = defaultTodayRange()
                val startMs = range.startMs ?: return@launch
                val endMs = range.endMs ?: return@launch

                val receipts =
                    api.fetchReceipts(Date(startMs), Date(endMs))
                        .filter { if (gameName != "all") it.gameName == gameName else true }

                val currentTime = System.currentTimeMillis()
                receipts.forEach { it ->
                    val eventTime = it.eventDate * 1000L
                    val animationDuration = it.animationDuration.coerceAtLeast(10) * 1000L

                    if (currentTime >= eventTime && currentTime <= eventTime + animationDuration) {
                        it.status = "playing";
                        it.sumPayout = null
                    }
                }

                state.value = State(isLoading = false, items = receipts, error = null)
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
                        items = emptyList(),
                        error = t.message ?: "Unknown error"
                    )
            }
        }
    }

    companion object {
        fun factory(cashierApi: CashierApi): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReceiptsViewModel(ReceiptApi(cashierApi.base)) as T
                }
            }
    }
}