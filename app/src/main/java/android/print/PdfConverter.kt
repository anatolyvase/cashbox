package android.print

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.pdf.PrintedPdfDocument
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import com.fichadorada.cashbox.R
import java.io.File
import java.io.FileOutputStream

private fun sharePdf(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share)))
}

@SuppressLint("SetJavaScriptEnabled")
fun exportReportPdfAndShare(context: Context, html: String, jobName: String = "General report") {
    val outDir = File(context.cacheDir, "shared_pdfs").apply { mkdirs() }
    val outFile = File(outDir, "general_report_${System.currentTimeMillis()}.pdf")

    val webView = WebView(context).apply {
        settings.javaScriptEnabled = false
        settings.loadsImagesAutomatically = true
        loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
        webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                val adapter = view.createPrintDocumentAdapter(jobName)
                val attrs = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()

                adapter.onLayout(
                    null, attrs, null,
                    object : PrintDocumentAdapter.LayoutResultCallback() {
                        override fun onLayoutFinished(
                            info: PrintDocumentInfo?,
                            changed: Boolean
                        ) {
                            val pfd = ParcelFileDescriptor.open(
                                outFile,
                                ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_READ_WRITE
                            )
                            adapter.onWrite(
                                arrayOf(PageRange.ALL_PAGES),
                                pfd,
                                CancellationSignal(),
                                object : PrintDocumentAdapter.WriteResultCallback() {
                                    override fun onWriteFinished(pages: Array<PageRange>) {
                                        pfd.close()
                                        sharePdf(context, outFile)
                                    }

                                    override fun onWriteFailed(error: CharSequence?) {
                                        pfd.close()
                                    }
                                }
                            )
                        }
                    },
                    null
                )
            }
        }
    }
}
