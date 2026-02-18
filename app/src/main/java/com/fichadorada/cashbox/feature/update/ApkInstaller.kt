package com.fichadorada.cashbox.feature.update

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.IOException

object ApkInstaller {

    /**
     * Возвращает true = ошибка (не удалось стартануть установку),
     * false = установка запущена (дальше результат придёт в receiver).
     */
    suspend fun installWithFallback(
        context: Context,
        apkFile: File,
        onStatus: suspend (String) -> Unit
    ): Boolean {
        val intentOk = tryInstallViaSession(context, apkFile, onStatus)
        if (!intentOk) return false

        return tryInstallViaIntent(context, apkFile)
    }

    /**
     * @return false если стартанули установщик, true если НЕ получилось и нужен fallback
     */
    private fun tryInstallViaIntent(context: Context, apkFile: File): Boolean {
        return try {
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, apkFile)

            val mime = "application/vnd.android.package-archive"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addCategory(Intent.CATEGORY_DEFAULT)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                clipData = android.content.ClipData.newUri(context.contentResolver, "apk", uri)
            }

            val pm = context.packageManager
            val handlers = pm.queryIntentActivities(intent, 0)

            if (handlers.isEmpty()) {
                Log.e("UPDATER", "No installer activity found for $intent")
                return true
            }

            for (ri in handlers) {
                val pkg = ri.activityInfo?.packageName ?: continue
                context.grantUriPermission(pkg, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val preferredPkg =
                handlers.firstNotNullOfOrNull { it.activityInfo?.packageName }
                    ?: return true

            intent.setPackage(preferredPkg)

            Log.d("UPDATER", "Starting installer package=$preferredPkg uri=$uri")
            context.startActivity(intent)
            false
        } catch (t: Throwable) {
            Log.e("UPDATER", "runInstall failed", t)
            true
        }
    }

    /**
     * Session API: работает на API 21+ и не зависит от content:// для PackageInstaller UI.
     * @return true если НЕ удалось запустить установку, false если commit выполнен.
     */
    private suspend fun tryInstallViaSession(
        context: Context,
        apkFile: File,
        onStatus: suspend (String) -> Unit
    ): Boolean {
        val pi = context.packageManager.packageInstaller
        var sessionId = -1

        val scope = CoroutineScope(Dispatchers.Main.immediate)

        fun postStatus(msg: String) {
            scope.launch {
                onStatus(msg)
            }
        }

        try {
            // 1) чистим свои сессии
            pi.mySessions.forEach {
                runCatching { pi.abandonSession(it.sessionId) }
            }

            val params =
                PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
                    .apply {
                        // ВАЖНО: для апдейта своего приложения на некоторых девайсах лучше НЕ сетить пакет,
                        // либо сетить именно package обновляемого APK. Если у тебя всегда self-update — оставь:
                        setAppPackageName(context.packageName)
                        setSize(apkFile.length())
                    }

            sessionId = pi.createSession(params)

            val callback = object : PackageInstaller.SessionCallback() {
                override fun onCreated(id: Int) {}
                override fun onBadgingChanged(id: Int) {}
                override fun onActiveChanged(id: Int, active: Boolean) {}

                override fun onProgressChanged(id: Int, progress: Float) {
                    if (id == sessionId) {
                        val pct = (progress * 100).toInt()
                        postStatus("Recording APK: $pct%")
                    }
                }

                override fun onFinished(id: Int, success: Boolean) {
                    if (id == sessionId) {
                        pi.unregisterSessionCallback(this)
                    }
                }
            }

            pi.registerSessionCallback(callback, Handler(Looper.getMainLooper()))

            // 2) пишем APK (лучше в IO)
            withContext(Dispatchers.IO) {
                pi.openSession(sessionId).use { s ->
                    FileInputStream(apkFile).use { input ->
                        s.openWrite("base.apk", 0, apkFile.length()).use { out ->
                            input.copyTo(out)
                            s.fsync(out)
                        }
                    }

                    val callbackIntent = Intent(context, InstallResultReceiver::class.java).apply {
                        action = InstallResultReceiver.ACTION_INSTALL_COMMIT
                    }

                    val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                    } else {
                        PendingIntent.FLAG_UPDATE_CURRENT
                    }

                    val pending =
                        PendingIntent.getBroadcast(context, sessionId, callbackIntent, flags)
                    s.commit(pending.intentSender)
                }
            }

            postStatus("Start install…")
            return false
        } catch (e: Exception) {
            Log.e("UPDATER", "Ошибка Session API", e)
            if (sessionId != -1) runCatching { pi.abandonSession(sessionId) }
            postStatus("Ошибка установки: ${e.javaClass.simpleName}")
            return true
        }
    }
}