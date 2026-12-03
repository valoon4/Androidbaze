package com.lernova.app.ui.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lernova.app.R

internal object BloomIcons {
    val moduleKeys = setOf("book","brain","chart","leaf","science","language","star")
    val resources = mapOf(
        "book" to R.drawable.bloom_book,
        "brain" to R.drawable.bloom_brain,
        "chart" to R.drawable.bloom_chart,
        "leaf" to R.drawable.bloom_leaf,
        "science" to R.drawable.bloom_science,
        "language" to R.drawable.bloom_language,
        "star" to R.drawable.bloom_star,
        "overview" to R.drawable.bloom_overview,
        "modules" to R.drawable.bloom_modules,
        "templates" to R.drawable.bloom_templates,
        "settings" to R.drawable.bloom_settings,
        "back" to R.drawable.bloom_back,
        "forward" to R.drawable.bloom_forward,
        "search" to R.drawable.bloom_search,
        "clear" to R.drawable.bloom_clear,
        "filter" to R.drawable.bloom_filter,
        "add" to R.drawable.bloom_add,
        "more" to R.drawable.bloom_more,
        "edit" to R.drawable.bloom_edit,
        "duplicate" to R.drawable.bloom_duplicate,
        "archive" to R.drawable.bloom_archive,
        "unarchive" to R.drawable.bloom_unarchive,
        "delete" to R.drawable.bloom_delete,
        "up" to R.drawable.bloom_up,
        "down" to R.drawable.bloom_down,
        "undo" to R.drawable.bloom_undo,
        "expand" to R.drawable.bloom_expand,
        "collapse" to R.drawable.bloom_collapse,
        "check" to R.drawable.bloom_check,
        "close" to R.drawable.bloom_close,
        "import" to R.drawable.bloom_import_file,
        "export" to R.drawable.bloom_export_file,
        "info" to R.drawable.bloom_info,
        "error" to R.drawable.bloom_error,
        "system" to R.drawable.bloom_system,
        "sun" to R.drawable.bloom_sun,
        "moon" to R.drawable.bloom_moon
    )
    fun resource(key: String): Int = resources[key] ?: R.drawable.bloom_book
    fun moduleResource(key: String): Int = resource(if (key in moduleKeys) key else "book")
}
@Composable
internal fun BloomIcon(key: String, description: String? = null, modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current) {
    Icon(painterResource(BloomIcons.resource(key)), contentDescription = description, modifier = modifier.size(BloomTokens.glyphSize.dp), tint = tint)
}
@Composable
internal fun ModuleIconTile(iconKey: String, colorKey: String, modifier: Modifier = Modifier) {
    val dark = LocalBloomDark.current
    val accent = BloomTokens.module(colorKey)
    Box(modifier.size(BloomTokens.tileSize.dp).background(Color(accent.tile(dark)), RoundedCornerShape(BloomTokens.controlRadius.dp)), contentAlignment = Alignment.Center) {
        BloomIcon(if(iconKey in BloomIcons.moduleKeys) iconKey else "book", tint = Color(accent.ink(dark)))
    }
}
@Composable
internal fun moduleProgressColor(key: String) = Color(BloomTokens.module(key).progress(LocalBloomDark.current))
