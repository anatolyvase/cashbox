package com.fichadorada.cashbox.feature.receipts.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.AuthActivity
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.print.ui.ReceiptPrinter
import com.fichadorada.cashbox.feature.qr.QrReceiptDialog
import com.fichadorada.cashbox.feature.qr.utils.QRCodeUtils
import com.fichadorada.cashbox.feature.receipts.presentation.ReceiptViewModel
import com.fichadorada.cashbox.feature.receipts.presentation.ReceiptsViewModel
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.ui.statusUi
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.MoneyFormatter
import com.fichadorada.cashbox.utils.SessionStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import kotlin.math.roundToInt

@SuppressLint("MissingPermission")
@Composable
fun ReceiptsRoute(gameName: String? = null, onBack: () -> Unit) {
    val vm: ReceiptsViewModel = koinViewModel()
    val receiptVm: ReceiptViewModel = koinViewModel()

    val state = vm.state.value
    val receiptState = receiptVm.state.value
    val context = LocalContext.current

    fun navigateToAuth() {
        context.startActivity(Intent(context, AuthActivity::class.java))
        (context as? Activity)?.finish()
    }

    LaunchedEffect(gameName) {
        vm.fetch(gameName)
    }

    LaunchedEffect(state.isAuthError) {
        if (state.isAuthError) navigateToAuth()
    }

    ReceiptsScreen(
        state = state,
        receiptState = receiptState,
        onBack = onBack,
        onRefresh = { vm.fetch(gameName) },
        printJobs = receiptVm.printJobs,
        onPrint = {
            receiptVm.fetchPrint(it)
        },
        onCancel = { receiptVm.cancel(it) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptsScreen(
    state: ReceiptsViewModel.State,
    receiptState: ReceiptViewModel.State,
    printJobs: SharedFlow<String>,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onPrint: (id: String) -> Unit,
    onCancel: (id: String) -> Unit
) {
    var isPrintPending by remember { mutableStateOf(false) }

    var selected by remember { mutableStateOf<String?>(null) }
    var qrData by remember { mutableStateOf<QRCodeUtils.Data?>(null) }
    val isQrCodeEnabled = SessionStore.isGenerateQR()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Text(stringResource(R.string.bets), fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { inner ->
        Column(Modifier.padding(inner)) {
            PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = onRefresh,
                modifier = Modifier.padding(12.dp)
            ) {
                if (state.items.isEmpty() && !state.isLoading)
                    Box() {
                        Text(stringResource(R.string.empty_receipts))
                    }
                LazyColumn(Modifier.fillMaxSize()) {
                    items(state.items) {
                        SwipeableCard(
                            isQrCodeEnabled = isQrCodeEnabled,
                            isLeftAllow = (!isPrintPending && !state.isPrintLoading && !SessionStore.isDisablePrint()) || isQrCodeEnabled,
                            isRightAllow = !receiptState.isCancelPending && it.status == "not_played" && it.canCancel == "y",
                            onLeft = {
                                if (isQrCodeEnabled) {
                                    qrData = QRCodeUtils.generateData(it.id)
                                } else {
                                    isPrintPending = true
                                    onPrint(it.id)
                                }
                            },
                            onRight = { onCancel(it.id) }
                        ) {
                            ReceiptCard(
                                game = it.gameName ?: "Unknown",
                                id = it.id,
                                date = it.checkDataTz,
                                betSum = it.sumBets,
                                winSum = it.sumPayout,
                                status = it.status,
                                onClick = {
                                    selected = it.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    ScannedReceipt(
        id = selected,
        onDismissRequest = {
            selected = null
        }
    )

    if (selected == null) {
        ReceiptPrinter(printJobs) {
            isPrintPending = false
        }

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

@Preview(showBackground = true, device = NEXUS_5)
@Composable
fun ReceiptCardPreview() {
    CashboxTheme {
        ReceiptCard(
            game = "venezuela5min.animalitos.bet",
            id = "83762907",
            status = "paid",
            date = "15.10.2025 07:37:21"
        )
    }
}

@Composable
fun ReceiptCard(
    game: String,
    id: String,
    date: String,
    betSum: Double = 0.0,
    winSum: Double? = 0.0,
    status: String = "not_played",
    onClick: () -> Unit = {},
) {
    val (statusText, statusColor, statusContainerColor) = statusUi(status)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shadowElevation = 2.dp,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        onClick = onClick
    ) {
        Column() {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.receipt) + " #" + id,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = game,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.primary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${stringResource(R.string.bet)}: ${
                            MoneyFormatter.formatCurrencyFull(
                                betSum
                            )
                        }",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = date,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusContainerColor)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = statusColor,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
            val label =
                if (status == "paid") stringResource(R.string.paid) else stringResource(R.string.payout)
            if (winSum != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(statusContainerColor)
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            color = statusColor.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = MoneyFormatter.formatCurrencyFull(winSum),
                            color = statusColor,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SwipeableCard(
    onLeft: () -> Unit,
    onRight: () -> Unit,
    isQrCodeEnabled: Boolean = false,
    isLeftAllow: Boolean = true,
    isRightAllow: Boolean = true,
    content: @Composable () -> Unit
) {
    val revealWidth = 88.dp
    val density = LocalDensity.current
    val revealPx = with(density) { revealWidth.toPx() }

    val rightDragExtent = 2.2f * revealPx
    val leftDragExtent = 2.0f * revealPx
    val openThreshold = 0.40f * revealPx
    val commitRightPx = 1.50f * revealPx
    val commitLeftPx = 1.35f * revealPx

    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    fun beyondProgressRight(x: Float): Float =
        ((x - revealPx) / (commitRightPx - revealPx)).coerceIn(0f, 1f)

    fun beyondProgressLeft(x: Float): Float =
        (((-x) - revealPx) / (commitLeftPx - revealPx)).coerceIn(0f, 1f)

    suspend fun commitRightIfNeeded(): Boolean {
        if (offsetX.value >= commitRightPx) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            if (!isLeftAllow) return false
            onLeft()
            offsetX.animateTo(0f, tween(180))
            return true
        }
        return false
    }

    suspend fun commitLeftIfNeeded(): Boolean {
        if (-offsetX.value >= commitLeftPx) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            if (!isRightAllow) return false
            onRight()
            offsetX.animateTo(0f, tween(180))
            return true
        }
        return false
    }

    Box(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Row(
            Modifier.matchParentSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .width(revealWidth)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                val p = beyondProgressRight(offsetX.value)

                IconButton(
                    enabled = isLeftAllow,
                    onClick = {
                        onLeft()
                        scope.launch { offsetX.animateTo(0f) }
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .scale(1f + 0.08f * p)
                ) {
                    Icon(
                        modifier = Modifier.size(32.dp),
                        imageVector = if (isQrCodeEnabled) Icons.Default.QrCode else Icons.Default.Print,
                        contentDescription = "Print",
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f + 0.15f * p)
                    )
                }
            }

            Box(
                Modifier
                    .width(revealWidth)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                val p = beyondProgressLeft(offsetX.value)
                IconButton(
                    enabled = isRightAllow,
                    onClick = {
                        onRight()
                        scope.launch { offsetX.animateTo(0f) }
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .scale(1f + 0.08f * p)
                ) {
                    Icon(
                        modifier = Modifier.size(32.dp),
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Remove",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f + 0.15f * p)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(revealPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, drag ->
                            scope.launch {
                                val min = if (isRightAllow) -leftDragExtent else 0f
                                val max = if (isLeftAllow) rightDragExtent else 0f
                                val new = (offsetX.value + drag).coerceIn(min, max)
                                offsetX.snapTo(new)
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                if (commitRightIfNeeded()) return@launch
                                if (commitLeftIfNeeded()) return@launch

                                val shouldOpenRight = isLeftAllow && offsetX.value > openThreshold
                                val shouldOpenLeft = isRightAllow && -offsetX.value > openThreshold

                                val target = when {
                                    shouldOpenRight -> revealPx
                                    shouldOpenLeft -> -revealPx
                                    else -> 0f
                                }
                                offsetX.animateTo(target, tween(180))
                            }
                        }
                    )
                }
                .clip(MaterialTheme.shapes.medium),
            color = Color.Transparent
        ) {
            content()
        }
    }
}
