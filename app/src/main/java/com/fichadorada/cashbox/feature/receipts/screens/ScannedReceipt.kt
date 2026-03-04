package com.fichadorada.cashbox.feature.receipts.screens

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.AuthActivity
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.config.Configuration
import com.fichadorada.cashbox.feature.print.ui.ReceiptPrinter
import com.fichadorada.cashbox.feature.qr.QrReceiptDialog
import com.fichadorada.cashbox.feature.qr.utils.QRCodeUtils
import com.fichadorada.cashbox.feature.receipts.presentation.ReceiptViewModel
import com.fichadorada.cashbox.feature.receipts.ui.ActionsFooter
import com.fichadorada.cashbox.feature.receipts.ui.ReceiptBetItem
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Receipt
import com.fichadorada.cashbox.http.serialization.ReceiptBet
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.SessionStore
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannedReceipt(id: String? = null, onDismissRequest: () -> Unit = {}) {
    var qrData by remember { mutableStateOf<QRCodeUtils.Data?>(null) }
    var isCopyPrintPending by remember { mutableStateOf(false) }
    var isPrintPending by remember { mutableStateOf(false) }
    var isPayoutPrintPending by remember { mutableStateOf(false) }
    val vm: ReceiptViewModel = koinViewModel()
    val state = vm.state.value

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val context = LocalContext.current
    fun navigateToAuth() {
        context.startActivity(Intent(context, AuthActivity::class.java))
        (context as? Activity)?.finish()
    }

    LaunchedEffect(state.isAuthError) {
        if (state.isAuthError) {
            navigateToAuth()
        }
    }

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
                    isPayoutLoading = state.isPayoutPending || isPayoutPrintPending,
                    isPrintLoading = state.isPrintLoading || isPrintPending,
                    isCopyLoading = state.isCopyLoading || isCopyPrintPending,
                    isCancelPending = state.isCancelPending,
                    onCancel = {
                        vm.cancel(id)
                    },
                    onPayout = { print ->
                        vm.payout(id, print)
                        isPayoutPrintPending = true
                    },
                    onPrint = {
                        vm.fetchPrint(id)
                        isPrintPending = true
                    },
                    onRepeat = {
                        vm.makeCopy(id) {
                            qrData = QRCodeUtils.generateData(it)
                        }
                        if (!SessionStore.isDisablePrint() && !SessionStore.isGenerateQR()) {
                            isCopyPrintPending = true
                        }
                    },
                    onShowQr = {
                        qrData = QRCodeUtils.generateData(id)
                    }
                )
            }
        }
        ReceiptPrinter(vm.printJobs, onStarted = {
            isPrintPending = false
            isCopyPrintPending = false
            isPayoutPrintPending = false
        })
        QrReceiptDialog(
            visible = qrData != null,
            title = stringResource(R.string.receipt),
            subtitle = "# " + (qrData?.id ?: ""),
            payload = qrData?.link ?: "",
            onDismiss = {
                qrData = null
            }
        )
    }
}

@Composable
private fun Content(
    data: Receipt,
    bets: List<ReceiptBet>,
    isPayoutLoading: Boolean = false,
    isCancelPending: Boolean = false,
    isPrintLoading: Boolean = false,
    isCopyLoading: Boolean = false,
    onPayout: (print: Boolean) -> Unit = { _ -> },
    onPrint: () -> Unit = {},
    onCancel: () -> Unit = {},
    onRepeat: () -> Unit = {},
    onShowQr: () -> Unit = {}
) {
    val padding = 16.dp
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = padding, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.receipt),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "#${data.id}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    )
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
                    text = stringResource(R.string.accepted_by),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = data.cashierAccept,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
            if (data.payoutDateTz !== null) {
                Spacer(Modifier.height(8.dp))
                Row() {
                    Text(
                        text = stringResource(R.string.paid),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = data.payoutDateTz,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
            if (data.rejectDateTz !== null) {
                Spacer(Modifier.height(8.dp))
                Row() {
                    Text(
                        text = stringResource(R.string.rejected),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = data.rejectDateTz,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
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
                    postfix = it.postfix,
                    payout = it.payout ?: 0.00,
                    status = it.status,
                    betAmount = it.betSum,
                    betName = it.betValue,
                )
            }
        }

        HorizontalDivider(
            thickness = DividerDefaults.Thickness,
            color = dividerColor
        )

        val currentCashier = Configuration.user.login

        val isPayoutEnabled = data.status == "not_paid" && (data.cashierAccept == currentCashier || data.allCanPayout == "y")
        val isCancelEnabled = data.status == "not_played" && data.canCancel == "y" && data.cashierAccept == currentCashier

        ActionsFooter(
            totalPayout = data.sumPayout,
            isPayoutEnabled = isPayoutEnabled,
            isPrintLoading = isPrintLoading,
            onCancel = onCancel,
            onPrint = onPrint,
            isPrintDisabled = SessionStore.isDisablePrint(),
            isQrCodeEnabled = SessionStore.isGenerateQR(),
            isCopyLoading = isCopyLoading,
            onRepeat = onRepeat,
            isPayoutLoading = isPayoutLoading,
            onPayout = onPayout,
            onQrShow = onShowQr,
            isCancelable = isCancelEnabled,
            isCancelPending = isCancelPending
        )

    }
}

@Composable
fun StatusLabel(status: String, color: Color) {
    val statusText = when (status) {
        "win" -> stringResource(R.string.win)
        "paid" -> stringResource(R.string.paid)
        "lost" -> stringResource(R.string.lost)
        "accepted" -> stringResource(R.string.accepted)
        "rejected" -> stringResource(R.string.rejected)
        "playing" -> stringResource(R.string.playing)
        else -> status.replace('_', ' ').replaceFirstChar { it.uppercase() }
    }

    Text(
        text = statusText,
        style = MaterialTheme.typography.labelSmall,
        color = color
    )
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
                animationDuration = 21,
                gameName = "Minimalitos"
            ),
            bets = listOf(
                ReceiptBet(
                    betEvent = "42147833",
                    receipt = "83762907",
                    betSum = 0.5,
                    betValue = "12",
                    betName = "CABALLO_12",
                    status = "paid",
                    payout = 0.0,
                    payoutNum = 0.0,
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
                    totalPayout = 0.0,
                    receiptRejectsLeft = "100",
                    ord = 1
                )
            )
        )
    }
}