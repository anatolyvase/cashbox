package com.fichadorada.cashbox.http.api

import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.http.core.HttpClientProvider.client
import com.fichadorada.cashbox.http.serialization.DownloadUrl
import com.fichadorada.cashbox.http.serialization.UpdateResponse
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.contentType
import io.ktor.http.ContentType

class UpdateApi(
    private val base: String = Configuration.VERSION_CONTROLLER_URL
) {
    private val url = "$base/v1/update/check"

    suspend fun checkUpdate(
        packageName: String,
        platform: String,
        currentVersionCode: Int,
        deviceId: String,
        channel: String? = null
    ): UpdateResponse {
        val resp = client.get(url) {
            contentType(ContentType.Application.Json)
            url {
                parameters.append("packageName", packageName)
                parameters.append("platform", platform)
                parameters.append("currentVersionCode", currentVersionCode.toString())
                parameters.append("deviceId", deviceId)
                channel?.let { parameters.append("channel", it) }
            }
        }
        return resp.body()
    }

    suspend fun getArtifactDownloadUrl(artifactGetUrl: String): DownloadUrl {
        return try {
            client.get("$base$artifactGetUrl/url").body()
        } catch (_: Exception) {
            DownloadUrl(url = "", expiresIn = 0)
        }
    }
}