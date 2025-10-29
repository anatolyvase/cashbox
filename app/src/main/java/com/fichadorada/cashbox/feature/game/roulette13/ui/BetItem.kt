package com.fichadorada.cashbox.feature.game.roulette13.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.fichadorada.cashbox.R

@Composable
fun BetItem(
    imageId: Int,
    id: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onSelect: (id: String) -> Unit
) {
    Surface(
        onClick = { onSelect(id) },
        tonalElevation = 0.dp,
        shape = CircleShape,
        color = Color.Transparent,
        modifier = modifier.size(72.dp)
    ) {
        Image(
            modifier = Modifier
                .fillMaxSize(),
            painter = painterResource(imageId),
            contentDescription = null
        )
        if (selected) {
            Box(Modifier.fillMaxSize().background(Color(0xFFFFA500).copy(0.6f)))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BetItemPreview() {
    BetItem(imageId = R.drawable.minimalitos_00, id = "00", selected = true) { }
}