package com.fichadorada.cashbox.feature.games.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.feature.betting.utils.ReceiptPrinter
import com.fichadorada.cashbox.feature.games.presentation.ReceiptViewModel
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Receipt
import com.fichadorada.cashbox.http.serialization.ReceiptBet
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.MoneyFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannedReceipt(id: String? = null, onDismissRequest: () -> Unit = {}) {
    var isCopyPrintPending by remember { mutableStateOf(false) }
    var isPrintPending by remember { mutableStateOf(false) }
    val vm: ReceiptViewModel = viewModel(factory = ReceiptViewModel.factory(CashierApi()))
    val state = vm.state.value

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val view = LocalView.current
    val window = (view.context as? Activity)?.window

    LaunchedEffect(id) {
        if (id !== null) {
            vm.fetch(id)
        }
    }

    if (id !== null) {
        ModalBottomSheet(
            containerColor = MaterialTheme.colorScheme.surface,
            sheetState = sheetState,
            onDismissRequest = {
                val insetsController = window?.let { WindowCompat.getInsetsController(it, view) }
                insetsController?.hide(WindowInsetsCompat.Type.systemBars())
                insetsController?.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                onDismissRequest()
            }) {
            if (state.isLoading) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()
                }
            }
            if (state.data !== null) {
                Content(
                    data = state.data,
                    bets = state.bets,
                    isPrintLoading = state.isPrintLoading || isPrintPending,
                    isCopyLoading = state.isCopyLoading || isCopyPrintPending,
                    onPrint = {
                        vm.fetchPrint(id)
                        isPrintPending = true
                    },
                    onRepeat = {
                        vm.makeCopy(id)
                        isCopyPrintPending = true
                    }
                )
            }
        }
        ReceiptPrinter(vm.printJobs, onStarted = {
            isPrintPending = false
            isCopyPrintPending = false
        })
    }
}

@Composable
private fun Content(
    data: Receipt,
    bets: List<ReceiptBet>,
    isPrintLoading: Boolean = false,
    isCopyLoading: Boolean = false,
    onPrint: () -> Unit = {},
    onRepeat: () -> Unit = {},
) {
    val padding = 16.dp
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = padding, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Receipt #",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = data.id,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = data.checkDataTz,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Accepted by",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = data.cashierAccept,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        HorizontalDivider(
            thickness = DividerDefaults.Thickness,
            color = dividerColor
        )

        Column(
            modifier = Modifier
                .weight(1f, fill = true)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = padding, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            bets.forEach { it ->
                ReceiptBetItem(
                    tir = it.publicId,
                    game = it.gameName,
                    amount = it.payout ?: 0.00,
                    status = it.status,
                    betName = it.betValue,
                    isPayout = false
                )
            }
        }

        HorizontalDivider(
            thickness = DividerDefaults.Thickness,
            color = dividerColor
        )

        Surface() {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = padding, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        enabled = !isPrintLoading,
                        modifier = Modifier.weight(1f),
                        onClick = onPrint,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isPrintLoading)
                                CircularProgressIndicator(
                                    Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            else
                                Icon(Icons.Default.Print, contentDescription = null)
                            Text("Print")
                        }
                    }

                    FilledTonalButton(
                        enabled = !isCopyLoading,
                        modifier = Modifier.weight(1f),
                        onClick = onRepeat,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isCopyLoading)
                                CircularProgressIndicator(
                                    Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            else
                                Icon(Icons.Default.Repeat, contentDescription = null)
                            Text("Repeat")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptBetItem(
    modifier: Modifier = Modifier,
    tir: String,
    game: String,
    betName: String,
    amount: Double,
    status: String,
    isPayout: Boolean,
) {
    val paddingH = 4.dp
    val statusBg = statusColor(status, isPayout)
    val statusText = statusLabel(status, isPayout)

    Surface(
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = betName.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() },
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = MoneyFormatter.formatCurrencyFull(amount),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = game,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Event: #$tir",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun statusColor(status: String, isPayout: Boolean) = when {
    isPayout -> MaterialTheme.colorScheme.primary
    status.equals("win", ignoreCase = true) ||
            status.equals("paid", ignoreCase = true) -> MaterialTheme.colorScheme.primary

    status.equals("lost", ignoreCase = true) ||
            status.equals("rejected", ignoreCase = true) -> MaterialTheme.colorScheme.error

    else -> MaterialTheme.colorScheme.secondary
}

private fun statusLabel(status: String, isPayout: Boolean): String = when {
    isPayout -> "Payout"
    else -> status.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

@Preview(showBackground = true)
@Composable
fun ScannedReceiptPreview() {
    CashboxTheme {
        Content(
            data = Receipt(
                id = "83762907",
                allCanPayout = "y",
                canCancel = "y",
                cashierAccept = "cajerotestcop",
                cashierPaid = null,
                cashierReject = null,
                checkDataTz = "15.10.2025 07:37:21",
                disablePrint = "y",
                isProtected = "n",
                payoutDateTz = null,
                receiptOwner = "self",
                rejectDateTz = null,
                status = "not_paid",
                sumBets = 0.5,
                sumBetsFormatted = "0.50",
                sumPayout = 6.0,
                sumPayoutFormatted = "6",
                sumPayoutWithoutJackpot = 6.0,
                eventDate = 1760531880,
                animationDuration = 21
            ),
            bets = listOf(
                ReceiptBet(
                    betEvent = "42147833",
                    receipt = "83762907",
                    betSum = 0.5,
                    betValue = "12",
                    betName = "CABALLO_12",
                    status = "win",
                    payout = 6.0,
                    payoutNum = 6.0,
                    publicId = "30479",
                    fidGroup = null,
                    betAlias = "CABALLO",
                    needTranslate = "n",
                    eventDate = 1760531880,
                    gameId = "119",
                    gameName = "Minimalitos",
                    animationDuration = 21,
                    betId = "455175615",
                    bonusMultiplier = 1.0,
                    eventResult = "12",
                    totalPayout = 6.0,
                    receiptRejectsLeft = "100",
                    ord = 1
                )
            )
        )
    }
}