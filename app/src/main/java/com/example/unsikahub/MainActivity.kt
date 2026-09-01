package com.example.unsikahub

import android.content.Intent
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.unsikahub.theme.UnsikaHubTheme
import com.example.unsikahub.ui.UnsikaMainScaffold

class MainActivity : ComponentActivity() {

    private val incomingUrlState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Enable whole document capture for Android system scroll / long screenshot
        WebView.enableSlowWholeDocumentDraw()

        super.onCreate(savedInstanceState)

        // Capture incoming deep link if launched via ACTION_VIEW
        handleIncomingIntent(intent)

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.show(WindowInsetsCompat.Type.statusBars())

        setContent {
            UnsikaHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UnsikaMainScaffold(
                        incomingUrl = incomingUrlState.value,
                        onIncomingUrlConsumed = {
                            incomingUrlState.value = null
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (Intent.ACTION_VIEW == intent.action) {
            val dataString = intent.dataString
            if (!dataString.isNullOrBlank()) {
                incomingUrlState.value = dataString
            }
        }
    }
}
