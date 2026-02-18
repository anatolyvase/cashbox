package com.fichadorada.cashbox.feature.game.roulette.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.roulette13.screens.Bet
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.roulette13.ui.ResponsiveRouletteContent
import com.fichadorada.cashbox.feature.game.roulette13.ui.Skin
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.ui.theme.CashboxTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouletteScreen(
    api: CashierApi,
    gameId: Int,
    skin: Skin = Skin.DEFAULT,
    gameName: String,
    onBack: () -> Unit,
    isDoubleZero: Boolean,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    var mode by remember { mutableStateOf(BetMode.Numbers) }
    val vm: BetViewModel = viewModel(factory = BetViewModel.factory(api))
    val gameVm: GameViewModel = viewModel(factory = GameViewModel.factory(api))
    val state by vm.state.collectAsStateWithLifecycle()
    val gameState = gameVm.state.value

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
        val selectedNumbers =
            state.selected.filter { it.mode === BetMode.Numbers }
                .map { it -> it.label }
                .toSet()
        val selectedExtra =
            state.selected.filter { it.mode === BetMode.Extra }.map { it -> it.label }
                .toSet()

        ResponsiveRouletteContent(
            isDoubleZero = isDoubleZero,
            items = 36,
            skin = skin,
            mode = mode,
            selectedNumbers = selectedNumbers,
            onToggleNumber = { n ->
                val bet = Bet(n, 36)
                vm.toggleSelect(bet, BetMode.Numbers)
            },
            selectedExtra = selectedExtra,
            onToggleExtra = { tag ->
                val bet = Bet(tag, 2)
                vm.toggleSelect(bet, BetMode.Extra)
            },
            onModeChange = { mode = it }
        )

    }
}

@Preview(showBackground = true, device = Devices.DEFAULT)
@Composable
private fun Roulette13Preview() {
    CashboxTheme {
        RouletteScreen(
            api = CashierApi(),
            gameId = 119,
            gameName = "Minimalitos",
            isDoubleZero = true,
            onBack = {},
        )
    }
}