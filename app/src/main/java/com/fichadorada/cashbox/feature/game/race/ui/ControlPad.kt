package com.fichadorada.cashbox.feature.game.race.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R

@Composable
fun ControlPad(
    trifecta: Boolean = false,
    onClear: () -> Unit,
    onReverse: () -> Unit,
    onConfirm: () -> Unit,
    onWinCombine: () -> Unit,
    onExactaCombine: () -> Unit,
    onTrifectaCombine: () -> Unit,
    isWinCombineComplete: Boolean = false,
    isTrifectaComplete: Boolean = false,
    isExactaComplete: Boolean = false,
    confirmEnabled: Boolean
) {
    Column(Modifier.height(100.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                contentPadding = PaddingValues(horizontal = 5.dp, 2.dp),
                modifier = Modifier.weight(1f),
                onClick = onClear,
                shape = MaterialTheme.shapes.medium
            ) { Text(stringResource(R.string.clear)) }
            Button(
                enabled = isWinCombineComplete,
                contentPadding = PaddingValues(horizontal = 5.dp, 2.dp),
                modifier = Modifier.weight(1f),
                onClick = onReverse,
                shape = MaterialTheme.shapes.medium
            ) { Text(stringResource(R.string.reverse)) }
            Button(
                onClick = onConfirm,
                contentPadding = PaddingValues(horizontal = 5.dp, 2.dp),
                enabled = confirmEnabled,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                    disabledContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.38f),
                    disabledContentColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.38f),
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(stringResource(R.string.confirm))
            }

        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = isExactaComplete,
                modifier = Modifier.weight(1f),
                onClick = onExactaCombine,
                shape = MaterialTheme.shapes.medium
            ) {
                Box() {
                    Icon(
                        modifier = Modifier.align(Alignment.Center),
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = null
                    )
                    if (trifecta) {
                        Text(
                            "2", modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .offset(x = 4.dp),
                        )
                    }
                }
            }
            if (trifecta) {
                Button(
                    enabled = isTrifectaComplete,
                    modifier = Modifier.weight(1f),
                    onClick = onTrifectaCombine,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Box() {
                        Icon(
                            modifier = Modifier.align(Alignment.Center),
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = null
                        )
                        Text(
                            "3",
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .offset(x = 4.dp),
                        )
                    }
                }
            }
            Button(
                enabled = isWinCombineComplete,
                modifier = Modifier.weight(1f),
                onClick = onWinCombine,
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    modifier = Modifier.rotate(-45f),
                    contentDescription = null
                )
            }
        }
    }
}