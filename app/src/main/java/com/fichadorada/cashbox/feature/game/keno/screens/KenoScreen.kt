package com.fichadorada.cashbox.feature.game.keno.screens

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.feature.game.keno.ui.SegmentedHeader
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.presentation.Multipliers
import com.fichadorada.cashbox.feature.game.roulette13.screens.Bet
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import org.koin.androidx.compose.koinViewModel

enum class Mode {
    GENERAL,
    ADDITIONAL
}

enum class Additional {
    HALF_1,
    EVENS,
    HALF_2
}

fun Additional.toBetName() = when (this) {
    Additional.EVENS -> "evens"
    Additional.HALF_1 -> "tails"
    Additional.HALF_2 -> "heads"
}

@Composable
fun KenoScreen(
    gameId: Int,
    gameName: String,
    fixedBet: String? = null,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    val vm: BetViewModel = koinViewModel()
    val gameVm: GameViewModel = koinViewModel()
    val gameState = gameVm.state.value

    var selected: Set<Int> by remember { mutableStateOf(emptySet()) }
    val betState = vm.state.collectAsStateWithLifecycle()
    val receiptSelected = betState.value.selected

    LaunchedEffect(fixedBet) { vm.setFixedBet(fixedBet) }

    fun handleConfirm() {
        vm.addToSelected(
            Bet(
                label = "keno${selected.count()}_${
                    selected.joinToString("_")
                }",
                multiplier = gameState.multipliers["keno${selected.count()}"] ?: 1
            ), BetMode.Numbers
        )
        selected = emptySet()
    }

    fun getAdditionalSet(multipliers: Map<String, Double>): Set<Additional> {
        val set = mutableSetOf<Additional>()

        if ((multipliers["tails"] ?: 0.0) > 0.0) {
            set.add(Additional.HALF_1)
        }

        if ((multipliers["evens"] ?: 0.0) > 0.0) {
            set.add(Additional.EVENS)
        }

        if ((multipliers["heads"] ?: 0.0) > 0.0) {
            set.add(Additional.HALF_2)
        }

        return set
    }

    fun handleAdditional(additional: Additional) {
        val betName = additional.toBetName()
        val multiplier = gameState.multipliers[betName] ?: 1.0
        vm.toggleSelect(
            Bet(
                label = betName,
                multiplier = multiplier,
            ),
            BetMode.Extra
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
        onFetchEvents = { gameVm.fetchEvents(gameId, Multipliers.KENO) },
        alias = "",
        onEventsClick = onEventsClick
    ) {
        KenoContent(
            receiptSelected = receiptSelected,
            selected = selected,
            additional = getAdditionalSet(gameState.multipliers),
            onConfirm = ::handleConfirm,
            onClear = { selected = emptySet() },
            onAdditional = ::handleAdditional,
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
    modifier: Modifier = Modifier,
    receiptSelected: List<BetWithValue> = emptyList(),
    selected: Set<Int>,
    additional: Set<Additional>,
    onConfirm: () -> Unit,
    onClear: () -> Unit,
    onToggleNumber: (Int) -> Unit,
    onAdditional: (Additional) -> Unit
) {
    val config = LocalWindowInfo.current.containerSize
    val useThreeGroups = config.height > 1280

    var mode by remember { mutableStateOf(Mode.GENERAL) }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (additional.isNotEmpty()) {
            SegmentedHeader(
                mode = mode,
                onModeChange = { mode = it },
                generalCount = receiptSelected.count { it.mode == BetMode.Numbers },
                additionalCount = receiptSelected.count { it.mode == BetMode.Extra }
            )
        } else {
            Spacer(Modifier.height(40.dp))
        }
        AnimatedContent(
            modifier = Modifier.fillMaxHeight(),
            targetState = mode,
            label = "bet-mode"
        ) { m ->
            when (m) {
                Mode.GENERAL -> KenoPicker(
                    draft = selected,
                    onToggleNumber = onToggleNumber,
                    onConfirm = onConfirm,
                    useThreeGroups = useThreeGroups,
                    onClear = onClear
                )

                Mode.ADDITIONAL -> Column(
                    Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    additional.forEach {
                        val isSelected = it.toBetName() in receiptSelected.map { it.label }

                        ExtraBetItem(
                            isSelected = isSelected,
                            modifier = Modifier.fillMaxWidth(),
                            text = additionalText(it),
                            color = if (it != Additional.EVENS) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                            contentColor = if (it != Additional.EVENS) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                            onSelect = { onAdditional(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun additionalText(type: Additional) =
    when (type) {
        Additional.EVENS -> stringResource(R.string.evens)
        Additional.HALF_1 -> stringResource(R.string.half_1)
        Additional.HALF_2 -> stringResource(R.string.half_2)
    }


@Composable
fun ExtraBetItem(
    modifier: Modifier = Modifier,
    text: String,
    color: Color = MaterialTheme.colorScheme.surface,
    isSelected: Boolean = false,
    onSelect: () -> Unit = {},
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        onClick = onSelect,
        modifier = modifier,
        color = if (isSelected) Color(0xFFFFA500) else color,
        contentColor = if (isSelected) Color.Black else contentColor,
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .height(48.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, style = textStyle, maxLines = 1)
        }
    }
}

@Composable
fun KenoPicker(
    draft: Set<Int>,
    onConfirm: () -> Unit,
    onClear: () -> Unit,
    onToggleNumber: (Int) -> Unit,
    useThreeGroups: Boolean,
    modifier: Modifier = Modifier
) {
    var group by rememberSaveable { mutableIntStateOf(0) }

    val ranges = remember(useThreeGroups) {
        if (useThreeGroups) {
            listOf(1..30, 31..60, 61..80)
        } else {
            listOf(1..20, 21..40, 41..60, 61..80)
        }
    }

    LaunchedEffect(ranges.size) {
        if (group !in ranges.indices) group = 0
    }

    Column(modifier) {

        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ranges.forEachIndexed { g, r ->
                FilterChip(
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    selected = group == g,
                    onClick = { group = g },
                    label = {
                        Box(Modifier.fillMaxWidth()) {
                            Text(
                                "${r.first}–${r.last}",
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                )
            }
        }

        val nums = remember(group, ranges) { ranges[group].toList() }

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(nums.size) { i ->
                val n = nums[i]
                val selected = n in draft

                Surface(
                    onClick = { onToggleNumber(n) },
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected) Color(0xFFFFA500) else MaterialTheme.colorScheme.surface,
                    enabled = selected || draft.size < 10,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface,
                            text = n.toString()
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        KenoFooter(
            selected = draft,
            onClear = onClear,
            onConfirmClick = onConfirm,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KenoFooter(
    selected: Set<Int>,
    onClear: () -> Unit,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .padding(12.dp)
                .padding(top = 0.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedButton(
                onClick = onClear,
                enabled = selected.count() > 0,
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 5.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(stringResource(R.string.clear))
            }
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
            selected = setOf(1),
            additional = emptySet(),
            onToggleNumber = {},
            onConfirm = {},
            onClear = {},
            onAdditional = {}
        )
    }
}