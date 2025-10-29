package com.fichadorada.cashbox.feature.game.lotto100.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.game.lotto100.ui.Lotto100ScreenDialogHook
import com.fichadorada.cashbox.feature.game.lotto100.ui.Lotto100ValueCounter
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.roulette13.screens.Bet
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.ui.theme.CashboxTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Lotto100Screen(
    api: CashierApi,
    gameId: Int,
    gameName: String,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    val vm: BetViewModel = viewModel(factory = BetViewModel.factory(api))
    val gameVm: GameViewModel = viewModel(factory = GameViewModel.factory(api))
    val gameState = gameVm.state.value

    val betState = vm.state.collectAsStateWithLifecycle()
    val selected = betState.value.selected

    var value by remember { mutableIntStateOf(0) }
    var showModal by remember { mutableStateOf(false) }

    DefaultGameLayout(
        betsVm = vm,
        printJobs = vm.printJobs,
        gameState = gameState,
        gameId = gameId,
        gameName = gameName,
        onBack = onBack,
        onReceiptsClick = onReceiptsClick,
        onFetchEvents = gameVm::fetchEvents,
        alias = "lotto100_",
        onEventsClick = onEventsClick
    ) {
        Lotto100Content(
            value = value,
            selected = selected.map { it.label.toInt() },
            onSelect = {
                val label = it.toString().padStart(2, '0')
                val bet = Bet(label, 80)
                vm.addToSelected(bet, BetMode.Numbers)
            },
            onValueChange = { value = it },
            onDisplayClick = { showModal = true }
        )
    }
    Lotto100ScreenDialogHook(
        show = showModal,
        initial = value,
        hide = { showModal = false },
        onPicked = { picked ->
            value = picked
            showModal = false
        }
    )
}

@Composable
fun Lotto100Content(
    value: Int,
    selected: List<Int> = emptyList(),
    onValueChange: (Int) -> Unit,
    onDisplayClick: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val max = 99
    val min = 0

    fun clear() {
        onValueChange(0)
    }

    fun random() {
        val newValue = (min..max).random()
        onValueChange(newValue)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Lotto100ValueCounter(
            value = value,
            max = max,
            min = min,
            onDisplayClick = onDisplayClick,
            isSelected = false,
            onValueChange = onValueChange
        )
        Spacer(Modifier.height(32.dp))
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    onClick = { clear() }
                ) {
                    Text(stringResource(R.string.clear))
                }
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    onClick = { random() }
                ) {
                    Text(stringResource(R.string.random))
                }
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ),
                shape = MaterialTheme.shapes.medium,
                onClick = { onSelect(value) }) {

                val text = stringResource(R.string.select)
                Text(text)
            }
        }
    }
}

@Preview(showBackground = true, device = NEXUS_5)
@Composable
fun Lotto100Preview() {
    CashboxTheme {
        Lotto100Content(value = 0, onValueChange = {}, onSelect = {}, onDisplayClick = {})
    }
}
