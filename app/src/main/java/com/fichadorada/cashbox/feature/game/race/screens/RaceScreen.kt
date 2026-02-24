package com.fichadorada.cashbox.feature.game.race.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.presentation.Multipliers
import com.fichadorada.cashbox.feature.game.race.ui.RaceContent
import com.fichadorada.cashbox.feature.game.race.ui.Selection
import com.fichadorada.cashbox.feature.game.roulette13.screens.Bet
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.getExactaOdd
import com.fichadorada.cashbox.http.serialization.getTrifectaOdd
import com.fichadorada.cashbox.http.serialization.getWinOdd
import org.koin.androidx.compose.koinViewModel

@Composable
fun RaceScreen(
    gameId: Int,
    gameName: String,
    items: Int = 6,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    val vm: BetViewModel = koinViewModel()
    val gameVm: GameViewModel = koinViewModel()
    val gameState = gameVm.state.value

    fun handleConfirm(selection: Selection) {
        var multiplier = 1.0

        val odds = gameState.multipliers

        if (selection.isSolo()) {
            val p1 = selection.first ?: return
            val odd = odds.getWinOdd(p1)
            multiplier = odd ?: 1.0
        }

        if (selection.isExacta()) {
            val p1 = selection.first ?: return
            val p2 = selection.second ?: return
            val odd = odds.getExactaOdd(p1, p2)
            multiplier = odd ?: 1.0
        }

        if (selection.isTrifecta()) {
            val p1 = selection.first ?: return;
            val p2 = selection.second ?: return;
            val p3 = selection.third ?: return;

            val odd = odds.getTrifectaOdd(p1, p2, p3)

            multiplier = odd ?: 1.0
        }

        vm.addToSelected(
            Bet(
                label = selection.toPretty(),
                multiplier = multiplier
            ), BetMode.Extra
        )
    }

    DefaultGameLayout(
        betsVm = vm,
        printJobs = vm.printJobs,
        gameState = gameState,
        gameId = gameId,
        gameName = gameName,
        onBack = onBack,
        onReceiptsClick = onReceiptsClick,
        onFetchEvents = { id -> gameVm.fetchEvents(id, Multipliers.RACE) },
        alias = "",
        onEventsClick = onEventsClick
    ) {
        RaceContent(
            items = items,
            onConfirm = ::handleConfirm,
            onCombine = { list ->
                for (selection in list) {
                    handleConfirm(selection)
                }
            }
        )
    }
}