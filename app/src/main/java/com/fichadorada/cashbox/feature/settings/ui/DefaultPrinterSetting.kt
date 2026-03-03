package com.fichadorada.cashbox.feature.settings.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Bluetooth
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Printer
import com.composables.icons.lucide.RefreshCw
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.print.presentation.PrinterPrefs

private const val SYSTEM_PRINT_MAC = "system_print"

private data class PrinterItem(
    val name: String,
    val mac: String,
    val isSystem: Boolean = false
)

@Composable
fun DefaultPrinterSetting() {
    val ctx = LocalContext.current

    var showPicker by remember { mutableStateOf(false) }

    var savedName by remember { mutableStateOf(PrinterPrefs.getName(ctx)) }
    var savedMac by remember { mutableStateOf(PrinterPrefs.getMac(ctx)) }

    val systemName = stringResource(R.string.system_print)

    val displayName = when {
        savedMac == SYSTEM_PRINT_MAC -> systemName
        else -> savedName
    }

    if (showPicker) {
        PrinterPickerDialog(
            initialMac = savedMac,
            onDismiss = { showPicker = false },
            onPicked = { item ->
                PrinterPrefs.save(ctx, item?.name, item?.mac)
                savedName = item?.name
                savedMac = item?.mac
                showPicker = false
            }
        )
    }

    SettingCard(
        onClick = { showPicker = true },
        isWarning = savedMac == null,
        icon = Lucide.Printer,
        title = stringResource(R.string.default_printer),
        subtitle = displayName ?: stringResource(R.string.not_selected)
    )
}

@SuppressLint("MissingPermission")
@Composable
private fun PrinterPickerDialog(
    initialMac: String?,
    onDismiss: () -> Unit,
    onPicked: (PrinterItem?) -> Unit
) {
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var devices by remember { mutableStateOf<List<PrinterItem>>(emptyList()) }
    var selectedMac by remember { mutableStateOf(initialMac) }

    val systemName = stringResource(R.string.system_print)

    fun loadBonded() {
        isLoading = true
        error = null
        try {
            val adapter = BluetoothAdapter.getDefaultAdapter()
            val systemItem = PrinterItem(name = systemName, mac = SYSTEM_PRINT_MAC, isSystem = true)

            if (adapter == null) {
                devices = listOf(systemItem)
                error = "Bluetooth not supported"
            } else {
                val bonded = adapter.bondedDevices.orEmpty()

                val btItems = bonded.mapNotNull { d: BluetoothDevice ->
                    val mac = d.address ?: return@mapNotNull null
                    val name = d.name ?: "Unknown"
                    PrinterItem(name = name, mac = mac)
                }.sortedBy { it.name.lowercase() }

                devices = listOf(systemItem) + btItems
            }
        } catch (t: Throwable) {
            error = t.message ?: "Failed to load devices"
            devices = listOf(PrinterItem(name = systemName, mac = SYSTEM_PRINT_MAC, isSystem = true))
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { loadBonded() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Lucide.Printer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.select_printer),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Normal
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Заголовок списка и кнопка обновления
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.paired_bluetooth_printers),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { loadBonded() },
                        enabled = !isLoading,
                        colors = IconButtonDefaults.filledTonalIconButtonColors()
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Lucide.RefreshCw, contentDescription = null, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                if (error != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = error!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (devices.isEmpty() && !isLoading) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Lucide.Bluetooth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.empty_paired_devices),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(devices) { item ->
                            val isSelected = item.mac == selectedMac
                            PrinterListItem(
                                item = item,
                                isSelected = isSelected,
                                onClick = { selectedMac = item.mac }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = selectedMac != null,
                onClick = {
                    val item = devices.firstOrNull { it.mac == selectedMac }
                    onPicked(item)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = { onPicked(null) },
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text(stringResource(R.string.clear), color = MaterialTheme.colorScheme.error)
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}

@Composable
private fun PrinterListItem(
    item: PrinterItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        tonalElevation = if (isSelected) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (item.isSystem) MaterialTheme.colorScheme.tertiaryContainer 
                        else MaterialTheme.colorScheme.secondaryContainer, 
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isSystem) Lucide.Printer else Lucide.Bluetooth,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = if (item.isSystem) MaterialTheme.colorScheme.onTertiaryContainer 
                           else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            
            Spacer(Modifier.width(12.dp))
            
            Column(Modifier.weight(1f)) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    item.mac,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f) 
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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
