package com.fichadorada.cashbox.feature.game.ui

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.AuthActivity
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.feature.betting.screens.PlaceBetModal
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.roulette13.screens.LoadingScreen
import com.fichadorada.cashbox.feature.games.ui.BarcodeScannerView
import com.fichadorada.cashbox.feature.qr.QrReceiptDialog
import com.fichadorada.cashbox.feature.receipts.screens.ScannedReceipt
import com.fichadorada.cashbox.http.serialization.Event
import com.fichadorada.cashbox.ui.LargeCenterAction
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultGameLayout(
    betsVm: BetViewModel = viewModel(),
    printJobs: SharedFlow<String> = MutableSharedFlow(),
    gameState: GameViewModel.State,
    alias: String,
    gameId: Int,
    gameName: String,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onFetchEvents: (gameId: Int) -> Unit = {},
    onEventsClick: () -> Unit = {},
    content: @Composable () -> Unit
) {
    var sheet by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }
    var receiptCode by remember { mutableStateOf<String?>(null) }

    var isFirstFetch by remember { mutableStateOf(true) }
    val betsState by betsVm.state.collectAsStateWithLifecycle()

    LaunchedEffect(gameId) {
        onFetchEvents(gameId)
        isFirstFetch = false
    }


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

    LaunchedEffect(betsState.isAuthError, gameState.isAuthError) {
        if (betsState.isAuthError || gameState.isAuthError) {
            navigateToAuth()
        }
    }

    val eventStartAt =
        remember(nearestEvent) { System.currentTimeMillis() + (nearestEvent.timeTo) * 1000 }

    DefaultGameLayoutContent(
        isRoundClosed = betsState.isClosed,
        gameId = gameId,
        gameName = gameName,
        onEventsClick = onEventsClick,
        onReceiptsClick = onReceiptsClick,
        nearestEvent = nearestEvent,
        eventStartAt = eventStartAt,
        onBetsModalOpen = {
            sheet = true
        },
        onScannerOpen = {
            showScanner = true
        },
        onCloseRoundChange = {
            betsVm.setClosed(it)
        },
        selected = betsState.selected,
        isLoading = isLoading,
        onBack = onBack,
        content = content,
        betsModal = {
            PlaceBetModal(
                isOpen = sheet,
                state = betsState,
                onPlaceBets = { publicEvent, privateEvent, gameId ->
                    betsVm.placeBets(
                        publicEvent = publicEvent,
                        privateEvent = privateEvent,
                        gameId = gameId,
                        alias = alias
                    )
                },
                onAmountChange = betsVm::setAmount,
                onIsDivideChange = betsVm::setDivide,
                onClearSelected = betsVm::clearSelected,
                onRemoveSelected = betsVm::removeSelected,
                onFillToAmount = betsVm::fillToAmount,
                printJobs = printJobs,
                eventStartAt = eventStartAt,
                tir = nearestEvent.publicId,
                privateTir = nearestEvent.id,
                gameId = gameId,
                close = { sheet = false }
            )
        }
    )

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

    ScannedReceipt(id = receiptCode, onDismissRequest = {
        receiptCode = null
    })

    QrReceiptDialog(
        visible = betsState.qrData != null,
        title = stringResource(R.string.receipt),
        subtitle = "# " + (betsState.qrData?.id ?: ""),
        payload = betsState.qrData?.link ?: "",
        onDismiss = {
            betsVm.closeQrDialog()
        }
    )
}

@Composable
fun DefaultGameLayoutContent(
    isRoundClosed: Boolean = false,
    isLoading: Boolean = true,
    onBack: () -> Unit = {},
    gameId: Int = 126,
    onFetchEvents: (gameId: Int) -> Unit = {},
    onCloseRoundChange: (Boolean) -> Unit = {},
    gameName: String = "Game",
    onEventsClick: () -> Unit = {},
    onReceiptsClick: () -> Unit = {},
    nearestEvent: Event = Event("000000", "", 126, "", "", "", "", 12L, "y"),
    eventStartAt: Long = 0L,
    betsModal: @Composable () -> Unit = {},
    selected: List<BetWithValue> = emptyList(),
    onBetsModalOpen: () -> Unit = {},
    onScannerOpen: () -> Unit = {},
    content: @Composable () -> Unit = {},
) {
    Box(Modifier.fillMaxSize()) {
        if (isRoundClosed || isLoading) {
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
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                GameTopBar(
                    onBack = onBack,
                    onTimerEnd = {
                        onFetchEvents(gameId)
                        onCloseRoundChange(false)
                    },
                    onCloseBets = {
                        onCloseRoundChange(true)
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
                            val count = selected.size
                            if (count > 0) Badge(
                                modifier = Modifier
                                    .size(24.dp)
                                    .offset(x = (-14).dp, y = 2.dp)
                            ) { Text(count.toString()) }
                        }
                    ) {
                        LargeCenterAction(
                            icon = Icons.Outlined.Add,
                            onClick = onBetsModalOpen,
                            onLongPress = onScannerOpen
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
                Column(Modifier.padding(inner)) {
                    content()
                }
            }
            betsModal()
        }
    }
}
