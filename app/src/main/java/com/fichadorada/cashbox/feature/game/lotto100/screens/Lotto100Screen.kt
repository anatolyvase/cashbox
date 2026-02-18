package com.fichadorada.cashbox.feature.game.lotto100.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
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
import com.fichadorada.cashbox.utils.MoneyFormatter

@Composable
fun Lotto100Screen(
    api: CashierApi,
    gameId: Int,
    alias: String = "lotto100_",
    multiplier: Int = 80,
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

    LaunchedEffect(betState.value.isLoading) {
        if (!betState.value.isLoading) {
            vm.setAmount(0.0, false)
        }
    }

    val totalValue = remember(selected) { selected.sumOf { it.value } }

    val config = LocalWindowInfo.current.containerSize
    val isRowCounter = config.height <= 1280

    DefaultGameLayout(
        betsVm = vm,
        printJobs = vm.printJobs,
        hideDivideOption = true,
        gameState = gameState,
        gameId = gameId,
        gameName = gameName,
        onBack = onBack,
        onReceiptsClick = onReceiptsClick,
        onFetchEvents = gameVm::fetchEvents,
        alias = alias,
        onEventsClick = onEventsClick
    ) {
        Lotto100Content(
            value = value,
            isRowCounter = isRowCounter,
            betAmount = betState.value.amount,
            onAmountReset = { vm.setAmount(0.0, false) },
            onAmountChange = { vm.setAmount(betState.value.amount.toDouble() + it) },
            totalAmount = totalValue,
            selected = selected.map { it.label },
            onSelect = {
                val label = it.toString().padStart(2, '0')
                val bet = Bet(label, multiplier)
                vm.addToSelected(bet, BetMode.Numbers)
            },
            billButtons = betState.value.info.getButtons(),
            onValueChange = { value = it },
            onDisplayClick = { showModal = true },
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
    isRowCounter: Boolean = false,
    betAmount: Number = 0,
    totalAmount: Number = 0,
    onAmountReset: () -> Unit = {},
    selected: List<String>,
    onAmountChange: (Double) -> Unit = {},
    onValueChange: (Int) -> Unit,
    billButtons: List<String> = emptyList(),
    onDisplayClick: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val max = 99
    val min = 0

    fun clear() = onValueChange(0)
    fun random() = onValueChange((min..max).random())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        BetCard(
            betAmount = betAmount.toDouble(),
            totalAmount = totalAmount.toDouble(),
            selected = selected,
            onAmountReset = onAmountReset
        )

        Spacer(Modifier.height(8.dp))

        ElevatedCard(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Lotto100ValueCounter(
                    value = value,
                    isRow = isRowCounter,
                    max = max,
                    min = min,
                    onDisplayClick = onDisplayClick,
                    isSelected = false,
                    onValueChange = onValueChange
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalButton(
                        onClick = ::clear,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) { Text(stringResource(R.string.clear)) }

                    FilledTonalButton(
                        onClick = ::random,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) { Text(stringResource(R.string.random)) }
                }

                Button(
                    enabled = betAmount.toDouble() > 0,
                    onClick = { onSelect(value) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Text(stringResource(R.string.select))
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ===== Bottom: Quick amounts (2 rows max) =====
        if (billButtons.isNotEmpty()) {
            ElevatedCard(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.height(40.dp * 2 + 6.dp) // ровно 2 ряда + spacing
                    ) {
                        items(billButtons) { txt ->
                            FilledTonalButton(
                                onClick = { onAmountChange(txt.toDouble()) },
                                modifier = Modifier.height(40.dp),
                                shape = MaterialTheme.shapes.medium,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Text(txt)
                            }
                        }
                    }
                }
            }
        } else {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Preview(showBackground = true, device = NEXUS_5)
@Composable
fun Lotto100Preview() {
    CashboxTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Lotto100Content(
                value = 0,
                onValueChange = {},
                onSelect = {},
                onDisplayClick = {},
                selected = listOf("00", "01"),
                billButtons = listOf("0.5", "200", "1000", "3000", "5000", "101100")
            )
        }
    }
}

@Composable
fun BetCard(
    betAmount: Double,
    totalAmount: Double,
    selected: List<String>,
    onAmountReset: () -> Unit,
) {
    val betOk = betAmount > 0.0

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // ===== header: labels + values + clear =====
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.bet).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (betOk) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.error.copy(alpha = 0.75f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = MoneyFormatter.formatCurrencyFull(betAmount),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (betOk) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.weight(1f))
                        if (betOk) {
                            IconButton(
                                colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                onClick = onAmountReset, modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.total_bet_value).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = MoneyFormatter.formatCurrencyFull(totalAmount),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (selected.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.height(24.dp)
                ) {
                    items(selected) { s ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = s,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.empty_bets),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.height(24.dp)
                )
            }
        }
    }
}
