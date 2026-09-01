package com.example.unsikahub

import com.example.unsikahub.web.UnsikaDomainValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class UnsikaDomainValidatorTest {

    @Test
    fun testUnsikaAcademicDomainsAllowed() {
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://elvira.unsika.ac.id"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://elvira.unsika.ac.id/login/index.php"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://siska.unsika.ac.id"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://siska.unsika.ac.id/dashboard"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://unsika.link/suratif"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://suratif.unsika.ac.id"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://sso.unsika.ac.id/auth"))
    }

    @Test
    fun testGoogleServicesAllowed() {
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://mail.google.com"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://mail.google.com/mail/u/0/#inbox"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://classroom.google.com"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://classroom.google.com/u/0/h"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://drive.google.com"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://drive.google.com/drive/my-drive"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://meet.google.com"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://meet.google.com/abc-defg-hij"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://colab.research.google.com"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://accounts.google.com/signin/v2/identifier"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://myaccount.google.com"))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://docs.google.com/forms/d/e/1FAIpQLSc..."))
        assertTrue(UnsikaDomainValidator.isAllowedInWebView("https://forms.gle/xyz123"))
    }

    @Test
    fun testExternalDomainsRejected() {
        assertFalse(UnsikaDomainValidator.isAllowedInWebView("https://facebook.com"))
        assertFalse(UnsikaDomainValidator.isAllowedInWebView("https://instagram.com"))
        assertFalse(UnsikaDomainValidator.isAllowedInWebView("https://tiktok.com"))
        assertFalse(UnsikaDomainValidator.isAllowedInWebView("https://malicious-site.xyz"))
        assertFalse(UnsikaDomainValidator.isAllowedInWebView(null))
        assertFalse(UnsikaDomainValidator.isAllowedInWebView(""))
    }

    @Test
    fun testSystemIntentSchemes() {
        assertTrue(UnsikaDomainValidator.isSystemIntentScheme("tel:+628123456789"))
        assertTrue(UnsikaDomainValidator.isSystemIntentScheme("mailto:helpdesk@unsika.ac.id"))
        assertTrue(UnsikaDomainValidator.isSystemIntentScheme("whatsapp://send?phone=628123456789"))
        assertTrue(UnsikaDomainValidator.isSystemIntentScheme("sms:08123456789"))
        assertFalse(UnsikaDomainValidator.isSystemIntentScheme("https://elvira.unsika.ac.id"))
    }

    @Test
    fun testSanitizeUrl() {
        assertEquals("https://elvira.unsika.ac.id", UnsikaDomainValidator.sanitizeUrl("elvira.unsika.ac.id"))
        assertEquals("https://siska.unsika.ac.id", UnsikaDomainValidator.sanitizeUrl("https://siska.unsika.ac.id"))
        assertEquals("http://unsika.link", UnsikaDomainValidator.sanitizeUrl("http://unsika.link"))
        assertEquals("about:blank", UnsikaDomainValidator.sanitizeUrl(null))
        assertEquals("about:blank", UnsikaDomainValidator.sanitizeUrl("  "))
    }
}
