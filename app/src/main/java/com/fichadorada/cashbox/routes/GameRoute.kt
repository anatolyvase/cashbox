package com.fichadorada.cashbox.routes

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import com.fichadorada.cashbox.feature.game.fight.screens.FightScreen
import com.fichadorada.cashbox.feature.game.keno.screens.KenoScreen
import com.fichadorada.cashbox.feature.game.lotto100.screens.Lotto100Screen
import com.fichadorada.cashbox.feature.game.lotto100.screens.Lotto100V3Screen
import com.fichadorada.cashbox.feature.game.lucky.screens.Lucky6Screen
import com.fichadorada.cashbox.feature.game.pick.screens.PickScreen
import com.fichadorada.cashbox.feature.game.race.screens.RaceScreen
import com.fichadorada.cashbox.feature.game.roulette.screens.RouletteScreen
import com.fichadorada.cashbox.feature.game.roulette13.screens.Roulette13Screen
import com.fichadorada.cashbox.feature.game.roulette13.ui.Skin
import com.fichadorada.cashbox.http.serialization.GameType

@Composable
fun GameRoute(
    gameId: Int,
    gameName: String,
    kind: String? = null,
    fixedBet: String? = null,
    type: GameType,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    val isDoubleZero = kind == "withtwozeros"

    when (type) {
        GameType.ROULETTE13 -> Roulette13Screen(
            gameId = gameId,
            gameName = gameName,
            isDoubleZero = isDoubleZero,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.LOTTO100 -> Lotto100Screen(
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.LOTOX -> Lotto100Screen(
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            multiplier = 50,
            alias = "lotto-x-c5_",
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.LOTTO100V3 -> Lotto100V3Screen(
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.ROULETTE -> RouletteScreen(
            gameId = gameId,
            gameName = gameName,
            skin = if (gameName.contains(
                    "animalitos",
                    ignoreCase = true
                )
            ) Skin.ANIMALITOS else Skin.DEFAULT,
            isDoubleZero = isDoubleZero,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.RACE6 -> RaceScreen(
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.RACE8 -> RaceScreen(
            gameId = gameId,
            items = 8,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.RACE7 -> RaceScreen(
            gameId = gameId,
            items = 7,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.KENO -> KenoScreen(
            gameId = gameId,
            gameName = gameName,
            fixedBet = fixedBet,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.FIGHT -> FightScreen(
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.PICK -> PickScreen(
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        GameType.LUCKY6 -> Lucky6Screen(
            gameId = gameId,
            gameName = gameName,
            onBack = onBack,
            onReceiptsClick = onReceiptsClick,
            onEventsClick = onEventsClick
        )

        else -> Box() {}
    }
}