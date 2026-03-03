package com.fichadorada.cashbox.feature.report.screens

import android.app.Activity
import android.content.Intent
import android.print.exportReportPdfAndShare
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Banknote
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.ChartArea
import com.composables.icons.lucide.ChartBar
import com.composables.icons.lucide.ChartNoAxesColumn
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.CreditCard
import com.composables.icons.lucide.Expand
import com.composables.icons.lucide.Hourglass
import com.composables.icons.lucide.Landmark
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.PiggyBank
import com.composables.icons.lucide.Printer
import com.composables.icons.lucide.Receipt
import com.composables.icons.lucide.Share
import com.composables.icons.lucide.TrendingUp
import com.composables.icons.lucide.WalletCards
import com.composables.icons.lucide.X
import com.fichadorada.cashbox.AuthActivity
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.print.ui.ReceiptPrinter
import com.fichadorada.cashbox.feature.report.presentation.ReportViewModel
import com.fichadorada.cashbox.feature.report.ui.DateTimeRangeMs
import com.fichadorada.cashbox.feature.report.ui.DateTimeRangeWheelField
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.MoneyFormatter
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GeneralReportRoute(onBack: () -> Unit) {
    val vm: ReportViewModel = koinViewModel()
    val state by vm.state

    val context = LocalContext.current

    fun navigateToAuth() {
        context.startActivity(Intent(context, AuthActivity::class.java))
        (context as? Activity)?.finish()
    }

    LaunchedEffect(state.isAuthError) {
        if (state.isAuthError) {
            navigateToAuth()
        }
    }

    LaunchedEffect(Unit) {
        vm.fetch()
    }

    GeneralReportScreen(
        onBack = onBack,
        state = state,
        onPrint = { vm.print(context) },
        onShare = {
            if (!state.isLoading) {
                val html = vm.buildReportHtml(context, state)
                exportReportPdfAndShare(context, html, context.getString(R.string.general_report))
            }
        },
        fetch = vm::fetch
    )
    ReceiptPrinter(vm.printJobs, onStarted = {
        vm.setIsPrintPending(false)
    })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralReportScreen(
    onBack: () -> Unit,
    state: ReportViewModel.State,
    onPrint: () -> Unit = {},
    onShare: () -> Unit = {},
    fetch: (range: DateTimeRangeMs) -> Unit
) {
    Scaffold(
        topBar = { GeneralReportTopBar(onBack = onBack) },
        bottomBar = {
            BottomActionsBar(
                isLoading = state.isLoading,
                isPrintPending = state.isPrintPending,
                onPrint = onPrint,
                onShare = onShare,
            )
        },
        snackbarHost = { SnackbarHost(remember { SnackbarHostState() }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { inner ->
        LazyColumn(
            modifier = Modifier.padding(inner),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                FilterCard(
                    isDisabled = state.isLoading,
                    range = state.dateRange,
                    onRangeChange = {
                        if (it.startMs != null && it.endMs != null) {
                            state.dateRange = it
                            fetch(it)
                        }
                    }
                )
            }

            item {
                ReportSection(
                    title = stringResource(R.string.general_report),
                    isLoading = state.isLoading,
                    items = listOf(
                        KpiItem(
                            stringResource(R.string.total_income),
                            state.report.sumInAll,
                            icon = Lucide.TrendingUp,
                            accent = true
                        ),
                        KpiItem(
                            stringResource(R.string.total_paid),
                            state.report.sumOutAll,
                            icon = Lucide.CreditCard
                        ),
                        KpiItem(
                            stringResource(R.string.net_total),
                            state.report.sumInAll - (state.report.sumOutAll + state.report.sumPayoutAllPend),
                            icon = Lucide.Landmark
                        ),
                        KpiItem(
                            stringResource(R.string.gross_total),
                            state.report.sumInAll - state.report.sumOutAll,
                            icon = Lucide.ChartNoAxesColumn
                        ),
                        KpiItem(
                            stringResource(R.string.pending_payment),
                            state.report.sumPayoutAllPend,
                            icon = Lucide.Hourglass
                        ),
                    )
                )
            }

            item {
                ReportSection(
                    title = stringResource(R.string.receipts_report),
                    isLoading = state.isLoading,
                    items = listOf(
                        KpiItem(
                            stringResource(R.string.total_income),
                            state.receipts.income,
                            icon = Lucide.TrendingUp,
                            accent = true
                        ),
                        KpiItem(
                            stringResource(R.string.bets),
                            state.receipts.total,
                            icon = Lucide.Banknote,
                        ),
                        KpiItem(
                            stringResource(R.string.total_paid),
                            state.receipts.payout,
                            icon = Lucide.CreditCard,
                        ),
                        KpiItem(
                            stringResource(R.string.pending_payment),
                            state.receipts.pending,
                            icon = Lucide.Hourglass,
                        ),
                        KpiItem(
                            stringResource(R.string.accepted),
                            state.receipts.accepted,
                            variant = KpiItemVariant.PLAIN,
                            icon = Lucide.Receipt,
                        ),
                        KpiItem(
                            stringResource(R.string.rejected),
                            state.receipts.rejected,
                            variant = KpiItemVariant.PLAIN,
                            icon = Lucide.X,
                        )
                    )
                )
            }

            item {
                if (state.tables != null) {
                    ReportSection(
                        title = stringResource(R.string.tables_report),
                        isLoading = state.isLoading,
                        items = listOf(
                            KpiItem(
                                stringResource(R.string.total_income),
                                state.tables.totalIncome,
                                icon = Lucide.TrendingUp,
                                accent = true
                            ),
                            KpiItem(
                                stringResource(R.string.total_paid),
                                state.tables.payout,
                                icon = Lucide.CreditCard,
                            ),
                            KpiItem(
                                stringResource(R.string.deposited_by_cashier),
                                state.tables.acceptedByCashier,
                                icon = Lucide.Receipt,
                            ),
                            KpiItem(
                                stringResource(R.string.deposited_by_table),
                                state.tables.acceptedByTable,
                                icon = Lucide.Receipt,
                            ),
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportSection(
    title: String,
    isLoading: Boolean,
    items: List<KpiItem>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle(text = title, modifier = Modifier.padding(horizontal = 16.dp))
        KpiGrid(isLoading = isLoading, items = items)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GeneralReportTopBar(onBack: () -> Unit) {
    Column {
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        Lucide.ArrowLeft,
                        tint = MaterialTheme.colorScheme.onSurface,
                        contentDescription = null,
                    )
                }
            },
            title = {
                Text(
                    stringResource(R.string.general_report),
                    fontWeight = FontWeight.SemiBold
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            )
        )
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = 0.5.dp
        )
    }
}

@Composable
private fun FilterCard(
    isDisabled: Boolean = false,
    range: DateTimeRangeMs,
    onRangeChange: (DateTimeRangeMs) -> Unit,
) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "rotation"
    )

    val sdf = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    val rangeSummary = remember(range) {
        if (range.startMs != null && range.endMs != null) {
            "${sdf.format(Date(range.startMs))} — ${sdf.format(Date(range.endMs))}"
        } else {
            ""
        }
    }

    Surface(
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Lucide.Calendar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.select_period),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (!isExpanded && rangeSummary.isNotEmpty()) {
                        Text(
                            rangeSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    Lucide.ChevronDown,
                    contentDescription = null,
                    modifier = Modifier.rotate(rotation)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DateTimeRangeWheelField(
                        isDisabled = isDisabled,
                        value = range,
                        locale = Locale.getDefault(),
                        onValueChange = {
                            onRangeChange(it)
                            isExpanded = false
                        }
                    )
                }
            }
        }
    }
}

enum class KpiItemVariant {
    CURRENCY,
    PLAIN
}

@Composable
private fun KpiGrid(isLoading: Boolean, items: List<KpiItem>) {
    Column(
        Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items.chunked(2).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { item ->
                    KpiCard(
                        title = item.title,
                        value = item.value,
                        icon = item.icon,
                        variant = item.variant,
                        isLoading = isLoading,
                        accent = item.accent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    modifier: Modifier = Modifier,
    title: String,
    value: Number,
    variant: KpiItemVariant = KpiItemVariant.CURRENCY,
    icon: ImageVector,
    isLoading: Boolean,
    accent: Boolean
) {
    val containerColor = if (accent) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    val contentColor = if (accent) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val valueColor = if (value.toDouble() < 0 && !isLoading) {
        MaterialTheme.colorScheme.error
    } else if (accent) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = contentColor.copy(alpha = 0.6f)
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = contentColor.copy(alpha = 0.6f)
                )
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .fillMaxWidth(0.6f)
                        .background(
                            color = contentColor.copy(alpha = 0.1f),
                            shape = MaterialTheme.shapes.extraSmall
                        )
                )
            } else {
                Text(
                    text = if (variant == KpiItemVariant.CURRENCY) MoneyFormatter.formatCurrencyFull(
                        value.toDouble()
                    ) else value.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = valueColor
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 16.dp)
                .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small)
        )
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun BottomActionsBar(
    isLoading: Boolean,
    isPrintPending: Boolean,
    onPrint: () -> Unit,
    onShare: () -> Unit,
) {
    Surface() {
        BottomAppBar(
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = onShare,
                    enabled = !isLoading,
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Lucide.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.share), fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onPrint,
                    enabled = !isLoading && !isPrintPending,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isPrintPending) {
                        CircularProgressIndicator(
                            Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            Lucide.Printer,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.print), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

data class KpiItem(
    val title: String,
    val value: Number,
    val variant: KpiItemVariant = KpiItemVariant.CURRENCY,
    val icon: ImageVector,
    val accent: Boolean = false
)

@Preview(showBackground = true)
@Composable
private fun GeneralReportScreenPreview() {
    CashboxTheme {
        GeneralReportScreen(
            onBack = {},
            state = ReportViewModel.State(isLoading = false),
            fetch = { _ -> })
    }
}
