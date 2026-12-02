package com.lernova.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
        topBar = { Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.End) { IconButton(onClick = { settings = true }, modifier = Modifier.semantics { contentDescription = "Einstellungen" }) { Text("⚙", style = MaterialTheme.typography.titleLarge) } } },
        bottomBar = {
            NavigationBar {
                listOf(Triple("overview","Übersicht","◉"),Triple("modules","Module","▤"),Triple("templates","Vorlagen","▥")).forEach { (key,label,glyph) ->
                    NavigationBarItem(selected = tab == key, onClick = { selectTab(key) }, icon = { Text(glyph, style = MaterialTheme.typography.titleLarge) }, label = { Text(label) })
                }
            }
        }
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
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding().imePadding().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(top = 16.dp,bottom = 16.dp)) {
        item { Text("Lernova", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary) }
        item { Text("Dein Lernfortschritt", style = MaterialTheme.typography.headlineMedium) }
        if (data == null) item { CircularProgressIndicator() }
        else {
            item {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SpectrumRing(data)
                        Text(if (data.progress.total == 0L) "Noch nicht geplant" else "${data.progress.completed} von ${data.progress.total} Lernschritten erledigt")
                        if (data.unplanned > 0) Text("${data.unplanned} Kapitel noch nicht geplant", style = MaterialTheme.typography.bodyMedium)
                        if (data.progress.isComplete && data.unplanned > 0) Text("100 % der geplanten Schritte erledigt – weitere Kapitel noch offen.", style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider()
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Metric(data.modules.size.toString(),"Aktive Module")
                            Metric(data.openSteps.toString(),"Offene Schritte")
                            Metric(data.completeModules.toString(),"Abgeschlossen")
                        }
                    }
                }
            }
            item { Text("Meine Module", style = MaterialTheme.typography.titleLarge) }
            if (data.modules.isEmpty()) item {
                Text("Noch keine aktiven Module. Plane deinen ersten Lernablauf.")
                Button(onClick = onModules) { Text("Module verwalten") }
            }
            val visible = data.modules.filter { SearchRules.moduleMatches(it,query,filter) }
            item { SearchControls(query,{ query = it },filter,{ filterName = it.name },"Module und Kapitel suchen") }
            if (data.modules.isNotEmpty() && visible.isEmpty()) item { NoSearchResults { query = ""; filterName = LearningFilter.ALL.name } }
            if (query.isNotBlank() || filter != LearningFilter.ALL) item { Text("${visible.size} von ${data.modules.size} Modulen",style=MaterialTheme.typography.bodySmall) }
            items(visible,key = { it.module.id }) { m ->
                Card(onClick = { onOpenModule(m.module.id) }, shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(48.dp).background(accent(m.module.colorKey).copy(alpha=.2f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                Text(symbol(m.module.iconKey), style = MaterialTheme.typography.titleLarge)
                            }
                            Text(m.module.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            Text("›")
                        }
                        ModuleProgressSummary(m)
                    }
                }
            }
        }
    }
}
@Composable
private fun Metric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
@Composable
fun SpectrumRing(data: Dashboard) {
    val segments = remember(data) { DashboardRules.segments(data) }
    val track = MaterialTheme.colorScheme.surfaceVariant
    Box(Modifier.widthIn(max=210.dp).fillMaxWidth().aspectRatio(1f).semantics { contentDescription = "Gesamtfortschritt: ${data.progress.completed} von ${data.progress.total} Lernschritten" }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val width = 18.dp.toPx()
            val inset = width/2
            val top = Offset(inset,inset)
            val bounds = Size(size.width-width,size.height-width)
            drawArc(track,-90f,360f,false,top,bounds,style=Stroke(width))
            segments.forEach { s ->
                val color = accent(s.colorKey)
                val start = -90f + (s.start*360).toFloat()
                drawArc(color.copy(alpha=.20f),start,(s.size*360).toFloat(),false,top,bounds,style=Stroke(width))
                if (s.completedSize>0) drawArc(color,start,(s.completedSize*360).toFloat(),false,top,bounds,style=Stroke(width))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(data.progress.percent?.let { "$it%" } ?: "–", style = MaterialTheme.typography.displaySmall)
            Text("Gesamtfortschritt", style = MaterialTheme.typography.labelMedium)
        }
    }
}
@Composable
fun ChapterProgressSummary(p: Progress, color: Color) {
    if (p.total == 0L) Text("Noch nicht geplant", style = MaterialTheme.typography.bodySmall)
    else {
        Text("${p.percent}% · ${p.completed}/${p.total} erledigt", style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator(progress = { p.completed.toFloat()/p.total }, modifier = Modifier.fillMaxWidth().height(6.dp),color=color)
    }
}
@Composable
fun ModuleProgressSummary(m: ModuleProgress) {
    ChapterProgressSummary(m.progress,accent(m.module.colorKey))
    Text(m.status,style=MaterialTheme.typography.bodySmall)
    if (m.unplanned > 0) Text("${m.unplanned} Kapitel noch nicht geplant",style=MaterialTheme.typography.bodySmall)
}
