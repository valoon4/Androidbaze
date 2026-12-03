package com.lernova.app.ui

import com.lernova.app.ui.design.*

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lernova.app.data.ModuleSnapshot
import com.lernova.app.domain.*

internal fun dashboardFromSnapshots(rows: List<ModuleSnapshot>, includeArchived: Boolean = false): Dashboard {
    val chapters = rows.flatMap { it.chapters }.sortedWith(compareBy({ it.chapter.sortOrder }, { it.chapter.id }))
    return DashboardRules.calculate(rows.map { it.module }, chapters.map { it.chapter }, chapters.flatMap { it.steps }, includeArchived)
}

@Composable
fun LernovaRoot(catalog: ModuleCatalog, preferences: UiPreferences) {
    val initial = remember { preferences.readRoute() }
    var tab by rememberSaveable { mutableStateOf(initial.tab) }
    var moduleId by rememberSaveable { mutableStateOf(initial.catalog.moduleId) }
    var chapterId by rememberSaveable { mutableStateOf(initial.catalog.chapterId) }
    var archived by rememberSaveable { mutableStateOf(initial.catalog.archived) }
    val appearance by preferences.appearance.collectAsStateWithLifecycle()
    var settings by rememberSaveable { mutableStateOf(false) }
    var backup by rememberSaveable { mutableStateOf(false) }
    var restoredGeneration by rememberSaveable { mutableStateOf(0) }
    fun persist() { preferences.saveRoute(SavedRoute(tab,CatalogRoute(moduleId,chapterId,archived))) }
    fun selectTab(value: String) { tab = value; persist() }
    var routeGeneration by rememberSaveable { mutableStateOf(0) }
    val holder = key(restoredGeneration) { rememberSaveableStateHolder() }
    fun openModule(id: String) {
        holder.removeState("modules-$routeGeneration")
        moduleId = id; chapterId = null; archived = false
        routeGeneration++
        selectTab("modules")
    }
    BackHandler(enabled = tab != "overview") { selectTab("overview") }
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        topBar = { BloomTopBar(onSettings = { settings = true }) },
        bottomBar = { BloomBottomBar(selectedTab = tab, onSelect = ::selectTab) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            when (tab) {
                "modules" -> holder.SaveableStateProvider("modules-$routeGeneration") { CatalogScreen(catalog, CatalogRoute(moduleId,chapterId,archived), onRouteChanged = { route -> moduleId = route.moduleId; chapterId = route.chapterId; archived = route.archived; persist() }, onExit = { selectTab("overview") }) }
                "templates" -> holder.SaveableStateProvider("templates") { TemplatesScreen(catalog, onBack = { selectTab("overview") }) }
                else -> holder.SaveableStateProvider("overview") { DashboardScreen(catalog, onOpenModule = ::openModule, onModules = { selectTab("modules") }) }
            }
        }
    }
    if (settings) AlertDialog(onDismissRequest = { settings = false },
        title = { Text("Erscheinungsbild") },
        text = { Column(Modifier.selectableGroup().verticalScroll(rememberScrollState())) {
            listOf(Appearance.SYSTEM to "Systemeinstellung",Appearance.LIGHT to "Hell",Appearance.DARK to "Dunkel").forEach { (value,label) ->
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected=appearance == value,role=Role.RadioButton,onClick={ preferences.setAppearance(value) }),verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = appearance == value,onClick = null)
                    Text(label,Modifier.padding(start = 12.dp))
                }
            }
            Text("Die Auswahl wird auf diesem Gerät gespeichert.",style = MaterialTheme.typography.bodySmall)
            HorizontalDivider()
            TextButton(onClick={settings=false;backup=true}) {Text("Datensicherung und Wiederherstellung")}
        } },
        confirmButton = { TextButton(onClick = { settings = false }) { Text("Fertig") } })
    if(backup) BackupDialog(catalog,preferences,onClose={backup=false},onRestored={
        moduleId=null; chapterId=null; archived=false; routeGeneration++; restoredGeneration++; selectTab("overview"); backup=false
    })
}

@Composable
fun DashboardScreen(catalog: ModuleCatalog, onOpenModule: (String) -> Unit, onModules: () -> Unit) {
    val snapshots by catalog.dashboardSnapshots.collectAsStateWithLifecycle(initialValue = null)
    val data = remember(snapshots) { snapshots?.let { dashboardFromSnapshots(it) } }
    var query by rememberSaveable { mutableStateOf("") }
    var filterName by rememberSaveable { mutableStateOf(LearningFilter.ALL.name) }
    val filter = LearningFilter.valueOf(filterName)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.widthIn(max = 680.dp).fillMaxSize().imePadding()
            .padding(horizontal = BloomTokens.screenInset.dp).testTag("dashboard-list"),
            verticalArrangement = Arrangement.spacedBy(BloomTokens.cardGap.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)) {
            if (data == null) item { CircularProgressIndicator(Modifier.padding(16.dp)) }
            else {
                item(key = "hero") { BloomDashboardHero(data) }
                item(key = "modules-title") { Text("Meine Module", style = MaterialTheme.typography.titleLarge) }
                if (data.modules.isEmpty()) item(key = "empty") { BloomDashboardEmpty(onModules) }
                val visible = data.modules.filter { SearchRules.moduleMatches(it, query, filter) }
                item(key = "search") { BloomDashboardSearch(query, { query = it }, filter, { filterName = it.name }) }
                if (data.modules.isNotEmpty() && visible.isEmpty()) item(key = "no-results") {
                    BloomCard(Modifier.fillMaxWidth()) {
                        Box(Modifier.padding(16.dp)) { NoSearchResults { query = ""; filterName = LearningFilter.ALL.name } }
                    }
                }
                if (query.isNotBlank() || filter != LearningFilter.ALL) item(key = "result-count") {
                    Text("${visible.size} von ${data.modules.size} Modulen", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(visible, key = { "module-" + it.module.id }) { module ->
                    BloomModuleCard(module) { onOpenModule(module.module.id) }
                }
            }
        }
    }
}

// Kept as a stable UI entry point for callers/previews.
@Composable
fun SpectrumRing(data: Dashboard) = BloomProgressRing(data)

@Composable
fun ChapterProgressSummary(p: Progress, color: Color) {
    if (p.total == 0L) Text("Noch nicht geplant", style = MaterialTheme.typography.bodySmall)
    else {
        Text("${p.percent}% · ${p.completed}/${p.total} erledigt", style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator(progress = { p.completed.toFloat()/p.total }, modifier = Modifier.fillMaxWidth().height(6.dp),color=color, trackColor=MaterialTheme.colorScheme.surfaceVariant)
    }
}
@Composable
fun ModuleProgressSummary(m: ModuleProgress) {
    ChapterProgressSummary(m.progress,accent(m.module.colorKey))
    Text(m.status,style=MaterialTheme.typography.bodySmall)
    if (m.unplanned > 0) Text("${m.unplanned} Kapitel noch nicht geplant",style=MaterialTheme.typography.bodySmall)
}
