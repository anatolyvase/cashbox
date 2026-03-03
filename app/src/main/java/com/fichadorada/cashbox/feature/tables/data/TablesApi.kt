package com.fichadorada.cashbox.feature.tables.data

import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.http.core.HttpClientProvider
import com.fichadorada.cashbox.http.serialization.BoxHistoryResponse
import com.fichadorada.cashbox.http.serialization.TablesResponseDto
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

class TablesApi(val base: String = Configuration.BASE_URL) {
    private val url = "$base/cashier"

    private suspend inline fun <reified T> postJson(
        path: String,
        body: Any? = null,
        noinline block: (HttpRequestBuilder.() -> Unit)? = null
    ): T {
        return HttpClientProvider.client.post(path) {
            contentType(ContentType.Application.Json)
            body?.let { setBody(it) }
            block?.invoke(this)
        }.body()
    }

    suspend fun fetchTables(): TablesResponseDto {
        return HttpClientProvider.client.get("$url/getTables/").body()
    }

    suspend fun lockBox(id: String) {
        postJson<Unit>("$base/table/lockBox/", LockUnlockBody(id))
    }

    suspend fun unlockBox(id: String) {
        postJson<Unit>("$base/table/unlockBox/", LockUnlockBody(id))
    }

    suspend fun unlockBoxStat(id: String) = postJson<Unit>(
        "$base/table/unlockBoxStat/",
        LockUnlockBody(id)
    )

    suspend fun fetchBoxHistory(id: Int, cnt: Int): BoxHistoryResponse =
        postJson("$base/table/getBoxHistory/", BoxHistoryRequest(id, cnt))

    suspend fun refillBox(id: Int, amount: String) {
        postJson<Unit>("$base/table/refillBox/", RefillBoxRequest(id, amount))
    }

    suspend fun withdrawBox(id: Int, amount: String) {
        postJson<Unit>("$base/table/withdrawBox/", WithdrawBoxRequest(id.toString(), amount))
    }
}

@Serializable
data class RefillBoxRequest(val id: Int, val amount: String)

@Serializable
data class WithdrawBoxRequest(val id: String, val amount: String)

@Serializable
data class BoxHistoryRequest(
    val id: Int,
    val cnt: Int
)

@Serializable
data class LockUnlockBody(val id: String)
