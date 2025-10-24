package com.fichadorada.cashbox.feature.receipts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R

@Composable
fun ActionsFooter(
    isPayoutEnabled: Boolean,
    isPrintLoading: Boolean,
    onPrint: () -> Unit,
    isPrintDisabled: Boolean = false,
    isQrCodeEnabled: Boolean = false,
    isCopyLoading: Boolean,
    onRepeat: () -> Unit,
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
            if (isPayoutEnabled) {
                Row() {
                    Button(
                        modifier = Modifier.weight(1f),
                        enabled = !isPayoutLoading,
                        onClick = { onPayout(payoutPrint) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isPayoutLoading)
                                CircularProgressIndicator(
                                    Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            else
                                Icon(Icons.Default.Paid, contentDescription = null)
                            Text(stringResource(R.string.payout))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isQrCodeEnabled) {
                            Icon(imageVector = Icons.Default.QrCode, contentDescription = null)
                        } else {
                            Icon(imageVector = Icons.Default.Print, contentDescription = null)
                        }
                        Checkbox(
                            enabled = !isPrintDisabled || isQrCodeEnabled,
                            checked = payoutPrint,
                            onCheckedChange = { payoutPrint = it })
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                            Icon(Icons.Default.QrCode, contentDescription = null)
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
                                Icon(Icons.Default.Print, contentDescription = null)
                            Text(stringResource(R.string.print))
                        }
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
                        Text(stringResource(R.string.repeat))
                    }
                }
            }
        }
    }
}