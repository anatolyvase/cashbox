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
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.feature.betting.ui.BetModalContent
import com.fichadorada.cashbox.feature.betting.utils.ReceiptPrinter
import com.fichadorada.cashbox.utils.SessionStore
import kotlinx.coroutines.flow.SharedFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceBetModal(
    state: BetViewModel.State,
    tir: String,
    eventStartAt: Long,
    privateTir: String,
    gameId: Int,
    onAmountChange: (Double) -> Unit,
    onClearSelected: () -> Unit,
    onFillToAmount: (BetWithValue, Int) -> Unit,
    onPlaceBets: (
        publicEvent: String,
        privateEvent: String,
        gameId: Int
    ) -> Unit,
    onIsDivideChange: (Boolean) -> Unit,
    onRemoveSelected: (BetWithValue) -> Unit,
    printJobs: SharedFlow<String>,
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
            WindowInsetsControllerCompat.BEHAVIOR_DEFAULT

        onDispose {
            insetsController?.hide(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars())
        }
    }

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
            setAmount = onAmountChange,
            clearSelected = onClearSelected,
            fillToAmount = onFillToAmount,
            onPlaceBets = {
                onPlaceBets(tir, privateTir, gameId)
                if (!SessionStore.isDisablePrint()) {
                    isPrintPending = true
                }
            },
            setDivide = onIsDivideChange,
            remove = onRemoveSelected,
            onClose = close
        )
        ReceiptPrinter(printJobs, onStarted = { isPrintPending = false })
    }
}