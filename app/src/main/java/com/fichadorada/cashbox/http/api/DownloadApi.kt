package com.fichadorada.cashbox.http.api

import com.fichadorada.cashbox.http.core.HttpClientProvider.client
import io.ktor.client.plugins.onDownload
import io.ktor.client.plugins.timeout
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.time.Duration.Companion.minutes

class DownloadApi {
    suspend fun downloadResumable(
        url: String,
        dst: File,
        onProgress: suspend (Long, Long?) -> Unit
    ) = withContext(Dispatchers.IO) {
        dst.parentFile?.mkdirs()
        var lastEmitted = -1L
        suspend fun emit(curr: Long, total: Long?) {
            val capped = total?.let { curr.coerceAtMost(it) } ?: curr
            if (capped >= lastEmitted) { lastEmitted = capped; onProgress(capped, total) }
        }
        var existing = if (dst.exists()) dst.length() else 0L

        client.prepareGet(urlString = url) {
            val timeout = 240.minutes.inWholeMilliseconds
            timeout { requestTimeoutMillis = timeout; connectTimeoutMillis = timeout; socketTimeoutMillis = timeout }
            header(HttpHeaders.AcceptEncoding, "identity")
            if (existing > 0L) header(HttpHeaders.Range, "bytes=$existing-")
            onDownload { downloadedNow, remain ->
                val total = when {
                    existing > 0 && remain != null -> existing + remain
                    remain != null -> remain
                    else -> null
                }
                emit(existing + downloadedNow, total)
            }
        }.execute { response ->
            if (!response.status.isSuccess()) error("HTTP ${response.status.value}: ${response.status.description}")
            val contentRange = response.headers[HttpHeaders.ContentRange]
            val isPartial = response.status.value == 206 || contentRange != null
            var append = true
            if (existing > 0L && !isPartial) { dst.delete(); existing = 0L; append = false }

            val total: Long? = when {
                contentRange != null -> contentRange.substringAfter('/', "").toLongOrNull()
                !isPartial -> response.contentLength()
                else -> response.contentLength()?.let { existing + it }
            }

            emit(existing, total)

            val ch = response.bodyAsChannel()
            FileOutputStream(dst, append).use { fos ->
                val buf = ByteArray(8192); var written = existing
                while (!ch.isClosedForRead) {
                    val n = ch.readAvailable(buf, 0, buf.size)
                    if (n <= 0) break
                    fos.write(buf, 0, n); written += n; emit(written, total)
                }
            }
            emit(total ?: lastEmitted, total)
        }
    }
}