package com.example.unsikahub.redaction

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI

class RedactionManager private constructor(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "unsika_redaction_prefs"
        private const val KEY_MASTER_ENABLED = "key_redaction_master_enabled"
        private const val KEY_RULES_JSON = "key_redaction_rules_json"

        @Volatile
        private var INSTANCE: RedactionManager? = null

        fun getInstance(context: Context): RedactionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: RedactionManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    var isMasterEnabled: Boolean
        get() = prefs.getBoolean(KEY_MASTER_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_MASTER_ENABLED, value).apply()

    fun getRules(): List<RedactionRule> {
        val jsonStr = prefs.getString(KEY_RULES_JSON, null) ?: return getDefaultRules()
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<RedactionRule>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(RedactionRule.fromJson(obj))
            }
            list
        } catch (e: Exception) {
            getDefaultRules()
        }
    }

    fun saveRules(rules: List<RedactionRule>) {
        val array = JSONArray()
        for (rule in rules) {
            array.put(rule.toJson())
        }
        prefs.edit().putString(KEY_RULES_JSON, array.toString()).apply()
    }

    fun addRule(rule: RedactionRule) {
        val current = getRules().toMutableList()
        current.add(rule)
        saveRules(current)
    }

    fun updateRule(updatedRule: RedactionRule) {
        val current = getRules().toMutableList()
        val index = current.indexOfFirst { it.id == updatedRule.id }
        if (index != -1) {
            current[index] = updatedRule
            saveRules(current)
        }
    }

    fun deleteRule(ruleId: String) {
        val current = getRules().filter { it.id != ruleId }
        saveRules(current)
    }

    fun toggleRule(ruleId: String, isEnabled: Boolean) {
        val current = getRules().map {
            if (it.id == ruleId) it.copy(isEnabled = isEnabled) else it
        }
        saveRules(current)
    }

    private fun getDefaultRules(): List<RedactionRule> {
        return emptyList()
    }

    /**
     * Filters active rules matching the current website host.
     */
    fun getActiveRulesForUrl(url: String?): List<RedactionRule> {
        if (!isMasterEnabled) return emptyList()
        val allRules = getRules().filter { it.isEnabled && it.keyword.isNotBlank() }
        if (allRules.isEmpty()) return emptyList()

        if (url.isNullOrBlank()) {
            return allRules.filter { it.targetSite.equals("all", ignoreCase = true) }
        }

        val host = try {
            val uri = URI(url)
            uri.host?.lowercase() ?: url.substringAfter("://").substringBefore('/')
        } catch (e: Exception) {
            url.substringAfter("://").substringBefore('/')
        }

        return allRules.filter { rule ->
            val target = rule.targetSite.trim().lowercase()
            target == "all" || host == target || host.endsWith(".$target")
        }
    }

    /**
     * Generates a client-side JavaScript script to redact matching text nodes and watch dynamic DOM changes.
     */
    fun getRedactionScript(url: String?): String {
        val activeRules = getActiveRulesForUrl(url)
        if (activeRules.isEmpty()) return ""

        val rulesJsonArray = JSONArray()
        for (rule in activeRules) {
            val obj = JSONObject().apply {
                put("keyword", rule.keyword)
                put("replacement", rule.replacement)
                put("isCaseSensitive", rule.isCaseSensitive)
            }
            rulesJsonArray.put(obj)
        }

        val rulesJsonString = rulesJsonArray.toString()

        return """
        (function() {
            try {
                const rules = $rulesJsonString;
                if (!rules || rules.length === 0) return;

                function escapeRegExp(string) {
                    return string.replace(/[.*+?^${'$'}()|[\]\\]/g, '\\$&');
                }

                const compiledRules = rules.map(function(r) {
                    return {
                        regex: new RegExp(escapeRegExp(r.keyword), r.isCaseSensitive ? 'g' : 'gi'),
                        replacement: r.replacement
                    };
                });

                function redactTextNode(node) {
                    if (!node || node.nodeType !== Node.TEXT_NODE) return;
                    const parent = node.parentElement;
                    if (parent) {
                        const tag = parent.tagName ? parent.tagName.toUpperCase() : '';
                        if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'TEXTAREA' || tag === 'INPUT' || parent.isContentEditable) {
                            return;
                        }
                    }
                    
                    let val = node.nodeValue;
                    if (!val) return;
                    let changed = false;
                    for (let i = 0; i < compiledRules.length; i++) {
                        const r = compiledRules[i];
                        if (r.regex.test(val)) {
                            val = val.replace(r.regex, r.replacement);
                            changed = true;
                        }
                    }
                    if (changed) {
                        node.nodeValue = val;
                    }
                }

                function walkTextNodes(root) {
                    if (!root) return;
                    const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, null, false);
                    let node;
                    while ((node = walker.nextNode())) {
                        redactTextNode(node);
                    }
                }

                if (document.body) {
                    walkTextNodes(document.body);
                }

                if (!window.__unsika_redactor_observer) {
                    window.__unsika_redactor_observer = new MutationObserver(function(mutations) {
                        for (let m = 0; m < mutations.length; m++) {
                            const mutation = mutations[m];
                            if (mutation.type === 'characterData') {
                                redactTextNode(mutation.target);
                            } else if (mutation.addedNodes) {
                                for (let n = 0; n < mutation.addedNodes.length; n++) {
                                    const added = mutation.addedNodes[n];
                                    if (added.nodeType === Node.TEXT_NODE) {
                                        redactTextNode(added);
                                    } else if (added.nodeType === Node.ELEMENT_NODE) {
                                        walkTextNodes(added);
                                    }
                                }
                            }
                        }
                    });

                    if (document.body) {
                        window.__unsika_redactor_observer.observe(document.body, { childList: true, subtree: true, characterData: true });
                    } else {
                        document.addEventListener('DOMContentLoaded', function() {
                            walkTextNodes(document.body);
                            window.__unsika_redactor_observer.observe(document.body, { childList: true, subtree: true, characterData: true });
                        });
                    }
                }
            } catch (e) {
                console.error("Redaction error:", e);
            }
        })();
        """.trimIndent()
    }
}
