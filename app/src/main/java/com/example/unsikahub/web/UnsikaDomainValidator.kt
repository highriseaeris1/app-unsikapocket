package com.example.unsikahub.web

import java.net.URI

object UnsikaDomainValidator {

    // Allowed base domain suffixes that should be rendered internally inside WebView
    private val ALLOWED_DOMAIN_PATTERNS = listOf(
        // Unsika Academic & Campus Domains
        "unsika.ac.id",
        "unsika.link",
        
        // Google Services & Ecosystem
        "classroom.google.com",
        "mail.google.com",
        "drive.google.com",
        "meet.google.com",
        "colab.research.google.com",
        "google.com",
        "google.co.id",
        "gstatic.com",
        "googleusercontent.com",
        "googleapis.com",
        "googlevideo.com",
        "gvt1.com",
        "forms.gle",
        "appsheet.com",
        "youtube.com",
        "youtu.be"
    )

    private val ALLOWED_INTERNAL_SCHEMES = setOf(
        "about",
        "data",
        "blob",
        "javascript"
    )

    private val SYSTEM_INTENT_SCHEMES = setOf(
        "tel",
        "mailto",
        "sms",
        "smsto",
        "mms",
        "mmsto",
        "whatsapp",
        "intent",
        "geo",
        "market"
    )

    fun isAllowedInWebView(urlString: String?): Boolean {
        if (urlString.isNullOrBlank()) return false
        
        val parsed = parseUri(urlString) ?: return false
        val scheme = parsed.scheme?.lowercase() ?: return false

        if (scheme in ALLOWED_INTERNAL_SCHEMES) {
            return true
        }

        if (scheme != "http" && scheme != "https") {
            return false
        }

        val host = parsed.host?.lowercase() ?: return false

        return isAllowedHost(host)
    }

    fun isAllowedHost(host: String): Boolean {
        val normalizedHost = host.lowercase()
        return ALLOWED_DOMAIN_PATTERNS.any { pattern ->
            normalizedHost == pattern || normalizedHost.endsWith(".$pattern")
        }
    }

    fun isSystemIntentScheme(urlString: String?): Boolean {
        if (urlString.isNullOrBlank()) return false
        val parsed = parseUri(urlString) ?: return false
        val scheme = parsed.scheme?.lowercase() ?: return false
        return scheme in SYSTEM_INTENT_SCHEMES
    }

    fun sanitizeUrl(input: String?): String {
        if (input.isNullOrBlank()) return "about:blank"
        val trimmed = input.trim()
        return if (!trimmed.startsWith("http://", ignoreCase = true) &&
            !trimmed.startsWith("https://", ignoreCase = true) &&
            !trimmed.startsWith("about:", ignoreCase = true)
        ) {
            "https://$trimmed"
        } else {
            trimmed
        }
    }

    private data class ParsedUri(val scheme: String?, val host: String?)

    private fun parseUri(urlString: String): ParsedUri? {
        return try {
            val javaUri = URI(urlString)
            var host = javaUri.host
            if (host == null && urlString.contains("://")) {
                val afterScheme = urlString.substringAfter("://")
                val candidate = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
                host = candidate.substringBefore(':')
            }
            ParsedUri(javaUri.scheme, host)
        } catch (e: Exception) {
            try {
                val scheme = if (urlString.contains(':')) urlString.substringBefore(':') else null
                var host: String? = null
                if (urlString.contains("://")) {
                    val afterScheme = urlString.substringAfter("://")
                    val candidate = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
                    host = candidate.substringBefore(':')
                }
                ParsedUri(scheme, host)
            } catch (e2: Exception) {
                null
            }
        }
    }
}
