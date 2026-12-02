package com.lernova.app.domain

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Local UI preference, not part of the learning data schema. */
class DefaultTemplatePreference(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("lernova_preferences", Context.MODE_PRIVATE)
    private val mutable = MutableStateFlow(prefs.getString("default_template_id", null))
    val id = mutable.asStateFlow()
    fun set(value: String?) {
        prefs.edit().apply {
            if (value == null) remove("default_template_id") else putString("default_template_id", value)
        }.apply()
        mutable.value = value
    }
}
