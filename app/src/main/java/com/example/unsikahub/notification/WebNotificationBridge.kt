package com.example.unsikahub.notification

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface

class WebNotificationBridge(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun showNotification(title: String?, body: String?, icon: String?, tag: String?) {
        mainHandler.post {
            WebNotificationHelper.showWebNotification(
                context = context,
                title = title ?: "Notifikasi",
                body = body ?: "",
                tag = tag
            )
        }
    }

    companion object {
        const val JAVASCRIPT_INTERFACE_NAME = "AndroidNotificationBridge"

        fun getNotificationPolyfillScript(): String {
            return """
            (function() {
                try {
                    function AndroidNotification(title, options) {
                        this.title = title || '';
                        this.options = options || {};
                        
                        const body = this.options.body || '';
                        const icon = this.options.icon || '';
                        const tag = this.options.tag || '';
                        
                        if (window.$JAVASCRIPT_INTERFACE_NAME) {
                            window.$JAVASCRIPT_INTERFACE_NAME.showNotification(title, body, icon, tag);
                        }
                    }

                    AndroidNotification.permission = 'granted';
                    AndroidNotification.requestPermission = function(callback) {
                        return new Promise(function(resolve) {
                            if (callback) callback('granted');
                            resolve('granted');
                        });
                    };

                    window.Notification = AndroidNotification;
                } catch(e) {
                    console.error("Notification polyfill error:", e);
                }
            })();
            """.trimIndent()
        }
    }
}
