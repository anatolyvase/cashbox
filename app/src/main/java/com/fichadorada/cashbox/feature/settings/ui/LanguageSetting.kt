package com.fichadorada.cashbox.feature.settings.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.print.presentation.PrinterPrefs
import com.fichadorada.cashbox.models.Language
import com.fichadorada.cashbox.utils.SettingsStore
import com.fichadorada.cashbox.utils.setAppLocale
import kotlinx.coroutines.launch

@Composable
fun LanguageSetting(
    settingsStore: SettingsStore = SettingsStore(LocalContext.current)
) {
    val scope = rememberCoroutineScope()
    var showPicker by remember { mutableStateOf(false) }

    val savedCode by settingsStore.languageFlow.collectAsStateWithLifecycle(initialValue = null)
    val current: Language = remember(savedCode) {
        Language.entries.firstOrNull { it.code == savedCode } ?: Language.EN
    }


    if (showPicker) {
        LanguagePickerDialog(
            initial = current,
            onDismiss = { showPicker = false },
            onPicked = { item ->
                showPicker = false
                scope.launch {
                    settingsStore.setLanguage(item.code)
                    setAppLocale(item.code)
                }
            }
        )
    }

    SettingCard(
        onClick = { showPicker = true },
        icon = Icons.Outlined.Language,
        title = stringResource(R.string.localization),
        subtitle = current.label

    )
}

@Composable
private fun LanguagePickerDialog(
    initial: Language,
    onDismiss: () -> Unit,
    onPicked: (Language) -> Unit,
    languages: List<Language> = listOf(
        Language.EN,
        Language.ES,
        Language.FR,
        Language.PT,
        Language.RU
    )
) {
    var selected by remember { mutableStateOf(initial) }

    LaunchedEffect(initial.code) {
        selected = initial
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(stringResource(R.string.select_language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                }
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(languages) { item ->
                        val isSelected = item.code == selected.code
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            tonalElevation = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected)
                                MaterialTheme.colorScheme.secondaryContainer
                            else
                                MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { selected = item }
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(item.icon),
                                    contentDescription = null
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        item.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        item.code,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selected = item }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                shape = MaterialTheme.shapes.medium,
                onClick = {
                    onPicked(selected)
                }
            ) { Text(stringResource(R.string.save)) }
        },
    )
}