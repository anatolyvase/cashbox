package com.fichadorada.cashbox.feature.game.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.games.ui.RoundAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameBottomBar(
    onVariantClick: () -> Unit,
    onResults: () -> Unit,
) {


    BottomAppBar(
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundAction(
                    label = stringResource(R.string.bets),
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    onClick = onResults
                )

                Spacer(Modifier.width(88.dp))

                RoundAction(
                    label = stringResource(R.string.results),
                    icon = Icons.Outlined.Assessment,
                    onClick = onResults
                )
            }
        }
    }
}