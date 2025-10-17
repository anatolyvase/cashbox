package com.fichadorada.cashbox.http.api

import android.util.Log
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.http.core.HttpClientProvider.client
import com.fichadorada.cashbox.http.serialization.BalanceResponse
import com.fichadorada.cashbox.http.serialization.BillInfo
import com.fichadorada.cashbox.http.serialization.DailyReport
import com.fichadorada.cashbox.http.serialization.DailyReportRequest
import com.fichadorada.cashbox.http.serialization.Event
import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.http.serialization.MakeReceiptRequest
import com.fichadorada.cashbox.http.serialization.MakeReceiptResponse
import com.fichadorada.cashbox.http.serialization.Receipt
import com.fichadorada.cashbox.http.serialization.ReceiptBet
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CashierApi(val base: String = Configuration.BASE_URL) {
    val url = "$base/cashier"

    suspend fun fetchGames(): List<Game> {
        return client.get("$url/getGames/").body()
    }

    suspend fun fetchBalance(): BalanceResponse {
        return client.get("$url/getBalance/").body()
    }

    suspend fun getDailyReport(start: Date, end: Date): List<DailyReport> {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US)
        val startFormatted = sdf.format(start)
        val endFormatted = sdf.format(end)

        return client
            .post("$url/getDailyData/") {
                contentType(ContentType.Application.Json)
                setBody(DailyReportRequest(start = startFormatted, end = endFormatted))
            }
            .body()
    }

    suspend fun fetchEvents(gameId: Int): List<Event> {
        return client
            .post("$base/game/getEvents/") {
                contentType(ContentType.Application.Json)
                setBody(gameId)
            }
            .body()
    }

    suspend fun fetchBillInfo(): BillInfo {
        return client.get("$url/getBetsButtons/").body()
    }

    suspend fun makeReceipt(
        gameId: Int,
        bill: Int,
        bets: Set<BetWithValue>,
        publicEvent: String,
        privateEvent: String
    ): MakeReceiptResponse {
        val requestBets = bets.map {
            MakeReceiptRequest.Bet(
                betValue = it.value,
                event = privateEvent,
                publicEvent = publicEvent,
                bet = it.id("r13")
            )

        }

        val response =  client.post("$url/makeReceiptPrint/") {
            contentType(ContentType.Application.Json)
            setBody(
                MakeReceiptRequest(
                    game = gameId,
                    bill = bill,
                    responseType = "html",
                    bets = requestBets,
                )
            )
        }

        Log.d("BET", response.bodyAsText())
        return response.body()
    }

    suspend fun fetchReceipt(id: String): Receipt {
        val response = client.post("$url/getReceipt/") {
            contentType(ContentType.Application.Json)
            setBody(id)
        }.body<List<Receipt>>()

        return response.first()
    }

    suspend fun fetchReceiptBets(id: String): List<ReceiptBet> {
        val response = client.post("$url/getReceiptBets/") {
            contentType(ContentType.Application.Json)
            setBody(id)
        }
        return response.body()
    }

    suspend fun fetchReceiptPrint(id: String): String {
        val response = client.post("$base/receipt/getReceiptPrint/") {
            contentType(ContentType.Application.Json)
            setBody(FetchReceiptPrintRequest(id = id, type = "copy"))
        }
        return response.bodyAsText()
    }

    suspend fun makeReceiptCopy(id: String): MakeReceiptCopyResponse {
        val response = client.post("$url/makeCopyReceipt/") {
            contentType(ContentType.Application.Json)
            setBody(MakeReceiptCopyRequest(receipt = id))
        }
        return response.body()
    }

    private fun BetWithValue.id(alias: String): String {
        val name =
            if (label == "1-6") "half1" else if (label == "7-12") "half2" else label.lowercase()

        return "${alias}_${name}"
    }
}

@Serializable
data class FetchReceiptPrintRequest(val id: String, val type: String)

@Serializable
data class MakeReceiptCopyRequest(val receipt: String)

@Serializable
data class MakeReceiptCopyResponse(val result: Boolean, val message: String)