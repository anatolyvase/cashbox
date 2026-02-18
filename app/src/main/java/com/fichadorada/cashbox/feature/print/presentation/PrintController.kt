package com.fichadorada.cashbox.feature.print.presentation

import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.Settings
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.print.PrintHelper
import com.izettle.html2bitmap.Html2Bitmap
import com.izettle.html2bitmap.content.WebViewContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.OutputStream
import java.util.UUID

object PrintController {
    fun printBitmapSystem(
        activity: Activity,
        bitmap: Bitmap,
        jobName: String = "Receipt",
        onStarted: () -> Unit
    ) {
        PrintHelper(activity.baseContext).apply {
            scaleMode = PrintHelper.SCALE_MODE_FIT
            colorMode = PrintHelper.COLOR_MODE_COLOR
        }.printBitmap(jobName, bitmap, onStarted)
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun printHtml(
        activity: Activity,
        html: String,
        jobName: String = "Receipt",
        baseUrl: String? = null,
        onStarted: (() -> Unit)? = null
    ) {


        fun mmToMils(mm: Int): Int {
            return ((mm / 25.4) * 1000.0).toInt()
        }

        val widthMm = 81
        val heightMm = 1000
        val widthMils = mmToMils(widthMm)
        val heightMils = mmToMils(heightMm)

        val longC7 = PrintAttributes.MediaSize(
            /* id    = */ "C7_81x1000MM",
            /* label = */ "C7 81×1000 mm",
            /* widthMils = */ widthMils,
            /* heightMils = */ heightMils
        )

        val resolution = PrintAttributes.Resolution("thermal", "Thermal 203dpi", 300, 300)

        val webview = WebView(activity).apply {

            settings.javaScriptEnabled = false
            settings.loadsImagesAutomatically = true

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String?) {
                    Log.d("PRINT", "activity=${activity::class.java.name} finishing=${activity.isFinishing} destroyed=${activity.isDestroyed}")
                    Log.d("PRINT", "webView.context=${view.context::class.java.name}")

                    val printManager =
                        activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
                    val adapter = view.createPrintDocumentAdapter(jobName)

                    val attrs = PrintAttributes.Builder()
                        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                        .setMediaSize(longC7)
                        .setResolution(resolution)
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .setDuplexMode(PrintAttributes.DUPLEX_MODE_NONE)
                        .build()
                    onStarted?.invoke()
                    printManager.print(jobName, adapter, attrs)

                    view.destroy()
                }
            }
        }

        webview.loadDataWithBaseURL(baseUrl, html, "text/html", "utf-8", null)

    }

    private fun OutputStream.writeEscStarBitmap(bitmap: Bitmap) {
        val w = bitmap.width
        val h = bitmap.height

        write(byteArrayOf(0x1B, 0x33, 0x00))

        var y = 0
        while (y < h) {

            val nL = (w and 0xFF).toByte()
            val nH = ((w shr 8) and 0xFF).toByte()

            write(byteArrayOf(0x1B, 0x2A, 33, nL, nH))

            for (x in 0 until w) {
                for (k in 0..2) {
                    var slice = 0
                    for (b in 0..7) {
                        val yy = y + k * 8 + b
                        val black = if (yy < h) {
                            val c = bitmap.getPixel(x, yy)
                            val r = (c shr 16) and 0xFF
                            val g = (c shr 8) and 0xFF
                            val bl = c and 0xFF
                            (0.299 * r + 0.587 * g + 0.114 * bl) < 160
                        } else false

                        if (black) slice = slice or (1 shl (7 - b))
                    }
                    write(slice)
                }
            }

            write(0x0A) // LF
            y += 24
        }

        write(byteArrayOf(0x1B, 0x32)) // ESC 2
    }

    @SuppressLint("MissingPermission")
    suspend fun printBitmap(
        device: BluetoothDevice,
        bitmap: Bitmap
    ) = withContext(Dispatchers.IO) {

        val spp = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        val socket = device.createInsecureRfcommSocketToServiceRecord(spp)

        try {
            BluetoothAdapter.getDefaultAdapter()?.cancelDiscovery()
            withTimeout(8000) { socket.connect() }

            socket.outputStream.use { out ->
                out.write(byteArrayOf(0x1B, 0x40))
                out.write(0x0A)

                out.writeEscStarBitmap(bitmap)

                out.write(byteArrayOf(0x0A, 0x0A))

                out.flush()
            }
        } finally {
            try {
                socket.close()
            } catch (_: Throwable) {
            }
        }
    }

    fun html2Bitmap(
        context: Context,
        html: String,
        printerWidthPx: Int = 384,
        bottomPaddingPx: Int = 80
    ): Bitmap? {
        val layoutWidth = 181
        val zoomFactor = printerWidthPx.toFloat() / layoutWidth

        val overrideCss = """
        <style>
        html { -webkit-text-size-adjust: 100% !important; text-size-adjust: 100% !important; }
        body { zoom: $zoomFactor !important; font-size: 12px !important; }
        </style>
    """.trimIndent()

        val patched = html
            .replace("<head>", "<head>$overrideCss")
            .replace(
                """<meta name="viewport" content="width=device-width, initial-scale=1.0">""",
                """<meta name="viewport" content="width=$printerWidthPx">"""
            )

        val content = WebViewContent.html(patched)
        val bmp = Html2Bitmap.Builder(context, content)
            .setBitmapWidth(printerWidthPx)
            .setStrictMode(true)
            .setTextZoom(100)
            .build()
            .bitmap

        return bmp?.let { addBottomPadding(it, bottomPaddingPx) }
    }

    private fun addBottomPadding(bmp: Bitmap, paddingPx: Int): Bitmap {
        if (paddingPx <= 0) return bmp
        val out = Bitmap.createBitmap(bmp.width, bmp.height + paddingPx, Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(out)
        c.drawColor(android.graphics.Color.WHITE)
        c.drawBitmap(bmp, 0f, 0f, null)
        return out
    }

    @SuppressLint("MissingPermission")
    fun listBondedDevices(): List<BluetoothDevice> {
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return emptyList()
        return adapter.bondedDevices.toList()
    }

    @SuppressLint("MissingPermission")
    fun looksLikePrinter(d: BluetoothDevice): Boolean {
        val n = (d.name ?: "").lowercase()
        return n.contains("print") || n.contains("printer") || n.contains("pos") ||
                n.contains("rp") || n.contains("pt") || n.contains("zj") ||
                n.contains("typ") || n.contains("esc") || n.contains("bt")
    }

    @SuppressLint("MissingPermission")
    fun findBondedBtDeviceOrNull(context: Context, address: String): BluetoothDevice? {
        val adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter() ?: return null
        return adapter.bondedDevices.firstOrNull { it.address.equals(address, ignoreCase = true) }
    }


}