package com.fichadorada.cashbox.feature.betting.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.utils.MoneyFormatter
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SwipeableBetCard(
    tir: String,
    data: BetWithValue,
    eventStartAt: Long,
    allowRightReveal: Boolean,
    targetAmount: Double,
    onFillToAmount: (bet: BetWithValue) -> Unit,
    onDelete: (bet: BetWithValue) -> Unit
) {
    val revealWidth = 88.dp
    val density = LocalDensity.current
    val revealPx = with(density) { revealWidth.toPx() }

    val rightDragExtent = 2.2f * revealPx
    val leftDragExtent = 2.0f * revealPx
    val openThreshold = 0.40f * revealPx
    val commitRightPx = 1.50f * revealPx
    val commitLeftPx = 1.35f * revealPx

    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    val diff = remember(data.value, targetAmount) { targetAmount - data.value }
    val (chipColor, chipEnabled) = when {
        diff > 0.0 -> Color(0xFF2E7D32) to true
        diff < 0.0 -> MaterialTheme.colorScheme.error to true
        else -> MaterialTheme.colorScheme.outlineVariant to false
    }

    fun beyondProgressRight(x: Float): Float =
        ((x - revealPx) / (commitRightPx - revealPx)).coerceIn(0f, 1f)

    fun beyondProgressLeft(x: Float): Float =
        (((-x) - revealPx) / (commitLeftPx - revealPx)).coerceIn(0f, 1f)

    suspend fun commitRightIfNeeded(): Boolean {
        if (!allowRightReveal || !chipEnabled) return false
        if (offsetX.value >= commitRightPx) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onFillToAmount(data)
            offsetX.animateTo(0f, tween(180))
            return true
        }
        return false
    }

    suspend fun commitLeftIfNeeded(): Boolean {
        if (-offsetX.value >= commitLeftPx) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onDelete(data)
            offsetX.animateTo(0f, tween(180))
            return true
        }
        return false
    }

    Box(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Row(
            Modifier
                .matchParentSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .width(revealWidth)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                val p = beyondProgressRight(offsetX.value)
                val fg =
                    if (chipEnabled) chipColor else MaterialTheme.colorScheme.onSurface.copy(0.5f)

                Text(
                    text = MoneyFormatter.formatCurrencyFull(diff),
                    style = MaterialTheme.typography.titleMedium,
                    color = fg,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .scale(1f + 0.08f * p)
                        .clickable(enabled = chipEnabled) {
                            onFillToAmount(data)
                            scope.launch { offsetX.animateTo(0f) }
                        }
                )
            }

            Box(
                Modifier
                    .width(revealWidth)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                val p = beyondProgressLeft(offsetX.value)
                IconButton(
                    onClick = {
                        onDelete(data)
                        scope.launch { offsetX.animateTo(0f) }
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .scale(1f + 0.08f * p)
                ) {
                    Icon(
                        modifier = Modifier.size(32.dp),
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Remove bet",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f + 0.15f * p)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput((allowRightReveal && chipEnabled), revealPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, drag ->
                            scope.launch {
                                val min = -leftDragExtent
                                val max =
                                    if (allowRightReveal && chipEnabled) rightDragExtent else 0f
                                val new = (offsetX.value + drag).coerceIn(min, max)
                                offsetX.snapTo(new)
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                if (commitRightIfNeeded()) return@launch
                                if (commitLeftIfNeeded()) return@launch

                                val shouldOpenRight =
                                    (allowRightReveal && chipEnabled) && offsetX.value > openThreshold
                                val shouldOpenLeft = -offsetX.value > openThreshold

                                val target = when {
                                    shouldOpenRight -> revealPx
                                    shouldOpenLeft -> -revealPx
                                    else -> 0f
                                }
                                offsetX.animateTo(target, tween(180))
                            }
                        }
                    )
                }
                .clip(MaterialTheme.shapes.medium),
            shadowElevation = 2.dp,
            shape = MaterialTheme.shapes.medium,
        ) {
            BetCard(
                tir = tir,
                eventStartAt = eventStartAt,
                label = data.label,
                value = data.value,
                multiplier = data.multiplier
            )
        }
    }
}