package com.fichadorada.cashbox.feature.game.roulette13.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.ui.theme.CashboxTheme

enum class Extra {
    ODD, DOZENS, SECTORS, HALF, COLORS, HALF_COLORS, MIRRORED
}

@Composable
fun ExtrasPane(
    selected: Set<String>,
    enabled: Set<Extra> = setOf(Extra.HALF, Extra.COLORS),
    items: Int = 12,
    onToggle: (String) -> Unit
) {

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (Extra.ODD in enabled)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExtraBetItem(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.odd),
                    isSelected = "Odd" in selected,
                    onSelect = { onToggle("Odd") }
                )
                ExtraBetItem(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.even),
                    isSelected = "Even" in selected,
                    onSelect = { onToggle("Even") }
                )
            }

        if (Extra.COLORS in enabled)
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

        if (Extra.DOZENS in enabled) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExtraBetItem(
                    modifier = Modifier.weight(1f),
                    text = "${stringResource(R.string.dozen)} 1",
                    isSelected = "doz1" in selected,
                    textStyle = MaterialTheme.typography.titleSmall,
                    onSelect = { onToggle("doz1") }
                )
                ExtraBetItem(
                    modifier = Modifier.weight(1f),
                    text = "${stringResource(R.string.dozen)} 2",
                    textStyle = MaterialTheme.typography.titleSmall,
                    isSelected = "doz2" in selected,
                    onSelect = { onToggle("doz2") }
                )
                ExtraBetItem(
                    modifier = Modifier.weight(1f),
                    text = "${stringResource(R.string.dozen)} 3",
                    textStyle = MaterialTheme.typography.titleSmall,
                    isSelected = "doz3" in selected,
                    onSelect = { onToggle("doz3") }
                )
            }
        }

        if (Extra.SECTORS in enabled) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "A",
                        contentColor = Color.White,
                        color = Color(0xFF4cb0cd),
                        isSelected = "sector_a" in selected,
                        onSelect = { onToggle("sector_a") }
                    )
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "B",
                        contentColor = Color.White,
                        color = Color(0xFF4cb0cd),
                        isSelected = "sector_b" in selected,
                        onSelect = { onToggle("sector_b") }
                    )
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "C",
                        contentColor = Color.White,
                        color = Color(0xFF4cb0cd),
                        isSelected = "sector_c" in selected,
                        onSelect = { onToggle("sector_c") }
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "D",
                        contentColor = Color.White,
                        color = Color(0xFF4cb0cd),
                        isSelected = "sector_d" in selected,
                        onSelect = { onToggle("sector_d") }
                    )
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "E",
                        contentColor = Color.White,
                        color = Color(0xFF4cb0cd),
                        isSelected = "sector_e" in selected,
                        onSelect = { onToggle("sector_e") }
                    )
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "F",
                        contentColor = Color.White,
                        color = Color(0xFF4cb0cd),
                        isSelected = "sector_f" in selected,
                        onSelect = { onToggle("sector_f") }
                    )
                }
            }
        }

        if (Extra.HALF in enabled) {
            val half = items / 2
            val leftRange = 1..half
            val rightRange = (half + 1)..items

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExtraBetItem(
                    modifier = Modifier.weight(1f),
                    text = "${leftRange.first}-${leftRange.last}",
                    isSelected = "half1" in selected,
                    onSelect = { onToggle("half1") }
                )
                ExtraBetItem(
                    modifier = Modifier.weight(1f),
                    text = "${rightRange.first}-${rightRange.last}",
                    isSelected = "half2" in selected,
                    onSelect = { onToggle("half2") }
                )
            }
        }

        if (Extra.HALF_COLORS in enabled) {
            val half = items / 2
            val leftRange = 1..half
            val rightRange = (half + 1)..items

            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFE53935),
                        contentColor = Color.White,
                        text = "${leftRange.first}-${leftRange.last} ${stringResource(R.string.red)}",
                        isSelected = "half1_red" in selected,
                        onSelect = { onToggle("half1_red") }
                    )
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFF333333),
                        contentColor = Color.White,
                        text = "${leftRange.first}-${leftRange.last} ${stringResource(R.string.black)}",
                        isSelected = "half1_black" in selected,
                        onSelect = { onToggle("half1_black") }
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFE53935),
                        contentColor = Color.White,
                        text = "${rightRange.first}-${rightRange.last} ${stringResource(R.string.red)}",
                        isSelected = "half2_red" in selected,
                        onSelect = { onToggle("half2_red") }
                    )
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFF333333),
                        contentColor = Color.White,
                        text = "${rightRange.first}-${rightRange.last} ${stringResource(R.string.black)}",
                        isSelected = "half2_black" in selected,
                        onSelect = { onToggle("half2_black") }
                    )
                }
            }
        }

        if (Extra.MIRRORED in enabled) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "12 & 21",
                        isSelected = "12_21" in selected,
                        onSelect = { onToggle("12_21") }
                    )
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "13 & 31",
                        isSelected = "13_31" in selected,
                        onSelect = { onToggle("13_31") }
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "23 & 32",
                        isSelected = "23_32" in selected,
                        onSelect = { onToggle("23_32") }
                    )
                    ExtraBetItem(
                        modifier = Modifier.weight(1f),
                        text = "11 & 22 & 33",
                        isSelected = "11_22_33" in selected,
                        onSelect = { onToggle("11_22_33") }
                    )
                }
            }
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
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        onClick = onSelect,
        modifier = modifier,
        color = if (isSelected) Color(0xFFFFA500) else color,
        contentColor = if (isSelected) Color.White else contentColor,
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
            Text(text, style = textStyle, maxLines = 1)
        }
    }
}

@Preview(showBackground = true, device = NEXUS_5, locale = "es")
@Composable
fun ExtrasPanePreview() {
    CashboxTheme {
        ExtrasPane(
            selected = setOf("1", "2"), onToggle = {}, enabled = setOf(
                Extra.ODD,
                Extra.HALF,
                Extra.COLORS,
                Extra.DOZENS,
                Extra.SECTORS,
                Extra.HALF_COLORS,
                Extra.MIRRORED
            )
        )
    }
}

