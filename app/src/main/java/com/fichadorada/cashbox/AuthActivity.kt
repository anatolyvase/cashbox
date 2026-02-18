package com.fichadorada.cashbox

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.fichadorada.cashbox.feature.auth.presentation.SignInViewModel
import com.fichadorada.cashbox.feature.auth.ui.SignInScreen
import com.fichadorada.cashbox.feature.update.Updater
import com.fichadorada.cashbox.http.api.AuthApi
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.SettingsStore
import com.fichadorada.cashbox.utils.setAppLocale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fichadorada.cashbox.feature.settings.ui.Theme

class AuthActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.S)
    private val bluetoothPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            val connectGranted = result[Manifest.permission.BLUETOOTH_CONNECT] == true
            val scanGranted = result[Manifest.permission.BLUETOOTH_SCAN] == true

            if (!connectGranted || !scanGranted) {
                // показать объяснение или отключить функцию
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestBluetoothPermissionIfNeeded()

        val isUpdating = mutableStateOf(true)
        val status = mutableStateOf("")
        val installing = mutableStateOf(false)
        val progress = mutableFloatStateOf(0f)

        val installText = mutableStateOf("")

        val installIndeterminate = mutableStateOf(false)

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val settings = SettingsStore(this)
        val repo = AuthApi()

        lifecycleScope.launch {
            val savedLang = settings.languageFlow.firstOrNull() ?: "es"
            settings.setLanguage(savedLang)
            setAppLocale(savedLang)
            var themeKey = settings.themeFlow.firstOrNull()

            if (themeKey == null) {
                settings.ensureDefaultTheme()
                themeKey = settings.getDefault().key
            }


            val vm = SignInViewModel(settings = settings, repo = repo)

            setContent {
                val isDark = when (themeKey) {
                    Theme.DARK.key -> true
                    Theme.LIGHT.key -> false
                    else -> isSystemInDarkTheme()
                }

                CashboxTheme(darkTheme = isDark) {
                    CompositionLocalProvider(
                        LocalDensity provides Density(
                            LocalDensity.current.density,
                            1f
                        )
                    ) {
                        SignInScreen(
                            vm = vm,
                            isUpdating = isUpdating.value || installing.value,
                            status = when {
                                installing.value -> installText.value
                                else -> status.value
                            },
                            installing = installing.value,
                            progress = if (installing.value) {
                                0f
                            } else progress.floatValue,
                            onSignedIn = {
                                startActivity(Intent(this@AuthActivity, MainActivity::class.java))
                                finish()
                            }
                        )
                    }
                }
            }

            lifecycleScope.launch {
                repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                    combine(
                        com.fichadorada.cashbox.feature.update.InstallUiState.state,
                        com.fichadorada.cashbox.feature.update.InstallUiState.message
                    ) { st, msg -> st to (msg ?: "") }
                        .distinctUntilChanged()
                        .collect { (st, msg) ->
                            when (st) {
                                com.fichadorada.cashbox.feature.update.InstallUiState.State.PENDING_USER_ACTION -> {
                                    installing.value = true
                                    installIndeterminate.value = true
                                    installText.value = msg
                                }

                                com.fichadorada.cashbox.feature.update.InstallUiState.State.INSTALLING -> {
                                    installing.value = true
                                    installIndeterminate.value = true
                                    installText.value = msg
                                }

                                com.fichadorada.cashbox.feature.update.InstallUiState.State.SUCCESS -> {
                                    installing.value = true
                                    installIndeterminate.value = true
                                    installText.value = msg
                                }

                                com.fichadorada.cashbox.feature.update.InstallUiState.State.FAILED -> {
                                    installing.value = false
                                    installIndeterminate.value = false
                                    status.value = msg
                                }

                                com.fichadorada.cashbox.feature.update.InstallUiState.State.IDLE -> {
                                    installing.value = false
                                    installIndeterminate.value = false
                                }
                            }
                        }
                }
            }

            isUpdating.value = true
            val ok = update(
                onStatus = { msg ->
                    status.value = msg
                    Log.d("UPDATER", msg)
                },
                onProgress = { p -> progress.floatValue = p }
            )
            isUpdating.value = false
            status.value = if (ok) "" else "Update failed"
        }
    }

    private suspend fun update(
        onStatus: (String) -> Unit,
        onProgress: (Float) -> Unit
    ): Boolean = try {
        withContext(Dispatchers.IO) {
            Updater.checkAndUpdate(
                context = this@AuthActivity,
                onStatus = onStatus,
                onProgress = onProgress
            )
        }
    } catch (t: Throwable) {
        Log.e("UPDATER", "Startup failed", t)
        false
    }

    private fun requestBluetoothPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

        val connectGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED

        val scanGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.BLUETOOTH_SCAN
        ) == PackageManager.PERMISSION_GRANTED

        if (!connectGranted || !scanGranted) {
            bluetoothPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN
                )
            )
        }
    }
}
