package com.example.unsikahub.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.unsikahub.R
import com.example.unsikahub.model.PortalItem
import com.example.unsikahub.ui.components.UnsikaTopBar
import com.example.unsikahub.ui.drawer.UnsikaSidebarDrawer
import com.example.unsikahub.ui.home.UnsikaHomeScreen
import com.example.unsikahub.ui.redaction.RedactionSettingsDialog
import com.example.unsikahub.ui.web.UnsikaWebViewScreen
import kotlinx.coroutines.launch

@Composable
fun UnsikaMainScaffold(
    incomingUrl: String? = null,
    onIncomingUrlConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("unsika_ui_prefs", Context.MODE_PRIVATE) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var currentPortal by remember { mutableStateOf<PortalItem?>(null) }
    var isDesktopMode by rememberSaveable { mutableStateOf(false) }
    var isTopBarVisible by rememberSaveable { mutableStateOf(prefs.getBoolean("key_topbar_visible", true)) }
    var showRedactionDialog by remember { mutableStateOf(false) }
    var redactionVersion by remember { mutableIntStateOf(0) }

    var activePageTitle by remember { mutableStateOf<String?>(null) }
    var activePageUrl by remember { mutableStateOf<String?>(null) }
    var activeWebView by remember { mutableStateOf<WebView?>(null) }

    // React to Incoming Deep Link / Supported Links
    LaunchedEffect(incomingUrl) {
        if (!incomingUrl.isNullOrBlank()) {
            val resolved = PortalItem.fromDeepLinkUrl(incomingUrl)
            if (resolved != null) {
                currentPortal = resolved
                activePageUrl = incomingUrl
            }
            onIncomingUrlConsumed()
        }
    }

    // Unified Back Press Handler
    BackHandler {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (currentPortal != null) {
            if (activeWebView?.canGoBack() == true) {
                activeWebView?.goBack()
            } else {
                currentPortal = null
                activePageTitle = null
                activePageUrl = null
            }
        }
    }

    fun reloadActive() {
        activeWebView?.reload()
    }

    fun toggleTopBarVisibility() {
        val newVisibility = !isTopBarVisible
        isTopBarVisible = newVisibility
        prefs.edit().putBoolean("key_topbar_visible", newVisibility).apply()
        val msg = if (newVisibility) "Top Bar ditampilkan" else "Top Bar disembunyikan (Layar Penuh)"
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun clearCacheAndCookies() {
        try {
            activeWebView?.clearCache(true)
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()
            Toast.makeText(context, "Cache dan cookie berhasil dibersihkan", Toast.LENGTH_SHORT).show()
            activeWebView?.reload()
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membersihkan cache: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyActiveUrl() {
        val targetUrl = activePageUrl ?: currentPortal?.url ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("URL", targetUrl)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Tautan disalin ke papan klip", Toast.LENGTH_SHORT).show()
    }

    fun shareActiveUrl() {
        val targetUrl = activePageUrl ?: currentPortal?.url ?: return
        val title = activePageTitle ?: currentPortal?.title ?: "Unsika Hub"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, "$title\n$targetUrl")
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Bagikan Tautan")
        context.startActivity(shareIntent)
    }

    fun openInExternalBrowser() {
        val targetUrl = activePageUrl ?: currentPortal?.url ?: return
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Tidak dapat membuka browser luar", Toast.LENGTH_SHORT).show()
        }
    }

    // Redaction Settings Dialog
    if (showRedactionDialog) {
        RedactionSettingsDialog(
            onDismiss = { showRedactionDialog = false },
            onRulesChanged = { redactionVersion++ }
        )
    }

    // Disable drawer edge swipe gesture when browsing inside WebView to avoid gesture conflicts
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentPortal == null, // Only enabled on Home screen, prevents sensitive gesture clash in WebView
        drawerContent = {
            UnsikaSidebarDrawer(
                currentPortal = currentPortal,
                isDesktopMode = isDesktopMode,
                isTopBarVisible = isTopBarVisible,
                onSelectHome = {
                    currentPortal = null
                    activePageTitle = null
                    activePageUrl = null
                    scope.launch { drawerState.close() }
                },
                onSelectPortal = { portal ->
                    currentPortal = portal
                    scope.launch { drawerState.close() }
                },
                onReload = {
                    reloadActive()
                    scope.launch { drawerState.close() }
                },
                onToggleDesktopMode = {
                    isDesktopMode = !isDesktopMode
                },
                onToggleTopBarVisible = {
                    toggleTopBarVisibility()
                    scope.launch { drawerState.close() }
                },
                onOpenRedactionSettings = {
                    showRedactionDialog = true
                    scope.launch { drawerState.close() }
                },
                onClearCache = {
                    clearCacheAndCookies()
                    scope.launch { drawerState.close() }
                },
                onShare = {
                    shareActiveUrl()
                    scope.launch { drawerState.close() }
                },
                onOpenExternal = {
                    openInExternalBrowser()
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                AnimatedVisibility(
                    visible = isTopBarVisible || currentPortal == null,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    UnsikaTopBar(
                        currentPortal = currentPortal,
                        pageTitle = activePageTitle,
                        isDesktopMode = isDesktopMode,
                        onMenuClick = {
                            scope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        },
                        onHomeClick = {
                            currentPortal = null
                            activePageTitle = null
                            activePageUrl = null
                        },
                        onReloadClick = { reloadActive() },
                        onToggleDesktopMode = { isDesktopMode = !isDesktopMode },
                        onToggleHideTopBar = { toggleTopBarVisibility() },
                        onOpenRedactionSettings = { showRedactionDialog = true },
                        onCopyUrlClick = { copyActiveUrl() },
                        onShareUrlClick = { shareActiveUrl() },
                        onOpenInBrowserClick = { openInExternalBrowser() },
                        onClearCacheClick = { clearCacheAndCookies() }
                    )
                }
            },
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isTopBarVisible || currentPortal == null) innerPadding else androidx.compose.foundation.layout.PaddingValues(0.dp))
            ) {
                if (currentPortal == null) {
                    UnsikaHomeScreen(
                        onSelectPortal = { portal ->
                            currentPortal = portal
                        }
                    )
                } else {
                    UnsikaWebViewScreen(
                        portal = currentPortal!!,
                        isDesktopMode = isDesktopMode,
                        onTitleChanged = { title -> activePageTitle = title },
                        onUrlChanged = { url -> activePageUrl = url },
                        onBackToHome = {
                            currentPortal = null
                            activePageTitle = null
                            activePageUrl = null
                        },
                        onWebViewCreated = { wv -> activeWebView = wv },
                        redactionVersion = redactionVersion
                    )
                }

                // Floating Action Trigger when TopBar is hidden in WebView mode
                if (!isTopBarVisible && currentPortal != null) {
                    FloatingActionButton(
                        onClick = {
                            scope.launch { drawerState.open() }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                            .size(48.dp),
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_menu),
                            contentDescription = "Buka Menu",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
