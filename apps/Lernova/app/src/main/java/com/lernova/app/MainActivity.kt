package com.lernova.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lernova.app.ui.design.BloomTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val catalog = com.lernova.app.domain.ModuleCatalog((application as LernovaApplication).database, (application as LernovaApplication).defaultTemplate)
        val preferences = (application as LernovaApplication).uiPreferences
        setContent {
            val appearance by preferences.appearance.collectAsStateWithLifecycle()
            val dark = appearance.dark(isSystemInDarkTheme())
            BloomTheme(dark = dark) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    com.lernova.app.ui.LernovaRoot(catalog, preferences)
                }
            }
        }
    }
}
