package com.fichadorada.cashbox

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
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

class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isUpdating = mutableStateOf(true)
        val status = mutableStateOf("")
        val progress = mutableFloatStateOf(0f)

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val settings = SettingsStore(this)
        val repo = AuthApi()

        lifecycleScope.launch {
            val savedLang = settings.languageFlow.firstOrNull() ?: "es"
            settings.setLanguage(savedLang)
            setAppLocale(savedLang)

            val vm = SignInViewModel(settings = settings, repo = repo)

            setContent {
                CashboxTheme {
                    SignInScreen(
                        vm = vm,
                        isUpdating = false,
                        status = "",
                        progress = 0f,
                        onSignedIn = {
                            startActivity(Intent(this@AuthActivity, MainActivity::class.java))
                            finish()
                        }
                    )
                }
            }

            isUpdating.value = true
            val ok = update(
                onStatus = { msg ->
                    status.value = msg
                    Log.d("UPDATER", msg)
                },
                onProgress = { msg ->
                    status.value = msg
                    progress.floatValue = 0f
                    Log.d("UPDATER", msg)
                }
            )
            isUpdating.value = false
            status.value = if (ok) "" else "Update failed"
        }
    }

    private suspend fun update(
        onStatus: (String) -> Unit,
        onProgress: (String) -> Unit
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
}