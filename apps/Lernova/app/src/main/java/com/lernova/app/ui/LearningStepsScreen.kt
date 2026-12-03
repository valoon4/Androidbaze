package com.lernova.app.ui

import com.lernova.app.ui.design.*

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.lernova.app.domain.DraftKeys
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import com.lernova.app.domain.Progress
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lernova.app.data.ChapterEntity
import com.lernova.app.data.ModuleEntity
import com.lernova.app.data.LearningStepEntity
import com.lernova.app.domain.ModuleCatalog
import com.lernova.app.domain.StepRules
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun LearningStepsScreen(catalog: ModuleCatalog, module: ModuleEntity, chapter: ChapterEntity, onBack: () -> Unit) {
    val all by catalog.steps.collectAsStateWithLifecycle(initialValue = null)
    val steps = all.orEmpty().filter { it.chapterId == chapter.id }
    val completed = steps.count { it.completed }
    var collapsed by rememberSaveable { mutableStateOf(false) }
    val visible = if (collapsed) steps.filterNot { it.completed } else steps
    var undo by remember { mutableStateOf<(suspend () -> Unit)?>(null) }
    var undoMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val draftStore = rememberDraftStore()
    var baseline by rememberSaveable { mutableStateOf("") }
    var editing by rememberSaveable { mutableStateOf(false) }
    var editId by rememberSaveable { mutableStateOf<String?>(null) }
    var draft by rememberSaveable { mutableStateOf("") }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val defaultId by catalog.defaultTemplateId.collectAsStateWithLifecycle()
    val templates by catalog.templates.collectAsStateWithLifecycle(initialValue = null)
    val templateSteps by catalog.templateSteps.collectAsStateWithLifecycle(initialValue = null)
    val standard = templates.orEmpty().firstOrNull { t -> t.id == defaultId && templateSteps.orEmpty().any { it.templateId == t.id } }
    var quick by rememberSaveable { mutableStateOf(false) }
    var apply by rememberSaveable { mutableStateOf(false) }
    var saveAs by rememberSaveable { mutableStateOf(false) }
    val writable = !module.archived
    fun act(action: suspend () -> Unit, done: () -> Unit = {}) {
        if (busy || !writable) return
        busy = true; error = null
        scope.launch {
            try { val oldUndo = undo; action(); if (undo === oldUndo) undo = null; done() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = "Die Änderung konnte nicht gespeichert werden. Bitte erneut versuchen." }
            finally { busy = false }
        }
    }
    fun edit(step: LearningStepEntity?) {
        editId = step?.id; baseline = step?.title.orEmpty(); draft = draftStore.read(DraftKeys.editor("step",chapter.id,editId),baseline) ?: baseline; error = null; editing = true
    }
    BackHandler { if (!busy) onBack() }
    ScrollingList(addLabel = "Lernschritt hinzufügen", onAdd = if (writable && !busy && all != null) ({ edit(null) }) else null, notice = {
        if (undo != null && writable) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(undoMessage,modifier=Modifier.weight(1f),style=MaterialTheme.typography.bodySmall)
                TextButton(enabled=!busy,onClick={
                    val action=undo ?: return@TextButton
                    act(action) { undo=null }
                }) { Text("Rückgängig") }
                TextButton(onClick={undo=null},enabled=!busy,modifier=Modifier.semantics { contentDescription = "Rückgängig-Hinweis schließen" }) { BloomIcon("close") }
            }
        }
    }) {
        item(key = "step-heading") { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onBack, enabled = !busy) { BloomIcon("back"); Spacer(Modifier.width(6.dp)); Text("Zurück") }
        BloomLearningHeader(module, chapter.title, module.name) {
            if (!writable) Text("Archiviertes Modul · Lernschritte sind schreibgeschützt.", style = MaterialTheme.typography.bodySmall)
            if (all != null) BloomLearningProgress(Progress(completed.toLong(), steps.size.toLong()), module.colorKey)
        }
        Text("Lernschritte", style = MaterialTheme.typography.titleLarge)
        MoreMenu(!busy, buildList {
            if (writable) add("Vorlage anwenden" to { apply = true })
            if (writable && standard != null) add("Standardvorlage anwenden" to { quick = true; apply = true })
            if (steps.isNotEmpty()) add("Als Vorlage speichern" to { saveAs = true })
        }, label = "Vorlagenaktionen")
        if (completed > 0) TextButton(onClick={ collapsed=!collapsed }) {
            BloomIcon(if (collapsed) "expand" else "collapse"); Spacer(Modifier.width(6.dp))
            Text(if (collapsed) "$completed erledigte Schritte anzeigen" else "Erledigte Schritte einklappen ($completed)")
        }
        if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        if (all == null) CircularProgressIndicator()
        else if (steps.isEmpty()) BloomLearningEmpty("book", "Noch keine Lernschritte", "Lege deinen ersten individuellen Lernschritt an.")
        if (collapsed && steps.isNotEmpty() && visible.isEmpty()) BloomLearningEmpty("check", "Alle Lernschritte erledigt", "Du kannst erledigte Schritte wieder anzeigen.")
        } }
            itemsIndexed(visible, key = { _, step -> step.id }) { index, step ->
                BloomCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                        val dark = LocalBloomDark.current
                        val ink = Color(BloomTokens.module(module.colorKey).ink(dark))
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("step-toggle-" + step.id)
                            .toggleable(value = step.completed, enabled = writable && !busy, role = Role.Checkbox,
                                onValueChange = { value -> act({ catalog.completeStep(chapter.id, step.id, value) }, { undo = { catalog.undoCompletion(chapter.id,step.id,value,step.completed) }; undoMessage = "Status geändert" }) }),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Checkbox(checked = step.completed, onCheckedChange = null, enabled = writable && !busy,
                                colors = CheckboxDefaults.colors(checkedColor = ink, checkmarkColor = if (dark) Color(BloomTokens.dark.background) else Color.White))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(step.title, style = MaterialTheme.typography.bodyLarge,
                                    color = if (step.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    textDecoration = if (step.completed) TextDecoration.LineThrough else TextDecoration.None)
                                Text(if (step.completed) "Erledigt" else "Offen", style = MaterialTheme.typography.labelMedium,
                                    color = if (step.completed) ink else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (writable) BloomActionRow {
                            BloomActionIcon("edit", "Lernschritt bearbeiten", !busy, { edit(step) }, Modifier.testTag("step-edit-" + step.id))
                            BloomActionIcon("up", "Lernschritt nach oben", !busy && !collapsed && index > 0, { act({ catalog.moveStep(chapter.id, step.id, -1) }) })
                            BloomActionIcon("down", "Lernschritt nach unten", !busy && !collapsed && index < visible.lastIndex, { act({ catalog.moveStep(chapter.id, step.id, 1) }) })
                            MoreMenu(!busy, listOf("Duplizieren" to { act({ catalog.duplicateStep(chapter.id,step.id) }) }, "Löschen" to { deleteId = step.id }))
                        }
                    }
                }
            }
    }
    if (apply && writable) TemplateBatchDialog(catalog, module.id, listOf(chapter), creating = false, onClose = { apply = false; quick = false; undo = null }, initialTemplateId = if (quick) standard?.id else null)
    if (saveAs) TemplateEditorDialog(catalog, null, chapter.title, steps.map { it.title }.joinToString("\n"), onClose = { saveAs = false }, draftParent = chapter.id)
    if (editing && writable) {
        val draftKey = DraftKeys.editor("step",chapter.id,editId)
        val currentMatches = all != null && (editId == null || steps.any { it.id == editId && it.title == baseline })
        BloomDialog(iconKey = "edit", onDismissRequest = { if (!busy) editing = false },
            title = { Text(if (editId == null) "Neuer Lernschritt" else "Lernschritt bearbeiten") },
            text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = draft, onValueChange = { draft = it; draftStore.write(draftKey,baseline,it) }, label = { Text("Lernschritt") }, minLines = 2, maxLines = 5, enabled = !busy, isError = draft.trim().length > StepRules.MAX_LENGTH, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small)
                Text("${draft.trim().length} / ${StepRules.MAX_LENGTH}", style = MaterialTheme.typography.bodySmall)
                BloomDraftHint("Entwurf lokal gesichert. Erst Speichern übernimmt den Lernschritt.", !busy, { editing = false })
                if (!currentMatches && all != null) Text("Der ursprüngliche Lernschritt wurde geändert oder gelöscht.",color=MaterialTheme.colorScheme.error)
                if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            } },
            confirmButton = { BloomConfirmButton("Speichern", enabled = !busy && currentMatches && draft.isNotBlank() && draft.trim().length <= StepRules.MAX_LENGTH, onClick = {
                val id = editId; val name = draft
                act({ catalog.saveStep(chapter.id, id, name) }, { draftStore.clear(draftKey); editing = false })
            }) },
            dismissButton = { TextButton(enabled = !busy, onClick = { draftStore.clear(draftKey); editing = false }) { Text("Verwerfen") } })
    }
    if (deleteId != null && writable) {
        val id = deleteId.orEmpty()
        BloomDialog(iconKey = "delete", onDismissRequest = { if (!busy) deleteId = null },
            title = { Text("Lernschritt löschen?") },
            text = { Column { Text("„${steps.firstOrNull { it.id == id }?.title.orEmpty()}“ wird gelöscht. Du kannst diesen Vorgang rückgängig machen, solange diese Ansicht geöffnet bleibt."); if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error) } },
            confirmButton = { BloomConfirmButton("Löschen", enabled = !busy, destructive = true, onClick = { act({
                val removed=catalog.deleteStepWithSnapshot(chapter.id,id)
                undo={ catalog.restoreStep(removed) }; undoMessage="Lernschritt gelöscht"
            }, { deleteId = null }) }) },
            dismissButton = { TextButton(enabled = !busy, onClick = { deleteId = null }) { Text("Abbrechen") } })
    }
}
