package com.fichadorada.cashbox.feature.tables.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Window
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fichadorada.cashbox.feature.tables.models.Box
import com.fichadorada.cashbox.feature.tables.models.BoxState
import com.fichadorada.cashbox.feature.tables.models.Table
import com.fichadorada.cashbox.feature.tables.models.TableStatus
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.MoneyFormatter

@Composable
fun TableCard(
    table: Table,
    onTopUp: (Box) -> Unit = {},
    onHistory: (Box) -> Unit = {},
    onBlock: (Box) -> Unit = {}
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Window,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = table.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                StatusBadge(status = table.status)
            }

            Column(modifier = Modifier.padding(vertical = 0.dp)) {
                if (table.boxes.isEmpty()) {
                    Text(
                        text = "No boxes active",
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    table.boxes.forEachIndexed { index, player ->
                        BoxRow(
                            box = player,
                            onTopUp = { onTopUp(player) },
                            onHistory = { onHistory(player) },
                            onBlock = { onBlock(player) }
                        )
                        if (index < table.boxes.size - 1) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxRow(
    box: Box,
    onTopUp: () -> Unit,
    onHistory: () -> Unit,
    onBlock: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BoxStateDisplay(box.state)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = box.num.toString(),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = MoneyFormatter.formatCurrencyFull(box.balance.toDouble()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ActionButton(
                icon = Icons.Default.Add,
                contentDescription = "Top up",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                onClick = onTopUp
            )
            ActionButton(
                icon = Icons.Default.History,
                contentDescription = "History",
                onClick = onHistory
            )
            ActionButton(
                icon = if (box.state === BoxState.LOCKED) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = "Block",
                contentColor = MaterialTheme.colorScheme.error,
                onClick = onBlock
            )
        }
    }
}

@Composable
private fun BoxStateDisplay(state: BoxState) {
    val color = when (state) {
        BoxState.READY -> MaterialTheme.colorScheme.tertiary
        BoxState.NOT_READY, BoxState.IN_GAME -> MaterialTheme.colorScheme.outline
        BoxState.LOCKED -> MaterialTheme.colorScheme.error
    }

    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun ActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean = true,
    contentDescription: String,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(36.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun StatusBadge(status: TableStatus) {
    val (text, color) = when (status) {
        TableStatus.ONLINE -> "online" to MaterialTheme.colorScheme.tertiary
        TableStatus.OFFLINE -> "offline" to MaterialTheme.colorScheme.inverseSurface
    }

    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.extraSmall,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            letterSpacing = 0.5.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TableCardPreview() {
    val sampleData = Table(
        id = 0,
        name = "Table 1",
        status = TableStatus.ONLINE,
        classType = "",
        boxes = listOf(
            Box(
                id = 0,
                num = 1,
                balance = "1000",
                state = BoxState.READY,
                payout = "0"
            )
        )
    )

    CashboxTheme {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TableCard(table = sampleData)
            TableCard(table = sampleData.copy(status = TableStatus.OFFLINE))
        }
    }
}
