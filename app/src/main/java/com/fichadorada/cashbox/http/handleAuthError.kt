package com.fichadorada.cashbox.http

import io.ktor.client.plugins.ClientRequestException


suspend fun <T> handleIfAuthError(
    onAuthError: () -> Unit,
    block: suspend () -> T
): T? = try {
    block()
} catch (e: ClientRequestException) {
    if (e.response.status.value in listOf(401, 403, 422)) onAuthError()
    null
}