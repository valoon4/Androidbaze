package com.lernova.app.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lernova.app.domain.Appearance
import com.lernova.app.domain.BackupData

@Composable
internal fun BloomTile(icon: String, colorKey: String = "lavender", modifier: Modifier = Modifier) {
    val dark = LocalBloomDark.current
    val accent = BloomTokens.module(colorKey)
    Box(modifier.size(BloomTokens.tileSize.dp).background(Color(accent.tile(dark)), RoundedCornerShape(BloomTokens.controlRadius.dp)),
        contentAlignment = Alignment.Center) {
        BloomIcon(icon, tint = Color(accent.ink(dark)))
    }
}

@Composable
internal fun BloomDialog(iconKey: String, onDismissRequest: () -> Unit,
    title: @Composable () -> Unit, text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit, dismissButton: @Composable (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(onDismissRequest = onDismissRequest,
        icon = { BloomTile(iconKey, if (iconKey == "delete" || iconKey == "error") "coral" else "lavender") },
        title = title, text = text, confirmButton = confirmButton, dismissButton = dismissButton,
        shape = MaterialTheme.shapes.large, containerColor = colors.surface,
        titleContentColor = colors.onSurface, textContentColor = colors.onSurfaceVariant)
}

@Composable
internal fun BloomConfirmButton(label: String, enabled: Boolean, onClick: () -> Unit,
    modifier: Modifier = Modifier, destructive: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Button(onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.small,
        colors = if (destructive) ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError)
        else ButtonDefaults.buttonColors()) { Text(label) }
}

internal enum class BloomNoticeTone { INFO, WARNING, ERROR }
@Composable
internal fun BloomNotice(message: String, tone: BloomNoticeTone = BloomNoticeTone.INFO) {
    val tokens = BloomTokens.colors(LocalBloomDark.current)
    val color = Color(when (tone) {
        BloomNoticeTone.INFO -> tokens.primary
        BloomNoticeTone.WARNING -> tokens.warning
        BloomNoticeTone.ERROR -> tokens.error
    })
    Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, color), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top) {
            BloomIcon(if (tone == BloomNoticeTone.ERROR) "error" else "info", tint = color)
            Text(message, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun BloomDraftHint(message: String, enabled: Boolean, onLater: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        BloomNotice(message)
        TextButton(onClick = onLater, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .testTag("draft-later")) { Text("Später fortsetzen") }
    }
}

@Composable
internal fun BloomSettingsDialog(appearance: Appearance, onAppearance: (Appearance) -> Unit,
    onBackup: () -> Unit, onClose: () -> Unit) {
    val options = listOf(Triple(Appearance.SYSTEM, "Systemeinstellung", "Wie auf deinem Gerät"),
        Triple(Appearance.LIGHT, "Hell", "Helle Lavendeloberflächen"),
        Triple(Appearance.DARK, "Dunkel", "Ruhige dunkle Oberflächen"))
    BloomDialog(iconKey = "settings", onDismissRequest = onClose,
        title = { Text("Erscheinungsbild") },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { (value,label,detail) ->
                        val chosen = appearance == value
                        Surface(modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
                            .testTag("appearance-" + value.name)
                            .selectable(selected = chosen, role = Role.RadioButton, onClick = { onAppearance(value) }),
                            shape = MaterialTheme.shapes.small,
                            color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(if (chosen) 2.dp else 1.dp,
                                if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BloomIcon(when (value) { Appearance.SYSTEM -> "system"; Appearance.LIGHT -> "sun"; Appearance.DARK -> "moon" })
                                Column(Modifier.weight(1f)) {
                                    Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                RadioButton(selected = chosen, onClick = null)
                            }
                        }
                    }
                }
                Text("Die Auswahl wird auf diesem Gerät gespeichert.", style = MaterialTheme.typography.bodySmall)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Deine Daten", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                OutlinedButton(onClick = onBackup, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings-backup"),
                    shape = MaterialTheme.shapes.small) {
                    BloomIcon("archive"); Spacer(Modifier.width(6.dp)); Text("Datensicherung und Wiederherstellung")
                }
            }
        }, confirmButton = { BloomConfirmButton("Fertig", true, onClose) })
}

@Composable
internal fun BloomBackupAction(icon: String, label: String, detail: String, enabled: Boolean, onClick: () -> Unit,
    modifier: Modifier = Modifier) {
    OutlinedCard(onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth().heightIn(min = 64.dp),
        shape = MaterialTheme.shapes.medium) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            BloomTile(icon)
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall)
                Text(detail, style = MaterialTheme.typography.bodySmall)
            }
            BloomIcon("forward")
        }
    }
}

@Composable
internal fun BloomBackupPreview(data: BackupData) {
    BloomCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Inhalt der Sicherung", style = MaterialTheme.typography.titleMedium)
            listOf("Module" to data.modules.size, "Kapitel" to data.chapters.size,
                "Lernschritte" to data.steps.size, "Davon erledigt" to data.steps.count { it.completed },
                "Vorlagen" to data.templates.size).forEach { (label,count) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text(count.toString(), style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
internal fun BloomBackupConfirm(restoring: Boolean, busy: Boolean, verified: Boolean, onClick: () -> Unit) {
    BloomConfirmButton(if (restoring) "Daten ersetzen" else "Fertig",
        !busy && (!restoring || verified), onClick, Modifier.testTag("backup-confirm"), destructive = restoring)
}
