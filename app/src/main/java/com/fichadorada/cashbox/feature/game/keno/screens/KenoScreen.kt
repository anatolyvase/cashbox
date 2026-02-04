package com.fichadorada.cashbox.feature.game.keno.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.game.keno.ui.SegmentedHeader
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.race.ui.Selection
import com.fichadorada.cashbox.feature.game.roulette13.screens.Bet
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import kotlin.collections.emptySet
import kotlin.collections.mutableSetOf

enum class Mode {
    GENERAL,
    ADDITIONAL
}

@Composable
fun KenoScreen(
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

    val betState by vm.state.collectAsStateWithLifecycle()
    var selected: Set<Int> by remember { mutableStateOf(emptySet()) }

    fun handleConfirm() {
        vm.addToSelected(
            Bet(
                label = selected.joinToString(";"),
                multiplier = 1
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
        KenoContent(
            selected = selected,
            onConfirm = ::handleConfirm,
            onToggleNumber = { n ->
                val new = selected.toMutableList()

                val exists = new.find { it -> it == n }

                if (exists !== null) {
                    new.remove(n)
                } else {
                    new.add(n)
                }
                selected = new.toSet()
            },
        )
    }
}

@Composable
private fun KenoContent(
    selected: Set<Int>,
    onConfirm: () -> Unit,
    onToggleNumber: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        SegmentedHeader(mode = Mode.GENERAL, onModeChange = {})
        KenoPicker(draft = selected, onToggleNumber = onToggleNumber, onConfirm = onConfirm)
    }
}

@Composable
fun KenoPicker(
    draft: Set<Int>,
    onConfirm: () -> Unit,
    onToggleNumber: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var group by rememberSaveable { mutableIntStateOf(0) }

    var randomQty by remember { mutableIntStateOf(1) }

    Column(modifier) {

        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (g in (0..3)) {
                val start = g * 20 + 1
                val end = start + 19

                FilterChip(
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    selected = group == g,
                    onClick = { group = g },
                    label = {
                        Box(Modifier.weight(1f)) {
                            Text("$start–$end", modifier = Modifier.align(Alignment.Center))
                        }
                    }
                )
            }
        }

        val start = group * 20 + 1
        val nums: List<Int> = (start..start + 19).toList()

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(nums.size) { i ->
                val n: Int = nums[i]
                val selected = n in draft

                Surface(
                    onClick = { onToggleNumber(n) },
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                    enabled = selected || draft.size < 10,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.titleMedium,
                            text = n.toString()
                        )
                    }
                }
            }
        }
        KenoFooter(
            selected = draft,
            onConfirmClick = onConfirm,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KenoFooter(
    selected: Set<Int>,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Button(
                onClick = onConfirmClick,
                enabled = selected.count() > 0,
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 5.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(stringResource(R.string.confirm))
            }
        }
    }
}

@Preview(device = NEXUS_5)
@Composable
fun KenoContentPreview() {
    CashboxTheme {
        KenoContent(
            selected = emptySet(),
            onToggleNumber = {},
            onConfirm = {})
    }
}