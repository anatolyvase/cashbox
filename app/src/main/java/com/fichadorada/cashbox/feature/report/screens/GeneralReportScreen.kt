package com.fichadorada.cashbox.feature.report.screens

import android.app.Activity
import android.content.Intent
import android.print.exportReportPdfAndShare
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fichadorada.cashbox.AuthActivity
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.print.ui.ReceiptPrinter
import com.fichadorada.cashbox.feature.report.presentation.ReportViewModel
import com.fichadorada.cashbox.feature.report.ui.DateTimeRangeMs
import com.fichadorada.cashbox.feature.report.ui.DateTimeRangeWheelField
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.MoneyFormatter

@Composable
fun GeneralReportRoute(api: CashierApi, onBack: () -> Unit) {
    val vm: ReportViewModel = viewModel(factory = ReportViewModel.factory(api))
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
        fetch = vm::fetchReport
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
    ) { inner ->
        LazyColumn(
            modifier = Modifier.padding(inner),
            verticalArrangement = Arrangement.spacedBy(16.dp),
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
                Box(Modifier.padding(horizontal = 12.dp)) {
                    SectionTitle(stringResource(R.string.statistics))
                }
            }
            item {
                KpiGrid(
                    isLoading = state.isLoading,
                    items = listOf(
                        KpiItem(
                            stringResource(R.string.total_income),
                            state.report.sumInAll,
                            accent = true
                        ),
                        KpiItem(stringResource(R.string.total_paid), state.report.sumOutAll),
                        KpiItem(
                            stringResource(R.string.pending_payment),
                            state.report.sumPayoutAllPend
                        ),
                        KpiItem(
                            stringResource(R.string.gross_total),
                            state.report.sumInAll - state.report.sumOutAll
                        ),
                        KpiItem(
                            stringResource(R.string.net_total),
                            state.report.sumInAll - (state.report.sumOutAll + state.report.sumPayoutAllPend)
                        ),
                    )
                )
            }
            item { Spacer(Modifier.height(64.dp)) }
        }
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
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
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
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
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
    Surface(
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DateTimeRangeWheelField(
                isDisabled = isDisabled,
                label = stringResource(R.string.select_period),
                value = range,
                onValueChange = onRangeChange
            )
        }
    }
}

data class KpiItem(val title: String, val value: Double, val accent: Boolean = false)

@Composable
private fun KpiGrid(isLoading: Boolean, items: List<KpiItem>) {
    Column(
        Modifier.padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items.chunked(1).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { item ->
                    KpiCard(
                        title = item.title,
                        value = item.value,
                        isLoading = isLoading,
                        accent = item.accent,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: Double,
    isLoading: Boolean,
    accent: Boolean,
    modifier: Modifier = Modifier
) {
    val bg =
        if (accent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val fg = if (value < 0.0) MaterialTheme.colorScheme.error else
        if (accent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = modifier.defaultMinSize(minHeight = 84.dp),
        shape = MaterialTheme.shapes.large,
        tonalElevation = if (accent) 2.dp else 1.dp,
        shadowElevation = if (accent) 0.dp else 1.dp,
        color = bg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, color = fg.copy(alpha = 0.9f), style = MaterialTheme.typography.labelLarge)
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .height(24.dp)
                        .fillMaxWidth(0.6f)
                        .background(fg.copy(alpha = 0.15f), shape = MaterialTheme.shapes.small)
                )
            } else {
                Text(
                    MoneyFormatter.formatCurrencyFull(value),
                    color = fg,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun BottomActionsBar(
    isLoading: Boolean,
    isPrintPending: Boolean,
    onPrint: () -> Unit,
    onShare: () -> Unit,
) {
    BottomAppBar(containerColor = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onShare,
                enabled = !isLoading,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.share))
            }
            Button(
                onClick = onPrint,
                enabled = !isLoading && !isPrintPending,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
            ) {
                if (isPrintPending) {
                    CircularProgressIndicator(
                        Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )

                } else Icon(Icons.Filled.Print, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.print))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GeneralReportScreenPreview() {
    CashboxTheme {
        GeneralReportScreen(onBack = {}, state = ReportViewModel.State(), fetch = { _ -> })
    }
}

