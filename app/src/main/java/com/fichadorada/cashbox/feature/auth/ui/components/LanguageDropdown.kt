package com.fichadorada.cashbox.feature.auth.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.models.Language
import com.fichadorada.cashbox.ui.theme.CashboxTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageDropdown(
    selected: Language,
    onSelect: (Language) -> Unit,
    modifier: Modifier = Modifier,
    items: List<Language> = listOf(Language.EN, Language.ES, Language.FR, Language.PT, Language.RU),
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
    ) {
        OutlinedButton(
            modifier = Modifier.fillMaxWidth().height(54.dp),
            onClick = { expanded = !expanded },
            contentPadding = PaddingValues(horizontal = 12.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(selected.icon),
                    contentDescription = selected.code,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    " ${selected.label}",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.weight(1f))
                TrailingIcon(expanded = expanded)
            }
        }
        DropdownMenu(
            expanded = expanded,
            containerColor = MaterialTheme.colorScheme.surface,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { lang ->
                DropdownMenuItem(
                    colors = MenuDefaults.itemColors(),
                    text = {
                        Row {
                            Image(
                                painter = painterResource(lang.icon),
                                contentDescription = lang.code,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                " ${lang.code}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    },
                    onClick = {
                        onSelect(lang)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview
@Composable
fun LanguageDropdownPreview() {
    CashboxTheme() {
        LanguageDropdown(
            selected = Language.EN,
            onSelect = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}