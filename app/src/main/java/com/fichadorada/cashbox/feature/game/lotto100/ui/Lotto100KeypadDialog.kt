package com.fichadorada.cashbox.feature.game.lotto100.ui

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.utils.hideSystemBars

@Composable
private fun Lotto100KeypadDialog(
    initial: Int = 0,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var buffer by remember(initial) { mutableStateOf(initial.toString().padStart(2, '0')) }
    val view = LocalView.current
    val activity = (view.context as Activity)

    fun handleDismiss() {
        hideSystemBars(activity)
        onDismiss()
    }


    Dialog(onDismissRequest = ::handleDismiss) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                Modifier
                    .padding(20.dp)
                    .widthIn(min = 280.dp, max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.enter_number),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = ::handleDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = null)
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.error,
                    tonalElevation = 0.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = display2(buffer),
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (row in listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { label ->
                                KeypadButton(
                                    label = label,
                                    modifier = Modifier.weight(1f),
                                    onClick = { buffer = pushDigit(buffer, label) },
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KeypadButton(
                            label = "C",
                            modifier = Modifier.weight(1f),
                            container = Color(0xFFE95748),
                            content = Color.White,
                            onClick = { buffer = "00" }
                        )
                        KeypadButton(
                            label = "0",
                            modifier = Modifier.weight(1f),
                            onClick = { buffer = pushDigit(buffer, "0") }
                        )
                        KeypadButton(
                            label = "OK",
                            modifier = Modifier.weight(1f),
                            container = Color(0xFF2EB872),
                            content = Color.White,
                            onClick = {
                                onConfirm(safeInt(buffer))
                                handleDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    modifier: Modifier = Modifier,
    container: Color = Color(0xFF2F80ED),
    content: Color = Color.White,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(64.dp)
            .shadow(6.dp, MaterialTheme.shapes.medium, clip = false),
        shape = MaterialTheme.shapes.medium,
        color = container,
        contentColor = content
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun display2(buf: String): String =
    if (buf.any { it.isDigit() }) buf.takeLast(2).padStart(2, '0') else "__"

private fun pushDigit(buf: String, digit: String): String {
    val clean = buf.filter { it.isDigit() }
    val next = (clean + digit).takeLast(2)
    return next.padStart(2, '0')
}

private fun safeInt(buf: String): Int =
    buf.filter { it.isDigit() }.takeLast(2).padStart(2, '0').toInt()


@Composable
fun Lotto100ScreenDialogHook(
    show: Boolean,
    initial: Int,
    hide: () -> Unit,
    onPicked: (Int) -> Unit
) {
    if (show) {
        Lotto100KeypadDialog(
            initial = initial,
            onDismiss = hide,
            onConfirm = onPicked
        )
    }
}