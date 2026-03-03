package com.fichadorada.cashbox.http.api

import android.util.Log
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.http.core.HttpClientProvider.client
import com.fichadorada.cashbox.http.serialization.BalanceResponse
import com.fichadorada.cashbox.http.serialization.BillInfo
import com.fichadorada.cashbox.http.serialization.DailyReport
import com.fichadorada.cashbox.http.serialization.DailyReportRequest
import com.fichadorada.cashbox.http.serialization.DetailsPageRequest
import com.fichadorada.cashbox.http.serialization.StatisticsDetailsPage
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CashierApi(val base: String = Configuration.BASE_URL) {
    private val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US)
    private val url = "$base/cashier"

    private fun formatDate(date: Date): String = sdf.format(date)

    private suspend inline fun <reified T> postJson(
        path: String,
        body: Any? = null,
        noinline block: (HttpRequestBuilder.() -> Unit)? = null
    ): T {
        val response = client.post(path) {
            contentType(ContentType.Application.Json)
            body?.let { setBody(it) }
            block?.invoke(this)
        }

        Log.d("CASHIER_API", "postJson: ${response.bodyAsText()}")

        return response.body()
    }

    suspend fun fetchBalance(): BalanceResponse = client.get("$url/getBalance/").body()

    suspend fun getDailyReport(start: Date, end: Date): List<DailyReport> {
        return postJson(
            "$url/getDailyData/",
            DailyReportRequest(formatDate(start), formatDate(end))
        )
    }

    suspend fun fetchDetailsPage(start: Date, end: Date): StatisticsDetailsPage {
        val response = client.post("$base/statistics/getDetailsPage/") {
            contentType(ContentType.Application.Json)
            setBody(DetailsPageRequest(start = formatDate(start), end = formatDate(end)))
        }
        return response.body()
    }

    suspend fun fetchBillInfo(): BillInfo = client.get("$url/getBetsButtons/").body()
}
