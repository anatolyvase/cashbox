package com.fichadorada.cashbox.feature.print.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.fichadorada.cashbox.feature.print.presentation.PrintController
import com.fichadorada.cashbox.feature.print.presentation.PrinterPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@SuppressLint("MissingPermission")
@Composable
fun ReceiptPrinter(
    printJobs: SharedFlow<String>,
    onStarted: () -> Unit = {},
) {
    val context = LocalContext.current

    var showPicker by remember { mutableStateOf(false) }
    var bonded by remember { mutableStateOf<List<BluetoothDevice>>(emptyList()) }

    var printerAddress by remember { mutableStateOf<String?>(null) }
    var defaultPrinterAddress by remember { mutableStateOf<String?>(null) }

    var pendingHtml by remember { mutableStateOf<String?>(null) }
    var isPrinting by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        defaultPrinterAddress = PrinterPrefs.getMac(context)

        bonded = PrintController.listBondedDevices()
            .sortedWith(
                compareByDescending<BluetoothDevice> { PrintController.looksLikePrinter(it) }
                    .thenBy { it.name ?: "" }
            )
    }

    LaunchedEffect(Unit) {
        printJobs.collect { html ->
            pendingHtml = html

            if (isPrinting) return@collect

            val saved = defaultPrinterAddress

            if (saved.isNullOrBlank()) {
                showPicker = true
            } else {
                printerAddress = saved
            }
        }
    }

    LaunchedEffect(printerAddress, pendingHtml) {
        val html = pendingHtml ?: return@LaunchedEffect
        if (isPrinting) return@LaunchedEffect

        if (printerAddress == null) return@LaunchedEffect

        isPrinting = true
        try {
            val device = PrintController.findBondedBtDeviceOrNull(context, printerAddress!!)
            Log.d("PRINT_DEVICE", device?.toString() ?: "null")

            val bmp =
                withContext(Dispatchers.Default) {
                    PrintController.html2Bitmap(context, html)
                }

            if (device != null) {
                if (bmp != null) {
                    withContext(Dispatchers.IO) {
                        onStarted()
                        PrintController.printBitmap(device, bmp)
                    }
                } else {
                    Log.e("PRINT", "html2Bitmap returned null")
                }

            } else {
                withContext(Dispatchers.Main) {
                    val activity = context.findActivity()
                    if (activity == null) {
                        Log.e("PRINT", "No Activity context for system print")
                        return@withContext
                    }

                    if (bmp != null) {
                        PrintController.printBitmapSystem(
                            activity,
                            bmp,
                            jobName = "Receipt",
                            onStarted
                        )
                    } else {
                        Log.e("PRINT", "html2Bitmap returned null")
                    }
                }
            }

            pendingHtml = null
        } catch (t: Throwable) {
            Log.e("PRINT", "unable print", t)
        } finally {
            printerAddress = null
            isPrinting = false
        }
    }

    if (showPicker) {
        BluetoothPrinterPickerDialog(
            devices = bonded,
            onSelect = { d ->
                printerAddress = d.address
                showPicker = false
            },
            onDismiss = {
                showPicker = false
                isPrinting = false
                onStarted()
            },
            onRefresh = {
                bonded = PrintController.listBondedDevices()
            },
            onNativePrint = {
                printerAddress = "system_print"
                showPicker = false
            }
        )
    }
    if (isPrinting) {
        PrintingOverlay(
            onCancel = {
                pendingHtml = null
                printerAddress = null
                isPrinting = false
            }
        )
    }
}


private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
