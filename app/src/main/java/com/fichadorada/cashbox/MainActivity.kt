package com.fichadorada.cashbox

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.config.Routes
import com.fichadorada.cashbox.feature.games.ui.HomeRoute
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.feature.game.screens.Roulette13Screen
import com.fichadorada.cashbox.feature.report.screens.GeneralReportRoute

class MainActivity : AppCompatActivity() {
//    override fun attachBaseContext(newBase: Context) {
//        val locale: java.util.Locale? = java.util.Locale(Configuration.lang)
//        val config = android.content.res.Configuration(newBase.resources.configuration)
//        config.setLocale(locale)
//        config.setLayoutDirection(locale)
//
//        val localizedContext = newBase.createConfigurationContext(config)
//        super.attachBaseContext(localizedContext)
//    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val langTag = Configuration.lang
        val locales = LocaleListCompat.forLanguageTags(langTag)
        AppCompatDelegate.setApplicationLocales(locales)

        setTheme(androidx.appcompat.R.style.Theme_AppCompat_NoActionBar)

        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        controller.hide(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars())

        setContent {
            CashboxTheme {
                AppNav(onExit = {
                    startActivity(Intent(this, AuthActivity::class.java))
                    finish()
                })
            }
        }
    }

    override fun onResume() {
        super.onResume()

        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        controller.hide(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars())
    }
}

@Composable
fun AppNav(onExit: () -> Unit = {}) {
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = Routes.GAMES,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it }) + fadeIn()
        },
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
        },
        popEnterTransition = {
            slideInHorizontally(initialOffsetX = { -it }) + fadeIn()
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
        }
    ) {
        composable(Routes.GAMES) {
            HomeRoute(
                api = CashierApi(),
                onGameClick = { game ->
                    nav.navigate(Routes.game(game.id, game.gameType))
                },
                onReportClick = { nav.navigate(Routes.REPORT) },
                onExit = onExit
            )
        }

        composable(Routes.REPORT) {
            GeneralReportRoute(
                api = CashierApi(),
                onBack = { nav.popBackStack() }
            )
        }

        composable(
            Routes.GAME,
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("type") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments!!.getInt("id")
            val typeName = backStackEntry.arguments!!.getString("type") ?: "UNKNOWN"
            val type =
                runCatching { Game.GameType.valueOf(typeName) }.getOrElse { Game.GameType.UNKNOWN }

            GameRoute(
                gameId = id,
                type = type,
                onBack = { nav.popBackStack() }
            )
        }
    }
}

@Composable
fun GameRoute(
    gameId: Int,
    type: Game.GameType,
    onBack: () -> Unit
) {
    val api = CashierApi()

    when (type) {
        Game.GameType.ROULETTE13 -> Roulette13Screen(api = api, gameId = gameId, onBack = onBack)

        else -> UnsupportedGameScreen(type = type, onBack = onBack)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnsupportedGameScreen(type: Game.GameType, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Game not supported") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(android.R.drawable.ic_menu_close_clear_cancel),
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Type: ${type.name}")
            Text("Экран в разработке")
        }
    }
}