package com.fichadorada.cashbox.feature.games.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pin
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.http.serialization.GameType
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import kotlinx.coroutines.launch

@Composable
fun GameListItem(
    game: Game,
    isPinned: Boolean,
    onClick: () -> Unit,
    onPinnedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()

    val offsetX = remember(game.id) { Animatable(0f) }
    val maxDragPx = with(androidx.compose.ui.platform.LocalDensity.current) { 140.dp.toPx() }
    val pinThresholdPx = with(androidx.compose.ui.platform.LocalDensity.current) { 90.dp.toPx() }

    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(MaterialTheme.shapes.large)
            .background(
                if (offsetX.value > 2f) MaterialTheme.colorScheme.primaryContainer
                else Color.Transparent
            )
    ) {
        if (offsetX.value > 2f) {
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = Lucide.Pin,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (isPinned) stringResource(R.string.unpin) else stringResource(R.string.pin),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        Surface(
            onClick = onClick,
            shape = MaterialTheme.shapes.large,
            shadowElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = offsetX.value }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        val next = (offsetX.value + delta).coerceIn(0f, maxDragPx)
                        scope.launch { offsetX.snapTo(next) }
                    },
                    onDragStopped = {
                        scope.launch {
                            val shouldPin = offsetX.value >= pinThresholdPx
                            if (shouldPin) {
                                onPinnedChange(!isPinned)
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            )
                        }
                    }
                )
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(
                    painter = painterResource(game.getIcon()),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = game.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        if (isPinned) {
                            Spacer(Modifier.width(10.dp))
                            Icon(
                                imageVector = Lucide.Pin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Lucide.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GameListItemPreview() {
    CashboxTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GameListItem(
                game = Game(
                    name = "Minimalitos",
                    id = 1,
                    gameType = GameType.ROULETTE13,
                    cntUnconfirmed = 0
                ),
                onClick = {},
                isPinned = false,
                onPinnedChange = {}
            )
            GameListItem(
                game = Game(
                    name = "Race6 Dogs",
                    id = 2,
                    gameType = GameType.RACE6,
                    cntUnconfirmed = 0
                ),
                onClick = {},
                isPinned = false,
                onPinnedChange = {}
            )
            GameListItem(
                game = Game(
                    name = "Keno",
                    id = 3,
                    gameType = GameType.KENO,
                    cntUnconfirmed = 0
                ),
                onClick = {},
                isPinned = true,
                onPinnedChange = {}
            )
        }
    }
}