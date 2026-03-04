package com.fichadorada.cashbox.feature.tables.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.LayoutGrid
import com.composables.icons.lucide.Lucide
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.tables.models.BoxState
import com.fichadorada.cashbox.feature.tables.presentation.TablesViewModel
import com.fichadorada.cashbox.feature.tables.ui.BlockDialog
import com.fichadorada.cashbox.feature.tables.ui.BlockTarget
import com.fichadorada.cashbox.feature.tables.ui.TableCard
import com.fichadorada.cashbox.feature.tables.ui.TopUpDialog
import com.fichadorada.cashbox.feature.tables.ui.TopUpTarget
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun TablesRoute(onBack: () -> Unit) {
    val vm: TablesViewModel = koinViewModel()
    val state by vm.state

    TablesScreen(
        state = state,
        onBack = onBack,
        onRefresh = vm::refresh,
        onLock = vm::lock,
        onUnlock = vm::unlock,
        onWithdraw = vm::withdraw,
        onHistoryFetch = vm::history,
        onTopUp = vm::refill
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TablesScreen(
    state: TablesViewModel.State = TablesViewModel.State(),
    onBack: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onHistoryFetch: (id: Int, cnt: Int) -> Unit = { _, _ -> },
    onTopUp: (id: Int, amount: String) -> Unit = { _, _ -> },
    onWithdraw: (id: Int, amount: String) -> Unit = { _, _ -> },
    onLock: (id: String) -> Unit = {},
    onUnlock: (id: String) -> Unit = {}
) {
    var topUpTarget by remember { mutableStateOf<TopUpTarget?>(null) }
    var blockTarget by remember { mutableStateOf<BlockTarget?>(null) }
    var historyTarget by remember { mutableStateOf<HistoryTarget?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                title = {
                    Text(stringResource(R.string.tables), fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Lucide.ArrowLeft, contentDescription = null)
                    }
                },
            )
        }
    ) { inner ->
        Column(Modifier.padding(inner)) {
            PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                if (state.items.isEmpty() && !state.isLoading) {
                    EmptyTablesState()
                } else {
                    LazyColumn(
                        Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.items) { table ->
                            TableCard(
                                table = table,
                                onPayout = { box -> onWithdraw(box.id, box.payout) },
                                onTopUp = { box -> topUpTarget = TopUpTarget(box, table.name) },
                                onHistory = { box -> historyTarget = HistoryTarget(box.id, box.num) },
                                onBlock = { box -> blockTarget = BlockTarget(box, table.name) }
                            )
                        }
                    }
                }
            }
        }

        topUpTarget?.let {
            TopUpDialog(
                target = it,
                buttons = state.topUpButtons,
                onDismiss = { topUpTarget = null },
                onConfirm = { amount ->
                    onTopUp(it.box.id, amount)
                    topUpTarget = null
                }
            )
        }

        blockTarget?.let {
            BlockDialog(
                target = it,
                onDismiss = { blockTarget = null },
                onConfirm = {
                    when (it.box.state) {
                        BoxState.LOCKED -> onUnlock(it.box.id.toString())
                        else -> onLock(it.box.id.toString())
                    }
                    blockTarget = null
                }
            )
        }

        BoxHistoryModal(
            target = historyTarget,
            data = state.boxHistory,
            isLoading = state.isPending,
            onClose = { historyTarget = null },
            onFetch = onHistoryFetch,
        )
    }
}

@Composable
private fun EmptyTablesState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Lucide.LayoutGrid,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.outlineVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.no_tables_found),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.refresh_suggestion),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TablesScreenPreview() {
    CashboxTheme {
        TablesScreen()
    }
}
