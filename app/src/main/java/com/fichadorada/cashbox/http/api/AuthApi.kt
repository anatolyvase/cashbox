package com.fichadorada.cashbox.http.api

import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.http.core.HttpClientProvider.client
import com.fichadorada.cashbox.http.serialization.BillInfo
import com.fichadorada.cashbox.http.serialization.SignInRequest
import com.fichadorada.cashbox.http.serialization.SignInResponse
import com.fichadorada.cashbox.models.User
import com.fichadorada.cashbox.utils.HashUtils
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AuthApi(
    private val base: String = Configuration.BASE_URL
) {
    private val tag = "AUTH"
    private val url = "$base/auth/signin/"

    suspend fun signIn(user: User, lang: String): SignInResponse {
        val hashed = HashUtils.md5Hex(user.password)

        val resp = client.post(url) {
            contentType(ContentType.Application.Json)
            setBody(SignInRequest(login = user.login, password = hashed, lang = lang.lowercase()))
            url {
                parameters.append("login", user.login)
            }
        }


        return resp.body()
    }

    suspend fun fetchBillInfo(): BillInfo {
        return client.get("$base/cashier/getBetsButtons/").body()
    }
}