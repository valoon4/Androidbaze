package com.lernova.app.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lernova.app.domain.Dashboard
import com.lernova.app.domain.LearningFilter
import com.lernova.app.domain.ModuleProgress

@Composable
internal fun BloomCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier, shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), content = content)
}

@Composable
internal fun BloomProgressRing(data: Dashboard) {
    val arcs = remember(data) { bloomRingArcs(data) }
    val dark = LocalBloomDark.current
    val colors = MaterialTheme.colorScheme
    val track = colors.surfaceVariant
    val percent = data.progress.percent
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val inside = maxWidth >= 180.dp && fontScale <= 1.3f
        Column(
            Modifier.fillMaxWidth().clearAndSetSemantics {
                contentDescription = if (percent == null) "Gesamtfortschritt: noch nicht geplant" else "Gesamtfortschritt: $percent Prozent"
                if (data.progress.total > 0L) {
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        (data.progress.completed.toDouble() / data.progress.total).toFloat(), 0f..1f)
                }
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.widthIn(max = 210.dp).fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val width = 14.dp.toPx().coerceAtMost(size.minDimension / 3f)
                    if (width > 0f) {
                        val top = Offset(width / 2f, width / 2f)
                        val bounds = Size(size.width - width, size.height - width)
                        drawArc(track, -90f, 360f, false, top, bounds, style = Stroke(width))
                        // Draw all module allocations first, then their completed portions.
                        arcs.forEach { arc ->
                            if (arc.totalSweepDegrees > 0f) {
                                drawArc(Color(BloomTokens.module(arc.colorKey).ringOpen(dark)),
                                    arc.startDegrees, arc.totalSweepDegrees, false, top, bounds, style = Stroke(width))
                            }
                        }
                        arcs.forEach { arc ->
                            if (arc.completedSweepDegrees > 0f) {
                                drawArc(Color(BloomTokens.module(arc.colorKey).progress(dark)),
                                    arc.startDegrees, arc.completedSweepDegrees, false, top, bounds, style = Stroke(width))
                            }
                        }
                    }
                }
                if (inside) RingValue(percent)
            }
            if (!inside) RingValue(percent)
        }
    }
}

