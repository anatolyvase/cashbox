package com.fichadorada.cashbox.feature.game.fight.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.presentation.Multipliers
import com.fichadorada.cashbox.feature.game.roulette13.screens.Bet
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import org.koin.androidx.compose.koinViewModel

enum class FightBetType(val key: String) {
    WIN_1("winner1"),
    DRAW("draw"),
    WIN_2("winner2"),

    TIME_OVER("time_over"),
    TIME_UNDER("time_under"),

    SECTOR_1("win-sector_1"),
    SECTOR_2("win-sector_2"),
    SECTOR_3("win-sector_3"),
    SECTOR_4("win-sector_4"),

    WIN_1_TIME_OVER("winner1_time_over"),
    WIN_1_TIME_UNDER("winner1_time_under"),
    WIN_1_SECTOR_1("winner1_sector1"),
    WIN_1_SECTOR_2("winner1_sector2"),
    WIN_1_SECTOR_3("winner1_sector3"),
    WIN_1_SECTOR_4("winner1_sector4"),

    WIN_2_TIME_OVER("winner2_time_over"),
    WIN_2_TIME_UNDER("winner2_time_under"),
    WIN_2_SECTOR_1("winner2_sector1"),
    WIN_2_SECTOR_2("winner2_sector2"),
    WIN_2_SECTOR_3("winner2_sector3"),
    WIN_2_SECTOR_4("winner2_sector4"),
}

@Composable
fun FightBetType.toColors(isSelected: Boolean): Pair<Color, Color> {
    if (isSelected) {
        return Pair(Color(0xFFFFA500), Color.Black)
    }

    return when (this) {
        FightBetType.WIN_1,
        FightBetType.WIN_1_TIME_OVER,
        FightBetType.WIN_1_TIME_UNDER,
        FightBetType.WIN_1_SECTOR_1,
        FightBetType.WIN_1_SECTOR_2,
        FightBetType.WIN_1_SECTOR_3,
        FightBetType.WIN_1_SECTOR_4 -> Pair(Color(0xFFE53935), Color.White)

        FightBetType.WIN_2,
        FightBetType.WIN_2_TIME_OVER,
        FightBetType.WIN_2_TIME_UNDER,
        FightBetType.WIN_2_SECTOR_1,
        FightBetType.WIN_2_SECTOR_2,
        FightBetType.WIN_2_SECTOR_3,
        FightBetType.WIN_2_SECTOR_4 -> Pair(Color(0xFF0288D1), Color.White)

        else -> Pair(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary)
    }
}

private fun Map<String, Double>.m(type: FightBetType, def: Double = 1.0) =
    this[type.key] ?: def

private fun List<String>.p(i: Int, fallback: String) = getOrNull(i) ?: fallback

@Composable
fun FightScreen(
    gameId: Int,
    gameName: String,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    val vm: BetViewModel = koinViewModel()
    val gameVm: GameViewModel = koinViewModel()
    val gameState = gameVm.state.value

    val betState = vm.state.collectAsStateWithLifecycle()

    val nearestEvent = gameState.events.minByOrNull { it.publicId.toInt() }

    LaunchedEffect(nearestEvent) {
        if (nearestEvent != null) {
            vm.updateMultipliers(gameState.multipliers)
        }
    }

    DefaultGameLayout(
        betsVm = vm,
        printJobs = vm.printJobs,
        gameState = gameState,
        gameId = gameId,
        gameName = gameName,
        onBack = onBack,
        onReceiptsClick = onReceiptsClick,
        onFetchEvents = { gameVm.fetchEvents(gameId, Multipliers.FIGHT) },
        alias = "",
        onEventsClick = onEventsClick
    ) {
        FightContent(
            multipliers = gameState.multipliers,
            selected = betState.value.selected.map { it.label },
            players = gameState.players,
            onSelect = {
                vm.toggleSelect(
                    Bet(
                        label = it.key,
                        multiplier = gameState.multipliers.m(it),
                    ), BetMode.Extra
                )
            }
        )
    }
}


