package com.fichadorada.cashbox.feature.betting.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.betting.presentation.BetWithValue
import com.fichadorada.cashbox.feature.betting.utils.ReceiptPrinter
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.utils.MoneyFormatter

@Composable
fun BetModalContent(
    state: BetViewModel.State = BetViewModel.State(),
    onClose: () -> Unit,
    isPrintPending: Boolean = false,
    setAmount: (Double) -> Unit = {},
    clearSelected: () -> Unit = {},
    fillToAmount: (BetWithValue, Int) -> Unit = {_,_ ->},
    onPlaceBets: () -> Unit = {},
    setDivide: (Boolean) -> Unit = {},
    remove: (BetWithValue) -> Unit = {},
    eventStartAt: Long,
    tir: String = "000000",
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val onSurface = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary

    val listState = rememberLazyListState()
    var input by remember { mutableStateOf(state.amount.toString()) }

    LaunchedEffect(state.amount) {
        input = state.amount.toString()
    }

    val totalValue = remember(state.selected) { state.selected.sumOf { it.value } }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LabeledChip(stringResource(R.string.receipt), "#")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LabeledChip("Min", state.info.minValue.toString())
                    LabeledChip("Max", state.info.maxValue.toString())
                }
            }

            HorizontalDivider(Modifier, DividerDefaults.Thickness, color = onSurface.copy(0.08f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { newValue ->
                        val filtered = newValue
                            .replace(',', '.')
                            .filterIndexed { index, c ->
                                c.isDigit() || (c == '.' && newValue.indexOf('.') == index)
                            }
                        input = filtered
                    },
                    label = { Text(stringResource(R.string.amount)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val parsed = input.toDoubleOrNull() ?: state.info.minValue
                            setAmount(parsed)
                            keyboardController?.hide()
                        }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f),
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
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(vertical = 12.dp),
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
                                    color = onSurface.copy(0.6f)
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
                                allowRightReveal = !state.isDivide,
                                targetAmount = state.amount.toDouble(),
                                onFillToAmount = { fillToAmount(it, i) },
                                onDelete = { it -> remove(it) }
                            )
                        }
                        item { Spacer(Modifier.height(88.dp)) }
                    }
                }
            }

            HorizontalDivider(Modifier, DividerDefaults.Thickness, color = onSurface.copy(0.08f))
            Surface() {
                Column(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.divide_amount),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.weight(1f))
                        Switch(checked = state.isDivide, onCheckedChange = { setDivide(it) })
                    }
                    Row(
                        Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.total_bet_value),
                                style = MaterialTheme.typography.labelMedium,
                                color = onSurface.copy(0.7f)
                            )
                            Text(
                                MoneyFormatter.formatCurrencyFull(totalValue),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Button(
                            enabled = !state.isClosed && state.selected.isNotEmpty() && !state.isBetPending && !isPrintPending,
                            onClick = {
                                val parsed = input.toDoubleOrNull() ?: state.info.minValue
                                setAmount(parsed)
                                keyboardController?.hide()
                                onPlaceBets()
                            },

                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (state.isBetPending || isPrintPending) {
                                    CircularProgressIndicator(
                                        Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                                Text(stringResource(R.string.place_bet_action))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun BetModalContentPreview() {
    MaterialTheme {
        Surface {
            BetModalContent(
                eventStartAt = 0,
                onClose = {},
                tir = "123456",
            )
        }
    }
}

