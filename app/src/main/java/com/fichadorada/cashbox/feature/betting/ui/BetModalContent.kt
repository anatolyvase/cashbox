package com.fichadorada.cashbox.feature.betting.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import com.fichadorada.cashbox.utils.MoneyFormatter
import kotlinx.coroutines.delay

@Composable
fun BetModalContent(
    state: BetViewModel.State = BetViewModel.State(),
    onClose: () -> Unit,
    hideDivideOption: Boolean = false,
    isEventsLoading: Boolean,
    isPrintPending: Boolean = false,
    setAmount: (Double) -> Unit = {},
    clearSelected: () -> Unit = {},
    fillToAmount: (BetWithValue, Int) -> Unit = { _, _ -> },
    onPlaceBets: () -> Unit = {},
    setDivide: (Boolean) -> Unit = {},
    remove: (Int) -> Unit = {},
    eventStartAt: Long,
    tir: String = "000000",
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary

    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()

    var tfv by remember {
        mutableStateOf(TextFieldValue(text = state.amount.toString()))
    }
    var selectedOnce by remember { mutableStateOf(false) }

    LaunchedEffect(state.amount) {
        if (!selectedOnce) {
            tfv = TextFieldValue(text = state.amount.toString())
        }
    }

    val parsed = tfv.text.toDoubleOrNull()
    val minValue = state.info.minValue
    val maxValue = state.info.maxValue

    val fixedBet = state.fixedBet
    val isFixedBet = fixedBet != null

    val amountError: String? = when {
        isFixedBet -> null
        tfv.text.isBlank() -> null
        parsed == null -> "Format error"
        parsed < minValue -> "Min: ${MoneyFormatter.formatCurrencyFull(minValue)}"
        parsed > maxValue -> "Max: ${MoneyFormatter.formatCurrencyFull(maxValue)}"
        else -> null
    }

    val totalValue = remember(state.selected) { state.selected.sumOf { it.value } }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            BetsHeaderRow(
                symbol = state.info.symbol,
                min = minValue,
                max = maxValue,
                onSurface = onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                OutlinedTextField(
                    value = if (fixedBet != null) TextFieldValue(fixedBet) else tfv,
                    readOnly = isFixedBet,
                    onValueChange = { v ->
                        if (isFixedBet) return@OutlinedTextField
                        val filtered = v.text
                            .replace(',', '.')
                            .filterIndexed { index, c ->
                                c.isDigit() || (c == '.' && v.text.indexOf(
                                    '.'
                                ) == index)
                            }
                        tfv = v.copy(text = filtered)
                    },
                    isError = amountError != null,
                    supportingText = {
                        Text(
                            text = amountError ?: "",
                            color = if (amountError != null) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    label = { Text(stringResource(R.string.amount)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (state.info.precision == 0) KeyboardType.Number else KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val parsed = tfv.text.toDoubleOrNull() ?: state.info.minValue
                            setAmount(parsed)
                            keyboardController?.hide()
                        }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { f ->
                            if (!isFixedBet && f.isFocused && !selectedOnce) {
                                selectedOnce = true
                                tfv = tfv.copy(selection = TextRange(0, tfv.text.length))
                            }
                        },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primary,
                        focusedLabelColor = primary,
                        focusedTextColor = onSurface,
                        unfocusedTextColor = onSurface
                    ),
                    shape = MaterialTheme.shapes.medium,
                    leadingIcon = {
                        Text(
                            state.info.symbol,
                            style = MaterialTheme.typography.titleSmall,
                            color = onSurface.copy(0.7f)
                        )
                    },
                )

                Spacer(Modifier.width(8.dp))

                TextButton(onClick = { clearSelected() }, shape = MaterialTheme.shapes.medium) {
                    Text(
                        stringResource(R.string.clear_receipt),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.selected.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    stringResource(R.string.empty_bets),
                                    color = onSurface.copy(0.6f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        val selected = state.selected.toList()

                        itemsIndexed(selected) { i, bet ->
                            SwipeableBetCard(
                                tir = tir,
                                data = bet,
                                eventStartAt = eventStartAt,
                                allowRightReveal = !isFixedBet && !state.isDivide && state.amount.toDouble() >= minValue,
                                targetAmount = state.amount.toDouble(),
                                onFillToAmount = { fillToAmount(it, i) },
                                onDelete = { remove(i) }
                            )
                        }
                        item { Spacer(Modifier.height(88.dp)) }
                    }
                }
            }

            val min = state.info.minValue
            val max = state.info.maxValue

            // A fixed stake can't be edited, so its limits are left to the server.
            val betsInRange = isFixedBet || state.selected.all { bet ->
                bet.value in min..max
            }

            val isPlaceBetEnabled =
                !state.isClosed &&
                        !isEventsLoading &&
                        state.selected.isNotEmpty() &&
                        !state.isBetPending &&
                        !isPrintPending &&
                        betsInRange

            BetsBottomBar(
                totalValue = totalValue,
                isDivide = state.isDivide,
                onDivideChange = setDivide,
                enabled = isPlaceBetEnabled,
                pending = isPrintPending,
                hideDivide = hideDivideOption || isFixedBet,
                onClick = {
                    onPlaceBets()
                },
            )
        }
    }
}

@Composable
private fun BetsHeaderRow(
    symbol: String,
    min: Double,
    max: Double,
    onSurface: Color,
) {
    Surface() {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LabeledChip(stringResource(R.string.receipt), "#")

            Spacer(Modifier.weight(1f))

            LabeledChip("Min", "$symbol $min")
            LabeledChip("Max", "$symbol $max")
        }
    }
}

@Composable
private fun BetsBottomBar(
    totalValue: Double,
    isDivide: Boolean,
    hideDivide: Boolean,
    onDivideChange: (Boolean) -> Unit,
    enabled: Boolean,
    pending: Boolean,
    onClick: () -> Unit,
) {
    Surface() {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.total_bet_value),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        MoneyFormatter.formatCurrencyFull(totalValue),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (!hideDivide) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.divide_amount),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(8.dp))
                        Switch(checked = isDivide, onCheckedChange = onDivideChange)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Button(
                enabled = enabled,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    Text(stringResource(R.string.place_bet_action))
                }
            }
        }
    }
}

@Preview
@Composable
fun BetModalContentPreview() {
    CashboxTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BetModalContent(
                eventStartAt = 0,
                onClose = {},
                tir = "123456",
                isEventsLoading = true
            )
        }
    }
}

