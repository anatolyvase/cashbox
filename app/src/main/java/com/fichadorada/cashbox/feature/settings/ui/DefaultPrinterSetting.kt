package com.fichadorada.cashbox.feature.settings.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    val displayMac = savedMac ?: "—"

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
        icon = Icons.Outlined.Bluetooth,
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
            devices =
                listOf(PrinterItem(name = systemName, mac = SYSTEM_PRINT_MAC, isSystem = true))
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { loadBonded() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(stringResource(R.string.select_printer)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.paired_bluetooth_printers),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        enabled = !isLoading,
                        shape = MaterialTheme.shapes.medium,
                        onClick = { loadBonded() }) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Outlined.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(stringResource(R.string.refresh))
                    }
                }

                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                if (devices.isEmpty() && !isLoading) {
                    Text(
                        text = stringResource(R.string.empty_paired_devices),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(devices) { item ->
                            val isSelected = item.mac == selectedMac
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
                                    .clickable { selectedMac = item.mac }
                            ) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            item.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            item.mac,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedMac = item.mac }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = selectedMac != null,
                shape = MaterialTheme.shapes.medium,
                onClick = {
                    val item = devices.firstOrNull { it.mac == selectedMac }
                    onPicked(item)
                }
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onPicked.bind(null), shape = MaterialTheme.shapes.medium) {
                Text(
                    stringResource(R.string.unselect)
                )
            }
        }
    )
}

private fun <T> ((T) -> Unit).bind(value: T): () -> Unit = { this(value) }