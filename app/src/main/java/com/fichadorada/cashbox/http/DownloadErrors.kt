package com.fichadorada.cashbox.http

import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.utils.io.CancellationException
import java.net.UnknownHostException

object DownloadErrors {
    fun friendly(e: Throwable): String = when (e) {
        is ClientRequestException -> "Client error ${e.response.status.value}"
        is ServerResponseException -> "Server error ${e.response.status.value}"
        is RedirectResponseException -> "Unexpected redirect ${e.response.status.value}"
        is SocketTimeoutException -> "Network timeout"
        is ConnectTimeoutException -> "Connect timeout"
        is UnknownHostException -> "Unknown host / DNS error"
        is CancellationException -> "Cancelled"
        else -> e.message ?: e.toString()
    }
}