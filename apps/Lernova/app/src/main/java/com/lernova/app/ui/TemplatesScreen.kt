package com.lernova.app.ui

import com.lernova.app.ui.design.*

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lernova.app.data.ChapterEntity
import com.lernova.app.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun TemplatesScreen(catalog: ModuleCatalog, onBack: () -> Unit) {
    val templates by catalog.templates.collectAsStateWithLifecycle(initialValue = null)
    val steps by catalog.templateSteps.collectAsStateWithLifecycle(initialValue = null)
    val defaultId by catalog.defaultTemplateId.collectAsStateWithLifecycle()
    var edit by rememberSaveable { mutableStateOf<String?>(null) }
    var delete by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    BackHandler { if (!busy) onBack() }
    ScrollingList(addLabel = "Neue Vorlage", onAdd = if (!busy && templates != null && steps != null) ({ edit = "" }) else null) {
        item(key = "templates-heading") { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(onClick = onBack, enabled = !busy) { BloomIcon("back"); Spacer(Modifier.width(6.dp)); Text("Zurück") }
        Text("Vorlagen", style = MaterialTheme.typography.headlineMedium)
        Text("Lernabläufe einmal erstellen und in mehreren Kapiteln verwenden.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (templates == null || steps == null) CircularProgressIndicator()
        else if (templates.orEmpty().isEmpty()) BloomLearningEmpty("templates", "Noch keine Vorlagen", "Erstelle einen Lernablauf, den du mehrfach verwenden kannst.")
        if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        } }
            items(templates.orEmpty(), key = { it.id }) { t ->
                val titles = steps.orEmpty().filter { it.templateId == t.id }
                BloomCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            BloomTile("templates")
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(t.title, style = MaterialTheme.typography.titleMedium)
                                Text(if (titles.isEmpty()) "Entwurf · keine Lernschritte" else "${titles.size} Lernschritte",
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (t.id == defaultId && titles.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically) {
                                    BloomIcon("star", tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Standardvorlage", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        OutlinedButton(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("template-default-" + t.id),
                            enabled = !busy && (titles.isNotEmpty() || t.id == defaultId), onClick = {
                            busy = true
                            scope.launch {
                                try { catalog.setDefaultTemplate(if (defaultId == t.id) null else t.id) }
                                catch (e: CancellationException) { throw e }
                                catch (e: Exception) { error = "Standardvorlage konnte nicht geändert werden." }
                                finally { busy = false }
                            }
                        }) { BloomIcon("star"); Spacer(Modifier.width(6.dp)); Text(if (defaultId == t.id) "Standard entfernen" else "Als Standard festlegen") }
                        BloomActionRow {
                            BloomActionIcon("duplicate", "Vorlage duplizieren", !busy, {
                                busy=true
                                scope.launch {
                                    try { catalog.duplicateTemplate(t.id) }
                                    catch (e: CancellationException) { throw e }
                                    catch (e: Exception) { error="Vorlage konnte nicht dupliziert werden." }
                                    finally { busy=false }
                                }
                            })
                            BloomActionIcon("edit", "Vorlage bearbeiten", !busy && steps != null, { edit = t.id }, Modifier.testTag("template-edit-" + t.id))
                            BloomActionIcon("delete", "Vorlage löschen", !busy, { delete = t.id }, Modifier.testTag("template-delete-" + t.id))
                        }
                    }
                }
            }
    }
    if (edit != null && steps != null && templates != null) {
        val t = templates.orEmpty().firstOrNull { it.id == edit }
        if (edit == "" || t != null) TemplateEditorDialog(catalog, t?.id, t?.title.orEmpty(), steps.orEmpty().filter { it.templateId == t?.id }.joinToString("\n") { it.title }, onClose = { edit = null })
        else LaunchedEffect(edit) { edit = null; error = "Vorlage nicht mehr verfügbar." }
    }
    if (delete != null) BloomDialog(iconKey = "delete", onDismissRequest = { if (!busy) delete = null },
        title = { Text("Vorlage löschen?") },
        text = { BloomNotice("Bereits kopierte Lernschritte bleiben in deinen Kapiteln erhalten.", BloomNoticeTone.WARNING) },
        confirmButton = { BloomConfirmButton("Löschen", enabled = !busy, destructive = true, onClick = {
            val id = delete ?: return@BloomConfirmButton
            busy = true
            scope.launch {
                try { catalog.deleteTemplate(id); delete = null }
                catch (e: CancellationException) { throw e }
                catch (e: Exception) { error = "Vorlage konnte nicht gelöscht werden."; delete = null }
                finally { busy = false }
            }
        }) },
        dismissButton = { TextButton(enabled = !busy, onClick = { delete = null }) { Text("Abbrechen") } })
}

