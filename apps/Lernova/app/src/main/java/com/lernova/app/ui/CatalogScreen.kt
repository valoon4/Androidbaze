package com.lernova.app.ui

import com.lernova.app.ui.design.*

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lernova.app.data.*
import com.lernova.app.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch



@Composable
internal fun accent(key: String) = moduleProgressColor(key)

@Composable
fun CatalogScreen(catalog: ModuleCatalog, initialRoute: CatalogRoute = CatalogRoute(), onRouteChanged: (CatalogRoute) -> Unit = {}, onExit: () -> Unit = {}) {
    val modules by catalog.modules.collectAsStateWithLifecycle(initialValue = null)
    val chapters by catalog.chapters.collectAsStateWithLifecycle(initialValue = null)
    val defaultId by catalog.defaultTemplateId.collectAsStateWithLifecycle()
    val templates by catalog.templates.collectAsStateWithLifecycle(initialValue = null)
    val templateSteps by catalog.templateSteps.collectAsStateWithLifecycle(initialValue = null)
    val standard = templates.orEmpty().firstOrNull { t -> t.id == defaultId && templateSteps.orEmpty().any { it.templateId == t.id } }
    var moduleQuery by rememberSaveable { mutableStateOf("") }
    var moduleFilter by rememberSaveable { mutableStateOf(LearningFilter.ALL.name) }
    var chapterQuery by rememberSaveable { mutableStateOf("") }
    var chapterFilter by rememberSaveable { mutableStateOf(LearningFilter.ALL.name) }
    var batch by rememberSaveable { mutableStateOf("") }
    var selectedChapter by rememberSaveable { mutableStateOf(initialRoute.chapterId) }
    var selected by rememberSaveable { mutableStateOf(initialRoute.moduleId) }
    var archived by rememberSaveable { mutableStateOf(initialRoute.archived) }
    val draftStore = rememberDraftStore()
    var baseline by rememberSaveable { mutableStateOf("") }
    var editor by rememberSaveable { mutableStateOf("") }
    var editId by rememberSaveable { mutableStateOf<String?>(null) }
    var draft by rememberSaveable { mutableStateOf("") }
    var color by rememberSaveable { mutableStateOf("lavender") }
    var icon by rememberSaveable { mutableStateOf("book") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var confirmId by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var undoArchive by remember { mutableStateOf<Pair<String,Boolean>?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val current = modules?.firstOrNull { it.id == selected }
    val snapshot by catalog.dashboardSnapshots.collectAsStateWithLifecycle(initialValue = null)
    val metrics = remember(snapshot) { snapshot?.let { dashboardFromSnapshots(it, true) } }
    val moduleMetrics = metrics?.modules?.associateBy { it.module.id }.orEmpty()
    val chapterMetrics = metrics?.modules?.flatMap { it.chapters }?.associateBy { it.chapter.id }.orEmpty()
    fun runAction(action: suspend () -> Unit, done: () -> Unit = {}) {
        if (busy) return
        busy = true
        error = null
        scope.launch {
            try { action(); undoArchive=null; done() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = "Die Änderung konnte nicht gespeichert werden. Bitte erneut versuchen." }
            finally { busy = false }
        }
    }
    fun editModule(m: ModuleEntity?) {
        editId = m?.id; baseline = m?.name.orEmpty(); color = m?.colorKey ?: "lavender"; icon = m?.iconKey ?: "book"; editor = "module"; error = null
        draft = draftStore.read(DraftKeys.editor("module",null,editId),baseline) ?: baseline
    }
    fun editChapter(c: ChapterEntity?) {
        editId = c?.id; baseline = c?.title.orEmpty(); editor = "chapter"; error = null
        draft = draftStore.read(DraftKeys.editor("chapter",selected,editId),baseline) ?: baseline
    }
    fun back() { if (selectedChapter != null) selectedChapter = null else if (selected != null) selected = null else if (archived) archived = false else onExit() }
    BackHandler(enabled = true) { if (!busy) back() }
    LaunchedEffect(modules, selected) { if (modules != null && selected != null && current == null) { selectedChapter = null; selected = null } }
    val chapter = chapters?.firstOrNull { it.id == selectedChapter && it.moduleId == selected }
    LaunchedEffect(chapters, selectedChapter, selected) {
        if (chapters != null && selectedChapter != null && chapter == null) selectedChapter = null
    }
    // Do not persist a transient loading or invalid route.
    LaunchedEffect(modules, chapters, selected, selectedChapter, archived) {
        if (modules != null && chapters != null &&
            (selected == null || current != null) && (selectedChapter == null || chapter != null)) {
            onRouteChanged(CatalogRoute(selected, selectedChapter, archived))
        }
    }
    if (chapter != null && current != null) {
        key(chapter.id) {
            LearningStepsScreen(catalog, current, chapter, onBack = { selectedChapter = null })
        }
        return
    }
    ScrollingList(addLabel = if (current != null) "Kapitel hinzufügen" else "Modul hinzufügen",
        onAdd = if (busy || modules == null || chapters == null || metrics == null || current?.archived == true || (current == null && archived)) null else { { if (current != null) editChapter(null) else editModule(null) } },
        notice = {
        undoArchive?.let { (id,previous) ->
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("Archivstatus geändert",modifier=Modifier.weight(1f),style=MaterialTheme.typography.bodySmall)
                TextButton(enabled=!busy,onClick={runAction({catalog.archive(id,previous)})}) { Text("Rückgängig") }
                TextButton(enabled=!busy,onClick={undoArchive=null},modifier=Modifier.semantics { contentDescription = "Rückgängig-Hinweis schließen" }) { BloomIcon("close") }
            }
        }
        }) {
        item(key = "catalog-heading") { Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Spacer(Modifier.height(8.dp))
        if (selected != null || archived) TextButton(onClick = { back() }, enabled = !busy) { BloomIcon("back"); Spacer(Modifier.width(6.dp)); Text("Zurück") }
        if (current == null) {
            Text(if (archived) "Archiv" else "Meine Module", style = MaterialTheme.typography.headlineMedium)
            Text(if (archived) "Deine archivierten Lernmodule" else "Dein Lernplan, Schritt für Schritt", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        } }
        if (modules == null || chapters == null || metrics == null) {
            item { CircularProgressIndicator() }
        } else if (current != null) {
            val m = current
            val allChapters = chapters.orEmpty().filter { it.moduleId == m.id }
            val filter = LearningFilter.valueOf(chapterFilter)
            val list = allChapters.filter { c -> chapterMetrics[c.id]?.let { SearchRules.chapterMatches(it,m.name,chapterQuery,filter) } == true }
            val filtered = chapterQuery.isNotBlank() || filter != LearningFilter.ALL
            item(key = "module-controls") { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BloomLearningHeader(m, m.name, "${allChapters.size} Kapitel") {
                moduleMetrics[m.id]?.let {
                    BloomLearningProgress(it.progress, m.colorKey)
                    Text(it.status, style = MaterialTheme.typography.bodySmall)
                    if (it.unplanned > 0) Text("${it.unplanned} Kapitel noch nicht geplant", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedButton(onClick = { editModule(m) }, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("module-edit-header")) {
                    BloomIcon("edit"); Spacer(Modifier.width(6.dp)); Text("Modul bearbeiten")
                }
            }
            if (m.archived) {
                Text("Archiviertes Modul · Kapitel sind schreibgeschützt.")
                Button(onClick = { runAction({ catalog.archive(m.id, false) }, { selected = null; archived = false; undoArchive=m.id to true }) }, enabled = !busy) { Text("Wiederherstellen") }
            } else {
                MoreMenu(!busy, buildList {
                    add("Mehrere Kapitel erstellen" to { batch = "create" })
                    if (allChapters.isNotEmpty()) add("Vorlagen anwenden" to { batch = "apply" })
                    if (standard != null) add("Standardvorlage verwenden" to { batch = "standard" })
                }, label = "Kapitelaktionen")
            }
            Text("Kapitel", style = MaterialTheme.typography.titleLarge)
            SearchControls(chapterQuery,{ chapterQuery = it },filter,{ chapterFilter = it.name },"Kapitel suchen",!busy)
            if (allChapters.isEmpty()) BloomLearningEmpty("book", "Noch keine Kapitel", "Plane dein erstes Thema.")
            else if (list.isEmpty()) NoSearchResults { chapterQuery = ""; chapterFilter = LearningFilter.ALL.name }
            else if (filtered) Text("${list.size} von ${allChapters.size} Kapiteln",style=MaterialTheme.typography.bodySmall)
            } }
                itemsIndexed(list, key = { _, c -> c.id }) { index, c ->
                    BloomCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Column(Modifier.fillMaxWidth().clickable(enabled = !busy) { selectedChapter = c.id }
                                .heightIn(min = 48.dp).testTag("chapter-open-" + c.id).padding(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ModuleIconTile("book", m.colorKey)
                                    Text(c.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                    BloomIcon("forward", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                chapterMetrics[c.id]?.let { BloomLearningProgress(it.progress, m.colorKey) }
                                    ?: Text("Lernschritte ansehen", style = MaterialTheme.typography.bodySmall)
                            }
                            if (!m.archived) BloomActionRow {
                                BloomActionIcon("edit", "Kapitel bearbeiten", !busy, { editChapter(c) })
                                OrderButton("↑", "Kapitel nach oben", !busy && !filtered && index > 0) { runAction({ catalog.moveChapter(m.id, c.id, -1) }) }
                                OrderButton("↓", "Kapitel nach unten", !busy && !filtered && index < list.lastIndex) { runAction({ catalog.moveChapter(m.id, c.id, 1) }) }
                                MoreMenu(!busy, listOf("Duplizieren" to { runAction({ catalog.duplicateChapter(m.id,c.id) }) }, "Löschen" to { confirm = "chapter"; confirmId = c.id }))
                            }
                        }
                    }
                }
        } else {
            val allModules = modules.orEmpty().filter { it.archived == archived }
            val filter = LearningFilter.valueOf(moduleFilter)
            val filtered = moduleQuery.isNotBlank() || filter != LearningFilter.ALL
            val list = allModules.filter { m -> moduleMetrics[m.id]?.let { SearchRules.moduleMatches(it,moduleQuery,filter) } == true }
            item(key = "module-search") { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!archived) {
                OutlinedButton(onClick = { archived = true }, enabled = !busy, modifier = Modifier.heightIn(min = 48.dp)) { BloomIcon("archive"); Spacer(Modifier.width(6.dp)); Text("Archiv (${modules.orEmpty().count { it.archived }})") }
            }
            SearchControls(moduleQuery,{ moduleQuery = it },filter,{ moduleFilter = it.name },"Module und Kapitel suchen",!busy)
            if (allModules.isEmpty()) BloomLearningEmpty(if (archived) "archive" else "book", if (archived) "Keine archivierten Module" else "Noch keine Module", if (archived) "Archivierte Module erscheinen hier." else "Lege dein erstes Lernmodul an.")
            else if (list.isEmpty()) NoSearchResults { moduleQuery = ""; moduleFilter = LearningFilter.ALL.name }
            else if (filtered) Text("${list.size} von ${allModules.size} Modulen",style=MaterialTheme.typography.bodySmall)
            } }
                itemsIndexed(list, key = { _, m -> m.id }) { index, m ->
                    BloomCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Column(Modifier.fillMaxWidth().clickable(enabled = !busy) { selected = m.id; chapterQuery = moduleQuery; chapterFilter = LearningFilter.ALL.name }
                                .heightIn(min = 48.dp).testTag("module-open-" + m.id).padding(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    AccentMark(m)
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(m.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${chapters.orEmpty().count { it.moduleId == m.id }} Kapitel", style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    BloomIcon("forward", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                moduleMetrics[m.id]?.let {
                                    BloomLearningProgress(it.progress, m.colorKey)
                                    Text(it.status, style = MaterialTheme.typography.bodySmall)
                                    if (it.unplanned > 0) Text("${it.unplanned} Kapitel noch nicht geplant", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            BloomActionRow {
                                BloomActionIcon("edit", "Modul bearbeiten", !busy, { editModule(m) }, Modifier.testTag("module-edit-" + m.id))
                                OrderButton("↑", "Modul nach oben", !busy && !filtered && index > 0) { runAction({ catalog.moveModule(m.id, -1) }) }
                                OrderButton("↓", "Modul nach unten", !busy && !filtered && index < list.lastIndex) { runAction({ catalog.moveModule(m.id, 1) }) }
                                MoreMenu(!busy, listOf(
                                    "Duplizieren" to { runAction({ catalog.duplicateModule(m.id) }) },
                                    (if (m.archived) "Wiederherstellen" else "Archivieren") to { runAction({ catalog.archive(m.id, !m.archived) }, { undoArchive=m.id to m.archived }) },
                                    "Löschen" to { confirm = "module"; confirmId = m.id }
                                ))
                            }
                        }
                    }
                }
        }
    }
    if (batch.isNotEmpty() && current != null && !current.archived) {
        TemplateBatchDialog(catalog, current.id, chapters.orEmpty().filter { it.moduleId == current.id }, creating = batch != "apply", onClose = { batch = "" }, initialTemplateId = if (batch == "standard") standard?.id else null)
    }
    if (editor.isNotEmpty()) {
        val draftKey = DraftKeys.editor(editor,if (editor == "chapter") selected else null,editId)
        val currentMatches = modules != null && chapters != null && (if (editor == "module") editId == null || modules.orEmpty().any { it.id == editId && it.name == baseline } else current?.archived == false && (editId == null || chapters.orEmpty().any { it.id == editId && it.moduleId == selected && it.title == baseline }))
        val valid = currentMatches && draft.trim().isNotEmpty() && draft.trim().length <= 120
        BloomDialog(iconKey = "edit", onDismissRequest = { if (!busy) editor = "" },
            title = { Text(if (editor == "module") if (editId == null) "Neues Modul" else "Modul bearbeiten" else if (editId == null) "Neues Kapitel" else "Kapitel bearbeiten") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = draft, onValueChange = { draft = it; draftStore.write(draftKey,baseline,it) }, label = { Text("Name") }, singleLine = true, isError = draft.length > 120, enabled = !busy, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small)
                    Text("${draft.trim().length} / 120 Zeichen", style = MaterialTheme.typography.bodySmall)
                    BloomDraftHint("Entwurf lokal gesichert. Erst Speichern übernimmt den Namen.", !busy, { editor = "" })
                    if (!currentMatches && modules != null && chapters != null) Text("Der ursprüngliche Eintrag ist nicht mehr verfügbar oder wurde geändert.",color=MaterialTheme.colorScheme.error)
                    if (editor == "module") {
                        BloomModulePicker(color, icon, draft, !busy, { color = it }, { icon = it })
                    }
                    if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = { BloomConfirmButton("Speichern", enabled = valid && !busy, onClick = {
                val kind = editor; val id = editId; val name = draft; val parent = selected; val chosenColor = color; val chosenIcon = icon
                runAction({ if (kind == "module") catalog.saveModule(id, name, chosenColor, chosenIcon) else catalog.saveChapter(checkNotNull(parent), id, name) }, { draftStore.clear(draftKey); editor = "" })
            }) },
            dismissButton = { TextButton(enabled = !busy, onClick = { draftStore.clear(draftKey); editor = "" }) { Text("Verwerfen") } }
        )
    }
    if (confirm.isNotEmpty()) {
        val kind = confirm
        val id = confirmId
        val name = if (kind == "module") modules.orEmpty().firstOrNull { it.id == id }?.name else chapters.orEmpty().firstOrNull { it.id == id }?.title
        BloomDialog(iconKey = "delete", onDismissRequest = { if (!busy) confirm = "" },
            title = { Text(if (kind == "module") "Modul löschen?" else "Kapitel löschen?") },
            text = { Text("„${name.orEmpty()}“ und alle zugehörigen Lernschritte" + if (kind == "module") " und Kapitel werden dauerhaft gelöscht." else " werden dauerhaft gelöscht.") },
            confirmButton = { BloomConfirmButton("Löschen", enabled = !busy, destructive = true, onClick = { val parent = selected; runAction({ if (kind == "module") catalog.deleteModule(id) else catalog.deleteChapter(checkNotNull(parent), id) }, { confirm = "" }) }) },
            dismissButton = { TextButton(enabled = !busy, onClick = { confirm = "" }) { Text("Abbrechen") } })
    }
}

@Composable
private fun AccentMark(module: ModuleEntity) {
    ModuleIconTile(module.iconKey, module.colorKey)
}
@Composable
private fun OrderButton(text: String, description: String, enabled: Boolean, action: () -> Unit) {
    BloomActionIcon(if (text == "↑") "up" else "down", description, enabled, action)
}
@Composable
internal fun MoreMenu(enabled: Boolean, actions: List<Pair<String, () -> Unit>>, label: String = "Mehr") {
    var open by remember { mutableStateOf(false) }
    Box {
        if (label == "Mehr") BloomActionIcon("more", "Weitere Aktionen", enabled && actions.isNotEmpty(), { open = true })
        else TextButton(onClick = { open = true }, enabled = enabled && actions.isNotEmpty()) {
            BloomIcon(if (label == "Vorlagenaktionen") "templates" else "more"); Spacer(Modifier.width(6.dp)); Text(label)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            actions.forEach { (label, action) -> DropdownMenuItem(text = { Text(label, color = if (label == "Löschen") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) }, leadingIcon = { bloomActionGlyph(label)?.let { BloomIcon(it, tint = if (label == "Löschen") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) } }, onClick = { open = false; action() }) }
        }
    }
}
