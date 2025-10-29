package com.fichadorada.cashbox.feature.report.presentation

import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.feature.report.ui.DateTimeRangeMs
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.DailyReport
import com.fichadorada.cashbox.utils.MoneyFormatter
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ReportViewModel(val api: CashierApi) : ViewModel() {
    private val _printJobs = MutableSharedFlow<String>()
    val printJobs = _printJobs.asSharedFlow()

    data class State(
        val isLoading: Boolean = true,
        val username: String = Configuration.user.login,
        var dateRange: DateTimeRangeMs = defaultTodayRange(),
        val isPrintPending: Boolean = false,
        val report: DailyReport = DailyReport(),
        val error: String? = null,
        val isAuthError: Boolean = false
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
            } catch (e: ClientRequestException) {
                if (e.response.status.value in listOf(401, 403, 422)) {
                    state.value = state.value.copy(
                        isAuthError = true,
                    )
                }
            } catch (t: Throwable) {
                t.printStackTrace()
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

    fun setIsPrintPending(isPrintPending: Boolean) {
        state.value = state.value.copy(isPrintPending = isPrintPending)
    }

    fun refresh() {
        fetchReport(state.value.dateRange)
    }

    fun print(context: Context) {
        viewModelScope.launch {
            val html = buildReportHtml(context, state.value)
            state.value = state.value.copy(isPrintPending = true)
            _printJobs.emit(html)
        }
    }


    fun buildReportHtml(context: Context, state: State): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.US)

        val sumIn = state.report.sumInAll
        val sumOut = state.report.sumOutAll
        val pend = state.report.sumPayoutAllPend
        val gross = sumIn - sumOut
        val net = sumIn - (sumOut + pend)

        val title = context.getString(R.string.general_report)
        val incomeLabel = context.getString(R.string.total_income)
        val paidLabel = context.getString(R.string.total_paid)
        val pendingLabel = context.getString(R.string.pending_payment)
        val grossLabel = context.getString(R.string.gross_total)
        val netLabel = context.getString(R.string.net_total)

        val now = sdf.format(System.currentTimeMillis())

        val start = state.dateRange.startMs ?: return ""
        val end = state.dateRange.endMs ?: return ""

        val sdfDate = SimpleDateFormat("dd.MM.yyyy", Locale.US)
        val sdfDateTime = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.US)
        val sdfTime = SimpleDateFormat("HH:mm:ss", Locale.US)

        val startDate = Date(start)
        val endDate = Date(end)

        val period = if (sdfDate.format(startDate) == sdfDate.format(endDate)) {
            "${sdfDate.format(startDate)} ${sdfTime.format(startDate)} - ${sdfTime.format(endDate)}"
        } else {
            "${sdfDateTime.format(startDate)} — ${sdfDateTime.format(endDate)}"
        }

        fun money(v: Double) = MoneyFormatter.formatCurrencyFull(v)

        return """
            <!doctype html>
            <html lang="en">
              <head>
                <meta charset="utf-8">
                <title>General report</title>
                <style>
                  :root {
                    --fg: #111;
                    --muted: #555;
                    --bg: #fff;
                    --row: #f6f6f6;
                  }
                  
                  @page{size: 80mm auto; margin:0} html,body{margin:0}
            
                  body {
                    font-family: system-ui, Roboto, Arial, sans-serif;
                    color: var(--fg);
                    background: var(--bg);
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                    margin: 24px;
                  }
            
                  h1 {
                    font-size: 20px;
                    margin: 0 0 8px;
                  }
            
                  h2 {
                    font-size: 18px;
                    margin: 0 0 8px;
                  }
            
                  .period {
                    color: var(--muted);
                    margin-bottom: 16px;
                  }
            
                  table {
                    width: 100%;
                    border-collapse: collapse;
                  }
            
                  th, td {
                    padding: 12px 14px;
                    border-bottom: 1px solid #ddd;
                    text-align: left;
                  }
            
                  tr:nth-child(even) {
                    background: var(--row);
                  }
            
                  .val {
                    font-weight: 600;
                    text-align: right;
                  }
            
                  .accent {
                    background: #eef6ff;
                  }
            
                  .header {
                    display: flex;
                    gap: 8px;
                    flex-direction: column;
                    align-items: center;
                  }
            
                  .header h3 {
                    font-size: 16px;
                    margin: 0;
                  }
                  .header span {
                    font-weight: bold;
                  }
                  .separator {
                    width: 100%;
                    margin: 0 0 24px 0;
                  }
                  .total-section {
                    display: flex;
                    width: 100%;
                    flex-direction: column;
                    gap: 16px;
                    margin-top: 24px;
                  }
            
                  .total {
                    display: flex;
                    box-sizing: border-box;
                    width: 100%;
                    justify-content: space-between;
                    padding: 0px 14px;
                    align-items: center;
                    font-weight: bold;
                    font-size: 15px;
                  }
            
                </style>
              </head>
              <body>
                <header class="header">
                  <h3>${Configuration.user.login}</h3>
                  <span>${now}</span>
                  <div class="period">${period}</div>
                </header>
                <hr class="separator"/>
                <h2>${title}</h2>
                <table>
                  <tr class="accent">
                    <td>${incomeLabel}</td>
                    <td class="val">${money(sumIn)}</td>
                  </tr>
                  <tr>
                    <td>${paidLabel}</td>
                    <td class="val">${money(sumOut)}</td>
                  </tr>
                  <tr>
                    <td>${pendingLabel}</td>
                    <td class="val">${money(pend)}</td>
                  </tr>
                  <tr>
                    <td><b>${grossLabel}</b></td>
                    <td class="val">${money(gross)}</td>
                  </tr>
                  <tr>
                    <td><b>${netLabel}</b></td>
                    <td class="val">${money(net)}</td>
                  </tr>
                </table>
              </body>
            </html>
            """.trim()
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