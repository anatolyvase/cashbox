package com.fichadorada.cashbox.feature.betting.utils

import android.annotation.SuppressLint
import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.withContext

@Composable
fun ReceiptPrinter(printJobs: SharedFlow<String>, onStarted: () -> Unit = {}) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        printJobs.collect { html ->
            withContext(Dispatchers.Main) {
                try {
                    printHtml(context, html, jobName = "Receipt", onStarted = onStarted)
                } catch (t: Throwable) {
                    Log.e("PRINT", "unable print", t)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
fun printHtml(
    context: Context,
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

    WebView(context).apply {
        settings.javaScriptEnabled = false
        settings.loadsImagesAutomatically = true
        loadDataWithBaseURL(baseUrl, html, "text/html", "utf-8", null)
        webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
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
            }
        }
    }
}