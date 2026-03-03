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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.CreditCard
import com.composables.icons.lucide.EllipsisVertical
import com.composables.icons.lucide.History
import com.composables.icons.lucide.LayoutGrid
import com.composables.icons.lucide.Lock
import com.composables.icons.lucide.LockOpen
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.fichadorada.cashbox.R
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
    onBlock: (Box) -> Unit = {},
    onPayout: (Box) -> Unit = {},
    onUnlockStat: (Box) -> Unit = {}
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
                        imageVector = Lucide.LayoutGrid,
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
                            onBlock = { onBlock(player) },
                            onPayout = { onPayout(player) },
                            onUnlockStat = { onUnlockStat(player) }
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
    onUnlockStat: () -> Unit,
    onBlock: () -> Unit,
    onPayout: () -> Unit
) {
    val payoutAmount = box.payout.toDoubleOrNull() ?: 0.0
    val isLocked = box.state == BoxState.LOCKED
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = if (isLocked) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.05f) else Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Section 1: Player ID Badge
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = box.num.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                BoxStateDisplay(state = box.state)

                Text(
                    text = MoneyFormatter.formatCurrencyFull(box.balance.toDouble()),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (payoutAmount > 0) {
                    Text(
                        text = "${stringResource(R.string.payout)}: ${
                            MoneyFormatter.formatCurrencyFull(
                                payoutAmount
                            )
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionButton(
                    icon = Lucide.Plus,
                    contentDescription = "Top up",
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                    onClick = onTopUp
                )

                Box {
                    IconButton(onClick = { expanded = true }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Lucide.EllipsisVertical,
                            modifier = Modifier.size(20.dp),
                            contentDescription = "More options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.payout)) },
                            enabled = box.state == BoxState.BLOCKED_PAYOUT,
                            onClick = {
                                expanded = false
                                onPayout()
                            },
                            leadingIcon = {
                                Icon(
                                    Lucide.CreditCard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Unlock stat") },
                            enabled = box.state == BoxState.BLOCKED_STAT,
                            onClick = {
                                expanded = false
                                onUnlockStat()
                            },
                            leadingIcon = {
                                Icon(
                                    Lucide.LockOpen,
                                    contentDescription = null,
                                )
                            }
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.history)) },
                            onClick = {
                                expanded = false
                                onHistory()
                            },
                            leadingIcon = {
                                Icon(
                                    Lucide.History,
                                    contentDescription = null
                                )
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (isLocked) stringResource(R.string.unlock)
                                    else stringResource(R.string.lock)
                                )
                            },
                            onClick = {
                                expanded = false
                                onBlock()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isLocked) Lucide.LockOpen else Lucide.Lock,
                                    contentDescription = null,
                                    tint = if (isLocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxStateDisplay(modifier: Modifier = Modifier, state: BoxState) {
    val (color, label) = when (state) {
        BoxState.READY -> MaterialTheme.colorScheme.tertiary to stringResource(R.string.box_active)
        BoxState.BLOCKED_STAT -> MaterialTheme.colorScheme.error to stringResource(R.string.box_blocked_stat)
        BoxState.BLOCKED_PAYOUT -> MaterialTheme.colorScheme.primary to stringResource(R.string.box_blocked_payout)
        BoxState.IN_GAME -> MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.6f) to stringResource(R.string.box_betting)
        BoxState.LOCKED -> MaterialTheme.colorScheme.error to stringResource(R.string.box_blocked_by_cashier)

        BoxState.NOT_READY -> MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.6f) to "Unknown"
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            textAlign = TextAlign.Center,
            letterSpacing = 0.5.sp
        )
    }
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
        modifier = Modifier.size(40.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp)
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
            ),
            Box(
                id = 1,
                num = 2,
                balance = "1000",
                state = BoxState.IN_GAME,
                payout = "0"
            ),
            Box(
                id = 2,
                num = 3,
                balance = "20000000",
                state = BoxState.BLOCKED_PAYOUT,
                payout = "500"
            ),
            Box(
                id = 3,
                num = 4,
                balance = "1000",
                state = BoxState.BLOCKED_STAT,
                payout = "0"
            ),
            Box(
                id = 3,
                num = 4,
                balance = "1000",
                state = BoxState.LOCKED,
                payout = "0"
            )
        )
    )

    CashboxTheme() {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TableCard(table = sampleData)
        }
    }
}
