package com.lernova.app.domain

import android.content.Context
import org.json.JSONObject

/** Drafts are local, separate from committed learning data. One draft per editor and target. */
class DraftStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("lernova_drafts", Context.MODE_PRIVATE)
    fun read(key: String, baseline: String): String? {
        val raw = prefs.getString(key,null) ?: return null
        return runCatching {
            val value = JSONObject(raw)
            if (value.getString("baseline") == baseline) value.getString("text") else null
        }.getOrNull()
    }
    fun write(key: String, baseline: String, text: String) {
        prefs.edit().putString(key,JSONObject().put("baseline",baseline).put("text",text).toString()).apply()
    }
    fun clear(key: String) { prefs.edit().remove(key).apply() }
    fun clearAll() { prefs.edit().clear().apply() }
}
object DraftKeys {
    fun editor(kind: String, parent: String?, id: String?): String =
        listOf(kind,parent.orEmpty(),id.orEmpty()).joinToString(":") { "${it.length}:$it" }
}
