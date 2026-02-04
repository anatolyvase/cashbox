package com.fichadorada.cashbox.feature.game.race.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SegmentedHeader(
    mode: Mode,
    multi2Count: Int,
    multi3Count: Int,
    onModeChange: (mode: Mode) -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp)
    ) {
        SegmentedButton(
            selected = mode == Mode.Multi2,
            onClick = { onModeChange(Mode.Multi2) },
            border = SegmentedButtonDefaults.borderStroke(Color.Transparent, 0.dp),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = MaterialTheme.shapes.medium,
            label = {
                Row {
                    Text("Multy2"); if (multi2Count > 0) Spacer(
                    Modifier.width(
                        8.dp
                    )
                ); if (multi2Count > 0) Badge {
                    Text(
                        "$multi2Count"
                    )
                }
                }
            },
            icon = {}
        )
        Spacer(Modifier.width(8.dp))
        SegmentedButton(
            selected = mode == Mode.Multi3,
            onClick = { onModeChange(Mode.Multi3) },
            border = SegmentedButtonDefaults.borderStroke(Color.Transparent, 0.dp),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = MaterialTheme.shapes.medium,
            label = {
                Row {
                    Text("Multy3"); if (multi3Count > 0) Spacer(
                    Modifier.width(
                        8.dp
                    )
                ); if (multi3Count > 0) Badge {
                    Text(
                        "$multi3Count"
                    )
                }
                }
            },
            icon = {}
        )
    }
}