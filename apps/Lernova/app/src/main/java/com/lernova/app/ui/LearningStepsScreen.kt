package com.lernova.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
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
            try { action(); done() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = "Die Änderung konnte nicht gespeichert werden. Bitte erneut versuchen." }
            finally { busy = false }
        }
    }
    fun edit(step: LearningStepEntity?) {
        editId = step?.id; draft = step?.title.orEmpty(); error = null; editing = true
    }
    BackHandler { if (!busy) onBack() }
    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onBack, enabled = !busy) { Text("‹ Zurück") }
        Text(module.name, style = MaterialTheme.typography.bodyMedium)
        Text(chapter.title, style = MaterialTheme.typography.headlineMedium)
        if (!writable) Text("Archiviertes Modul · Lernschritte sind schreibgeschützt.")
        if (all != null) {
            Text(if (steps.isEmpty()) "Noch nicht geplant" else "$completed von ${steps.size} Lernschritten erledigt", style = MaterialTheme.typography.titleMedium)
            if (steps.isNotEmpty()) LinearProgressIndicator(progress = { completed.toFloat() / steps.size }, modifier = Modifier.fillMaxWidth().height(8.dp))
        }
        if (writable) Button(onClick = { edit(null) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("+ Lernschritt hinzufügen") }
        if (writable && standard != null) OutlinedButton(onClick = { quick = true; apply = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("★ Standardvorlage anwenden") }
        Row {
            if (writable) TextButton(onClick = { apply = true }, enabled = !busy) { Text("Vorlage anwenden") }
            TextButton(onClick = { saveAs = true }, enabled = !busy && steps.isNotEmpty()) { Text("Als Vorlage speichern") }
        }
        if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        if (all == null) CircularProgressIndicator()
        else if (steps.isEmpty()) Text("Lege deinen ersten individuellen Lernschritt an.")
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            itemsIndexed(steps, key = { _, step -> step.id }) { index, step ->
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = step.completed, enabled = writable && !busy, role = Role.Checkbox, onValueChange = { value -> act({ catalog.completeStep(chapter.id, step.id, value) }) }), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Checkbox(checked = step.completed, onCheckedChange = null, enabled = writable && !busy)
                            Text(step.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, textDecoration = if (step.completed) TextDecoration.LineThrough else TextDecoration.None)
                        }
                        if (writable) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { edit(step) }, enabled = !busy) { Text("Bearbeiten") }
                                TextButton(onClick = { act({ catalog.moveStep(chapter.id, step.id, -1) }) }, enabled = !busy && index > 0, modifier = Modifier.semantics { contentDescription = "Lernschritt nach oben" }) { Text("↑") }
                                TextButton(onClick = { act({ catalog.moveStep(chapter.id, step.id, 1) }) }, enabled = !busy && index < steps.lastIndex, modifier = Modifier.semantics { contentDescription = "Lernschritt nach unten" }) { Text("↓") }
                                var menu by remember { mutableStateOf(false) }
                                Box {
                                    TextButton(onClick = { menu = true }, enabled = !busy) { Text("Mehr") }
                                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                        DropdownMenuItem(text = { Text("Löschen") }, onClick = { menu = false; deleteId = step.id })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (apply && writable) TemplateBatchDialog(catalog, module.id, listOf(chapter), creating = false, onClose = { apply = false; quick = false }, initialTemplateId = if (quick) standard?.id else null)
    if (saveAs) TemplateEditorDialog(catalog, null, chapter.title, steps.map { it.title }.joinToString("\n"), onClose = { saveAs = false })
    if (editing && writable) {
        AlertDialog(onDismissRequest = { if (!busy) editing = false },
            title = { Text(if (editId == null) "Neuer Lernschritt" else "Lernschritt bearbeiten") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = draft, onValueChange = { draft = it }, label = { Text("Lernschritt") }, minLines = 2, maxLines = 5, enabled = !busy, isError = draft.trim().length > StepRules.MAX_LENGTH, modifier = Modifier.fillMaxWidth())
                Text("${draft.trim().length} / ${StepRules.MAX_LENGTH}", style = MaterialTheme.typography.bodySmall)
                if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            } },
            confirmButton = { TextButton(enabled = !busy && draft.isNotBlank() && draft.trim().length <= StepRules.MAX_LENGTH, onClick = {
                val id = editId; val name = draft
                act({ catalog.saveStep(chapter.id, id, name) }, { editing = false })
            }) { Text("Speichern") } },
            dismissButton = { TextButton(enabled = !busy, onClick = { editing = false }) { Text("Abbrechen") } })
    }
    if (deleteId != null && writable) {
        val id = deleteId.orEmpty()
        AlertDialog(onDismissRequest = { if (!busy) deleteId = null },
            title = { Text("Lernschritt löschen?") },
            text = { Column { Text("„${steps.firstOrNull { it.id == id }?.title.orEmpty()}“ wird dauerhaft gelöscht."); if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error) } },
            confirmButton = { TextButton(enabled = !busy, onClick = { act({ catalog.deleteStep(chapter.id, id) }, { deleteId = null }) }) { Text("Löschen", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(enabled = !busy, onClick = { deleteId = null }) { Text("Abbrechen") } })
    }
}
