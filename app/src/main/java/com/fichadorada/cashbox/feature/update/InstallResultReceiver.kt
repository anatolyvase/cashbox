package com.fichadorada.cashbox.feature.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.util.Log
import android.widget.Toast
import androidx.core.content.IntentCompat

class InstallResultReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_INSTALL_COMMIT) return

        val status =
            intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)

        Log.d("UPDATER", "Processing status=$status msg=$msg extras=${intent.extras}")

        when (status) {
            PackageInstaller.STATUS_SUCCESS -> {
                InstallUiState.set(context, InstallUiState.State.SUCCESS, "Update installed")
                val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    context.startActivity(launch)
                }
                android.os.Process.killProcess(android.os.Process.myPid())
            }

            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                InstallUiState.set(
                    context,
                    InstallUiState.State.PENDING_USER_ACTION,
                    "Please, confirm installation"
                )

                val confirmIntent = intent.getParcelableExtra(Intent.EXTRA_INTENT) as? Intent
                if (confirmIntent != null) {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(confirmIntent)

                    InstallUiState.set(
                        context,
                        InstallUiState.State.INSTALLING,
                        "Installing update…"
                    )
                } else {
                    InstallUiState.set(
                        context,
                        InstallUiState.State.FAILED,
                        "ERROR: confirmIntent empty"
                    )
                    Log.e("UPDATER", "PENDING, but EXTRA_INTENT is null")
                }
            }

            else -> {
                InstallUiState.set(
                    context,
                    InstallUiState.State.FAILED,
                    msg ?: "Ошибка установки ($status)"
                )
                Log.e("UPDATER", "Install failed status=$status msg=$msg")
            }
        }
    }

    companion object {
        const val ACTION_INSTALL_COMMIT = "com.fichadorada.cashbox.INSTALL_COMMIT"
        const val EXTRA_SESSION_ID = "session_id"
    }
}