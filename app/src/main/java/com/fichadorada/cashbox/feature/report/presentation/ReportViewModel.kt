package com.fichadorada.cashbox.feature.report.presentation

import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.feature.report.model.ReceiptsStatistics
import com.fichadorada.cashbox.feature.report.model.TablesStatistics
import com.fichadorada.cashbox.feature.report.model.toDomain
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
        val receipts: ReceiptsStatistics = ReceiptsStatistics(
            total = 0.0,
            payout = 0.0,
            income = 0.0,
            pending = 0.0,
            accepted = 0,
            rejected = 0
        ),
        val tables: TablesStatistics? = null,
        val error: String? = null,
        val isAuthError: Boolean = false
    )

    var state = androidx.compose.runtime.mutableStateOf(State())
        private set

    fun fetch(range: DateTimeRangeMs = defaultTodayRange()) {
        state.value = state.value.copy(isLoading = true, error = null)
        val startMs = range.startMs ?: return
        val endMs = range.endMs ?: return

        val start = Date(startMs)
        val end = Date(endMs)

        viewModelScope.launch {
            try {
                val response = api.getDailyReport(start, end)

                val details = api.fetchDetailsPage(start, end)

                val receipts = details.receipts.first()
                val tables = details.tables.firstOrNull()

                state.value = State(
                    dateRange = range,
                    isLoading = false,
                    report = response[0],
                    receipts = receipts.toDomain(),
                    tables = tables?.toDomain(),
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
        fetch(state.value.dateRange)
    }

    fun print(context: Context) {
        viewModelScope.launch {
            val html = buildReportHtml(context, state.value)
            state.value = state.value.copy(isPrintPending = true)
            _printJobs.emit(html)
        }
    }

    fun buildReportHtml(context: Context, state: State): String {
        val sdfDateTime = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.US)
        val sdfDate = SimpleDateFormat("dd.MM.yyyy", Locale.US)
        val sdfTime = SimpleDateFormat("HH:mm:ss", Locale.US)

        val start = state.dateRange.startMs ?: return ""
        val end = state.dateRange.endMs ?: return ""
        val startDate = Date(start)
        val endDate = Date(end)

        val now = sdfDateTime.format(System.currentTimeMillis())
        val period = if (sdfDate.format(startDate) == sdfDate.format(endDate)) {
            "${sdfDate.format(startDate)} ${sdfTime.format(startDate)} - ${sdfTime.format(endDate)}"
        } else {
            "${sdfDateTime.format(startDate)} — ${sdfDateTime.format(endDate)}"
        }

        fun money(v: Double) = MoneyFormatter.formatCurrencyFull(v)

        fun tableRow(
            label: String,
            value: String,
            isBold: Boolean = false,
            hasBorder: Boolean = true
        ): String {
            val style = if (hasBorder) "style=\"border-bottom: 1px solid black\"" else ""
            val weightStart = if (isBold) "<b>" else ""
            val weightEnd = if (isBold) "</b>" else ""
            return """
                <tr>
                    <td align="left" $style>$weightStart$label$weightEnd</td>
                    <td align="right" $style>$weightStart$value$weightEnd</td>
                </tr>
            """.trimIndent()
        }

        fun emptyRow() = "<tr><td colspan=\"2\">&nbsp;</td></tr>"

        fun sectionHeader(title: String) = """
            <tr>
                <td align="center" colspan="2"><b>${title.uppercase()}</b></td>
            </tr>
        """.trimIndent()

        // Расчет итогов
        val gross = state.report.sumInAll - state.report.sumOutAll
        val net = state.report.sumInAll - (state.report.sumOutAll + state.report.sumPayoutAllPend)

        // Сборка контента
        val content = buildString {
            // Заголовок чека
            append("<tr><td align=\"center\" colspan=\"2\"><b>${Configuration.user.login}</b></td></tr>")
            append("<tr><td align=\"center\" colspan=\"2\"><b>$now</b></td></tr>")
            append("<tr><td align=\"center\" style=\"border-bottom: 1px solid black;\" colspan=\"2\">$period</td></tr>")
            append(emptyRow())

            // Секция Receipts
            append(sectionHeader(context.getString(R.string.receipts_report)))
            append(tableRow(context.getString(R.string.bets), money(state.receipts.total)))
            append(tableRow(context.getString(R.string.total_paid), money(state.receipts.payout)))
            append(
                tableRow(
                    context.getString(R.string.pending_payment),
                    money(state.receipts.pending)
                )
            )
            append(
                tableRow(
                    context.getString(R.string.accepted),
                    state.receipts.accepted.toString()
                )
            )
            append(
                tableRow(
                    context.getString(R.string.rejected),
                    state.receipts.rejected.toString()
                )
            )
            append(emptyRow())

            // Секция Tables (если есть)
            state.tables?.let { tables ->
                append(sectionHeader(context.getString(R.string.tables_report)))
                append(
                    tableRow(
                        context.getString(R.string.deposited_by_table),
                        money(tables.acceptedByTable)
                    )
                )
                append(
                    tableRow(
                        context.getString(R.string.deposited_by_cashier),
                        money(tables.acceptedByCashier)
                    )
                )
                append(tableRow(context.getString(R.string.total_paid), money(tables.payout)))
                append(emptyRow())
            }

            // Итоговые показатели
            append(
                tableRow(
                    context.getString(R.string.gross_total),
                    money(gross),
                    isBold = true,
                    hasBorder = false
                )
            )
            append(
                tableRow(
                    context.getString(R.string.net_total),
                    money(net),
                    isBold = true,
                    hasBorder = false
                )
            )
        }

        return """
            <!doctype html>
            <html>
            <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                <style>
                    body { display: flex; justify-content: center; }
                    * { 
                        margin: 0; 
                        padding: 0; 
                    } 
                    table {
                        width: 48mm;
                        font: 11px Calibri;
                        border-collapse: collapse;
                    }
                    @page {
                        size: 58mm auto;
                        margin: 0;
                    }
                    @media print {
                        body { width: 48mm; max-width: 48mm; }
                    }
                    td {
                        padding-top: 2px !important;
                    }
                </style>
            </head>
            <body>
                <table cellpadding="2" cellspacing="0">
                    <tbody>
                        $content
                    </tbody>
                </table>
            </body>
            </html>
        """.trimIndent()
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

    cal.add(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val end = cal.timeInMillis

    return DateTimeRangeMs(start, end)
}