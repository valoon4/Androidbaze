package com.lernova.app.ui

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.lernova.app.domain.DraftStore

@Composable
internal fun rememberDraftStore(): DraftStore {
    val context = LocalContext.current.applicationContext
    return remember(context) { DraftStore(context) }
}
