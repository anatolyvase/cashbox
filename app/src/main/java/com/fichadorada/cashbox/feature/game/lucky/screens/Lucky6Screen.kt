package com.fichadorada.cashbox.feature.game.lucky.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Trash2
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
import com.fichadorada.cashbox.feature.game.keno.screens.Mode
import com.fichadorada.cashbox.feature.game.lucky.ui.SegmentedHeader
import com.fichadorada.cashbox.feature.game.presentation.GameViewModel
import com.fichadorada.cashbox.feature.game.roulette13.screens.Bet
import com.fichadorada.cashbox.feature.game.roulette13.screens.BetMode
import com.fichadorada.cashbox.feature.game.ui.DefaultGameLayout
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun Lucky6Screen(
    gameId: Int,
    alias: String = "",
    gameName: String,
    onBack: () -> Unit,
    onReceiptsClick: () -> Unit = {},
    onEventsClick: () -> Unit = {}
) {
    val vm: BetViewModel = koinViewModel()
    val gameVm: GameViewModel = koinViewModel()
    val gameState = gameVm.state.value

    val state = vm.state.collectAsState().value

    var mode by remember { mutableStateOf(Mode.GENERAL) }

    var selectedNumbers by remember { mutableStateOf(setOf<Int>()) }
    var selectedMode by remember { mutableIntStateOf(0) } // 0 - Normal, 1 - First 5

    var firstBallColors by remember { mutableStateOf(setOf<Lucky6Color>()) }
    var lastBallColors by remember { mutableStateOf(setOf<Lucky6Color>()) }

    fun toggleNumber(num: Int) {
        if (selectedMode == 1) {
            vm.addToSelected(
                Bet(
                    label = "ball-in-first-five_$num",
                    multiplier = 8
                ), BetMode.Extra
            )
            return;
        }

        if (selectedNumbers.contains(num)) {
            selectedNumbers = selectedNumbers - num
        } else if (selectedNumbers.size < 10) {
            selectedNumbers = selectedNumbers + num
        }
    }

    fun multiplierByCount(count: Int): Double =
        when (count) {
            1 -> 7.2
            2 -> 3.6
            4 -> 1.8
            else -> 0.0
        }

    fun colorCode(color: Lucky6Color): String =
        color.name.lowercase()

    fun buildColorBetLabel(prefix: String, colors: Set<Lucky6Color>): String {
        return prefix + "_" + colors
            .sortedBy { it.ordinal }
            .joinToString("_") { colorCode(it) }
    }

    fun removeOldColorBet(prefix: String) {
        state.selected
            .filter { it.mode == BetMode.Extra && it.label.startsWith("${prefix}_") }
            .forEach {
                vm.toggleSelect(
                    Bet(
                        label = it.label,
                        multiplier = it.multiplier
                    ),
                    BetMode.Extra
                )
            }
    }

    fun handleColorBetChange(
        prefix: String,
        current: Set<Lucky6Color>,
        color: Lucky6Color,
        onChange: (Set<Lucky6Color>) -> Unit
    ) {
        val next = if (current.contains(color)) {
            current - color
        } else {
            current + color
        }

        if (next.size > 4) return

        removeOldColorBet(prefix)
        onChange(next)

        if (next.size in setOf(1, 2, 4)) {
            vm.addToSelected(
                Bet(
                    label = buildColorBetLabel(prefix, next),
                    multiplier = multiplierByCount(next.size)
                ),
                BetMode.Extra
            )
        }
    }

    fun handleSelectFirstBallColor(color: Lucky6Color) {
        handleColorBetChange(
            prefix = "first-ball-color",
            current = firstBallColors,
            color = color,
            onChange = { firstBallColors = it }
        )
    }

    fun handleSelectLastBallColor(color: Lucky6Color) {
        handleColorBetChange(
            prefix = "last-ball-color",
            current = lastBallColors,
            color = color,
            onChange = { lastBallColors = it }
        )
    }


    fun handleConfirm() {
        val count = selectedNumbers.size

        if (count !in 6..10) return

        vm.addToSelected(
            Bet(
                label = "lucky${count}_${selectedNumbers.joinToString("_")}",
                multiplier = 10000
            ), BetMode.Extra
        )

        selectedNumbers = emptySet()
    }

    fun getNumbersByColor(color: Lucky6Color): Set<Int> {
        return (1..48)
            .filter { getLuckyColor(it) == color }
            .toSet()
    }

    fun handleClear() {
        selectedNumbers = emptySet()
        firstBallColors = emptySet()
        lastBallColors = emptySet()
        removeOldColorBet("first-ball-color")
        removeOldColorBet("last-ball-color")
    }

    val selectedExtra =
        state.selected.filter { it.mode === BetMode.Extra }.map { it -> it.label }
            .toSet()

    DefaultGameLayout(
        betsVm = vm,
        printJobs = vm.printJobs,
        onClear = {
            firstBallColors = emptySet()
            lastBallColors = emptySet()
        },
        gameState = gameState,
        gameId = gameId,
        gameName = gameName,
        onBack = onBack,
        onReceiptsClick = onReceiptsClick,
        onFetchEvents = gameVm::fetchEvents,
        alias = alias,
        onEventsClick = onEventsClick
    ) {
        SegmentedHeader(mode, 0, 0, { it -> mode = it })

        AnimatedContent(targetState = mode, label = "bet-mode") { m ->
            when (m) {
                Mode.GENERAL -> Lucky6Content(
                    selectedNumbers = selectedNumbers,
                    onNumberClick = ::toggleNumber,
                    selectedMode = selectedMode,
                    onModeChange = { selectedMode = it },
                    onConfirm = ::handleConfirm,
                    onClearClick = ::handleClear,
                    onColorSelect = { color ->
                        selectedNumbers = getNumbersByColor(color)
                        handleConfirm()
                    },
                    firstBallColors = firstBallColors,
                    lastBallColors = lastBallColors,
                    onFirstBallColorSelect = ::handleSelectFirstBallColor,
                    onLastBallColorSelect = ::handleSelectLastBallColor
                )

                Mode.ADDITIONAL -> Column(
                    Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Lucky6Extras(selected = selectedExtra, onToggle = {
                        vm.toggleSelect(
                            Bet(
                                label = it.code,
                                multiplier = 1.8,
                            ),
                            BetMode.Extra
                        )
                    })
                }
            }
        }
    }
}


