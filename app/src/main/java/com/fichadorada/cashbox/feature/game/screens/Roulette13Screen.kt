package com.fichadorada.cashbox.feature.game.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.betting.screens.PlaceBetModal
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.ui.GameBottomBar
import com.fichadorada.cashbox.feature.game.ui.ResponsiveRouletteContent
import com.fichadorada.cashbox.feature.games.ui.GameTopBar
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.ui.LargeCenterAction
import com.fichadorada.cashbox.ui.theme.CashboxTheme

enum class BetMode { Numbers, Extra }
data class Bet(val label: String, val multiplier: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Roulette13Screen(
    api: CashierApi,
    gameId: Int,
    onBack: () -> Unit
) {
    var sheet by remember { mutableStateOf(false) }

    var isFirstFetch by remember { mutableStateOf(true) }
    val vm: BetViewModel = viewModel(factory = BetViewModel.factory(api))
    val gameVm: GameViewModel = viewModel(factory = GameViewModel.factory(api))

    LaunchedEffect(gameId) {
        gameVm.fetchEvents(gameId)
        isFirstFetch = false
    }

    val gameState by gameVm.state
    val state by vm.state.collectAsStateWithLifecycle()

    var mode by remember { mutableStateOf(BetMode.Numbers) }

    fun toggleBetVariant() {
        mode = if (mode == BetMode.Numbers)
            BetMode.Extra else BetMode.Numbers
    }

    val isLoading = gameState.isLoading
    val nearestEvent = gameState.events.minByOrNull { it.publicId.toInt() }

    if ((isFirstFetch && isLoading) || nearestEvent == null) {
        LoadingScreen(onBack = onBack)
        return
    }

    val eventStartAt = remember(nearestEvent) { System.currentTimeMillis() + nearestEvent.timeTo * 1000 }

    Box(Modifier.fillMaxSize()) {
        if (state.isClosed || isLoading) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .zIndex(1f)
                    .clickable(
                        enabled = true,
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Bets Closed",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Please wait for the next round...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface.copy(0.8f)
                                )
                            )
                        }
                    }
                }
            }
        }
        Scaffold(
            topBar = {
                GameTopBar(
                    onBack = onBack,
                    onTimerEnd = {
                        gameVm.fetchEvents(gameId)
                        vm.setClosed(false)
                    },
                    onCloseBets = {
                        vm.setClosed(true)
                    },
                    nextRoundId = "#${nearestEvent.publicId}",
                    scheduledAtEpochMillis = eventStartAt,
                    title = "Minimalitos"
                )
            },
            floatingActionButton = {
                Box(modifier = Modifier.offset(y = 80.dp)) {
                    BadgedBox(
                        badge = {
                            val count = state.selected.size
                            if (count > 0) Badge(
                                modifier = Modifier
                                    .size(24.dp)
                                    .offset(x = (-14).dp, y = 2.dp)
                            ) { Text(count.toString()) }
                        }
                    ) {
                        LargeCenterAction(
                            icon = Icons.Outlined.Add,
                            onClick = { sheet = true },
                        )
                    }
                }
            },
            floatingActionButtonPosition = FabPosition.Center,
            bottomBar = {
                Box(Modifier.fillMaxWidth()) {
                    GameBottomBar(
                        onVariantClick = ::toggleBetVariant,
                        onResults = {},
                    )
                }
            }

        ) { inner ->
            Box(
                Modifier
                    .fillMaxSize()
            ) {
                val selectedNumbers =
                    state.selected.filter { it.mode === BetMode.Numbers }.map { it -> it.label.toInt() }
                        .toSet()
                val selectedExtra =
                    state.selected.filter { it.mode === BetMode.Extra }.map { it -> it.label }
                        .toSet()

                ResponsiveRouletteContent(
                    modifier = Modifier.padding(inner),
                    mode = mode,
                    selectedNumbers = selectedNumbers,
                    onToggleNumber = { n ->
                        val bet = Bet(n.toString(), 12)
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
            if (sheet) {
                PlaceBetModal(
                    vm = vm,
                    eventStartAt = eventStartAt,
                    tir = nearestEvent.publicId,
                    privateTir = nearestEvent.id,
                    gameId = gameId,
                    close = { sheet = false }
                )
            }
        }
    }
}

@Preview(showBackground = true, device = Devices.DEFAULT)
@Composable
private fun Roulette13Preview() {
    CashboxTheme {
        Roulette13Screen(api = CashierApi(), gameId = 119, {})
    }
}