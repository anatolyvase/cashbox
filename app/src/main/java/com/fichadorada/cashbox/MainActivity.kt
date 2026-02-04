package com.fichadorada.cashbox

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fichadorada.cashbox.config.Routes
import com.fichadorada.cashbox.feature.events.screens.LastEventsRoute
import com.fichadorada.cashbox.feature.game.keno.screens.KenoScreen
import com.fichadorada.cashbox.feature.game.lotto100.screens.Lotto100Screen
import com.fichadorada.cashbox.feature.game.lotto100.screens.Lotto100V3Screen
import com.fichadorada.cashbox.feature.game.race.screens.Race6Screen
import com.fichadorada.cashbox.feature.game.roulette.screens.RouletteScreen
import com.fichadorada.cashbox.feature.game.roulette13.screens.Roulette13Screen
import com.fichadorada.cashbox.feature.games.ui.HomeRoute
import com.fichadorada.cashbox.feature.receipts.screens.ReceiptsRoute
import com.fichadorada.cashbox.feature.report.screens.GeneralReportRoute
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.http.serialization.GameType
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.enableImmersiveMode

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(navigationBarStyle = SystemBarStyle.auto(0, 0))
        super.onCreate(savedInstanceState)

        setTheme(androidx.appcompat.R.style.Theme_AppCompat_NoActionBar)

        setContent {
            LaunchedEffect(Unit) { enableImmersiveMode() }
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
        enableImmersiveMode()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveMode()
    }
}

@Composable
fun AppNav(onExit: () -> Unit = {}) {
    val nav = rememberNavController()
    val api = CashierApi()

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
                api = api,
                onGameClick = { game ->
                    nav.navigate(
                        Routes.game(
                            id = game.id,
                            name = game.name,
                            type = game.gameType,
                            kind = game.gameKind ?: "",
                        )
                    )
                },
                onReceiptsClick = { nav.navigate(Routes.receiptByGame("all")) },
                onReportClick = { nav.navigate(Routes.REPORT) },
                onExit = onExit
            )
        }

        composable(Routes.REPORT) {
            GeneralReportRoute(
                api = api,
                onBack = { nav.popBackStack() }
            )
        }

        composable(
            Routes.RECEIPTS,
            arguments = listOf(navArgument("gameName") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameName = backStackEntry.arguments!!.getString("gameName")

            ReceiptsRoute(api = api, gameName, onBack = {
                nav.popBackStack()
            })
        }

        composable(
            Routes.LAST_EVENTS,
            arguments = listOf(
                navArgument("gameId") { type = NavType.StringType },
                navArgument("gameName") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments!!.getString("gameId")!!
            val gameName = backStackEntry.arguments!!.getString("gameName")!!

            val specific: Map<String, String> = mapOf(
                "Mi Suerte Mix" to "lotto100v3"
            )

            val name = if (specific[gameName] != null) "lotto100v3" else gameName

            LastEventsRoute(
                api = api,
                gameId = gameId,
                gameName = name,
                onBack = { nav.popBackStack() }
            )

        }

        composable(
            Routes.GAME,
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("name") { type = NavType.StringType },
                navArgument("type") { type = NavType.StringType },
                navArgument("kind") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments!!.getInt("id")
            val name = backStackEntry.arguments!!.getString("name") ?: "UNKNOWN"
            val typeName = backStackEntry.arguments!!.getString("type") ?: "UNKNOWN"
            val type =
                runCatching { GameType.valueOf(typeName) }.getOrElse { GameType.UNKNOWN }
            val kind = backStackEntry.arguments!!.getString("kind")

            GameRoute(
                gameId = id,
                type = type,
                gameName = name,
                kind = kind,
                onBack = { nav.popBackStack() },
                onReceiptsClick = { nav.navigate(Routes.receiptByGame(name)) },
                onEventsClick = { nav.navigate(Routes.events(id.toString(), name)) }
            )
        }
    }
}

@Composable
fun GameRoute(
    gameId: Int,
    gameName: String,
    kind: String? = null,
    type: GameType,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    val api = CashierApi()
    val isDoubleZero = kind == "withtwozeros"

    when (type) {
        GameType.ROULETTE13 -> Roulette13Screen(
            api = api,
            gameId = gameId,
            gameName = gameName,
            isDoubleZero = isDoubleZero,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.LOTTO100 -> Lotto100Screen(
            api = api,
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.LOTTO100V3 -> Lotto100V3Screen(
            api = api,
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.ROULETTE -> RouletteScreen(
            api = api,
            gameId = gameId,
            gameName = gameName,
            isDoubleZero = isDoubleZero,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.RACE6 -> Race6Screen(
            api = api,
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.RACE8 -> Race6Screen(
            api = api,
            gameId = gameId,
            items = 8,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.RACE7 -> Race6Screen(
            api = api,
            gameId = gameId,
            items = 7,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.KENO -> KenoScreen(
            api = api,
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )


        else -> UnsupportedGameScreen(type = type, onBack = onBack)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnsupportedGameScreen(type: GameType, onBack: () -> Unit) {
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