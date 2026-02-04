package com.fichadorada.cashbox.feature.game.race.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun NumberGrid(
    modifier: Modifier,
    numbers: List<Int>,
    selected: Int?,
    disabled: Set<Int>,
    onPick: (Int) -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (n in numbers.take(numbers.count() / 2)) {
                ToggleButton(
                    value = n,
                    selected = selected == n,
                    enabled = !disabled.contains(n) || selected == n,
                    modifier = Modifier.weight(1f),
                    onSelect = { onPick(n) }
                )
            }
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (n in numbers.drop(numbers.count() / 2)) {
                ToggleButton(
                    value = n,
                    selected = selected == n,
                    enabled = !disabled.contains(n) || selected == n,
                    modifier = Modifier.weight(1f),
                    onSelect = { onPick(n) }
                )
            }
        }
    }
}

@Preview
@Composable
fun NumberGridPreview() {
    NumberGrid(
        numbers = (1..6).toList(),
        selected = 1,
        disabled = setOf(2, 3),
        onPick = {},
        modifier = Modifier
    )
}