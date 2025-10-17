package com.fichadorada.cashbox.http

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlin.also
import kotlin.coroutines.resume
import kotlin.math.pow
import kotlin.ranges.coerceAtMost
import kotlin.ranges.random
import kotlin.runCatching

data class BackoffPolicy(
    val initialMs: Long = 500,
    val multiplier: Double = 2.0,
    val maxMs: Long = 30_000,
    val jitterMs: Long = 300
) {
    fun delayForAttempt(attempt: Int): Long {
        val base = (initialMs * multiplier.pow((attempt - 1).toDouble())).toLong()
        val capped = base.coerceAtMost(maxMs)
        val jitter = if (jitterMs > 0) (0..jitterMs).random().toLong() else 0L
        return capped + jitter
    }
}

private fun Context.isNetworkAvailableNow(): Boolean {
    val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val nw = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(nw) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

suspend fun Context.awaitNetwork(timeoutMs: Long? = null) {
    if (isNetworkAvailableNow()) return

    NetworkStatus.setUnstable(true)

    val block: suspend () -> Unit = {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        suspendCancellableCoroutine { cont ->
            val cb = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    val caps = cm.getNetworkCapabilities(network)
                    if (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true) {
                        cont.resume(Unit)
                        cm.unregisterNetworkCallback(this)
                    }
                }

                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    ) {
                        cont.resume(Unit)
                        cm.unregisterNetworkCallback(this)
                    }
                }
            }
            cm.registerNetworkCallback(request, cb)
            cont.invokeOnCancellation { runCatching { cm.unregisterNetworkCallback(cb) } }
        }
    }

    try {
        if (timeoutMs != null) {
            withTimeout(timeoutMs) { block() }
        } else {
            block()
        }
    } finally {
        NetworkStatus.setUnstable(false)
    }
}

suspend fun <T> retryOnNetwork(
    context: Context,
    backoff: BackoffPolicy = BackoffPolicy(initialMs = 700, maxMs = 10_000),
    block: suspend () -> T
): T {
    var attempt = 0
    while (true) {
        if (!currentCoroutineContext().isActive) {
            throw CancellationException("Cancelled")
        }

        context.awaitNetwork()

        Log.d("RETRY", "Attempts: $attempt")

        try {
            if (attempt > 0) NetworkStatus.setUnstable(true)
            return block().also {
                if (attempt > 0) NetworkStatus.setUnstable(false)
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            if (e is CancellationException) {
                throw e
            }

            if (e is ClientRequestException) {
                val code = e.response.status.value
                if (code in 400..499) {
                    if (attempt > 0) NetworkStatus.setUnstable(false)
                    throw e
                }
            }
            attempt++
            delay(backoff.delayForAttempt(attempt))
        }
    }
}