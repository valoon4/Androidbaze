package com.lernova.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.lernova.app.ui.design.*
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
    var safetySnapshot by remember { mutableStateOf<BackupData?>(null) }
    var importUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if(uri!=null) {
            val forRestore = pending != null
            if (forRestore) safetySnapshot=null
            busy=true; message=null
            scope.launch {
                try {
                    require(!forRestore || uri != importUri) { "Importdatei nicht überschreiben." }
                    val snapshot=catalog.backup(preferences.appearance.value)
                    withContext(Dispatchers.IO) {
                        val bytes=BackupCodec.encode(snapshot)
                        checkNotNull(context.contentResolver.openOutputStream(uri,"wt")).use { it.write(bytes) }
                        val readback=checkNotNull(context.contentResolver.openInputStream(uri)).use { BackupRules.readBounded(it) }
                        check(bytes.contentEquals(readback)) { "Datei-Prüfung fehlgeschlagen." }
                        check(BackupCodec.decode(readback)==snapshot)
                    }
                    if(forRestore) safetySnapshot=snapshot
                    exported=true; message=if(forRestore) "Sicherheitssicherung geprüft. Wiederherstellung kann bestätigt werden." else "Sicherung gespeichert und geprüft."
                } catch(e: CancellationException) { throw e }
                catch(e: Exception) { message="Export fehlgeschlagen. Bitte die Datei nicht als Sicherung verwenden." }
                finally { busy=false }
            }
        }
    }
    val importFile=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri!=null) {
            busy=true; message=null; pending=null; safetySnapshot=null; importUri=uri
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
    BloomDialog(iconKey=if(data==null) "archive" else "error",onDismissRequest={ if(!busy) onClose() },title={Text(if(data==null) "Datensicherung" else "Wiederherstellung bestätigen")},
        text={ Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            if(data==null) {
                Text("Exportiere deine Module, Kapitel, Lernschritte, Vorlagen und Fortschritte in eine lokale JSON-Datei. Erscheinungsbild und Standardvorlage werden mitgesichert.")
                BloomNotice("Die Datei ist nicht verschlüsselt. Bewahre sie geschützt auf. Entwürfe und Navigationszustände werden nicht exportiert.", BloomNoticeTone.WARNING)
                BloomBackupAction("export", "Sicherung exportieren", "Eine JSON-Datei erstellen und prüfen", !busy,
                    { export.launch("Lernova-Sicherung.json") }, Modifier.testTag("backup-export"))
                BloomBackupAction("import", "Sicherung importieren", "Eine Datei auswählen und vorab prüfen", !busy,
                    { importFile.launch(arrayOf("application/json","text/plain","application/octet-stream")) }, Modifier.testTag("backup-import"))
                if(exported) Text("Du kannst die Datei an einem sicheren Ort aufbewahren.",style=MaterialTheme.typography.bodySmall)
            } else {
                BloomBackupPreview(data)
                BloomNotice("Achtung: Alle vorhandenen Lerninhalte, Vorlagen und Entwürfe auf diesem Gerät werden ersetzt bzw. gelöscht. Erstelle und prüfe vorher eine separate Sicherung.", BloomNoticeTone.ERROR)
                Text("Sicherheitssicherung", style=MaterialTheme.typography.titleMedium)
                BloomBackupAction("export", "Aktuelle Daten sichern (erforderlich)", "Separate Datei speichern und zurücklesen", !busy,
                    { export.launch("Lernova-vor-Wiederherstellung.json") }, Modifier.testTag("backup-safety-export"))
                if(safetySnapshot==null) BloomNotice("Daten ersetzen wird erst nach erfolgreicher Dateiprüfung freigegeben.", BloomNoticeTone.WARNING)
                else BloomNotice("Sicherheitssicherung geprüft. Daten ersetzen ist jetzt möglich.")
            }
            if(busy) CircularProgressIndicator()
            message?.let {Text(it)}
        } },
        confirmButton={BloomBackupConfirm(restoring=data!=null,busy=busy,verified=safetySnapshot!=null,onClick={
            if(data==null) onClose() else {
                busy=true; message=null
                scope.launch {
                    try {
                        val expected=checkNotNull(safetySnapshot)
                        check(preferences.appearance.value==expected.appearance)
                        catalog.replaceFromBackup(data,expected)
                        preferences.setAppearance(data.appearance)
                        preferences.saveRoute(SavedRoute())
                        DraftStore(context).clearAll()
                        onRestored()
                    } catch(e: CancellationException) {throw e}
                    catch(e: Exception) {safetySnapshot=null;message="Wiederherstellung konnte nicht abgeschlossen werden. Bitte aktuelle Daten erneut sichern und prüfen."}
                    finally {busy=false}
                }
            }
        })},
        dismissButton={if(data!=null) TextButton(enabled=!busy,onClick={pending=null;safetySnapshot=null;importUri=null}) {Text("Abbrechen")}})
}
