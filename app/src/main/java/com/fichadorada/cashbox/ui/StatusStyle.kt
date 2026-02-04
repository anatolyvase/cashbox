package com.fichadorada.cashbox.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.fichadorada.cashbox.R

data class StatusStyle(
    val text: String,
    val contentColor: Color,
    val containerColor: Color
)

@Composable
fun statusUi(status: String): StatusStyle {
    return when (status.lowercase()) {
        "paid" -> StatusStyle(
            stringResource(R.string.paid),
            MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
        )

        "not_paid" -> StatusStyle(
            stringResource(R.string.not_paid),
            MaterialTheme.colorScheme.onTertiaryContainer,
            MaterialTheme.colorScheme.tertiaryContainer
        )

        "win" -> StatusStyle(
            stringResource(R.string.win),
            MaterialTheme.colorScheme.onTertiaryContainer,
            MaterialTheme.colorScheme.tertiaryContainer
        )

        "rejected" -> StatusStyle(
            stringResource(R.string.rejected),
            MaterialTheme.colorScheme.onErrorContainer,
            MaterialTheme.colorScheme.errorContainer
        )

        "lost" -> StatusStyle(
            stringResource(R.string.lost),
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.surfaceVariant
        )

        "playing" -> StatusStyle(
            stringResource(R.string.playing),
            MaterialTheme.colorScheme.onPrimaryContainer,
            MaterialTheme.colorScheme.primaryContainer
        )

        else -> StatusStyle(
            stringResource(R.string.not_played),
            MaterialTheme.colorScheme.onPrimaryContainer,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        )
    }
}