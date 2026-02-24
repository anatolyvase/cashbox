package com.fichadorada.cashbox.feature.tables.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.tables.models.Box
import com.fichadorada.cashbox.feature.tables.models.BoxState

data class BlockTarget(
    val box: Box,
    val tableName: String
)

@Composable
fun BlockDialog(
    target: BlockTarget,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val isBlocking = target.box.state != BoxState.LOCKED
    val actionText = if (isBlocking) "Lock" else "Unlock"
    val title = "$actionText box #${target.box.num} on table ${target.tableName}"
    val message =
        "Are you sure you want to $actionText this box? The user may not be able to use it."


    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(text = title, style = MaterialTheme.typography.titleMedium) },
        text = { Text(text = message) },
        confirmButton = {
            Button(

                onClick = onConfirm,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBlocking) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(text = actionText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = MaterialTheme.shapes.medium) {
                Text(text = stringResource(R.string.cancel))
            }
        }
    )
}