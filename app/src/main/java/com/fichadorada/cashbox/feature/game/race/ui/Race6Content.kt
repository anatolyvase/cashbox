package com.fichadorada.cashbox.feature.game.race.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.ui.theme.CashboxTheme


@Preview(showBackground = true, device = NEXUS_5)
@Composable
fun Race6ContentPreview() {
    CashboxTheme {
        Race6Content(items = 6)
    }
}

enum class Mode {
    Multi2, Multi3
}


data class Selection(
    val first: Int? = null,
    val second: Int? = null,
    val third: Int? = null,
) {
    fun isComplete(mode: Mode): Boolean = when (mode) {
        Mode.Multi2 -> first != null && second != null
        Mode.Multi3 -> first != null && second != null && third != null
    }

    fun isEmpty(): Boolean {
        return first == null
    }

    fun isSolo(): Boolean {
        return first != null && second == null && third == null
    }

    fun isTrifecta(): Boolean {
        return first != null && second != null && third != null
    }

    fun isExacta(): Boolean {
        return first != null && second != null && third == null
    }

    fun toPretty(): String {
        if (first != null && second == null && third == null) {
            return "win_$first"
        }
        if (first != null && second != null && third == null) {
            return "exacta_${first}_${second}"
        }
        if (first != null && second != null && third != null) {
            return "trifecta_${first}_${second}_${third}"
        }
        return ""
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun Race6Content(
    modifier: Modifier = Modifier,
    items: Int = 6,
    initialMode: Mode = Mode.Multi2,
    onCombine: (list: List<Selection>) -> Unit = { },
    onConfirm: (selection: Selection) -> Unit = { _ -> }
) {
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val isWide = screenWidthDp >= 600

    var mode by rememberSaveable { mutableStateOf(initialMode) }
    var selection by rememberSaveable(
        stateSaver = Saver(
            save = { listOf(it.first, it.second, it.third) },
            restore = { Selection(it[0], it[1], it[2]) }
        )) { mutableStateOf(Selection()) }

    var activeSlot by rememberSaveable { mutableIntStateOf(1) }

    fun clearAll() {
        selection = Selection()
    }

    fun randomize() {
        val pool = (1..items).shuffled()
        selection = when (mode) {
            Mode.Multi2 -> selection.copy(first = pool[0], second = pool[1], third = null)
            Mode.Multi3 -> selection.copy(first = pool[0], second = pool[1], third = pool[2])
        }
    }

    fun generateWinCombo(item: Int, max: Int): List<Selection> {
        val list = mutableListOf<Selection>()

        for (i in 1..max) {
            if (item != i) {
                list.add(Selection(first = item, second = i))
            }
        }

        return list
    }

    fun generateTrifectaCombo(selection: Selection): List<Selection> {
        val numbs = listOf(selection.first, selection.second, selection.third)

        val set = linkedSetOf<Selection>()

        for (i in numbs.indices) {
            for (j in numbs.indices) {
                if (j == i) continue
                for (k in numbs.indices) {
                    if (k == i || k == j) continue

                    set.add(Selection(numbs[i], numbs[j], numbs[k]))
                }
            }
        }

        return set.toList()
    }

    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = if (isWide) 520.dp else 360.dp)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SegmentedHeader(
                mode = mode,
                multi2Count = 0,
                multi3Count = 0,
                onModeChange = {
                    mode = it
                    if (it == Mode.Multi2 && selection.third != null) selection =
                        selection.copy(third = null)
                }
            )


            BetsPicker(
                mode = mode,
                selection = selection,
                activeSlot = activeSlot,
                items = items,
                onModeChange = { mode = it },
                onSelectionChange = { selection = it },
                onActiveSlotChange = { activeSlot = it }
            )

            ControlPad(
                onClear = ::clearAll,
                onRandom = ::randomize,
                trifecta = mode == Mode.Multi3,
                isTrifectaComplete = selection.isComplete(Mode.Multi3),
                isExactaComplete = selection.isComplete(Mode.Multi2),
                isWinCombineComplete = selection.isSolo(),
                onConfirm = {
                    if (!selection.isEmpty()) {
                        onConfirm(selection)
                        clearAll()
                    }
                },
                onWinCombine = {
                    if (selection.isSolo()) {
                        val list = generateWinCombo(selection.first!!, items)
                        onCombine(list)
                        clearAll()
                    }
                },
                onExactaCombine = {
                    if (selection.isComplete(Mode.Multi2)) {
                        val init = Selection(selection.first, selection.second)
                        val mirrored = Selection(selection.second, selection.first)
                        onCombine(listOf(init, mirrored))
                        clearAll()
                    }
                },
                onTrifectaCombine = {
                    if (selection.isComplete(Mode.Multi3)) {
                        val list = generateTrifectaCombo(selection)
                        onCombine(list)
                        clearAll()
                    }
                },
                confirmEnabled = !selection.isEmpty()
            )
        }
    }
}

