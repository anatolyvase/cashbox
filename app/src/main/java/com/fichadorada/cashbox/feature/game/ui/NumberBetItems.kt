package com.fichadorada.cashbox.feature.game.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R

@Composable
fun NumberBetItems(
    modifier: Modifier,
    selected: Set<Int> = setOf(),
    toggleSelect: (Int) -> Unit = {}
) {
    val arr = listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12)

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 96.dp),
        contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 16.dp),
        verticalArrangement = Arrangement.SpaceAround,
        horizontalArrangement = Arrangement.SpaceAround,
        modifier = modifier
            .fillMaxSize()
    ) {
        items(arr.slice(1..12), key = { it }) { it ->
            Box() {
                BetItem(
                    modifier = Modifier.align(Alignment.Center),
                    imageId = getImageId(it),
                    id = it,
                    selected = selected.contains(it),
                    onSelect = toggleSelect
                )
            }
        }

        item(span = { GridItemSpan(3) }) {
            Box() {
                BetItem(
                    modifier = Modifier.align(Alignment.Center),
                    imageId = getImageId(0),
                    id = 0,
                    selected = selected.contains(0),
                    onSelect = toggleSelect
                )
            }
        }
    }
}

private fun getImageId(n: Int): Int {
    return when (n) {
        0 -> R.drawable.minimalitos_0
        1 -> R.drawable.minimalitos_1
        2 -> R.drawable.minimalitos_2
        3 -> R.drawable.minimalitos_3
        4 -> R.drawable.minimalitos_4
        5 -> R.drawable.minimalitos_5
        6 -> R.drawable.minimalitos_6
        7 -> R.drawable.minimalitos_7
        8 -> R.drawable.minimalitos_8
        9 -> R.drawable.minimalitos_9
        10 -> R.drawable.minimalitos_10
        11 -> R.drawable.minimalitos_11
        12 -> R.drawable.minimalitos_12
        else -> R.drawable.minimalitos_0
    }
}