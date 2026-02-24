package com.fichadorada.cashbox.feature.game.pick.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.game.keno.screens.Mode
import com.fichadorada.cashbox.feature.game.pick.ui.SegmentedHeader
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.http.api.CashierApi
import org.koin.androidx.compose.koinViewModel

enum class BetType(val label: String) {
    EXACT("Exact"),
    FIRST("1st"),
    SECOND("2nd"),
    THIRD("3rd"),
    LOTTERY("Lottery")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickScreen(
    gameId: Int,
    alias: String = "",
    gameName: String,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    val vm: BetViewModel = koinViewModel()
    val gameVm: GameViewModel = koinViewModel()
    val gameState = gameVm.state.value

    val betState = vm.state.collectAsStateWithLifecycle()
    val selected = betState.value.selected

    DefaultGameLayout(
        betsVm = vm,
        printJobs = vm.printJobs,
        gameState = gameState,
        gameId = gameId,
        gameName = gameName,
        onBack = onBack,
        onReceiptsClick = onReceiptsClick,
        onFetchEvents = gameVm::fetchEvents,
        alias = alias,
        onEventsClick = onEventsClick
    ) {
        PickContent(Modifier.fillMaxSize())
    }
}

@Composable
fun PickContent(
    modifier: Modifier = Modifier
) {
    var mode by remember() { mutableStateOf(Mode.GENERAL) }

    Column(modifier) {
        SegmentedHeader(mode, onModeChange = { mode = it })

        AnimatedContent(targetState = mode, label = "bet-mode") { m ->
            when (m) {
                Mode.GENERAL -> PickPicker()
                Mode.ADDITIONAL -> Box() {}
            }
        }
    }
}

@Composable
fun PickPicker(
    modifier: Modifier = Modifier,
    types: Set<BetType> = setOf(
        BetType.EXACT,
        BetType.FIRST,
        BetType.SECOND,
        BetType.THIRD,
        BetType.LOTTERY
    ),
    onConfirm: () -> Unit = {},
    onClear: () -> Unit = {}
) {
    var type by rememberSaveable { mutableStateOf(BetType.EXACT) }

    Column(modifier) {

        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            types.forEach {
                FilterChip(
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    selected = type == it,
                    onClick = { type = it },
                    label = {
                        Box(Modifier.fillMaxWidth()) {
                            Text(
                                it.label,
                                maxLines = 1,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(10) { i ->
                val selected = false

                PickButton(i, selected)
            }
        }

        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun PickButton(n: Int, selected: Boolean = false) {
    Surface(
        onClick = { },
        shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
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
