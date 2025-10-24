package com.fichadorada.cashbox.feature.betting.screens

import android.app.Activity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.betting.ui.BetModalContent
import com.fichadorada.cashbox.feature.betting.utils.ReceiptPrinter
import com.fichadorada.cashbox.utils.SessionStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceBetModal(
    vm: BetViewModel,
    tir: String,
    eventStartAt: Long,
    privateTir: String,
    gameId: Int,
    close: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isPrintPending by remember { mutableStateOf(false) }
    val view = LocalView.current
    val window = (view.context as? Activity)?.window

    DisposableEffect(view) {
        val insetsController = window?.let { WindowCompat.getInsetsController(it, view) }
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        onDispose {
            insetsController?.hide(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars())
        }
    }

    val state by vm.state.collectAsStateWithLifecycle()

    ModalBottomSheet(
        onDismissRequest = close,
        containerColor = MaterialTheme.colorScheme.surface,
        sheetState = sheetState,
    ) {

        BetModalContent(
            state = state,
            eventStartAt = eventStartAt,
            tir = tir,
            isPrintPending = isPrintPending,
            setAmount = vm::setAmount,
            clearSelected = vm::clearSelected,
            fillToAmount = vm::fillToAmount,
            onPlaceBets = {
                vm.placeBets(
                    publicEvent = tir,
                    privateEvent = privateTir,
                    gameId = gameId
                )
                if (!SessionStore.isDisablePrint()) {
                    isPrintPending = true
                }
            },
            setDivide = vm::setDivide,
            remove = vm::removeSelected,
            onClose = close
        )
        ReceiptPrinter(vm.printJobs, onStarted = { isPrintPending = false })
    }
}