enum class Lucky6ExtraGroup {

    FIRST_BALL,

    LAST_BALL,

    FIRST_FIVE

}

enum class Lucky6Extra(

    val code: String,

    val labelResId: Int,

    val group: Lucky6ExtraGroup

) {

    FIRST_EVEN("first_ball_is_even", R.string.first_ball_is_even, Lucky6ExtraGroup.FIRST_BALL),

    FIRST_ODD("first_ball_is_odd", R.string.first_ball_is_odd, Lucky6ExtraGroup.FIRST_BALL),

    LAST_EVEN("last_ball_is_even", R.string.last_ball_is_even, Lucky6ExtraGroup.LAST_BALL),

    LAST_ODD("last_ball_is_odd", R.string.last_ball_is_odd, Lucky6ExtraGroup.LAST_BALL),

    FIRST_FIVE_EVEN("first_five_even_leading", R.string.first_five_even_leading, Lucky6ExtraGroup.FIRST_FIVE),

    FIRST_FIVE_ODD("first_five_odd_leading", R.string.first_five_odd_leading, Lucky6ExtraGroup.FIRST_FIVE),

    FIRST_FIVE_SUM_ABOVE_122_5("first_five_sum_more_122.5", R.string.first_five_sum_more_122_5, Lucky6ExtraGroup.FIRST_FIVE),

    FIRST_FIVE_SUM_BELOW_122_5("first_five_sum_less_122.5", R.string.first_five_sum_less_122_5, Lucky6ExtraGroup.FIRST_FIVE),

    FIRST_ABOVE_24_5("first_ball_larger_24.5", R.string.first_ball_larger_24_5, Lucky6ExtraGroup.FIRST_BALL),

    FIRST_BELOW_24_5("first_ball_smaller_24.5", R.string.first_ball_smaller_24_5, Lucky6ExtraGroup.FIRST_BALL),

    LAST_ABOVE_24_5("last_ball_larger_24.5", R.string.last_ball_larger_24_5, Lucky6ExtraGroup.LAST_BALL),

    LAST_BELOW_24_5("last_ball_smaller_24.5", R.string.last_ball_smaller_24_5, Lucky6ExtraGroup.LAST_BALL),

}

