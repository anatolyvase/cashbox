package com.fichadorada.cashbox.feature.game.lotto100.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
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
fun Lotto100V3Screen(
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

    var values by remember { mutableStateOf(listOf(0, 0, 0)) }
    var showModal by remember { mutableStateOf(false) }
    var modalFor by remember { mutableIntStateOf(0) }

    fun handleSelect(list: List<Int>) {
        val prefix = when (list.size) {
            1 -> "quiniela"
            2 -> "pale"
            3 -> "tripleta"
            else -> return
        }
        val items = list.joinToString("_") { it.toString().padStart(2, '0') }
        val label = "${prefix}_${items}"
        val multiplier = gameState.multipliers[prefix] ?: 0
        val bet = Bet(label, multiplier)
        vm.addToSelected(bet, BetMode.Extra)
    }

    DefaultGameLayout(
        betsVm = vm,
        printJobs = vm.printJobs,
        gameState = gameState,
        gameId = gameId,
        gameName = gameName,
        onBack = onBack,
        onReceiptsClick = onReceiptsClick,
        onFetchEvents = { id ->
            gameVm.fetchEvents(gameId = id, fetchMultiplier = true)
        },
        alias = "l100v3-",
        onEventsClick = onEventsClick
    ) {
        Lotto100V3Content(
            values = values,
            selected = selected,
            onSelect = ::handleSelect,
            onValueChange = { values = it },
            onDisplayClick = {
                modalFor = it
                showModal = true
            }
        )
    }
    Lotto100ScreenDialogHook(
        show = showModal,
        initial = values[modalFor],
        hide = { showModal = false },
        onPicked = { picked ->
            val newValues = values.toMutableList()
            newValues[modalFor] = picked
            values = newValues
            showModal = false
        }
    )
}

private enum class Mode {
    Single, Double, Triple
}

private fun Mode.count(): Int {
    return when (this) {
        Mode.Single -> 1
        Mode.Double -> 2
        Mode.Triple -> 3
    }
}

@Composable
fun Lotto100V3Content(
    values: List<Int>,
    selected: List<BetWithValue> = emptyList(),
    onValueChange: (List<Int>) -> Unit,
    onDisplayClick: (index: Int) -> Unit,
    onSelect: (List<Int>) -> Unit,
) {
    var mode by remember { mutableStateOf(Mode.Triple) }

    val max = 99
    val min = 0

    fun clear() {
        onValueChange(listOf(0, 0, 0))
    }

    fun random() {
        val newValues = values.map { it -> (min..max).random() }
        onValueChange(newValues)
    }

    SegmentedHeader(
        mode = mode,
        singleCount = selected.count { it.label.startsWith("quiniela") },
        doubleCount = selected.count { it.label.startsWith("pale") },
        tripleCount = selected.count { it.label.startsWith("tripleta") },
        onModeChange = { mode = it }
    )

    Column(
        Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            List(size = mode.count(), init = { index -> index }).forEachIndexed { _, index ->
                Lotto100ValueCounter(
                    modifier = Modifier.weight(1f),
                    value = values[index],
                    isCompact = mode.count() == 3,
                    max = max,
                    min = min,
                    onDisplayClick = { onDisplayClick(index) },
                    isSelected = false,
                    onValueChange = { it ->
                        val newValues = values.toMutableList()
                        newValues[index] = it
                        onValueChange(newValues)
                    }
                )
            }
        }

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
                onClick = {
                    onSelect(values.slice(0..mode.count() - 1))
                }
            ) {

                val text = stringResource(R.string.select)
                Text(text)
            }
        }
    }
}

@Composable
private fun SegmentedHeader(
    mode: Mode,
    singleCount: Int,
    doubleCount: Int,
    tripleCount: Int,
    onModeChange: (Mode) -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        SegmentedButton(
            selected = mode == Mode.Single,
            onClick = { onModeChange(Mode.Single) },
            border = SegmentedButtonDefaults.borderStroke(Color.Transparent, 0.dp),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = MaterialTheme.shapes.medium,
            label = {
                Row {
                    Text("Quiniela"); if (singleCount > 0) Spacer(
                    Modifier.width(
                        8.dp
                    )
                ); if (singleCount > 0) Badge {
                    Text(
                        "$singleCount"
                    )
                }
                }
            },
            icon = {}
        )
        Spacer(Modifier.width(8.dp))
        SegmentedButton(
            selected = mode == Mode.Double,
            onClick = { onModeChange(Mode.Double) },
            border = SegmentedButtonDefaults.borderStroke(Color.Transparent, 0.dp),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = MaterialTheme.shapes.medium,
            label = {
                Row {
                    Text("Palé"); if (doubleCount > 0) Spacer(
                    Modifier.width(
                        8.dp
                    )
                ); if (doubleCount > 0) Badge {
                    Text(
                        "$doubleCount"
                    )
                }
                }
            },
            icon = {}
        )
        Spacer(Modifier.width(8.dp))
        SegmentedButton(
            selected = mode == Mode.Triple,
            onClick = { onModeChange(Mode.Triple) },
            border = SegmentedButtonDefaults.borderStroke(Color.Transparent, 0.dp),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = MaterialTheme.shapes.medium,
            label = {
                Row {
                    Text("Tripleta"); if (tripleCount > 0) Spacer(
                    Modifier.width(
                        8.dp
                    )
                ); if (tripleCount > 0) Badge {
                    Text(
                        "$tripleCount"
                    )
                }
                }
            },
            icon = {}
        )
    }
}

@Preview(showBackground = true, device = NEXUS_5)
@Composable
fun Lotto100V3Preview() {
    CashboxTheme {
        Lotto100V3Content(
            values = listOf(0, 0, 0),
            onValueChange = {},
            onSelect = {},
            onDisplayClick = {})
    }
}
