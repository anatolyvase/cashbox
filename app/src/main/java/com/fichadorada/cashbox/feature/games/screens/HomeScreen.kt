package com.fichadorada.cashbox.feature.games.screens

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Album
import com.composables.icons.lucide.Book
import com.composables.icons.lucide.LogOut
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Receipt
import com.composables.icons.lucide.ScanQrCode
import com.composables.icons.lucide.Settings
import com.fichadorada.cashbox.AuthActivity
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.games.presentation.GamesViewModel
import com.fichadorada.cashbox.feature.games.presentation.UserViewModel
import com.fichadorada.cashbox.feature.games.ui.BarcodeScannerView
import com.fichadorada.cashbox.feature.games.ui.GameListItem
import com.fichadorada.cashbox.feature.games.ui.Hero
import com.fichadorada.cashbox.feature.games.ui.HomeScreenButton
import com.fichadorada.cashbox.feature.receipts.screens.ScannedReceipt
import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.ui.LargeCenterAction
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(
    onGameClick: (Game) -> Unit = {},
    onReportClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onReceiptsClick: () -> Unit = {},
    onTablesClick: () -> Unit = {},
    onExit: () -> Unit = {}
) {
    val gamesVm: GamesViewModel = koinViewModel()
    val userVm: UserViewModel = koinViewModel()

    val gamesState by gamesVm.state
    val userState by userVm.state

    val context = LocalContext.current
    fun navigateToAuth() {
        context.startActivity(Intent(context, AuthActivity::class.java))
        (context as? Activity)?.finish()
    }

    LaunchedEffect(gamesState.isAuthError, userState.isAuthError) {
        if (gamesState.isAuthError || userState.isAuthError) {
            navigateToAuth()
        }
    }

    HomeScreen(
        userState = userState,
        gamesState = gamesState,
        onUserRefresh = userVm::refresh,
        onPinToggle = gamesVm::togglePin,
        onGamesRefresh = gamesVm::refresh,
        onSettingsClick = onSettingsClick,
        onGameClick = onGameClick,
        onTablesClick = onTablesClick,
        onReportClick = onReportClick,
        onReceiptsClick = onReceiptsClick,
        onExit = onExit
    )
}


@Composable
fun HomeScreen(
    userState: UserViewModel.State,
    gamesState: GamesViewModel.State,
    onUserRefresh: () -> Unit,
    onGamesRefresh: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onTablesClick: () -> Unit = {},
    onGameClick: (Game) -> Unit,
    onReceiptsClick: () -> Unit,
    onReportClick: () -> Unit,
    onExit: () -> Unit,
    onPinToggle: (id: String) -> Unit = {}
) {
    var showScanner by remember { mutableStateOf(false) }
    var receiptCode by remember { mutableStateOf<String?>(null) }

    if (showScanner) {
        BarcodeScannerView(
            onScanned = { raw ->
                val code = raw.trimStart('0').ifEmpty { null }
                showScanner = false
                receiptCode = code
            },
            onClose = { showScanner = false }
        )
        return
    }

    ScannedReceipt(id = receiptCode, onDismissRequest = {
        receiptCode = null
    })

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            LargeCenterAction(
                icon = Lucide.ScanQrCode,
                onClick = { showScanner = true })
        },
        topBar = { HomeTopBar(onExit = onExit, onSettings = onSettingsClick) }
    ) { innerPadding ->
//            gamesState.error != null -> ErrorState(innerPadding, gamesState.error, onGamesRefresh)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column() {
                    Hero(
                        username = userState.username,
                        balance = userState.balance,
                        isLoading = userState.isLoading,
                        onRefresh = onUserRefresh,
                        onOpenSettings = onSettingsClick,
                    )
                }
            }

            item {
                Column(
                    Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(stringResource(R.string.my_cashier))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        HomeScreenButton(
                            Lucide.Album,
                            stringResource(R.string.general_report),
                            onClick = onReportClick
                        )
                        Spacer(Modifier.weight(1f))
                        HomeScreenButton(
                            Lucide.Receipt,
                            stringResource(R.string.bets),
                            onClick = onReceiptsClick
                        )
                        Spacer(Modifier.weight(1f))
                        HomeScreenButton(
                            painterResource(R.drawable.game_roulette_pro),
                            stringResource(R.string.tables),
                            onClick = onTablesClick
                        )
                        Spacer(Modifier.weight(1f))
                        Spacer(Modifier.width(72.dp))
                    }
                }
            }

            item {
                Column(
                    Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader(
                        title = stringResource(R.string.games_title),
                        actionText = stringResource(R.string.refresh),
                        onAction = onGamesRefresh,
                        isActionDisabled = gamesState.isLoading
                    )
                }
            }

            when {
                gamesState.isLoading -> {
                    item {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }

                gamesState.error != null -> {
                    item {
                        ErrorState(innerPadding, gamesState.error, onGamesRefresh)
                    }
                }

                else -> {
                    items(gamesState.items.size) { idx ->
                        val game = gamesState.items[idx]
                        Box(
                            Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxSize()
                        ) {
                            GameListItem(
                                game = game,
                                onClick = { onGameClick(game) },
                                isPinned = game.id.toString() in gamesState.pinned,
                                onPinnedChange = { onPinToggle(game.id.toString()) }
                            )
                        }
                    }
                }
            }


            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    onExit: () -> Unit = {},
    onSettings: () -> Unit = {},
) {
    Column {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                actionIconContentColor = MaterialTheme.colorScheme.onSurface
            ),
            actions = {
                IconButton(onClick = onSettings) {
                    Icon(
                        imageVector = Lucide.Settings,
                        contentDescription = stringResource(R.string.settings)
                    )
                }

                IconButton(
                    onClick = onExit, colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    )
                ) {
                    Icon(
                        imageVector = Lucide.LogOut,
                        contentDescription = null
                    )
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String? = null,
    isActionDisabled: Boolean = false,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (actionText != null && onAction != null) {
            Text(
                actionText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clickable(enabled = !isActionDisabled) { onAction() }
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    CashboxTheme {
        HomeScreen(
            onGameClick = {},
            onUserRefresh = {},
            onGamesRefresh = {},
            gamesState = GamesViewModel.State(),
            userState = UserViewModel.State(),
            onReportClick = {},
            onReceiptsClick = {},
            onExit = {}
        )
    }
}

@Composable
private fun ErrorState(inner: PaddingValues, message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(inner)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.err_load_games), style = MaterialTheme.typography.titleMedium)
        Text(message, color = MaterialTheme.colorScheme.error)
        Button(
            onClick = onRetry,
            shape = MaterialTheme.shapes.medium
        ) { Text(stringResource(R.string.retry)) }
    }
}