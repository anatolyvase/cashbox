package com.fichadorada.cashbox.feature.receipts.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.receipts.screens.StatusLabel
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.MoneyFormatter
import java.util.Locale

@Composable
fun ReceiptBetItem(
    modifier: Modifier = Modifier,
    tir: String,
    postfix: String? = null,
    game: String,
    betName: String,
    betAmount: Double,
    payout: Double,
    status: String,
) {
    val (statusBg, statusFg) = statusColor(status)

    val payoutColor = when {
        payout > 0.0 -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val title = betName.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }

    Surface(
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, start = 16.dp, end=16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "– $title ${postfix ?: ""}" ,
                    style = MaterialTheme.typography.bodyLarge,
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
                    StatusLabel(status = status, color = statusFg)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = if (payout.toInt() == 0) 8.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = game,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${stringResource(R.string.raffle)}: #$tir",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AmountColumn(
                        label = stringResource(id = R.string.bet),
                        value = MoneyFormatter.formatCurrencyFull(betAmount)
                    )
                }
            }
            val label = if (status == "paid") stringResource(R.string.paid) else stringResource(R.string.payout)
            if (payout > 0) {
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.tertiaryContainer)) {
                    HorizontalDivider()
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = label,
                            color = payoutColor.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = MoneyFormatter.formatCurrencyFull(payout),
                            color = payoutColor,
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

@Preview(showBackground = true, device = Devices.NEXUS_5)
@Composable
fun ReceiptBetItemPreview() {
    CashboxTheme {
        ReceiptBetItem(
            tir = "123",
            game = "Minimalitos",
            betName = "12",
            betAmount = 0.5,
            payout = 0.0,
            status = "accepted"
        )
    }
}


@Composable
private fun AmountColumn(
    label: String,
    value: String,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor
        )
    }
}

@Composable
private fun statusColor(status: String): Pair<Color, Color> = when {
    status.equals("win", ignoreCase = true) ||
            status.equals(
                "paid",
                ignoreCase = true
            ) -> Pair(
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.onTertiaryContainer
    )

    status.equals("lost", ignoreCase = true) ||
            status.equals(
                "rejected",
                ignoreCase = true
            ) -> Pair(
        MaterialTheme.colorScheme.errorContainer,
        MaterialTheme.colorScheme.onErrorContainer
    )

    status.equals("playing", ignoreCase = true) || status.equals(
        "accepted",
        ignoreCase = true
    ) -> Pair(
        MaterialTheme.colorScheme.surfaceVariant,
        MaterialTheme.colorScheme.onSurfaceVariant
    )


    else -> Pair(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary)
}