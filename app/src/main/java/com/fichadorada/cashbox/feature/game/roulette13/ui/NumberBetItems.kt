package com.fichadorada.cashbox.feature.game.roulette13.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R

enum class Skin {
    ANIMALITOS,
    MINIMALITOS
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
    val minColSize = if (isCompact) 96.dp else 52.dp
    val zerosSpan = if (isCompact) GridItemSpan(3) else GridItemSpan(6)

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = minColSize),
        contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 16.dp),
        verticalArrangement = Arrangement.SpaceAround,
        horizontalArrangement = Arrangement.SpaceAround,
        modifier = modifier
            .fillMaxSize()
    ) {
        items(arr.slice(1..items), key = { it }) { it ->
            Box() {
                BetItem(
                    modifier = Modifier
                        .align(Alignment.Center),
                    skin = skin,
                    imageId = getImageId(it.toString(), skin),
                    id = it.toString(),
                    selected = selected.contains(it.toString()),
                    onSelect = toggleSelect
                )
            }
        }

        item(span = { zerosSpan }) {
            Box() {
                Row(Modifier.align(Alignment.Center)) {
                    BetItem(
                        imageId = getImageId("0", skin),
                        id = "0",
                        skin = skin,
                        selected = selected.contains("0"),
                        onSelect = toggleSelect
                    )
                    if (isDoubleZero) {
                        val spacerWidth = if (isCompact) 48.dp else 114.dp
                        Spacer(Modifier.width(spacerWidth))
                        BetItem(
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
        skin = Skin.ANIMALITOS,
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