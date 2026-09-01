package com.example.unsikahub

import com.example.unsikahub.web.DocumentViewerHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class DocumentViewerHelperTest {

    @Test
    fun testIsDocumentUrlIdentifiesDocumentExtensions() {
        assertTrue(DocumentViewerHelper.isDocumentUrl("https://elvira.unsika.ac.id/pluginfile.php/123/mod_resource/content/1/Modul_1.pdf"))
        assertTrue(DocumentViewerHelper.isDocumentUrl("https://siska.unsika.ac.id/cetak_krs.php?format=pdf"))
        assertTrue(DocumentViewerHelper.isDocumentUrl("https://example.com/files/laporan.docx"))
        assertTrue(DocumentViewerHelper.isDocumentUrl("https://example.com/files/data_mahasiswa.xlsx"))
        assertTrue(DocumentViewerHelper.isDocumentUrl("https://example.com/files/presentasi.pptx"))
        assertTrue(DocumentViewerHelper.isDocumentUrl("https://example.com/files/tugas_akhir.zip"))
        assertTrue(DocumentViewerHelper.isDocumentUrl("https://example.com/files/dataset.csv"))
    }

    @Test
    fun testIsDocumentUrlRejectsStandardWebPages() {
        assertFalse(DocumentViewerHelper.isDocumentUrl("https://elvira.unsika.ac.id/login/index.php"))
        assertFalse(DocumentViewerHelper.isDocumentUrl("https://siska.unsika.ac.id/dashboard"))
        assertFalse(DocumentViewerHelper.isDocumentUrl("https://classroom.google.com/u/0/h"))
        assertFalse(DocumentViewerHelper.isDocumentUrl("https://meet.google.com/abc-defg-hij"))
        assertFalse(DocumentViewerHelper.isDocumentUrl(null))
        assertFalse(DocumentViewerHelper.isDocumentUrl(""))
    }

    @Test
    fun testGetMimeType() {
        assertEquals("application/pdf", DocumentViewerHelper.getMimeType("https://elvira.unsika.ac.id/materi.pdf"))
        assertEquals("application/vnd.openxmlformats-officedocument.wordprocessingml.document", DocumentViewerHelper.getMimeType("https://example.com/tugas.docx"))
        assertEquals("application/msword", DocumentViewerHelper.getMimeType("https://example.com/tugas.doc"))
        assertEquals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", DocumentViewerHelper.getMimeType("https://example.com/rekap.xlsx"))
        assertEquals("application/vnd.openxmlformats-officedocument.presentationml.presentation", DocumentViewerHelper.getMimeType("https://example.com/slide.pptx"))
        assertEquals("application/zip", DocumentViewerHelper.getMimeType("https://example.com/berkas.zip"))
        assertEquals("text/csv", DocumentViewerHelper.getMimeType("https://example.com/data.csv"))
    }
}
