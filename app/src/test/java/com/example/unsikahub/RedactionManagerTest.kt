package com.example.unsikahub

import com.example.unsikahub.redaction.RedactionRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class RedactionManagerTest {

    @Test
    fun testRedactionRuleSerialization() {
        val rule = RedactionRule(
            id = "test-123",
            keyword = "41154030200001",
            replacement = "[NIM DIRAHASIAKAN]",
            isCaseSensitive = true,
            targetSite = "siska.unsika.ac.id",
            isEnabled = true
        )

        val json = rule.toJson()
        val restored = RedactionRule.fromJson(json)

        assertEquals(rule.id, restored.id)
        assertEquals(rule.keyword, restored.keyword)
        assertEquals(rule.replacement, restored.replacement)
        assertEquals(rule.isCaseSensitive, restored.isCaseSensitive)
        assertEquals(rule.targetSite, restored.targetSite)
        assertEquals(rule.isEnabled, restored.isEnabled)
    }

    @Test
    fun testSiteMatchingLogic() {
        val allRule = RedactionRule(keyword = "Budi", replacement = "***", targetSite = "all")
        val siskaRule = RedactionRule(keyword = "3.85", replacement = "X.XX", targetSite = "siska.unsika.ac.id")
        val elviraRule = RedactionRule(keyword = "Dosen", replacement = "Pengajar", targetSite = "elvira.unsika.ac.id")

        val siskaUrl = "https://siska.unsika.ac.id/khs"
        val elviraUrl = "https://elvira.unsika.ac.id/course"
        val gmailUrl = "https://mail.google.com/mail/u/0"

        // Simulated matching helper
        fun matches(rule: RedactionRule, url: String): Boolean {
            val target = rule.targetSite.lowercase()
            return target == "all" || url.contains(target)
        }

        assertTrue(matches(allRule, siskaUrl))
        assertTrue(matches(allRule, elviraUrl))
        assertTrue(matches(allRule, gmailUrl))

        assertTrue(matches(siskaRule, siskaUrl))
        assertFalse(matches(siskaRule, elviraUrl))

        assertTrue(matches(elviraRule, elviraUrl))
        assertFalse(matches(elviraRule, siskaUrl))
    }
}
