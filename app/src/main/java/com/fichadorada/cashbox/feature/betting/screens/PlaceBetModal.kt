package com.fichadorada.cashbox.feature.betting.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.feature.betting.ui.BetModalContent
import com.fichadorada.cashbox.feature.print.ui.ReceiptPrinter
import com.fichadorada.cashbox.utils.SessionStore
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

data class PlaceBetModalConfig(
    val isOpen: Boolean,
    val hideDivideOption: Boolean,
    val state: BetViewModel.State,
    val isEventsLoading: Boolean,
    val eventStartAt: Long,
    val tir: String,
    val privateTir: String,
    val gameId: Int,
)

data class PlaceBetModalActions(
    val setAmount: (Double) -> Unit,
    val clearSelected: () -> Unit,
    val fillToAmount: (BetWithValue, Int) -> Unit,
    val setDivide: (Boolean) -> Unit,
    val removeSelected: (Int) -> Unit,
    val placeBets: suspend (publicEvent: String, privateEvent: String, gameId: Int) -> BetViewModel.PlaceBetsResult,
    val close: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceBetModal(
    config: PlaceBetModalConfig,
    actions: PlaceBetModalActions,
    printJobs: SharedFlow<String>,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isPrintPending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val snackbar = remember { SnackbarHostState() }

    if (config.isOpen) {
        ModalBottomSheet(
            onDismissRequest = actions.close,
            containerColor = MaterialTheme.colorScheme.surface,
            sheetState = sheetState,
        ) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbar) },
                containerColor = MaterialTheme.colorScheme.surface
            ) { _ ->
                BetModalContent(
                    state = config.state,
                    hideDivideOption = config.hideDivideOption,
                    eventStartAt = config.eventStartAt,
                    tir = config.tir,
                    isEventsLoading = config.isEventsLoading,
                    isPrintPending = isPrintPending,
                    setAmount = actions.setAmount,
                    clearSelected = actions.clearSelected,
                    fillToAmount = actions.fillToAmount,
                    onPlaceBets = {
                        scope.launch {
                            val res =
                                actions.placeBets(config.tir, config.privateTir, config.gameId)

                            when (res) {
                                is BetViewModel.PlaceBetsResult.SuccessPrintedOrQueued -> {
                                    if (!SessionStore.isDisablePrint()) isPrintPending = true
                                }

                                is BetViewModel.PlaceBetsResult.SuccessQrShown -> Unit

                                else -> {
                                    snackbar.showSnackbar(res.toUiMessage())
                                }
                            }
                        }
                    },
                    setDivide = actions.setDivide,
                    remove = actions.removeSelected,
                    onClose = actions.close
                )
            }
        }
    }

    ReceiptPrinter(
        printJobs,
        onStarted = {
            isPrintPending = false
            actions.close()
        }
    )
}


private fun BetViewModel.PlaceBetsResult.toUiMessage(): String = when (this) {
    BetViewModel.PlaceBetsResult.AuthError ->
        "Auth error"

    BetViewModel.PlaceBetsResult.NetworkError ->
        "Network error"

    BetViewModel.PlaceBetsResult.Timeout ->
        "Connection timeout"

    is BetViewModel.PlaceBetsResult.ValidationError ->
        message

    is BetViewModel.PlaceBetsResult.HttpError ->
        "Server error ${this.code} ${this.message}"

    is BetViewModel.PlaceBetsResult.Unknown ->
        "Unknown error: ${throwable?.message}"

    BetViewModel.PlaceBetsResult.SuccessPrintedOrQueued,
    BetViewModel.PlaceBetsResult.SuccessQrShown ->
        ""
}