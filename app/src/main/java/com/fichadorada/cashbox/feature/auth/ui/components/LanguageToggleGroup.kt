package com.fichadorada.cashbox.feature.auth.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.models.Language

@Composable
fun LanguageToggleGroup(
    selected: Language,
    onSelect: (Language) -> Unit,
    modifier: Modifier = Modifier,
    items: List<Language> = listOf(Language.EN, Language.ES, Language.FR, Language.PT, Language.RU)
) {
    SingleChoiceSegmentedButtonRow(modifier) {
        items.forEachIndexed { index, lang ->
            SegmentedButton(
                modifier = modifier.padding(horizontal = 4.dp),
                selected = selected == lang,
                onClick = { onSelect(lang) },
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveBorderColor = Color.Transparent,
                    activeBorderColor = Color.Transparent,
                ),
                shape = RoundedCornerShape(4.dp),
                icon = {
                    Image(
                        painter = painterResource(lang.icon),
                        contentDescription = lang.code,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text(lang.code) }
            )
        }
    }
}