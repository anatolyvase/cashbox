package com.fichadorada.cashbox.feature.events.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.Lucide
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.events.screens.EventSkin
import com.fichadorada.cashbox.feature.game.lucky.screens.getLuckyColor
import com.fichadorada.cashbox.feature.game.roulette13.ui.Skin
import com.fichadorada.cashbox.utils.getRouletteNumColor

@Composable
fun EventCard(id: String, skin: EventSkin, result: String, date: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        val contentModifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)

        if (skin == EventSkin.KENO || skin == EventSkin.LUCKY6) {
            Column(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EventCardMeta(id = id, date = date)

                // результат под метой
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    EventCardResult(skin = skin, result = result)
                }
            }
        } else {
            Row(
                modifier = contentModifier,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EventCardMeta(id = id, date = date)

                Spacer(Modifier.weight(1f))

                EventCardResult(skin = skin, result = result)
            }
        }
    }
}

@Composable
private fun EventCardMeta(id: String, date: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.raffle) + " #" + id,
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Lucide.Calendar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = date,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun EventCardResult(skin: EventSkin, result: String) {
    when (skin) {
        EventSkin.LOTTO100 -> {
            Lotto100Avatar(n = result)
        }

        EventSkin.LOTTO100V3 -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                result.split("-").forEachIndexed { idx, s ->
                    Lotto100Avatar(
                        n = s,
                        size = 38.dp,
                        textStyle = MaterialTheme.typography.titleMedium
                    )
                    if (idx != result.split("-").lastIndex) Spacer(Modifier.width(4.dp))
                }
            }
        }

        EventSkin.MINIMALITOS -> {
            Image(
                modifier = Modifier.size(48.dp),
                painter = painterResource(getImageId(result)),
                contentDescription = null
            )
        }

        EventSkin.ANIMALITOS -> {
            AnimalitosAvatar(n = result)
        }

        EventSkin.KENO -> {
            KenoResultView(result.split("-"))
        }

        EventSkin.LUCKY6 -> {
            LuckyResultView(result.split("-"))
        }

        else -> {
            Text(result)
        }
    }
}

@Composable
private fun KenoResultView(items: List<String>) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 10
    ) {
        items.forEach { num ->
            KenoBall(num)
        }
    }
}

@Composable
private fun LuckyResultView(items: List<String>) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { num ->
            LuckyBall(num)
        }
    }
}

@Composable
private fun LuckyBall(value: String) {
    val colors = getLuckyColor(value.toInt())

    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(colors.bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = colors.fg
        )
    }
}

@Composable
private fun KenoBall(value: String) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun Lotto100Avatar(
    n: String,
    size: Dp = 48.dp,
    textStyle: TextStyle = MaterialTheme.typography.headlineSmall
) {
    Box(
        modifier = Modifier
            .size(size)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape = CircleShape)
    ) {
        Text(
            n,
            modifier = Modifier.align(Alignment.Center),
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun AnimalitosAvatar(
    n: String,
    size: Dp = 48.dp,
    textStyle: TextStyle = MaterialTheme.typography.headlineSmall
) {
    Box(
        modifier = Modifier
            .size(size)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape = CircleShape)
        )
        Image(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            painter = painterResource(getImageId(n, Skin.ANIMALITOS)),
            contentDescription = null
        )
        Row(
            Modifier
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                n,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .width(24.dp)
                    .height(16.dp)
                    .background(getRouletteNumColor(n), MaterialTheme.shapes.medium)
            )
        }
    }
}

private fun getImageId(n: String, skin: Skin = Skin.MINIMALITOS): Int {
    val resName = when (skin) {
        Skin.ANIMALITOS -> "animalitos_${n}"
        else -> "minimalitos_${n}"
    }

    val resId = runCatching {
        R.drawable::class.java.getField(resName).getInt(null)
    }.getOrElse {
        if (skin == Skin.ANIMALITOS) R.drawable.animalitos_00 else R.drawable.minimalitos_00
    }

    return resId
}