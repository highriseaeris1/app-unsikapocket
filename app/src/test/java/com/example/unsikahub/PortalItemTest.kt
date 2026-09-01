package com.example.unsikahub

import com.example.unsikahub.model.PortalCategory
import com.example.unsikahub.model.PortalItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class PortalItemTest {

    @Test
    fun testAllEightPortalsConfigured() {
        val portals = PortalItem.ALL_PORTALS
        assertEquals(8, portals.size)

        val ids = portals.map { it.id }.toSet()
        assertTrue(ids.contains("elvira"))
        assertTrue(ids.contains("siska"))
        assertTrue(ids.contains("suratif"))
        assertTrue(ids.contains("classroom"))
        assertTrue(ids.contains("gmail"))
        assertTrue(ids.contains("drive"))
        assertTrue(ids.contains("meet"))
        assertTrue(ids.contains("colab"))
    }

    @Test
    fun testUnsikaAndGooglePortalsCategories() {
        assertEquals(3, PortalItem.UNSIKA_PORTALS.size)
        assertEquals(5, PortalItem.GOOGLE_PORTALS.size)

        assertTrue(PortalItem.UNSIKA_PORTALS.all { it.category == PortalCategory.ACADEMIC_UNSIKA })
        assertTrue(PortalItem.GOOGLE_PORTALS.all { it.category == PortalCategory.GOOGLE_WORKSPACE })
    }

    @Test
    fun testFindById() {
        val gmail = PortalItem.findById("gmail")
        assertNotNull(gmail)
        assertEquals("https://mail.google.com", gmail?.url)

        val elvira = PortalItem.findById("elvira")
        assertNotNull(elvira)
        assertEquals("https://elvira.unsika.ac.id", elvira?.url)

        assertNull(PortalItem.findById("nonexistent"))
        assertNull(PortalItem.findById(null))
    }

    @Test
    fun testFindByUrl() {
        val gmail = PortalItem.findByUrl("https://mail.google.com/mail/u/0/#inbox")
        assertNotNull(gmail)
        assertEquals("gmail", gmail?.id)

        val siska = PortalItem.findByUrl("https://siska.unsika.ac.id/login")
        assertNotNull(siska)
        assertEquals("siska", siska?.id)

        assertNull(PortalItem.findByUrl("https://randomdomain.com"))
        assertNull(PortalItem.findByUrl(null))
    }

    @Test
    fun testFromDeepLinkUrl() {
        val gmailLink = PortalItem.fromDeepLinkUrl("https://mail.google.com/mail/u/0/#inbox")
        assertNotNull(gmailLink)
        assertEquals("Gmail", gmailLink?.title)

        val elviraAssignment = PortalItem.fromDeepLinkUrl("https://elvira.unsika.ac.id/mod/assign/view.php?id=999")
        assertNotNull(elviraAssignment)
        assertEquals("Elvira Unsika", elviraAssignment?.title)

        assertNull(PortalItem.fromDeepLinkUrl(null))
    }
}
