package com.fichadorada.cashbox.feature.game.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R

@Composable
fun ExtrasPane(
    selected: Set<String>,
    onToggle: (String) -> Unit
) {

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ExtraBetItem(
                modifier = Modifier.weight(1f),
                text = "1-6",
                isSelected = "1-6" in selected,
                onSelect = { onToggle("1-6") }
            )
            ExtraBetItem(
                modifier = Modifier.weight(1f),
                text = "7-12",
                isSelected = "7-12" in selected,
                onSelect = { onToggle("7-12") }
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ExtraBetItem(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.black),
                color = Color(0xFF333333),
                contentColor = Color.White,
                isSelected = "Black" in selected,
                onSelect = { onToggle("Black") }
            )
            ExtraBetItem(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.red),
                color = Color(0xFFE53935),
                contentColor = Color.White,
                isSelected = "Red" in selected,
                onSelect = { onToggle("Red") }
            )
        }
    }
}

@Composable
fun ExtraBetItem(
    modifier: Modifier,
    text: String,
    color: Color = MaterialTheme.colorScheme.surface,
    isSelected: Boolean = false,
    onSelect: () -> Unit = {},
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        onClick = onSelect,
        modifier = modifier,
        color = if (isSelected) MaterialTheme.colorScheme.secondary else color,
        contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else contentColor,
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .height(48.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}