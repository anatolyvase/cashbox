package com.fichadorada.cashbox.feature.game.ui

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode

@Composable
fun SegmentedHeader(
    mode: BetMode,
    numbersCount: Int,
    extraCount: Int,
    onModeChange: (BetMode) -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, start = 12.dp, end = 12.dp, bottom = 0.dp)
    ) {
        SegmentedButton(
            selected = mode == BetMode.Numbers,
            onClick = { onModeChange(BetMode.Numbers) },
            border = SegmentedButtonDefaults.borderStroke(Color.Transparent, 0.dp),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = MaterialTheme.shapes.medium,
            label = {
                Row {
                    Text(stringResource(R.string.numbers)); if (numbersCount > 0) Spacer(
                    Modifier.width(
                        8.dp
                    )
                ); if (numbersCount > 0) Badge {
                    Text(
                        "$numbersCount"
                    )
                }
                }
            },
            icon = {}
        )
        Spacer(Modifier.width(8.dp))
        SegmentedButton(
            selected = mode == BetMode.Extra,
            onClick = { onModeChange(BetMode.Extra) },
            border = SegmentedButtonDefaults.borderStroke(Color.Transparent, 0.dp),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = MaterialTheme.shapes.medium,
            label = {
                Row {
                    Text(stringResource(R.string.extra)); if (extraCount > 0) Spacer(
                    Modifier.width(
                        8.dp
                    )
                ); if (extraCount > 0) Badge {
                    Text(
                        "$extraCount"
                    )
                }
                }
            },
            icon = {}
        )
    }
}