@Composable
private fun RingValue(percent: Int?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(percent?.let { "$it%" } ?: "–", style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        Text("Gesamtfortschritt", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun BloomDashboardHero(data: Dashboard) {
    BloomCard(Modifier.fillMaxWidth().testTag("dashboard-hero")) {
        Column(Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Dein Lernfortschritt", style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth())
            BloomProgressRing(data)
            if (data.progress.total > 0L) BloomRingLegend()
            Text(
                if (data.progress.total == 0L) "Noch nicht geplant"
                else "${data.progress.completed} von ${data.progress.total} Lernschritten erledigt",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            if (data.unplanned > 0) Text(
                "${data.unplanned} Kapitel noch nicht geplant",
                color = Color(BloomTokens.colors(LocalBloomDark.current).warning),
                style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            if (data.progress.isComplete && data.unplanned > 0) Text(
                "100 % der geplanten Schritte erledigt – weitere Kapitel noch offen.",
                style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            BloomMetrics(data)
        }
    }
}

@Composable
private fun BloomRingLegend() {
    val dark = LocalBloomDark.current
    val accent = BloomTokens.module("lavender")
    // Text is the non-color alternative; exact counts remain on each module card.
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Segmentgröße = Anzahl der Lernschritte", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).background(Color(accent.progress(dark)), RoundedCornerShape(3.dp)))
                Spacer(Modifier.width(6.dp))
                Text("Erledigt", style = MaterialTheme.typography.bodySmall)
            }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).background(Color(accent.ringOpen(dark)), RoundedCornerShape(3.dp)))
                Spacer(Modifier.width(6.dp))
                Text("Offen", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private data class BloomMetric(val value: String, val label: String)
@Composable
private fun BloomMetrics(data: Dashboard) {
    val metrics = listOf(BloomMetric(data.modules.size.toString(), "Aktive Module"),
        BloomMetric(data.openSteps.toString(), "Offene Schritte"),
        BloomMetric(data.completeModules.toString(), "Fertige Module"))
    val fontScale = LocalDensity.current.fontScale
    val subtle = Color(BloomTokens.colors(LocalBloomDark.current).surfaceSubtle)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < 280.dp || fontScale >= 1.3f) {
            Column(Modifier.fillMaxWidth().background(subtle, RoundedCornerShape(14.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                metrics.forEach { metric ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(metric.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text(metric.value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().background(subtle, RoundedCornerShape(14.dp)).padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                metrics.forEach { metric ->
                    Column(Modifier.weight(1f).padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(metric.value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center)
                        Text(metric.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
internal fun BloomModuleCard(module: ModuleProgress, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val progress = module.progress
    val accent = moduleProgressColor(module.module.colorKey)
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().testTag("dashboard-module-" + module.module.id),
        shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outlineVariant)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleIconTile(module.module.iconKey, module.module.colorKey)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(module.module.name, style = MaterialTheme.typography.titleMedium)
                    Text(if (progress.total == 0L) "Noch nicht geplant" else "${progress.completed} von ${progress.total} Lernschritten",
                        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                BloomIcon("forward", tint = colors.onSurfaceVariant)
            }
            if (progress.total > 0L) {
                LinearProgressIndicator(progress = { (progress.completed.toDouble() / progress.total).toFloat() },
                    modifier = Modifier.fillMaxWidth().height(8.dp), color = accent, trackColor = Color(BloomTokens.module(module.module.colorKey).ringOpen(LocalBloomDark.current)))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(module.status, style = MaterialTheme.typography.labelMedium,
                        color = if (module.complete) Color(BloomTokens.colors(LocalBloomDark.current).success) else colors.onSurfaceVariant,
                        modifier = Modifier.weight(1f))
                    Text("${progress.percent} %", style = MaterialTheme.typography.titleSmall, color = accent)
                }
            }
            if (module.unplanned > 0) Text("${module.unplanned} Kapitel noch nicht geplant",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
internal fun BloomDashboardSearch(query: String, onQuery: (String) -> Unit, filter: LearningFilter, onFilter: (LearningFilter) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val fontScale = LocalDensity.current.fontScale
    val field: @Composable (Modifier) -> Unit = { modifier ->
        OutlinedTextField(value = query, onValueChange = { onQuery(it.take(200)) },
            modifier = modifier.testTag("dashboard-search"), label = { Text("Suchen") },
            placeholder = { Text("Modul oder Kapitel") }, leadingIcon = { BloomIcon("search") }, singleLine = true,
            shape = MaterialTheme.shapes.small,
            trailingIcon = {
                if (query.isNotEmpty()) IconButton(onClick = { onQuery("") }, modifier = Modifier.testTag("dashboard-clear")) {
                    BloomIcon("clear", description = "Suche leeren")
                }
            })
    }
    val filterControl: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier) {
            OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .testTag("dashboard-filter"), shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                BloomIcon("filter"); Spacer(Modifier.width(6.dp)); Text("Filter")
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                LearningFilter.entries.forEach { option ->
                    DropdownMenuItem(text = { Text(option.label) }, onClick = { menu = false; onFilter(option) },
                        modifier = Modifier.testTag("dashboard-filter-" + option.name).semantics { selected = option == filter },
                        trailingIcon = { if (option == filter) BloomIcon("check") })
                }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 300.dp || fontScale >= 1.3f) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    field(Modifier.fillMaxWidth()); filterControl(Modifier.fillMaxWidth())
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    field(Modifier.weight(1f)); filterControl(Modifier.widthIn(min = 108.dp).width(108.dp))
                }
            }
        }
        if (filter != LearningFilter.ALL) Text("Status: ${filter.label}",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun BloomDashboardEmpty(onModules: () -> Unit) {
    BloomCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            ModuleIconTile("book", "lavender")
            Text("Dein Lernplan beginnt hier", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text("Noch keine aktiven Module. Plane deinen ersten Lernablauf.", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Button(onClick = onModules, shape = MaterialTheme.shapes.small,
                modifier = Modifier.heightIn(min = 48.dp).testTag("dashboard-manage-modules")) {
                Text("Module verwalten")
            }
        }
    }
}
