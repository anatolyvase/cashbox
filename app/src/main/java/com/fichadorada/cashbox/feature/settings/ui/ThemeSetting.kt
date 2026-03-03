package com.fichadorada.cashbox.feature.settings.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Moon
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.Phone
import com.composables.icons.lucide.Smartphone
import com.composables.icons.lucide.Sun
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.utils.SettingsStore
import kotlinx.coroutines.launch

enum class Theme(val key: String, val labelRes: Int, val icon: ImageVector) {
    LIGHT("light", R.string.theme_light, Lucide.Sun),
    DARK("dark", R.string.theme_dark, Lucide.Moon),
    SYSTEM("system", R.string.theme_system, Lucide.Smartphone),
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
        icon = if (isDark) Lucide.Moon else Lucide.Sun
    )
}

@Composable
private fun ThemePickerDialog(
    initial: Theme,
    onDismiss: () -> Unit,
    onPicked: (Theme) -> Unit
) {
    val items = Theme.entries

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Lucide.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.select_theme),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Normal
                )
            }
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items) { item ->
                    val isSelected = item.key == initial.key
                    ThemeItem(
                        theme = item,
                        isSelected = isSelected,
                        onClick = { onPicked(item) }
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun ThemeItem(
    theme: Theme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = MaterialTheme.shapes.large
            )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = theme.icon,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
            
            Text(
                text = stringResource(theme.labelRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )

            if (isSelected) {
                Icon(
                    imageVector = Lucide.CircleCheck,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
