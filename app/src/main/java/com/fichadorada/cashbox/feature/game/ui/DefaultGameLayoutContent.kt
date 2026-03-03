package com.fichadorada.cashbox.feature.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.composables.icons.lucide.Lock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.TriangleAlert
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.ui.LargeCenterAction

data class GameHeaderUi(
    val gameId: Int,
    val gameName: String,
    val nextRoundId: String,
    val eventDate: String,
    val eventStartAt: Long,
)

data class GameLayoutUiState(
    val isRoundClosed: Boolean,
    val isLoading: Boolean,
    val selectedCount: Int,
    val header: GameHeaderUi,
)

data class GameLayoutActions(
    val onBack: () -> Unit,
    val onTimerEnd: () -> Unit,
    val onCloseBets: () -> Unit,
    val onBetsModalOpen: () -> Unit,
    val onScannerOpen: () -> Unit,
    val onReceiptsClick: () -> Unit,
    val onEventsClick: () -> Unit,
)

@Composable
fun DefaultGameLayoutContent(
    state: GameLayoutUiState,
    actions: GameLayoutActions,
    content: @Composable () -> Unit,
    betsModal: @Composable () -> Unit = {},
) {
    Box(Modifier.fillMaxSize()) {

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                GameTopBar(
                    onBack = actions.onBack,
                    onTimerEnd = actions.onTimerEnd,
                    onCloseBets = actions.onCloseBets,
                    nextRoundId = state.header.nextRoundId,
                    scheduledAtEpochMillis = state.header.eventStartAt,
                    eventDate = state.header.eventDate,
                    title = state.header.gameName
                )
            },
            floatingActionButton = {
                BetsFab(
                    count = state.selectedCount,
                    onClick = actions.onBetsModalOpen,
                    onLongPress = actions.onScannerOpen
                )
            },
            floatingActionButtonPosition = FabPosition.Center,
            bottomBar = {
                GameBottomBar(
                    onReceipts = actions.onReceiptsClick,
                    onResults = actions.onEventsClick,
                )
            }
        ) { inner ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
            ) {
                content()
            }
            betsModal()
        }

        if (state.isRoundClosed || state.isLoading) {
            BetsClosedOverlay()
        }
    }
}

@Composable
private fun BetsFab(
    count: Int,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    Box(modifier = Modifier.offset(y = 80.dp)) {
        BadgedBox(
            badge = {
                if (count > 0) {
                    Badge(
                        modifier = Modifier
                            .size(24.dp)
                            .offset(x = (-14).dp, y = 2.dp)
                    ) { Text(count.toString()) }
                }
            }
        ) {
            LargeCenterAction(
                icon = Lucide.Plus,
                onClick = onClick,
                onLongPress = onLongPress
            )
        }
    }
}

@Composable
private fun BetsClosedOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .zIndex(100f)
            .clickable(
                enabled = true,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {},
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(0.85f)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Lucide.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.bets_closed).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.bets_closed_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
