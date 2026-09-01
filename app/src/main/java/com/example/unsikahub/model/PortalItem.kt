package com.example.unsikahub.model

import androidx.annotation.DrawableRes
import com.example.unsikahub.R

enum class PortalCategory {
    ACADEMIC_UNSIKA,
    GOOGLE_WORKSPACE
}

data class PortalItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String,
    @get:DrawableRes val iconRes: Int,
    val accentColorHex: Long,
    val category: PortalCategory,
    val defaultDesktop: Boolean = false
) {
    companion object {
        val ELVIRA = PortalItem(
            id = "elvira",
            title = "Elvira Unsika",
            subtitle = "LMS & E-Learning Perkuliahan Daring",
            url = "https://elvira.unsika.ac.id",
            iconRes = R.drawable.ic_elvira,
            accentColorHex = 0xFF2E7D32, // Forest Green
            category = PortalCategory.ACADEMIC_UNSIKA
        )

        val SISKA = PortalItem(
            id = "siska",
            title = "Siska Unsika",
            subtitle = "Sistem Informasi Akademik, KRS & Nilai",
            url = "https://siska.unsika.ac.id",
            iconRes = R.drawable.ic_siska,
            accentColorHex = 0xFF1565C0, // Rich Blue
            category = PortalCategory.ACADEMIC_UNSIKA
        )

        val SURATIF = PortalItem(
            id = "suratif",
            title = "Suratif Unsika",
            subtitle = "Layanan Surat & Administrasi Digital",
            url = "https://unsika.link/suratif",
            iconRes = R.drawable.ic_suratif,
            accentColorHex = 0xFFE65100, // Deep Orange
            category = PortalCategory.ACADEMIC_UNSIKA
        )

        val CLASSROOM = PortalItem(
            id = "classroom",
            title = "Google Classroom",
            subtitle = "Kelas Daring, Forum Diskusi & Tugas",
            url = "https://classroom.google.com",
            iconRes = R.drawable.ic_classroom,
            accentColorHex = 0xFF0F9D58, // Google Classroom Green
            category = PortalCategory.GOOGLE_WORKSPACE
        )

        val GMAIL = PortalItem(
            id = "gmail",
            title = "Gmail",
            subtitle = "Email Kampus & Komunikasi Akademik",
            url = "https://mail.google.com",
            iconRes = R.drawable.ic_gmail,
            accentColorHex = 0xFFEA4335, // Gmail Red
            category = PortalCategory.GOOGLE_WORKSPACE
        )

        val DRIVE = PortalItem(
            id = "drive",
            title = "Google Drive",
            subtitle = "Penyimpanan Berkas & Dokumen Cloud",
            url = "https://drive.google.com",
            iconRes = R.drawable.ic_drive,
            accentColorHex = 0xFF1A73E8, // Google Drive Blue
            category = PortalCategory.GOOGLE_WORKSPACE
        )

        val MEET = PortalItem(
            id = "meet",
            title = "Google Meet",
            subtitle = "Video Conference & Kuliah Daring",
            url = "https://meet.google.com",
            iconRes = R.drawable.ic_meet,
            accentColorHex = 0xFF00897B, // Teal
            category = PortalCategory.GOOGLE_WORKSPACE
        )

        val COLAB = PortalItem(
            id = "colab",
            title = "Google Colab",
            subtitle = "Jupyter Notebook & Riset Python",
            url = "https://colab.research.google.com",
            iconRes = R.drawable.ic_colab,
            accentColorHex = 0xFFE64A19, // Flame Orange
            category = PortalCategory.GOOGLE_WORKSPACE,
            defaultDesktop = false
        )

        val ALL_PORTALS: List<PortalItem> = listOf(
            ELVIRA,
            SISKA,
            SURATIF,
            CLASSROOM,
            GMAIL,
            DRIVE,
            MEET,
            COLAB
        )

        val UNSIKA_PORTALS: List<PortalItem> = listOf(
            ELVIRA,
            SISKA,
            SURATIF
        )

        val GOOGLE_PORTALS: List<PortalItem> = listOf(
            CLASSROOM,
            GMAIL,
            DRIVE,
            MEET,
            COLAB
        )

        fun findById(id: String?): PortalItem? {
            if (id == null) return null
            return ALL_PORTALS.find { it.id.equals(id, ignoreCase = true) }
        }

        fun findByUrl(url: String?): PortalItem? {
            if (url == null) return null
            val normalized = url.trim().lowercase()
            return ALL_PORTALS.find { normalized.startsWith(it.url.lowercase()) }
        }

        fun fromDeepLinkUrl(url: String?): PortalItem? {
            if (url.isNullOrBlank()) return null
            val matching = findByUrl(url)
            if (matching != null) {
                return matching.copy(url = url)
            }

            val lowerUrl = url.lowercase()
            val isUnsika = lowerUrl.contains("unsika.ac.id") || lowerUrl.contains("unsika.link")
            return PortalItem(
                id = "custom_deeplink",
                title = if (isUnsika) "Portal UNSIKA" else "Google Service",
                subtitle = url.removePrefix("https://").removePrefix("http://"),
                url = url,
                iconRes = if (isUnsika) R.drawable.ic_unsika_logo else R.drawable.ic_classroom,
                accentColorHex = if (isUnsika) 0xFF1B365D else 0xFF4285F4,
                category = if (isUnsika) PortalCategory.ACADEMIC_UNSIKA else PortalCategory.GOOGLE_WORKSPACE
            )
        }
    }
}
