package com.fichadorada.cashbox.feature.games.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameTopBar(
    nextRoundId: String,
    onBack: () -> Unit = {},
    onTimerEnd: () -> Unit = {},
    onCloseBets: () -> Unit = {},
    scheduledAtEpochMillis: Long,
    title: String = "Title",
) {
    val onTimerEndState = rememberUpdatedState(onTimerEnd)
    val onCloseBetsState = rememberUpdatedState(onCloseBets)

    val whenText = remember(scheduledAtEpochMillis) {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
        sdf.format(Date(scheduledAtEpochMillis))
    }

    var leftMs by remember(scheduledAtEpochMillis) {
        mutableLongStateOf((scheduledAtEpochMillis - System.currentTimeMillis()).coerceAtLeast(0))
    }

    var closeFired by remember(scheduledAtEpochMillis) { mutableStateOf(false) }
    var endFired by remember(scheduledAtEpochMillis) { mutableStateOf(false) }

    LaunchedEffect(scheduledAtEpochMillis) {
        while (true) {
            val now = System.currentTimeMillis()
            val left = (scheduledAtEpochMillis - now).coerceAtLeast(0)
            leftMs = left

            if (!closeFired && left in 1_000..5_000) {
                closeFired = true
                onCloseBetsState.value()
            }
            if (!endFired && left == 0L) {
                endFired = true
                onTimerEndState.value()
                break
            }

            val delayToNextTick = ((left % 1_000).let { if (it == 0L) 1_000L else it })
            delay(delayToNextTick)
        }
    }

    val leftText = remember(leftMs) { formatRemaining(leftMs) }

    TopAppBar(
        colors = topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    contentDescription = null,
                )
            }
        },
        title = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        stringResource(R.string.next_tir),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        nextRoundId,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        whenText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        leftText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        },
    )
}

private fun formatRemaining(ms: Long): String {
    if (ms <= 0L) return "now"
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return buildString {
        if (h > 0) append("${h}h ")
        if (m > 0 || h > 0) append(String.format("%02dm ", m))
        append(String.format("%02ds", s))
    }.trim()
}

@Preview(showBackground = true)
@Composable
private fun GameTopBarPreview() {
    CashboxTheme {
        GameTopBar(
            nextRoundId = "#000000",
            scheduledAtEpochMillis = System.currentTimeMillis() + 1000000
        )
    }
}