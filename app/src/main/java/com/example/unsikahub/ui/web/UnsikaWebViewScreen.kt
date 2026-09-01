package com.example.unsikahub.ui.web

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.example.unsikahub.model.PortalItem
import com.example.unsikahub.notification.WebNotificationBridge
import com.example.unsikahub.notification.WebNotificationHelper
import com.example.unsikahub.redaction.RedactionManager
import com.example.unsikahub.ui.components.ErrorView
import com.example.unsikahub.web.DownloadHandler
import com.example.unsikahub.web.FilePickerHelper
import com.example.unsikahub.web.UnsikaWebChromeClient
import com.example.unsikahub.web.UnsikaWebViewClient
import com.example.unsikahub.web.UserAgentHelper

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun UnsikaWebViewScreen(
    portal: PortalItem,
    isDesktopMode: Boolean,
    onTitleChanged: (String?) -> Unit,
    onUrlChanged: (String?) -> Unit,
    onBackToHome: () -> Unit,
    onWebViewCreated: (WebView) -> Unit,
    redactionVersion: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val redactionManager = remember { RedactionManager.getInstance(context) }

    var loadingProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var failingUrl by remember { mutableStateOf<String?>(null) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    // Request POST_NOTIFICATIONS permission on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled */ }

    LaunchedEffect(Unit) {
        WebNotificationHelper.createNotificationChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // File picker helper
    val filePickerHelper = remember { FilePickerHelper(context) }
    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        filePickerHelper.handleResult(result.resultCode, result.data)
    }

    // Media permissions for WebRTC (Google Meet camera & mic)
    var pendingMediaRequest by remember { mutableStateOf<PermissionRequest?>(null) }
    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] == true
        val audioGranted = permissions[Manifest.permission.RECORD_AUDIO] == true

        pendingMediaRequest?.let { request ->
            val grantedResources = mutableListOf<String>()
            for (resource in request.resources) {
                if (resource == PermissionRequest.RESOURCE_VIDEO_CAPTURE && cameraGranted) {
                    grantedResources.add(resource)
                } else if (resource == PermissionRequest.RESOURCE_AUDIO_CAPTURE && audioGranted) {
                    grantedResources.add(resource)
                }
            }
            if (grantedResources.isNotEmpty()) {
                request.grant(grantedResources.toTypedArray())
            } else {
                request.deny()
            }
            pendingMediaRequest = null
        }
    }

    // Geolocation permissions
    var pendingLocationOrigin by remember { mutableStateOf<String?>(null) }
    var pendingLocationCallback by remember { mutableStateOf<GeolocationPermissions.Callback?>(null) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        pendingLocationCallback?.invoke(pendingLocationOrigin, granted, false)
        pendingLocationOrigin = null
        pendingLocationCallback = null
    }

    fun injectScripts(wv: WebView, targetUrl: String?) {
        // 1. Inject Notification Polyfill
        wv.evaluateJavascript(WebNotificationBridge.getNotificationPolyfillScript(), null)

        // 2. Inject Privacy Redaction Script
        val redactionScript = redactionManager.getRedactionScript(targetUrl ?: wv.url)
        if (redactionScript.isNotBlank()) {
            wv.evaluateJavascript(redactionScript, null)
        }
    }

    // React to Redaction rule changes
    LaunchedEffect(redactionVersion, webViewInstance) {
        val wv = webViewInstance ?: return@LaunchedEffect
        injectScripts(wv, wv.url)
    }

    // React to Desktop Mode changes
    LaunchedEffect(isDesktopMode, webViewInstance) {
        val wv = webViewInstance ?: return@LaunchedEffect
        val settings = wv.settings
        if (isDesktopMode) {
            settings.userAgentString = UserAgentHelper.getDesktopUserAgent()
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
        } else {
            val defaultUa = WebSettings.getDefaultUserAgent(context)
            settings.userAgentString = UserAgentHelper.sanitizeUserAgent(defaultUa)
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
        }
        wv.reload()
    }

    // Load portal URL if portal changes
    LaunchedEffect(portal) {
        hasError = false
        webViewInstance?.loadUrl(portal.url)
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )

                    // Configure WebSettings
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        allowFileAccess = true
                        allowContentAccess = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = true
                        displayZoomControls = false
                        setSupportZoom(true)
                        setSupportMultipleWindows(true)
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        cacheMode = WebSettings.LOAD_DEFAULT

                        val defaultUa = WebSettings.getDefaultUserAgent(ctx)
                        userAgentString = if (isDesktopMode || portal.defaultDesktop) {
                            UserAgentHelper.getDesktopUserAgent()
                        } else {
                            UserAgentHelper.sanitizeUserAgent(defaultUa)
                        }
                    }

                    // Register Native Notification Bridge
                    addJavascriptInterface(WebNotificationBridge(ctx), WebNotificationBridge.JAVASCRIPT_INTERFACE_NAME)

                    // Enable CookieManager
                    val cookieManager = CookieManager.getInstance()
                    cookieManager.setAcceptCookie(true)
                    cookieManager.setAcceptThirdPartyCookies(this, true)

                    // Algorithmic Dark Theme
                    if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                        WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, isDark)
                    }

                    // Download Handler
                    setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                        DownloadHandler.handleDownload(ctx, url, userAgent, contentDisposition, mimeType)
                    }

                    // WebChromeClient
                    webChromeClient = UnsikaWebChromeClient(
                        onProgressChangedCallback = { progress ->
                            loadingProgress = progress
                            isLoading = progress < 100
                        },
                        onReceivedTitleCallback = { title ->
                            onTitleChanged(title)
                        },
                        onShowFileChooserCallback = { filePathCallback, fileChooserParams ->
                            filePickerHelper.currentFilePathCallback = filePathCallback
                            val intent = filePickerHelper.createChooserIntent(fileChooserParams)
                            try {
                                fileChooserLauncher.launch(intent)
                                true
                            } catch (e: Exception) {
                                filePickerHelper.cancelCallback()
                                false
                            }
                        },
                        onMediaPermissionRequestCallback = { request ->
                            pendingMediaRequest = request
                            mediaPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.CAMERA,
                                    Manifest.permission.RECORD_AUDIO
                                )
                            )
                        },
                        onGeolocationPermissionRequestCallback = { origin, callback ->
                            pendingLocationOrigin = origin
                            pendingLocationCallback = callback
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    )

                    // WebViewClient
                    webViewClient = UnsikaWebViewClient(
                        context = ctx,
                        onPageStartedCallback = { url ->
                            isLoading = true
                            hasError = false
                            onUrlChanged(url)
                            injectScripts(this@apply, url)
                        },
                        onPageFinishedCallback = { url ->
                            isLoading = false
                            onUrlChanged(url)
                            injectScripts(this@apply, url)
                        },
                        onErrorCallback = { errorCode, description, failing ->
                            hasError = true
                            errorMessage = description
                            failingUrl = failing
                            isLoading = false
                        }
                    )

                    loadUrl(portal.url)
                    webViewInstance = this
                    onWebViewCreated(this)
                }
            },
            update = { wv ->
                webViewInstance = wv
            }
        )

        // Loading Progress Bar
        AnimatedVisibility(
            visible = isLoading,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            LinearProgressIndicator(
                progress = { loadingProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        // Error View Overlay
        if (hasError) {
            ErrorView(
                message = errorMessage,
                failingUrl = failingUrl,
                onRetry = {
                    hasError = false
                    webViewInstance?.reload()
                },
                onBackToHome = onBackToHome,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
