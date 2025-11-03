package com.fichadorada.cashbox.feature.game.roulette13.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.utils.getRouletteNumColor

@Composable
fun BetItem(
    imageId: Int,
    id: String,
    skin: Skin = Skin.MINIMALITOS,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onSelect: (id: String) -> Unit
) {
    val size = if (skin == Skin.MINIMALITOS) 72.dp else 48.dp
    val borderColor = if (skin == Skin.MINIMALITOS) Color.Transparent else Color.Black

    Box(modifier = modifier) {
        Surface(
            onClick = { onSelect(id) },
            tonalElevation = 0.dp,
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier
                .size(size)
                .border(1.dp, borderColor, CircleShape)
        ) {
            Image(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (skin == Skin.MINIMALITOS) 0.dp else 4.dp),
                painter = painterResource(imageId),
                contentDescription = null
            )
            if (selected) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFFA500).copy(alpha = 0.6f))
                )
            }
        }

        if (skin == Skin.ANIMALITOS) {
            Row(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-5).dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    id,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier
                        .width(24.dp)
                        .height(16.dp)
                        .background(getRouletteNumColor(id), MaterialTheme.shapes.medium)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BetItemPreview() {
    BetItem(
        imageId = R.drawable.animalitos_0,
        id = "00",
        skin = Skin.ANIMALITOS,
        selected = false
    ) { }
}