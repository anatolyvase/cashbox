package com.fichadorada.cashbox.routes

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fichadorada.cashbox.config.Routes
import com.fichadorada.cashbox.feature.events.screens.LastEventsRoute
import com.fichadorada.cashbox.feature.games.screens.HomeRoute
import com.fichadorada.cashbox.feature.receipts.screens.ReceiptsRoute
import com.fichadorada.cashbox.feature.report.screens.GeneralReportRoute
import com.fichadorada.cashbox.feature.settings.screens.SettingsRoute
import com.fichadorada.cashbox.feature.tables.screens.TablesRoute
import com.fichadorada.cashbox.http.serialization.GameType

@Composable
fun AppNav(
    onExit: () -> Unit = {}
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.GAMES,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
    ) {
        composable(Routes.GAMES) {
            HomeRoute(
                onGameClick = { game ->
                    navController.navigate(
                        Routes.game(
                            id = game.id,
                            name = game.name,
                            type = game.gameType,
                            kind = game.gameKind ?: "",
                            fixedBet = game.activeFixedBet,
                        )
                    )
                },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                onReceiptsClick = { navController.navigate(Routes.receiptByGame("all")) },
                onReportClick = { navController.navigate(Routes.REPORT) },
                onTablesClick = { navController.navigate(Routes.TABLES) },
                onExit = onExit
            )
        }

        composable(Routes.SETTINGS) {
            SettingsRoute(onBack = { navController.popBackStack() })
        }

        composable(Routes.REPORT) {
            GeneralReportRoute(onBack = { navController.popBackStack() })
        }

        composable(Routes.TABLES) {
            TablesRoute(onBack = { navController.popBackStack() })
        }

        composable(
            Routes.RECEIPTS,
            arguments = listOf(navArgument("gameName") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameName = backStackEntry.arguments?.getString("gameName")
            ReceiptsRoute(gameName = gameName, onBack = { navController.popBackStack() })
        }

        composable(
            Routes.LAST_EVENTS,
            arguments = listOf(
                navArgument("gameId") { type = NavType.StringType },
                navArgument("gameName") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId").orEmpty()
            val gameName = backStackEntry.arguments?.getString("gameName").orEmpty()

            val specific: Map<String, String> = mapOf("Mi Suerte Mix" to "lotto100v3")
            val name = specific[gameName] ?: gameName

            LastEventsRoute(
                gameId = gameId,
                gameName = name,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.GAME,
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("name") { type = NavType.StringType },
                navArgument("type") { type = NavType.StringType },
                navArgument("kind") { type = NavType.StringType },
                navArgument("fixedBet") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            val name = backStackEntry.arguments?.getString("name").orEmpty()
            val typeName = backStackEntry.arguments?.getString("type").orEmpty()
            val type = runCatching { GameType.valueOf(typeName) }.getOrElse { GameType.UNKNOWN }
            val kind = backStackEntry.arguments?.getString("kind")
            val fixedBet = backStackEntry.arguments?.getString("fixedBet")

            GameRoute(
                gameId = id,
                type = type,
                gameName = name,
                kind = kind,
                fixedBet = fixedBet,
                onBack = { navController.popBackStack() },
                onReceiptsClick = { navController.navigate(Routes.receiptByGame(name)) },
                onEventsClick = { navController.navigate(Routes.events(id.toString(), name)) }
            )
        }
    }
}