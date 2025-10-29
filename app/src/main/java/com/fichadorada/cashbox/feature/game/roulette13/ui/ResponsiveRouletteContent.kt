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
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.ui.SegmentedHeader

@Composable
fun ResponsiveRouletteContent(
    modifier: Modifier = Modifier,
    isDoubleZero: Boolean,
    mode: BetMode,
    selectedNumbers: Set<String>,
    selectedExtra: Set<String>,
    onToggleNumber: (String) -> Unit,
    onToggleExtra: (String) -> Unit,
    onModeChange: (BetMode) -> Unit,
) {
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
                        onToggle = onToggleExtra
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
                            modifier = Modifier.fillMaxSize(),
                            isDoubleZero = isDoubleZero,
                            selected = selectedNumbers,
                            toggleSelect = onToggleNumber
                        )

                        BetMode.Extra -> ExtrasPane(
                            selected = selectedExtra,
                            onToggle = onToggleExtra
                        )
                    }
                }
            }
        }
    }
}