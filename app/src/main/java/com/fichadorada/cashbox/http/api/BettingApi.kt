package com.fichadorada.cashbox.http.api

import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.http.core.HttpClientProvider.client
import com.fichadorada.cashbox.http.serialization.FightBetsResponse
import com.fichadorada.cashbox.http.serialization.RaceOddsResponse
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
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

class BettingApi(val base: String = Configuration.BASE_URL) {
    private val url = "$base/cashier"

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

    suspend fun fetchLotto100Multipliers(gameId: Int): Map<String, Double> {
        val body =
            postJson<L100V3Response>("$url/getLotto100v3Bets/", Lotto100MultipliersRequest(gameId))

        fun maxOfMap(map: Map<String, Double>): Double = map.values.maxOrNull() ?: 0.0

        return mapOf(
            "quiniela" to maxOfMap(body.quiniela),
            "pale" to maxOfMap(body.pale),
            "tripleta" to maxOfMap(body.tripleta)
        )
    }

    suspend fun fetchRaceBets(eventId: String): RaceOddsResponse =
        postJson("$url/getRaceBets/", RaceBetsRequest(eventId))

    suspend fun fetchKenoMultipliers(gameId: Int): Map<String, Double> {
        val response = postJsonText("$url/getKenoBets/", Lotto100MultipliersRequest(gameId))
        return extractMaxMap(response)
    }

    suspend fun fetchFightMultipliers(eventId: String): FightBetsResponse {
        val list = postJson<List<FightBetsResponse>>("$url/getFightBets/", RaceBetsRequest(eventId))
        return list.first()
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
data class RaceBetsRequest(
    @SerialName("event_id")
    val eventId: String
)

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
