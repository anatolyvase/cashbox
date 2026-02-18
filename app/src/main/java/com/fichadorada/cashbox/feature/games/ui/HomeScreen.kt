package com.fichadorada.cashbox.feature.games.ui

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.AuthActivity
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.games.presentation.GamesViewModel
import com.fichadorada.cashbox.feature.games.presentation.PinnedGamesStore
import com.fichadorada.cashbox.feature.games.presentation.UserViewModel
import com.fichadorada.cashbox.feature.print.presentation.PrinterPrefs
import com.fichadorada.cashbox.feature.receipts.screens.ScannedReceipt
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.ui.LargeCenterAction
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.MoneyFormatter
import com.fichadorada.cashbox.utils.currentHour
import com.fichadorada.cashbox.utils.greetingResForHour
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun HomeRoute(
    api: CashierApi,
    pinnedGamesStore: PinnedGamesStore,
    onGameClick: (Game) -> Unit = {},
    onReportClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onReceiptsClick: () -> Unit = {},
    onExit: () -> Unit = {}
) {
    val gamesVm: GamesViewModel = viewModel(factory = GamesViewModel.factory(api, pinnedGamesStore))
    val userVm: UserViewModel = viewModel(factory = UserViewModel.factory(api))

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
        onPinToggle = gamesVm::togglePinned,
        onGamesRefresh = gamesVm::refresh,
        onSettingsClick = onSettingsClick,
        onGameClick = onGameClick,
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
    onGameClick: (Game) -> Unit,
    onReceiptsClick: () -> Unit,
    onReportClick: () -> Unit,
    onExit: () -> Unit,
    onPinToggle: (Int) -> Unit = {}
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
                icon = Icons.Filled.QrCodeScanner,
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
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        HomeScreenButton(
                            Icons.Filled.Book,
                            stringResource(R.string.general_report),
                            onClick = onReportClick
                        )
                        HomeScreenButton(
                            Icons.Filled.Receipt,
                            stringResource(R.string.bets),
                            onClick = onReceiptsClick
                        )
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
                                isPinned = game.id in gamesState.pinnedIds,
                                onPinnedChange = { onPinToggle(game.id) }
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
private fun HomeTopBar(onExit: () -> Unit = {}, onSettings: () -> Unit = {}) {
    Column {
        TopAppBar(
            title = { Text("SMART CASHIER", fontWeight = FontWeight.SemiBold) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            actions = {
                IconButton(
                    onClick = onSettings,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )

                ) {
                    Icon(
                        Icons.Default.Settings,
                        null,
                    )
                }
                IconButton(
                    onClick = onExit,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    )
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ExitToApp,
                        null,
                    )
                }
            }
        )
    }
}

@Composable
fun HomeScreenButton(icon: ImageVector, label: String, onClick: () -> Unit = {}) {
    Column(
        modifier = Modifier.width(72.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ElevatedButton(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            contentPadding = PaddingValues(0.dp),
            shape = CircleShape,
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 2.dp)
        ) {
            Icon(icon, null, modifier = Modifier.size(28.dp))
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun Hero(
    username: String = "unknown",
    isLoading: Boolean = true,
    balance: Double = 0.00,
    onOpenSettings: () -> Unit = {},
    onRefresh: () -> Unit = {}
) {
    val context = LocalContext.current

    var hasPrinter by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        hasPrinter = PrinterPrefs.getMac(context) != null
    }

    var greetingRes by remember { mutableIntStateOf(greetingResForHour(currentHour())) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            greetingRes = greetingResForHour(currentHour())
        }
    }

    val greeting = stringResource(greetingRes)

    val money = remember(balance) {
        MoneyFormatter.formatMoneyParts(balance, locale = Locale.US)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Box(
            Modifier
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(3.dp)
                                .background(MaterialTheme.colorScheme.background, CircleShape)
                                .fillMaxSize()
                        ) {
                            Icon(
                                Icons.Filled.Person, null,
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .fillMaxSize()
                            )
                        }
                    }
                    Column {
                        Text(
                            greeting,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                username,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.height(36.dp)) {
                        Text(
                            MoneyFormatter.getSymbol(),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(Modifier.width(8.dp))
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .height(32.dp)
                                    .fillMaxWidth(0.6f)
                                    .zIndex(1f)
                                    .background(
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f),
                                        shape = MaterialTheme.shapes.small
                                    )
                            )
                        } else {
                            Text(
                                money.major,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Black
                            )
                            money.minor?.let {
                                Text(
                                    ".$it",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Black,
                                    lineHeight = 32.sp
                                )
                            }
                        }
                    }
                    IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "Refresh",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (!hasPrinter) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSettings() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Column {
                                Text(
                                    stringResource(R.string.no_default_printer),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    stringResource(R.string.tap_to_select_printer),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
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