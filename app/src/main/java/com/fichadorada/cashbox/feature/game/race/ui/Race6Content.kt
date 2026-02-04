package com.fichadorada.cashbox.feature.game.race.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayoutContent
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import kotlinx.coroutines.flow.SharedFlow


@Preview(showBackground = true, device = NEXUS_5)
@Composable
fun Race6ContentPreview() {
    CashboxTheme {
        DefaultGameLayoutContent(
            isRoundClosed = false,
            isLoading = false,
        ) {
            Race6Content(items = 6)
        }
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

    fun generateWinCombo(item: Int, max: Int): List<Selection> {
        val list = mutableListOf<Selection>()

        for (i in 1..max) {
            if (item != i) {
                list.add(Selection(first = item, second = i))
            }
        }

        return list
    }

    fun generateReverse(item: Int, max: Int): List<Selection> {
        val list = ArrayList<Selection>((max - 1) * 2)
        for (i in 1..max) {
            if (i == item) continue
            list.add(Selection(first = item, second = i))
            list.add(Selection(first = i, second = item))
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
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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


            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BetsPicker(
                    modifier = Modifier.fillMaxHeight(),
                    mode = mode,
                    selection = selection,
                    activeSlot = activeSlot,
                    items = items,
                    onModeChange = { mode = it },
                    onSelectionChange = { selection = it },
                    onActiveSlotChange = { activeSlot = it }
                )
            }

            ControlPad(
                onClear = ::clearAll,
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
                onReverse = {
                    if (selection.isSolo()) {
                        val list = generateReverse(selection.first!!, items)
                        onCombine(list)
                        clearAll()
                    }
                },
                confirmEnabled = !selection.isEmpty()
            )
        }
    }
}

fun <T> setOfNotNull(vararg values: T?): Set<T> = values.filterNotNull().toSet()