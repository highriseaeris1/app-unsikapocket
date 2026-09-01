package com.example.unsikahub.web

import android.net.Uri
import android.os.Message
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView

class UnsikaWebChromeClient(
    private val onProgressChangedCallback: (Int) -> Unit,
    private val onReceivedTitleCallback: (String?) -> Unit,
    private val onShowFileChooserCallback: (ValueCallback<Array<Uri>>?, FileChooserParams?) -> Boolean,
    private val onMediaPermissionRequestCallback: (PermissionRequest) -> Unit,
    private val onGeolocationPermissionRequestCallback: (String, GeolocationPermissions.Callback) -> Unit
) : WebChromeClient() {

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        super.onProgressChanged(view, newProgress)
        onProgressChangedCallback(newProgress)
    }

    override fun onReceivedTitle(view: WebView?, title: String?) {
        super.onReceivedTitle(view, title)
        onReceivedTitleCallback(title)
    }

    override fun onShowFileChooser(
        webView: WebView?,
        filePathCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: FileChooserParams?
    ): Boolean {
        return onShowFileChooserCallback(filePathCallback, fileChooserParams)
    }

    override fun onPermissionRequest(request: PermissionRequest?) {
        if (request != null) {
            onMediaPermissionRequestCallback(request)
        } else {
            super.onPermissionRequest(request)
        }
    }

    override fun onPermissionRequestCanceled(request: PermissionRequest?) {
        super.onPermissionRequestCanceled(request)
    }

    override fun onGeolocationPermissionsShowPrompt(
        origin: String?,
        callback: GeolocationPermissions.Callback?
    ) {
        if (origin != null && callback != null) {
            onGeolocationPermissionRequestCallback(origin, callback)
        } else {
            super.onGeolocationPermissionsShowPrompt(origin, callback)
        }
    }

    override fun onCreateWindow(
        view: WebView?,
        isDialog: Boolean,
        isUserGesture: Boolean,
        resultMsg: Message?
    ): Boolean {
        val result = view?.hitTestResult
        val data = result?.extra
        if (!data.isNullOrBlank()) {
            if (UnsikaDomainValidator.isAllowedInWebView(data)) {
                view.loadUrl(data)
                return true
            } else {
                val context = view.context
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(data))
                context.startActivity(intent)
                return true
            }
        }
        return super.onCreateWindow(view, isDialog, isUserGesture, resultMsg)
    }
}
