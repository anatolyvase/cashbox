package com.fichadorada.cashbox.feature.game.race.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.ui.theme.CashboxTheme

@Preview
@Composable
fun ToggleButtonPreview() {
    ToggleButton(value = 1)
}

@Composable
fun ToggleButton(
    modifier: Modifier = Modifier,
    value: Int,
    enabled: Boolean = true,
    selected: Boolean = false,
    onSelect: (value: Int) -> Unit = {}
) {
    val targetAlpha = if (selected) 1f else 0.35f
    val alpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(durationMillis = 140),
        label = "alpha"
    )

    val targetScale = if (selected) 1.06f else 1f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .scale(scale)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) { onSelect(value) }
    ) {
        Image(
            painter = painterResource(getDogImage(value)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .alpha(alpha)
                .fillMaxSize()
        )
    }
}

private fun getDogImage(value: Int): Int {
    return when (value) {
        1 -> R.drawable.dog1
        2 -> R.drawable.dog2
        3 -> R.drawable.dog3
        4 -> R.drawable.dog4
        5 -> R.drawable.dog5
        6 -> R.drawable.dog6
        7 -> R.drawable.dog7
        8 -> R.drawable.dog8
        else -> R.drawable.dog1
    }

}