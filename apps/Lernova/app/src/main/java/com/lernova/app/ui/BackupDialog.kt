package com.lernova.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lernova.app.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun BackupDialog(catalog: ModuleCatalog, preferences: UiPreferences, onClose: ()->Unit, onRestored: ()->Unit) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<BackupData?>(null) }
    var exported by remember { mutableStateOf(false) }
    val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if(uri!=null) {
            busy=true; message=null
            scope.launch {
                try {
                    val bytes=withContext(Dispatchers.IO) { BackupCodec.encode(catalog.backup(preferences.appearance.value)) }
                    withContext(Dispatchers.IO) { checkNotNull(context.contentResolver.openOutputStream(uri,"wt")).use { it.write(bytes) } }
                    exported=true; message="Sicherung gespeichert."
                } catch(e: CancellationException) { throw e }
                catch(e: Exception) { message="Export fehlgeschlagen. Bitte die Datei nicht als Sicherung verwenden." }
                finally { busy=false }
            }
        }
    }
    val importFile=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri!=null) {
            busy=true; message=null; pending=null
            scope.launch {
                try {
                    pending=withContext(Dispatchers.IO) {
                        checkNotNull(context.contentResolver.openInputStream(uri)).use { BackupCodec.decode(BackupRules.readBounded(it)) }
                    }
                } catch(e: CancellationException) { throw e }
                catch(e: Exception) { message="Ungültige, beschädigte oder nicht unterstützte Sicherung. Deine Daten bleiben unverändert." }
                finally { busy=false }
            }
        }
    }
    val data=pending
    AlertDialog(onDismissRequest={ if(!busy) onClose() },title={Text(if(data==null) "Datensicherung" else "Wiederherstellung bestätigen")},
        text={ Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            if(data==null) {
                Text("Exportiere deine Module, Kapitel, Lernschritte, Vorlagen und Fortschritte in eine lokale JSON-Datei. Erscheinungsbild und Standardvorlage werden mitgesichert.")
                Text("Die Datei ist nicht verschlüsselt. Bewahre sie geschützt auf. Entwürfe und Navigationszustände werden nicht exportiert.")
                Button(onClick={export.launch("Lernova-Sicherung.json")},enabled=!busy,modifier=Modifier.fillMaxWidth()) {Text("Sicherung exportieren")}
                OutlinedButton(onClick={importFile.launch(arrayOf("application/json","text/plain","application/octet-stream"))},enabled=!busy,modifier=Modifier.fillMaxWidth()) {Text("Sicherung importieren")}
                if(exported) Text("Du kannst die Datei an einem sicheren Ort aufbewahren.",style=MaterialTheme.typography.bodySmall)
            } else {
                Text("${data.modules.size} Module · ${data.chapters.size} Kapitel")
                Text("${data.steps.size} Lernschritte · ${data.steps.count { it.completed }} erledigt")
                Text("${data.templates.size} Vorlagen")
                Text("Achtung: Alle vorhandenen Lerninhalte, Vorlagen und Entwürfe auf diesem Gerät werden ersetzt bzw. gelöscht. Erstelle vorher eine separate Sicherung.",color=MaterialTheme.colorScheme.error)
                TextButton(enabled=!busy,onClick={export.launch("Lernova-vor-Wiederherstellung.json")}) {Text("Vorher aktuelle Daten sichern")}
            }
            if(busy) CircularProgressIndicator()
            message?.let {Text(it)}
        } },
        confirmButton={TextButton(enabled=!busy,onClick={
            if(data==null) onClose() else {
                busy=true; message=null
                scope.launch {
                    try {
                        catalog.replaceFromBackup(data)
                        preferences.setAppearance(data.appearance)
                        preferences.saveRoute(SavedRoute())
                        DraftStore(context).clearAll()
                        onRestored()
                    } catch(e: CancellationException) {throw e}
                    catch(e: Exception) {message="Wiederherstellung konnte nicht abgeschlossen werden."}
                    finally {busy=false}
                }
            }
        }) {Text(if(data==null) "Fertig" else "Daten ersetzen",color=if(data==null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)}},
        dismissButton={if(data!=null) TextButton(enabled=!busy,onClick={pending=null}) {Text("Abbrechen")}})
}
