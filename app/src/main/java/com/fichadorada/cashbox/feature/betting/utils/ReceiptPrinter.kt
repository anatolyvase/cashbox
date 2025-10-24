package com.fichadorada.cashbox.feature.betting.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.fichadorada.cashbox.feature.betting.presentation.BetViewModel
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
    WebView(context).apply {
        settings.javaScriptEnabled = false
        settings.loadsImagesAutomatically = true
        loadDataWithBaseURL(baseUrl, html, "text/html", "utf-8", null)
        webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val adapter = view.createPrintDocumentAdapter(jobName)

                val widthMils = (80f / 25.4f * 1000).toInt()
                val receipt80 = PrintAttributes.MediaSize(
                    "RECEIPT_80MM", "80mm",
                    widthMils,
                    297000
                )


                val attrs = PrintAttributes.Builder()
                    .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                    .setMediaSize(receipt80)
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()
                onStarted?.invoke()
                printManager.print(jobName, adapter, attrs)
            }
        }
    }
}