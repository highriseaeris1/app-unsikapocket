package com.example.unsikahub.web

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.webkit.ValueCallback
import android.webkit.WebChromeClient.FileChooserParams
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FilePickerHelper(private val context: Context) {

    var currentFilePathCallback: ValueCallback<Array<Uri>>? = null
    var cameraPhotoUri: Uri? = null

    /**
     * Creates an Intent that offers camera photo capture along with file/media picking.
     */
    fun createChooserIntent(fileChooserParams: FileChooserParams?): Intent {
        // Prepare camera capture intent
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (cameraIntent.resolveActivity(context.packageManager) != null) {
            val photoFile = createTempImageFile()
            if (photoFile != null) {
                cameraPhotoUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    photoFile
                )
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, cameraPhotoUri)
                cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            cameraPhotoUri = null
        }

        // Prepare file picker intent
        val contentSelectionIntent = fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        val intentArray: Array<Intent> = if (cameraPhotoUri != null) {
            arrayOf(cameraIntent)
        } else {
            emptyArray()
        }

        val chooserIntent = Intent(Intent.ACTION_CHOOSER).apply {
            putExtra(Intent.EXTRA_INTENT, contentSelectionIntent)
            putExtra(Intent.EXTRA_TITLE, "Pilih atau Foto Berkas")
            if (intentArray.isNotEmpty()) {
                putExtra(Intent.EXTRA_INITIAL_INTENTS, intentArray)
            }
        }

        return chooserIntent
    }

    private fun createTempImageFile(): File? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val imageFileName = "JPEG_${timeStamp}_"
            val storageDir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
            File.createTempFile(imageFileName, ".jpg", storageDir)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Handles the Activity result and delivers selected Uris to the WebView callback.
     */
    fun handleResult(resultCode: Int, data: Intent?) {
        val callback = currentFilePathCallback ?: return
        currentFilePathCallback = null

        var results: Array<Uri>? = null

        if (resultCode == android.app.Activity.RESULT_OK) {
            if (data == null || (data.data == null && data.clipData == null)) {
                // Check if photo was captured via camera
                if (cameraPhotoUri != null) {
                    results = arrayOf(cameraPhotoUri!!)
                }
            } else {
                val clipData = data.clipData
                val singleUri = data.data

                if (clipData != null && clipData.itemCount > 0) {
                    val uriList = ArrayList<Uri>(clipData.itemCount)
                    for (i in 0 until clipData.itemCount) {
                        uriList.add(clipData.getItemAt(i).uri)
                    }
                    results = uriList.toTypedArray()
                } else if (singleUri != null) {
                    results = arrayOf(singleUri)
                }
            }
        }

        callback.onReceiveValue(results)
    }

    fun cancelCallback() {
        currentFilePathCallback?.onReceiveValue(null)
        currentFilePathCallback = null
    }
}
