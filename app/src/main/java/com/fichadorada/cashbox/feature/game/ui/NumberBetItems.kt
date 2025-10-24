package com.fichadorada.cashbox.feature.game.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R

@Composable
fun NumberBetItems(
    modifier: Modifier,
    isDoubleZero: Boolean,
    selected: Set<String> = setOf(),
    toggleSelect: (String) -> Unit = {}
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
                    imageId = getImageId(it.toString()),
                    id = it.toString(),
                    selected = selected.contains(it.toString()),
                    onSelect = toggleSelect
                )
            }
        }

        item(span = { GridItemSpan(3) }) {
            Box() {
                Row(Modifier.align(Alignment.Center)) {
                    BetItem(
                        imageId = getImageId("0"),
                        id = "0",
                        selected = selected.contains("0"),
                        onSelect = toggleSelect
                    )
                    if (isDoubleZero) {
                        Spacer(Modifier.width(48.dp))
                        BetItem(
                            imageId = getImageId("00"),
                            id = "00",
                            selected = selected.contains("00"),
                            onSelect = toggleSelect
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NumberBetItemsPreview() {
    NumberBetItems(
        modifier = Modifier.fillMaxSize(),
        isDoubleZero = false,
        selected = setOf("1", "2"),
        toggleSelect = {}
    )
}

private fun getImageId(n: String): Int {
    return when (n) {
        "00" -> R.drawable.minimalitos_00
        "0" -> R.drawable.minimalitos_0
        "1" -> R.drawable.minimalitos_1
        "2" -> R.drawable.minimalitos_2
        "3" -> R.drawable.minimalitos_3
        "4" -> R.drawable.minimalitos_4
        "5" -> R.drawable.minimalitos_5
        "6" -> R.drawable.minimalitos_6
        "7" -> R.drawable.minimalitos_7
        "8" -> R.drawable.minimalitos_8
        "9" -> R.drawable.minimalitos_9
        "10" -> R.drawable.minimalitos_10
        "11" -> R.drawable.minimalitos_11
        "12" -> R.drawable.minimalitos_12
        else -> R.drawable.minimalitos_0
    }
}