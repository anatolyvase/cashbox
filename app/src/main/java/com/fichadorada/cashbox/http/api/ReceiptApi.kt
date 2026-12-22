package com.fichadorada.cashbox.http.api

import android.util.Log
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.http.core.HttpClientProvider.client
import com.fichadorada.cashbox.http.serialization.MakeReceiptRequest
import com.fichadorada.cashbox.http.serialization.MakeReceiptResponse
import com.fichadorada.cashbox.http.serialization.Receipt
import com.fichadorada.cashbox.http.serialization.ReceiptBet
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReceiptApi(val base: String = Configuration.BASE_URL) {
    private val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US)
    private val url = "$base/cashier"

    private fun formatDate(date: Date): String = sdf.format(date)

    private suspend inline fun <reified T> postJson(
        path: String,
        body: Any? = null,
        noinline block: (HttpRequestBuilder.() -> Unit)? = null
    ): T {
        return client.post(path) {
            contentType(ContentType.Application.Json)
            body?.let { setBody(it) }
            block?.invoke(this)
        }.body()
    }

    private suspend fun postJsonText(
        path: String,
        body: Any? = null,
        block: (HttpRequestBuilder.() -> Unit)? = null
    ): String {
        return client.post(path) {
            contentType(ContentType.Application.Json)
            body?.let { setBody(it) }
            block?.invoke(this)
        }.bodyAsText()
    }

    suspend fun makeReceipt(
        gameId: Int,
        bill: Int,
        bets: List<BetWithValue>,
        publicEvent: String,
        privateEvent: String,
        alias: String = "r13_",
        fixedBet: String? = null
    ): MakeReceiptResponse {
        val requestBets = bets.map {
            MakeReceiptRequest.Bet(
                betValue = fixedBet ?: it.value.toString(),
                event = privateEvent,
                publicEvent = publicEvent,
                bet = it.id(alias)
            )
        }

        val request = MakeReceiptRequest(
            bill = bill.toString(),
            game = gameId.toString(),
            responseType = "html",
            bets = requestBets,
        )

        Log.d("MAKEREQUEST", request.toString())

        return postJson("$url/makeReceiptPrint/", request)
    }

    suspend fun fetchReceipt(id: String): Receipt {
        val response = postJson<List<Receipt>>("$url/getReceipt", GetReceiptRequest(id))
        return response.first()
    }

    suspend fun fetchReceiptBets(id: String): List<ReceiptBet> =
        postJson("$url/getReceiptBets", GetReceiptRequest(id))

    suspend fun fetchReceiptPrint(id: String): String =
        postJsonText("$base/receipt/getReceiptPrint", FetchReceiptPrintRequest(id = id, type = "copy"))

    suspend fun makeReceiptCopy(id: String): MakeReceiptCopyResponse =
        postJson("$url/makeCopyReceipt/", MakeReceiptCopyRequest(receipt = id))

    suspend fun payout(id: String, code: String = ""): PayoutResponse =
        postJson("$url/payoutReceipt/", PayoutRequest(id = id, code = code))

    suspend fun fetchReceipts(start: Date, end: Date): List<Receipt> =
        postJson("$url/getAllReceipts/", FetchReceiptsRequest(formatDate(start), formatDate(end)))

    suspend fun cancelReceipt(id: String, code: String = ""): String =
        postJsonText("$url/cancelReceipt/", CancelReceiptRequest(id, code))

    private fun BetWithValue.id(alias: String): String {
        val name =
            if (label == "1-6") "half1" else if (label == "7-12") "half2" else label.lowercase()

        return "${alias}${name}"
    }
}

@Serializable
data class FetchReceiptsRequest(
    val date_start: String,
    val date_end: String,
)

@Serializable
data class CancelReceiptRequest(val id: String, val code: String)

@Serializable
data class GetReceiptRequest(val rid: String)

@Serializable
data class PayoutRequest(val id: String, val code: String)

@Serializable
data class FetchReceiptPrintRequest(val id: String, val type: String)

@Serializable
data class MakeReceiptCopyRequest(val receipt: String)

@Serializable
data class MakeReceiptCopyResponse(val result: Boolean, val message: String)

@Serializable
data class PayoutResponse(val result: Boolean)
