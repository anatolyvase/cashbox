package com.fichadorada.cashbox.feature.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.ModeNight
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.utils.SettingsStore
import kotlinx.coroutines.launch

enum class Theme(val key: String, val labelRes: Int, val icon: ImageVector) {
    LIGHT("light", R.string.theme_light, Icons.Outlined.LightMode),
    DARK("dark", R.string.theme_dark, Icons.Outlined.Nightlight),
    SYSTEM("system", R.string.theme_system, Icons.Outlined.Sync),
}

@Composable
fun ThemeSetting(settingsStore: SettingsStore = SettingsStore(LocalContext.current)) {
    val scope = rememberCoroutineScope()

    val savedKey by settingsStore.themeFlow.collectAsStateWithLifecycle(initialValue = null)
    val current = remember(savedKey) {
        Theme.entries.firstOrNull { it.key == savedKey } ?: Theme.SYSTEM
    }

    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        ThemePickerDialog(
            initial = current,
            onDismiss = { showPicker = false },
            onPicked = { item ->
                showPicker = false
                scope.launch { settingsStore.setTheme(item.key) }
            }
        )
    }

    val isDark = when (current) {
        Theme.LIGHT -> false
        Theme.DARK -> true
        Theme.SYSTEM -> isSystemInDarkTheme()
    }

    SettingCard(
        onClick = { showPicker = true },
        title = stringResource(R.string.theme),
        subtitle = stringResource(current.labelRes),
        icon = if (isDark) Icons.Outlined.Nightlight else Icons.Outlined.LightMode
    )
}

@Composable
private fun ThemePickerDialog(
    initial: Theme,
    onDismiss: () -> Unit,
    onPicked: (Theme) -> Unit,
    items: List<Theme> = listOf(
        Theme.LIGHT,
        Theme.DARK,
        Theme.SYSTEM,
    )
) {
    var selected by remember { mutableStateOf(initial) }

    LaunchedEffect(initial.key) {
        selected = initial
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(stringResource(R.string.select_theme)) },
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
                    items(items) { item ->
                        val isSelected = item.key == selected.key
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
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        stringResource(item.labelRes),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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