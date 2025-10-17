package com.fichadorada.cashbox.feature.game.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun BetItem(
    imageId: Int,
    id: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onSelect: (id: Int) -> Unit
) {
    Surface(
        onClick = { onSelect(id) },
        tonalElevation = 0.dp,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.secondary else Color.Transparent,
        modifier = modifier.size(72.dp)
    ) {
        Image(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (selected) 8.dp else 0.dp),
            painter = painterResource(imageId),
            contentDescription = null
        )
    }
}