@Composable
private fun SelectionBar(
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

@Composable
private fun SlotChip(
    title: String,
    value: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            else Color.Transparent
        ),
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            2.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        enabled = true
    ) {
        if (selected) {

        }
        Text(
            if (value == null) "$title: —" else "$title: $value",
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun PositionColumn(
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
        Text(title, style = MaterialTheme.typography.titleMedium)
        NumberGrid(
            numbers = (1..items).toList(),
            selected = selected,
            disabled = disabled,
            onPick = onPick,
        )
    }
}

@Composable
private fun NumberGrid(
    numbers: List<Int>,
    selected: Int?,
    disabled: Set<Int>,
    onPick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (n in numbers.take(numbers.count() / 2)) {
                ToggleButton(
                    value = n,
                    selected = selected == n,
                    enabled = !disabled.contains(n) || selected == n,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    onSelect = { onPick(n) }
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (n in numbers.drop(numbers.count() / 2)) {
                ToggleButton(
                    value = n,
                    selected = selected == n,
                    enabled = !disabled.contains(n) || selected == n,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    onSelect = { onPick(n) }
                )
            }
        }
    }
}

@Composable
private fun ControlPad(
    trifecta: Boolean = false,
    onClear: () -> Unit,
    onRandom: () -> Unit,
    onConfirm: () -> Unit,
    onWinCombine: () -> Unit,
    onExactaCombine: () -> Unit,
    onTrifectaCombine: () -> Unit,
    isWinCombineComplete: Boolean = false,
    isTrifectaComplete: Boolean = false,
    isExactaComplete: Boolean = false,
    confirmEnabled: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                contentPadding = PaddingValues(horizontal = 5.dp, 2.dp),
                modifier = Modifier.weight(1f),
                onClick = onClear,
                shape = MaterialTheme.shapes.medium
            ) { Text(stringResource(R.string.clear)) }
            OutlinedButton(
                contentPadding = PaddingValues(horizontal = 5.dp, 2.dp),
                modifier = Modifier.weight(1f),
                onClick = onRandom,
                shape = MaterialTheme.shapes.medium
            ) { Text(stringResource(R.string.random)) }
            Button(
                contentPadding = PaddingValues(horizontal = 5.dp, 2.dp),
                modifier = Modifier.weight(1f),
                onClick = onConfirm,
                enabled = confirmEnabled,
                shape = MaterialTheme.shapes.medium
            ) { Text(stringResource(R.string.confirm)) }

        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                enabled = isExactaComplete,
                modifier = Modifier.weight(1f),
                onClick = onExactaCombine,
                shape = MaterialTheme.shapes.medium
            ) {
                Box() {
                    Icon(
                        modifier = Modifier.align(Alignment.Center),
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = null
                    )
                    if (trifecta) {
                        Text(
                            "2", modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .offset(x = 4.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(0.4f)
                        )
                    }
                }
            }
            if (trifecta) {
                OutlinedButton(
                    enabled = isTrifectaComplete,
                    modifier = Modifier.weight(1f),
                    onClick = onTrifectaCombine,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Box() {
                        Icon(
                            modifier = Modifier.align(Alignment.Center),
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = null
                        )
                        Text(
                            "3", modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .offset(x = 4.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(0.4f)
                        )
                    }
                }
            }
            OutlinedButton(
                enabled = isWinCombineComplete,
                modifier = Modifier.weight(1f),
                onClick = onWinCombine,
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    modifier = Modifier.rotate(-45f),
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
fun BetsPicker(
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


    AnimatedContent(targetState = mode, label = "bet-mode") { m ->
        when (m) {
            Mode.Multi2 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PositionColumn(
                    title = "1ST",
                    items = items,
                    selected = selection.first,
                    disabled = setOfNotNull(selection.second),
                    onPick = { togglePick(1, it) }
                )
                PositionColumn(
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

                    NumberGrid(
                        numbers = (1..items).toList(),
                        selected = selectedInActive,
                        disabled = usedByOthers,
                        onPick = ::handleNumberGridPick
                    )
                }
            }
        }
    }
}

private fun <T> setOfNotNull(vararg values: T?): Set<T> = values.filterNotNull().toSet()