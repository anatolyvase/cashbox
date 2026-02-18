package com.fichadorada.cashbox.feature.game.roulette13.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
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

enum class Skin {
    ANIMALITOS,
    MINIMALITOS,
    DEFAULT,
}

@Composable
fun NumberBetItems(
    modifier: Modifier,
    isDoubleZero: Boolean,
    selected: Set<String> = setOf(),
    skin: Skin = Skin.MINIMALITOS,
    items: Int = 12,
    toggleSelect: (String) -> Unit = {}
) {
    val arr = (0..items).toList()

    val isCompact = items <= 12
    val columns = if (isCompact) 3 else 6
    val zerosSpan = if (isCompact) GridItemSpan(3) else GridItemSpan(6)

    BoxWithConstraints {
        val hPadding = 12.dp
        val vPadding = 8.dp
        val spacing = 6.dp

        val totalCells = items + 1
        val rows = ((totalCells + columns - 1) / columns).coerceAtLeast(1)

        val headerHeight = 56.dp

        val cellByWidth =
            (maxWidth - hPadding * 2 - spacing * (columns - 1)) / columns

        val availableGridHeight =
            (maxHeight - headerHeight - vPadding * 2).coerceAtLeast(0.dp)

        val cellByHeight =
            if (rows == 1) {
                availableGridHeight
            } else {
                (availableGridHeight - spacing * (rows - 1)) / rows
            }

        val cellSize = minOf(cellByWidth, cellByHeight)

        val cellModifier = Modifier.size(cellSize)

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(horizontal = hPadding, vertical = vPadding),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = modifier
                .fillMaxSize()
        ) {
            items(arr.slice(1..items), key = { it }) { it ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BetItem(
                        modifier = cellModifier,
                        skin = skin,
                        imageId = getImageId(it.toString(), skin),
                        id = it.toString(),
                        selected = selected.contains(it.toString()),
                        onSelect = toggleSelect
                    )
                }
            }

            item(span = { zerosSpan }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BetItem(
                        modifier = cellModifier,
                        imageId = getImageId("0", skin),
                        id = "0",
                        skin = skin,
                        selected = selected.contains("0"),
                        onSelect = toggleSelect
                    )

                    if (isDoubleZero) {
                        Spacer(Modifier.width(spacing))
                        BetItem(
                            modifier = cellModifier,
                            imageId = getImageId("00", skin),
                            id = "00",
                            skin = skin,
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
        items = 36,
        skin = Skin.DEFAULT,
        isDoubleZero = true,
        selected = setOf("1", "2"),
        toggleSelect = {}
    )
}

private fun getImageId(n: String, skin: Skin = Skin.MINIMALITOS): Int {
    val resName = when (skin) {
        Skin.ANIMALITOS -> "animalitos_${n}"
        else -> "minimalitos_${n}"
    }

    val resId = runCatching {
        R.drawable::class.java.getField(resName).getInt(null)
    }.getOrElse {
        if (skin == Skin.ANIMALITOS) R.drawable.animalitos_00 else R.drawable.minimalitos_00
    }

    return resId
}