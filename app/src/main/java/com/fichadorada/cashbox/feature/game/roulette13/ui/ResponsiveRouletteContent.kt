package com.fichadorada.cashbox.feature.game.roulette13.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.ui.SegmentedHeader
import com.fichadorada.cashbox.ui.theme.CashboxTheme

@Composable
fun ResponsiveRouletteContent(
    modifier: Modifier = Modifier,
    isDoubleZero: Boolean,
    mode: BetMode,
    skin: Skin = Skin.MINIMALITOS,
    items: Int = 12,
    selectedNumbers: Set<String>,
    selectedExtra: Set<String>,
    onToggleNumber: (String) -> Unit,
    onToggleExtra: (String) -> Unit,
    onModeChange: (BetMode) -> Unit,
) {
    val extras = if (skin == Skin.ANIMALITOS || skin == Skin.DEFAULT) setOf(
        Extra.ODD,
        Extra.HALF,
        Extra.COLORS,
        Extra.SECTORS,
        Extra.HALF_COLORS,
        Extra.DOZENS,
        Extra.MIRRORED
    ) else setOf(Extra.HALF, Extra.COLORS)


    BoxWithConstraints(modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp

        if (wide) {
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    Modifier.weight(1f),
                    tonalElevation = 1.dp,
                    shape = MaterialTheme.shapes.medium
                ) {
                    NumberBetItems(
                        items = items,
                        skin = skin,
                        modifier = Modifier.fillMaxSize(),
                        isDoubleZero = isDoubleZero,
                        selected = selectedNumbers,
                        toggleSelect = onToggleNumber
                    )
                }
                Surface(
                    Modifier.weight(1f),
                    tonalElevation = 1.dp,
                    shape = MaterialTheme.shapes.medium
                ) {
                    ExtrasPane(
                        selected = selectedExtra,
                        onToggle = onToggleExtra,
                        enabled = extras,
                    )
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                SegmentedHeader(
                    mode = mode,
                    numbersCount = selectedNumbers.size,
                    extraCount = selectedExtra.size,
                    onModeChange = onModeChange
                )
                AnimatedContent(targetState = mode, label = "bet-mode") { m ->
                    when (m) {
                        BetMode.Numbers -> NumberBetItems(
                            items = items,
                            skin = skin,
                            modifier = Modifier.weight(1f),
                            isDoubleZero = isDoubleZero,
                            selected = selectedNumbers,
                            toggleSelect = onToggleNumber
                        )

                        BetMode.Extra -> ExtrasPane(
                            selected = selectedExtra,
                            items = items,
                            enabled = extras,
                            onToggle = onToggleExtra
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = NEXUS_5)
@Composable
fun ResponsiveRouletteContentPreview() {
    CashboxTheme {
        ResponsiveRouletteContent(
            isDoubleZero = true,
            mode = BetMode.Numbers,
            items = 12,
            skin = Skin.ANIMALITOS,
            selectedNumbers = setOf("1", "2", "3"),
            selectedExtra = setOf("1", "2"),
            onToggleNumber = {},
            onToggleExtra = {},
            onModeChange = {}
        )
    }
}
