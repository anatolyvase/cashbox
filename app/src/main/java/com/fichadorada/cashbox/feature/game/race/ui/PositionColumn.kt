package com.fichadorada.cashbox.feature.game.race.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PositionColumn(
    modifier: Modifier = Modifier,
    title: String,
    items: Int = 6,
    selected: Int?,
    disabled: Set<Int>,
    onPick: (Int) -> Unit
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall)
        NumberGrid(
            numbers = (1..items).toList(),
            selected = selected,
            disabled = disabled,
            onPick = onPick,
            modifier = Modifier.weight(1f)
        )
    }
}