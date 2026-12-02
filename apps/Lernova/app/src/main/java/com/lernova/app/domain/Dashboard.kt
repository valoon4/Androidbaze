package com.lernova.app.domain

import com.lernova.app.data.*

data class ChapterProgress(val chapter: ChapterEntity, val progress: Progress)
data class ModuleProgress(val module: ModuleEntity, val chapters: List<ChapterProgress>) {
    val progress = Progress.aggregate(chapters.map { it.progress })
    val unplanned = chapters.count { it.progress.total == 0L }
    val complete = progress.isComplete && unplanned == 0
    val status get() = when {
        progress.total == 0L -> "Noch nicht geplant"
        complete -> "Abgeschlossen"
        else -> "Offen"
    }
}
data class Dashboard(val modules: List<ModuleProgress>) {
    val progress = Progress.aggregate(modules.map { it.progress })
    val unplanned = modules.sumOf { it.unplanned }
    val completeModules = modules.count { it.complete }
    val openSteps = progress.total - progress.completed
}
data class SpectrumSegment(val moduleId: String, val colorKey: String, val start: Double, val size: Double, val completedSize: Double)

object DashboardRules {
    fun calculate(modules: List<ModuleEntity>, chapters: List<ChapterEntity>, steps: List<LearningStepEntity>, includeArchived: Boolean = false): Dashboard {
        val byModule = chapters.groupBy { it.moduleId }
        val byChapter = steps.groupBy { it.chapterId }
        return Dashboard(modules.filter { includeArchived || !it.archived }.map { m ->
            ModuleProgress(m, byModule[m.id].orEmpty().map { c ->
                val list = byChapter[c.id].orEmpty()
                ChapterProgress(c, Progress(list.count { it.completed }.toLong(), list.size.toLong()))
            })
        })
    }
    fun segments(dashboard: Dashboard): List<SpectrumSegment> {
        val total = dashboard.progress.total
        if (total == 0L) return emptyList()
        var start = 0L
        return dashboard.modules.filter { it.progress.total > 0 }.map { m ->
            SpectrumSegment(m.module.id, m.module.colorKey, start.toDouble()/total,
                m.progress.total.toDouble()/total, m.progress.completed.toDouble()/total).also {
                start = Math.addExact(start,m.progress.total)
            }
        }
    }
}
