package com.example.unsikahub.web

/**
 * Customizes WebView User-Agent for seamless Google OAuth authentication and desktop compatibility.
 * Removes WebView-specific tokens ("Version/4.0", "; wv") that trigger Google's
 * "disallowed_useragent" blocker during sign-in on Google Classroom, Google Drive, Google Meet, and Colab.
 */
object UserAgentHelper {

    fun sanitizeUserAgent(originalUserAgent: String): String {
        return originalUserAgent
            .replace(Regex(";\\s*wv"), "")
            .replace(Regex("Version/\\d+\\.\\d+\\s*"), "")
            .trim()
    }

    fun getDesktopUserAgent(): String {
        return "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"
    }
}