@Composable
fun TemplateEditorDialog(catalog: ModuleCatalog, id: String?, initialName: String, initialText: String, onClose: () -> Unit, draftParent: String? = null) {
    val draftStore = rememberDraftStore()
    val key = DraftKeys.editor("template",draftParent,id)
    val baseline = rememberSaveable(id,draftParent) { initialName.length.toString() + ":" + initialName + initialText }
    val saved = remember(key,baseline) { draftStore.read(key,baseline)?.let { runCatching { org.json.JSONObject(it) }.getOrNull() } }
    var name by rememberSaveable(id,draftParent) { mutableStateOf(saved?.optString("name",initialName) ?: initialName) }
    var raw by rememberSaveable(id,draftParent) { mutableStateOf(saved?.optString("raw",initialText) ?: initialText) }
    fun persist(n: String,r: String) { draftStore.write(key,baseline,org.json.JSONObject().put("name",n).put("raw",r).toString()) }
    val currentMatches = id == null || baseline == initialName.length.toString() + ":" + initialName + initialText
    var busy by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val parsed = runCatching { TemplateRules.lines(raw, StepRules.MAX_LENGTH) }
    BloomDialog(iconKey = "templates", onDismissRequest = { if (!busy) onClose() }, title = { Text(if (id == null) "Neue Vorlage" else "Vorlage bearbeiten") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it; persist(it,raw) }, label = { Text("Name") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth().testTag("template-name"), shape = MaterialTheme.shapes.small)
            OutlinedTextField(raw, { raw = it; persist(name,it) }, label = { Text("Ein Lernschritt pro Zeile") }, minLines = 4, maxLines = 8, enabled = !busy, modifier = Modifier.fillMaxWidth().testTag("template-steps"), shape = MaterialTheme.shapes.small)
            Text("${name.trim().length} / 120 Zeichen · ${parsed.getOrDefault(emptyList()).size} Lernschritte", style = MaterialTheme.typography.bodySmall)
            BloomDraftHint("Entwurf lokal gesichert. Änderungen wirken erst nach Speichern auf zukünftige Kopien.", !busy, onClose)
            if (!currentMatches) Text("Die ursprüngliche Vorlage wurde geändert.",color=MaterialTheme.colorScheme.error)
            if (parsed.isFailure) Text(parsed.exceptionOrNull()?.message.orEmpty(), color = MaterialTheme.colorScheme.error)
            if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        } },
        confirmButton = { BloomConfirmButton("Speichern", enabled = !busy && currentMatches && name.trim().length in 1..120 && parsed.isSuccess, onClick = {
            busy = true
            scope.launch {
                try { catalog.saveTemplate(id,name,parsed.getOrThrow()); draftStore.clear(key); onClose() }
                catch (e: CancellationException) { throw e }
                catch (e: Exception) { error = "Speichern fehlgeschlagen." }
                finally { busy = false }
            }
        }) },
        dismissButton = { TextButton(enabled = !busy, onClick = { draftStore.clear(key); onClose() }) { Text("Verwerfen") } })
}

