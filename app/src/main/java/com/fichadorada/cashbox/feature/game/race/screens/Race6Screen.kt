package com.fichadorada.cashbox.feature.game.race.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.race.ui.Race6Content
import com.fichadorada.cashbox.feature.game.race.ui.Selection
import com.fichadorada.cashbox.feature.game.roulette13.screens.Bet
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.http.api.CashierApi

@Composable
fun Race6Screen(
    api: CashierApi,
    gameId: Int,
    gameName: String,
    items: Int = 6,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    val vm: BetViewModel = viewModel(factory = BetViewModel.factory(api))
    val gameVm: GameViewModel = viewModel(factory = GameViewModel.factory(api))
    val gameState = gameVm.state.value

    val betState = vm.state.collectAsStateWithLifecycle()

    val nearestEvent = gameState.events.minByOrNull { it.publicId.toInt() }

    LaunchedEffect(nearestEvent) {
        if (nearestEvent != null) {
            vm.fetchRaceBets(nearestEvent.id)
        }
    }

    fun handleConfirm(selection: Selection) {
        var multiplier = 1.0

        betState.value.odds.let { it ->
            val odds = it ?: return@let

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
        onFetchEvents = gameVm::fetchEvents,
        alias = "",
        onEventsClick = onEventsClick
    ) {
        Race6Content(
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