@Composable
private fun FightSection(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
fun FightContent(
    multipliers: Map<String, Double> = emptyMap(),
    selected: List<String> = emptyList(),
    players: List<String> = emptyList(),
    onSelect: (FightBetType) -> Unit = {}
) {
    val p1 = players.p(0, "P1")
    val p2 = players.p(1, "P2")

    Column(
        Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FightSection("Result") {
            FightBetRow(
                items = listOf(
                    BetUi(FightBetType.WIN_1, "1 - $p1", 1f),
                    BetUi(FightBetType.DRAW, "X", 0.6f),
                    BetUi(FightBetType.WIN_2, "2 - $p2", 1f),
                ),
                selected = selected,
                multipliers = multipliers,
                onSelect = onSelect
            )
        }

        FightSection("Time") {
            FightBetRow(
                listOf(
                    BetUi(FightBetType.TIME_UNDER, stringResource(R.string.time_under)),
                    BetUi(FightBetType.TIME_OVER, stringResource(R.string.time_over)),
                ),
                selected,
                multipliers,
                onSelect
            )
        }

        FightSection("Sector") {
            FightBetRow(
                listOf(
                    BetUi(FightBetType.SECTOR_1, stringResource(R.string.sector_1)),
                    BetUi(FightBetType.SECTOR_2, stringResource(R.string.sector_2)),
                    BetUi(FightBetType.SECTOR_3, stringResource(R.string.sector_3)),
                    BetUi(FightBetType.SECTOR_4, stringResource(R.string.sector_4)),
                ),
                selected,
                multipliers,
                onSelect
            )
        }

        FightSection("Winner 1 — additional") {
            FightBetRow(
                listOf(
                    BetUi(FightBetType.WIN_1_TIME_UNDER, stringResource(R.string.time_under)),
                    BetUi(FightBetType.WIN_1_TIME_OVER, stringResource(R.string.time_over)),
                ),
                selected,
                multipliers,
                onSelect
            )
            FightBetRow(
                listOf(
                    BetUi(FightBetType.WIN_1_SECTOR_1, stringResource(R.string.sector_1)),
                    BetUi(FightBetType.WIN_1_SECTOR_2, stringResource(R.string.sector_2)),
                    BetUi(FightBetType.WIN_1_SECTOR_3, stringResource(R.string.sector_3)),
                    BetUi(FightBetType.WIN_1_SECTOR_4, stringResource(R.string.sector_4)),
                ),
                selected,
                multipliers,
                onSelect
            )
        }

        FightSection("Winner 2 — additional") {
            FightBetRow(
                listOf(
                    BetUi(FightBetType.WIN_2_TIME_UNDER, stringResource(R.string.time_under)),
                    BetUi(FightBetType.WIN_2_TIME_OVER, stringResource(R.string.time_over)),
                ),
                selected,
                multipliers,
                onSelect
            )
            FightBetRow(
                listOf(
                    BetUi(FightBetType.WIN_2_SECTOR_1, stringResource(R.string.sector_1)),
                    BetUi(FightBetType.WIN_2_SECTOR_2, stringResource(R.string.sector_2)),
                    BetUi(FightBetType.WIN_2_SECTOR_3, stringResource(R.string.sector_3)),
                    BetUi(FightBetType.WIN_2_SECTOR_4, stringResource(R.string.sector_4)),
                ),
                selected,
                multipliers,
                onSelect
            )
        }
    }
}

private data class BetUi(
    val type: FightBetType,
    val text: String,
    val weight: Float = 1f
)

@Composable
private fun FightBetRow(
    items: List<BetUi>,
    selected: List<String> = emptyList(),
    multipliers: Map<String, Double>,
    onSelect: (FightBetType) -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { item ->
            FightBetButton(
                modifier = Modifier.weight(item.weight),
                isSelected = item.type.key in selected,
                type = item.type,
                text = item.text,
                multiplier = multipliers.m(item.type),
                onSelect = onSelect
            )
        }
    }
}

@Composable
fun FightBetButton(
    modifier: Modifier = Modifier,
    type: FightBetType,
    multiplier: Double = 0.0,
    text: String,
    isSelected: Boolean = false,
    onSelect: (type: FightBetType) -> Unit
) {
    val (bg, fg) = type.toColors(isSelected)

    Surface(
        modifier = modifier.height(48.dp),
        contentColor = fg,
        color = bg,
        shadowElevation = 2.dp,
        onClick = { onSelect(type) },
        shape = MaterialTheme.shapes.medium
    ) {
        Box() {
            Box(
                Modifier
                    .align(Alignment.Center)
            ) {
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(
                        fg.copy(alpha = 1f),
                        shape = MaterialTheme.shapes.small.copy(
                            topStart = ZeroCornerSize,
                            bottomEnd = ZeroCornerSize
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    multiplier.toString(),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 8.sp,
                    lineHeight = 4.sp,
                    color = bg,
                )
            }
        }
    }
}

@Preview
@Composable
fun FightContentPreview() {
    CashboxTheme {
        FightContent()
    }
}
