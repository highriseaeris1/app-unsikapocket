package com.example.unsikahub

import com.example.unsikahub.web.UserAgentHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class UserAgentHelperTest {

    @Test
    fun testSanitizeUserAgentRemovesWebViewTokens() {
        val original = "Mozilla/5.0 (Linux; Android 14; Pixel 8; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/128.0.6613.88 Mobile Safari/537.36"
        val sanitized = UserAgentHelper.sanitizeUserAgent(original)

        assertFalse(sanitized.contains("; wv"))
        assertFalse(sanitized.contains(";wv"))
        assertFalse(sanitized.contains("Version/4.0"))
        assertTrue(sanitized.contains("Chrome/128.0.6613.88"))
        assertTrue(sanitized.contains("Mobile Safari/537.36"))
        assertTrue(sanitized.contains("Pixel 8"))
    }

    @Test
    fun testSanitizeUserAgentCleanStringRemainsClean() {
        val cleanUa = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.6613.88 Mobile Safari/537.36"
        val sanitized = UserAgentHelper.sanitizeUserAgent(cleanUa)
        assertEquals(cleanUa, sanitized)
    }

    @Test
    fun testDesktopUserAgentFormat() {
        val desktopUa = UserAgentHelper.getDesktopUserAgent()
        assertTrue(desktopUa.contains("X11; Linux x86_64"))
        assertTrue(desktopUa.contains("Chrome/"))
        assertTrue(desktopUa.contains("Safari/537.36"))
    }
}
