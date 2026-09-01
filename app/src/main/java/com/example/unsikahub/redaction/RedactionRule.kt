package com.example.unsikahub.redaction

import org.json.JSONObject
import java.util.UUID

data class RedactionRule(
    val id: String = UUID.randomUUID().toString(),
    val keyword: String,
    val replacement: String = "[DIRAHASIAKAN]",
    val isCaseSensitive: Boolean = false,
    val targetSite: String = "all", // "all" or specific host e.g. "siska.unsika.ac.id"
    val isEnabled: Boolean = true
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("keyword", keyword)
            put("replacement", replacement)
            put("isCaseSensitive", isCaseSensitive)
            put("targetSite", targetSite)
            put("isEnabled", isEnabled)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): RedactionRule {
            return RedactionRule(
                id = json.optString("id", UUID.randomUUID().toString()),
                keyword = json.optString("keyword", ""),
                replacement = json.optString("replacement", "[DIRAHASIAKAN]"),
                isCaseSensitive = json.optBoolean("isCaseSensitive", false),
                targetSite = json.optString("targetSite", "all"),
                isEnabled = json.optBoolean("isEnabled", true)
            )
        }
    }
}
