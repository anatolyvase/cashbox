package com.fichadorada.cashbox.feature.game.lotto100.ui

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.ui.theme.CashboxTheme

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun Lotto100ValueCounter(
    modifier: Modifier = Modifier,
    isRow: Boolean = false,
    value: Int,
    max: Int = 99,
    isCompact: Boolean = false,
    min: Int = 0,
    isSelected: Boolean,
    onDisplayClick: () -> Unit,
    onValueChange: (Int) -> Unit
) {

    fun increase() {
        val newValue = if (value == max) min else value + 1
        onValueChange(newValue)
    }

    fun decrease() {
        val newValue = if (value == min) max else value - 1
        onValueChange(newValue)
    }

    if (isRow) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Lotto100SelectedDisplay(
                Modifier.size(96.dp),
                onClick = onDisplayClick,
                value = value.toString().padStart(2, '0'),
                isSelected = isSelected,
            )
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier.width(if (isCompact) 96.dp else 160.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    onClick = { increase() }
                ) {
                    Icon(imageVector = Icons.Default.ArrowDropUp, contentDescription = null)
                }
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    onClick = { decrease() }) {
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                }
            }
        }
    } else
        Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            Lotto100SelectedDisplay(
                Modifier.size(96.dp),
                onClick = onDisplayClick,
                value = value.toString().padStart(2, '0'),
                isSelected = isSelected,
            )
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier.width(if (isCompact) 96.dp else 160.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    onClick = { increase() }
                ) {
                    Icon(imageVector = Icons.Default.ArrowDropUp, contentDescription = null)
                }
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    onClick = { decrease() }) {
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                }
            }
        }
}

@Preview(showBackground = true)
@Composable
fun CounterPreview() {
    CashboxTheme {
        Lotto100ValueCounter(value = 0, onValueChange = {}, onDisplayClick = {}, isSelected = false)
    }
}

@Composable
private fun Lotto100SelectedDisplay(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    value: String,
    isSelected: Boolean,
) {
    val bgColor = if (isSelected) Color(0xFFFFA500) else MaterialTheme.colorScheme.error
    val fgColor = Color.White

    val scale = remember { Animatable(1f) }

    LaunchedEffect(value) {
        scale.snapTo(1f)
        scale.animateTo(
            targetValue = 1.1f,
            animationSpec = tween(durationMillis = 100, easing = FastOutLinearInEasing)
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 100, easing = LinearOutSlowInEasing)
        )
    }

    Surface(
        modifier = modifier.graphicsLayer(scaleX = scale.value, scaleY = scale.value),
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = bgColor,
        contentColor = fgColor
    ) {
        Box(Modifier.fillMaxSize()) {
            Text(
                value,
                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}