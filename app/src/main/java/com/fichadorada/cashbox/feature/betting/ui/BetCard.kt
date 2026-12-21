package com.fichadorada.cashbox.feature.betting.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.utils.MoneyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BetCard(tir: String, eventStartAt: Long, label: String = "", value: Double, multiplier: Number) {
    val formatted = MoneyFormatter.formatCurrencyFull(value)
    val possibleWinFormatted = MoneyFormatter.formatCurrencyFull((value * multiplier.toDouble()))
    val startDate = remember(eventStartAt) {
        val sdf = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault())
        sdf.format(Date(eventStartAt))
    }

    val specificLabel: String? =
        if (label.contains("quiniela") || label.contains("pale") || label.contains("tripleta") || label.contains(
                "trifecta"
            ) || label.contains("exacta") || label.contains("lucky") || (label.contains("win_") && !label.contains("sector"))
        ) {
            val (type, numbers) = parseBetWithType(label)
            "${type.capitalize(Locale.US)} (${numbers.joinToString(", ")})"
        } else if (label.contains("keno")) {
            val (type, numbers) = parseBetWithType(label)
            numbers.joinToString(";")
        } else if (label.startsWith("first-ball-color_") || label.startsWith("last-ball-color_")) {
            val (type, colors) = parseFirstLastColors(label)
            "${type.capitalize(Locale.US)} (${colors.joinToString("|")})"
        } else label

    Surface(
        Modifier.fillMaxWidth(),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column {
            Column(
                Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row() {
                    Box(
                        Modifier.background(
                            MaterialTheme.colorScheme.secondary,
                            shape = MaterialTheme.shapes.small
                        )
                    ) {
                        Text(
                            "#$tir",
                            modifier = Modifier.padding(12.dp, 2.dp),
                            color = MaterialTheme.colorScheme.onSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        "– $specificLabel",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.End
                    )
                }
                Row() {
                    Text(
                        "${stringResource(R.string.start_on)} $startDate",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "$formatted X$multiplier",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "${stringResource(R.string.possible_win)}: $possibleWinFormatted",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

private fun parseBetWithType(input: String): Pair<String, List<Int>> {
    val parts = input.lowercase().split("_")
    if (parts.size < 2) return "" to emptyList()
    val type = parts.first()
    val numbers = parts.drop(1).mapNotNull { it.toIntOrNull() }
    return type to numbers
}

private fun parseFirstLastColors(input: String): Pair<String, List<String>> {
    val parts = input.lowercase().split("_")
    if (parts.size < 2) return "" to emptyList()
    val prefix = parts.first()
    val type = if (prefix.startsWith("first")) "First" else "Last"
    val colors = parts.drop(1)
    return type to colors
}

