package com.lernova.app

import android.app.Application
import com.lernova.app.data.LernovaDatabase

class LernovaApplication : Application() {
    val uiPreferences by lazy { com.lernova.app.domain.UiPreferences(this) }
    val defaultTemplate by lazy { com.lernova.app.domain.DefaultTemplatePreference(this) }
    val database by lazy { LernovaDatabase.open(this) }
}
