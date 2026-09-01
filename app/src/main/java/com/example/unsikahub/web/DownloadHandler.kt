package com.example.unsikahub.web

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.widget.Toast

object DownloadHandler {

    fun handleDownload(
        context: Context,
        url: String,
        userAgent: String,
        contentDisposition: String?,
        mimeType: String?
    ): Long {
        return try {
            val resolvedMimeType = DocumentViewerHelper.getMimeType(url, mimeType)
            val fileName = URLUtil.guessFileName(url, contentDisposition, resolvedMimeType)
            val uri = Uri.parse(url)

            val request = DownloadManager.Request(uri).apply {
                setMimeType(resolvedMimeType)
                val cookies = CookieManager.getInstance().getCookie(url)
                if (!cookies.isNullOrBlank()) {
                    addRequestHeader("cookie", cookies)
                }
                if (userAgent.isNotBlank()) {
                    addRequestHeader("User-Agent", userAgent)
                }
                setDescription("Mengunduh berkas $fileName...")
                setTitle(fileName)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }

            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            if (downloadManager != null) {
                val downloadId = downloadManager.enqueue(request)
                Toast.makeText(context, "Mulai mengunduh: $fileName", Toast.LENGTH_SHORT).show()
                downloadId
            } else {
                Toast.makeText(context, "Layanan unduhan tidak tersedia", Toast.LENGTH_SHORT).show()
                -1L
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal mengunduh: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            -1L
        }
    }
}
