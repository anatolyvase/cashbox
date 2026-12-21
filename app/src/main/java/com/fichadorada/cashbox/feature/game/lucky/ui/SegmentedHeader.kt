package com.fichadorada.cashbox.feature.game.lucky.ui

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
import com.fichadorada.cashbox.feature.game.keno.screens.Mode

@Composable
fun SegmentedHeader(
    mode: Mode,
    generalCount: Int = 0,
    additionalCount: Int = 0,
    onModeChange: (mode: Mode) -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp).padding(top = 10.dp)
    ) {
        SegmentedButton(
            selected = mode == Mode.GENERAL,
            onClick = { onModeChange(Mode.GENERAL) },
            border = SegmentedButtonDefaults.borderStroke(Color.Transparent, 0.dp),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = MaterialTheme.shapes.medium,
            label = {
                Row {
                    Text(stringResource(R.string.general)); if (generalCount > 0) Spacer(
                    Modifier.width(
                        8.dp
                    )
                ); if (generalCount > 0) Badge {
                    Text(
                        "$generalCount"
                    )
                }
                }
            },
            icon = {}
        )
        Spacer(Modifier.width(8.dp))
        SegmentedButton(
            selected = mode == Mode.ADDITIONAL,
            onClick = { onModeChange(Mode.ADDITIONAL) },
            border = SegmentedButtonDefaults.borderStroke(Color.Transparent, 0.dp),
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = MaterialTheme.colorScheme.primary,
                activeContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = MaterialTheme.shapes.medium,
            label = {
                Row {
                    Text(stringResource(R.string.additional)); if (additionalCount > 0) Spacer(
                    Modifier.width(
                        8.dp
                    )
                ); if (additionalCount > 0) Badge {
                    Text(
                        "$additionalCount"
                    )
                }
                }
            },
            icon = {}
        )
    }
}