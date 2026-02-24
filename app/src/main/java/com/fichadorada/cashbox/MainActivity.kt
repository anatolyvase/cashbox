package com.fichadorada.cashbox

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.R
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.fichadorada.cashbox.feature.settings.ui.Theme
import com.fichadorada.cashbox.routes.AppNav
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.SettingsStore
import com.fichadorada.cashbox.utils.enableImmersiveMode
import com.fichadorada.cashbox.utils.setAppLocale
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.koin.compose.KoinContext

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setTheme(R.style.Theme_AppCompat_NoActionBar)

        val settings = SettingsStore(this)

        lifecycleScope.launch {
            val savedLang = settings.languageFlow.firstOrNull() ?: "es"
            settings.setLanguage(savedLang)
            setAppLocale(savedLang)


            setContent {
                KoinContext {
                    LaunchedEffect(Unit) { enableImmersiveMode() }
                    AppRoot {
                        AppNav(
                            onExit = {
                                startActivity(Intent(this@MainActivity, AuthActivity::class.java))
                                finish()
                            },
                        )
                    }
                }
            }
        }
    }

    override fun applyOverrideConfiguration(overrideConfiguration: Configuration?) {
        val cfg = Configuration(overrideConfiguration ?: resources.configuration)
        cfg.fontScale = 1f
        super.applyOverrideConfiguration(cfg)
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveMode()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveMode()
    }
}

@Composable
fun AppRoot(
    settingsStore: SettingsStore = SettingsStore(LocalContext.current),
    content: @Composable () -> Unit
) {
    val themeKey by settingsStore.themeFlow.collectAsStateWithLifecycle(initialValue = null)

    if (themeKey == null) {
        Box(Modifier.fillMaxSize())
        return
    }

    val isDark = when (themeKey) {
        Theme.DARK.key -> true
        Theme.LIGHT.key -> false
        else -> isSystemInDarkTheme()
    }

    CashboxTheme(darkTheme = isDark) {
        content()
    }
}
