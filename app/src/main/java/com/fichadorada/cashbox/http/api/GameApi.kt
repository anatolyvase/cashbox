package com.fichadorada.cashbox.http.api

import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.http.core.HttpClientProvider.client
import com.fichadorada.cashbox.http.serialization.Event
import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.http.serialization.LastEvent
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class GameApi(val base: String = Configuration.BASE_URL) {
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

    suspend fun fetchGames(): List<Game> = client.get("$url/getGames/").body()

    suspend fun fetchEvents(gameId: Int): List<Event> = client.get("$base/game/getEvents/") {
        parameter("gid", gameId)
    }.body()

    suspend fun fetchLastEvents(gameId: String, cnt: Int = 30): List<LastEvent> =
        postJson("https://b.ruleta.pro/api/game/getLastsEvents/", LastEventsRequest(gameId, cnt))

    suspend fun fetchEventResult(gameId: String, eventId: String): LastEvent =
        postJson("https://b.ruleta.pro/api/game/getEventResult/", EventResultRequest(gameId, eventId))
}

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
