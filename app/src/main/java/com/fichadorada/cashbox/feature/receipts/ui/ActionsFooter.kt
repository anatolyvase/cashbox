package com.fichadorada.cashbox.feature.receipts.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.BadgeDollarSign
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ChevronUp
import com.composables.icons.lucide.CircleDollarSign
import com.composables.icons.lucide.DollarSign
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Printer
import com.composables.icons.lucide.QrCode
import com.composables.icons.lucide.Repeat
import com.composables.icons.lucide.Trash
import com.composables.icons.lucide.Trash2
import com.composables.icons.lucide.X
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.MoneyFormatter

@Composable
fun ActionsFooter(
    totalPayout: Double?,
    isPayoutEnabled: Boolean,
    isCancelable: Boolean,
    isPrintLoading: Boolean,
    onPrint: () -> Unit,
    isCancelPending: Boolean = false,
    isPrintDisabled: Boolean = false,
    isQrCodeEnabled: Boolean = false,
    isCopyLoading: Boolean,
    onRepeat: () -> Unit,
    onCancel: () -> Unit,
    isPayoutLoading: Boolean,
    onQrShow: () -> Unit = {},
    onPayout: (print: Boolean) -> Unit,
) {
    var payoutPrint by remember { mutableStateOf(false) }

    Surface() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            if (isPayoutEnabled && totalPayout != null) {
                PayoutAccordion(
                    totalPayout = totalPayout,
                    isPayoutLoading = isPayoutLoading,
                    onPayout = onPayout,
                    payoutPrint = payoutPrint,
                    onTogglePrint = { payoutPrint = it },
                    isPrintDisabled = isPrintDisabled,
                    isQrCodeEnabled = isQrCodeEnabled
                )
                Spacer(Modifier.height(6.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                            Icon(
                                Lucide.Repeat,
                                modifier = Modifier.size(18.dp),
                                contentDescription = null
                            )
                        Text(stringResource(R.string.repeat))
                    }
                }
                if (isQrCodeEnabled) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = onQrShow,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Lucide.QrCode,
                                modifier = Modifier.size(18.dp),
                                contentDescription = null
                            )
                            Text("QR")
                        }
                    }

                } else {
                    Button(
                        enabled = !isPrintLoading && !isPrintDisabled,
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
                                Icon(
                                    Lucide.Printer,
                                    modifier = Modifier.size(18.dp),
                                    contentDescription = null
                                )
                            Text(stringResource(R.string.print))
                        }
                    }
                }
            }
            if (isCancelable) {
                Button(
                    enabled = !isCancelPending,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onCancel,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                        disabledContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
                        disabledContentColor = MaterialTheme.colorScheme.onError.copy(alpha = 0.6f)
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isCancelPending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Icon(
                                Lucide.X,
                                modifier = Modifier.size(18.dp),
                                contentDescription = null
                            )
                        }

                        Text(stringResource(R.string.cancel))
                    }
                }
            }
        }
    }
}

@Composable
private fun PayoutAccordion(
    totalPayout: Double,
    isPayoutLoading: Boolean,
    onPayout: (print: Boolean) -> Unit,
    payoutPrint: Boolean,
    onTogglePrint: (Boolean) -> Unit,
    isPrintDisabled: Boolean,
    isQrCodeEnabled: Boolean
) {
    val formatted = remember(totalPayout) { MoneyFormatter.formatCurrencyFull(totalPayout) }
    var expanded by remember { mutableStateOf(false) }

    Surface(
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable { expanded = !expanded }
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Icon(
                    imageVector = Lucide.CircleDollarSign,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.total_payout),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = if (expanded) Lucide.ChevronUp
                    else Lucide.ChevronDown,
                    modifier = Modifier.size(18.dp),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isQrCodeEnabled) Lucide.QrCode else Lucide.Printer,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isQrCodeEnabled) "QR" else stringResource(R.string.print),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.width(8.dp))
                        Checkbox(
                            enabled = !isPrintDisabled || isQrCodeEnabled,
                            checked = payoutPrint,
                            onCheckedChange = onTogglePrint
                        )
                    }

                    Button(
                        onClick = { onPayout(payoutPrint) },
                        enabled = !isPayoutLoading,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isPayoutLoading)
                                CircularProgressIndicator(
                                    Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            else
                                Icon(
                                    Lucide.CircleDollarSign,
                                    modifier = Modifier.size(18.dp),
                                    contentDescription = null
                                )
                            Text(stringResource(R.string.payout))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = NEXUS_5)
@Composable
fun ActionsFooterPreview() {
    CashboxTheme {
        ActionsFooter(
            totalPayout = 4000.00,
            isPayoutEnabled = true,
            isCancelable = true,
            isPrintLoading = false,
            onPrint = {},
            isPrintDisabled = false,
            isQrCodeEnabled = false,
            isCopyLoading = false,
            onRepeat = {},
            isPayoutLoading = false,
            onQrShow = {},
            onCancel = {},
        ) { }
    }
}