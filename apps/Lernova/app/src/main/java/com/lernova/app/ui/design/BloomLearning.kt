package com.lernova.app.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lernova.app.data.ModuleEntity
import com.lernova.app.domain.CatalogRules
import com.lernova.app.domain.Progress

@Composable
internal fun BloomLearningProgress(progress: Progress, colorKey: String) {
    val colors = MaterialTheme.colorScheme
    val accent = BloomTokens.module(colorKey)
    val dark = LocalBloomDark.current
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (progress.total == 0L) {
            Text("Noch nicht geplant", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${progress.completed} von ${progress.total} Lernschritten", Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Text("${progress.percent} %", style = MaterialTheme.typography.titleSmall, color = Color(accent.ink(dark)))
            }
            LinearProgressIndicator(progress = { (progress.completed.toDouble() / progress.total).toFloat() },
                modifier = Modifier.fillMaxWidth().height(8.dp), color = Color(accent.progress(dark)),
                trackColor = Color(accent.ringOpen(dark)))
        }
    }
}

@Composable
internal fun BloomLearningHeader(module: ModuleEntity, title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    BloomCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleIconTile(module.iconKey, module.colorKey)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.headlineSmall)
                    if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            content()
        }
    }
}

@Composable
internal fun BloomLearningEmpty(icon: String, title: String, detail: String) {
    BloomCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val dark = LocalBloomDark.current
            val accent = BloomTokens.module("lavender")
            Box(Modifier.size(BloomTokens.tileSize.dp).background(Color(accent.tile(dark)), RoundedCornerShape(BloomTokens.controlRadius.dp)),
                contentAlignment = Alignment.Center) {
                BloomIcon(icon, tint = Color(accent.ink(dark)))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun BloomActionIcon(icon: String, label: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, enabled = enabled, modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)) {
        BloomIcon(icon, description = label)
    }
}

@Composable
internal fun BloomActionRow(content: @Composable RowScope.() -> Unit) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(top = 8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically, content = content)
}

private val paletteNames = listOf("Lavendel","Mint","Apricot","Rosé","Himmelblau","Koralle","Salbei","Ozean","Flieder","Honig","Indigo","Schiefer")
private val symbolNames = listOf("Buch","Gehirn","Diagramm","Blatt","Wissenschaft","Sprache","Stern")

@Composable
internal fun BloomModulePicker(color: String, icon: String, name: String, enabled: Boolean,
    onColor: (String) -> Unit, onIcon: (String) -> Unit) {
    val dark = LocalBloomDark.current
    val colors = MaterialTheme.colorScheme
    BloomCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ModuleIconTile(icon, color)
            Column(Modifier.weight(1f)) {
                Text("Vorschau", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                Text(name.ifBlank { "Dein Modul" }, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
    Text("Modulfarbe", style = MaterialTheme.typography.titleMedium)
    BloomChoiceGrid(CatalogRules.colors, paletteNames, color, enabled, "bloom-color-", onColor) { key ->
        Box(Modifier.size(24.dp).background(Color(BloomTokens.module(key).ink(dark)), RoundedCornerShape(8.dp)))
    }
    Text("Modulsymbol", style = MaterialTheme.typography.titleMedium)
    BloomChoiceGrid(CatalogRules.icons, symbolNames, icon, enabled, "bloom-icon-", onIcon) { key ->
        BloomIcon(key, tint = Color(BloomTokens.module(color).ink(dark)))
    }
}

@Composable
private fun BloomChoiceGrid(keys: List<String>, names: List<String>, value: String, enabled: Boolean,
    tagPrefix: String, change: (String) -> Unit, glyph: @Composable (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val scale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (scale >= 1.5f || maxWidth < 200.dp) 1 else if (scale >= 1.3f || maxWidth < 250.dp) 2 else 3
        Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            keys.chunked(columns).forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEachIndexed { columnIndex, key ->
                        val chosen = value == key
                        Surface(
                            modifier = Modifier.weight(1f).heightIn(min = 60.dp).testTag(tagPrefix + key)
                                .selectable(selected = chosen, enabled = enabled, role = Role.RadioButton, onClick = { change(key) }),
                            color = if (chosen) colors.primaryContainer else colors.surface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) colors.primary else colors.outline)
                        ) {
                            Column(Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    glyph(key)
                                    if (chosen) BloomIcon("check", tint = colors.primary, modifier = Modifier.size(16.dp))
                                }
                                Text(names[rowIndex * columns + columnIndex], textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (chosen) colors.onPrimaryContainer else colors.onSurface)
                            }
                        }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

internal fun bloomActionGlyph(label: String): String? = when (label) {
    "Bearbeiten" -> "edit"
    "Duplizieren" -> "duplicate"
    "Archivieren" -> "archive"
    "Wiederherstellen" -> "unarchive"
    "Löschen" -> "delete"
    "Mehrere Kapitel erstellen" -> "add"
    "Vorlagen anwenden", "Vorlage anwenden", "Standardvorlage verwenden", "Standardvorlage anwenden", "Als Vorlage speichern" -> "templates"
    else -> null
}
