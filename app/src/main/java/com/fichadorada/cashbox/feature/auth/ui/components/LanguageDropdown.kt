package com.fichadorada.cashbox.feature.auth.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.fichadorada.cashbox.models.Language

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
        TextButton(onClick = { expanded = !expanded }, shape = MaterialTheme.shapes.small) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(selected.icon),
                    contentDescription = selected.code,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    " ${selected.code}",
                    style = MaterialTheme.typography.bodyMedium
                )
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