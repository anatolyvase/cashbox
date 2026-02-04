package com.fichadorada.cashbox.feature.game.race.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BetsPicker(
    modifier: Modifier = Modifier,
    mode: Mode,
    selection: Selection,
    activeSlot: Int,
    items: Int,
    onModeChange: (Mode) -> Unit,
    onSelectionChange: (Selection) -> Unit,
    onActiveSlotChange: (Int) -> Unit
) {

    fun togglePick(position: Int, value: Int) {
        val selection = when (position) {
            1 -> if (selection.first == value) selection.copy(first = null) else selection.copy(
                first = value
            )

            2 -> if (selection.second == value) selection.copy(second = null) else selection.copy(
                second = value
            )

            3 -> if (selection.third == value) selection.copy(third = null) else selection.copy(
                third = value
            )

            else -> selection
        }
        onSelectionChange(selection)
    }

    fun handleNumberGridPick(n: Int) {
        val selection = when (activeSlot) {
            1 -> selection.copy(first = if (selection.first == n) null else n)

            2 -> selection.copy(second = if (selection.second == n) null else n)

            3 -> selection.copy(third = if (selection.third == n) null else n)

            else -> return
        }
        onSelectionChange(selection)
    }

    fun handleSlotChange(slot: Int) {
        val newSlot = if (activeSlot == slot) {
            when (slot) {
                1 -> {
                    onSelectionChange(selection.copy(first = null)); 1
                }

                2 -> {
                    onSelectionChange(selection.copy(second = null)); 2
                }

                else -> {
                    onSelectionChange(selection.copy(third = null)); 3
                }
            }
        } else slot

        onActiveSlotChange(newSlot)
    }


    AnimatedContent(modifier = modifier, targetState = mode, label = "bet-mode") { m ->
        when (m) {
            Mode.Multi2 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PositionColumn(
                    modifier = Modifier.weight(1f),
                    title = "1ST",
                    items = items,
                    selected = selection.first,
                    disabled = setOfNotNull(selection.second),
                    onPick = { togglePick(1, it) }
                )
                PositionColumn(
                    modifier = Modifier.weight(1f),
                    title = "2ND",
                    items = items,
                    selected = selection.second,
                    disabled = setOfNotNull(selection.first),
                    onPick = { togglePick(2, it) }
                )
            }

            Mode.Multi3 -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    SelectionBar(
                        selection = selection,
                        activeSlot = activeSlot,
                        onSlotClick = ::handleSlotChange
                    )

                    val usedByOthers: Set<Int> = when (activeSlot) {
                        1 -> setOfNotNull(selection.second, selection.third)
                        2 -> setOfNotNull(selection.first, selection.third)
                        else -> setOfNotNull(selection.first, selection.second)
                    }
                    val selectedInActive = when (activeSlot) {
                        1 -> selection.first
                        2 -> selection.second
                        else -> selection.third
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NumberGrid(
                            numbers = (1..items).toList(),
                            selected = selectedInActive,
                            disabled = usedByOthers,
                            onPick = ::handleNumberGridPick,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}
