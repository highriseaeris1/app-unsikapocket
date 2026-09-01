package com.example.unsikahub.web

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class UnsikaWebViewClient(
    private val context: Context,
    private val onPageStartedCallback: (url: String?) -> Unit,
    private val onPageFinishedCallback: (url: String?) -> Unit,
    private val onErrorCallback: (errorCode: Int, description: String, failingUrl: String?) -> Unit
) : WebViewClient() {

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val uri = request?.url ?: return false
        val urlString = uri.toString()

        // 1. Direct document file download interception (e.g. *.pdf, *.docx, *.xlsx, *.zip)
        // Exceptions: Google Docs/Drive interactive web preview pages (docs.google.com/..., drive.google.com/file/.../view)
        if (DocumentViewerHelper.isDocumentUrl(urlString) && !urlString.contains("docs.google.com/document") && !urlString.contains("docs.google.com/spreadsheets") && !urlString.contains("docs.google.com/presentation")) {
            val userAgent = view?.settings?.userAgentString ?: ""
            DownloadHandler.handleDownload(context, urlString, userAgent, null, null)
            return true
        }

        // 2. Check if allowed in WebView (Unsika Academic / Google Workspace / SSO)
        if (UnsikaDomainValidator.isAllowedInWebView(urlString)) {
            return false
        }

        // 3. Check if system scheme (tel, mailto, whatsapp, etc.)
        if (UnsikaDomainValidator.isSystemIntentScheme(urlString)) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Aplikasi untuk menangani tautan ini tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
            return true
        }

        // 4. External third-party web link: open in external browser
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada browser untuk membuka tautan luar", Toast.LENGTH_SHORT).show()
            false
        }
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        onPageStartedCallback(url)
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        CookieManager.getInstance().flush()
        onPageFinishedCallback(url)
    }

    override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true && error != null) {
            onErrorCallback(
                error.errorCode,
                error.description?.toString() ?: "Terjadi kesalahan koneksi",
                request.url?.toString()
            )
        }
    }

    override fun onReceivedHttpError(
        view: WebView?,
        request: WebResourceRequest?,
        errorResponse: WebResourceResponse?
    ) {
        super.onReceivedHttpError(view, request, errorResponse)
        if (request?.isForMainFrame == true && errorResponse != null && errorResponse.statusCode >= 500) {
            onErrorCallback(
                errorResponse.statusCode,
                "Kesalahan Server (HTTP ${errorResponse.statusCode})",
                request.url?.toString()
            )
        }
    }

    override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
        // Enforce strict SSL security
        handler?.cancel()
        onErrorCallback(
            -1,
            "Validasi Sertifikat SSL Gagal",
            error?.url
        )
    }
}