@Composable
fun TemplateBatchDialog(catalog: ModuleCatalog, moduleId: String, chapters: List<ChapterEntity>, creating: Boolean, onClose: () -> Unit, initialTemplateId: String? = null) {
    val templates by catalog.templates.collectAsStateWithLifecycle(initialValue = null)
    val steps by catalog.templateSteps.collectAsStateWithLifecycle(initialValue = null)
    val existing by catalog.steps.collectAsStateWithLifecycle(initialValue = null)
    var chosen by rememberSaveable { mutableStateOf(ArrayList(listOfNotNull(initialTemplateId))) }
    var targets by rememberSaveable { mutableStateOf(ArrayList(if (chapters.size == 1) chapters.map { it.id } else emptyList())) }
    val draftStore = rememberDraftStore()
    val namesKey = DraftKeys.editor("batch",moduleId,null)
    var names by rememberSaveable { mutableStateOf(if (creating) draftStore.read(namesKey,"") ?: "" else "") }
    var skip by rememberSaveable { mutableStateOf(true) }
    var preview by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val parsed = runCatching { TemplateRules.lines(names,120) }
    val titles = chosen.flatMap { id -> steps.orEmpty().filter { it.templateId == id }.map { it.title } }
    val valid = titles.size <= TemplateRules.MAX_COMBINED_STEPS && templates != null && steps != null && existing != null && chosen.all { id -> templates.orEmpty().any { it.id == id } && steps.orEmpty().any { it.templateId == id } } &&
        if (creating) parsed.getOrNull()?.isNotEmpty() == true else chosen.isNotEmpty() && targets.isNotEmpty() && targets.all { id -> chapters.any { it.id == id } }
    val newChapters = TemplateRules.append(chapters.map { it.title }, parsed.getOrDefault(emptyList()),skip)
    val count = if (creating) newChapters.size * TemplateRules.append(emptyList(),titles,skip).size else targets.sumOf { id -> TemplateRules.append(existing.orEmpty().filter { it.chapterId == id }.map { it.title },titles,skip).size }
    val withinLimit = (if (creating) parsed.getOrDefault(emptyList()).size else targets.size) <= TemplateRules.MAX_LINES &&
        (if (creating) parsed.getOrDefault(emptyList()).size else targets.size).toLong() * titles.size <= TemplateRules.MAX_BATCH_STEPS
    val defaultId by catalog.defaultTemplateId.collectAsStateWithLifecycle()
    BloomDialog(iconKey = "templates", onDismissRequest = { if (!busy) onClose() }, title = { Text(if (preview) "Vorschau bestätigen" else if (creating) "Mehrere Kapitel erstellen" else "Vorlagen anwenden") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!preview) {
                if (creating) OutlinedTextField(names,{ names = it; draftStore.write(namesKey,"",it) },label = { Text("Ein Kapitel pro Zeile") },minLines = 3,maxLines = 6,enabled = !busy,modifier = Modifier.fillMaxWidth(),shape = MaterialTheme.shapes.small)
                else {
                    Text("Zielkapitel")
                    TextButton(enabled = !busy, onClick = { targets = ArrayList(chapters.map { it.id }) }) { Text("Alle auswählen") }
                    chapters.forEach { c -> Pick(c.title,c.id in targets,!busy) { targets = ArrayList(if (it) targets + c.id else targets - c.id) } }
                }
                Text(if (creating) "Vorlagen (optional)" else "Vorlagen in gewünschter Reihenfolge auswählen")
                val standard = templates.orEmpty().firstOrNull { it.id == defaultId && steps.orEmpty().any { s -> s.templateId == it.id } }
                if (standard != null) TextButton(enabled = !busy, onClick = { chosen = arrayListOf(standard.id) }) { BloomIcon("star"); Spacer(Modifier.width(6.dp)); Text("Standardvorlage auswählen") }
                templates.orEmpty().forEach { t ->
                    val n = steps.orEmpty().count { it.templateId == t.id }
                    if (n > 0) Pick((if (t.id == defaultId) "Standard · " else "") + "${t.title} · $n Schritte" + if (t.id in chosen) " · Nr. ${chosen.indexOf(t.id)+1}" else "",t.id in chosen,!busy) { chosen = ArrayList(if (it) chosen + t.id else chosen - t.id) }
                }
                if (templates.orEmpty().isEmpty()) Text("Keine Vorlagen vorhanden.")
                Pick("Gleiche Namen / Lernschritte überspringen",skip,!busy) { skip = it }
                if (creating && parsed.isFailure) Text(parsed.exceptionOrNull()?.message.orEmpty(), color = MaterialTheme.colorScheme.error)
            } else {
                Text(if (creating) "${newChapters.size} neue Kapitel · $count neue Lernschritte" else "${targets.size} Zielkapitel · $count neue Lernschritte")
                BloomNotice("Bestehende Lernschritte und Abhakzustände bleiben unverändert.")
                Text(if (skip) "Exakt gleiche Titel werden übersprungen." else "Gleiche Titel werden ausdrücklich beibehalten.")
                if (creating) newChapters.forEach { Text("• $it") }
                else chapters.filter { it.id in targets }.forEach { Text("• ${it.title}") }
                if (titles.isNotEmpty()) Text("Lernschritte aus Vorlagen:", style = MaterialTheme.typography.titleSmall)
                titles.forEach { Text("• $it") }
            }
            if (!withinLimit || titles.size > TemplateRules.MAX_COMBINED_STEPS) Text("Zu viele Einträge. Bitte den Vorgang auf kleinere Stapel aufteilen.", color = MaterialTheme.colorScheme.error)
            if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        } },
        confirmButton = { BloomConfirmButton(if (preview) "Bestätigen" else "Vorschau", enabled = valid && withinLimit && !busy && (!preview || (if (creating) newChapters.isNotEmpty() else count > 0)), onClick = {
            if (!preview) { preview = true; return@BloomConfirmButton }
            busy = true
            scope.launch {
                try {
                    if (creating) { catalog.createChapters(moduleId,parsed.getOrThrow(),chosen,skip,titles); draftStore.clear(namesKey) }
                    else catalog.applyTemplates(targets,chosen,skip,titles)
                    onClose()
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { error = "Vorgang fehlgeschlagen. Es wurden keine Teildaten gespeichert."; preview = false }
                finally { busy = false }
            }
        }) },
        dismissButton = { TextButton(enabled = !busy, onClick = { if (preview) preview = false else { if (creating) draftStore.clear(namesKey); onClose() } }) { Text(if (preview) "Zurück" else "Abbrechen") } })
}
@Composable
private fun Pick(label: String, checked: Boolean, enabled: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(checked, enabled = enabled, role = Role.Checkbox, onValueChange = change), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onCheckedChange = null, enabled = enabled)
        Text(label, modifier = Modifier.weight(1f).padding(start = 8.dp))
    }
}
