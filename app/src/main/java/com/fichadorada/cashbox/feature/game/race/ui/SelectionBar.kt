package com.fichadorada.cashbox.feature.game.race.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SelectionBar(
    selection: Selection,
    activeSlot: Int,
    onSlotClick: (Int) -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SlotChip(
            title = "1ST",
            value = selection.first,
            selected = activeSlot == 1,
            onClick = { onSlotClick(1) },
            modifier = Modifier.weight(1f)
        )
        SlotChip(
            title = "2ND",
            value = selection.second,
            selected = activeSlot == 2,
            onClick = { onSlotClick(2) },
            modifier = Modifier.weight(1f)
        )
        SlotChip(
            title = "3RD",
            value = selection.third,
            selected = activeSlot == 3,
            onClick = { onSlotClick(3) },
            modifier = Modifier.weight(1f)
        )
    }
}