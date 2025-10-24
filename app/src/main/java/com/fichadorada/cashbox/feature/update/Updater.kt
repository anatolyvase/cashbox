package com.fichadorada.cashbox.feature.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.fichadorada.cashbox.BuildConfig
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.http.DownloadErrors
import com.fichadorada.cashbox.http.api.DownloadApi
import com.fichadorada.cashbox.http.api.UpdateApi
import com.fichadorada.cashbox.http.retryOnNetwork
import com.fichadorada.cashbox.utils.DeviceIdentification
import com.fichadorada.cashbox.utils.HashUtils
import com.fichadorada.cashbox.utils.formatBytes
import io.ktor.client.plugins.ClientRequestException
import java.io.File
import kotlin.math.max

object Updater {

    suspend fun checkAndUpdate(
        context: Context,
        onStatus: suspend (String) -> Unit,
        onProgress: suspend (Float) -> Unit
    ): Boolean {
        val currentVersionCode = BuildConfig.VERSION_CODE
        val packageName = context.packageName
        val deviceId = DeviceIdentification.getMacLikeId(context.applicationContext)

        onStatus("Check updates")
        val resp = retryOnNetwork(context) {
            UpdateApi().checkUpdate(
                packageName = packageName,
                platform = "ANDROID",
                currentVersionCode = currentVersionCode,
                deviceId = deviceId
            )
        }

        if (!resp.updateAvailable) {
            onStatus("No updates")
            return true
        }


        val artifact = resp.artifact ?: run {
            onStatus("Update info incomplete")
            return false
        }

        val expectedSize = max(artifact.size, 0L)
        val hashAlgo = artifact.hashAlgo
        val hashHex = artifact.hashHex.uppercase()

        val dir = File(context.cacheDir, "updater").apply { mkdirs() }
        val baseName = hashHex
        val partFile = File(dir, "$baseName.apk.part")
        val apkFile = File(dir, "$baseName.apk")

        if (apkFile.exists()) {
            onStatus("Verify exists file")
            val actual = HashUtils.sha256Hex(apkFile).uppercase()
            if (actual == hashHex) {
                onStatus("Update ready")
                return runInstall(context, apkFile)
            } else {
                apkFile.delete()
            }
        }

        onStatus(if (partFile.exists()) "Resuming update..." else "Downloading update..")

        suspend fun attemptDownloadPart() {
            var url = retryOnNetwork(context) {
                UpdateApi().getArtifactDownloadUrl(artifact.downloadUrl).url
            }
            while (true) {
                try {
                    DownloadApi().downloadResumable(
                        url = url,
                        dst = partFile
                    ) { curr, total ->
                        val totalOrExpected = total ?: expectedSize
                        if (totalOrExpected > 0L) {
                            val progress = curr.toFloat() / totalOrExpected.toFloat()
                            onProgress(progress.coerceIn(0f, 1f))
                        } else {
                            onProgress(0f)
                        }
                    }
                    return
                } catch (e: ClientRequestException) {
                    val code = e.response.status.value
                    when (code) {
                        401, 403 -> {
                            url =
                                retryOnNetwork(context) {
                                    UpdateApi().getArtifactDownloadUrl(
                                        artifact.downloadUrl
                                    ).url
                                }
                            continue
                        }

                        416 -> {
                            partFile.delete()
                            url =
                                retryOnNetwork(context) {
                                    UpdateApi().getArtifactDownloadUrl(
                                        artifact.downloadUrl
                                    ).url
                                }
                            continue
                        }

                        else -> throw e
                    }
                }
            }
        }

        try {
            retryOnNetwork(context) { attemptDownloadPart() }
        } catch (e: Throwable) {
            val failedText = "Update verification failed"
            onStatus("$failedText: ${DownloadErrors.friendly(e)}")
            return false
        }

        if (apkFile.exists()) apkFile.delete()
        if (!partFile.renameTo(apkFile)) {
            partFile.copyTo(apkFile, overwrite = true)
            partFile.delete()
        }

        onStatus("Update ready")
        return runInstall(context, apkFile)
    }

    private fun runInstall(
        context: Context,
        apkFile: File,
    ): Boolean {
        return try {
            val authority = "${context.packageName}.fileprovider"
            val uri: Uri = FileProvider.getUriForFile(context, authority, apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            false
        } catch (e: ActivityNotFoundException) {
            try {
                val authority = "${context.packageName}.fileprovider"
                val uri: Uri = FileProvider.getUriForFile(context, authority, apkFile)
                val intent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                    data = uri
                    putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(intent)
                false
            } catch (t: Throwable) {
                true
            }
        }
    }

}