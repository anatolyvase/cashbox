package com.fichadorada.cashbox.feature.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.zIndex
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
                icon = Icons.Outlined.Add,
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
            .background(Color.Black.copy(alpha = 0.65f))
            .zIndex(1f)
            .clickable(
                enabled = true,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {},
    ) {
        Box(Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.bets_closed),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        ),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${stringResource(R.string.bets_closed_desc)}...",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    )
                }
            }
        }
    }
}