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
import com.fichadorada.cashbox.feature.betting.screens.PlaceBetModalActions
import com.fichadorada.cashbox.feature.betting.screens.PlaceBetModalConfig
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.roulette13.screens.LoadingScreen
import com.fichadorada.cashbox.feature.games.ui.BarcodeScannerView
import com.fichadorada.cashbox.feature.qr.QrReceiptDialog
import com.fichadorada.cashbox.feature.receipts.screens.ScannedReceipt
import com.fichadorada.cashbox.http.serialization.Event
import com.fichadorada.cashbox.ui.LargeCenterAction
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultGameLayout(
    betsVm: BetViewModel = koinViewModel(),
    printJobs: SharedFlow<String> = MutableSharedFlow(),
    gameState: GameViewModel.State,
    hideDivideOption: Boolean = false,
    alias: String,
    gameId: Int,
    gameName: String,
    onBack: () -> Unit,
    onClear: () -> Unit = {},
    onReceiptsClick: () -> Unit = {},
    onFetchEvents: (gameId: Int) -> Unit = {},
    onEventsClick: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    var isBetsSheetOpen by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }
    var receiptCode by remember { mutableStateOf<String?>(null) }

    val betsState by betsVm.state.collectAsStateWithLifecycle()

    LaunchedEffect(gameId) {
        onFetchEvents(gameId)
    }

    val nearestEvent = remember(gameState.events) {
        gameState.events.minByOrNull { it.publicId.toIntOrNull() ?: Int.MAX_VALUE }
    }

    val eventStartAt = remember(nearestEvent?.publicId, nearestEvent?.timeTo) {
        val e = nearestEvent ?: return@remember 0L
        System.currentTimeMillis() + e.timeTo * 1000L
    }

    val context = LocalContext.current
    val navigateToAuth = remember(context) {
        {
            context.startActivity(Intent(context, AuthActivity::class.java))
            (context as? Activity)?.finish()
        }
    }

    LaunchedEffect(betsState.isAuthError, gameState.isAuthError) {
        if (betsState.isAuthError || gameState.isAuthError) navigateToAuth()
    }

    if (gameState.isLoading && nearestEvent == null) {
        LoadingScreen(onBack = onBack)
        return
    }
    if (nearestEvent == null) {
        LoadingScreen(onBack = onBack)
        return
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

    val uiState = remember(
        betsState.isClosed,
        gameState.isLoading,
        betsState.selected.size,
        nearestEvent,
        eventStartAt,
        gameName,
        gameId
    ) {
        GameLayoutUiState(
            isRoundClosed = betsState.isClosed,
            isLoading = gameState.isLoading,
            selectedCount = betsState.selected.size,
            header = GameHeaderUi(
                gameId = gameId,
                gameName = gameName,
                nextRoundId = "#${nearestEvent.publicId}",
                eventDate = nearestEvent.date,
                eventStartAt = eventStartAt
            )
        )
    }

    val uiActions =
        remember(gameId, onFetchEvents, betsVm, onBack, onEventsClick, onReceiptsClick) {
            GameLayoutActions(
                onBack = onBack,
                onTimerEnd = {
                    onFetchEvents(gameId)
                    betsVm.setClosed(false)
                },
                onCloseBets = { betsVm.setClosed(true) },
                onBetsModalOpen = { isBetsSheetOpen = true },
                onScannerOpen = { showScanner = true },
                onReceiptsClick = onReceiptsClick,
                onEventsClick = onEventsClick,
            )
        }

    DefaultGameLayoutContent(
        state = uiState,
        actions = uiActions,
        content = content,
        betsModal = {
            PlaceBetModal(
                config = PlaceBetModalConfig(
                    isOpen = isBetsSheetOpen,
                    state = betsState,
                    isEventsLoading = gameState.isEventsLoading,
                    eventStartAt = eventStartAt,
                    tir = nearestEvent.publicId,
                    privateTir = nearestEvent.id,
                    gameId = gameId,
                    hideDivideOption = hideDivideOption
                ),
                actions = PlaceBetModalActions(
                    setAmount = betsVm::setAmount,
                    clearSelected = {
                        betsVm.clearSelected()
                        onClear()
                    },
                    fillToAmount = betsVm::fillToAmount,
                    setDivide = betsVm::setDivide,
                    removeSelected = betsVm::removeSelected,
                    placeBets = { publicEvent, privateEvent, gameId ->
                        betsVm.placeBets(
                            publicEvent,
                            privateEvent,
                            gameId,
                            alias
                        )
                    },
                    close = { isBetsSheetOpen = false }
                ),
                printJobs = printJobs
            )
        }
    )

    ScannedReceipt(
        id = receiptCode,
        onDismissRequest = { receiptCode = null }
    )

    QrReceiptDialog(
        visible = betsState.qrData != null,
        title = stringResource(R.string.receipt),
        subtitle = "# " + (betsState.qrData?.id ?: ""),
        payload = betsState.qrData?.link.orEmpty(),
        onDismiss = betsVm::closeQrDialog
    )
}
