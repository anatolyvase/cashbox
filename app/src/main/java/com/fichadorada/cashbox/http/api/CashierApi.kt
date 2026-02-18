package com.fichadorada.cashbox.http.api

import RaceOddsResponse
import android.util.Log
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.http.core.HttpClientProvider.client
import com.fichadorada.cashbox.http.serialization.BalanceResponse
import com.fichadorada.cashbox.http.serialization.BillInfo
import com.fichadorada.cashbox.http.serialization.DailyReport
import com.fichadorada.cashbox.http.serialization.DailyReportRequest
import com.fichadorada.cashbox.http.serialization.Event
import com.fichadorada.cashbox.http.serialization.FightBetsResponse
import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.http.serialization.LastEvent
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
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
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
        val response = client
            .get("$base/game/getEvents/?gid=$gameId") {
                contentType(ContentType.Application.Json)
            }

        return response.body()
    }

    suspend fun fetchBillInfo(): BillInfo {
        return client.get("$url/getBetsButtons/").body()
    }

    suspend fun makeReceipt(
        gameId: Int,
        bill: Int,
        bets: List<BetWithValue>,
        publicEvent: String,
        privateEvent: String,
        alias: String = "r13_"
    ): MakeReceiptResponse {
        val requestBets = bets.map {
            MakeReceiptRequest.Bet(
                betValue = it.value.toString(),
                event = privateEvent,
                publicEvent = publicEvent,
                bet = it.id(alias)
            )

        }

        Log.d(
            "MAKEREQUEST", MakeReceiptRequest(
                game = gameId.toString(),
                bill = bill.toString(),
                responseType = "html",
                bets = requestBets,
            ).toString()
        )

        val response = client.post("$url/makeReceiptPrint/") {
            contentType(ContentType.Application.Json)
            setBody(
                MakeReceiptRequest(
                    bill = bill.toString(),
                    game = gameId.toString(),
                    responseType = "html",
                    bets = requestBets,
                )
            )
        }

        return response.body()
    }

    suspend fun fetchReceipt(id: String): Receipt {
        val response = client.post("$url/getReceipt") {
            contentType(ContentType.Application.Json)
            setBody(GetReceiptRequest(id))
        }.body<List<Receipt>>()

        return response.first()
    }

    suspend fun fetchReceiptBets(id: String): List<ReceiptBet> {
        val response = client.post("$url/getReceiptBets") {
            contentType(ContentType.Application.Json)
            setBody(GetReceiptRequest(id))
        }
        return response.body()
    }

    suspend fun fetchReceiptPrint(id: String): String {
        val response = client.post("$base/receipt/getReceiptPrint") {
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

    suspend fun payout(id: String, code: String = ""): PayoutResponse {
        val response = client.post("$url/payoutReceipt/") {
            contentType(ContentType.Application.Json)
            setBody(PayoutRequest(id = id, code = code))
        }
        return response.body()
    }

    suspend fun fetchReceipts(start: Date, end: Date): List<Receipt> {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US)
        val startFormatted = sdf.format(start)
        val endFormatted = sdf.format(end)

        val response = client.post("$url/getAllReceipts/") {
            contentType(ContentType.Application.Json)
            setBody(FetchReceiptsRequest(start = startFormatted, end = endFormatted))
        }

        return response.body()
    }

    suspend fun cancelReceipt(id: String, code: String = ""): String {
        val response = client.post("$url/cancelReceipt/") {
            contentType(ContentType.Application.Json)
            setBody(CancelReceiptRequest(id, code))
        }

        return response.bodyAsText()
    }

    suspend fun fetchLastEvents(gameId: String, cnt: Int = 30): List<LastEvent> {
        val response = client.post("https://b.ruleta.pro/api/game/getLastsEvents/") {
            contentType(ContentType.Application.Json)
            setBody(LastEventsRequest(gameId, cnt))
        }
        return response.body()
    }

    suspend fun fetchEventResult(gameId: String, eventId: String): LastEvent {
        val response = client.post("https://b.ruleta.pro/api/game/getEventResult/") {
            contentType(ContentType.Application.Json)
            setBody(EventResultRequest(gameId, eventId))
        }
        return response.body()
    }

    suspend fun fetchLotto100Multipliers(gameId: Int): Map<String, Double> {
        val response = client.post("$url/getLotto100v3Bets/") {
            contentType(ContentType.Application.Json)
            setBody(Lotto100MultipliersRequest(gameId = gameId))
        }

        val body = response.body<L100V3Response>()

        fun maxOfMap(map: Map<String, Double>): Double {
            return map.values.maxOrNull() ?: 0.0
        }

        return mapOf(
            "quiniela" to maxOfMap(body.quiniela),
            "pale" to maxOfMap(body.pale),
            "tripleta" to maxOfMap(body.tripleta)
        )
    }

    suspend fun fetchRaceBets(eventId: String): RaceOddsResponse {
        val response = client.post("$url/getRaceBets/") {
            contentType(ContentType.Application.Json)
            setBody(RaceBetsRequest(eventId))
        }

        val body = response.body<RaceOddsResponse>()

        return body
    }

    suspend fun fetchKenoMultipliers(gameId: Int): Map<String, Double> {
        val response = client.post("$url/getKenoBets/") {
            contentType(ContentType.Application.Json)
            setBody(Lotto100MultipliersRequest(gameId))
        }.bodyAsText()

        return extractMaxMap(response)
    }

    suspend fun fetchFightMultipliers(eventId: String): FightBetsResponse {
        val response = client.post("$url/getFightBets/") {
            contentType(ContentType.Application.Json)
            setBody(RaceBetsRequest(eventId))
        }

        val list = response.body<List<FightBetsResponse>>()

        return list.first()
    }

    private fun BetWithValue.id(alias: String): String {
        val name =
            if (label == "1-6") "half1" else if (label == "7-12") "half2" else label.lowercase()

        return "${alias}${name}"
    }
}

@Serializable
data class Lotto100MultipliersRequest(
    val gameId: Int,
)

@Serializable
data class L100V3Response(
    @SerialName("l100v3-quiniela")
    val quiniela: Map<String, Double> = emptyMap(),

    @SerialName("l100v3-pale")
    val pale: Map<String, Double> = emptyMap(),

    @SerialName("l100v3-tripleta")
    val tripleta: Map<String, Double> = emptyMap()
)

@Serializable
data class EventResultRequest(
    @SerialName("game_id")
    val gameId: String,
    @SerialName("event_id")
    val eventId: String,
)

@Serializable
data class LastEventsRequest(
    @SerialName("game_id")
    val gameId: String,
    val cnt: Int
)

@Serializable
data class FetchReceiptsRequest(
    @SerialName("date_start")
    val start: String,
    @SerialName("date_end")
    val end: String,
)

@Serializable
data class RaceBetsRequest(
    @SerialName("event_id")
    val eventId: String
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

fun extractMaxMap(json: String): Map<String, Double> {
    val root = Json.parseToJsonElement(json).jsonObject

    return root.mapNotNull { (key, value) ->
        val maxStr = value
            .jsonObject["max"]
            ?.jsonPrimitive
            ?.content

        val max = maxStr
            ?.toDoubleOrNull()

        max?.let { key to it }
    }.toMap()
}