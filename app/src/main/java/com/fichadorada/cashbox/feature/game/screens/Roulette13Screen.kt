package com.fichadorada.cashbox.feature.game.screens

import android.app.Activity
import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.AuthActivity
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.betting.screens.PlaceBetModal
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.ui.GameBottomBar
import com.fichadorada.cashbox.feature.game.ui.ResponsiveRouletteContent
import com.fichadorada.cashbox.feature.games.ui.BarcodeScannerView
import com.fichadorada.cashbox.feature.game.ui.GameTopBar
import com.fichadorada.cashbox.feature.qr.QrReceiptDialog
import com.fichadorada.cashbox.feature.receipts.screens.ScannedReceipt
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
    gameName: String,
    onBack: () -> Unit,
    isDoubleZero: Boolean,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    var sheet by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }
    var receiptCode by remember { mutableStateOf<String?>(null) }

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

    val isLoading = gameState.isLoading
    val nearestEvent = gameState.events.minByOrNull { it.publicId.toInt() }

    if ((isFirstFetch && isLoading) || nearestEvent == null) {
        LoadingScreen(onBack = onBack)
        return
    }

    val context = LocalContext.current
    fun navigateToAuth() {
        context.startActivity(Intent(context, AuthActivity::class.java))
        (context as? Activity)?.finish()
    }

    LaunchedEffect(state.isAuthError, gameState.isAuthError) {
        if (state.isAuthError || gameState.isAuthError) {
            navigateToAuth()
        }
    }

    val eventStartAt =
        remember(nearestEvent) { System.currentTimeMillis() + nearestEvent.timeTo * 1000 }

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
                                text = stringResource(R.string.bets_closed),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${stringResource(R.string.bets_closed_desc)}...",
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
                    eventDate = nearestEvent.date,
                    title = gameName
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
                            onLongPress = { showScanner = true }
                        )
                    }
                }
            },
            floatingActionButtonPosition = FabPosition.Center,
            bottomBar = {
                Box(Modifier.fillMaxWidth()) {
                    GameBottomBar(
                        onReceipts = onReceiptsClick,
                        onResults = onEventsClick,
                    )
                }
            }

        ) { inner ->
            Box(
                Modifier
                    .fillMaxSize()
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
                    modifier = Modifier.padding(inner),
                    mode = mode,
                    selectedNumbers = selectedNumbers,
                    onToggleNumber = { n ->
                        val bet = Bet(n, 12)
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

    if (showScanner) {
        BarcodeScannerView(
            onScanned = { raw ->
                val code = raw.trimStart('0').ifEmpty { null }
                showScanner = false
                receiptCode = code
            },
            onClose = { showScanner = false }
        )
        return
    }

    ScannedReceipt(receiptCode, onDismissRequest = { receiptCode = null })

    QrReceiptDialog(
        visible = state.qrData != null,
        title = stringResource(R.string.receipt),
        subtitle = "# " + (state.qrData?.id ?: ""),
        payload = state.qrData?.link ?: "",
        onDismiss = {
            vm.closeQrDialog()
        }
    )
}

@Preview(showBackground = true, device = Devices.DEFAULT)
@Composable
private fun Roulette13Preview() {
    CashboxTheme {
        Roulette13Screen(
            api = CashierApi(),
            gameId = 119,
            gameName = "Minimalitos",
            isDoubleZero = true,
            onBack = {},
        )
    }
}