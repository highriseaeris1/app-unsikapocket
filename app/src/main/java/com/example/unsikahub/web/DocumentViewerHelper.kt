package com.example.unsikahub.web

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.Toast
import java.io.File
import java.util.Locale

object DocumentViewerHelper {

    private val DOCUMENT_EXTENSIONS = setOf(
        "pdf",
        "doc",
        "docx",
        "xls",
        "xlsx",
        "ppt",
        "pptx",
        "odt",
        "ods",
        "odp",
        "zip",
        "rar",
        "7z",
        "tar",
        "gz",
        "csv",
        "rtf"
    )

    private val MIME_TYPE_MAP = mapOf(
        "pdf" to "application/pdf",
        "doc" to "application/msword",
        "docx" to "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "xls" to "application/vnd.ms-excel",
        "xlsx" to "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "ppt" to "application/vnd.ms-powerpoint",
        "pptx" to "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "odt" to "application/vnd.oasis.opendocument.text",
        "ods" to "application/vnd.oasis.opendocument.spreadsheet",
        "odp" to "application/vnd.oasis.opendocument.presentation",
        "zip" to "application/zip",
        "rar" to "application/x-rar-compressed",
        "7z" to "application/x-7z-compressed",
        "tar" to "application/x-tar",
        "gz" to "application/gzip",
        "csv" to "text/csv",
        "txt" to "text/plain",
        "rtf" to "application/rtf"
    )

    /**
     * Checks if a URL directly targets a downloadable document/binary file.
     */
    fun isDocumentUrl(urlString: String?): Boolean {
        if (urlString.isNullOrBlank()) return false
        val cleanUrl = urlString.substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        
        // Check file extension
        val ext = cleanUrl.substringAfterLast('.', "")
        if (ext.isNotBlank() && DOCUMENT_EXTENSIONS.contains(ext)) {
            return true
        }

        // Check Moodle / LMS download endpoints with filename parameter or export parameter
        val lowerFull = urlString.lowercase(Locale.ROOT)
        if (lowerFull.contains("pluginfile.php") && DOCUMENT_EXTENSIONS.any { lowerFull.contains(".$it") }) {
            return true
        }
        if (lowerFull.contains("export=download") || lowerFull.contains("format=pdf") || lowerFull.contains("forcedownload=1")) {
            return true
        }

        return false
    }

    /**
     * Resolves the MIME type for a given URL or file name.
     */
    fun getMimeType(urlString: String?, defaultMime: String? = null): String {
        if (!defaultMime.isNullOrBlank() && defaultMime != "application/octet-stream" && defaultMime != "*/*") {
            return defaultMime
        }

        if (urlString.isNullOrBlank()) return "application/octet-stream"
        val cleanUrl = urlString.substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        val ext = cleanUrl.substringAfterLast('.', "")

        if (ext.isNotBlank()) {
            val mapped = MIME_TYPE_MAP[ext]
            if (mapped != null) return mapped

            val systemMime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
            if (!systemMime.isNullOrBlank()) return systemMime
        }

        return "application/octet-stream"
    }

    /**
     * Opens a document Uri using the user's preferred viewer application.
     */
    fun openDocument(
        context: Context,
        uri: Uri,
        mimeType: String = "application/pdf",
        title: String = "Buka Berkas"
    ): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada aplikasi untuk membuka berkas ini", Toast.LENGTH_LONG).show()
            false
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membuka berkas: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            false
        }
    }
}