@Composable
fun Lucky6Extras(
    selected: Set<String> = emptySet(),
    onToggle: (Lucky6Extra) -> Unit = {}
) {
    val grouped = Lucky6Extra.entries.groupBy { it.group }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        grouped.forEach { (group, items) ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                Text(
                    text = when (group) {
                        Lucky6ExtraGroup.FIRST_BALL -> stringResource(R.string.extra_group_first_ball)
                        Lucky6ExtraGroup.LAST_BALL -> stringResource(R.string.extra_group_last_ball)
                        Lucky6ExtraGroup.FIRST_FIVE -> stringResource(R.string.extra_group_first_five)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                items.forEach {
                    val isSelected = selected.contains(it.code)

                    Surface(
                        onClick = { onToggle(it) },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .height(48.dp)
                            .fillMaxWidth(),
                        color = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface,
                        contentColor = if (isSelected)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSurface,
                        tonalElevation = if (isSelected) 2.dp else 0.dp
                    ) {
                        Row(
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(it.labelResId),
                                modifier = Modifier.weight(1f)
                            )

                            if (isSelected) {
                                Icon(
                                    imageVector = Lucide.Check,
                                    modifier = Modifier.size(18.dp),
                                    contentDescription = null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun getLuckyColor(index: Int): Lucky6Color {
    val colors = Lucky6Color.entries.toTypedArray()
    return colors[(index - 1) % colors.size]
}

@Composable
fun Lucky6Content(
    firstBallColors: Set<Lucky6Color>,
    lastBallColors: Set<Lucky6Color>,
    onFirstBallColorSelect: (Lucky6Color) -> Unit,
    onLastBallColorSelect: (Lucky6Color) -> Unit,
    selectedNumbers: Set<Int>,
    onNumberClick: (Int) -> Unit,
    onColorSelect: (Lucky6Color) -> Unit,
    selectedMode: Int,
    onModeChange: (Int) -> Unit,
    onConfirm: () -> Unit,
    onClearClick: () -> Unit
) {
    val items = (1..48).toList()

    Column(
        Modifier
            .padding(12.dp)
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mode Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModeButton(
                    text = stringResource(R.string.normal_6_10),
                    isSelected = selectedMode == 0,
                    onClick = { onModeChange(0) },
                    modifier = Modifier.weight(1f)
                )
                ModeButton(
                    text = stringResource(R.string.among_first_five),
                    isSelected = selectedMode == 1,
                    onClick = { onModeChange(1) },
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.chunked(8).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { item ->
                            Lucky6Button(
                                text = item.toString(),
                                color = getLuckyColor(item),
                                isSelected = selectedMode == 0 && selectedNumbers.contains(item),
                                onClick = { onNumberClick(item) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }


            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Lucky6Color.entries.forEach { color ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.5f)
                            .clip(MaterialTheme.shapes.small)
                            .background(color.bg)
                            .clickable {
                                onColorSelect(color)
                            }
                    )
                }
            }

            SpecialBetsRow(
                title = stringResource(R.string.first_ball_color),
                selected = firstBallColors,
                onColorClick = onFirstBallColorSelect
            )

            SpecialBetsRow(
                title = stringResource(R.string.last_ball_color),
                selected = lastBallColors,
                onColorClick = onLastBallColorSelect
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onConfirm,
                enabled = selectedNumbers.size in 6..10 && selectedMode == 0,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Lucide.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.confirm))
            }
            FilledTonalButton(
                onClick = onClearClick,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Lucide.Trash2, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.clear))
            }
        }
    }
}

@Composable
private fun ModeButton(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(
            alpha = 0.5f
        ),
        border = if (isSelected) borderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SpecialBetsRow(
    title: String,
    selected: Set<Lucky6Color> = emptySet(),
    onColorClick: (Lucky6Color) -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.one_two_or_four_colors),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Lucky6Color.entries.forEach { color ->
                val isSelected = selected.contains(color)
                val borderColor = if (isSelected) Color.Yellow else Color.Transparent

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1.5f)
                        .clip(MaterialTheme.shapes.small)
                        .border(1.dp, borderColor, MaterialTheme.shapes.small)
                        .background(color.bg)
                        .clickable { onColorClick(color) }
                ) {
                    if (isSelected) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .matchParentSize()
                                .scale(1.2f)
                                .drawBehind {
                                    val stripeWidth = 8.dp.toPx()
                                    val gap = 7.dp.toPx()
                                    val lineColor = Color.Black.copy(alpha = 0.25f)

                                    var x = -size.height

                                    while (x < size.width + size.height) {
                                        drawLine(
                                            color = lineColor,
                                            start = Offset(x, size.height),
                                            end = Offset(x + size.height, 0f),
                                            strokeWidth = stripeWidth
                                        )
                                        x += gap
                                    }
                                }
                        ) {
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Lucky6Button(
    text: String,
    color: Lucky6Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) Color.Yellow else Color.Transparent

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = color.bg,
        contentColor = color.fg,
        modifier = modifier.border(1.dp, borderColor, MaterialTheme.shapes.small)
            .height(42.dp),
    ) {
        Box(
            Modifier,
            contentAlignment = Alignment.Center
        ) {

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .scale(1.2f)
                        .drawBehind {
                            val stripeWidth = 8.dp.toPx()
                            val gap = 7.dp.toPx()
                            val lineColor = Color.Black.copy(alpha = 0.25f)

                            var x = -size.height

                            while (x < size.width + size.height) {
                                drawLine(
                                    color = lineColor,
                                    start = Offset(x, size.height),
                                    end = Offset(x + size.height, 0f),
                                    strokeWidth = stripeWidth
                                )
                                x += gap
                            }
                        }
                )
            }

            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

private fun borderStroke(width: androidx.compose.ui.unit.Dp, color: Color) =
    androidx.compose.foundation.BorderStroke(width, color)

enum class Lucky6Color(val bg: Color, val fg: Color) {
    RED(Color(0xFFE53935), Color.White),
    BLUE(Color(0xFF2E5CB8), Color.White),
    GREEN(Color(0xFF2EAF3E), Color.White),
    YELLOW(Color(0xFFE6D300), Color(0xFF1A1A1A)),
    ORANGE(Color(0xFFF07F1A), Color.White),
    PURPLE(Color(0xFF9C27B0), Color.White),
    BROWN(Color(0xFF8B4A17), Color.White),
    GRAY(Color(0xFF9E9E9E), Color.White),
}

@Preview(showBackground = true, device = NEXUS_5)
@Composable
fun Lucky6Preview() {
    CashboxTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Lucky6Content(
                firstBallColors = setOf(Lucky6Color.RED, Lucky6Color.BLUE),
                lastBallColors = setOf(Lucky6Color.GREEN, Lucky6Color.YELLOW),
                onFirstBallColorSelect = {},
                onLastBallColorSelect = {},
                selectedNumbers = setOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10),
                onNumberClick = {},
                onColorSelect = {},
                selectedMode = 0,
                onModeChange = {},
                onConfirm = {},
                onClearClick = {}
            )
        }
    }
}
