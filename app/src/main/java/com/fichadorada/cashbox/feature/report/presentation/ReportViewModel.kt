package com.fichadorada.cashbox.feature.report.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.feature.report.ui.DateTimeRangeMs
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.DailyReport
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

class ReportViewModel(val api: CashierApi) : ViewModel() {
    data class State(
        val isLoading: Boolean = true,
        val username: String = Configuration.user.login,
        var dateRange: DateTimeRangeMs = defaultTodayRange(),
        val report: DailyReport = DailyReport(),
        val error: String? = null
    )

    var state = androidx.compose.runtime.mutableStateOf(State())
        private set

    init {
        refresh()
    }

    fun fetchReport(range: DateTimeRangeMs) {
        state.value = state.value.copy(isLoading = true, error = null)
        val startMs = range.startMs ?: return
        val endMs = range.endMs ?: return

        val start = Date(startMs)
        val end = Date(endMs)

        viewModelScope.launch {
            try {
                val response = api.getDailyReport(start, end)
                state.value = State(
                    dateRange = range,
                    isLoading = false,
                    report = response[0],
                    username = Configuration.user.login,
                    error = null
                )
            } catch (t: Throwable) {
                state.value = State(
                    dateRange = DateTimeRangeMs(),
                    isLoading = false,
                    report = DailyReport(),
                    username = "unknown",
                    error = t.message ?: "Unknown error"
                )
            }
        }
    }

    fun refresh() {
        fetchReport(state.value.dateRange)
    }

    companion object {
        fun factory(api: CashierApi): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReportViewModel(api) as T
                }
            }
    }
}

fun defaultTodayRange(tzId: String = "America/Asuncion"): DateTimeRangeMs {
    val tz = TimeZone.getTimeZone(tzId)
    val cal = Calendar.getInstance(tz)

    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val start = cal.timeInMillis

    cal.set(Calendar.HOUR_OF_DAY, 23)
    cal.set(Calendar.MINUTE, 59)
    cal.set(Calendar.SECOND, 59)
    cal.set(Calendar.MILLISECOND, 999)
    val end = cal.timeInMillis

    return DateTimeRangeMs(start, end)
}