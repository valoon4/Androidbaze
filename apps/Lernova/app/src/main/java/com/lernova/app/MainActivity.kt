package com.lernova.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val catalog = com.lernova.app.domain.ModuleCatalog((application as LernovaApplication).database, (application as LernovaApplication).defaultTemplate)
        val preferences = (application as LernovaApplication).uiPreferences
        setContent {
            val appearance by preferences.appearance.collectAsStateWithLifecycle()
            val dark = appearance.dark(isSystemInDarkTheme())
            val colors = if (dark) darkColorScheme(primary = Color(0xFFC1B5F8), onPrimary = Color(0xFF25243A), background = Color(0xFF171821), surface = Color(0xFF242530), onBackground = Color(0xFFF6F7FB), onSurface = Color(0xFFF6F7FB), onSurfaceVariant = Color(0xFFB9BAC8), outline = Color(0xFFA3A4B3), surfaceVariant = Color(0xFF414252), error = Color(0xFFFFB4B9), onError = Color(0xFF4B0916))
            else lightColorScheme(primary = Color(0xFF5140AD), onPrimary = Color.White, background = Color(0xFFF6F7FB), surface = Color.White, onBackground = Color(0xFF25243A), onSurface = Color(0xFF25243A), onSurfaceVariant = Color(0xFF656575), outline = Color(0xFF777786), surfaceVariant = Color(0xFFE4E2EB), error = Color(0xFFA32638), onError = Color.White)
            MaterialTheme(colorScheme = colors) {
                Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
                    com.lernova.app.ui.LernovaRoot(catalog, preferences)
                }
            }
        }
    }
}
